package king.rpgtest.effect;

import king.rpgtest.Main;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class MagicEffect {
    public static void startMagicEffect(Player player) {
        new BukkitRunnable() {
            double radius = 0.6; // Bán kính vòng tròn
            double height = 0;    // Chiều cao bắt đầu
            double maxHeight = 2.0; // Chiều cao tối đa (từ chân đến đầu)
            int tick = 0;         // Đếm số tick để dừng vòng lặp

            @Override
            public void run() {
                if (tick >= 40) { // Dừng sau 2 giây (40 tick)
                    this.cancel();
                    return;
                }

                Location loc = player.getLocation().add(0, height, 0);

                for (int i = 0; i < 360; i += 60) { // 6 hạt quanh vòng tròn
                    double angle = Math.toRadians(i);
                    double x = Math.cos(angle) * radius;
                    double z = Math.sin(angle) * radius;
                    Location particleLoc = loc.clone().add(x, 0, z);

                    // Gọi hạt Particle (Chỉnh sửa tùy thích)
                    player.getWorld().spawnParticle(Particle.ENCHANTMENT_TABLE, particleLoc, 1, 0, 0, 0, 0);
                }

                height += 0.1; // Dần dần tăng chiều cao hạt
                tick++;
            }
        }.runTaskTimer(Main.getPlugin(), 0, 2); // Chạy mỗi 2 tick
    }
}
