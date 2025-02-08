package king.rpgtest.PlayerData;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import eu.decentsoftware.holograms.api.DHAPI;
import eu.decentsoftware.holograms.api.holograms.Hologram;
import king.rpgtest.Class.BacThayPhaoSung.BacThayPhaoSungListener;
import king.rpgtest.Class.KiSi.KiSiListener;
import king.rpgtest.Class.KiemKhach.KiemKhachListener;
import king.rpgtest.Class.MucSu.MucSuListener;
import king.rpgtest.Class.Newbie.NewbieListener;
import king.rpgtest.Class.PhapSuNguyenTo.PhapSuNguyenToListener;
import king.rpgtest.Class.ThuatSi.ThuatSiListener;
import king.rpgtest.ItemSystem.ItemListener;
import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.PlayerUntil;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Cast.CastManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillLore;
import king.rpgtest.SkillSystem.SkillManager;
import king.rpgtest.effect.CastSkillParticles;
import org.black_ixx.playerpoints.PlayerPoints;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import net.md_5.bungee.api.ChatColor;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static king.rpgtest.SkillSystem.SkillManager.getSkillByName;

public class PlayerDataManager {
    private static final Map<UUID, PlayerData> playerDataCache = new HashMap<>();
    public static Map<UUID, PlayerData> getPlayerDataCache() {
        return playerDataCache;
    }
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private static final float BASE_SPEED = 0.2f;
    public static String rpgprefix = "§6RPG > §r";
    public static DecimalFormat decimalFormat = new DecimalFormat("#,###");
    private static ItemManager itemManager = new ItemManager(Main.getPlugin()); // Thay thế Main.getPlugin() bằng tham chiếu đến plugin của bạn    public static DecimalFormat decimalFormat = new DecimalFormat("#,###");
    private static PlayerPoints playerPoints = Main.getPlayerPoints();
    private final static File playerFolder = new File(Main.getPlugin().getDataFolder(), "user");
    private static final Map<Player, Hologram> playerHolograms = new HashMap<>();
    private final Map<String, String> currentHolograms = new HashMap<>();

    public static void loadPlayerData(Player player) {
        UUID playerUUID = player.getUniqueId();
        LocalDateTime currentTime = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedTime = currentTime.format(formatter);
        Bukkit.getLogger().info("Player folder path: " + playerFolder.getAbsolutePath());

        // Kiểm tra xem người chơi đã có dữ liệu trong cache chưa
        if (playerDataCache.containsKey(playerUUID)) {
            PlayerData playerData = playerDataCache.get(playerUUID);
            sendPlayerStats(player, playerData);
            displaySkills(player);
        } else {
            // Nếu không có dữ liệu trong cache, đọc từ tệp JSON hoặc tạo mới
            File playerFile = new File(playerFolder, playerUUID + ".json");


            if (playerFile.exists()) {
                // Nếu có tệp JSON, đọc dữ liệu từ tệp
                try {
                    String jsonData = new String(Files.readAllBytes(Paths.get(playerFile.getPath())));
                    PlayerData playerData = PlayerData.fromJson(jsonData);
                    player.setHealth(playerData.getCURRENTHP());
                    playerDataCache.put(playerUUID, playerData);
                    sendPlayerStats(player, playerData);
                    displaySkills(player);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            } else {
                // Nếu không có tệp JSON, tạo dữ liệu mới và lưu vào cache và tệp
                Stats defaultStats = new Stats(1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0); // Stats mặc định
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

                List<String> defaultFriendsList = new ArrayList<>();
                defaultFriendsList.add("KingCiC");
                List<String> defaultSubCLASS = new ArrayList<>();

                Map<String, Integer> defaultElements = new HashMap<>();
                defaultElements.put("FIRE", 0);
                defaultElements.put("WATER", 0);

                Map<String, Integer> defaultSkills = new HashMap<>();
                Map<Integer, String> deathInventory = new HashMap<>(); // Hoặc kiểu dữ liệu khác nếu cần

                // Tạo đối tượng PlayerData với thông tin mới
                PlayerData playerData = new PlayerData(
                        playerUUID,
                        player.getName(),
                        formattedTime,
                        "NEWBIE",
                        defaultSubCLASS,
                        1,
                        0,
                        100,
                        defaultStats,
                        defaultSlotSkills,
                        10,
                        5,
                        defaultMAXHP,
                        defaultMAXMP,
                        defaultFriendsList,
                        new ArrayList<>(),
                        new ArrayList<>(),
                        new ArrayList<>(),
                        defaultElements, // Thêm ELEMENTS mặc định
                        defaultSkills,
                        0,
                        0,
                        1,
                        deathInventory
                );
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
        Bukkit.getLogger().info("day la save player data");
        Bukkit.getLogger().info("Player folder path: " + playerFolder.getAbsolutePath());

        UUID playerUUID = playerData.getUUID();
        if (!playerFolder.exists()) {
            playerFolder.mkdirs(); // Tạo thư mục nếu chưa tồn tại
        }
        File playerFile = new File(playerFolder, playerUUID + ".json");

        try {
            if (!playerFile.exists()) {
                playerFile.createNewFile();
            }

            // Sử dụng Gson để chuyển đổi đối tượng PlayerData thành chuỗi JSON định dạng đẹp
            String jsonData = gson.toJson(playerData);
            //Bukkit.getLogger().info("Saving player data: " + jsonData); // In ra nội dung JSON để kiểm tra

            try (FileWriter writer = new FileWriter(playerFile)) {
                writer.write(jsonData); // Viết chuỗi JSON vào tệp
            }
        } catch (IOException e) {
            // Ghi thông báo lỗi chi tiết
            System.err.println("Lỗi khi lưu dữ liệu người chơi " + playerUUID + ": " + e.getMessage());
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
        while (playerData.getEXP() >= playerData.getEXPRequiredForNextLevel()) {
            // Tăng cấp độ của người chơi lên 1
            playerData.setLEVEL(playerData.getLEVEL() + 1);

            // Cập nhật tổng kinh nghiệm
            player.setTotalExperience(player.getTotalExperience() + playerData.getEXPRequiredForNextLevel());

            // Đặt lại giá trị kinh nghiệm của người chơi
            playerData.setEXP(playerData.getEXP() - playerData.getEXPRequiredForNextLevel());

            // Thiết lập lại kinh nghiệm cần để lên cấp tiếp theo từ bản đồ expRequirements
            playerData.setEXPRequiredForNextLevel(PlayerData.getExpRequirementForLevel(playerData.getLEVEL() + 1));

            // Cập nhật điểm thống kê
            Stats stats = playerData.getStats();
            stats.settotalPoints(stats.gettotalPoints() + 3);

            player.sendMessage("Chúc mừng bạn đã lên cấp độ mới! Cấp độ hiện tại: " + playerData.getLEVEL());
            player.sendMessage("Exp: " + playerData.getEXP());
            player.sendMessage("Need Exp: " + playerData.getEXPRequiredForNextLevel());
            player.sendMessage("TotalExp: " + player.getTotalExperience());

            // Tăng điểm kỹ năng
            int skillP = playerData.getStats().getSkillPoints();
            playerData.getStats().setSkillPoints(skillP + 1);
        }

        // Cập nhật dữ liệu trong cache
        playerDataCache.put(playerUUID, playerData);
        player.setLevel(playerData.getLEVEL());
    }

    public static void saveAllPlayerDataToJson() {
        Map<UUID, PlayerData> playerDataCache = PlayerDataManager.getPlayerDataCache();
        Bukkit.getLogger().info("Player folder path: " + playerFolder.getAbsolutePath());

        for (Map.Entry<UUID, PlayerData> entry : playerDataCache.entrySet()) {
            UUID playerUUID = entry.getKey();
            Player player = Bukkit.getPlayer(playerUUID); // Lấy đối tượng Player
            PlayerData playerData = entry.getValue();

            if (player != null) { // Kiểm tra xem người chơi có tồn tại không
                // Cập nhật CURRENTHP từ sức khỏe hiện tại
                playerData.setCURRENTHP((int) player.getHealth());
            }

            ItemListener.removePlayerStats(playerUUID);

            // Tạo tên tệp dựa trên UUID của người chơi
            String fileName = playerUUID.toString() + ".json";
            File playerFile = new File(playerFolder, fileName);

            // Ghi dữ liệu người chơi vào tệp JSON
            try (FileWriter writer = new FileWriter(playerFile)) {
                // Sử dụng Gson để chuyển đối PlayerData thành JSON và ghi vào tệp
                String jsonData = gson.toJson(playerData);
                writer.write(jsonData);
            } catch (IOException e) {
                // Log lỗi nếu xảy ra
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
            File playerFile = new File(playerFolder, fileName);


            // Sử dụng Gson để chuyển đổi đối tượng PlayerData thành chuỗi JSON định dạng đẹp
            String jsonData = gson.toJson(playerData);

            // Ghi dữ liệu người chơi vào tệp JSON
            try (FileWriter writer = new FileWriter(playerFile)) {
                writer.write(jsonData);
            } catch (IOException e) {
                // Log lỗi nếu xảy ra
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
        File playerFile = new File(playerFolder, fileName);


        // Kiểm tra xem tệp JSON có tồn tại không
        if (playerFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(playerFile))) {
                // Đọc toàn bộ dữ liệu JSON từ tệp
                StringBuilder jsonData = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    jsonData.append(line);
                }

                // Sử dụng Gson để chuyển dữ liệu JSON thành đối tượng PlayerData
                PlayerData playerData = gson.fromJson(jsonData.toString(), PlayerData.class);

                // Lưu vào cache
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
                        playerData.setMAXMP(playerData.getMAXMP());
                    } else {
                        int currentMP = stats.getMP();
                        if (currentMP >= value) {
                            stats.setMP(currentMP - value);
                            // Giảm MAXMP đi 5 mỗi lần trừ MP nếu MAXMP lớn hơn 5
                            int currentMaxMP = playerData.getMAXMP();
                            if (currentMaxMP > 5) {
                                int newMaxMP = currentMaxMP - 5; // Giảm 5 MAXMP
                                playerData.setMAXMP(newMaxMP); // Cập nhật MAXMP mới
                            }
                        } else {
                            stats.setMP(1);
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
                            stats.setSTR(1);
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
                            stats.setDEX(1);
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
                            stats.setAP(1);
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
                            stats.setSPD(1);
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
                            stats.setDEF(1);
                        }
                    }
                    break;
                case "xpbonus":
                    if(isAddition){
                        stats.setXPBONUS(stats.getXPBONUS() + value);
                    }else{
                        int currentXP = stats.getXPBONUS();
                        if(currentXP >= value){
                            stats.setXPBONUS(currentXP - value);
                        }else{
                            stats.setXPBONUS(0);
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
                case "skillpoints":
                    if (isAddition){
                        stats.setSkillPoints(stats.getSkillPoints() + value);
                    } else {
                        int currentSkillPoints = stats.getSkillPoints();
                        if (currentSkillPoints >= value) {
                            stats.setSkillPoints(currentSkillPoints - value);
                        } else{
                            stats.setSkillPoints(0);
                        }
                    }
                    break;
                case "atkspd":
                    if (isAddition){
                        stats.setATKSPD(stats.getATKSPD() + value);
                    }else{
                        int currentAtkSPD = stats.getATKSPD();
                        if (currentAtkSPD >= value){
                            stats.setATKSPD(currentAtkSPD - value);
                        } else {
                            stats.setATKSPD(1);
                        }
                    }
                    break;
                case "level":
                    if (isAddition){
                        int currentLevel = playerData.getLEVEL();
                        int newLevel = currentLevel + value;
                        playerData.setLEVEL(newLevel);
                        player.setLevel(newLevel);
                    }else{

                    }
                    break;
                default:
                    Bukkit.getLogger().info("Loại chỉ số không hợp lệ.");
                    return;
            }
            playerData.setStats(stats);
            Bukkit.getLogger().info((isAddition ? "Đã thêm " : "Đã trừ ") + value + " từ " + statType.toUpperCase() + " cho người chơi có UUID " + playerUUID);
        } else {
            Bukkit.getLogger().info("Không tìm thấy người chơi có UUID " + playerUUID);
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

            playerData.setLEVEL(1);
            playerData.setEXP(0);
            playerData.setEXPRequiredForNextLevel(100);  // Giá trị mặc định
            playerData.setCLASS("NEWBIE");  // Lớp mặc định
            playerData.setSUBCLASS(new ArrayList<>());
            playerData.setStats(new Stats( // Reset tất cả stats về mặc định
                    1, 1, 1, 1, 1, 1, 1, 0, 1, 1, 0
            ));
            playerData.setMAXHP(10);
            playerData.setMAXMP(5);      // Max MP
            playerData.setCURRENTHP(10);
            playerData.setCURRENTMP(5);  // MP hiện tại mặc định
            playerData.setFriendsList(new ArrayList<>()); // Xóa danh sách bạn bè
            playerData.clearEnemies();
            playerData.setSkills(new HashMap<>());       // Reset tất cả kỹ năng
            playerData.setSLOTSKILL(new HashMap<>());    // Reset vị trí kỹ năng
            playerData.setKILL(0);
            // Thiết lập mặc định trên server cho player (nếu đang online)
            Player resetPlayer = Bukkit.getPlayer(playerUUID);
            if (resetPlayer != null) {
                resetPlayer.setLevel(1);
                resetPlayer.setExp(0);
                resetPlayer.setMaxHealth(10);
                resetPlayer.setHealth(10);
                resetPlayer.setWalkSpeed(0.2f);
            }

            // Cập nhật dữ liệu trong cache
            playerDataCache.put(playerUUID, playerData);

            // Lưu dữ liệu mới vào tệp
            savePlayerData(playerData);
        } else {
            player.sendMessage("Người chơi không tồn tại trong cache.");
        }
    }

    public static void displaySkills(Player player) {
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        if (playerData != null) {
            if(player.getGameMode() == GameMode.CREATIVE){
                return;
            }

            Inventory hotbar = player.getInventory();

            // Lấy danh sách kỹ năng từ cache của người chơi
            Map<Integer, String> slotSkills = playerData.getSLOTSKILL();

            // Duyệt qua các slot trong hotbar (từ 45 đến 53)
            for (int cacheSlot = 45; cacheSlot <= 53; cacheSlot++) {
                // Kiểm tra xem tên kỹ năng không rỗng
                if (slotSkills.containsKey(cacheSlot)) {
                    String skillName = SkillManager.extractName(ChatColor.stripColor(slotSkills.get(cacheSlot)));
                    // Kiểm tra xem tên kỹ năng có null không
                    if (skillName != null) {
                        Skill skill = getSkillByName(skillName);
                        int skillLevel = playerData.getSkillLevel(skillName);
                        // Kiểm tra xem kỹ năng có null không
                        if (skill != null) {
                            // Tạo ItemStack để đặt vào hotbar
                            ItemStack skillItem = createSkillItem(skillName);
                            skillItem = SkillLore.addLore(skillItem, skill.getName(), skill.getDamage(), skill.getCooldown(), skill.getMana(), skill.getLevelRequired(), skillLevel, skill.getmaxLevel(), skill.getmodelId(), skill.getCast(), player, "skill");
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
            case "NEWBIE":
                return NewbieListener.newbie_color_chat + "Lính Mới";
            case "PHAPSUNGUYENTO":
                return PhapSuNguyenToListener.phapsu_color_chat + "PS";
            case "KIEMKHACH":
                return KiemKhachListener.kiemkhach_Color_chat + "KK";
            case "BACTHAYPHAOSUNG":
                return BacThayPhaoSungListener.bacthayPhaosung_Color_chat +"BT";
            case "MUCSU":
                return MucSuListener.mucSu_Color_chat + "MS";
            case "TRIEUHOISU":
                return "§6THS";
            case "KISI":
                return KiSiListener.kiSi_color_chat + "KS";
            case "THUATSI":
                return ThuatSiListener.thuatsi_color_chat + "TS";
            default:
                return "§9NEW"; // Màu xám cho lớp mặc định
        }
    }

    public static String formatChat(String playerName, String playerLV, String playerClass, String message) {
        return "§7[" + playerLV + "§7] " + "[" + playerClass + "§7] [" + playerName + "§7] > §f" + message;
    }

    public static void showHoloSkill(Player player, String message) {
        // Tạo vị trí cho hologram
        Location playerLocation = player.getLocation();
        double yOffset = 2.5; // Điều chỉnh offset theo chiều cao
        Location location = playerLocation.clone().add(0, yOffset, 0); // Thêm offset vào vị trí

        // Thay thế ký tự '&' bằng '§' để sử dụng màu sắc trong Bukkit
        message = message.replace("&", "§");

        try {
            // Tạo và hiển thị hologram
            Hologram hologram = DHAPI.createHologram("Holo_" + System.currentTimeMillis(), location);
            DHAPI.addHologramLine(hologram, message);

            // Lên lịch xóa hologram sau 2 giây (40 ticks)
            Bukkit.getScheduler().runTaskLater(Main.getPlugin(), () -> {
                try {
                    if (hologram != null) {
                        hologram.delete();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }, 20L); // 40 ticks tương đương 2 giây
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void showHologram(Entity entity, String type, int amount) {
        // Lấy vị trí hiện tại của Entity
        Location entityLocation = entity.getLocation();
        double yOffset = 1.5; // Điều chỉnh độ cao
        double distanceOffset = 1.0; // Khoảng cách hologram lệch ra ngoài
        Vector direction = entityLocation.getDirection().normalize(); // Hướng mà entity đang nhìn
        Vector offset = direction.multiply(distanceOffset); // Tính toán offset dựa trên hướng

        // Thêm khoảng lệch ra ngoài theo hướng + nâng lên
        Location location = entityLocation.clone().add(offset).add(0, yOffset, 0);

        // Tạo thông điệp hologram dựa trên type
        String message;
        switch (type.toLowerCase()) {
            case "attack":
                message = "§fᎈ§c " + amount;
                break;
            case "buff":
                message = ChatColor.of("#36ff94") + "+ " + amount;
                break;
            case "mp":
                message = ChatColor.of("#31c9f7") + "Ꭴ " + amount;
                break;
            case "exp":
                message = ChatColor.of("#d7f542") + " " + amount + " Exp";
                break;
            case "phandon":
                message = "§fᎤ " + ChatColor.of("#d7f542") + "ᎍ " + amount;
                break;
            default:
                return; // Nếu type không khớp, không làm gì cả
        }

        // Tạo và hiển thị hologram
        String hologramName = "Holo_" + System.currentTimeMillis() + "_" + new Random().nextInt(1000);
        try {
            Hologram hologram = DHAPI.createHologram(hologramName, location);
            DHAPI.addHologramLine(hologram, message);

            // Lên lịch xóa hologram sau 2 giây (40 ticks)
            Bukkit.getScheduler().runTaskLater(Main.getPlugin(), () -> {
                try {
                    if (DHAPI.getHologram(hologramName) != null) {
                        hologram.delete();
                    }
                } catch (Exception e) {
                    Bukkit.getLogger().severe("Failed to delete hologram: " + hologramName);
                    e.printStackTrace();
                }
            }, 40L);
        } catch (Exception e) {
            Bukkit.getLogger().severe("Failed to create hologram: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void showHologramSkill(Entity entity, ItemStack itemStack, int startModelId, int endModelId, int displayTimeSeconds, String type) {
        // Tạo vị trí cho ArmorStand
        Location location = entity.getLocation().clone();

        // Tạo ArmorStand tại vị trí tính toán
        ArmorStand armorStand = entity.getWorld().spawn(location, ArmorStand.class);

        // Cấu hình ArmorStand
        armorStand.setInvisible(true); // Không hiển thị ArmorStand
        armorStand.setGravity(false); // Ngừng tác động của trọng lực
        armorStand.setMarker(true); // Đặt ArmorStand thành Marker để không bị nhìn thấy
        armorStand.setSmall(true);
        armorStand.setCustomNameVisible(false); // Không hiển thị tên

        // Tạo một ItemStack với CustomModelData
        ItemStack item = itemStack.clone();
        ItemMeta itemMeta = item.getItemMeta();

        if (itemMeta != null) {
            itemMeta.setCustomModelData(startModelId); // Đặt Custom Model Data bắt đầu
            item.setItemMeta(itemMeta);
        }

        armorStand.getEquipment().setHelmet(item);

        if (type.equalsIgnoreCase("DAU")) {
            // Nếu type là "DAU", thêm ArmorStand làm hành khách của entity
            entity.addPassenger(armorStand);
            // Không cần điều chỉnh vị trí
        } else if (type.equalsIgnoreCase("MAT")) {
            // Nếu type là "MAT", tính toán vị trí trước mặt entity cách 1 block
            Vector direction = entity.getLocation().getDirection().normalize();
            location.add(direction.multiply(1)).add(0, 1.5, 0);
            armorStand.teleport(location); // Đặt vị trí mới cho ArmorStand
        }

        long ticks = type.equalsIgnoreCase("MAT") ? 3L : 5L;

        // Tạo một BukkitRunnable để thay đổi CustomModelData theo thời gian
        new BukkitRunnable() {
            private int currentModelId = startModelId;

            @Override
            public void run() {
                if (armorStand.isValid() && armorStand.getEquipment().getHelmet() != null) {
                    // Cập nhật CustomModelData của ItemStack
                    ItemStack item = armorStand.getEquipment().getHelmet();
                    ItemMeta itemMeta = item.getItemMeta();

                    if (itemMeta != null) {
                        itemMeta.setCustomModelData(currentModelId);
                        item.setItemMeta(itemMeta);

                        armorStand.getEquipment().setHelmet(item); // Đảm bảo ArmorStand nhận item mới
                    }

                    // Cập nhật Model ID cho lần lặp tiếp theo
                    currentModelId++;
                    if (currentModelId > endModelId) {
                        currentModelId = startModelId;
                    }
                } else {
                    this.cancel(); // Hủy tác vụ nếu ArmorStand đã bị xóa hoặc item không còn
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, ticks);

        // Đếm ngược thời gian và xóa ArmorStand
        new BukkitRunnable() {
            @Override
            public void run() {
                if (armorStand.isValid()) {
                    armorStand.remove();
                }
            }
        }.runTaskLater(Main.getPlugin(), displayTimeSeconds * 20L); // 1 giây = 20 ticks
    }

    public static Hologram getHologram(Player player) {
        return playerHolograms.get(player);
    }

    public static String ColorLevel(int level) {
        ChatColor color;

        if (level > 1 && level <= 10) {
            color = ChatColor.GRAY;
        } else if (level > 10 && level <= 30) {
            color = ChatColor.GREEN;
        } else if (level > 30 && level <= 50) {
            color = ChatColor.GOLD;
        } else if (level > 50 && level <= 70) {
            color = ChatColor.AQUA;
        }else if (level > 70 && level <= 90) {
            color = ChatColor.GOLD;
        }else if (level > 90 && level <= 99) {
            color = ChatColor.DARK_PURPLE;
        }else if (level > 100) {
            color = ChatColor.RED;
        }else {
            color = ChatColor.WHITE; // Màu mặc định nếu level không nằm trong các khoảng trên
        }

        return color.toString() + level;
    }

    public static double getPlayerMoney(Player player) {
        return Main.getEconomy().getBalance(player);
    }

    public static boolean takePlayerMoney(Player player, double amount) {
        if (getPlayerMoney(player) >= amount) {
            Main.getEconomy().withdrawPlayer(player, amount);
            return true; // Trừ tiền thành công
        } else {
            return false; // Không đủ tiền
        }
    }

    public static boolean setPlayerMoney(Player player, double amount) {
        // Rút hết tiền hiện có của người chơi
        double currentBalance = getPlayerMoney(player);
        Main.getEconomy().withdrawPlayer(player, currentBalance);

        // Đặt số tiền mới cho người chơi
        Main.getEconomy().depositPlayer(player, amount);

        // Kiểm tra xem số tiền đã được đặt đúng chưa
        return getPlayerMoney(player) == amount;
    }


    public static String formatBalance(double balance) {
        return decimalFormat.format(balance);
    }

    public static int getPlayerPoints(Player player) {
        if (playerPoints != null) {
            return playerPoints.getAPI().look(player.getUniqueId());
        }
        return 0;
    }

    public static void setPlayerPoints(Player player, int amount) {
        if (playerPoints != null) {
            playerPoints.getAPI().set(player.getUniqueId(), amount);
        }
    }

    public static void takePlayerPoints(Player player, int amount) {
        if (playerPoints != null) {
            playerPoints.getAPI().take(player.getUniqueId(), amount);
        }
    }

    public static double getPlayerDamage(Player player, double baseDmg, LivingEntity entity) {
        // Lấy UUID của người chơi
        UUID playerUUID = player.getUniqueId();

        // Lấy dữ liệu của người chơi từ PlayerDataManager
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(playerUUID);

        // Kiểm tra nếu playerData không phải là null
        if (playerData == null) {
            // Nếu không có dữ liệu của người chơi, trả về lượng sát thương cơ bản
            return baseDmg;
        }

        if (CastManager.isCasting(player.getName())){
            return 0;
        }

        // Lấy lớp của người chơi
        String playerClass = playerData.getCLASS();
        ItemStack weapon = player.getInventory().getItemInMainHand();

        if (!itemManager.isWeapon(weapon)) {
            return baseDmg;
        }

        if (!isWeaponClass(playerClass, weapon)) {
            return baseDmg;
        }

        // Khai báo biến stats ở cấp độ cao hơn
        int stats;

        if ("PHAPSUNGUYENTO".equals(playerClass) || "MUCSU".equals(playerClass) || "THUATSI".equals(playerClass)) {
            // Nếu lớp là PHAPSUNGUYENTO hoặc MUCSU, sử dụng điểm AP
            stats = playerData.getStats().getAP();
        } else {
            // Nếu lớp không phải PHAPSUNGUYENTO hoặc MUCSU, sử dụng điểm STR
            stats = playerData.getStats().getSTR();
        }

        int intBaseDmg = (int) baseDmg;

        // Tính sát thương cuối cùng với khả năng chí mạng
        double finalDamage = PlayerUntil.crit(stats, playerData.getStats().getDEX(), intBaseDmg, entity, "attack");
        player.sendMessage("Damage ne ma: " + finalDamage);
        // Trả về lượng sát thương cuối cùng
        return finalDamage;
    }


    public static void sendCountdownTitle(Player player, int countdownTime) {
        // Tạo chuỗi tiêu đề ban đầu với các ký tự '=' màu xám
        String initialSubtitle = ChatColor.GRAY + "=".repeat(countdownTime);

        // Gửi subtitle ban đầu
        player.sendTitle("§r", initialSubtitle, 10, 70, 20);
        if (Buff.hasBuff(player, "Chuyên Tâm Toàn Phần") || Buff.hasBuff(player, "Tâm Thức Siêu Việt")) {
            if (Buff.hasBuff(player, "Chuyên Tâm Toàn Phần")) {
//                Buff.getActiveBuffForPlayer(player).get("Chuyên Tâm Toàn Phần").remove(player);
            } else if (Buff.hasBuff(player, "Tâm Thức Siêu Việt")) {
//                Buff.getActiveBuffForPlayer(player).get("Tâm Thức Siêu Việt").remove(player);
            }
        } else {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, countdownTime * 20, 5));
        }

        // Tạo một BukkitRunnable để gửi subtitle cập nhật và hiển thị particle
        new BukkitRunnable() {
            int secondsLeft = countdownTime;

            @Override
            public void run() {
                if (secondsLeft <= 0) {
                    // Hủy công việc và loại bỏ hiệu ứng Slow khi kết thúc đếm ngược
                    cancel();
                    return;
                }

                if(PlayerDeathManager.isPlayerDead(player.getUniqueId())){
                    cancel();
                    return;
                }

                // Tạo chuỗi subtitle với các ký tự '=' có màu xanh và xám
                StringBuilder subtitle = new StringBuilder();
                for (int i = 0; i < countdownTime; i++) {
                    if (i < countdownTime - secondsLeft + 1) {
                        subtitle.append(ChatColor.BLUE).append("=");
                    } else {
                        subtitle.append(ChatColor.GRAY).append("=");
                    }
                }

                // Gửi subtitle cập nhật
                player.sendTitle("§r", subtitle.toString(), 10, 70, 20);

                // Hiển thị particles quanh player
                CastSkillParticles.createCastSkill(player, countdownTime);
                secondsLeft--;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 20L); // 20L tương ứng với 1 giây
    }

    private static boolean isWeaponClass(String playerClass, ItemStack weapon) {
        // Kiểm tra loại vũ khí dựa trên class của người chơi
        switch (playerClass) {
            case "NEWBIE":
                return weapon.getType() == Material.GOLDEN_SWORD;
            case "PHAPSUNGUYENTO":
                return weapon.getType() == Material.WOODEN_HOE;
            case "MUCSU":
                return weapon.getType() == Material.IRON_HOE;
            case "KIEMKHACH":
                return weapon.getType() == Material.WOODEN_SWORD;
            case "BACTHAYPHAOSUNG":
                return weapon.getType() == Material.CROSSBOW;
            case "TRIEUHOISU":
                return weapon.getType() == Material.WOODEN_HOE;
            case "KISI":
                return weapon.getType() == Material.IRON_SWORD;
            case "THUATSI":
                return weapon.getType() == Material.WOODEN_SHOVEL;
            // Thêm các class và vũ khí tương ứng khác nếu cần
            default:
                return false;
        }
    }

    public void removeArmorStand(ArmorStand armorStand, String metadata) {
        // Kiểm tra tất cả metadata của ArmorStand
        for (MetadataValue metaValue : armorStand.getMetadata(metadata)) {
            // Nếu metadata của ArmorStand trùng với giá trị truyền vào
            if (metaValue.asString().equals(metadata)) {
                // Xóa ArmorStand
                armorStand.remove();
                return; // Ngừng kiểm tra sau khi xóa
            }
        }
    }

    public static double getAttackCooldown(Player player, Double baseCooldown){
        double attackCooldownMin = 0.3;
        double reductionFactor = 0.05;
        PlayerData playerData = PlayerDataManager.playerDataCache.get(player.getUniqueId());
        int atkSpd = playerData.getStats().getATKSPD();

        double attackCooldown = baseCooldown - (atkSpd * reductionFactor);

        return Math.max(attackCooldown, attackCooldownMin);
    }

    public static String getplayerCLASS(Player player){
        PlayerData playerData = PlayerDataManager.playerDataCache.get(player.getUniqueId());

        String playerClass = playerData.getCLASS();

        return playerClass;
    }

    public static boolean isInPhanDmg(UUID playerUUID) {
        return PlayerDataListener.phanDmg.contains(playerUUID);
    }

    public static void resetPlayerSkills(String playerName) {
        if (playerName == null || playerName.isEmpty()) return;

        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(playerName);
        UUID playerUUID = offlinePlayer.getUniqueId();

        PlayerData playerData = getPlayerDataCache().get(playerUUID);
        if (playerData == null) {
            System.out.println("Không tìm thấy dữ liệu của người chơi: " + playerName);
            return;
        }

        int skillPoints = playerData.getLEVEL() + 1;

        playerData.getSkills().clear();
        playerData.getSLOTSKILL().clear();
        // Đặt lại điểm kỹ năng
        playerData.getStats().setSkillPoints(skillPoints);
        Player playerOnline = Bukkit.getPlayer(playerName);
        if (playerOnline != null) {
            displaySkills(playerOnline);
        }

        System.out.println("Đã reset kỹ năng và slot skill của người chơi: " + playerData.getName());
    }


    public static void resetPlayerPoints(String player){

    }
}
