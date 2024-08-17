package king.rpgtest;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class PlayerUntil {
    public static int crit(int stats, int dex, int damage, Entity entity) {
        double critChance = dex * 0.30;
        int totalDamage = stats + damage;
        double random = Math.random() * 100;

        // Kiểm tra nếu thực thể là người chơi
        if (entity instanceof Player) {
            Player player = (Player) entity;
            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
            if (playerData != null) {
                int playerDef = playerData.getStats().getDEF();
                // Trừ đi phòng thủ cho người chơi
                totalDamage -= playerDef;
            }
            // Kiểm tra crit cho người chơi
            if (random <= critChance) {
                totalDamage *= 2; // Nhân đôi sát thương nếu crit
            }
        } else {
            // Kiểm tra crit cho mob
            if (random <= critChance) {
                totalDamage *= 2; // Nhân đôi sát thương nếu crit
            }
        }

        return totalDamage;
    }
}
