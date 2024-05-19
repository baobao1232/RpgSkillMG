package king.rpgtest.effect;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;

public class ArcEffect {
    public static void createArcEffect(Location center, double radius, double arcAngle, int particles, Particle particleType) {
        World world = center.getWorld();
        if (world == null) return;

        double increment = arcAngle / particles; // Góc giữa mỗi điểm trên hình bán nguyệt
        double startAngle = -arcAngle / 2; // Góc bắt đầu của đoạn đường tròn

        for (int i = 0; i < particles; i++) {
            double angle = startAngle + i * increment;
            double x = center.getX() + radius * Math.cos(Math.toRadians(angle));
            double z = center.getZ() + radius * Math.sin(Math.toRadians(angle));
            Location particleLocation = new Location(world, x, center.getY(), z);
            world.spawnParticle(particleType, particleLocation, 1);
        }
    }
}
