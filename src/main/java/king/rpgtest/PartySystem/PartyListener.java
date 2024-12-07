package king.rpgtest.PartySystem;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class PartyListener implements Listener {

    private final PartyManager partyManager;

    public PartyListener(PartyManager partyManager) {
        this.partyManager = partyManager;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getOriginalTitle();
        Inventory clickedInventory = event.getClickedInventory();

        if (clickedInventory != null && title.contains("Party Info")) {
            event.setCancelled(true); // Huỷ sự kiện khi người chơi cầm một item trong GUI Party Info

            if (partyManager.isPartyLeader(player)) {
                ItemStack clickedItem = event.getCurrentItem();
                if (clickedItem != null && clickedItem.hasItemMeta()) {
                    ItemMeta meta = clickedItem.getItemMeta();
                    if (meta != null && meta.hasDisplayName()) {
                        String itemName = meta.getDisplayName();
                        if (itemName != null && itemName.startsWith(ChatColor.YELLOW + "Leader: ")) {
                            // Xoá player khỏi party khi nhấp chuột phải
                            if (event.isRightClick()) {
                                String playerName = itemName.substring(ChatColor.YELLOW.toString().length() + "Leader: ".length()).split(" ")[0];
                                Player memberToRemove = player.getServer().getPlayerExact(playerName);

                                // Kiểm tra nếu người chơi cố gắng kick chính mình
                                if (memberToRemove != null && !memberToRemove.equals(player)) {
                                    partyManager.kickPlayerFromParty(player, memberToRemove);
                                } else {
                                    // Thông báo cho người chơi biết rằng họ không thể tự kick mình
                                    player.sendMessage(ChatColor.RED + "Bạn không thể tự kick mình khỏi nhóm.");
                                }
                            }
                        }
                    }
                }
            }

            if(event.getRawSlot() == 8){
                player.closeInventory();
            }
        }

        if (clickedInventory != null && title.contains("Party List")) {
            event.setCancelled(true);
        }
    }

//    @EventHandler
//    public void onEntityDamage(EntityDamageByEntityEvent event) {
//        if (event.getDamager() instanceof Player && event.getEntity() instanceof Player) {
//            Player attacker = (Player) event.getDamager();
//            Player victim = (Player) event.getEntity();
//
//            // Kiểm tra xem cả hai người chơi đều là thành viên của cùng một nhóm
//            if (partyManager.arePlayersInSameParty(attacker, victim)) {
//                // Ngăn chặn việc tấn công nếu cả hai là thành viên của cùng một nhóm
//                event.setCancelled(true);
//                attacker.sendMessage(ChatColor.RED + "Bạn không thể tấn công thành viên của cùng một nhóm.");
//            }
//        }
//    }

}
