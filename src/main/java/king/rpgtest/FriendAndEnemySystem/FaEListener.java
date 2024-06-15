package king.rpgtest.FriendAndEnemySystem;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;


public class FaEListener implements Listener {

    @EventHandler
    public void ClickGuiBanBe(InventoryClickEvent event){
        Player player = (Player) event.getWhoClicked();
        Inventory inventoryClick = event.getClickedInventory();
        String title = event.getView().getTitle();

        if (inventoryClick != null && title.contains("Danh sách bạn bè")) {
            event.setCancelled(true);
        }
    }

}
