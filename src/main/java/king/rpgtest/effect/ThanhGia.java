package king.rpgtest.effect;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class ThanhGia {

    public static void createCrossParticles(Player player, Location location, double size, int particleCount) {
        // Tạo một DustOptions để sử dụng với Particle.REDSTONE
        Color lightYellow = Color.fromRGB(54, 255, 148);
        Particle.DustOptions dustOptions = new Particle.DustOptions(lightYellow, 1.0f);

        // Lấy hướng nhìn của người chơi
        Location playerLoc = location.clone();
        Vector direction = playerLoc.getDirection().normalize();

        // Tính toán các vị trí cho particles theo hình thánh giá và nâng thánh giá lên 2 block
        Location center = playerLoc.clone().add(direction.clone().multiply(size)).add(new Vector(0, 2, 0));

        // Vị trí cho các đường chéo của thánh giá
        Location leftSlash = center.clone().subtract(new Vector(size / 2, 0, 0));
        Location rightSlash = center.clone().add(new Vector(size / 2, 0, 0));
        Location topSlash = center.clone().add(new Vector(0, size / 2, 0));
        Location bottomSlash = center.clone().subtract(new Vector(0, size / 2, 0));

        // Tạo particles dọc theo các vị trí của hình thánh giá
        for (int i = 0; i < particleCount; i++) {
            double offset = (Math.random() - 0.5) * size;

            // Tạo particles cho các đường chéo của thánh giá
            player.spawnParticle(Particle.REDSTONE, leftSlash.clone().add(new Vector(offset, 0, 0)), 1, dustOptions);
            player.spawnParticle(Particle.REDSTONE, rightSlash.clone().add(new Vector(offset, 0, 0)), 1, dustOptions);
            player.spawnParticle(Particle.REDSTONE, topSlash.clone().add(new Vector(0, offset, 0)), 1, dustOptions);
            player.spawnParticle(Particle.REDSTONE, bottomSlash.clone().add(new Vector(0, offset, 0)), 1, dustOptions);
            player.spawnParticle(Particle.REDSTONE, center.clone().add(new Vector(0, offset, 0)), 1, dustOptions);
        }
    }
}
