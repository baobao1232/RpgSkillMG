package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class VongQuangDien extends Skill {

    public VongQuangDien(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }

    private final int damage = super.getDamage();
    private final int levelreq = super.getLevelRequired();
    private final int cooldown = super.getCooldown();
    private final int mana = super.getMana();
    private final String getclass = super.getclassNAME();
    private final String name = super.getName();
    private final int level = super.getLevel();
    private final int maxlevel = super.getmaxLevel();

    public void use(Player player) {
        int duration = 20 * 20; // 20 giây
        int radius = 3; // Bán kính của vòng particles
        int particlesCount = 20; // Số lượng particles tạo ra

        new BukkitRunnable() {
            double angle = 0;
            int ticks = 0;

            @Override
            public void run() {
                if (ticks >= duration || player.isDead() || !player.isOnline()) {
                    cancel();
                    return;
                }

                Location center = player.getLocation();
                World world = player.getWorld();

                // Tạo particles xung quanh người chơi
                for (int i = 0; i < particlesCount; i++) {
                    double radians = Math.toRadians(angle + i * (360.0 / particlesCount));
                    double x = center.getX() + radius * Math.cos(radians);
                    double z = center.getZ() + radius * Math.sin(radians);

                    Location particleLocation = new Location(world, x, center.getY(), z);
                    world.spawnParticle(Particle.ELECTRIC_SPARK, particleLocation, 1); // Tạo một particle
                }

                // Gây sát thương cho các sinh vật trong bán kính vòng particles
                for (Entity entity : player.getNearbyEntities(radius, radius, radius)) {
                    if (entity instanceof LivingEntity && !(entity instanceof Player) && entity.getLocation().distance(center) <= radius) {
                        ((LivingEntity) entity).damage(damage); // Gây sát thương
                        Vector direction = entity.getLocation().toVector().subtract(center.toVector()).normalize().multiply(1.0);
                        direction.setY(0.8); // Hất ngược lên
                        entity.setVelocity(direction);
                    }
                }

                angle += 10; // Tăng giá trị của góc để particles chạy quanh vòng
                ticks++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Lặp lại mỗi tick
    }
}
