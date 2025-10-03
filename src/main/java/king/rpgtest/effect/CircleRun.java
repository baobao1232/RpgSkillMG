package king.rpgtest.effect;

import king.rpgtest.Main;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.scheduler.BukkitRunnable;

public class CircleRun {
    public static void drawFastCircle(Location center, double radius, int points, Color color) {
        new BukkitRunnable() {
            int step = 0;

            @Override
            public void run() {
                if (step >= points) {
                    cancel(); // hoàn thành vòng thì dừng
                    return;
                }

                double angle = 2 * Math.PI * step / points;
                double x = Math.cos(angle) * radius;
                double z = Math.sin(angle) * radius;

                Location particleLoc = center.clone().add(x, 0, z);
                Particle.DustOptions dust = new Particle.DustOptions(color, 1.5f);
                center.getWorld().spawnParticle(Particle.REDSTONE, particleLoc, 1, 0, 0, 0, 0, dust);

                step++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // mỗi tick vẽ 1 điểm
    }

}
