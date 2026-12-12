package king.rpgtest.effect;

import king.rpgtest.Main;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class LamCham {

    public static void SlowEffect(Player player, int Time, int Level) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 20, Level)); // Tạo hiệu ứng slow với mức độ 1 trong 1 giây (20 ticks)

        // Tạo một công việc lập lịch để gỡ bỏ hiệu ứng sau 1 giây
        new BukkitRunnable() {
            @Override
            public void run() {
                player.removePotionEffect(PotionEffectType.SLOWNESS); // Gỡ bỏ hiệu ứng slow
            }
        }.runTaskLater(Main.getPlugin(), Time); // Lập lịch để chạy sau 20 ticks (tức là sau 1 giây)
    }
}
