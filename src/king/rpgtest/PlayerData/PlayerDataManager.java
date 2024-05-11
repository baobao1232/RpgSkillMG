package king.rpgtest.PlayerData;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import king.rpgtest.ItemSystem.ItemListener;
import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillListener;
import king.rpgtest.SkillSystem.SkillLore;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerLevelChangeEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static king.rpgtest.SkillSystem.SkillManager.getSkillByName;

public class PlayerDataManager {
    private static final Map<UUID, PlayerData> playerDataCache = new HashMap<>();
    public static Map<UUID, PlayerData> getPlayerDataCache() {
        return playerDataCache;
    }
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private static final float BASE_SPEED = 0.2f;
    public static String rpgprefix = "§6RPG > §r";
    private static ItemManager itemManager = new ItemManager(Main.getPlugin()); // Thay thế Main.getPlugin() bằng tham chiếu đến plugin của bạn

    public static void loadPlayerData(Player player) {
        UUID playerUUID = player.getUniqueId();

        // Kiểm tra xem người chơi đã có dữ liệu trong cache chưa
        if (playerDataCache.containsKey(playerUUID)) {
            PlayerData playerData = playerDataCache.get(playerUUID);
            sendPlayerStats(player, playerData);
            displaySkills(player);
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
                    displaySkills(player);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            } else {
                // Nếu không có tệp JSON, tạo dữ liệu mới và lưu vào cache và tệp
                Stats defaultStats = new Stats(1, 1, 1, 1, 1, 1, 1, 0); // Stats mặc định
                int defaultMAXHP = defaultStats.getHP() * 10;
                int defaultMAXMP = defaultStats.getMP() * 5;

                // Tạo một đối tượng Map để lưu trữ thông tin về kỹ năng
                Map<Integer, String> defaultSlotSkills = new HashMap<>();
                defaultSlotSkills.put(45, "");
                defaultSlotSkills.put(46, "");
                defaultSlotSkills.put(47, "");
                defaultSlotSkills.put(48, "");
                defaultSlotSkills.put(49, "");
                defaultSlotSkills.put(50, "");

                // Tạo đối tượng PlayerData với thông tin mới
                PlayerData playerData = new PlayerData(playerUUID, player.getName(), "NEWBIE", 1, 0, 100, defaultStats, defaultSlotSkills, 10, 5, defaultMAXHP, defaultMAXMP);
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

    public static void savePlayerData(PlayerData playerData) {
        UUID playerUUID = playerData.getUUID();
        File playerFile = new File(Main.getPlugin().getDataFolder(), playerUUID + ".json");

        try {
            if (!playerFile.exists()) {
                playerFile.createNewFile();
            }

            // Sử dụng Gson để chuyển đổi đối tượng PlayerData thành chuỗi JSON định dạng đẹp
            String jsonData = gson.toJson(playerData);
            FileWriter writer = new FileWriter(playerFile);
            writer.write(jsonData); // Viết chuỗi JSON vào tệp
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static PlayerData readPlayerDataFromFile(UUID playerUUID) {
        // Thực hiện logic để đọc dữ liệu từ tệp JSON hoặc cơ sở dữ liệu
        // Trả về thông tin của người chơi dưới dạng PlayerData
        return null; // Hoặc trả về dữ liệu từ tệp hoặc cơ sở dữ liệu
    }

    public static void updatePlayerExpAndLevel(Player player, int expToAdd) {
        UUID playerUUID = player.getUniqueId();
        PlayerData playerData = playerDataCache.get(playerUUID);

        // Cập nhật kinh nghiệm của người chơi
        playerData.setEXP(playerData.getEXP() + expToAdd);

        // Kiểm tra nếu người chơi đạt đủ điều kiện để lên cấp
        if (playerData.getEXP() >= playerData.getEXPRequiredForNextLevel()) {
            // Tăng cấp độ của người chơi lên 1
            playerData.setLEVEL(playerData.getLEVEL() + 1);

            // Đặt lại giá trị kinh nghiệm của người chơi về 0
            playerData.setEXP(0);
            player.setTotalExperience(0);
            // Thiết lập lại kinh nghiệm cần để lên cấp tiếp theo
            playerData.setEXPRequiredForNextLevel(playerData.getEXPRequiredForNextLevel() * 2);
            Stats stats = playerData.getStats();
            stats.settotalPoints(stats.gettotalPoints() + 3);

            player.sendMessage("Chúc mừng bạn đã lên cấp độ mới! Cấp độ hiện tại: " + playerData.getLEVEL());
            player.sendMessage("Exp: " + playerData.getEXP());
            player.sendMessage("Need Exp: " + playerData.getEXPRequiredForNextLevel());
            player.sendMessage("TotalExp: " + player.getTotalExperience());
        }

        // Cập nhật dữ liệu trong cache
        playerDataCache.put(playerUUID, playerData);
        player.setLevel(playerData.getLEVEL());
    }

    public static void saveAllPlayerDataToJson() {
        Map<UUID, PlayerData> playerDataCache = PlayerDataManager.getPlayerDataCache();

        for (Map.Entry<UUID, PlayerData> entry : playerDataCache.entrySet()) {
            UUID playerUUID = entry.getKey();
            PlayerData playerData = entry.getValue();

            ItemListener.removePlayerStats(playerUUID);

            // Tạo tên tệp dựa trên UUID của người chơi
            String fileName = playerUUID.toString() + ".json";
            File playerFile = new File(Main.getPlugin().getDataFolder(), fileName);

            // Ghi dữ liệu người chơi vào tệp JSON
            try (FileWriter writer = new FileWriter(playerFile)) {
                // Sử dụng Gson để chuyển đối PlayerData thành JSON và ghi vào tệp
                String jsonData = gson.toJson(playerData);
                writer.write(jsonData);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void savePlayerDataonCache(Player player) {
        Map<UUID, PlayerData> playerDataCache = PlayerDataManager.getPlayerDataCache();
        UUID playerUUID = player.getUniqueId();
        if (playerDataCache.containsKey(playerUUID)) {
            PlayerData playerData = playerDataCache.get(playerUUID);

            // Lấy giáp đang được mặc
            ItemStack[] armorContents = player.getInventory().getArmorContents();
            for (ItemStack armor : armorContents) {
                if (armor != null && armor.getType() != Material.AIR) {
                    updatePlayerDataWithArmor(playerData, armor);
                }
            }

            // Lấy vũ khí đang cầm
            ItemStack mainHandItem = player.getInventory().getItemInMainHand();
            if (mainHandItem != null && mainHandItem.getType() != Material.AIR) {
                updatePlayerDataWithWeapon(playerData, mainHandItem);
            }

            // Tạo tên tệp dựa trên UUID của người chơi
            String fileName = playerUUID.toString() + ".json";
            File playerFile = new File(Main.getPlugin().getDataFolder(), fileName);

            // Sử dụng Gson để chuyển đổi đối tượng PlayerData thành chuỗi JSON định dạng đẹp
            Gson gson = new Gson();
            String jsonData = gson.toJson(playerData);

            // Ghi dữ liệu người chơi vào tệp JSON
            try (FileWriter writer = new FileWriter(playerFile)) {
                writer.write(jsonData);
            } catch (IOException e) {
                e.printStackTrace();
            }

            // Xoá cache sau khi lưu vào tệp JSON
            playerDataCache.remove(playerUUID);
        }
    }

    private static void updatePlayerDataWithArmor(PlayerData playerData, ItemStack armor) {

        // Lấy stats từ item giáp
        int str = itemManager.getStatFromItem(armor, "STR");
        int hp = itemManager.getStatFromItem(armor, "HP");
        int def = itemManager.getStatFromItem(armor, "DEF");
        int dex = itemManager.getStatFromItem(armor, "DEX");
        int mp = itemManager.getStatFromItem(armor, "MP");
        int spd = itemManager.getStatFromItem(armor, "SPD");

        // Trừ các chỉ số hiện tại của người chơi
        playerData.getStats().setSTR(playerData.getStats().getSTR() - str);
        playerData.getStats().setHP(playerData.getStats().getHP() - hp);
        playerData.getStats().setDEF(playerData.getStats().getDEF() - def);
        playerData.getStats().setDEX(playerData.getStats().getDEX() - dex);
        playerData.getStats().setMP(playerData.getStats().getMP() - mp);
        playerData.getStats().setSPD(playerData.getStats().getSPD() - spd);

    }

    private static void updatePlayerDataWithWeapon(PlayerData playerData, ItemStack weapon) {
        // Lấy stats từ item vũ khí
        int str = itemManager.getStatsFromWeap(weapon, "STR");
        int dex = itemManager.getStatsFromWeap(weapon, "DEX");
        int ap = itemManager.getStatsFromWeap(weapon, "AP");

        // Trừ các chỉ số hiện tại của người chơi
        playerData.getStats().setSTR(playerData.getStats().getSTR() - str);
        playerData.getStats().setSTR(playerData.getStats().getDEX() - dex);
        playerData.getStats().setSTR(playerData.getStats().getAP() - ap);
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

    public static void modifyStat(UUID playerUUID, String statType, int value, boolean isAddition) {
        PlayerData playerData = playerDataCache.get(playerUUID);
        Player player = Bukkit.getPlayer(playerUUID);
        if (playerData != null) {
            Stats stats = playerData.getStats();
            switch (statType.toLowerCase()) {
                case "hp":
                    if (isAddition) {
                        stats.setHP(stats.getHP() + value);
                        int maxHP = playerData.getMAXHP();
                        playerData.setMAXHP(maxHP);
                        player.setMaxHealth(maxHP);
                        player.setHealthScale(20.0);
                    } else {
                        stats.setHP(stats.getHP() - value);
                        int maxHP = playerData.getMAXHP();
                        playerData.setMAXHP(maxHP);
                        player.setMaxHealth(maxHP);
                        player.setHealthScale(20.0);
                    }

                    break;
                case "mp":
                    if (isAddition) {
                        stats.setMP(stats.getMP() + value);
                    } else {
                        int currentMP = stats.getMP();
                        if (currentMP >= value) {
                            stats.setMP(currentMP - value);
                        } else {
                            stats.setMP(0);
                        }
                    }
                    break;
                case "str":
                    if (isAddition) {
                        stats.setSTR(stats.getSTR() + value);
                    } else {
                        int currentSTR = stats.getSTR();
                        if (currentSTR >= value) {
                            stats.setSTR(currentSTR - value);
                        } else {
                            stats.setSTR(0);
                        }
                    }
                    break;
                case "dex":
                    if (isAddition) {
                        stats.setDEX(stats.getDEX() + value);
                    } else {
                        int currentDEX = stats.getDEX();
                        if (currentDEX >= value) {
                            stats.setDEX(currentDEX - value);
                        } else {
                            stats.setDEX(0);
                        }
                    }
                    break;
                case "ap":
                    if (isAddition) {
                        stats.setAP(stats.getAP() + value);
                    } else {
                        int currentAP = stats.getAP();
                        if (currentAP >= value) {
                            stats.setAP(currentAP - value);
                        } else {
                            stats.setAP(0);
                        }
                    }
                    break;
                case "spd":
                    if (isAddition) {
                        stats.setSPD(stats.getSPD() + value);
                        int speed = playerData.getStats().getSPD();
                        setPlayerSpeed(player, speed);
                    } else {
                        int currentSPD = stats.getSPD();
                        if (currentSPD >= value) {
                            stats.setSPD(currentSPD - value);
                            setPlayerSpeed(player, currentSPD - value);
                        } else {
                            stats.setSPD(0);
                            setPlayerSpeed(player, 0);
                        }
                    }
                    break;
                case "def":
                    if (isAddition) {
                        stats.setDEF(stats.getDEF() + value);
                    } else {
                        int currentDEF = stats.getDEF();
                        if (currentDEF >= value) {
                            stats.setDEF(currentDEF - value);
                        } else {
                            stats.setDEF(0);
                        }
                    }
                    break;
                case "totalpoints":
                    if (isAddition) {
                        stats.settotalPoints(stats.gettotalPoints() + value);
                    } else {
                        int currentTotalPoints = stats.gettotalPoints();
                        if (currentTotalPoints >= value) {
                            stats.settotalPoints(currentTotalPoints - value);
                        } else {
                            stats.settotalPoints(0);
                        }
                    }
                    break;
                default:
                    System.out.println("Loại chỉ số không hợp lệ.");
                    return;
            }
            playerData.setStats(stats);
            System.out.println((isAddition ? "Đã thêm " : "Đã trừ ") + value + " từ " + statType.toUpperCase() + " cho người chơi có UUID " + playerUUID);
        } else {
            System.out.println("Không tìm thấy người chơi có UUID " + playerUUID);
        }
    }


    public static void subtractStat(UUID playerUUID, String statType, int valueToSubtract) {
        PlayerData playerData = playerDataCache.get(playerUUID);
        Player player = Bukkit.getPlayer(playerUUID);
        if (playerData != null) {
            Stats stats = playerData.getStats();
            switch (statType.toLowerCase()) {
                case "hp":
                    stats.setHP(stats.getHP() - valueToSubtract);
                    double currentHealthDouble = player.getHealth();
                    int currentHealth = (int) currentHealthDouble;
                    int maxHP = playerData.getMAXHP();
                    playerData.setMAXHP(maxHP);
                    player.setMaxHealth(maxHP);
                    player.setHealthScale(20.0);

                    if(currentHealth >= maxHP){
                        player.setHealth(maxHP);
                    }else{
                        player.setHealth(currentHealth);
                    }
                    break;
                case "mp":
                    int currentMP = stats.getMP();
                    if (currentMP >= valueToSubtract) {
                        stats.setMP(currentMP - valueToSubtract);
                    } else {
                        stats.setMP(0);
                    }
                    break;
                case "str":
                    int currentSTR = stats.getSTR();
                    if (currentSTR >= valueToSubtract) {
                        stats.setSTR(currentSTR - valueToSubtract);
                    } else {
                        stats.setSTR(0);
                    }
                    break;
                case "dex":
                    int currentDEX = stats.getDEX();
                    if (currentDEX >= valueToSubtract) {
                        stats.setDEX(currentDEX - valueToSubtract);
                    } else {
                        stats.setDEX(0);
                    }
                    break;
                case "ap":
                    int currentAP = stats.getAP();
                    if (currentAP >= valueToSubtract) {
                        stats.setAP(currentAP - valueToSubtract);
                    } else {
                        stats.setAP(0);
                    }
                    break;
                case "spd":
                    int currentSPD = stats.getSPD();
                    if (currentSPD >= valueToSubtract) {
                        stats.setSPD(currentSPD - valueToSubtract);
                        setPlayerSpeed(player, currentSPD - valueToSubtract);
                    } else {
                        stats.setSPD(0);
                        setPlayerSpeed(player, 0);
                    }
                    break;
                case "def":
                    int currentDEF = stats.getDEF();
                    if (currentDEF >= valueToSubtract) {
                        stats.setDEF(currentDEF - valueToSubtract);
                    } else {
                        stats.setDEF(0);
                    }
                    break;
                case "totalpoints":
                    int currentTotalPoints = stats.gettotalPoints();
                    if (currentTotalPoints >= valueToSubtract) {
                        stats.settotalPoints(currentTotalPoints - valueToSubtract);
                    } else {
                        stats.settotalPoints(0);
                    }
                    break;
                default:
                    System.out.println("Loại chỉ số không hợp lệ.");
                    return;
            }
            playerData.setStats(stats);
            System.out.println("Đã trừ " + valueToSubtract + " từ " + statType.toUpperCase() + " cho người chơi có UUID " + playerUUID);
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
            player.setHealthScale(20.0);
            playerData.setEXPRequiredForNextLevel(100);
            playerData.setCURRENTHP(defaultMAXHP);
            playerData.setMAXHP(defaultMAXHP);
            playerData.setCURRENTMP(defaultMAXMP);
            playerData.setMAXMP(defaultMAXMP);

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

    public static void displaySkills(Player player) {
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        if (playerData != null) {
            Inventory hotbar = player.getInventory();

            // Lấy danh sách kỹ năng từ cache của người chơi
            Map<Integer, String> slotSkills = playerData.getSLOTSKILL();

            // Duyệt qua các slot trong hotbar (từ 45 đến 53)
            for (int cacheSlot = 45; cacheSlot <= 53; cacheSlot++) {
                // Kiểm tra xem tên kỹ năng không rỗng
                if (slotSkills.containsKey(cacheSlot)) {
                    String skillName = slotSkills.get(cacheSlot);
                    // Kiểm tra xem tên kỹ năng có null không
                    if (skillName != null) {
                        Skill skill = getSkillByName(skillName);
                        // Kiểm tra xem kỹ năng có null không
                        if (skill != null) {
                            // Tạo ItemStack để đặt vào hotbar
                            ItemStack skillItem = createSkillItem(skillName);
                            skillItem = SkillLore.addLore(skillItem, skillName, skill.getDamage(), skill.getCooldown(), skill.getMana(), skill.getLevelRequired());
                            hotbar.setItem(convertCacheslot(cacheSlot), skillItem);
                            player.sendMessage(skillName);
                        } else {
                            // Nếu không có kỹ năng tương ứng với tên, đặt GLASS vào slot đó
                            hotbar.setItem(convertCacheslot(cacheSlot), new ItemStack(Material.GLASS));
                        }
                    } else {
                        // Nếu tên kỹ năng là null, đặt GLASS vào slot đó
                        hotbar.setItem(convertCacheslot(cacheSlot), new ItemStack(Material.GLASS));
                    }
                } else {
                    // Nếu slot không có kỹ năng, đặt GLASS vào slot đó
                    hotbar.setItem(convertCacheslot(cacheSlot), new ItemStack(Material.GLASS));
                }
            }
        }
    }


    private static ItemStack createSkillItem(String name) {
        ItemStack item;
        if (!name.isEmpty()) {
            item = new ItemStack(Material.PAPER); // Sử dụng loại Material phù hợp nếu tên kỹ năng không rỗng
        } else {
            item = new ItemStack(Material.GLASS); // Sử dụng loại Material phù hợp nếu tên kỹ năng rỗng
        }
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName(name);
        item.setItemMeta(meta);
        return item;
    }

    public static int convertCacheslot(int cacheSlot){
        switch (cacheSlot) {
            case 45:
                return 3;
            case 46:
                return 4;
            case 47:
                return 5;
            case 48:
                return 6;
            case 49:
                return 7;
            case 50:
                return 8;
            default:
                // Trả về giá trị ban đầu nếu không phải là các cacheSlot được chỉ định
                return cacheSlot;
        }
    }

    public static void setPlayerSpeed(Player player, int spd) {
        // Tính toán tốc độ dựa trên điểm SPD
        float newSpeed = BASE_SPEED + (spd * 0.001f); // Mỗi điểm tăng lên 0.01 tốc độ

        // Giới hạn tốc độ trong khoảng [-1, 1]
        newSpeed = Math.max(-1f, Math.min(1f, newSpeed));

        // Đặt tốc độ mới cho player
        player.setWalkSpeed(newSpeed);
    }

    public static String displayClass(String className) {
        switch (className) {
            case "PHAPSUNGUYENTO":
                return "§cPS";
            case "HIEPKHACH":
                return "§eHK";
            case "BACTHAYPHAOSUNG":
                return "§aBT";
            default:
                return "§NEW"; // Màu xám cho lớp mặc định
        }
    }

    public static String formatChat(String playerName, int playerLV, String playerClass, String message) {
        return "§7[" + playerLV + "] " + "[" + playerClass + "§7] [" + playerName + "§7] > §f " + message;
    }


}
