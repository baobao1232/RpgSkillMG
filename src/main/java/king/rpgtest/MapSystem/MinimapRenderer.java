package king.rpgtest.MapSystem;

import king.rpgtest.Main;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;
import org.bukkit.scheduler.BukkitRunnable;

import java.awt.*;
import java.awt.image.BufferedImage;

public class MinimapRenderer extends MapRenderer {
    private final Player player;
    private final MapView mapView;
    private final BufferedImage mapImage;
    private final BufferedImage playerIcon;
    private MapCanvas mapCanvas;

    public MinimapRenderer(Player player, MapView mapView, BufferedImage mapImage, BufferedImage playerIcon) {
        this.player = player;
        this.mapView = mapView;
        this.mapImage = mapImage;
        this.playerIcon = playerIcon;
    }

    @Override
    public void render(MapView mapView, MapCanvas mapCanvas, Player player) {
        if (this.mapCanvas == null) {
            this.mapCanvas = mapCanvas;
            startUpdating();
        }
        updateMap();
    }

    private boolean isUpdating = false;

    public void startUpdating() {
        if (isUpdating) return;
        isUpdating = true;

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline()) {
                    cancel();
                    isUpdating = false;
                    return;
                }
                updateMap();
            }
        }.runTaskTimer(Main.getPlugin(), 0, 5);
    }

    private void updateMap() {
        if (mapCanvas == null) return;

        int mapSize = 128;
        int zoomFactor = 3;
        int scale = (int) Math.pow(2, mapView.getScale().getValue());

        int centerX = player.getLocation().getBlockX();
        int centerZ = player.getLocation().getBlockZ();

        // Sửa công thức để đảm bảo player ở trung tâm minimap
        int mapStartX = centerX - ((mapSize / 2) * scale / zoomFactor);
        int mapStartZ = centerZ - ((mapSize / 2) * scale / zoomFactor);

        mapStartX = Math.max(0, Math.min(mapStartX, mapImage.getWidth() - mapSize / zoomFactor));
        mapStartZ = Math.max(0, Math.min(mapStartZ, mapImage.getHeight() - mapSize / zoomFactor));

        int cropWidth = Math.min(mapSize / zoomFactor, mapImage.getWidth() - mapStartX);
        int cropHeight = Math.min(mapSize / zoomFactor, mapImage.getHeight() - mapStartZ);
        if (cropWidth <= 0 || cropHeight <= 0) return;

        BufferedImage croppedMap = mapImage.getSubimage(mapStartX, mapStartZ, cropWidth, cropHeight);
        BufferedImage zoomedMap = zoomImage(croppedMap, zoomFactor);
        BufferedImage rotatedMap = rotateImage(zoomedMap, -player.getLocation().getYaw() + 180);

        mapCanvas.drawImage(0, 0, rotatedMap);

        // Đảm bảo icon player luôn nằm giữa minimap
        int playerX = (mapSize - playerIcon.getWidth()) / 2;
        int playerZ = (mapSize - playerIcon.getHeight()) / 2;
        mapCanvas.drawImage(playerX, playerZ, playerIcon);
    }

    private BufferedImage zoomImage(BufferedImage src, int zoomFactor) {
        int w = src.getWidth() * zoomFactor;
        int h = src.getHeight() * zoomFactor;
        BufferedImage zoomed = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = zoomed.createGraphics();

        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();

        return zoomed;
    }

    private BufferedImage rotateImage(BufferedImage src, float angle) {
        int w = src.getWidth();
        int h = src.getHeight();
        int newSize = Math.max(w, h) * 2;

        BufferedImage rotated = new BufferedImage(newSize, newSize, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = rotated.createGraphics();

        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.translate(newSize / 2.0, newSize / 2.0);
        g2d.rotate(Math.toRadians(angle));
        g2d.translate(-w / 2.0, -h / 2.0);
        g2d.drawImage(src, 0, 0, null);
        g2d.dispose();

        return rotated.getSubimage((newSize - w) / 2, (newSize - h) / 2, w, h);
    }
}
