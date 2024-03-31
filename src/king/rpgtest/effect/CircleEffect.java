package king.rpgtest.effect;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class CircleEffect {
    public static void createCircleEffect(Player player, double radius, int particles, Particle particleType) {
        Location playerLocation = player.getLocation(); // Lấy vị trí của người chơi
        World world = player.getWorld();
        if (world == null) return;

        // Xác định các điểm trên đường tròn, bắt đầu từ điểm phía trước của người chơi
        Location startPoint = playerLocation.clone().add(0, 1, 0); // Điểm bắt đầu cao 1 block so với người chơi
        Vector playerDirection = playerLocation.getDirection(); // Hướng người chơi đang nhìn
        Vector rightDirection = playerDirection.clone().crossProduct(new Vector(0, 1, 0)).normalize(); // Hướng phải của người chơi
        Vector centerToStart = playerDirection.clone().multiply(radius); // Vector từ trung tâm đến điểm bắt đầu
        Location center = startPoint.clone().subtract(centerToStart); // Vị trí của trung tâm của hình tròn

        // Tạo các hạt tại các điểm trên hình tròn
        double increment = 2 * Math.PI / particles; // Góc giữa mỗi điểm trên hình tròn
        for (int i = 0; i < particles; i++) {
            double angle = i * increment;
            Vector offset = rightDirection.clone().multiply(Math.cos(angle) * radius).add(playerDirection.clone().multiply(Math.sin(angle) * radius));
            Location particleLocation = center.clone().add(offset);
            world.spawnParticle(particleType, particleLocation, 1);
        }
    }
}