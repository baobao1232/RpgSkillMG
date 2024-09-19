package king.rpgtest.Class.MucSu;

import king.rpgtest.effect.SlashEffect;
import org.bukkit.Color;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;


public class MucSuListener implements Listener {
    public static Color mucSu_Color = Color.fromRGB(254, 253, 167);

//    @EventHandler
//    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
//        // Kiểm tra nếu người chơi là người tấn công
//        Entity damager = event.getDamager();
//        if (damager instanceof Player) {
//            Player player = (Player) damager;
//
//            // Chỉ chạy hiệu ứng nếu sự kiện không bị hủy và sát thương > 0
//            if (!event.isCancelled() && event.getFinalDamage() > 0) {
//                SlashEffect.ChemKiem(player);
//            }
//        }
//    }
}
