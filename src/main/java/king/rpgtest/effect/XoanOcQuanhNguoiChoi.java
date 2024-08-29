package king.rpgtest.effect;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.Color;

public class XoanOcQuanhNguoiChoi {

    public static void hieuUngXoanOc(Entity entity, String colorData, int durationInSeconds) {
        Player player = (Player) entity;
        String[] parts = colorData.split(" ");
        int red = Integer.parseInt(parts[0]);
        int green = Integer.parseInt(parts[1]);
        int blue = Integer.parseInt(parts[2]);

        Color color = Color.fromRGB(red, green, blue); // Tạo màu từ giá trị RGB

        new BukkitRunnable() {
            double t = 0;
            double height = 0;
            boolean goingUp = true; // Kiểm soát hướng di chuyển

            @Override
            public void run() {
                if (t > 20 * durationInSeconds) { // Duy trì 5 giây
                    cancel();
                    return;
                }

                t += Math.PI / 16; // Giảm bước tăng của t để tạo hiệu ứng xoắn

                Location loc = player.getLocation();
                double radius = 0.5; // Bán kính của xoắn ốc
                double x = radius * Math.cos(t);
                double z = radius * Math.sin(t);
                Location particleLoc = loc.clone().add(x, height, z);
                player.getWorld().spawnParticle(Particle.REDSTONE, particleLoc, 0, new Particle.DustOptions(color, 1));

                // Điều chỉnh chiều cao và hướng đi
                if (goingUp) {
                    height += 0.05; // Tăng chiều cao chậm hơn để tạo hiệu ứng mượt
                    if (height > 2) { // Khi đạt tới đầu player, đổi hướng xuống
                        goingUp = false;
                    }
                } else {
                    height -= 0.05; // Giảm chiều cao chậm hơn để tạo hiệu ứng mượt
                    if (height < 0) { // Khi xuống tới chân player, đổi hướng lên
                        goingUp = true;
                    }
                }

            }
        }.runTaskTimer(Main.getPlugin(), 0, 1); // Chạy mỗi tick để mượt mà hơn
    }

}
