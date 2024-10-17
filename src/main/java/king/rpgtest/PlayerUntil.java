package king.rpgtest;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class PlayerUntil {

    public static int crit(int stats, int dex, int damage, LivingEntity entity) {
        double critChance = dex * 0.005;
        int totalDamage = stats + damage;
        double random = Math.random() * 100;

        // Kiểm tra nếu thực thể là người chơi
        if (entity instanceof Player) {
            Player player = (Player) entity;
            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
            if (playerData != null) {
                int playerDef = playerData.getStats().getDEF();
                // Tổng dmg giảm theo phòng thủ của đối phương
                totalDamage -= playerDef;
            }
        } else {
            // Kiểm tra phòng thủ cho mob nếu cần
            // Nếu bạn có phương thức lấy phòng thủ của mob, có thể thêm vào đây
        }

        // Đảm bảo tổng sát thương không âm
        totalDamage = Math.max(totalDamage, 1);

        // Kiểm tra crit
        if (random <= critChance) {
            totalDamage *= 2; // Nhân đôi sát thương nếu crit
        }

        return totalDamage;
    }

}
