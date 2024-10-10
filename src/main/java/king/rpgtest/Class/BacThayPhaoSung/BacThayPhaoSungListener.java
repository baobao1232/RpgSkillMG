package king.rpgtest.Class.BacThayPhaoSung;

import king.rpgtest.Class.BacThayPhaoSung.Skills.BatKich;
import king.rpgtest.Class.BacThayPhaoSung.Skills.PhaoChongTank;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerUntil;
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
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(playerUUID);

        // Kiểm tra nếu người chơi cầm cung và click chuột trái
        if (item.getType() == Material.CROSSBOW && event.getAction().name().contains("LEFT_CLICK")) {
            if (playerData != null && playerData.getCLASS().equalsIgnoreCase("BACTHAYPHAOSUNG")) {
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
            } else {
                event.setCancelled(true);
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
        if (event.getEntity() instanceof Arrow arrow && arrow.getShooter() instanceof Player shooter) {
            // Tạo hiệu ứng particles loại FLAME tại vị trí mũi tên
            Vector direction = arrow.getVelocity().normalize();
            Vector offset = direction.multiply(-0.5); // Đặt offset từ vị trí mũi tên
            shooter.getWorld().spawnParticle(org.bukkit.Particle.FLAME, arrow.getLocation().add(offset), 5, 0.1, 0.1, 0.1, 0.01);

            // Bắt đầu một task đếm khoảng cách di chuyển của mũi tên
            new BukkitRunnable() {
                double distance = 0;

                @Override
                public void run() {
                    if (arrow.isValid()) {
                        distance += arrow.getVelocity().length();
                        if (distance > 15) {
                            arrow.remove(); // Xoá mũi tên nếu đã vượt quá 15m
                            cancel(); // Dừng task
                        }
                    } else {
                        cancel(); // Dừng task nếu mũi tên không còn hợp lệ
                    }
                }
            }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Chạy task mỗi tick (1/20 giây)
        }
    }

    @EventHandler
    public void onProjectileDamage(EntityDamageByEntityEvent event) {
        Entity damagerEntity = event.getDamager();
        Entity targetEntity = event.getEntity();

        if (damagerEntity instanceof Arrow arrow && arrow.getShooter() instanceof Player shooter) {
            UUID shooterUUID = shooter.getUniqueId();
            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(shooterUUID);

            if (playerData != null) {
                int playerSTR = playerData.getStats().getSTR();
                int playerDEX = playerData.getStats().getDEX();
                int damage = playerSTR * 2;

                int totalDamage = calculateDamage(targetEntity, playerSTR, playerDEX, damage);
                PlayerDataManager.showHologram(targetEntity, "attack", totalDamage);
                ((LivingEntity) targetEntity).damage(totalDamage); // Gây sát thương cho đối tượng
            }
        }
    }

    @EventHandler
    public void onPhaoChongTank(EntityDamageByEntityEvent event){
        if (event.getDamager() instanceof Arrow arrow && arrow.getShooter() instanceof Player shooter){
            if (PhaoChongTank.isPhaochongTankArrow(arrow)){
               arrow.remove();

               int damage = PhaoChongTank.getDamageForPhaochongTank();

               if (damage > 0){
                   PhaoChongTank.handlePhaochongTankEvent(shooter, event.getEntity(), arrow, damage);
               } else {
                   shooter.sendMessage("§cDamage của Pháo Chống Tank chưa được thiết lập.");

               }
            }
        }
    }


    @EventHandler
    public void onBatKich(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Arrow arrow && arrow.getShooter() instanceof Player shooter) {
            // Kiểm tra xem mũi tên này có được tạo từ skill "Bạt Kích" không
            if (BatKich.isBatkichArrow(arrow)) {
                // Xóa mũi tên khỏi thế giới sau khi gây sát thương
                arrow.remove();

                // Lấy damage từ kỹ năng "Bạt Kích"
                int damage = BatKich.getDamageForBatkich();

                // Kiểm tra xem damage có hợp lệ hay không
                if (damage > 0) {
                    // Gọi phương thức xử lý sự kiện từ class BatKich
                    BatKich.handleBatkichEvent(shooter, event.getEntity(), arrow, damage);
                } else {
                    shooter.sendMessage("§cDamage của Bạt Kích chưa được thiết lập.");
                }
            }
        }
    }

    private int calculateDamage(Entity targetEntity, int playerSTR, int playerDEX, int baseDamage) {
        if (targetEntity instanceof Player targetPlayer) {
            return PlayerUntil.crit(playerSTR, playerDEX, baseDamage, targetPlayer);
        } else if (targetEntity instanceof LivingEntity) {
            return PlayerUntil.crit(playerSTR, playerDEX, baseDamage, targetEntity);
        }
        return 0; // Không gây sát thương nếu không phải là LivingEntity
    }
}
