package king.rpgtest.MapSystem;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.MapMeta;
import org.bukkit.map.MapView;
import org.bukkit.persistence.PersistentDataType;
import king.rpgtest.Main;
import org.bukkit.scheduler.BukkitRunnable;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.UUID;
import javax.imageio.ImageIO;

public class MapManager {
    private final NamespacedKey key = new NamespacedKey(Main.getPlugin(), "custom_map");
    private final HashMap<UUID, Integer> playerMaps = new HashMap<>();
    private BufferedImage mapImage;
    private BufferedImage playerIcon;

    public MapManager() {
        try {
            File dataFolder = Main.getPlugin().getDataFolder();
            File mapFile = new File(dataFolder, "map.png");
            File headFile = new File(dataFolder, "head.png");

            mapImage = ImageIO.read(mapFile);
            playerIcon = resizeImage(ImageIO.read(headFile), 8, 8);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private BufferedImage resizeImage(BufferedImage original, int width, int height) {
        BufferedImage resized = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = resized.createGraphics();
        g.drawImage(original, 0, 0, width, height, null);
        g.dispose();
        return resized;
    }

    public void giveMap(Player player) {
        MapView mapView = Bukkit.createMap(player.getWorld());
        mapView.getRenderers().clear();
        MinimapRenderer renderer = new MinimapRenderer(player, mapView, mapImage, playerIcon);
        mapView.addRenderer(renderer);

        ItemStack mapItem = new ItemStack(Material.FILLED_MAP);
        MapMeta mapMeta = (MapMeta) mapItem.getItemMeta();
        if (mapMeta != null) {
            mapMeta.setMapView(mapView);
            mapMeta.getPersistentDataContainer().set(key, PersistentDataType.STRING, "true");
            mapItem.setItemMeta(mapMeta);
        }

        player.getInventory().setItemInOffHand(mapItem);
        playerMaps.put(player.getUniqueId(), mapView.getId());

        renderer.startUpdating();
    }

    public boolean isCustomMap(ItemStack item) {
        if (item == null || item.getType() != Material.FILLED_MAP) return false;
        if (!(item.getItemMeta() instanceof MapMeta meta)) return false;
        return meta.getPersistentDataContainer().has(key, PersistentDataType.STRING);
    }

    public void removeMap(Player player) {
        ItemStack item = player.getInventory().getItemInOffHand();
        if (isCustomMap(item)) {
            player.getInventory().setItemInOffHand(new ItemStack(Material.AIR));
        }
    }

}
