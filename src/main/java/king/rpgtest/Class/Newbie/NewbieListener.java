package king.rpgtest.Class.Newbie;

import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class NewbieListener implements Listener {

    @EventHandler
    public void onNewbieAttack(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player && event.getEntity() instanceof Player) {
            Player damager = (Player) event.getDamager();
            Player target = (Player) event.getEntity();
            String damagerClass = PlayerDataManager.getplayerCLASS(damager);
            String targetClass = PlayerDataManager.getplayerCLASS(target);

            // Kiểm tra nếu cả hai player đều có class là "NEWBIE"
            if (damagerClass.contains("NEWBIE") && targetClass.contains("NEWBIE")) {
                event.setCancelled(true); // Hủy sự kiện tấn công
                damager.sendMessage("Bạn không thể tấn công người chơi khác khi đang là NEWBIE!");
            }
        }
    }
}
