package king.rpgtest.Class.HiepKhach;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import java.util.HashMap;
import java.util.UUID;

public class HiepKhachListener implements Listener {

    // HashMap để lưu thời gian đánh cuối cùng của mỗi người chơi
    private final HashMap<UUID, Long> attackTimestamps = new HashMap<>();
    private final double baseCooldown = 3.0; // Thời gian cooldown

    @EventHandler
    public void onHiepKhachAtk(EntityDamageByEntityEvent event) {
        if(event.getDamager() instanceof Player){
            Player player = (Player) event.getDamager();
            UUID playerUUID = player.getUniqueId();

            long currentTime = System.currentTimeMillis();
            double atkCooldown = PlayerDataManager.getAttackCooldown(player,baseCooldown);

            if(attackTimestamps.containsKey(playerUUID)){
                long lastATK = attackTimestamps.get(playerUUID);
                if (currentTime - lastATK < atkCooldown * 1000){
                    event.setCancelled(true);
                    //player.sendMessage("Vui lòng đợi");
                    return;
                }
            }
            
            attackTimestamps.put(playerUUID, currentTime);
            //player.sendMessage("Bạn đã tấn công");
        }
    }
}
