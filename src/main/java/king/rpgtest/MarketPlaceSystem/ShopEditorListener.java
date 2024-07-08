package king.rpgtest.MarketPlaceSystem;

import king.rpgtest.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;

public class ShopEditorListener implements Listener {
    private JavaPlugin plugin;
    private ShopManager shopManager;

    public ShopEditorListener(JavaPlugin plugin, ShopManager shopManager) {
        this.plugin = plugin;
        this.shopManager = shopManager;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        Inventory inventory = event.getClickedInventory();
        ItemStack currentItem = event.getCurrentItem();
        String title = event.getView().getTitle();

        // Kiểm tra xem có phải đang ở trong GUI của Shop Editor không
        if (inventory != null && title.contains("Shop Editor")) {
            event.setCancelled(true); // Ngăn chặn di chuyển item trong inventory

            // Kiểm tra xem item được click có phải là item thật hay không
            if (currentItem != null && currentItem.getType() != Material.AIR) {
                boolean shiftClick = event.isShiftClick();
                boolean rightClick = event.isRightClick();

                // Kiểm tra xem người chơi có phải là owner của shop hay không
                if (isClickingArmorStand(event)) {
                    Location location = player.getLocation();
                    if (shopManager.isShopOwner(player, location)) {
                        // Mở GUI editor khi là owner
                        openShopEditorGUI(player, location);
                    } else {
                        player.sendMessage(ChatColor.RED + "You are not the owner of this shop!");
                    }
                } else {
                    // Xử lý các hành động khác như update giá và xoá item
                    if (shiftClick || rightClick) {
                        shopManager.updatePrice(player, currentItem, shiftClick, rightClick);
                    } else if (event.getClick().isCreativeAction()) {
                        shopManager.removeItem(player, currentItem);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        Inventory inventory = event.getInventory();
        String title = event.getView().getTitle();

        // Lưu các items vào shops.yml khi đóng inventory
        if (inventory != null && title.contains("Shop Editor")) {
            shopManager.saveShopItems(player, inventory);
        }
    }

    private boolean isClickingArmorStand(InventoryClickEvent event) {
        ItemStack clickedItem = event.getCurrentItem();
        return clickedItem != null && clickedItem.getType() == Material.ARMOR_STAND;
    }

    private void openShopEditorGUI(Player player, Location location) {
        // Tạo một inventory với 9 slot (ví dụ)
        Inventory gui = Bukkit.createInventory(null, 9, ChatColor.GREEN + "Shop Editor");

        // Đưa các item vào trong GUI
        ItemStack priceItem = createItem(Material.DIAMOND, ChatColor.YELLOW + "Edit Price", "Click to edit the price");
        ItemStack removeItem = createItem(Material.REDSTONE, ChatColor.RED + "Remove Item", "Click to remove the item");

        gui.setItem(3, priceItem); // Đặt item chỉnh sửa giá ở slot 3
        gui.setItem(5, removeItem); // Đặt item xoá ở slot 5

        // Mở inventory này cho người chơi
        player.openInventory(gui);
    }

    private ItemStack createItem(Material material, String displayName, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(displayName);
        meta.setLore(Arrays.asList(lore));
        item.setItemMeta(meta);
        return item;
    }

}
