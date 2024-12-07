package king.rpgtest.effect;

import king.rpgtest.Main;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Random;

public class VongTronBungRa {
    private static final Random random = new Random();

    // Hàm chính để gọi hiệu ứng
    public static void VongTronBungRa(Player player, double radius, double vantoc, int soluong, int color1, int color2, int color3, int duration) {
        if (duration > 0) {
            VongTronDuyTri(player, radius, vantoc, soluong, color1, color2, color3, duration);
        } else {
            VongTronMotLan(player, radius, vantoc, soluong, color1, color2, color3);
        }
    }

    // Hiệu ứng bung 1 lần
    public static void VongTronMotLan(Player player, double maxRadius, double speed, int particleCount, int color1, int color2, int color3) {
        Color color = Color.fromRGB(color1, color2, color3);
        Location center = player.getLocation().clone();

        new BukkitRunnable() {
            double currentRadius = 0; // Bán kính bắt đầu từ 0

            @Override
            public void run() {
                // Dừng lại khi bán kính đạt maxRadius
                if (currentRadius >= maxRadius) {
                    cancel();
                    return;
                }

                // Vẽ vòng tròn ở bán kính hiện tại
                for (int i = 0; i < particleCount; i++) {
                    double angle = (2 * Math.PI / particleCount) * i; // Chia đều các hạt
                    double x = currentRadius * Math.cos(angle);
                    double z = currentRadius * Math.sin(angle);
                    Location particleLocation = center.clone().add(x, 0, z);
                    player.getWorld().spawnParticle(
                            Particle.REDSTONE,
                            particleLocation,
                            0,
                            new Particle.DustOptions(color, 1)
                    );
                }

                // Tăng bán kính từ từ
                currentRadius += speed;
                // Giới hạn bán kính tăng để tránh nhảy đột ngột
                if (currentRadius > maxRadius) {
                    currentRadius = maxRadius;
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 2L); // Chạy mỗi 2 tick để đảm bảo nhìn thấy rõ
    }


    // Hiệu ứng duy trì vòng tròn trong thời gian duration (tính theo tick)
    private static void VongTronDuyTri(Player player, double radius, double vantoc, int soluong, int color1, int color2, int color3, int duration) {
        Color color = Color.fromRGB(color1, color2, color3);
        Location center = player.getLocation().clone();

        int totalTicks = duration * 20; // Chuyển đổi duration từ giây sang tick

        new BukkitRunnable() {
            double currentRadius = 0;
            int tickCount = 0;

            @Override
            public void run() {
                if (tickCount >= totalTicks) { // Dừng hiệu ứng nếu hết thời gian
                    this.cancel();
                    return;
                }

                // Tạo vòng tròn chính
                int particleCount = soluong;
                for (int i = 0; i < particleCount; i++) {
                    double angle = (2 * Math.PI / particleCount) * i;
                    double x = currentRadius * Math.cos(angle);
                    double z = currentRadius * Math.sin(angle);
                    center.add(x, 0, z);
                    player.getWorld().spawnParticle(Particle.REDSTONE, center, 0, new Particle.DustOptions(color, 1));
                    center.subtract(x, 0, z);
                }

                // Tăng bán kính vòng tròn dần dần
                if (currentRadius < radius) {
                    currentRadius += vantoc;
                }

                // Tạo các particle phụ ngẫu nhiên trong vòng tròn
                for (int j = 0; j < 10; j++) { // Số lượng particle phụ mỗi tick
                    double randomAngle = Math.random() * 2 * Math.PI; // Góc ngẫu nhiên
                    double randomRadius = Math.random() * currentRadius; // Bán kính ngẫu nhiên
                    double randomX = randomRadius * Math.cos(randomAngle);
                    double randomZ = randomRadius * Math.sin(randomAngle);
                    double randomY = Math.random() * 0.2; // Random Y trong khoảng từ 0 đến 1.5

                    // Spawn particle phụ với vị trí ngẫu nhiên và kích thước nhỏ hơn
                    Location randomLocation = center.clone().add(randomX, randomY, randomZ);
                    player.getWorld().spawnParticle(
                            Particle.REDSTONE,
                            randomLocation,
                            0,
                            new Particle.DustOptions(Color.fromRGB(255, 255, 255), 0.5f) // Màu trắng với kích thước nhỏ
                    );
                }

                tickCount++; // Tăng số tick đã chạy
            }
        }.runTaskTimer(Main.getPlugin(), 0, 1); // Chạy mỗi tick
    }

}
