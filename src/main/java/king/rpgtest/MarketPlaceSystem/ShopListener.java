package king.rpgtest.MarketPlaceSystem;

import king.rpgtest.ItemSystem.ItemManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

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
            Bukkit.getLogger().info("ArmorStand UUID: " + armorStand.getUniqueId());

            if (shopManager.isOwner(player, armorStand)) {
                ShopGui.openShopGui(player, marketplaceDir);
                player.sendMessage(ChatColor.GREEN + "You are the owner of this shop!");
            } else {
                player.sendMessage(ChatColor.RED + "You are not the owner of this shop!");
            }
        }
    }

    @EventHandler
    public void ClickGuiShopEditor(InventoryClickEvent e) {
        Player player = (Player) e.getWhoClicked();
        String title = e.getView().getTitle();
        Inventory inventory = e.getInventory(); // Sử dụng inventory của GUI, không phải inventory của người chơi
        Inventory inventoryClick = e.getClickedInventory();

        if (title.equals(player.getName() + "'s Shop Editor")) {
            e.setCancelled(true); // Ngăn không cho người chơi di chuyển item trong GUI
            int slot = e.getRawSlot();
            player.sendMessage("Slot: " + slot);
            // Xử lý chỉ khi là right click và trong khoảng slot 10 đến 15
            if (e.getClick().isRightClick() && slot >= 10 && slot <= 15) {
                ItemStack clickedItem = inventoryClick.getItem(slot);
                if (clickedItem != null && !clickedItem.getType().equals(Material.AIR)) {
                    // Lấy UUID của player
                    UUID playerUUID = player.getUniqueId();

                    // Tạo đường dẫn đến file YAML
                    File playerFile = new File(marketplaceDir, playerUUID.toString() + ".yml");
                    String itemPath = "shops.items." + slot + ".item";

                    // Gọi hàm để chuyển item từ file YAML vào kho chứa của người chơi
                    moveItemToPlayerInventory(player, playerFile, itemPath);

                    // Xóa item khỏi GUI của shop
                    inventoryClick.setItem(slot, new ItemStack(Material.AIR));

                    player.sendMessage(ChatColor.GREEN + "Moved item to your inventory.");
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
        String title = event.getView().getTitle();

        // Chỉ xử lý nếu inventory đóng là của Shop Editor của player
        if (title.equals(player.getName() + "'s Shop Editor")) {
            // Lặp qua các slot cần lưu
            List<Integer> slotsToSave = Arrays.asList(10, 11, 12, 13, 14, 15, 19, 20, 21, 22, 23, 24);
            for (int slot : slotsToSave) {
                ItemStack item = inventory.getItem(slot);

                // Kiểm tra nếu slot không rỗng
                if (item != null && item.getType() != Material.AIR) {
                    // Lưu item vào file YAML
                    saveItemToConfig(player, slot, item);
                } else {
                    // Xóa thông tin của slot khỏi file YAML
                    removeSlotFromConfig(player, slot);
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


    private void removeSlotFromConfig(Player player, int slot) {
        UUID playerUUID = player.getUniqueId();
        File playerFile = new File(marketplaceDir, playerUUID.toString() + ".yml");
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
}
