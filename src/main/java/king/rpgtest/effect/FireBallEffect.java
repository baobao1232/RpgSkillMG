package king.rpgtest.effect;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Random;

public class FireBallEffect {
    public static void createLargeFireball(Location origin, Vector direction, double speed, int particleCount, int particleSize) {
        new BukkitRunnable() {
            int iterations = 0;
            Location currentLocation = origin.clone();
            Vector velocity = direction.clone().normalize().multiply(speed / 20); // Chia cho 20 để chuyển đổi từ ticks/s thành blocks/tick

            @Override
            public void run() {
                // Tạo một hiệu ứng lớn bằng particles FLAME
                origin.getWorld().spawnParticle(Particle.FLAME, currentLocation, particleCount, particleSize, particleSize, particleSize);

                // Di chuyển tới vị trí tiếp theo theo hướng và tốc độ đã cho
                currentLocation.add(velocity);

                // Tăng số lần lặp và kiểm tra xem đã đạt được số lần lặp tối đa chưa (ví dụ: 100)
                iterations++;
                if (iterations >= 100) {
                    this.cancel(); // Hủy bỏ công việc nếu đã đạt đến số lần lặp tối đa
                }
            }
        }.runTaskTimer(Bukkit.getPluginManager().getPlugin("RPGTEST"), 0, 1); // Chạy mỗi tick (mỗi 1/20 giây)
    }


}
