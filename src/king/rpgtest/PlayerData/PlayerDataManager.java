package king.rpgtest.PlayerData;

import king.rpgtest.Main;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerDataManager {
    private static final Map<UUID, PlayerData> playerDataCache = new HashMap<>();
    public static Map<UUID, PlayerData> getPlayerDataCache() {
        return playerDataCache;
    }

    public static void loadPlayerData(Player player) {
        UUID playerUUID = player.getUniqueId();

        // Kiểm tra xem người chơi đã có dữ liệu trong cache chưa
        if (playerDataCache.containsKey(playerUUID)) {
            PlayerData playerData = playerDataCache.get(playerUUID);
            sendPlayerStats(player, playerData);
        } else {
            // Nếu không có dữ liệu trong cache, đọc từ tệp JSON hoặc tạo mới
            File playerFile = new File(Main.getPlugin().getDataFolder(), playerUUID + ".json");

            if (playerFile.exists()) {
                // Nếu có tệp JSON, đọc dữ liệu từ tệp
                try {
                    String jsonData = new String(Files.readAllBytes(Paths.get(playerFile.getPath())));
                    PlayerData playerData = PlayerData.fromJson(jsonData);
                    playerDataCache.put(playerUUID, playerData);
                    sendPlayerStats(player, playerData);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            } else {
                // Nếu không có tệp JSON, tạo dữ liệu mới và lưu vào cache và tệp
                Stats defaultStats = new Stats(1, 1, 1, 1, 1, 1, 1, 0); // Stats mặc định
                int defaultMAXHP = defaultStats.getHP() * 10;
                int defaultMAXMP = defaultStats.getMP() * 5;
                PlayerData playerData = new PlayerData(playerUUID, player.getName(), "NEWBIE", 1, 0, 100, defaultStats, 10, 5, defaultMAXHP, defaultMAXMP);
                playerDataCache.put(playerUUID, playerData);
                savePlayerData(playerData);
                sendPlayerStats(player, playerData);
            }
        }
    }

    public static void sendPlayerStats(Player player, PlayerData playerData) {
        // Gửi thông tin về stats của người chơi cho họ
        player.sendMessage("Stats của bạn: " + playerData.getStats().toJSON());
    }

    private static void savePlayerData(PlayerData playerData) {
        UUID playerUUID = playerData.getUUID();
        File playerFile = new File(Main.getPlugin().getDataFolder(), playerUUID + ".json");

        try {
            if (!playerFile.exists()) {
                playerFile.createNewFile();
            }

            Files.write(Paths.get(playerFile.getPath()), playerData.toJSON().getBytes());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static PlayerData readPlayerDataFromFile(UUID playerUUID) {
        // Thực hiện logic để đọc dữ liệu từ tệp JSON hoặc cơ sở dữ liệu
        // Trả về thông tin của người chơi dưới dạng PlayerData
        return null; // Hoặc trả về dữ liệu từ tệp hoặc cơ sở dữ liệu
    }

    public static void updatePlayerExpAndLevel(UUID playerUUID, int expToAdd) {
        if (playerDataCache.containsKey(playerUUID)) {
            PlayerData playerData = playerDataCache.get(playerUUID);
            int currentExp = playerData.getEXP();
            int newExp = currentExp + expToAdd;

            playerData.setEXP(newExp);

            while (newExp >= playerData.getEXPRequiredForNextLevel()) {
                playerData.setLEVEL(playerData.getLEVEL() + 1);
                newExp -= playerData.getEXPRequiredForNextLevel();
                playerData.calculateExpRequiredForNextLevel();
            }

            Player player = Bukkit.getPlayer(playerUUID);
            if (player != null) {
                player.sendMessage("Bạn đã lên cấp " + playerData.getLEVEL());
                player.setLevel(playerData.getLEVEL());

                // Tính lại expPercent sau khi cập nhật EXPRequiredForNextLevel
                float expPercent = (float) newExp / playerData.getEXPRequiredForNextLevel();
                // Đảm bảo expPercent không vượt quá 1
                expPercent = Math.min(expPercent, 1.0f);
                player.setExp(expPercent);
                player.sendMessage("Exp con lai: " + expPercent);
            }

            playerDataCache.put(playerUUID, playerData); // Cập nhật cache
        } else {
            System.out.println("Người chơi không tồn tại trong cache.");
        }
    }




    public static void saveAllPlayerDataToJson() {
        Map<UUID, PlayerData> playerDataCache = PlayerDataManager.getPlayerDataCache();

        for (Map.Entry<UUID, PlayerData> entry : playerDataCache.entrySet()) {
            UUID playerUUID = entry.getKey();
            PlayerData playerData = entry.getValue();

            // Tạo tên tệp dựa trên UUID của người chơi
            String fileName = playerUUID.toString() + ".json";
            File playerFile = new File(Main.getPlugin().getDataFolder(), fileName);

            // Ghi dữ liệu người chơi vào tệp JSON
            try (FileWriter writer = new FileWriter(playerFile)) {
                writer.write(playerData.toJSON());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

    }

    public static void savePlayerDataonCache(Player player) {
        Map<UUID, PlayerData> playerDataCache = PlayerDataManager.getPlayerDataCache();
        UUID playerUUID = player.getUniqueId();
        if(playerDataCache.containsKey(playerUUID)){
            PlayerData playerData = playerDataCache.get(playerUUID);

            // Tạo tên tệp dựa trên UUID của người chơi
            String fileName = playerUUID.toString() + ".json";
            File playerFile = new File(Main.getPlugin().getDataFolder(), fileName);

            // Ghi dữ liệu người chơi vào tệp JSON
            try (FileWriter writer = new FileWriter(playerFile)) {
                writer.write(playerData.toJSON());
            } catch (IOException e) {
                e.printStackTrace();
            }

            // Xoá cache sau khi lưu vào tệp JSON
            playerDataCache.remove(playerUUID);
        }
    }

    public static void savePlayerDatainCache(Player player) {
        Map<UUID, PlayerData> playerDataCache = PlayerDataManager.getPlayerDataCache();
        UUID playerUUID = player.getUniqueId();

        // Tạo tên tệp dựa trên UUID của người chơi
        String fileName = playerUUID.toString() + ".json";
        File playerFile = new File(Main.getPlugin().getDataFolder(), fileName);

        // Kiểm tra xem tệp JSON có tồn tại không
        if (playerFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(playerFile))) {
                StringBuilder jsonData = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    jsonData.append(line);
                }

                // Chuyển dữ liệu JSON thành đối tượng PlayerData và lưu vào cache
                PlayerData playerData = PlayerData.fromJson(jsonData.toString());
                playerDataCache.put(playerUUID, playerData);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void addStat(UUID playerUUID, String statType, int valueToAdd) {
        PlayerData playerData = playerDataCache.get(playerUUID);
        if (playerData != null) {
            Stats stats = playerData.getStats();
            switch (statType.toLowerCase()) {
                case "hp":
                    stats.setHP(stats.getHP() + valueToAdd);
                    break;
                case "mp":
                    stats.setMP(stats.getMP() + valueToAdd);
                    break;
                case "str":
                    stats.setSTR(stats.getSTR() + valueToAdd);
                    break;
                case "dex":
                    stats.setDEX(stats.getDEX() + valueToAdd);
                    break;
                case "ap":
                    stats.setAP(stats.getAP() + valueToAdd);
                    break;
                case "spd":
                    stats.setSPD(stats.getSPD() + valueToAdd);
                    break;
                case "def":
                    stats.setDEF(stats.getDEF() + valueToAdd);
                    break;
                case "totalpoints":
                    stats.settotalPoints(stats.gettotalPoints() + valueToAdd);
                    break;
                default:
                    System.out.println("Loại chỉ số không hợp lệ.");
                    return;
            }
            playerData.setStats(stats);
            System.out.println("Đã thêm " + valueToAdd + " vào " + statType.toUpperCase() + " cho người chơi có UUID " + playerUUID);
        } else {
            System.out.println("Không tìm thấy người chơi có UUID " + playerUUID);
        }
    }

    // Hàm để cập nhật CURRENT MP
    public static void updateCurrentMP(UUID playerUUID, int currentMP) {
        if (playerDataCache.containsKey(playerUUID)) {
            PlayerData playerData = playerDataCache.get(playerUUID);
            playerData.setCURRENTMP(currentMP);
            playerDataCache.put(playerUUID, playerData);
        }
    }

    public static void resetPlayerStats(UUID playerUUID, Player player) {
        if (playerDataCache.containsKey(playerUUID)) {
            // Lấy dữ liệu của người chơi từ cache
            PlayerData playerData = playerDataCache.get(playerUUID);

            // Thiết lập lại stats về giá trị mặc định
            Stats defaultStats = new Stats(1, 1, 1, 1, 1, 1, 1, 0); // Stats mặc định
            int defaultMAXHP = defaultStats.getHP() * 10;
            int defaultMAXMP = defaultStats.getMP() * 5;
            playerData.setStats(defaultStats);
            playerData.setLEVEL(1);
            playerData.setEXP(0);
            playerData.setEXPRequiredForNextLevel(100);
            playerData.setCURRENTHP(defaultMAXHP);
            playerData.setCURRENTMP(defaultMAXMP);

            // Cập nhật dữ liệu trong cache
            playerDataCache.put(playerUUID, playerData);

            // Lưu dữ liệu mới vào tệp
            savePlayerData(playerData);

            // Gửi thông điệp cho người chơi
            Player playerReset = Bukkit.getPlayer(playerUUID);
            if (playerReset != null) {
                playerReset.sendMessage("Stats của bạn đã được reset về giá trị mặc định.");
            }
        } else {
            player.sendMessage("Người chơi không tồn tại trong cache.");
        }
    }

}
