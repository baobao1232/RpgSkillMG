package king.rpgtest.MarketPlaceSystem;

import king.rpgtest.Main;
import net.citizensnpcs.api.npc.NPC;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ShopManager {
    private final JavaPlugin plugin;
    private final File marketplaceDir;
    private final Map<UUID, Shop> shopCache;
    private final ShopRepository shopRepository;
    private final ShopEntityManager entityManager;

    // Constants
    private static final NamespacedKey SHOP_OWNER_KEY = new NamespacedKey(Main.getPlugin(), "shop-owner-uuid");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
    private static final double SHOP_RADIUS = 3.0;

    public ShopManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.marketplaceDir = new File(plugin.getDataFolder(), "marketplace");
        this.shopCache = new ConcurrentHashMap<>();
        this.shopRepository = new ShopRepository();
        this.entityManager = new ShopEntityManager();

        initializeMarketplace();
        loadAllShops();
    }

    // === PUBLIC METHODS ===
    public boolean createShop(Player player, String shopName) {
        UUID playerId = player.getUniqueId();

        if (hasShop(player)) {
            player.sendMessage(ChatColor.RED + "Bạn đã có shop rồi");
            return false;
        }

        Location location = player.getLocation();
        if (isShopNearby(location)) {
            player.sendMessage(ChatColor.RED + "Xung quanh khu vực này đã có shop. Vui lòng chọn vị trí khác.");
            return false;
        }

        String playerShopName = player.getName() + ": " + shopName;

        Bukkit.getScheduler().runTask(Main.getPlugin(), () -> {
            try {
                ArmorStand armorStand = entityManager.createShopEntity(location, playerShopName, playerId);
                Shop shop = new Shop(location, player.getName(), 0.0, new ArrayList<>(), armorStand);

                shopRepository.saveShop(playerId, shop, playerShopName);
                shopCache.put(playerId, shop);

                // ✅ THÊM: Tạo NPC
                createShopNPC(location, playerId, playerShopName);

                player.sendMessage(ChatColor.GREEN + "Shop của bạn đã được tạo thành công!");
            } catch (ShopException e) {
                player.sendMessage(ChatColor.RED + "Lỗi khi tạo shop: " + e.getMessage());
                plugin.getLogger().severe("Failed to create shop for player " + player.getName() + ": " + e.getMessage());
            }
        });

        return true;
    }

    public boolean hasShop(Player player) {
        return shopCache.containsKey(player.getUniqueId()) || shopRepository.shopDataExists(player.getUniqueId());
    }

    public void deletePlayerShop(Player player) {
        UUID playerId = player.getUniqueId();
        Shop shop = shopCache.get(playerId);

        if (shop == null) {
            player.sendMessage(ChatColor.RED + "Bạn không có shop nào để xóa");
            return;
        }

        try {
            ShopDeletionLog log = new ShopDeletionLog(
                    player.getName(),
                    shop.getOwner(),
                    shop.getArmorStand().getCustomName(),
                    shop.getItems().size(),
                    0.0,
                    getItemNames(shop.getItems())
            );
            shopRepository.logShopDeletion(log);

            entityManager.removeShopEntity(shop.getArmorStand());

            // ✅ THÊM: Xóa NPC
            removeShopNPC(playerId);

            shopRepository.deleteShop(playerId);
            shopCache.remove(playerId);

            spawnRedstoneParticles(shop.getLocation());
            player.sendMessage(ChatColor.GREEN + "Đã xóa shop thành công!");

        } catch (Exception e) {
            player.sendMessage(ChatColor.RED + "Lỗi khi xóa shop");
            plugin.getLogger().severe("Error deleting shop for player " + player.getName() + ": " + e.getMessage());
        }
    }

    public boolean isOwner(Player player, ArmorStand armorStand) {
        UUID ownerUUID = entityManager.getOwnerUUID(armorStand);
        return player.getUniqueId().equals(ownerUUID);
    }

    public UUID getOwnerUUID(ArmorStand armorStand) {
        return entityManager.getOwnerUUID(armorStand);
    }

    public void logPurchase(Player buyer, UUID ownerUUID, String itemName, double price) {
        try {
            shopRepository.logPurchase(ownerUUID, buyer.getName(), itemName, price);
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to log purchase: " + e.getMessage());
        }
    }

    public void updateBankBalance(Player player, UUID ownerUUID, double amount) {
        try {
            double newBalance = shopRepository.updateBankBalance(ownerUUID, amount);
            Shop shop = getShop(ownerUUID);
            if (shop != null) {
                shop.setPrice(newBalance);
            }
            player.sendMessage(ChatColor.GREEN + "Cập nhật thành công: " + newBalance);
        } catch (Exception e) {
            player.sendMessage(ChatColor.RED + "Không thể cập nhật số dư");
            plugin.getLogger().severe("Error updating bank balance: " + e.getMessage());
        }
    }

    public boolean hasItemsInShop(UUID playerUUID) {
        Shop shop = getShop(playerUUID);
        return shop != null && !shop.getItems().isEmpty();
    }

    public String getDisplayNameWithoutColor(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return "No Display Name";
        }
        ItemMeta meta = item.getItemMeta();
        String displayName = meta.getDisplayName();
        String plainText = ChatColor.stripColor(displayName);
        return plainText.replaceAll("[^a-zA-Z0-9\\s]", "");
    }

    public YamlConfiguration loadShopConfig(UUID ownerUUID) {
        return shopRepository.loadShopConfig(ownerUUID);
    }

    public File getMarketPlaceDir() {
        return marketplaceDir;
    }

    // === PRIVATE METHODS ===
    private void initializeMarketplace() {
        if (!marketplaceDir.exists()) {
            marketplaceDir.mkdirs();
        }
    }

    private void loadAllShops() {
        File[] shopFiles = marketplaceDir.listFiles((dir, name) -> name.endsWith(".yml"));
        if (shopFiles != null) {
            for (File shopFile : shopFiles) {
                try {
                    String fileName = shopFile.getName().replace(".yml", "");
                    UUID playerUUID = UUID.fromString(fileName);
                    Shop shop = shopRepository.loadShop(playerUUID);
                    if (shop != null) {
                        shopCache.put(playerUUID, shop);
                    }
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("Invalid shop file name: " + shopFile.getName());
                }
            }
        }
    }

    private Shop getShop(UUID playerUUID) {
        return shopCache.computeIfAbsent(playerUUID, shopRepository::loadShop);
    }

    private boolean isShopNearby(Location location) {
        return entityManager.isShopNearby(location, SHOP_RADIUS);
    }

    private void spawnRedstoneParticles(Location location) {
        location.getWorld().spawnParticle(Particle.REDSTONE, location, 50, 0.5, 0.5, 0.5, 0.1,
                new Particle.DustOptions(Color.RED, 1));
    }

    private List<String> getItemNames(List<ItemStack> items) {
        List<String> itemNames = new ArrayList<>();
        for (ItemStack item : items) {
            if (item != null && item.hasItemMeta()) {
                itemNames.add(getDisplayNameWithoutColor(item));
            }
        }
        return itemNames;
    }

    // === INNER CLASSES ===
    private class ShopRepository {
        private final File logFile;

        public ShopRepository() {
            this.logFile = new File(marketplaceDir.getParentFile(), "shop_deletion_logs.yml");
        }

        public Shop loadShop(UUID playerUUID) {
            File playerFile = getPlayerFile(playerUUID);
            if (!playerFile.exists()) return null;

            try {
                YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);
                return createShopFromConfig(config);
            } catch (Exception e) {
                plugin.getLogger().severe("Error loading shop for " + playerUUID + ": " + e.getMessage());
                return null;
            }
        }

        public YamlConfiguration loadShopConfig(UUID playerUUID) {
            File playerFile = getPlayerFile(playerUUID);
            if (!playerFile.exists()) return null;
            return YamlConfiguration.loadConfiguration(playerFile);
        }

        public void saveShop(UUID playerUUID, Shop shop, String shopName) {
            File playerFile = getPlayerFile(playerUUID);
            YamlConfiguration config = new YamlConfiguration();

            ConfigurationSection shopSection = config.createSection("shops");
            shopSection.set("name", shopName);
            shopSection.set("create_date", LocalDateTime.now().format(DATE_FORMATTER));
            shopSection.set("owner_name", shop.getOwner());
            shopSection.set("owner", playerUUID.toString());
            shopSection.set("open", false);
            shopSection.set("bank", shop.getPrice());
            shopSection.set("UUIDArmorstand", shop.getArmorStand().getUniqueId().toString());
            saveLocation(shopSection.createSection("location"), shop.getLocation());

            saveConfig(config, playerFile);
        }

        public void deleteShop(UUID playerUUID) {
            File playerFile = getPlayerFile(playerUUID);
            if (playerFile.exists() && !playerFile.delete()) {
                throw new ShopException("Failed to delete shop file");
            }
        }

        public boolean shopDataExists(UUID playerUUID) {
            return getPlayerFile(playerUUID).exists();
        }

        public void logPurchase(UUID ownerUUID, String buyerName, String itemName, double price) {
            YamlConfiguration config = loadShopConfig(ownerUUID);
            if (config == null) return;

            ConfigurationSection logsSection = config.getConfigurationSection("shops.logs");
            if (logsSection == null) {
                logsSection = config.createSection("shops.logs");
            }

            String logEntry = LocalDateTime.now().format(DATE_FORMATTER) + ": " +
                    buyerName + " mua " + itemName + " với giá " + price + "$";

            List<String> logs = logsSection.getStringList("entries");
            logs.add(logEntry);
            logsSection.set("entries", logs);

            saveConfig(config, getPlayerFile(ownerUUID));
        }

        public double updateBankBalance(UUID ownerUUID, double amount) {
            YamlConfiguration config = loadShopConfig(ownerUUID);
            if (config == null) return 0.0;

            double currentBalance = config.getDouble("shops.bank", 0.0);
            double newBalance = currentBalance + amount;
            config.set("shops.bank", newBalance);

            saveConfig(config, getPlayerFile(ownerUUID));
            return newBalance;
        }

        public void logShopDeletion(ShopDeletionLog log) throws IOException {
            YamlConfiguration logConfig = logFile.exists() ?
                    YamlConfiguration.loadConfiguration(logFile) : new YamlConfiguration();

            String timestamp = LocalDateTime.now().format(DATE_FORMATTER);
            ConfigurationSection logSection = logConfig.createSection(timestamp);

            logSection.set("admin", log.getAdmin());
            logSection.set("owner", log.getOwner());
            logSection.set("shopName", log.getShopName());
            logSection.set("itemCount", log.getItemCount());
            logSection.set("bankBalance", log.getBankBalance());
            logSection.set("items", log.getItems());
            logSection.set("time", timestamp);

            logConfig.save(logFile);
        }

        private File getPlayerFile(UUID playerUUID) {
            return new File(marketplaceDir, playerUUID.toString() + ".yml");
        }

        private Shop createShopFromConfig(YamlConfiguration config) {
            ConfigurationSection shopSection = config.getConfigurationSection("shops");
            if (shopSection == null) return null;

            Location location = loadLocation(shopSection.getConfigurationSection("location"));
            String owner = shopSection.getString("owner_name");
            double price = shopSection.getDouble("bank", 0.0);
            List<ItemStack> items = new ArrayList<>();
            ArmorStand armorStand = entityManager.loadArmorStand(
                    UUID.fromString(shopSection.getString("UUIDArmorstand"))
            );

            return new Shop(location, owner, price, items, armorStand);
        }

        private void saveLocation(ConfigurationSection section, Location location) {
            section.set("world", location.getWorld().getName());
            section.set("x", location.getX());
            section.set("y", location.getY());
            section.set("z", location.getZ());
            section.set("yaw", location.getYaw());
            section.set("pitch", location.getPitch());
        }

        private Location loadLocation(ConfigurationSection section) {
            if (section == null) return null;
            World world = Bukkit.getWorld(section.getString("world"));
            double x = section.getDouble("x");
            double y = section.getDouble("y");
            double z = section.getDouble("z");
            float yaw = (float) section.getDouble("yaw");
            float pitch = (float) section.getDouble("pitch");
            return new Location(world, x, y, z, yaw, pitch);
        }

        private void saveConfig(YamlConfiguration config, File file) {
            try {
                config.save(file);
            } catch (IOException e) {
                throw new ShopException("Failed to save config: " + file.getName(), e);
            }
        }
    }

    private class ShopEntityManager {
        public ArmorStand createShopEntity(Location location, String name, UUID ownerUUID) {
            try {
                ArmorStand armorStand = (ArmorStand) location.getWorld().spawnEntity(location, EntityType.ARMOR_STAND);

                armorStand.setCustomName(name);
                armorStand.setCustomNameVisible(true);
                armorStand.setVisible(false);

                ItemStack paper = new ItemStack(Material.PAPER);
                ItemMeta meta = paper.getItemMeta();
                if (meta != null) {
                    meta.setCustomModelData(12345);
                    paper.setItemMeta(meta);
                }
                armorStand.setHelmet(paper);

                PersistentDataContainer container = armorStand.getPersistentDataContainer();
                container.set(SHOP_OWNER_KEY, PersistentDataType.STRING, ownerUUID.toString());

                plugin.getLogger().info("Created shop entity with UUID: " + armorStand.getUniqueId());
                return armorStand;

            } catch (Exception e) {
                plugin.getLogger().severe("Failed to create shop entity: " + e.getMessage());
                throw new ShopException("Could not create shop entity", e);
            }
        }

        public void removeShopEntity(ArmorStand armorStand) {
            if (armorStand != null && armorStand.isValid()) {
                armorStand.remove();
            }
        }

        public UUID getOwnerUUID(ArmorStand armorStand) {
            PersistentDataContainer container = armorStand.getPersistentDataContainer();
            String ownerUUIDString = container.get(SHOP_OWNER_KEY, PersistentDataType.STRING);
            if (ownerUUIDString != null) {
                try {
                    return UUID.fromString(ownerUUIDString);
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("Invalid UUID in armor stand metadata: " + ownerUUIDString);
                }
            }
            return null;
        }

        public boolean isShopNearby(Location location, double radius) {
            return location.getWorld().getNearbyEntities(location, radius, radius, radius).stream()
                    .filter(entity -> entity instanceof ArmorStand)
                    .map(entity -> (ArmorStand) entity)
                    .anyMatch(armorStand -> getOwnerUUID(armorStand) != null);
        }

        public ArmorStand loadArmorStand(UUID armorStandUUID) {
            Entity entity = Bukkit.getEntity(armorStandUUID);
            return (entity instanceof ArmorStand) ? (ArmorStand) entity : null;
        }
    }

    // === NPC METHODS ===
    private void createShopNPC(Location location, UUID ownerUUID, String shopName) {
        try {
            if (Bukkit.getPluginManager().getPlugin("Citizens") == null) {
                plugin.getLogger().warning("Citizens plugin not found, skipping NPC creation");
                return;
            }

            Player ownerPlayer = Bukkit.getPlayer(ownerUUID);
            if (ownerPlayer == null) {
                plugin.getLogger().warning("Player not found for UUID: " + ownerUUID);
                return;
            }

            // Tạo NPC
            net.citizensnpcs.api.npc.NPC npc = net.citizensnpcs.api.CitizensAPI.getNPCRegistry().createNPC(
                    org.bukkit.entity.EntityType.PLAYER,
                    ownerPlayer.getName(),
                    location.clone().add(0, 0.5, 0)
            );

            // Set các thuộc tính
            npc.setProtected(true);
            npc.data().setPersistent(NPC.Metadata.NAMEPLATE_VISIBLE, false);

            // ✅ QUAN TRỌNG: Clear goals để NPC có thể nhìn theo player
            npc.getDefaultGoalController().clear();

            // Spawn NPC
            npc.spawn(location.clone().add(0, 0.5, 0));

            // Lưu NPC ID vào file shop
            saveNPCID(ownerUUID, npc.getId());

            plugin.getLogger().info("Created shop NPC for player: " + ownerPlayer.getName());

        } catch (Exception e) {
            plugin.getLogger().warning("Failed to create shop NPC: " + e.getMessage());
        }
    }

    private void removeShopNPC(UUID ownerUUID) {
        try {
            if (Bukkit.getPluginManager().getPlugin("Citizens") == null) return;

            Integer npcId = loadNPCID(ownerUUID);
            if (npcId != null) {
                net.citizensnpcs.api.npc.NPC npc = net.citizensnpcs.api.CitizensAPI.getNPCRegistry().getById(npcId);
                if (npc != null) {
                    npc.destroy();
                    plugin.getLogger().info("Removed shop NPC with ID: " + npcId);
                }
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to remove shop NPC: " + e.getMessage());
        }
    }

    private void saveNPCID(UUID ownerUUID, int npcId) {
        try {
            YamlConfiguration config = shopRepository.loadShopConfig(ownerUUID);
            if (config != null) {
                config.set("shops.npc_id", npcId);
                shopRepository.saveConfig(config, shopRepository.getPlayerFile(ownerUUID));
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to save NPC ID: " + e.getMessage());
        }
    }

    private Integer loadNPCID(UUID ownerUUID) {
        try {
            YamlConfiguration config = shopRepository.loadShopConfig(ownerUUID);
            if (config != null && config.contains("shops.npc_id")) {
                return config.getInt("shops.npc_id");
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to load NPC ID: " + e.getMessage());
        }
        return null;
    }

    // === EXCEPTION & DATA CLASSES ===
    private static class ShopException extends RuntimeException {
        public ShopException(String message) { super(message); }
        public ShopException(String message, Throwable cause) { super(message, cause); }
    }

    private static class ShopDeletionLog {
        private final String admin, owner, shopName;
        private final int itemCount;
        private final double bankBalance;
        private final List<String> items;

        public ShopDeletionLog(String admin, String owner, String shopName, int itemCount,
                               double bankBalance, List<String> items) {
            this.admin = admin;
            this.owner = owner;
            this.shopName = shopName;
            this.itemCount = itemCount;
            this.bankBalance = bankBalance;
            this.items = items;
        }

        public String getAdmin() { return admin; }
        public String getOwner() { return owner; }
        public String getShopName() { return shopName; }
        public int getItemCount() { return itemCount; }
        public double getBankBalance() { return bankBalance; }
        public List<String> getItems() { return items; }
    }
}