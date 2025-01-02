package king.rpgtest.effect;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class ChemKiemNguocLen {
    public static void ChemKiemNguocLen(Player caster, Color color) {
        // Lấy vị trí mắt và vector hướng của người chơi
        Location eyeLocation = caster.getEyeLocation();
        Vector direction = eyeLocation.getDirection();

        for (double angle = 0; angle <= Math.PI; angle += 0.1) {
            // Tính toán tọa độ của mỗi hạt dựa trên góc và bán kính
            double x = Math.cos(angle) * 2;
            double y = 0.5;
            double z = Math.sin(angle) * 2;

            // Tạo một vector để biểu diễn vị trí của hạt
            Vector offset = new Vector(x, y, z);

            // Xoay vector offset quanh trục hướng nhìn một góc 90 độ
            offset.rotateAroundAxis(direction, Math.toRadians(90));

            // Tính toán vị trí hạt cuối cùng
            Location particleLocation = eyeLocation.clone().add(offset);

            // Tạo hạt màu theo tham số `color` tại vị trí đã tính toán
            caster.getWorld().spawnParticle(
                    Particle.REDSTONE,
                    particleLocation,
                    0,
                    0,
                    0,
                    0,
                    new Particle.DustOptions(color, 1)
            );
        }
    }

}
