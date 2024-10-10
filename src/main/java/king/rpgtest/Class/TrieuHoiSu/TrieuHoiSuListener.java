package king.rpgtest.Class.TrieuHoiSu;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.HashMap;
import java.util.Map;

public class TrieuHoiSuListener implements Listener {

//    private final Map<Wolf, Player> wolfSummons = new HashMap<>();
//
//    // Phương thức để thêm sói và chủ vào danh sách
//    public void addSummon(Wolf wolf, Player owner) {
//        wolfSummons.put(wolf, owner);
//    }
//
//    public void removeSummon(Wolf wolf) {
//        wolfSummons.remove(wolf);
//    }
//    // Khi người chơi tấn công, sói sẽ tấn công mục tiêu của người chơi
//    @EventHandler
//    public void onPlayerAttack(EntityDamageByEntityEvent event) {
//        if (event.getDamager() instanceof Player) {
//            Player player = (Player) event.getDamager();
//            Entity target = event.getEntity();
//            if (target instanceof LivingEntity) {
//                LivingEntity livingTarget = (LivingEntity) target;
//                wolfSummons.forEach((wolf, owner) -> {
//                    if (player.equals(owner)) {
//                        wolf.setTarget(livingTarget);  // Chỉ định mục tiêu là LivingEntity
//                    }
//                });
//            }
//        }
//    }
//
//    // Khi có ai tấn công người chơi, sói sẽ bảo vệ
//    @EventHandler
//    public void onPlayerAttacked(EntityDamageByEntityEvent event) {
//        if (event.getEntity() instanceof Player) {
//            Player player = (Player) event.getEntity();
//            Entity damager = event.getDamager();
//            if (damager instanceof LivingEntity) {
//                LivingEntity livingDamager = (LivingEntity) damager;
//                wolfSummons.forEach((wolf, owner) -> {
//                    if (player.equals(owner)) {
//                        wolf.setTarget(livingDamager);  // Chỉ định kẻ tấn công là LivingEntity
//                    }
//                });
//            }
//        }
//    }
//
//    // Sói nhắm mục tiêu (có thể thêm logic tùy theo ý muốn)
//    @EventHandler
//    public void onWolfTarget(EntityTargetLivingEntityEvent event) {
//        if (event.getEntity() instanceof Wolf) {
//            Wolf wolf = (Wolf) event.getEntity();
//            if (wolfSummons.containsKey(wolf)) {
//                // Logic nếu cần
//            }
//        }
//    }
//
//    @EventHandler
//    public void onPlayerMove(PlayerMoveEvent event) {
//        Player player = event.getPlayer();
//        wolfSummons.forEach((wolf, owner) -> {
//            if (player.equals(owner)) {
//                wolf.teleport(player.getLocation()); // Di chuyển sói về vị trí của người chơi
//            }
//        });
//    }
//
//    @EventHandler
//    public void onPlayerDeath(EntityDeathEvent event) {
//        if (event.getEntity() instanceof Player) {
//            Player player = (Player) event.getEntity();
//            wolfSummons.forEach((wolf, owner) -> {
//                if (player.equals(owner)) {
//                    wolf.remove(); // Xóa sói
//                }
//            });
//        }
//    }
//
//    @EventHandler
//    public void onWolfDamage(EntityDamageByEntityEvent event) {
//        if (event.getDamager() instanceof Wolf) {
//            Wolf wolf = (Wolf) event.getDamager();
//            if (wolfSummons.containsKey(wolf)) {
//                // Điều chỉnh sát thương tại đây
//                // Giả sử bạn muốn sát thương là 4 (2 trái tim)
//                double customDamage = 4.0;
//                event.setDamage(customDamage);
//            }
//        }
//    }
}
