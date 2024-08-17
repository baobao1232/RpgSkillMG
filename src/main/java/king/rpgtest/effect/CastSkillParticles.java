package king.rpgtest.effect;

import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class CastSkillParticles {
    public static void createCastSkill(Player player) {
        int particleCount = 50; // Số lượng particles mỗi vòng
        int heightSteps = 20; // Số bước chạy từ chân đến đầu
        double radius = 1.0; // Bán kính vòng tròn
        double heightIncrement = 2.0 / heightSteps; // Độ cao tăng mỗi bước
        double angleIncrement = 2 * Math.PI / particleCount; // Góc giữa các particles

        // Tạo hiệu ứng xoắn ốc từ dưới lên trên
        for (int step = 0; step < heightSteps; step++) {
            double height = step * heightIncrement;
            double angleOffset = step * 0.2; // Tạo hiệu ứng xoay tròn từ từ

            for (int i = 0; i < particleCount; i++) {
                double angle = i * angleIncrement + angleOffset;
                double x = radius * Math.cos(angle);
                double z = radius * Math.sin(angle);

                // Tạo particles tại các vị trí trên vòng tròn
                Vector offset = new Vector(x, height, z);
                player.getWorld().spawnParticle(Particle.ENCHANTMENT_TABLE, player.getLocation().add(offset), 1);

                // Di chuyển vị trí về vị trí ban đầu của player
                player.getLocation().subtract(offset);
            }
        }
    }
}
