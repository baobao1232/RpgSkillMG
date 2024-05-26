package king.rpgtest.effect;

import king.rpgtest.Main;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class HieuUngTest {
    private static BukkitRunnable currentEffect;

    public static void HieuUng(Player player, int Time, int Level) {
        player.sendMessage("Xin chào bạn");

        // Nếu đã có hiệu ứng đang chạy, hủy bỏ nó trước khi bắt đầu cái mới
        if (currentEffect != null && !currentEffect.isCancelled()) {
            currentEffect.cancel();
        }

        currentEffect = new BukkitRunnable() {
            double t = 0;
            double height = 0; // To control the height of the particles
            boolean goingUp = true; // To toggle the direction of height change

            @Override
            public void run() {
                if (t > 2 * Math.PI * Time) {
                    this.cancel();
                    return;
                }

                t += Math.PI / 16;

                // Control the height: change direction when reaching a limit
                if (goingUp) {
                    height += 0.1;
                    if (height >= 1) {
                        goingUp = false;
                    }
                } else {
                    height -= 0.1;
                    if (height <= 0) {
                        goingUp = true;
                    }
                }

                Location loc = player.getLocation(); // Update the location to the player's current location

                for (double theta = 0; theta < 2 * Math.PI; theta += Math.PI / 8) { // Increase step size to reduce density
                    double x = 0.5 * Math.cos(t + theta);
                    double z = 0.5 * Math.sin(t + theta);
                    loc.add(x, height, z);
                    player.getWorld().spawnParticle(Particle.VILLAGER_HAPPY, loc, 1, 0, 0, 0, 0);
                    loc.subtract(x, height, z);
                }
            }
        };
        currentEffect.runTaskTimer(Main.getPlugin(), 0, 1); // Assuming Main.getInstance() returns your plugin instance
    }

    public static void StopHieuUng() {
        if (currentEffect != null && !currentEffect.isCancelled()) {
            currentEffect.cancel();
            currentEffect = null;
        }
    }

}
