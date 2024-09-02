package king.rpgtest.Class.MucSu;

import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class MucSuListener implements Listener {
    public static Color mucSu_Color = Color.fromRGB(254, 253, 167);

//    @EventHandler
//    public void onMucSuTanCong(EntityDamageByEntityEvent event) {
//        if (event.getDamager() instanceof Player) {
//            Player player = (Player) event.getDamager();
//
//            // Kiểm tra class của người chơi
//            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
//            if (playerData != null && playerData.getCLASS().equalsIgnoreCase("MUCSU")) {
//
//                // Kiểm tra nếu vật phẩm trên tay là iron_hoe
//                if (player.getInventory().getItemInMainHand().getType() == Material.IRON_HOE) {
//
//                    // Lấy thực thể bị tấn công
//                    Entity entity = event.getEntity();
//
//                    // Kiểm tra nếu thực thể bị tấn công là LivingEntity (có thể nhận sát thương)
//                    if (entity instanceof LivingEntity) {
//                        LivingEntity livingEntity = (LivingEntity) entity;
//
//                        // Lấy danh sách các thành viên trong party của người chơi
//                        List<Player> partyMembers = PartyManager.getPartyMembers(player);
//
//                        // Kiểm tra nếu thực thể bị tấn công là thành viên trong party
//                        if (livingEntity instanceof Player && partyMembers.contains(livingEntity)) {
//                            event.setCancelled(true); // Ngăn không cho thực thể nhận sát thương
//                            return; // Kết thúc xử lý sự kiện
//                        }
//
//                        // Lấy chỉ số AP của người chơi
//                        int playerAP = playerData.getStats().getAP();
//
//                        // Lấy sát thương gốc của iron_hoe
//                        double baseDamage = event.getDamage(); // Lấy sát thương gốc từ sự kiện
//                        double finalDamage = PlayerDataManager.getPlayerDamage(player, baseDamage, livingEntity);
//
//                        // Áp dụng sát thương mới
//                        event.setDamage(finalDamage);
//                    }
//                }
//            }
//        }
//    }
}
