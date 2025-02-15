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
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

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

        Location location = player.getLocation();
        // Kiểm tra xem có ArmorStand nào xung quanh trong bán kính 3m với namespace shop-owner-uuid chưa
        if (isShopNearby(location)) {
            player.sendMessage("Xung quanh khu vực này đã có shop. Vui lòng chọn vị trí khác.");
            return false;
        }

        String playerShopName = player.getName() + ": " + shopName;
        // Create ArmorStand
        World world = location.getWorld();
        ArmorStand armorStand = world.spawn(location, ArmorStand.class);
        armorStand.setCustomName(playerShopName);
        armorStand.setCustomNameVisible(true);
        armorStand.setVisible(false);

        // Đặt một cái Paper lên đầu ArmorStand
        ItemStack paper = new ItemStack(Material.PAPER);
        ItemMeta meta = paper.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(12345);
            paper.setItemMeta(meta);
        }

        armorStand.setHelmet(paper);

        // Đặt metadata để giữ Paper trên đầu ArmorStand
        // Sử dụng một key duy nhất, ví dụ "shop-identifier"
        NamespacedKey ownerKey = new NamespacedKey(Main.getPlugin(), "shop-owner-uuid");
        PersistentDataContainer container = ((Entity) armorStand).getPersistentDataContainer();
        container.set(ownerKey, PersistentDataType.STRING, player.getUniqueId().toString());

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
        File playerFile = new File(marketplaceDir, player.getUniqueId().toString() + ".yml");
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);
        UUID playerUUID = player.getUniqueId();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        String creationDate = LocalDateTime.now().format(formatter);

        ConfigurationSection shopSection = config.getConfigurationSection("shops");
        if (shopSection == null) {
            shopSection = config.createSection("shops");
        }

        shopSection.set("name", shopName);
        shopSection.set("create_date", creationDate);
        shopSection.set("owmer_name", player.getName());
        shopSection.set("owner", playerUUID.toString());
        shopSection.set("open", false);
        shopSection.set("bank", 0.0);
        shopSection.set("UUIDArmorstand", armorStandUUID.toString()); // Lưu UUID của ArmorStand
        shopSection.set("location.world", location.getWorld().getName());
        shopSection.set("location.x", location.getX());
        shopSection.set("location.y", location.getY());
        shopSection.set("location.z", location.getZ());
        shopSection.set("location.yaw", location.getYaw());
        shopSection.set("location.pitch", location.getPitch());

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

        // Lấy section "shop" từ YAML của người chơi
        ConfigurationSection shopSection = config.getConfigurationSection("shops");
        if (shopSection != null) {
            String armorStandUUIDStr = shopSection.getString("UUIDArmorstand");
            if (armorStandUUIDStr != null) {
                UUID armorStandUUID = UUID.fromString(armorStandUUIDStr);
                Entity entity = Bukkit.getEntity(armorStandUUID);
                if (entity != null && entity instanceof ArmorStand) {
                    ArmorStand armorStand = (ArmorStand) entity;
                    String shopName = shopSection.getString("name");
                    String ownerShop = shopSection.getString("owmer_name");
                    double bankBalance = shopSection.getDouble("bank");

                    // Lấy số lượng items trong shop
                    int itemCount = 0;
                    List<String> itemsInShop = new ArrayList<>();
                    if (shopSection.contains("items")) {
                        ConfigurationSection itemsSection = shopSection.getConfigurationSection("items");
                        itemCount = itemsSection.getKeys(false).size();
                        for (String itemKey : itemsSection.getKeys(false)) {
                            itemsInShop.add(itemKey + ": " + itemsSection.getString(itemKey));
                        }
                    }
                    spawnRedstoneParticles(armorStand.getLocation());
                    // Lưu log thông tin trước khi xóa
                    logShopDeletion(player, ownerShop, shopName, itemCount, bankBalance, itemsInShop);

                    // Xóa ArmorStand và shop
                    armorStand.remove();
                    plugin.getLogger().info("Đã xoá cửa hàng: " + shopName + " của người chơi " + ownerShop);
                }
            }
        }

        // Xóa file YAML của player
        if (playerFile.exists()) {
            if (playerFile.delete()) {
                plugin.getLogger().info("Deleted YAML file for player: " + player.getName());
            } else {
                plugin.getLogger().warning("Failed to delete YAML file for player: " + player.getName());
            }
        } else {
            plugin.getLogger().warning("YAML file does not exist for player: " + player.getName());
        }
    }

    private void logShopDeletion(Player admin, String ownerName, String shopName, int itemCount, double bankBalance, List<String> itemsInShop) {
        // Lưu log vào file hoặc database (ở đây là file)
        File logFile = new File(plugin.getDataFolder(), "shop_deletion_logs.yml");

        // Kiểm tra xem file log đã tồn tại chưa, nếu chưa tạo mới
        if (!logFile.exists()) {
            try {
                logFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().warning("Failed to create log file.");
                e.printStackTrace();
                return;
            }
        }

        // Load file log hiện tại
        YamlConfiguration logConfig = YamlConfiguration.loadConfiguration(logFile);

        // Lấy thời gian hiện tại
        String timeStamp = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss").format(new Date());

        // Tạo section mới với thời gian làm key
        ConfigurationSection logSection = logConfig.createSection(timeStamp);
        logSection.set("admin", admin.getName());
        logSection.set("owner", ownerName);
        logSection.set("shopName", shopName);
        logSection.set("itemCount", itemCount);
        logSection.set("bankBalance", bankBalance);
        logSection.set("items", itemsInShop); // Đảm bảo rằng itemsInShop là một List<String>
        logSection.set("time", timeStamp);

        // Lưu file log lại sau khi thêm entry mới
        try {
            logConfig.save(logFile);  // Lưu vào file log hiện tại
        } catch (IOException e) {
            plugin.getLogger().warning("Failed to save shop deletion log.");
            e.printStackTrace();
        }
    }



    private void spawnRedstoneParticles(Location location) {
        // Sử dụng Particle.REDSTONE với hiệu ứng chớp nháy
        location.getWorld().spawnParticle(Particle.REDSTONE, location, 50, 0.5, 0.5, 0.5, 0.1, new Particle.DustOptions(Color.RED, 1));
    }



    public boolean isOwner(Player player, ArmorStand armorStand) {
        // Load shop data
        File playerFile = new File(marketplaceDir, player.getUniqueId().toString() + ".yml");
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);

        // Lấy UUID của ArmorStand
        UUID armorStandUUID = armorStand.getUniqueId();

        // Kiểm tra xem ArmorStand có trong file YAML của player không
        if (config.contains("shops")) {
            String armorStandUUIDStr = config.getString("shops.UUIDArmorstand");
            if (armorStandUUIDStr != null && !armorStandUUIDStr.isEmpty()) {
                try {
                    UUID uuidFromStr = UUID.fromString(armorStandUUIDStr);
                    if (uuidFromStr.equals(armorStandUUID)) {
                        // Tìm thấy ArmorStand trong file YAML, kiểm tra xem người chơi có phải owner không
                        String ownerUUIDStr = config.getString("shops.owner");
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

        return false;
    }

    public UUID getOwnerUUID(ArmorStand armorStand) {
        // Lấy UUID của người sở hữu từ metadata của ArmorStand
        NamespacedKey ownerKey = new NamespacedKey(Main.getPlugin(), "shop-owner-uuid");
        PersistentDataContainer container = armorStand.getPersistentDataContainer();
        String ownerUUIDString = container.get(ownerKey, PersistentDataType.STRING);

        if (ownerUUIDString != null) {
            try {
                return UUID.fromString(ownerUUIDString);
            } catch (IllegalArgumentException e) {
                e.printStackTrace();
            }
        }
        return null; // Trả về null nếu không tìm thấy hoặc có lỗi
    }

    public File getMarketPlaceDir() {
        return marketplaceDir;
    }

    public YamlConfiguration loadShopConfig(UUID playerUUID) {
        File shopFile = new File(marketplaceDir, playerUUID.toString() + ".yml");

        if (!shopFile.exists()) {
            // Nếu file không tồn tại, gửi thông báo và trả về null
            Bukkit.getLogger().warning("Shop file not found for owner UUID: " + playerUUID);
            return null;
        }

        // Đọc cấu hình từ file YAML
        YamlConfiguration config = YamlConfiguration.loadConfiguration(shopFile);
        return config;
    }

    private void saveShopConfig(YamlConfiguration config, File file) {
        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void logPurchase(Player buyer, String ownerUUID, String itemName, double price) {
        File playerFile = new File(marketplaceDir, ownerUUID + ".yml");
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);

        ConfigurationSection logsSection = config.getConfigurationSection("shops.logs");
        if (logsSection == null) {
            logsSection = config.createSection("shops.logs");
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        String currentDate = LocalDateTime.now().format(formatter);
        String logEntry = currentDate + ": " + buyer.getName() + " mua" + itemName + " với giá " + price + "$";

        List<String> logs = logsSection.getStringList("entries");
        logs.add(logEntry);
        logsSection.set("entries", logs);

        try {
            config.save(playerFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public void resetBankalance(String ownerUUID, double price){
        File shopFile = new File(marketplaceDir, ownerUUID + ".yml");
        YamlConfiguration config = YamlConfiguration.loadConfiguration(shopFile);

        config.set("shops.bank", price);
    }

    public void updateBankBalance(Player player, String ownerUUID, double price) {
        // Load the configuration file for the shop
        File shopFile = new File(marketplaceDir, ownerUUID + ".yml");
        YamlConfiguration config = YamlConfiguration.loadConfiguration(shopFile);

        // Check if the bank field exists and get its current value
        double currentBank = config.getDouble("shops.bank", 0.0);

        // Update the bank value
        double newBank = currentBank + price;
        config.set("shops.bank", newBank);

        // Save the configuration file
        try {
            config.save(shopFile);
            player.sendMessage("Cập nhật thành công: " + newBank);
        } catch (IOException e) {
            e.printStackTrace();
            player.sendMessage("Không thể lưu file cấu hình cho shop.");
        }
    }

    public boolean hasItemsInShop(File shopFile) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(shopFile);
        return config.contains("shops.items") && !config.getConfigurationSection("shops.items").getKeys(false).isEmpty();
    }

    public String getDisplayNameWithoutColor(ItemStack itemInHand) {
        ItemMeta meta = itemInHand.getItemMeta();
        if (meta != null) {
            String displayName = meta.getDisplayName();
            // Loại bỏ mã màu Minecraft
            String plainText = ChatColor.stripColor(displayName);
            // Loại bỏ ký tự đặc biệt
            return removeSpecialCharacters(plainText);
        }
        return "No Display Name";
    }

    // Phương thức loại bỏ ký tự đặc biệt khỏi chuỗi
    private String removeSpecialCharacters(String text) {
        // Xóa tất cả các ký tự không phải là chữ cái hoặc chữ số và khoảng trắng
        return text.replaceAll("[^a-zA-Z0-9\\s]", "");
    }

    private boolean isShopNearby(Location location) {
        World world = location.getWorld();
        List<Entity> nearbyEntities = world.getNearbyEntities(location, 3, 3, 3).stream()
                .filter(entity -> entity instanceof ArmorStand)
                .collect(Collectors.toList());

        NamespacedKey ownerKey = new NamespacedKey(Main.getPlugin(), "shop-owner-uuid");

        for (Entity entity : nearbyEntities) {
            ArmorStand armorStand = (ArmorStand) entity;
            PersistentDataContainer container = armorStand.getPersistentDataContainer();
            if (container.has(ownerKey, PersistentDataType.STRING)) {
                return true; // Có ArmorStand với namespace shop-owner-uuid xung quanh
            }
        }

        return false; // Không có ArmorStand với namespace shop-owner-uuid xung quanh
    }
}
