package king.rpgtest.effect;

import king.rpgtest.Class.MucSu.MucSuListener;
import king.rpgtest.Main;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.bukkit.Particle.DustOptions;

public class SlashEffect {
    public static void ChemKiem(Player player) {
        // Lấy hướng người chơi đang nhìn
        Location eyeLocation = player.getEyeLocation();
        Vector direction = eyeLocation.getDirection();
        direction.setY(0); // Loại bỏ độ cao để chỉ quan tâm đến hướng theo mặt phẳng XZ

        // Chuẩn hóa vector hướng (chỉ hướng trong mặt phẳng XZ)
        direction.normalize();

        // Sử dụng màu từ MucSuListener
        Color mucSuColor = MucSuListener.mucSu_Color;
        DustOptions dustOptions = new DustOptions(mucSuColor, 1.0F);

        // Tạo vệt chém bán nguyệt trước mặt người chơi
        new BukkitRunnable() {
            double t = Math.PI / 2; // Bắt đầu từ 90 độ (phải) để chém từ phải qua trái

            @Override
            public void run() {
                t -= Math.PI / 5; // Giảm góc từ phải qua trái (giảm chậm hơn để vệt chém rõ ràng hơn)

                // Bán kính của vòng cung
                double radius = 1.3;

                // Tạo vị trí particles theo hình bán nguyệt
                double x = Math.cos(t) * radius;
                double z = Math.sin(t) * radius;

                // Vector offset từ hướng người chơi
                Vector offset = new Vector(x, 0, z);

                // Xoay vector offset theo hướng người chơi để particles luôn trước mặt
                Vector particleOffset = rotateVector(offset, direction);

                // Điều chỉnh vị trí để particles gần hơn với người chơi
                Location particleLocation = eyeLocation.clone().add(direction.clone().multiply(0.5)).add(particleOffset);

                // Phát particles REDSTONE
                player.getWorld().spawnParticle(Particle.REDSTONE, particleLocation, 10, 0, 0, 0, 0.1, dustOptions);

                // Dừng lại sau khi vẽ xong bán nguyệt (khi t vượt quá -90 độ)
                if (t < -Math.PI / 2) {
                    this.cancel();
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Chạy mỗi tick (1 tick = 1/20 giây)
    }

    // Hàm xoay vector theo hướng người chơi
    private static Vector rotateVector(Vector v, Vector direction) {
        double angle = Math.atan2(direction.getZ(), direction.getX());
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);

        double x = v.getX() * cos - v.getZ() * sin;
        double z = v.getX() * sin + v.getZ() * cos;

        return new Vector(x, v.getY(), z);
    }
}
