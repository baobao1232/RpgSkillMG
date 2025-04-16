package king.rpgtest.Class.PhapSuNguyenTo;

import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastManager;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Random;

public class PhapSuNguyenToListener implements Listener {
    private static final int BASE_DAMAGE = 1;
    private boolean canShoot = true;
    public static Color phapsu_Color = Color.fromRGB(3, 252, 169);
    public static net.md_5.bungee.api.ChatColor phapsu_color_chat = net.md_5.bungee.api.ChatColor.of("#03fca9");

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onLeftClick(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) return;
        if (!(event.getEntity() instanceof LivingEntity)) return;

        Player player = (Player) event.getDamager();
        LivingEntity target = (LivingEntity) event.getEntity();
        ItemStack itemInHand = player.getInventory().getItemInMainHand();
        String playerClass = PlayerDataManager.getPlayerClass(player);
        // Kiểm tra nếu đang cầm WOODEN_HOE
        if (itemInHand.getType() == Material.WOODEN_HOE && playerClass.equals("PHAPSUNGUYENTO")) {
            double distance = player.getLocation().distance(target.getLocation());
            if (distance <= 5) {
                event.setCancelled(true);
               // player.sendMessage(ChatColor.RED + "Bạn không thể đánh cận chiến bằng gậy phép!");
            }
        }
    }

    @EventHandler
    public void onMageListener(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        String playerClass = PlayerDataManager.getPlayerClass(player);

        // Chỉ xử lý nếu là PHAPSUNGUYENTO
        if (!playerClass.equalsIgnoreCase("PHAPSUNGUYENTO")) return;

        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        // Nếu là vũ khí và click trái thì huỷ
        if (ItemManager.isWeapon(itemInHand) && event.getAction().isLeftClick()) {
            event.setCancelled(true);
            return;
        }

        // Nếu là vũ khí và click phải thì bắt đầu xử lý
        if (ItemManager.isWeapon(itemInHand) && event.getAction() == Action.RIGHT_CLICK_AIR) {

            if (!ItemManager.checkAndWarn(player, itemInHand)) return;

            if (CastManager.isCasting(player.getName())) {
                event.setCancelled(true);
                return;
            }

            if (canShoot) {
                AttackMage(player);
                player.swingMainHand();
                canShoot = false;

                double cooldownSeconds = PlayerDataManager.getAttackCooldown(player, 3.0);
                long cooldownTicks = (long) (cooldownSeconds * 20);

                new BukkitRunnable() {
                    @Override
                    public void run() {
                        canShoot = true;
                    }
                }.runTaskLater(Main.getPlugin(), cooldownTicks);
            }
        }
    }


    private void AttackMage(Player player) {
        Location location = player.getEyeLocation();
        Vector direction = location.getDirection().normalize();

        new BukkitRunnable() {
            private int ticks = 0;
            private final double speed = 1.5;
            private final double distance = 15;
            private final double amplitude = 0.3; // Biên độ dao động
            private final Random random = new Random();

            @Override
            public void run() {
                if (ticks * speed >= distance) {
                    this.cancel();
                    return;
                }

                // Vị trí particle cơ bản
                Location particleLocation = location.clone().add(direction.clone().multiply(speed * ticks));

                // Thêm dao động rập rềnh (random)
                double offsetY = amplitude * (random.nextDouble() - 0.5); // Random lên xuống nhỏ
                particleLocation.add(0, offsetY, 0);

                // Hiển thị particles redstone với màu tím
                player.getWorld().spawnParticle(Particle.REDSTONE, particleLocation, 10, new Particle.DustOptions(phapsu_Color, 1));

                // Kiểm tra va chạm với block
//                if (particleLocation.getBlock().getType() != Material.AIR) {
//                    // Hiển thị particles nổ nhỏ tại điểm va chạm
//                    player.getWorld().spawnParticle(Particle.SPELL_WITCH, particleLocation, 1);
//                    this.cancel();
//                    return;
//                }

                // Kiểm tra va chạm với entity
                for (Entity entity : particleLocation.getWorld().getNearbyEntities(particleLocation, 0.5, 0.5, 0.5)) {
                    if (entity instanceof LivingEntity && !entity.equals(player)) {
                        LivingEntity target = (LivingEntity) entity; // Ép kiểu sang LivingEntity

                        // Tính toán sát thương
                        double damage = PlayerDataManager.getPlayerDamage(player, BASE_DAMAGE, target);
                        SkillManager.gaydmgSkill(player, target, (int) damage);

                        // Thêm knockback
                        Vector knockback = target.getLocation().toVector().subtract(player.getLocation().toVector()).normalize();
                        knockback.multiply(0.5); // Điều chỉnh lực knockback
                        knockback.setY(0.3); // Tăng knockback theo trục Y
                        target.setVelocity(knockback);

                        // Hiển thị hologram sát thương
                        BigDecimal bdDamage = BigDecimal.valueOf(damage);
                        bdDamage = bdDamage.setScale(1, RoundingMode.HALF_UP);
                        int intbdDamage = bdDamage.intValue();
                        PlayerDataManager.showHologram(target, "attack", intbdDamage);
                        ItemManager.setDurabilityItem(player, player.getItemInHand());
                        this.cancel();
                        return;
                    }
                }


                ticks++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L);
    }

}
