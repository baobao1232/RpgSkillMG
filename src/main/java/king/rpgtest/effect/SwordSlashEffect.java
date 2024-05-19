package king.rpgtest.effect;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class SwordSlashEffect {
    public static void createSwordSlashEffect(Player player, double radius, int particles, Particle particleType) {
        World world = player.getWorld();
        if (world == null) return;

        // Lấy vị trí và hướng của người chơi
        Location playerLocation = player.getLocation();
        Vector playerDirection = playerLocation.getDirection().setY(0).normalize(); // Hướng ngang của người chơi

        // Tính toán góc giữa mỗi hạt
        double increment = Math.PI * 2 / particles;

        // Tạo các hạt di chuyển theo vòng cung xung quanh người chơi
        for (int i = 0; i < particles; i++) {
            double angle = increment * i;
            Vector offset = new Vector(Math.cos(angle), 0, Math.sin(angle)).multiply(radius); // Vector offset từ người chơi
            Location particleLocation = playerLocation.clone().add(offset); // Vị trí của hạt
            world.spawnParticle(particleType, particleLocation, 1);
        }

    }
}
