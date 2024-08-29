package king.rpgtest.effect;

import king.rpgtest.Main;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.Color;
import org.bukkit.Particle.DustOptions;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class CircleMagicSpell {
    public static void MagicSpell(Player player, long duration) {
        Location location = player.getLocation();
        DustOptions dustOptions = new DustOptions(Color.RED, 1);

        // Runnable để duy trì hiệu ứng trong một khoảng thời gian
        new BukkitRunnable() {
            long timeLeft = duration;

            @Override
            public void run() {
                if (timeLeft <= 0) {
                    this.cancel(); // Hủy Runnable sau khi hết thời gian
                    return;
                }

                // Vẽ vòng tròn lớn
                drawCircle(location, 5, Particle.REDSTONE, dustOptions);

                // Vẽ 5 vòng tròn nhỏ tại các góc
                Location[] smallCircleLocations = new Location[5];
                double angleIncrement = 2 * Math.PI / 5;
                for (int i = 0; i < 5; i++) {
                    double angle = i * angleIncrement - Math.PI / 2;
                    smallCircleLocations[i] = location.clone().add(Math.cos(angle) * 4, 0, Math.sin(angle) * 4);
                    drawCircle(smallCircleLocations[i], 1, Particle.REDSTONE, dustOptions);
                }

                // Nối các vòng tròn nhỏ thành hình ngôi sao
                for (int i = 0; i < 5; i++) {
                    Location start = smallCircleLocations[i];
                    Location end = smallCircleLocations[(i + 2) % 5];
                    drawLine(start, end, Particle.REDSTONE, dustOptions);
                }

                timeLeft -= 20; // Giảm thời gian còn lại (20 = 1 giây)
            }
        }.runTaskTimer(Main.getPlugin(), 0, 5);
    }

    private static void drawCircle(Location location, double radius, Particle particle, DustOptions dustOptions) {
        for (double angle = 0; angle < 2 * Math.PI; angle += Math.PI / 16) {
            double x = location.getX() + Math.cos(angle) * radius;
            double z = location.getZ() + Math.sin(angle) * radius;
            location.getWorld().spawnParticle(particle, x, location.getY(), z, 0, 0, 0, 0, dustOptions);
        }
    }

    private static void drawLine(Location start, Location end, Particle particle, DustOptions dustOptions) {
        Vector vector = end.toVector().subtract(start.toVector());
        double length = vector.length();
        vector.normalize();

        for (double i = 0; i <= length; i += 0.2) {
            Location point = start.clone().add(vector.clone().multiply(i));
            start.getWorld().spawnParticle(particle, point.getX(), point.getY(), point.getZ(), 0, 0, 0, 0, dustOptions);
        }
    }

}
