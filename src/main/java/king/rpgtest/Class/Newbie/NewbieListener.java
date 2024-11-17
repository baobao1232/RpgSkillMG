package king.rpgtest.Class.Newbie;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class NewbieListener implements Listener {

    @EventHandler
    public void onNewbieAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player damager)) return;
        if (!(event.getEntity() instanceof Player target)) return;

        // Lấy PlayerData của damager và target
        PlayerData damagerData = PlayerDataManager.getPlayerDataCache().get(damager.getUniqueId());

        // Kiểm tra nếu PlayerData của damager không null và là "NEWBIE"
        if (damagerData == null || !"NEWBIE".equalsIgnoreCase(damagerData.getCLASS())) return;

        // Lấy PlayerData của target
        PlayerData targetData = PlayerDataManager.getPlayerDataCache().get(target.getUniqueId());

        // Kiểm tra nếu PlayerData của target không null và là "NEWBIE"
        if (targetData == null || !"NEWBIE".equalsIgnoreCase(targetData.getCLASS())) return;

        // Hủy sự kiện tấn công
        event.setCancelled(true);
        damager.sendMessage("Bạn không thể tấn công người chơi khác khi đang là NEWBIE!");
    }


}
