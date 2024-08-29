package king.rpgtest.effect;

import king.rpgtest.Main;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.bukkit.scheduler.BukkitRunnable;

public class CircleEffect {

    public static void createCircleEffect(Player player, double radius, int particles, Particle particleType, long duration) {
        Location playerLocation = player.getLocation(); // Lấy vị trí của người chơi
        World world = player.getWorld();
        if (world == null) return;

        // Tạo một BukkitRunnable để tạo hiệu ứng hình tròn
        BukkitRunnable effectTask = new BukkitRunnable() {
            @Override
            public void run() {
                // Xác định các điểm trên đường tròn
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

                    // Xử lý từng loại hạt với dữ liệu bổ sung nếu cần
                    if (particleType == Particle.REDSTONE) {
                        world.spawnParticle(particleType, particleLocation, 1, new Particle.DustOptions(Color.RED, 1));
                    } else {
                        world.spawnParticle(particleType, particleLocation, 1);
                    }
                }
            }
        };

        effectTask.runTaskTimer(Main.getPlugin(Main.class), 0L, 10L); // Gọi hàm mỗi 10 ticks

        // Hủy hiệu ứng sau khoảng thời gian nhất định
        new BukkitRunnable() {
            @Override
            public void run() {
                effectTask.cancel(); // Hủy hiệu ứng bằng cách hủy nhiệm vụ
            }
        }.runTaskLater(Main.getPlugin(Main.class), duration); // Duration in ticks
    }
}