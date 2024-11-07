package king.rpgtest;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class PlayerUntil {

    public static int crit(int stats, int dex, int baseDamage, LivingEntity entity, String type) {
        // Tính xác suất chí mạng từ DEX
        double critChance = Math.min(dex * 0.005, 1.0); // Tối đa 100%
        int totalDamage;

        if(type.contains("skill")){
            totalDamage = baseDamage;
        }else{
            totalDamage = stats + baseDamage;
        }

        // Kiểm tra nếu thực thể là người chơi
        if (entity instanceof Player) {
            Player player = (Player) entity;
            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
            if (playerData != null) {
                int playerDef = playerData.getStats().getDEF();
                // Tổng sát thương giảm theo phòng thủ của đối phương
                totalDamage -= playerDef;
            }
        } else {
            // Kiểm tra phòng thủ cho mob nếu cần
            // Nếu bạn có phương thức lấy phòng thủ của mob, có thể thêm vào đây
            int mobDef = getMobDefense(entity); // Ví dụ: có một phương thức để lấy phòng thủ mob
            totalDamage -= mobDef; // Giảm sát thương theo phòng thủ mob
        }

        // Đảm bảo tổng sát thương không âm
        totalDamage = Math.max(totalDamage, 1);

        // Kiểm tra crit
        if (Math.random() <= critChance) {
            totalDamage *= 2; // Nhân đôi sát thương nếu crit
        }

        return totalDamage; // Trả về tổng sát thương
    }

    // Phương thức giả định để lấy phòng thủ của mob
    private static int getMobDefense(LivingEntity entity) {
        // Thêm logic lấy phòng thủ của mob
        return 0; // Trả về 0 nếu không có thông tin phòng thủ cho mob
    }

}
