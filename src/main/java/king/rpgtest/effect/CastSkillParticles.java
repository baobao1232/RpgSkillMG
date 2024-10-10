package king.rpgtest.effect;

import king.rpgtest.Main;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class CastSkillParticles {
    public static void createCastSkill(Player player, int durationInSeconds) {
        // Tạo runnable để chạy particles lặp lại
        new BukkitRunnable() {
            int ticks = 0; // Biến đếm thời gian chạy
            double radius = 1.5; // Bán kính vòng tròn
            double angle = 0; // Góc để tính vị trí trên vòng tròn

            @Override
            public void run() {
                if (ticks == 0) {
                    // Khi bắt đầu, phát âm thanh báo hiệu cast skill
                    player.getWorld().playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1, 1);
                }

                if (ticks >= durationInSeconds * 20) {
                    cancel(); // Hủy task khi đủ thời gian
                    return;
                }

                // Lấy vị trí của player
                Location location = player.getLocation();

                // Tính toán vị trí particles xung quanh player theo vòng tròn
                angle += Math.PI / 8; // Tăng góc để tạo vòng tròn
                double x = radius * Math.cos(angle);
                double z = radius * Math.sin(angle);

                // Vị trí mới cho particles
                Location particleLocation = location.clone().add(x, 0.5, z);

                // Hiển thị các particles đẹp
                player.getWorld().spawnParticle(Particle.SPELL_WITCH, particleLocation, 5, 0.2, 0.2, 0.2, 0.05);
                player.getWorld().spawnParticle(Particle.TOTEM, particleLocation, 1, 0, 0, 0, 0.1);

                // Tăng số ticks
                ticks += 5; // Mỗi lần chạy cách nhau 5 ticks
            }
        }.runTaskTimer(Main.getPlugin(), 0, 5); // Chạy ngay lập tức và lặp lại mỗi 5 ticks
    }
}
