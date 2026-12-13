package king.rpgtest.MarketPlaceSystem;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class ShopListener implements Listener {
    private final JavaPlugin plugin;
    private final ShopManager shopManager;
    private final File marketplaceDir;

    public ShopListener(JavaPlugin plugin, ShopManager shopManager) {
        this.plugin = plugin;
        this.shopManager = shopManager;
        this.marketplaceDir = shopManager.getMarketPlaceDir();
    }

    @EventHandler
    public void ClickGuiShop(InventoryClickEvent e) {
        Player player = (Player) e.getWhoClicked();
        String title = e.getView().getOriginalTitle();

        if (!title.contains("Shop của")) {
            return;
        }

        e.setCancelled(true);

        if (king.rpgtest.CombatSystem.CombatTag.deny(player,"trade")) return;
        if (e.getClick() != ClickType.RIGHT) {
            return;
        }

        int slot = e.getRawSlot();
        ItemStack slotOwner = e.getView().getItem(13);

        if (slotOwner == null || !slotOwner.hasItemMeta()) {
            return;
        }

        ItemMeta meta = slotOwner.getItemMeta();
        if (!meta.hasLore()) {
            return;
        }

        List<String> lore = meta.getLore();
        if (lore == null || lore.isEmpty()) {
            return;
        }

        // Lấy UUID từ lore
        String loreUUIDString = ChatColor.stripColor(lore.get(0)).trim();
        UUID ownerUUID;

        try {
            ownerUUID = UUID.fromString(loreUUIDString);
        } catch (IllegalArgumentException ex) {
            return;
        }

        // Kiểm tra shop có tồn tại không
        if (!shopManager.hasItemsInShop(ownerUUID)) {
            player.sendMessage(ChatColor.RED + "Shop này không tồn tại hoặc không có items.");
            return;
        }

        // Load shop config
        YamlConfiguration config = shopManager.loadShopConfig(ownerUUID);
        if (config == null) {
            player.sendMessage(ChatColor.RED + "Không thể tải thông tin shop.");
            return;
        }

        // Kiểm tra item có tồn tại trong slot không
        String pricePath = "shops.items." + slot + ".price";
        if (!config.contains(pricePath)) {
            return;
        }

        double price = config.getDouble(pricePath, 0.0);
        double playerBalance = PlayerDataManager.getPlayerMoney(player);

        if (playerBalance < price) {
            player.sendMessage(ChatColor.RED + "Bạn không đủ tiền để mua món đồ này");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            return;
        }

        String itemPath = "shops.items." + slot + ".item";
        String itemName = config.getString("shops.items." + slot + ".display", "Unknown Item");

        try {
            // Thực hiện mua hàng
            if (moveItemToPlayerInventory(player, ownerUUID, itemPath)) {
                // Trừ tiền người mua
                PlayerDataManager.takePlayerMoney(player, price);

                // Cộng tiền vào shop
                shopManager.updateBankBalance(player, ownerUUID, price);

                // Xóa item khỏi shop
                removeSlotFromConfig(ownerUUID, slot);

                // Log giao dịch
                shopManager.logPurchase(player, ownerUUID, itemName, price);

                player.sendMessage(ChatColor.GREEN + "Mua thành công " + itemName + " với giá " + price + "$");
                player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);

                // Mở lại GUI hoặc đóng
                if (shopManager.hasItemsInShop(ownerUUID)) {
                    ShopGui.openPlayerShop(player, marketplaceDir, ownerUUID);
                } else {
                    player.closeInventory();
                    player.sendMessage(ChatColor.YELLOW + "Shop đã hết hàng!");
                }
            } else {
                player.sendMessage(ChatColor.RED + "Không thể nhận item, kho đồ đã đầy!");
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            }

        } catch (Exception ex) {
            player.sendMessage(ChatColor.RED + "Có lỗi xảy ra khi mua hàng!");
            plugin.getLogger().severe("Error processing shop purchase: " + ex.getMessage());
        }
    }

    @EventHandler
    public void ClickGuiShopEditor(InventoryClickEvent e) {
        Player player = (Player) e.getWhoClicked();
        String title = e.getView().getOriginalTitle();

        if (!title.equals(player.getName() + "'s Shop Editor")) {
            return;
        }

        e.setCancelled(true);
        if (king.rpgtest.CombatSystem.CombatTag.deny(player,"trade")) return;
        int slot = e.getRawSlot();
        int[] validSlots = {27,28,29,30,31,32,33,34,35,36,37,38,39,40,41,42,43,44,45,46,47,48,49,50,51,52,53};
        boolean isValidSlot = Arrays.stream(validSlots).anyMatch(s -> s == slot);

        // Xử lý chỉ khi là right click và trong khoảng slot hợp lệ
        if (!e.getClick().isRightClick()) {
            return;
        }

        ItemStack clickedItem = e.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) {
            return;
        }

        UUID playerUUID = player.getUniqueId();
        File playerFile = new File(marketplaceDir, playerUUID.toString() + ".yml");
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);

        if (slot == 23) {
            // Toggle shop status
            boolean isOpen = config.getBoolean("shops.open", false);
            config.set("shops.open", !isOpen);
            saveConfig(config, playerFile);

            // Update item lore
            updateShopStatusItem(clickedItem, !isOpen);
            e.getInventory().setItem(slot, clickedItem);

        } else if (slot == 22) {
            // Withdraw money
            double bankBalance = config.getDouble("shops.bank", 0.0);
            if (bankBalance > 0) {
                double playerMoney = PlayerDataManager.getPlayerMoney(player);
                PlayerDataManager.setPlayerMoney(player, playerMoney + bankBalance);
                config.set("shops.bank", 0.0);
                saveConfig(config, playerFile);

                ShopGui.openShopGui(player, marketplaceDir);
                player.sendMessage(ChatColor.GREEN + "Bạn đã rút " + bankBalance + "$ về tài khoản cá nhân");
            }

        } else if (isValidSlot) {
            // Retrieve item from shop - ✅ FIX: Xóa lore price trước khi trả item cho player
            String itemPath = "shops.items." + slot + ".item";
            ItemStack originalItem = config.getItemStack(itemPath);

            if (originalItem != null) {
                // ✅ FIX: Lấy item gốc từ config (không có lore price)
                ItemStack itemToGive = removePriceFromLore(clickedItem);

                HashMap<Integer, ItemStack> leftover = player.getInventory().addItem(itemToGive);
                if (leftover.isEmpty()) {
                    config.set("shops.items." + slot, null);
                    saveConfig(config, playerFile);
                    e.getInventory().setItem(slot, new ItemStack(Material.AIR));
                    player.sendMessage(ChatColor.GREEN + "Đã lấy item từ shop");
                } else {
                    player.sendMessage(ChatColor.RED + "Không thể nhận item, kho đồ đã đầy!");
                }
            }
        }
    }

    @EventHandler
    public void handleInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        String title = event.getView().getOriginalTitle();

        if (!title.equals(player.getName() + "'s Shop Editor")) {
            return;
        }

        // Save all shop items
        List<Integer> slotsToSave = Arrays.asList(27,28,29,30,31,32,33,34,35,36,37,38,39,40,41,42,43,44,45,46,47,48,49,50,51,52,53);
        saveShopItems(player, event.getInventory(), slotsToSave);
    }

    @EventHandler
    public void onAdminShopClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        Inventory clickedInventory = event.getClickedInventory();

        if (clickedInventory == null || !event.getView().getTitle().equals("Admin Gui Shops")) {
            return;
        }

        event.setCancelled(true);

        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || !clickedItem.hasItemMeta()) {
            return;
        }

        String shopName = ChatColor.stripColor(clickedItem.getItemMeta().getDisplayName());
        processAdminAction(player, shopName, event.isShiftClick(), event.isLeftClick(), event.isRightClick());
    }

    // ========== PRIVATE HELPER METHODS ==========

    private boolean moveItemToPlayerInventory(Player player, UUID ownerUUID, String itemPath) {
        YamlConfiguration config = shopManager.loadShopConfig(ownerUUID);
        if (config == null) return false;

        ItemStack item = config.getItemStack(itemPath);
        if (item == null) return false;

        HashMap<Integer, ItemStack> leftover = player.getInventory().addItem(item);
        if (!leftover.isEmpty()) {
            player.getInventory().removeItem(item);
            return false;
        }

        return true;
    }

    private void removeSlotFromConfig(UUID ownerUUID, int slot) {
        YamlConfiguration config = shopManager.loadShopConfig(ownerUUID);
        if (config == null) return;

        config.set("shops.items." + slot, null);
        saveConfig(config, new File(marketplaceDir, ownerUUID.toString() + ".yml"));
    }

    private void saveShopItems(Player player, Inventory inventory, List<Integer> slots) {
        UUID playerUUID = player.getUniqueId();
        File playerFile = new File(marketplaceDir, playerUUID.toString() + ".yml");
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);

        for (int slot : slots) {
            ItemStack item = inventory.getItem(slot);
            if (item != null && item.getType() != Material.AIR) {
                ItemStack itemToSave = removePriceFromLore(item);
                config.set("shops.items." + slot + ".item", itemToSave);

                // Save display name and price if available
                if (itemToSave.hasItemMeta()) {
                    ItemMeta meta = itemToSave.getItemMeta();
                    if (meta.hasDisplayName()) {
                        config.set("shops.items." + slot + ".display", meta.getDisplayName());
                    }
                    if (meta.hasLore()) {
                        for (String lore : meta.getLore()) {
                            if (lore.contains("Giá:")) {
                                try {
                                    double price = Double.parseDouble(ChatColor.stripColor(lore).replace("Giá:", "").replace("$", "").trim());
                                    config.set("shops.items." + slot + ".price", price);
                                    break;
                                } catch (NumberFormatException ignored) {}
                            }
                        }
                    }
                }
            } else {
                config.set("shops.items." + slot, null);
            }
        }

        saveConfig(config, playerFile);
    }

    private void processAdminAction(Player admin, String shopName, boolean isShiftClick, boolean isLeftClick, boolean isRightClick) {
        File[] shopFiles = marketplaceDir.listFiles((dir, name) -> name.endsWith(".yml"));
        if (shopFiles == null) return;

        for (File shopFile : shopFiles) {
            YamlConfiguration config = YamlConfiguration.loadConfiguration(shopFile);
            String storedShopName = ChatColor.stripColor(config.getString("shops.name", "Unknown Shop"));

            if (storedShopName.equals(shopName)) {
                if (isShiftClick && isLeftClick) {
                    teleportToShop(admin, config);
                } else if (isShiftClick && isRightClick) {
                    deleteShopByAdmin(admin, config);
                }
                break;
            }
        }
    }

    private void teleportToShop(Player player, YamlConfiguration config) {
        String worldName = config.getString("shops.location.world");
        double x = config.getDouble("shops.location.x");
        double y = config.getDouble("shops.location.y");
        double z = config.getDouble("shops.location.z");
        float yaw = (float) config.getDouble("shops.location.yaw");
        float pitch = (float) config.getDouble("shops.location.pitch");

        if (worldName != null) {
            World world = Bukkit.getWorld(worldName);
            if (world != null) {
                Location shopLocation = new Location(world, x, y, z, yaw, pitch);
                player.closeInventory();
                player.teleport(shopLocation);
                player.sendMessage(ChatColor.GREEN + "Đã dịch chuyển tới " + ChatColor.AQUA + config.getString("shops.name"));
            }
        }
    }

    private void deleteShopByAdmin(Player admin, YamlConfiguration config) {
        String ownerName = config.getString("shops.owner_name");
        Player owner = Bukkit.getPlayer(ownerName);

        if (owner != null) {
            shopManager.deletePlayerShop(owner);
            admin.closeInventory();
            ShopGui.openAdminGui(admin);

            if (owner.isOnline()) {
                owner.sendMessage(ChatColor.RED + "Shop của bạn đã bị admin " + admin.getName() + " xoá");
            }
        }
    }

    private void updateShopStatusItem(ItemStack item, boolean isOpen) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        List<String> lore = meta.getLore();
        if (lore == null) return;

        for (int i = 0; i < lore.size(); i++) {
            if (lore.get(i).contains("Trạng thái shop:")) {
                String status = isOpen ? ChatColor.GREEN + "Mở" : ChatColor.RED + "Đóng";
                lore.set(i, ChatColor.GRAY + "Trạng thái shop: " + status);
                break;
            }
        }
        meta.setLore(lore);
        item.setItemMeta(meta);
    }

    private ItemStack removePriceFromLore(ItemStack item) {
        if (!item.hasItemMeta()) return item.clone();

        ItemMeta meta = item.getItemMeta().clone();
        if (!meta.hasLore()) return item.clone();

        List<String> newLore = new ArrayList<>();
        for (String line : meta.getLore()) {
            // ✅ FIX: Xóa cả các dòng liên quan đến price và hướng dẫn mua hàng
            if (!line.contains("Giá:") &&
                    !line.contains("Price:") &&
                    !line.contains("Right click để mua item") &&
                    !line.trim().isEmpty()) {
                newLore.add(line);
            }
        }
        meta.setLore(newLore);

        ItemStack newItem = item.clone();
        newItem.setItemMeta(meta);
        return newItem;
    }

    private void saveConfig(YamlConfiguration config, File file) {
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save config: " + file.getName());
        }
    }

    @EventHandler
    public void InteractShopEntity(PlayerInteractAtEntityEvent e) {
        Player player = e.getPlayer();

        // Kiểm tra NPC trước
        if (isCitizensNPC(e.getRightClicked())) {
            net.citizensnpcs.api.npc.NPC npc = net.citizensnpcs.api.CitizensAPI.getNPCRegistry().getNPC(e.getRightClicked());
            if (npc == null) return;

            e.setCancelled(true);

            // Tìm shop dựa trên NPC ID
            UUID ownerUUID = findOwnerUUIDByNPC(npc.getId());
            if (ownerUUID == null) return;

            // Kiểm tra và mở shop tương ứng
            openShopByUUID(player, ownerUUID);
            return;
        }

        // Kiểm tra ArmorStand
        if (e.getRightClicked() instanceof ArmorStand) {
            ArmorStand armorStand = (ArmorStand) e.getRightClicked();
            UUID ownerUUID = shopManager.getOwnerUUID(armorStand);

            if (ownerUUID == null) return;

            e.setCancelled(true);
            openShopByUUID(player, ownerUUID);
        }
    }

    private boolean isCitizensNPC(org.bukkit.entity.Entity entity) {
        return net.citizensnpcs.api.CitizensAPI.getNPCRegistry().isNPC(entity);
    }

    private UUID findOwnerUUIDByNPC(int npcId) {
        File[] shopFiles = marketplaceDir.listFiles((dir, name) -> name.endsWith(".yml"));
        if (shopFiles == null) return null;

        for (File shopFile : shopFiles) {
            try {
                YamlConfiguration config = YamlConfiguration.loadConfiguration(shopFile);
                if (config.contains("shops.npc_id") && config.getInt("shops.npc_id") == npcId) {
                    String fileName = shopFile.getName().replace(".yml", "");
                    return UUID.fromString(fileName);
                }
            } catch (Exception e) {
                plugin.getLogger().warning("Error checking NPC ID in file: " + shopFile.getName());
            }
        }
        return null;
    }

    private void openShopByUUID(Player player, UUID ownerUUID) {
        // Nếu player là chủ shop, mở giao diện shop editor
        if (player.getUniqueId().equals(ownerUUID)) {
            ShopGui.openShopGui(player, marketplaceDir);
            return;
        }

        // Kiểm tra cửa hàng có mở không
        YamlConfiguration config = shopManager.loadShopConfig(ownerUUID);
        if (config == null) {
            player.sendMessage(ChatColor.RED + "Không thể tải thông tin shop.");
            return;
        }

        if (config.getBoolean("shops.open", false)) {
            ShopGui.openPlayerShop(player, marketplaceDir, ownerUUID);
        } else {
            player.sendMessage(ChatColor.RED + "Cửa hàng này hiện đang đóng.");
        }
    }
}