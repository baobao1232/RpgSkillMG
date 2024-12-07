package king.rpgtest.MarketPlaceSystem;

import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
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
    private JavaPlugin plugin;
    private ShopManager shopManager;
    private File marketplaceDir;

    public ShopListener(JavaPlugin plugin, ShopManager shopManager) {
        this.plugin = plugin;
        this.shopManager = shopManager;

        this.marketplaceDir = new File(plugin.getDataFolder(), "marketplace");
        if (!marketplaceDir.exists()) {
            marketplaceDir.mkdirs();
        }
    }

    @EventHandler
    public void InteractArmorStand(PlayerInteractAtEntityEvent e) {
        Player player = e.getPlayer();
        if (e.getRightClicked() instanceof ArmorStand) {
            ArmorStand armorStand = (ArmorStand) e.getRightClicked();

            // Debug: In ra UUID của ArmorStand để kiểm tra
            //Bukkit.getLogger().info("ArmorStand UUID: " + armorStand.getUniqueId());

            if (shopManager.isOwner(player, armorStand)) {
                e.setCancelled(true);
                ShopGui.openShopGui(player, marketplaceDir);
                // player.sendMessage(ChatColor.GREEN + "You are the owner of this shop!");
            } else {
                // Lấy metadata shop-owner-uuid của ArmorStand
                PersistentDataContainer container = armorStand.getPersistentDataContainer();
                if (container.has(new NamespacedKey(plugin, "shop-owner-uuid"), PersistentDataType.STRING)) {
                    e.setCancelled(true);
                    String ownerUUIDStr = container.get(new NamespacedKey(plugin, "shop-owner-uuid"), PersistentDataType.STRING);
                    UUID ownerUUID = UUID.fromString(ownerUUIDStr); // Convert String to UUID

                    File shopFile = new File(marketplaceDir, ownerUUIDStr + ".yml");
                    FileConfiguration config = YamlConfiguration.loadConfiguration(shopFile);

                    if (config.getBoolean("shops.open", false)) {
                        ShopGui.openPlayerShop(player, marketplaceDir, ownerUUID.toString());
                    }else{
                        player.sendMessage(ChatColor.RED + "Cửa hàng này hiện đang đóng.");

                    }

                    //player.sendMessage(ChatColor.RED + "This shop belongs to: " + ownerUUID);
                }
                else {
                    player.sendMessage(ChatColor.RED + "This shop does not have an owner.");
                }
            }
        }
    }

    @EventHandler
    public void ClickGuiShop(InventoryClickEvent e) {
        Player player = (Player) e.getWhoClicked();
        UUID playerUUID = player.getUniqueId();
        String title = e.getView().getOriginalTitle();
        Inventory inventoryClick = e.getClickedInventory();

        if (title.contains("Shop của")) {
            e.setCancelled(true);

            if (e.getClick() != ClickType.RIGHT) {
                return;
            }

            int slot = e.getRawSlot();
            ItemStack slotOwner = e.getView().getItem(13);

            if (slotOwner != null && slotOwner.hasItemMeta()) {
                ItemMeta meta = slotOwner.getItemMeta();

                if (meta.hasLore()) {
                    List<String> lore = meta.getLore();

                    if (lore != null && !lore.isEmpty()) {
                        String loreUUID = ChatColor.stripColor(lore.get(0)).trim();
                        File ownerFile = new File(marketplaceDir, loreUUID + ".yml");

                        if (ownerFile.exists()) {
                            YamlConfiguration config = YamlConfiguration.loadConfiguration(ownerFile);

                            if (config.contains("shops.items." + slot + ".price")) {
                                double price = config.getDouble("shops.items." + slot + ".price", 0.0);
                                double playerBalance = PlayerDataManager.getPlayerMoney(player);
                                if (playerBalance < price){
                                    player.sendMessage("Bạn không đủ tiền để mua món đồ này");
                                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                                    return;
                                }
                                String itemBuy = "shops.items." + slot + ".item";
                                String itemName = config.getString("shops.items." + slot + ".display");
                                moveItemToPlayerInventory(player, ownerFile, itemBuy);
                                PlayerDataManager.takePlayerMoney(player, price);

                                shopManager.updateBankBalance(player, loreUUID, price);

                                removeSlotFromConfig(loreUUID, slot);
                                if (shopManager.hasItemsInShop(ownerFile)) {
                                    ShopGui.openPlayerShop(player, marketplaceDir, loreUUID);
                                } else {
                                    player.closeInventory();
                                }
                                shopManager.logPurchase(player, loreUUID, itemName, price);
                                player.sendMessage("Gia tien cua item la: " + price);
                            } else {
                                player.sendMessage("Không tìm thấy item trong slot này.");
                            }
                            player.sendMessage("slot: " + slot);
                            player.sendMessage("Lore UUID: " + loreUUID);
                        } else {
                            player.sendMessage("File: " + ownerFile);
                            player.sendMessage("Không tìm thấy file shop cho UUID này.");
                        }
                    } else {
                        player.sendMessage("Không tìm thấy lore cho item.");
                    }
                } else {
                    player.sendMessage("Item không có lore.");
                }
            } else {
                player.sendMessage("Slot 13 không có item hoặc item không có metadata.");
            }
        }
    }

    @EventHandler
    public void ClickGuiShopEditor(InventoryClickEvent e) {
        Player player = (Player) e.getWhoClicked();
        String title = e.getView().getOriginalTitle();
        Inventory inventoryClick = e.getClickedInventory();

        if (title.equals(player.getName() + "'s Shop Editor")) {
            e.setCancelled(true); // Ngăn không cho người chơi di chuyển item trong GUI
            int slot = e.getRawSlot();
            int[] validSlots = {27,28,29,30,31,32,33,34,35,36,37,38,39,40,41,42,43,44,45,46,47,48,49,50,51,52,53};
            boolean isValidSlot = Arrays.stream(validSlots).anyMatch(s -> s == slot);
            player.sendMessage("Slot: " + slot);

            // Xử lý chỉ khi là right click và trong khoảng slot 10 đến 15 hoặc slot 44
            if (e.getClick().isRightClick() && isValidSlot || slot == 22 || slot == 23) {
                ItemStack clickedItem = inventoryClick.getItem(slot);
                if (clickedItem != null && !clickedItem.getType().equals(Material.AIR)) {
                    // Lấy UUID của player
                    UUID playerUUID = player.getUniqueId();

                    // Tạo đường dẫn đến file YAML
                    File playerFile = new File(marketplaceDir, playerUUID.toString() + ".yml");
                    YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);
                    if (slot == 23) {
                        // Đọc và cập nhật trạng thái "open" trong file YAML
                        boolean isOpen = config.getBoolean("shops.open", false); // Mặc định là false
                        config.set("shops.open", !isOpen); // Đảo ngược trạng thái open
                        try {
                            config.save(playerFile);
                        } catch (IOException ex) {
                            ex.printStackTrace();
                        }

                        // Cập nhật lại lore của item
                        ItemMeta meta = clickedItem.getItemMeta();
                        List<String> lore = meta.getLore();
                        if (lore != null) {
                            // Tìm và cập nhật dòng lore "Trạng thái shop: ..."
                            for (int i = 0; i < lore.size(); i++) {
                                if (lore.get(i).startsWith(ChatColor.GRAY + "Trạng thái shop: ")) {
                                    String status = isOpen ? ChatColor.RED + "Đóng" : ChatColor.GREEN + "Mở";
                                    lore.set(i, ChatColor.GRAY + "Trạng thái shop: " + status);
                                    break;
                                }
                            }
                            meta.setLore(lore);
                            clickedItem.setItemMeta(meta);
                        }

                        // Cập nhật lại item trong GUI
                        inventoryClick.setItem(slot, clickedItem);

                        //player.sendMessage(ChatColor.GREEN + "Updated shop status to " + (isOpen ? "Mở" : "Đóng") + ".");
                    }

                    if (slot == 22){
                        double playerMoney = PlayerDataManager.getPlayerMoney(player);
                        double bankPrice = config.getDouble("shops.bank", 0.0);
                        double tongTien = playerMoney + bankPrice;

                        PlayerDataManager.setPlayerMoney(player, tongTien);
                        config.set("shops.bank", 0);
                        try {
                            config.save(playerFile);
                        } catch (IOException ex) {
                            ex.printStackTrace();
                        }
                        ShopGui.openShopGui(player, marketplaceDir);
                        player.sendMessage("Bạn đã rút " + bankPrice + "$ về tài khoản cá nhân của bạn");
                    }

                    if (isValidSlot){
                        // Gọi hàm để chuyển item từ file YAML vào kho chứa của người chơi
                        String itemPath = "shops.items." + slot + ".item";
                        moveItemToPlayerInventory(player, playerFile, itemPath);

                        // Xóa item khỏi GUI của shop
                        inventoryClick.setItem(slot, new ItemStack(Material.AIR));

                        player.sendMessage(ChatColor.GREEN + "Moved item to your inventory.");
                    }
                } else {
                    player.sendMessage(ChatColor.RED + "Invalid item in slot.");
                }
            }
        }
    }

    @EventHandler
    public void handleInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        Inventory inventory = event.getInventory();
        String title = event.getView().getOriginalTitle();

        // Chỉ xử lý nếu inventory đóng là của Shop Editor của player
        if (title.equals(player.getName() + "'s Shop Editor")) {
            // Lặp qua các slot cần lưu
            List<Integer> slotsToSave = Arrays.asList(27,28,29,30,31,32,33,34,35,36,37,38,39,40,41,42,43,44,45,46,47,48,49,50,51,52,53);
            for (int slot : slotsToSave) {
                ItemStack item = inventory.getItem(slot);

                // Kiểm tra nếu slot không rỗng
                if (item != null && item.getType() != Material.AIR) {
                    // Lưu item vào file YAML
                    ItemStack itemToSave = removePriceFromLore(item);
                    saveItemToConfig(player, slot, itemToSave);
                } else {
                    // Xóa thông tin của slot khỏi file YAML
                    removeSlotFromConfig(player.getUniqueId().toString(), slot);
                }
            }
        }
    }

    private void saveItemToConfig(Player player, int slot, ItemStack item) {
        // Lấy UUID của player
        UUID playerUUID = player.getUniqueId();

        // Tạo đường dẫn đến file YAML
        File playerFile = new File(marketplaceDir, playerUUID.toString() + ".yml");
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);

        // Lưu item vào file YAML theo kiểu ItemStack
        config.set("shops.items." + slot + ".item", item);

        updateConfigFile(playerFile, config);
    }


    private void removeSlotFromConfig(String UUID, int slot) {
        File playerFile = new File(marketplaceDir, UUID + ".yml");
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);

        config.set("shops.items." + slot, null); // Sử dụng đường dẫn đúng
        updateConfigFile(playerFile, config);
    }

    private void updateConfigFile(File playerFile, YamlConfiguration config) {
        try {
            config.save(playerFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void moveItemToPlayerInventory(Player player, File playerFile, String itemPath) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);
        if (config.contains(itemPath)) {
            ItemStack itemFromConfig = config.getItemStack(itemPath);
            if (itemFromConfig != null && !itemFromConfig.getType().equals(Material.AIR)) {
                HashMap<Integer, ItemStack> excessItems = player.getInventory().addItem(itemFromConfig);
                if (!excessItems.isEmpty()) {
                    // Nếu không đủ chỗ trong kho chứa, thả item ra ngoài
                    player.getWorld().dropItem(player.getLocation(), itemFromConfig);
                    player.sendMessage(ChatColor.RED + "Kho chứa của bạn đã đầy, vật phẩm đã được thả ra ngoài.");
                } else {
                    player.sendMessage(ChatColor.GREEN + "Vật phẩm đã được trả lại vào kho chứa.");
                }
            } else {
                player.sendMessage(ChatColor.RED + "Item from config is null or AIR.");
            }
        } else {
            player.sendMessage(ChatColor.RED + "Item data not found in config.");
        }
    }

    private ItemStack removePriceFromLore(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        List<String> lore = meta.getLore();

        if (lore != null && lore.size() >= 2) {
            // Xoá hai dòng cuối cùng của lore
            lore.remove(lore.size() - 1);
            lore.remove(lore.size() - 1);

            meta.setLore(lore);
            item.setItemMeta(meta);
        }

        return item;
    }

}
