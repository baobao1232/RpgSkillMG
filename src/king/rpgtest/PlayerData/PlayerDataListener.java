package king.rpgtest.PlayerData;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;

public class PlayerDataListener implements Listener {

    private final JavaPlugin plugin;

    public PlayerDataListener(JavaPlugin plugin) {
        this.plugin = plugin;
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs(); // Tạo thư mục và các thư mục con nếu cần
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        UUID playerUUID = player.getUniqueId();

        // Kiểm tra xem người chơi đã từng kết nối trước đó hay không
        if (!player.hasPlayedBefore()) {
            // Nếu đây là lần đầu tiên người chơi tham gia máy chủ
            PlayerData playerData = new PlayerData(playerUUID, player.getName(), "NEWBIE", 1, 0, new Stats(0, 0, 0, 0, 0, 0));

            // Lưu thông tin người chơi vào tệp JSON
            savePlayerData(playerData);
        } else {
            // Nếu người chơi đã từng kết nối trước đó
            File playerFile = new File(plugin.getDataFolder(), playerUUID + ".json");

            // Kiểm tra xem tệp JSON của người chơi có tồn tại không
            if (playerFile.exists()) {
                // Nếu có, đọc dữ liệu từ tệp và gửi thông tin stats cho người chơi
                try {
                    String jsonData = new String(Files.readAllBytes(Paths.get(playerFile.getPath())));
                    PlayerData playerData = PlayerData.fromJson(jsonData);
                    debugPlayerStats(player, playerData); // Gửi thông tin debug về stats của người chơi
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // Phương thức để lưu thông tin của người chơi vào tệp JSON
    private void savePlayerData(PlayerData playerData) {
        File playerFile = new File(plugin.getDataFolder(), playerData.getUUID() + ".json");

        try {
            if (!playerFile.exists()) {
                playerFile.createNewFile();
            }

            Files.write(Paths.get(playerFile.getPath()), playerData.toJSON().getBytes());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Phương thức để gửi thông tin debug về stats của người chơi cho họ
    private void debugPlayerStats(Player player, PlayerData playerData) {
        // Gửi thông tin debug về stats của người chơi cho họ
        player.sendMessage("Debug: Stats của bạn: " + playerData.getStats().toJSON());
    }
}
