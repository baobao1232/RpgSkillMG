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
        if (!config.getBoolean("shops.open", false) || ownerUUID.equals(player.getUniqueId())
                || !Double.isFinite(price) || price < 0 || slot < 27 || slot > 53
                || e.getClickedInventory() != e.getView().getTopInventory()) return;
        ItemStack item = config.getItemStack("shops.items." + slot + ".item");
        ItemStack shown = e.getCurrentItem();
        if (item == null || shown == null || !removePriceFromLore(item).equals(removePriceFromLore(shown))
                || !shown.hasItemMeta() || !shown.getItemMeta().hasLore()
                || shown.getItemMeta().getLore().stream().noneMatch(line -> ChatColor.stripColor(line).equals("Giá: " + price + "$"))) {
            player.sendMessage("§cMặt hàng đã thay đổi, hãy mở lại shop.");
            return;
        }
        double bank = config.getDouble("shops.bank", 0);
        if (!Double.isFinite(bank) || bank < 0 || !Double.isFinite(bank + price)) return;
        ItemStack[] before = snapshot(player);
        if (!insertAll(player, item, before)) {
            player.sendMessage("§cKho đồ không đủ chỗ.");
            return;
        }
        if (!PlayerDataManager.takePlayerMoney(player, price)) {
            player.getInventory().setStorageContents(before);
            player.sendMessage("§cKhông đủ tiền hoặc giao dịch thất bại.");
            return;
        }
        config.set("shops.items." + slot, null);
        config.set("shops.bank", bank + price);
        if (!saveConfig(config, new File(marketplaceDir, ownerUUID + ".yml"))) {
            player.getInventory().setStorageContents(before);
            if (!Main.getEconomy().depositPlayer(player, price).transactionSuccess())
                plugin.getLogger().severe("Shop refund failed: " + player.getUniqueId() + " amount=" + price);
            player.sendMessage("§cKhông thể lưu giao dịch.");
            return;
        }
        e.getView().getTopInventory().setItem(slot, null);
        shopManager.logPurchase(player, ownerUUID, item.getType().name(), price);
        player.sendMessage("§aMua thành công với giá " + price + "$");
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
        if (e.getClickedInventory() != e.getView().getTopInventory() || !e.getClick().isRightClick()) {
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
            if (!saveConfig(config, playerFile)) return;

            // Update item lore
            updateShopStatusItem(clickedItem, !isOpen);
            e.getInventory().setItem(slot, clickedItem);

        } else if (slot == 22) {
            // Withdraw money
            double bankBalance = config.getDouble("shops.bank", 0.0);
            if (Double.isFinite(bankBalance) && bankBalance > 0) {
                config.set("shops.bank", 0.0);
                if (!saveConfig(config, playerFile)) return;
                if (!Main.getEconomy().depositPlayer(player, bankBalance).transactionSuccess()) {
                    config.set("shops.bank", bankBalance);
                    if (!saveConfig(config, playerFile)) plugin.getLogger().severe("Bank rollback failed: " + playerUUID);
                    return;
                }
                player.sendMessage("§aĐã rút " + bankBalance + "$");
                Bukkit.getScheduler().runTask(plugin, () -> { if (player.isOnline()) ShopGui.openShopGui(player, marketplaceDir); });
            }

        } else if (isValidSlot) {
            // Retrieve item from shop - ✅ FIX: Xóa lore price trước khi trả item cho player
            String itemPath = "shops.items." + slot + ".item";
            ItemStack originalItem = config.getItemStack(itemPath);

            if (originalItem != null && removePriceFromLore(originalItem).equals(removePriceFromLore(clickedItem))) {
                ItemStack[] before = snapshot(player);
                if (!insertAll(player, originalItem, before)) {
                    player.sendMessage("§cKho đồ không đủ chỗ.");
                    return;
                }
                config.set("shops.items." + slot, null);
                if (!saveConfig(config, playerFile)) {
                    player.getInventory().setStorageContents(before);
                    return;
                }
                e.getInventory().setItem(slot, null);
                player.sendMessage("§aĐã lấy item từ shop");
            }
        }
    }

    @EventHandler
    public void onShopDrag(org.bukkit.event.inventory.InventoryDragEvent event) {
        String title = event.getView().getOriginalTitle();
        if (title.contains("Shop của") || title.endsWith("'s Shop Editor") || title.equals("Admin Gui Shops"))
            event.setCancelled(true);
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

    private ItemStack[] snapshot(Player player) {
        return Arrays.stream(player.getInventory().getStorageContents())
                .map(item -> item == null ? null : item.clone()).toArray(ItemStack[]::new);
    }

    private boolean insertAll(Player player, ItemStack item, ItemStack[] before) {
        if (player.getInventory().addItem(item.clone()).isEmpty()) return true;
        player.getInventory().setStorageContents(before);
        return false;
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

    private boolean saveConfig(YamlConfiguration config, File file) {
        java.nio.file.Path temp = null;
        try {
            temp = java.nio.file.Files.createTempFile(file.toPath().toAbsolutePath().getParent(), "shop-", ".tmp");
            config.save(temp.toFile());
            java.nio.file.Files.move(temp, file.toPath(), java.nio.file.StandardCopyOption.ATOMIC_MOVE,
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save config: " + file.getName() + ": " + e.getMessage());
            return false;
        } finally {
            if (temp != null) try { java.nio.file.Files.deleteIfExists(temp); } catch (IOException ignored) {}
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