package king.rpgtest.PlayerData;

import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerDataManager {
    private static final Map<UUID, PlayerData> playerDataCache = new HashMap<>();

    public static void loadPlayerData(Player player) {
        UUID playerUUID = player.getUniqueId();

        // Kiểm tra xem người chơi đã có dữ liệu trong cache chưa
        if (playerDataCache.containsKey(playerUUID)) {
            PlayerData playerData = playerDataCache.get(playerUUID);
            sendPlayerStats(player, playerData);
        } else {
            // Nếu không có dữ liệu trong cache, đọc từ tệp JSON hoặc cơ sở dữ liệu
            // Ví dụ: Đọc từ tệp JSON
            PlayerData playerData = readPlayerDataFromFile(playerUUID); // Thay bằng phương thức thích hợp để đọc dữ liệu
            if (playerData != null) {
                playerDataCache.put(playerUUID, playerData);
                sendPlayerStats(player, playerData);
            }
        }
    }

    private static PlayerData readPlayerDataFromFile(UUID playerUUID) {
        // Thực hiện logic để đọc dữ liệu từ tệp JSON hoặc cơ sở dữ liệu
        // Trả về thông tin của người chơi dưới dạng PlayerData
        return null; // Hoặc trả về dữ liệu từ tệp hoặc cơ sở dữ liệu
    }

    private static void sendPlayerStats(Player player, PlayerData playerData) {
        // Gửi thông tin về stats của người chơi cho họ
        player.sendMessage("Stats của bạn: " + playerData.getStats().toJSON());
    }
}
