package king.rpgtest.BacThayPhaoSung;

import king.rpgtest.Main;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.UUID;

public class BacThayPhaoSungListener implements Listener {

    private HashMap<UUID, Boolean> canShoot = new HashMap<>();

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        UUID playerUUID = player.getUniqueId();

        // Kiểm tra nếu người chơi cầm cung và click chuột trái
        if (item.getType() == Material.BOW && event.getAction().name().contains("LEFT_CLICK")) {
            if (canShoot.getOrDefault(playerUUID, true)) {
                // Tạo một mũi tên mới
                Arrow arrow = player.launchProjectile(Arrow.class);

                // Tạo hiệu ứng particles loại FLAME tại vị trí mũi tên
                Vector direction = arrow.getVelocity().normalize();
                Vector offset = direction.multiply(-0.5); // Đặt offset từ vị trí mũi tên
                player.getWorld().spawnParticle(org.bukkit.Particle.FLAME, arrow.getLocation().add(offset), 5, 0.1, 0.1, 0.1, 0.01);

                // Đặt trạng thái bắn là false
                canShoot.put(playerUUID, false);

                // Bắt đầu một buổi đếm ngược 1 giây
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        // Đặt lại trạng thái bắn là true sau 1 giây
                        canShoot.put(playerUUID, true);
                    }
                }.runTaskLater(Main.getPlugin(), 20L); // Chạy sau 1 giây
            }
        }

        // Kiểm tra nếu người chơi cầm cung và click chuột phải
        if (item.getType() == Material.BOW && event.getAction().name().contains("RIGHT_CLICK")) {
            event.setCancelled(true); // Hủy sự kiện chuột phải
        }
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        // Xoá mũi tên
        event.getEntity().remove();

        // Tạo hiệu ứng particles nổ
        event.getEntity().getWorld().spawnParticle(org.bukkit.Particle.EXPLOSION_LARGE, event.getEntity().getLocation(), 1);
    }

    @EventHandler
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if (event.getEntity() instanceof Arrow) {
            Arrow arrow = (Arrow) event.getEntity();
            Player shooter = (Player) arrow.getShooter();

            // Bắt đầu một task đếm khoảng cách di chuyển của mũi tên
            new BukkitRunnable() {
                double distance = 0;
                @Override
                public void run() {
                    if (arrow.isValid()) {
                        distance += arrow.getVelocity().length();
                        if (distance > 15) {
                            arrow.remove(); // Xoá mũi tên nếu đã vượt quá 10m
                            cancel(); // Dừng task
                        }
                    } else {
                        cancel(); // Dừng task nếu mũi tên không còn hợp lệ
                    }
                }
            }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Chạy task mỗi tick (1/20 giây)
        }
    }


}
