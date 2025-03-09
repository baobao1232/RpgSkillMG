package king.rpgtest.MapSystem;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.MapMeta;
import org.bukkit.map.*;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;

public class MinimapRenderer extends MapRenderer {
    private final Plugin plugin;
    private final HashMap<UUID, MapView> playerMaps = new HashMap<>();
    private final Map<UUID, Point> previousPositions = new HashMap<>();

    private final BufferedImage mapBackground = new BufferedImage(128, 128, BufferedImage.TYPE_INT_RGB);

    public MinimapRenderer(Plugin plugin) {
        this.plugin = plugin;
        startUpdating();
    }

    private void startUpdating() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    MapView mapView = getPlayerMap(player);
                    if (mapView != null) {
                        mapView.setTrackingPosition(false); // Tắt tracking mặc định để tránh trùng cursor
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 10L); // Cập nhật minimap mỗi 10 tick (~0.5 giây)
    }

    private MapView getPlayerMap(Player player) {
        if (playerMaps.containsKey(player.getUniqueId())) {
            return playerMaps.get(player.getUniqueId());
        }

        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == Material.FILLED_MAP) {
                MapMeta meta = (MapMeta) item.getItemMeta();
                if (meta != null && meta.hasMapView()) {
                    MapView mapView = meta.getMapView();
                    playerMaps.put(player.getUniqueId(), mapView);
                    return mapView;
                }
            }
        }
        return null;
    }

    @Override
    public void render(MapView map, MapCanvas canvas, Player player) {
        map.setScale(MapView.Scale.CLOSEST);
        map.setCenterX(player.getLocation().getBlockX());
        map.setCenterZ(player.getLocation().getBlockZ());

        // Xóa toàn bộ cursor cũ để tránh trùng icon
        canvas.setCursors(new MapCursorCollection());

        // Xóa icon cũ trước khi vẽ lại
        for (UUID playerId : new HashSet<>(previousPositions.keySet())) {
            Point oldPos = previousPositions.get(playerId);
            if (oldPos != null) {
                clearOldIcon(canvas, oldPos.x, oldPos.y);
            }
        }
        previousPositions.clear();

        // Lấy góc quay của người chơi
        float yaw = player.getLocation().getYaw();
        double angleRad = Math.toRadians(-yaw); // Đổi thành radian và đảo chiều

        // Vẽ lại icon player mới với tọa độ đã xoay
        for (Player target : Bukkit.getOnlinePlayers()) {
            if (target.getWorld().equals(player.getWorld())) {
                int dx = (int) (target.getLocation().getX() - player.getLocation().getX());
                int dz = (int) (target.getLocation().getZ() - player.getLocation().getZ());

                if (dx >= -64 && dx <= 64 && dz >= -64 && dz <= 64) {
                    // Xoay tọa độ theo hướng nhìn của player
                    int rotatedX = (int) (dx * Math.cos(angleRad) - dz * Math.sin(angleRad));
                    int rotatedZ = (int) (dx * Math.sin(angleRad) + dz * Math.cos(angleRad));

                    int mapX = rotatedX + 64;
                    int mapZ = rotatedZ + 64;

                    previousPositions.put(target.getUniqueId(), new Point(mapX, mapZ));

                    drawPlayerHead(canvas, target, mapX, mapZ);
                }
            }
        }
    }

    private void clearOldIcon(MapCanvas canvas, int x, int y) {
        int size = 8; // Xóa đủ lớn để icon player biến mất hoàn toàn
        for (int dx = -size / 2; dx <= size / 2; dx++) {
            for (int dy = -size / 2; dy <= size / 2; dy++) {
                int px = x + dx;
                int py = y + dy;

                if (px >= 0 && px < 128 && py >= 0 && py < 128) {
                    byte originalColor = canvas.getBasePixel(px, py); // LẤY LẠI PIXEL GỐC
                    canvas.setPixel(px, py, originalColor); // KHÔNG GHI ĐÈ NỀN MAP
                }
            }
        }
    }

    // Hàm tải ảnh đầu player và vẽ lên minimap
    private void drawPlayerHead(MapCanvas canvas, Player player, int x, int y) {
        try {
            // Lấy texture của player từ Mojang API
            BufferedImage skull = getPlayerHead(player);

            // Resize ảnh để vừa với minimap
            BufferedImage resized = new BufferedImage(8, 8, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = resized.createGraphics();
            g.drawImage(skull, 0, 0, 8, 8, null);
            g.dispose();

            // Vẽ lên minimap
            canvas.drawImage(x - 4, y - 4, resized);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Hàm lấy ảnh đầu player từ Mojang API
    private BufferedImage getPlayerHead(Player player) throws IOException {
        String url = "https://crafatar.com/avatars/" + player.getUniqueId() + "?size=16&overlay";
        return ImageIO.read(new URL(url));
    }

}
