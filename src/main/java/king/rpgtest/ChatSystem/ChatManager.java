package king.rpgtest.ChatSystem;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ChatManager {
    private static File file;
    private static FileConfiguration muteData;
    private static HashMap<UUID, Long> mutedPlayers = new HashMap<>();

    // Khởi tạo file mute.yml
    public static void setup() {
        file = new File(Bukkit.getServer().getPluginManager().getPlugin("RPGTest").getDataFolder(), "mute.yml");

        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        muteData = YamlConfiguration.loadConfiguration(file);
        loadMutedPlayers();
    }

    // Lưu dữ liệu vào mute.yml
    public static void save() {
        try {
            muteData.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Load danh sách mute khi server khởi động
    private static void loadMutedPlayers() {
        if (muteData.getConfigurationSection("muted") == null) return;
        for (String key : muteData.getConfigurationSection("muted").getKeys(false)) {
            UUID playerUUID = UUID.fromString(key);
            long unmuteTime = muteData.getLong("muted." + key + ".unmuteTime");

            if (unmuteTime > System.currentTimeMillis() || unmuteTime == -1) {
                mutedPlayers.put(playerUUID, unmuteTime);
            } else {
                muteData.set("muted." + key, null); // Xóa nếu mute đã hết hạn
            }
        }
        save();
    }

    // Kiểm tra người chơi có bị mute không
    public static boolean isMuted(Player player) {
        return mutedPlayers.containsKey(player.getUniqueId()) && (mutedPlayers.get(player.getUniqueId()) > System.currentTimeMillis() || mutedPlayers.get(player.getUniqueId()) == -1);
    }

    // Mute người chơi
    public static void mutePlayer(Player player, long duration, String admin) {
        long unmuteTime = (duration > 0) ? System.currentTimeMillis() + (duration * 1000) : -1;
        mutedPlayers.put(player.getUniqueId(), unmuteTime);

        muteData.set("muted." + player.getUniqueId() + ".unmuteTime", unmuteTime);
        muteData.set("muted." + player.getUniqueId() + ".mutedBy", admin);
        save();
    }

    // Unmute người chơi
    public static void unmutePlayer(Player player) {
        mutedPlayers.remove(player.getUniqueId());
        muteData.set("muted." + player.getUniqueId(), null);
        save();
    }

    public static Map<UUID, Long> getMutedPlayers() {
        return mutedPlayers;
    }
}
