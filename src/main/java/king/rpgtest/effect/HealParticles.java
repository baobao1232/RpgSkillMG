package king.rpgtest.effect;

import org.bukkit.Color;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.Random;

public class HealParticles {
    public static void createHealParticles(Player player) {
        int particleCount = 50; // Số lượng particles
        Random random = new Random();

        for (int i = 0; i < particleCount; i++) {
            // Tạo các tọa độ ngẫu nhiên xung quanh player
            double x = random.nextDouble() * 2 - 1; // Giá trị từ -1 đến 1
            double y = random.nextDouble() * 10; // Giá trị từ 0 đến 2, tăng cao hơn
            double z = random.nextDouble() * 2 - 1; // Giá trị từ -1 đến 1

            // Tính toán vị trí mới dựa trên tọa độ ngẫu nhiên
            Vector offset = new Vector(x, y, z).normalize().multiply(1.0); // Khoảng cách từ player
            player.getWorld().spawnParticle(Particle.REDSTONE, player.getLocation().add(offset), 1, new Particle.DustOptions(Color.GREEN, 1.0f));

            // Di chuyển vị trí về vị trí ban đầu của player
            player.getLocation().subtract(offset);
        }
    }


}
