package king.rpgtest;

import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ClassListener implements Listener {
    private static final ItemStack WARRIOR_WEAP = new ItemStack(Material.IRON_SWORD);
    @EventHandler
    public void onWarriorWeap(PlayerInteractEvent event){
        Player player = event.getPlayer();
        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        if(itemInHand.isSimilar(WARRIOR_WEAP) && event.getAction().equals(Action.LEFT_CLICK_AIR)){

            if(!player.hasPermission("rpg.class.warrior")){
                player.sendMessage("Ban deo phai chien binh nha");
                return;
            }

        }

    }
    @EventHandler
    public void onExpChange(PlayerExpChangeEvent event) {
        Player player = event.getPlayer();
        int expReceived = event.getAmount();

        // Gọi phương thức addExpToPlayer để cập nhật cache của người chơi với EXP mới nhận được
        PlayerDataManager.addExpToPlayer(player.getUniqueId(), expReceived);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        // Lấy danh sách item mà người chơi sẽ mất khi chết
        for (ItemStack item : event.getDrops()) {
            // Kiểm tra xem item rơi có nằm trong khoảng từ slot 3 đến 8 của hotbar không
            if (event.getEntity().getInventory().getHeldItemSlot() > 2 && event.getEntity().getInventory().getHeldItemSlot() < 9) {
                event.getDrops().remove(item); // Xóa item khỏi danh sách rơi
            }
        }
    }

    /*@EventHandler
    public void onPlayerPickupItem(PlayerPickupItemEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem().getItemStack();

        int inventorySlots = player.getInventory().getSize();

        // Kiểm tra xem slot mà người chơi đang cầm có nằm trong hotbar không (0-8)
        if (inventorySlots >= 9 && player.getInventory().getHeldItemSlot() < 9) {
            // Hủy sự kiện lụm item
            event.setCancelled(true);

            // Kiểm tra xem inventory đã đầy chưa
            Inventory playerInventory = player.getInventory();
            if (playerInventory.firstEmpty() != -1) {
                // Nếu chưa đầy, thêm item vào inventory
                playerInventory.addItem(item);
                event.getItem().remove(); // Loại bỏ item từ thế giới
            } else {
                // Nếu inventory đã đầy, gửi thông báo cho người chơi
                player.sendMessage("Inventory của bạn đã đầy. Không thể nhận thêm item.");
            }
        }
    }*/
}
