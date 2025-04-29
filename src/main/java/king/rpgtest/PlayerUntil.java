package king.rpgtest;

import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class PlayerUntil {

    public static int crit(int stats, int dex, int id, int baseDamage, LivingEntity entity, String type) {
        // Tính xác suất chí mạng từ DEX
        double critChance = Math.min(dex * 0.005, 1.0); // Tối đa 100%
        int totalDamage;

        // Tính damage cơ bản dựa trên loại tấn công
        if (type.contains("skill")) {
            totalDamage = baseDamage;
        } else {
            totalDamage = stats + baseDamage;
        }

        // Tính DEF của đối tượng mục tiêu (nếu có)
        int targetDef = 0; // Giá trị mặc định

        if (entity instanceof Player) {
            // Lấy DEF của player
            Player player = (Player) entity;
            CharacterData playerData = PlayerDataManager.getCharacterData(player);
            if (playerData != null) {
                targetDef = playerData.getSTATS().getDEF();
            }
        } else {
            // Lấy DEF của mob (nếu có)
            targetDef = getMobDefense(entity);
        }

        // Trừ DEF (nếu không phải skill hoặc sát thương không bỏ qua DEF)
        if (!type.contains("ignoreDef")) {
            totalDamage -= targetDef;
        }

        // Đảm bảo tổng sát thương không âm
        totalDamage = Math.max(totalDamage, 1);
        // Kiểm tra crit
        if (Math.random() <= critChance) {
            totalDamage *= 2; // Nhân đôi sát thương nếu crit
        }
        totalDamage += id; // Add id

        return totalDamage; // Trả về tổng sát thương
    }

    // Phương thức giả định để lấy phòng thủ của mob
    private static int getMobDefense(LivingEntity entity) {
        // Thêm logic lấy phòng thủ của mob
        return 0; // Trả về 0 nếu không có thông tin phòng thủ cho mob
    }


}
