package king.rpgtest.effect;

import king.rpgtest.Class.MucSu.MucSuListener;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.Random;

public class HealParticles {
    public static void createHealParticles(Player player) {
        int particleCount = 25; // Số lượng particles
        double radius = 1.0; // Bán kính của hình cầu particles

        // Lấy vị trí của người chơi
        Location playerLocation = player.getLocation();
        Random random = new Random();

        for (int i = 0; i < particleCount; i++) {
            // Tạo các tọa độ ngẫu nhiên trên mặt cầu
            double theta = 2 * Math.PI * random.nextDouble(); // Góc azimuthal
            double phi = Math.acos(2 * random.nextDouble() - 1); // Góc polar

            double x = radius * Math.sin(phi) * Math.cos(theta);
            double y = radius * Math.sin(phi) * Math.sin(theta);
            double z = radius * Math.cos(phi);

            // Tính toán vị trí mới dựa trên tọa độ ngẫu nhiên
            // Đẩy các particles cao lên 1 đơn vị so với vị trí của người chơi
            Location particleLocation = playerLocation.clone().add(x, y + 1.0, z);
            player.getWorld().spawnParticle(Particle.REDSTONE, particleLocation, 1, new Particle.DustOptions(MucSuListener.mucSu_Color, 1.0f));
        }
    }
}
