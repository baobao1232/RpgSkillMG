package king.rpgtest.ItemSystem.ItemUpdate;

import king.rpgtest.ItemSystem.ItemManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;

public class ItemUpdateListener implements Listener {
    private final ItemManager itemManager;

    public ItemUpdateListener(ItemManager itemManager){
        this.itemManager = itemManager;
    }
    //TODO:: lam tiep cuong hoa nha
    @EventHandler
    public void GuiCuongHoa(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        Inventory clickedInventory = event.getClickedInventory();
        String title = event.getView().getTitle();
        //player.sendMessage("day la 0");
        if (clickedInventory != null && title.contains("Cường Hoá")) {
            //player.sendMessage("Day la 1");
            ItemStack clickedItem = event.getCurrentItem();
            if(itemManager.isWeapon(clickedItem)){
                if(event.getRawSlot() == 3){
                    HashMap<Integer, ItemStack> excessItems = player.getInventory().addItem(clickedItem);
                    if (!excessItems.isEmpty()) {
                        // Nếu không đủ chỗ trong kho chứa, thả item ra ngoài
                        player.getWorld().dropItem(player.getLocation(), clickedItem);
                        player.sendMessage("Kho chứa của bạn đã đầy, vật phẩm đã được thả ra ngoài.");
                    } else {
                        player.sendMessage("Vật phẩm đã được trả lại vào kho chứa.");
                    }
                    clickedInventory.setItem(3, null);
                }else{
                    //player.sendMessage("day la 2");
                    if(clickedItem != null && clickedItem.getType() != Material.AIR) {
                        // Di chuyển item được click lên slot 5 của GUI cường hoá
                        player.getOpenInventory().setItem(3, clickedItem);
                        player.sendMessage("Vật phẩm đã được di chuyển lên slot 4 trong GUI cường hoá.");
                        // Xóa item khỏi vị trí đã click
                        event.setCurrentItem(null);
                    }
                }

            }
        }
    }

    @EventHandler
    public void DongGuiCuongHoa(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        Inventory inventory = event.getInventory();
        String title = event.getView().getTitle();

        if (title.contains("Cường Hoá")) {
            ItemStack item = inventory.getItem(3); // Lấy item từ slot 4
            if (item != null && item.getType() != Material.AIR) {
                // Nếu có item trong slot 4, di chuyển nó vào kho chứa của người chơi
                HashMap<Integer, ItemStack> excessItems = player.getInventory().addItem(item);
                if (!excessItems.isEmpty()) {
                    // Nếu không đủ chỗ trong kho chứa, thả item ra ngoài
                    player.getWorld().dropItem(player.getLocation(), item);
                    player.sendMessage("Kho chứa của bạn đã đầy, vật phẩm đã được thả ra ngoài.");
                } else {
                    player.sendMessage("Vật phẩm đã được trả lại vào kho chứa.");
                }
                // Xóa item từ slot 4 của GUI
                inventory.setItem(3, null);
            }
        }
    }
}
