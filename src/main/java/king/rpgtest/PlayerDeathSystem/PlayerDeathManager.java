package king.rpgtest.PlayerDeathSystem;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class PlayerDeathManager {
    // Set để lưu trữ UUID của người chơi đang chết
    private static final Set<UUID> deadPlayers = new HashSet<>();

    // Thêm người chơi vào danh sách chết
    public static void addDeadPlayer(UUID playerUUID) {
        deadPlayers.add(playerUUID);
    }

    // Xóa người chơi khỏi danh sách chết
    public static void removeDeadPlayer(UUID playerUUID) {
        deadPlayers.remove(playerUUID);
    }

    // Kiểm tra xem người chơi có đang chết hay không
    public static boolean isPlayerDead(UUID playerUUID) {
        return deadPlayers.contains(playerUUID);
    }
}