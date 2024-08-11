package king.rpgtest.Class.PhapSuNguyenTo;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class PhapSuNguyenToListener implements Listener {
    private static final int BASE_DAMAGE = 5;
    private static final ItemStack WOODEN_SWORD = new ItemStack(Material.WOODEN_SWORD);
    private boolean canShoot = true;


    @EventHandler
    public void onMageListener(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        // Kiểm tra nếu người chơi đang cầm wooden sword và click chuột trái
        if (itemInHand.isSimilar(WOODEN_SWORD) && event.getAction() == Action.LEFT_CLICK_AIR) {
            // Kiểm tra quyền của người chơi
            if (!player.hasPermission("rpg.class.mage")) {
                player.sendMessage(ChatColor.RED + "Bạn không có quyền sử dụng kiếm này.");
                return; // Dừng thực thi nếu không có quyền
            }

            // Kiểm tra xem có thể bắn hay không
            if (canShoot) {
                // Gọi hàm để thực hiện đánh thường của phù thủy
                AttackMage(player);
                canShoot = false; // Đặt biến là false để ngăn không cho bắn liên tục
                // Khởi động một nhiệm vụ đợi 2 giây trước khi cho phép bắn tiếp theo
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        canShoot = true; // Sau 2 giây, đặt biến là true để cho phép bắn tiếp theo
                    }
                }.runTaskLater(Main.getPlugin(), 40L); // 40 ticks tương ứng với 2 giây
            } else {
                player.sendMessage(ChatColor.RED + "Vui lòng chờ trước khi bắn lại.");
            }
        }
    }

    private void AttackMage(Player player) {
        Location location = player.getEyeLocation();
        Vector direction = location.getDirection().normalize();

        new BukkitRunnable() {
            private int ticks = 0;
            private final double speed = 0.8;
            private final double distance = 10;
            private final double basedamage = 1.0;

            @Override
            public void run() {
                if (ticks * speed >= distance) {
                    this.cancel();
                    return;
                }

                Location particleLocation = location.clone().add(direction.clone().multiply(speed * ticks));

                // Spawn flame particles
                player.getWorld().spawnParticle(Particle.FLAME, particleLocation, 0);

                // Kiểm tra va chạm với block
                if (particleLocation.getBlock().getType() != Material.AIR) {
                    // Spawn explosion particles at collision point
                    player.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, particleLocation, 1);

                    this.cancel();
                    return;
                }

                // Kiểm tra va chạm với entity
                for (Entity entity : particleLocation.getWorld().getNearbyEntities(particleLocation, 1.0, 1.0, 1.0)) {
                    if (entity instanceof LivingEntity && !entity.equals(player)) {
                        double damage = PlayerDataManager.getPlayerDamage(player, basedamage);
                        ((LivingEntity) entity).damage(damage);

                        // Spawn explosion particles at collision point
                        player.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, particleLocation, 1);
                        BigDecimal bdDamage = BigDecimal.valueOf(damage);
                        bdDamage = bdDamage.setScale(1, RoundingMode.HALF_UP);
                        PlayerDataManager.showHologram(entity, "§c-" + bdDamage.toString());
                        this.cancel();
                        return;
                    }
                }

                ticks++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L);
    }

//    @EventHandler
//    public void onProjectileHit(ProjectileHitEvent event) {
//        Projectile projectile = event.getEntity();
//        if (projectile instanceof Fireball) {
//            // Loại bỏ cục lửa khi va chạm với block hoặc entity
//            projectile.remove();
//        }
//    }
//
//    @EventHandler
//    public void onEntityDamage(EntityDamageByEntityEvent event) {
//        Entity damager = event.getDamager();
//        if (damager instanceof Fireball && damager.hasMetadata("customDamage")) {
//            // Lấy sát thương tùy chỉnh từ metadata
//            int damage = damager.getMetadata("customDamage").get(0).asInt();
//            // Áp dụng sát thương tùy chỉnh vào entity
//            if (event.getEntity() instanceof LivingEntity) {
//                LivingEntity target = (LivingEntity) event.getEntity();
//                target.damage(damage);
//            }
//        }
//    }
}
