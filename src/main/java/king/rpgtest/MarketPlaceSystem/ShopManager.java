package king.rpgtest.MarketPlaceSystem;

import king.rpgtest.Main;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ShopManager {
    private JavaPlugin plugin;
    private File marketplaceDir;

    public ShopManager(JavaPlugin plugin) {
        this.plugin = plugin;

        // Tạo thư mục marketplace nếu chưa tồn tại
        this.marketplaceDir = new File(plugin.getDataFolder(), "marketplace");
        if (!marketplaceDir.exists()) {
            marketplaceDir.mkdirs();
        }
    }

    public boolean createShop(Player player, String shopName) {
        // Kiểm tra xem người chơi đã có shop hay chưa
        if (hasShop(player)) {
            player.sendMessage("You already have a shop!");
            return false;
        }

        String playerShopName = player.getName() + ": " + shopName;
        Location location = player.getLocation();

        // Create ArmorStand
        World world = location.getWorld();
        ArmorStand armorStand = world.spawn(location, ArmorStand.class);
        armorStand.setCustomName(playerShopName);
        armorStand.setCustomNameVisible(true);
        armorStand.setVisible(false);

        // Đặt một cái Paper lên đầu ArmorStand
        ItemStack paper = new ItemStack(Material.PAPER);
        armorStand.setHelmet(paper);

        // Đặt metadata để giữ Paper trên đầu ArmorStand
        // Sử dụng một key duy nhất, ví dụ "shop-identifier"
        NamespacedKey key = new NamespacedKey(Main.getPlugin(), "shop-identifier");
        PersistentDataContainer container = ((Entity) armorStand).getPersistentDataContainer();
        container.set(key, PersistentDataType.STRING, "shop-identifier-value");

        // Lưu thông tin cửa hàng vào file YAML
        saveShopInfo(player, playerShopName, location, armorStand.getUniqueId());

        return true;
    }


    private boolean hasShop(Player player) {
        // Load player's YAML file
        File playerFile = new File(marketplaceDir, player.getUniqueId().toString() + ".yml");
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);

        // Check if the player has any shops
        ConfigurationSection shopsSection = config.getConfigurationSection("shops");
        return shopsSection != null && !shopsSection.getKeys(false).isEmpty();
    }

    private void saveShopInfo(Player player, String shopName, Location location, UUID armorStandUUID) {
        // Load player's YAML file
        File playerFile = new File(marketplaceDir, player.getUniqueId().toString() + ".yml");
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);
        UUID playerUUID = player.getUniqueId();
        // Add shop info to YAML
        ConfigurationSection shopsSection = config.getConfigurationSection("shops");
        if (shopsSection == null) {
            shopsSection = config.createSection("shops");
        }

        ConfigurationSection shopSection = shopsSection.createSection(armorStandUUID.toString());
        shopSection.set("name", shopName);
        shopSection.set("owner", playerUUID.toString());
        shopSection.set("UUIDArmorstand", armorStandUUID.toString()); // Lưu UUID của ArmorStand
        shopSection.set("location.world", location.getWorld().getName());
        shopSection.set("location.x", location.getX());
        shopSection.set("location.y", location.getY());
        shopSection.set("location.z", location.getZ());
        shopSection.set("location.yaw", location.getYaw());
        shopSection.set("location.pitch", location.getPitch());

        // Save YAML file
        try {
            config.save(playerFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void deletePlayerShop(Player player) {
        // Load player's YAML file
        File playerFile = new File(marketplaceDir, player.getUniqueId().toString() + ".yml");
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);

        // Lấy section "shops" từ YAML của người chơi
        ConfigurationSection shopsSection = config.getConfigurationSection("shops");
        if (shopsSection != null) {
            // Lặp qua tất cả các shop của người chơi và xoá chúng
            for (String shopUUID : shopsSection.getKeys(false)) {
                String armorStandUUIDStr = config.getString("shops." + shopUUID + ".UUIDArmorstand");
                if (armorStandUUIDStr != null) {
                    UUID armorStandUUID = UUID.fromString(armorStandUUIDStr);
                    Entity entity = Bukkit.getEntity(armorStandUUID);
                    if (entity != null && entity instanceof ArmorStand) {
                        ArmorStand armorStand = (ArmorStand) entity;
                        String shopName = config.getString("shops." + shopUUID + ".name");
                        if (shopName != null && armorStand.getCustomName().equals(shopName)) {
                            armorStand.remove();
                            plugin.getLogger().info("Removed ArmorStand with name: " + shopName);
                        }
                    } else {
                        plugin.getLogger().warning("Entity not found or not an ArmorStand for UUID: " + armorStandUUIDStr);
                    }
                }
            }
        }

        // Xoá tất cả shop data của người chơi từ YAML
        config.set("shops", null);

        // Save YAML file
        try {
            config.save(playerFile);
            plugin.getLogger().info("Saved YAML file for player: " + player.getName());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean isOwner(Player player, ArmorStand armorStand) {
        // Load shop data
        File playerFile = new File(marketplaceDir, player.getUniqueId().toString() + ".yml");
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);

        // Lấy UUID của ArmorStand
        UUID armorStandUUID = armorStand.getUniqueId();

        // Kiểm tra xem ArmorStand có trong file YAML của player không
        if (config.contains("shops")) {
            ConfigurationSection shopsSection = config.getConfigurationSection("shops");
            if (shopsSection != null) {
                for (String shopUUID : shopsSection.getKeys(false)) {
                    String armorStandUUIDStr = config.getString("shops." + shopUUID + ".UUIDArmorstand");
                    if (armorStandUUIDStr != null && !armorStandUUIDStr.isEmpty()) {
                        try {
                            UUID uuidFromStr = UUID.fromString(armorStandUUIDStr);
                            if (uuidFromStr.equals(armorStandUUID)) {
                                // Tìm thấy ArmorStand trong file YAML, kiểm tra xem người chơi có phải owner không
                                String ownerUUIDStr = config.getString("shops." + shopUUID + ".owner");
                                if (ownerUUIDStr != null && !ownerUUIDStr.isEmpty()) {
                                    UUID ownerUUID = UUID.fromString(ownerUUIDStr);
                                    return ownerUUID.equals(player.getUniqueId());
                                }
                            }
                        } catch (IllegalArgumentException e) {
                            // Xử lý ngoại lệ nếu chuỗi không hợp lệ thành UUID
                            e.printStackTrace();
                        }
                    }
                }
            }
        }

        return false;
    }

}
