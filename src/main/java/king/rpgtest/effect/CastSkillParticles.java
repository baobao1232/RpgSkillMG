package king.rpgtest.effect;

import king.rpgtest.Main;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class CastSkillParticles {
    public static void createCastSkill(Player player, int time) {
        int totalSteps = 100; // Tổng số bước trong hiệu ứng
        double stepHeight = 3.0 / totalSteps; // Chiều cao di chuyển mỗi bước (từ chân đến đầu)
        double radius = 1; // Bán kính vòng xoắn ốc
        int totalRotations = (int) (time * 2); // Tổng số vòng xoắn ốc dựa theo thời gian

        new BukkitRunnable() {
            int step = 0;

            @Override
            public void run() {
                if (step >= totalSteps || !player.isOnline()) {
                    cancel();
                    return;
                }

                if (PlayerDeathManager.isPlayerDead(player.getUniqueId())){
                    cancel();
                    return;
                }

                // Cập nhật vị trí bắt đầu của người chơi tại mỗi bước
                Location startLocation = player.getLocation().clone().subtract(0, 1, 0);
                double angle = Math.toRadians(step * (360.0 / totalSteps * totalRotations)); // Góc mỗi bước
                double x = radius * Math.cos(angle);
                double z = radius * Math.sin(angle);
                double y = startLocation.getY() + step * stepHeight;

                Location particleLocation = new Location(startLocation.getWorld(),
                        startLocation.getX() + x, y, startLocation.getZ() + z);

                player.getWorld().spawnParticle(Particle.REDSTONE, particleLocation, 1, new Particle.DustOptions(Color.RED, 1)); // Hiển thị particles

                step++;
            }
        }.runTaskTimer(Main.getPlugin(), 0, time * 20 / totalSteps); // Chạy theo thời gian đã cho
    }
}
