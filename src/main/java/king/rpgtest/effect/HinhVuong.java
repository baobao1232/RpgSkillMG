package king.rpgtest.effect;

import king.rpgtest.Main;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import king.rpgtest.Main;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class HinhVuong {

    public static void hinhVuong(Player player, String vitri, int size, int timeInSeconds) {
        Location loc = player.getLocation();

        new BukkitRunnable() {
            int time = 0;

            @Override
            public void run() {
                if (time >= timeInSeconds) {
                    cancel(); // Dừng lại sau thời gian đã chỉ định
                    return;
                }

                // Tính toán các vị trí của các góc của hình vuông
                double halfSize = size / 2.0;

                if (vitri.equals("chan")) {
                    // Hiển thị hình vuông dưới chân player
                    for (int i = 0; i <= 1; i++) {
                        for (int j = 0; j <= 1; j++) {
                            double x = loc.getX() + (i * size) - halfSize;
                            double z = loc.getZ() + (j * size) - halfSize;
                            loc.getWorld().spawnParticle(Particle.REDSTONE, new Location(loc.getWorld(), x, loc.getY(), z), 1, new Particle.DustOptions(Color.RED, 1));
                        }
                    }
                } else if (vitri.equals("lung")) {
                    // Hiển thị hình vuông dựng đứng phía sau player
                    double yaw = Math.toRadians(loc.getYaw());
                    double dx = Math.sin(yaw) * 1.5; // Khoảng cách từ player
                    double dz = Math.cos(yaw) * 1.5;

                    // Tính toán vị trí các particles dựng đứng
                    for (int i = 0; i <= 1; i++) { // 0 và 1 cho hai chiều ngang
                        for (int j = 0; j <= 1; j++) { // 0 và 1 cho hai chiều dọc
                            double x = loc.getX() + dx + (i * size) - halfSize; // Di chuyển theo chiều ngang
                            double z = loc.getZ() + dz + (j * size) - halfSize; // Di chuyển theo chiều dọc

                            // Thay đổi độ cao để particles nằm ở một vị trí tốt hơn
                            loc.getWorld().spawnParticle(Particle.REDSTONE, new Location(loc.getWorld(), x, loc.getY() + 1, z), 1, new Particle.DustOptions(Color.RED, 1));
                        }
                    }
                }
                time++;
            }
        }.runTaskTimer(Main.getPlugin(), 0, 1); // Thay YourPluginInstance bằng instance của plugin của bạn
    }
}
