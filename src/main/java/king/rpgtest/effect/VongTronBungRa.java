package king.rpgtest.effect;

import king.rpgtest.Main;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class VongTronBungRa {
    public static void VongTronBungRa(Player player, double radius, double vantoc, int soluong, int color1, int color2, int color3) {
        Color color = Color.fromRGB(color1, color2, color3);
        Location center = player.getLocation();

        // Tính số lần sẽ chạy hiệu ứng dựa trên thời gian và độ dài vòng tròn
        new BukkitRunnable() {
            double currentRadius = 0; // Bán kính hiện tại

            @Override
            public void run() {
                if (currentRadius >= radius) {
                    this.cancel(); // Dừng nếu đã đạt bán kính tối đa
                    return;
                }

                // Tạo particles redstone
                int particleCount = soluong; // Số lượng particle
                for (int i = 0; i < particleCount; i++) {
                    double angle = (2 * Math.PI / particleCount) * i; // Góc để tính toán vị trí particle
                    double x = currentRadius * Math.cos(angle); // Tính toán toạ độ x
                    double z = currentRadius * Math.sin(angle); // Tính toán toạ độ z
                    center.add(x, 0, z); // Cập nhật vị trí
                    player.getWorld().spawnParticle(Particle.REDSTONE, center, 0, new Particle.DustOptions(color, 1)); // Tạo particle
                    center.subtract(x, 0, z); // Quay lại vị trí gốc
                }

                currentRadius += vantoc; // Tăng bán kính
            }
        }.runTaskTimer(Main.getPlugin(), 0, 1); // Thay yourPluginInstance bằng instance của plugin
    }
}