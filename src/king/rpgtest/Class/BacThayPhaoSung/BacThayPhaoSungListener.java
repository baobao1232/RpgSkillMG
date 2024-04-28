package king.rpgtest.Class.BacThayPhaoSung;

import king.rpgtest.Class.BacThayPhaoSung.Skills.BatKich;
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
        if (item.getType() == Material.BOW && event.getAction().name().contains("LEFT_CLICK")) {
            String nameClass = playerData.getCLASS();
            if(nameClass.equalsIgnoreCase("BACTHAYPHAOSUNG")){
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
            }else{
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
        if (event.getEntity() instanceof Arrow) {
            Arrow arrow = (Arrow) event.getEntity();
            Player shooter = (Player) arrow.getShooter();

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

    @EventHandler
    public void onProjectileHit(EntityDamageByEntityEvent event) {
        Entity damagerEntity = event.getDamager();
        Entity targetEntity = event.getEntity();

        if (damagerEntity instanceof Arrow) {
            Arrow arrow = (Arrow) damagerEntity;

            if (arrow.getShooter() instanceof Player) {
                Player shooter = (Player) arrow.getShooter();
                UUID shooterUUID = shooter.getUniqueId();

                // Lấy dữ liệu của người chơi từ PlayerDataManager
                PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(shooterUUID);
                if (playerData != null) {
                    int playerSTR = playerData.getStats().getSTR();
                    int playerDEX = playerData.getStats().getDEX();
                    int damage = playerSTR * 2;
                    int entityDEF = 0; // Giả sử DEF của mục tiêu là 0 ban đầu

                    // Kiểm tra nếu đối tượng bị bắn là một người chơi
                    if (targetEntity instanceof Player) {
                        Player targetPlayer = (Player) targetEntity;
                        PlayerData targetPlayerData = PlayerDataManager.getPlayerDataCache().get(targetPlayer.getUniqueId());
                        if (targetPlayerData != null) {
                            entityDEF = targetPlayerData.getStats().getDEF();
                        }
                        int totalDamage = PlayerUntil.critPlayer(playerSTR, playerDEX, damage, entityDEF);
                        shooter.sendMessage("Bạn đã gây " + totalDamage + " sát thương lên đối phương");
                        ((LivingEntity) targetEntity).damage(totalDamage); // Thay đổi giá trị này thành sát thương mong muốn
                    } else if (targetEntity instanceof LivingEntity) {
                        // Đối tượng không phải là người chơi, sử dụng hàm critMob
                        int totalDamage = PlayerUntil.critMob(playerSTR, playerDEX, damage);
                        shooter.sendMessage("Bạn đã gây " + totalDamage + " sát thương lên đối thủ");
                        ((LivingEntity) targetEntity).damage(totalDamage); // Thay đổi giá trị này thành sát thương mong muốn
                    }
                }
            }
        }
    }


    @EventHandler
    public void onBatKich(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Arrow) {
            Arrow arrow = (Arrow) event.getDamager();
            if (arrow.getShooter() instanceof Player) {
                // Nếu mũi tên do người chơi bắn
                Player shooter = (Player) arrow.getShooter();
                // Kiểm tra xem mũi tên này có được tạo từ skill "Bạt Kích" không
                if (BatKich.isBatkichArrow(arrow)) {
                    arrow.remove();
                    // Lấy giá trị damage từ kỹ năng "Bạt Kích"
                    int damage = BatKich.getDamageForBatkich();
                    // Gọi phương thức xử lý sự kiện từ class BacThayPhaoSungSkills
                    BatKich.handleBatkichEvent(shooter, event.getEntity(), damage);
                }
            }
        }
    }

}
