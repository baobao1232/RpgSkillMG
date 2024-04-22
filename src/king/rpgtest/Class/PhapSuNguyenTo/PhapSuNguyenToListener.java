package king.rpgtest.Class.PhapSuNguyenTo;

import king.rpgtest.Main;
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
        // Lấy vị trí và hướng nhìn của người chơi
        Location location = player.getEyeLocation();
        Vector direction = location.getDirection().multiply(0.8); // Hướng di chuyển của cục lửa

        // Tạo ra cục lửa di chuyển đi thẳng từ vị trí của người chơi
        Fireball fireball = player.getWorld().spawn(location, Fireball.class);
        fireball.setDirection(direction);
        fireball.setShooter(player);
        fireball.setYield(0); // Không gây nổ
        fireball.setIsIncendiary(false); // Không tạo lửa

        // Đặt sát thương tùy chỉnh
        fireball.setMetadata("customDamage", new FixedMetadataValue(Main.getPlugin(), BASE_DAMAGE));
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();
        if (projectile instanceof Fireball) {
            // Loại bỏ cục lửa khi va chạm với block hoặc entity
            projectile.remove();
        }
    }

    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        Entity damager = event.getDamager();
        if (damager instanceof Fireball && damager.hasMetadata("customDamage")) {
            // Lấy sát thương tùy chỉnh từ metadata
            int damage = damager.getMetadata("customDamage").get(0).asInt();
            // Áp dụng sát thương tùy chỉnh vào entity
            if (event.getEntity() instanceof LivingEntity) {
                LivingEntity target = (LivingEntity) event.getEntity();
                target.damage(damage);
            }
        }
    }
}
