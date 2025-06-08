package king.rpgtest.PlayerData;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import eu.decentsoftware.holograms.api.DHAPI;
import eu.decentsoftware.holograms.api.holograms.Hologram;
import king.rpgtest.Class.NhacCong.NhacCongListener;
import king.rpgtest.Class.XaThu.XaThuListener;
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
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.*;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import net.md_5.bungee.api.ChatColor;
import org.joml.Vector3f;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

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
    private static final Set<String> activeHolograms = new HashSet<>();
    private static final Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard(); // Scoreboard dùng chung cho toàn server

    public static void loadPlayerData(Player player) {
        UUID playerUUID = player.getUniqueId();
        LocalDateTime currentTime = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedTime = currentTime.format(formatter);
        //Bukkit.getLogger().info("������ Player folder path: " + playerFolder.getAbsolutePath());
        PlayerData playerData;
        if (playerDataCache.containsKey(playerUUID)) {
            playerData = playerDataCache.get(playerUUID);
        } else {
            File playerFile = new File(playerFolder, playerUUID + ".json");
            if (playerFile.exists()) {
                try {
                    String jsonData = new String(Files.readAllBytes(Paths.get(playerFile.getPath())));
                    playerData = PlayerData.fromJson(jsonData);
                    playerDataCache.put(playerUUID, playerData);
                } catch (IOException e) {
                    //Bukkit.getLogger().severe("❌ Lỗi khi đọc dữ liệu từ file JSON!");
                    e.printStackTrace();
                    player.sendMessage(ChatColor.RED + "Đã xảy ra lỗi khi tải dữ liệu của bạn.");
                    return;
                }
            } else {
                //Bukkit.getLogger().info("������ Không tìm thấy dữ liệu, tạo nhân vật mới...");
                Stats defaultStats = new Stats(1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0,0, 0);
                Location spawnLocation = Bukkit.getWorld("maprework").getSpawnLocation();
                String defaultInvBase64 = InventoryUtils.toBase64(player.getInventory());
                Map<String, Integer> defaultElements = new HashMap<>();
                defaultElements.put("FIRE", 0);
                defaultElements.put("POISON", 0);
                defaultElements.put("WILTED", 0);
                defaultElements.put("ICE", 0);
                player.setHealth(10);
                CharacterData characterData = new CharacterData(
                        player.getName(), "NEWBIE", new ArrayList<>(), 1, 0, 100, defaultStats,
                        new HashMap<>(), 10, 5, 10, 5, defaultElements, new HashMap<>(), 0, 100,
                        spawnLocation, defaultInvBase64
                );
                Map<Integer, CharacterData> characters = new HashMap<>();
                characters.put(1, characterData);
                Map<Integer, String> deathInventory = new HashMap<>();
                deathInventory.put(0, "1000000");
                playerData = new PlayerData(
                        playerUUID, player.getName(), formattedTime, characters,
                        new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
                        0, 1000000, deathInventory, new ArrayList<>(), 1, 0
                );
                player.teleport(spawnLocation);
                playerDataCache.put(playerUUID, playerData);
                // Gọi savePlayerData với ID nhân vật hiện tại
                savePlayerData(playerData, 1);
            }
        }
        int lastCharacterSelectId = playerData.getLastCharacterSelect();
        CharacterData characterData = playerData.getCharacters().get(lastCharacterSelectId);
        if (characterData == null) {
            player.sendMessage(ChatColor.RED + "❌ Lỗi: Không tìm thấy nhân vật được chọn.");
            return;
        }
        //Bukkit.getLogger().info("������️ Loading inventory for character ID " + lastCharacterSelectId + " -> " + characterData.getNAME());
        player.getInventory().clear();
        if (characterData.getInventoryBase64() != null) {
            InventoryUtils.fromBase64(player.getInventory(), characterData.getInventoryBase64());
            //Bukkit.getLogger().info("✅ Inventory loaded for character ID " + lastCharacterSelectId);
        } else {
            //Bukkit.getLogger().warning("⚠️ Không tìm thấy inventoryBase64 cho nhân vật ID: " + lastCharacterSelectId);
        }
        // Kiểm tra và điều chỉnh CURRENTHP không vượt quá MAXHP
        int maxHP = characterData.getMAXHP();
        player.sendMessage("CurrentHP cua ban la : " + characterData.getCURRENTHP());
        player.sendMessage("max hp cua ban la : " + maxHP);
        if (characterData.getCURRENTHP() > maxHP) {
            characterData.setCURRENTHP(maxHP); // Điều chỉnh CURRENTHP về MAXHP

            AttributeInstance attr = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
            if (attr != null) {
                attr.setBaseValue(maxHP); // Set Max HP bằng attribute
            }

            player.setHealth(maxHP); // Set máu hiện tại
            // Bukkit.getLogger().info("⚠️ CURRENTHP đã được điều chỉnh về MAXHP cho nhân vật ID: " + lastCharacterSelectId);
        }

        int maxMP = characterData.getMAXMP();
        if (characterData.getCURRENTMP() > maxMP) {
            characterData.setCURRENTMP(maxMP); // Điều chỉnh CURRENTMP về MAXMP
            //Bukkit.getLogger().info("⚠️ CURRENTMP đã được điều chỉnh về MAX
        }
        if (characterData.getLocation() != null) {
            player.teleport(characterData.getLocation());
        } else {
//            Bukkit.getLogger().warning("⚠️ Không tìm thấy vị trí lưu của nhân vật ID: " + lastCharacterSelectId);
        }
        player.setLevel(characterData.getLEVEL());
        displaySkills(player);
    }

    public static void setLastCharacterSelect(Player player, int newCharacterId) {
        UUID playerUUID = player.getUniqueId();

        if (playerDataCache.containsKey(playerUUID)) {
            PlayerData playerData = playerDataCache.get(playerUUID);
            int previousCharacterId = playerData.getLastCharacterSelect(); // 🟢 Lưu ID nhân vật cũ

            //Bukkit.getLogger().info("🔄 Switching character: " + previousCharacterId + " -> " + newCharacterId);

            // ✅ Lưu inventory của nhân vật hiện tại trước khi đổi
            savePlayerData(playerData, previousCharacterId);

            // ✅ Cập nhật nhân vật mới sau khi đã lưu nhân vật cũ
            playerData.setLastCharacterSelect(newCharacterId);

            // ✅ Lưu lại dữ liệu mới
            savePlayerData(playerData, newCharacterId);

            // ✅ Cập nhật cache để tránh giữ dữ liệu cũ
            playerDataCache.put(playerUUID, playerData);
        }
    }

    public static void savePlayerData(PlayerData playerData, int previousCharacterId) {
        UUID playerUUID = playerData.getUUID();

        if (!playerFolder.exists()) {
            playerFolder.mkdirs();
        }

        File playerFile = new File(playerFolder, playerUUID + ".json");

        try {
            if (!playerFile.exists()) {
                playerFile.createNewFile();
            }

            Player player = Bukkit.getPlayer(playerUUID);

            // 🟢 Debug: ID nhân vật trước và sau khi đổi
            int lastCharacterSelectId = playerData.getLastCharacterSelect();
            Bukkit.getLogger().info("💾 [DEBUG] Saving player data...");
            Bukkit.getLogger().info("🔄 [DEBUG] Previous character ID: " + previousCharacterId);
            Bukkit.getLogger().info("🔄 [DEBUG] Last character selected: " + lastCharacterSelectId);

            // Lưu inventory của nhân vật trước khi đổi
            CharacterData previousCharacter = playerData.getCharacters().get(previousCharacterId);
            if (previousCharacter != null && player != null) {
                previousCharacter.setInventoryBase64(InventoryUtils.toBase64(player.getInventory()));
                Bukkit.getLogger().info("💾 [DEBUG] Final inventory save for character ID " + previousCharacterId + " -> " + previousCharacter.getNAME());
            }

            String jsonData = gson.toJson(playerData);

            try (FileWriter writer = new FileWriter(playerFile)) {
                writer.write(jsonData);
            }

            // 🟢 Debug sau khi lưu file
            Bukkit.getLogger().info("✅ [DEBUG] Player data saved for " + playerUUID);

        } catch (IOException e) {
            Bukkit.getLogger().severe("❌ [ERROR] Lỗi khi lưu dữ liệu người chơi " + playerUUID + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void updatePlayerExpAndLevel(Player player, int expToAdd) {
        UUID playerUUID = player.getUniqueId();
        PlayerData playerData = playerDataCache.get(playerUUID);

        // Lấy nhân vật đã chọn từ playerData (sử dụng lastCharacterSelect)
        int selectedCharacterId = playerData.getLastCharacterSelect();
        CharacterData characterData = playerData.getCharacters().get(selectedCharacterId);

        if (characterData == null) {
            player.sendMessage("Không tìm thấy nhân vật với ID đã chọn.");
            return;
        }

        // Cập nhật kinh nghiệm của nhân vật
        characterData.setEXP(characterData.getEXP() + expToAdd);

        // Kiểm tra nếu nhân vật đạt đủ điều kiện để lên cấp
        while (characterData.getEXP() >= characterData.getEXP_REQUIRED_FOR_NEXT_LEVEL()) {
            // Tăng cấp độ của nhân vật
            characterData.setLEVEL(characterData.getLEVEL() + 1);

            // Cập nhật kinh nghiệm còn lại của nhân vật
            characterData.setEXP(characterData.getEXP() - characterData.getEXP_REQUIRED_FOR_NEXT_LEVEL());

            // Tính kinh nghiệm yêu cầu cho cấp độ tiếp theo
            int nextLevelExp = PlayerData.getExpRequirementForLevel(characterData.getLEVEL() + 1);
            characterData.setEXP_REQUIRED_FOR_NEXT_LEVEL(nextLevelExp);

            // Tăng điểm thống kê
            characterData.getSTATS().settotalPoints(characterData.getSTATS().gettotalPoints() + 3);

            // Tăng điểm kỹ năng
            characterData.getSTATS().setSkillPoints(characterData.getSTATS().getSkillPoints() + 1);
            player.setLevel(characterData.getLEVEL());
            player.sendMessage("Chúc mừng bạn đã lên cấp độ mới! Cấp độ hiện tại: " + characterData.getLEVEL());
            player.sendMessage("Exp: " + characterData.getEXP());
            player.sendMessage("Cần Exp tiếp theo: " + characterData.getEXP_REQUIRED_FOR_NEXT_LEVEL());
            player.sendMessage("TotalExp: " + player.getTotalExperience());
        }

        // Cập nhật lại dữ liệu vào cache
        playerDataCache.put(playerUUID, playerData);
    }

    public static void saveAllPlayerDataToJson() {
        Map<UUID, PlayerData> playerDataCache = PlayerDataManager.getPlayerDataCache();
        Bukkit.getLogger().info("📂 Player folder path: " + playerFolder.getAbsolutePath());

        // Đảm bảo thư mục tồn tại
        if (!playerFolder.exists()) {
            playerFolder.mkdirs();
            Bukkit.getLogger().warning("⚠️ Thư mục playerFolder không tồn tại, đã tạo mới.");
        }

        for (Map.Entry<UUID, PlayerData> entry : playerDataCache.entrySet()) {
            UUID playerUUID = entry.getKey();
            Player player = Bukkit.getPlayer(playerUUID);
            PlayerData playerData = entry.getValue();

            if (player != null) {
                int currentHP = (int) player.getHealth();
                int selectedCharacterId = playerData.getLastCharacterSelect();
                CharacterData characterData = playerData.getCharacters().get(selectedCharacterId);


                if (characterData != null) {
                    characterData.setLocation(player.getLocation());
                    characterData.setInventoryBase64(InventoryUtils.toBase64(player.getInventory()));
                    characterData.setCURRENTHP((int) player.getHealth()); // ✅ Lưu HP hiện tại
                    characterData.setCURRENTMP(player.getFoodLevel());   // ✅ Lưu MP (có thể đổi cách lưu)
                }else{
                    Bukkit.getLogger().warning("⚠️ Không tìm thấy characterData cho UUID: " + playerUUID);
                    continue; // Bỏ qua nếu characterData không tồn tại
                }
            }

            // Xóa stats trước khi lưu
            ItemListener.removePlayerStats(playerUUID);

            // Tạo tệp lưu trữ
            String fileName = playerUUID.toString() + ".json";
            File playerFile = new File(playerFolder, fileName);

            // Ghi dữ liệu vào file JSON
            try (FileWriter writer = new FileWriter(playerFile)) {
                String jsonData = gson.toJson(playerData);
                writer.write(jsonData);
                writer.flush();
                Bukkit.getLogger().info("✅ Đã lưu dữ liệu cho player: " + playerUUID);
            } catch (IOException e) {
                Bukkit.getLogger().severe("❌ Lỗi khi lưu dữ liệu player " + playerUUID + ": " + e.getMessage());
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

        // Kiểm tra nếu item giáp không phải là null hoặc AIR
        if (armor == null || armor.getType() == Material.AIR) {
            return;  // Không có giáp nào thì thoát
        }

        // Lấy stats từ item giáp
        int str = itemManager.getStatFromItem(armor, "STR");
        int hp = itemManager.getStatFromItem(armor, "HP");
        int def = itemManager.getStatFromItem(armor, "DEF");
        int dex = itemManager.getStatFromItem(armor, "DEX");
        int mp = itemManager.getStatFromItem(armor, "MP");
        int spd = itemManager.getStatFromItem(armor, "SPD");

        // Lấy nhân vật hiện tại từ playerData (dùng lastCharacterSelect để lấy ID nhân vật)
        int selectedCharacterId = playerData.getLastCharacterSelect();
        CharacterData characterData = playerData.getCharacters().get(selectedCharacterId);

        if (characterData == null) {
            return;  // Nếu không có nhân vật thì thoát
        }

        // Trừ các chỉ số hiện tại của nhân vật
        Stats stats = characterData.getSTATS();  // Lấy stats của nhân vật
        stats.setSTR(stats.getSTR() - str);
        stats.setHP(stats.getHP() - hp);
        stats.setDEF(stats.getDEF() - def);
        stats.setDEX(stats.getDEX() - dex);
        stats.setMP(stats.getMP() - mp);
        stats.setSPD(stats.getSPD() - spd);

        // Cập nhật lại stats vào trong characterData
        characterData.setSTATS(stats);
    }


    private static void updatePlayerDataWithWeapon(PlayerData playerData, ItemStack weapon) {
        // Lấy stats từ item vũ khí
        int str = itemManager.getStatsFromWeap(weapon, "STR");
        int dex = itemManager.getStatsFromWeap(weapon, "DEX");
        int ap = itemManager.getStatsFromWeap(weapon, "AP");

        // Lấy nhân vật hiện tại từ playerData (dùng lastCharacterSelect để lấy ID nhân vật)
        int selectedCharacterId = playerData.getLastCharacterSelect();
        CharacterData characterData = playerData.getCharacters().get(selectedCharacterId);

        if (characterData == null) {
            return;  // Nếu không có nhân vật thì thoát
        }

        // Lấy stats của nhân vật
        Stats stats = characterData.getSTATS();

        // Trừ các chỉ số hiện tại của nhân vật
        stats.setSTR(stats.getSTR() - str);
        stats.setDEX(stats.getDEX() - dex);
        stats.setAP(stats.getAP() - ap);

        // Cập nhật lại stats vào trong characterData
        characterData.setSTATS(stats);
    }

    public static void savePlayerDatainCache(Player player) {
        Map<UUID, PlayerData> playerDataCache = PlayerDataManager.getPlayerDataCache();
        UUID playerUUID = player.getUniqueId();

        // Tạo tên tệp dựa trên UUID của người chơi
        String fileName = playerUUID.toString() + ".json";
        File playerFile = new File(playerFolder, fileName);

        // Kiểm tra xem tệp JSON có tồn tại không
        if (playerFile.exists()) {
            try {
                // Đọc toàn bộ dữ liệu JSON từ tệp
                String jsonData = new String(Files.readAllBytes(playerFile.toPath()), StandardCharsets.UTF_8);

                // Sử dụng Gson để chuyển dữ liệu JSON thành đối tượng PlayerData
                PlayerData playerData = gson.fromJson(jsonData, PlayerData.class);

                // Lưu vào cache
                playerDataCache.put(playerUUID, playerData);
            } catch (IOException e) {
                Bukkit.getLogger().severe("Không thể đọc tệp JSON của người chơi " + player.getName());
                e.printStackTrace();
            }
        } else {
            Bukkit.getLogger().warning("Tệp JSON của người chơi " + player.getName() + " không tồn tại.");
        }
    }

    public static void modifyStat(UUID playerUUID, String statType, Number value, boolean isAddition) {
        PlayerData playerData = playerDataCache.get(playerUUID);
        Player player = Bukkit.getPlayer(playerUUID);

        if (playerData == null) {
            Bukkit.getLogger().info("Không tìm thấy người chơi có UUID " + playerUUID);
            return;
        }

        int selectedCharacterId = playerData.getLastCharacterSelect();
        CharacterData characterData = playerData.getCharacters().get(selectedCharacterId);
        Stats stats = characterData.getSTATS();
        Map<String, Integer> elements = characterData.getELEMENTS();

        String key = statType.toLowerCase();
        int intValue = value.intValue();
        double doubleValue = value.doubleValue();

        switch (key) {
            case "hp" -> {
                stats.setHP(Math.max(0, stats.getHP() + (isAddition ? intValue : -intValue)));
                int maxHP = characterData.getMAXHP();
                player.setMaxHealth(maxHP);
                player.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(maxHP);
                player.setHealthScale(20.0);
            }
            case "mp" -> {
                int currentMP = stats.getMP() + (isAddition ? intValue : -intValue);
                stats.setMP(Math.max(0, currentMP));
                if (!isAddition && currentMP < 0 && characterData.getMAXMP() > 5) {
                    characterData.setMAXMP(characterData.getMAXMP() - 5);
                }
            }
            case "str" -> stats.setSTR(Math.max(1, stats.getSTR() + (isAddition ? intValue : -intValue)));
            case "dex" -> stats.setDEX(Math.max(1, stats.getDEX() + (isAddition ? intValue : -intValue)));
            case "ap" -> stats.setAP(Math.max(1, stats.getAP() + (isAddition ? intValue : -intValue)));
            case "spd" -> {
                int newSPD = Math.max(1, stats.getSPD() + (isAddition ? intValue : -intValue));
                stats.setSPD(newSPD);
                setPlayerSpeed(player, newSPD);
            }
            case "def" -> stats.setDEF(Math.max(1, stats.getDEF() + (isAddition ? intValue : -intValue)));
            case "xpbonus" -> stats.setXPBONUS(Math.max(0, stats.getXPBONUS() + (isAddition ? intValue : -intValue)));
            case "totalpoints" -> stats.settotalPoints(Math.max(0, stats.gettotalPoints() + (isAddition ? intValue : -intValue)));
            case "skillpoints" -> stats.setSkillPoints(Math.max(0, stats.getSkillPoints() + (isAddition ? intValue : -intValue)));
            case "atkspd" -> stats.setATKSPD(Math.max(1, stats.getATKSPD() + (isAddition ? intValue : -intValue)));
            case "level" -> {
                int newLevel = characterData.getLEVEL() + (isAddition ? intValue : 0);
                characterData.setLEVEL(newLevel);
                player.setLevel(newLevel);
            }
            case "soul" -> {
                int newSoul = characterData.getSOUL() + (isAddition ? intValue : 0);
                characterData.setSOUL(Math.min(newSoul, 100));
            }
            case "id" -> stats.setID(Math.max(0, stats.getID() + (isAddition ? intValue : -intValue)));
            case "fire", "poison", "wilted", "ice" -> {
                int currentElement = elements.getOrDefault(key.toUpperCase(), 0);
                elements.put(key.toUpperCase(), Math.max(0, currentElement + (isAddition ? intValue : -intValue)));
            }
            case "cdr" -> {
                double newCDR = stats.getCDR() + (isAddition ? doubleValue : -doubleValue);
                stats.setCDR(Math.max(0.0, newCDR));
            }
            default -> Bukkit.getLogger().info("Loại chỉ số không hợp lệ: " + statType);
        }

        characterData.setSTATS(stats);
        Bukkit.getLogger().info((isAddition ? "Đã thêm " : "Đã trừ ") + value + " từ " + statType.toUpperCase() + " cho người chơi có UUID " + playerUUID);
    }


//    public static void modifyStat(UUID playerUUID, String statType, Number value, boolean isAddition) {
//        PlayerData playerData = playerDataCache.get(playerUUID);
//        Player player = Bukkit.getPlayer(playerUUID);
//
//        if (playerData != null) {
//            // Lấy dữ liệu character từ playerData (mỗi player có thể có nhiều nhân vật)
//            int selectedCharacterId = playerData.getLastCharacterSelect();
//            CharacterData characterData = playerData.getCharacters().get(selectedCharacterId);
//            Stats stats = characterData.getSTATS(); // Lấy Stats từ CharacterData
//            Map<String, Integer> elements = characterData.getELEMENTS(); // Lấy ELEMENTS từ CharacterData
//            switch (statType.toLowerCase()) {
//                case "hp":
//                    int currentHP = stats.getHP();
//                    if (isAddition) {
//                        stats.setHP(currentHP + value);
//                    } else {
//                        stats.setHP(Math.max(0, currentHP - value)); // Đảm bảo HP không âm
//                    }
//
//                    int maxHP = characterData.getMAXHP();
//                    characterData.setMAXHP(maxHP);
//                    player.setMaxHealth(maxHP);
//                    player.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(maxHP);
//                    player.setHealthScale(20.0);
//
//                    // 🔍 Debug message
//                    player.sendMessage(ChatColor.YELLOW + "DEBUG: maxHP = " + maxHP);
//                    Bukkit.getLogger().info("DEBUG: Player " + player.getName() + " - maxHP = " + maxHP);
//                    break;
//
//
//                case "mp":
//                    int currentMP = stats.getMP();
//                    if (isAddition) {
//                        stats.setMP(currentMP + value);
//                        characterData.setMAXMP(characterData.getMAXMP()); // Cập nhật lại MAXMP nếu cần
//                    } else {
//                        if (currentMP - value >= 0) {
//                            stats.setMP(currentMP - value);
//                            int currentMaxMP = characterData.getMAXMP();
//                            if (currentMaxMP > 5) {
//                                characterData.setMAXMP(currentMaxMP - 5); // Giảm 5 MAXMP nếu cần
//                            }
//                        } else {
//                            stats.setMP(0);
//                        }
//                    }
//                    break;
//
//                case "str":
//                    int currentSTR = stats.getSTR();
//                    if (isAddition) {
//                        stats.setSTR(currentSTR + value);
//                    } else {
//                        stats.setSTR(Math.max(currentSTR - value, 1)); // Không để STR âm
//                    }
//                    break;
//
//                case "dex":
//                    int currentDEX = stats.getDEX();
//                    if (isAddition) {
//                        stats.setDEX(currentDEX + value);
//                    } else {
//                        stats.setDEX(Math.max(currentDEX - value, 1)); // Không để DEX âm
//                    }
//                    break;
//
//                case "ap":
//                    int currentAP = stats.getAP();
//                    if (isAddition) {
//                        stats.setAP(currentAP + value);
//                    } else {
//                        stats.setAP(Math.max(currentAP - value, 1)); // Không để AP âm
//                    }
//                    break;
//
//                case "spd":
//                    int currentSPD = stats.getSPD();
//                    if (isAddition) {
//                        stats.setSPD(currentSPD + value);
//                        setPlayerSpeed(player, currentSPD + value);
//                    } else {
//                        int newSPD = Math.max(currentSPD - value, 1);
//                        stats.setSPD(newSPD);
//                        setPlayerSpeed(player, newSPD);
//                    }
//                    break;
//
//                case "def":
//                    int currentDEF = stats.getDEF();
//                    if (isAddition) {
//                        stats.setDEF(currentDEF + value);
//                    } else {
//                        stats.setDEF(Math.max(currentDEF - value, 1)); // Không để DEF âm
//                    }
//                    break;
//
//                case "xpbonus":
//                    int currentXPBonus = stats.getXPBONUS();
//                    if (isAddition) {
//                        stats.setXPBONUS(currentXPBonus + value);
//                    } else {
//                        stats.setXPBONUS(Math.max(currentXPBonus - value, 0)); // Không để XPBonus âm
//                    }
//                    break;
//
//                case "totalpoints":
//                    int currentTotalPoints = stats.gettotalPoints();
//                    if (isAddition) {
//                        stats.settotalPoints(currentTotalPoints + value);
//                    } else {
//                        stats.settotalPoints(Math.max(currentTotalPoints - value, 0)); // Không để totalPoints âm
//                    }
//                    break;
//
//                case "skillpoints":
//                    int currentSkillPoints = stats.getSkillPoints();
//                    if (isAddition) {
//                        stats.setSkillPoints(currentSkillPoints + value);
//                    } else {
//                        stats.setSkillPoints(Math.max(currentSkillPoints - value, 0)); // Không để skillPoints âm
//                    }
//                    break;
//
//                case "atkspd":
//                    int currentAtkSPD = stats.getATKSPD();
//                    if (isAddition) {
//                        stats.setATKSPD(currentAtkSPD + value);
//                    } else {
//                        stats.setATKSPD(Math.max(currentAtkSPD - value, 1)); // Không để ATKSPD âm
//                    }
//                    break;
//
//                case "level":
//                    if (isAddition) {
//                        int currentLevel = characterData.getLEVEL();
//                        int newLevel = currentLevel + value;
//                        characterData.setLEVEL(newLevel);
//                        player.setLevel(newLevel);
//                    }
//                    break;
//                case "soul":
//                    if (isAddition) {
//                        int currentSoul = characterData.getSOUL();
//                        int newSoul = Math.min(currentSoul + value, 100); // Giới hạn tối đa 100
//                        characterData.setSOUL(newSoul);
//                    }
//                    break;
//                case "id":
//                    int currentID = stats.getID();
//
//                    if (isAddition) {
//                        stats.setID(currentID + value);
//                    }else{
//                        stats.setID(Math.max(currentID - value, 0));
//                    }
//                    break;
//                case "fire":
//                    // Xử lý yếu tố Lửa
//                    int currentFire = elements.getOrDefault("FIRE", 0);
//                    if (isAddition) {
//                        elements.put("FIRE", currentFire + value);
//                    } else {
//                        elements.put("FIRE", Math.max(0, currentFire - value)); // Đảm bảo không âm
//                    }
//                    break;
//                case "poison":
//                    // Xử lý yếu tố Độc
//                    int currentPoison = elements.getOrDefault("POISON", 0);
//                    if (isAddition) {
//                        elements.put("POISON", currentPoison + value);
//                    } else {
//                        elements.put("POISON", Math.max(0, currentPoison - value)); // Đảm bảo không âm
//                    }
//                    break;
//                case "wilted":
//                    // Xử lý yếu tố Khô héo
//                    int currentWilted = elements.getOrDefault("WILTED", 0);
//                    if (isAddition) {
//                        elements.put("WILTED", currentWilted + value);
//                    } else {
//                        elements.put("WILTED", Math.max(0, currentWilted - value)); // Đảm bảo không âm
//                    }
//                    break;
//                case "ice":
//                    // Xử lý yếu tố Băng
//                    int currentIce = elements.getOrDefault("ICE", 0);
//                    if (isAddition) {
//                        elements.put("ICE", currentIce + value);
//                    } else {
//                        elements.put("ICE", Math.max(0, currentIce - value)); // Đảm bảo không âm
//                    }
//                    break;
//                case "cdr":
//                    double currentCDR = characterData.getSTATS().getCDR();
//                    if (isAddition) {
//                        characterData.getSTATS().setCDR(currentCDR + value);
//                    } else {
//                        characterData.getSTATS().setCDR(Math.max(0, currentCDR - value));
//                    }
//                    break;
//                default:
//                    Bukkit.getLogger().info("Loại chỉ số không hợp lệ.");
//                    return;
//            }
//
//            characterData.setSTATS(stats); // Lưu lại stats vào CharacterData
//            Bukkit.getLogger().info((isAddition ? "Đã thêm " : "Đã trừ ") + value + " từ " + statType.toUpperCase() + " cho người chơi có UUID " + playerUUID);
//        } else {
//            Bukkit.getLogger().info("Không tìm thấy người chơi có UUID " + playerUUID);
//        }
//    }


    // Hàm để cập nhật CURRENT MP
    public static void updateCurrentMP(UUID playerUUID, int currentMP) {
        if (playerDataCache.containsKey(playerUUID)) {
            PlayerData playerData = playerDataCache.get(playerUUID);

            // Lấy nhân vật đã chọn
            int selectedCharacterId = playerData.getLastCharacterSelect();
            CharacterData characterData = playerData.getCharacters().get(selectedCharacterId);

            if (characterData != null) {
                // Cập nhật MP cho nhân vật
                characterData.getSTATS().setMP(currentMP);
                playerDataCache.put(playerUUID, playerData);
            } else {
                Bukkit.getLogger().info("Không tìm thấy nhân vật với ID đã chọn.");
            }
        }
    }

    public static void resetPlayerStats(UUID playerUUID, Player player) {
        if (playerDataCache.containsKey(playerUUID)) {
            // Lấy dữ liệu của người chơi từ cache
            PlayerData playerData = playerDataCache.get(playerUUID);

            // Lấy nhân vật đã chọn
            int selectedCharacterId = playerData.getLastCharacterSelect();
            CharacterData characterData = playerData.getCharacters().get(selectedCharacterId);

            if (characterData != null) {
                // Reset các chỉ số của nhân vật
                characterData.setLEVEL(1);
                characterData.setEXP(0);
                characterData.setEXP_REQUIRED_FOR_NEXT_LEVEL(100);  // Giá trị mặc định
                characterData.setCLASS("NEWBIE");  // Lớp mặc định
                characterData.setSUBCLASS(new ArrayList<>());
                characterData.setSTATS(new Stats( // Reset tất cả stats về mặc định
                        1, 1, 1, 1, 1, 1, 1, 0, 0, 1, 0, 0, 1, 0
                ));
                characterData.setMAXHP(10);
                characterData.setMAXMP(5);      // Max MP
                characterData.setCURRENTHP(10);
                characterData.setCURRENTMP(5);  // MP hiện tại mặc định
                characterData.setSKILLS(new HashMap<>());       // Reset tất cả kỹ năng
                characterData.setSLOTSKILL(new HashMap<>());    // Reset vị trí kỹ năng
                characterData.setKILL(0);

                // Thiết lập lại trạng thái trên server cho player nếu đang online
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
                savePlayerData(playerData, selectedCharacterId);
            } else {
                player.sendMessage("Không tìm thấy nhân vật đã chọn.");
            }
        } else {
            player.sendMessage("Người chơi không tồn tại trong cache.");
        }
    }

    public static void displaySkills(Player player) {
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        if (playerData == null) {
            player.sendMessage("❌ Không tìm thấy dữ liệu nhân vật.");
            return;
        }

        int selectedCharacterId = playerData.getLastCharacterSelect();
        CharacterData characterData = playerData.getCharacters().get(selectedCharacterId);

        if (characterData == null) {
            player.sendMessage("❌ Không tìm thấy nhân vật đã chọn.");
            return;
        }

        if (player.getGameMode() == GameMode.CREATIVE) {
            return;
        }

        Inventory hotbar = player.getInventory();
        Map<Integer, String> slotSkills = characterData.getSLOTSKILL();

        // ✅ Chuẩn bị item GLASS để tránh tạo lại nhiều lần
        ItemStack emptySlotItem = new ItemStack(Material.GLASS);

        for (int cacheSlot = 45; cacheSlot <= 53; cacheSlot++) {
            String rawSkillName = slotSkills.get(cacheSlot);

            if (rawSkillName != null && !rawSkillName.isEmpty()) {
                String skillName = SkillManager.extractName(ChatColor.stripColor(rawSkillName));

                if (skillName != null) {
                    Skill skill = getSkillByName(skillName);
                    int skillLevel = characterData.getSkillLevel(skillName);

                    if (skill != null) {
                        ItemStack skillItem = createSkillItem(skillName);

                        // Tạo prereqString từ các yêu cầu kỹ năng
                        Map<String, Integer> prerequisites = skill.getPrerequisites();
                        StringBuilder prereqString = new StringBuilder();
                        if (prerequisites != null && !prerequisites.isEmpty()) {
                            for (Map.Entry<String, Integer> entry : prerequisites.entrySet()) {
                                prereqString.append(entry.getKey())
                                        .append(" cấp ")
                                        .append(entry.getValue())
                                        .append(", ");
                            }
                            // Xóa dấu phẩy cuối
                            prereqString.setLength(prereqString.length() - 2);
                        } else {
                            prereqString.append("Không có yêu cầu");
                        }

                        // Thêm lore vào item
                        skillItem = SkillLore.addLore(skillItem, skill.getName(), skill.getDamage(), skill.getCooldown(),
                                skill.getMana(), skill.getLevelRequired(), skillLevel,
                                skill.getmaxLevel(), skill.getmodelId(), skill.getCast(),
                                player, "skill", prereqString.toString());  // Truyền prereqString vào

                        hotbar.setItem(convertCacheslot(cacheSlot), skillItem);
                    } else {
                        hotbar.setItem(convertCacheslot(cacheSlot), emptySlotItem);
                    }
                } else {
                    hotbar.setItem(convertCacheslot(cacheSlot), emptySlotItem);
                }
            } else {
                hotbar.setItem(convertCacheslot(cacheSlot), emptySlotItem);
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
            case "XATHU":
                return XaThuListener.xathu_Color_chat +"XT";
            case "MUCSU":
                return MucSuListener.mucSu_Color_chat + "MS";
            case "TRIEUHOISU":
                return "§6THS";
            case "KISI":
                return KiSiListener.kiSi_color_chat + "KS";
            case "THUATSI":
                return ThuatSiListener.thuatsi_color_chat + "TS";
            case "NHACCONG":
                return NhacCongListener.nhaccong_color_chat + "NC";
            default:
                return "§9NEW"; // Màu xám cho lớp mặc định
        }
    }

    public static ChatColor displayClassColor(String className) {
        switch (className) {
            case "NEWBIE":
                return NewbieListener.newbie_color_chat;
            case "PHAPSUNGUYENTO":
                return PhapSuNguyenToListener.phapsu_color_chat;
            case "KIEMKHACH":
                return KiemKhachListener.kiemkhach_Color_chat;
            case "XATHU":
                return XaThuListener.xathu_Color_chat;
            case "MUCSU":
                return MucSuListener.mucSu_Color_chat;
            case "TRIEUHOISU":
                return MucSuListener.mucSu_Color_chat;
            case "KISI":
                return KiSiListener.kiSi_color_chat;
            case "THUATSI":
                return ThuatSiListener.thuatsi_color_chat;
            case "NHACCONG":
                return NhacCongListener.nhaccong_color_chat;
            default:
                return MucSuListener.mucSu_Color_chat;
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
        Location entityLocation = entity.getLocation();
        double yOffset = 1.0; // Độ cao của hologram
        double distanceOffset = 1.0; // Khoảng cách sau lưng entity

        // Lấy hướng của entity và đảo ngược lại để đặt hologram sau lưng
        Vector direction = entityLocation.getDirection().normalize().multiply(-distanceOffset);

        // Thêm yếu tố random để không xuất hiện cố định một chỗ
        double randomOffsetX = (Math.random() * 0.6) - 0.3; // Ngẫu nhiên trong khoảng [-0.3, 0.3]
        double randomOffsetZ = (Math.random() * 0.6) - 0.3;

        Location location = entityLocation.clone()
                .add(direction) // Đưa ra sau lưng
                .add(randomOffsetX, yOffset, randomOffsetZ); // Thêm độ lệch ngẫu nhiên và chiều cao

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
                return;
        }

        String hologramName = "Holo_" + System.currentTimeMillis() + "_" + new Random().nextInt(1000);
        try {
            Hologram hologram = DHAPI.createHologram(hologramName, location);
            DHAPI.addHologramLine(hologram, message);
            activeHolograms.add(hologramName);

            // Xóa hologram sau 2 giây
            Bukkit.getScheduler().runTaskLater(Main.getPlugin(), () -> {
                Hologram holo = DHAPI.getHologram(hologramName);
                if (holo != null) {
                    holo.delete();
                    activeHolograms.remove(hologramName);
                }
            }, 40L);
        } catch (Exception e) {
            Bukkit.getLogger().severe("Failed to create hologram: " + e.getMessage());
            e.printStackTrace();
        }
    }


    public static void removeAllHolograms() {
        for (String holoName : new HashSet<>(activeHolograms)) {
            Hologram hologram = DHAPI.getHologram(holoName);
            if (hologram != null) {
                hologram.delete();
            }
        }
        activeHolograms.clear();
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

        // Lấy dữ liệu người chơi từ PlayerDataManager
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(playerUUID);
        if (playerData == null) {
            return baseDmg; // Không có dữ liệu, trả về sát thương gốc
        }

        // Lấy ID nhân vật đã chọn
        int characterId = playerData.getLastCharacterSelect();
        CharacterData characterData = playerData.getCharacters().get(characterId);
        if (characterData == null) {
            return baseDmg; // Không có dữ liệu nhân vật, trả về sát thương gốc
        }

        // Lấy lượng Soul hiện tại
        int currentSoul = characterData.getSOUL();

        // Nếu đang casting, không gây sát thương
        if (CastManager.isCasting(player.getName())) {
            return 0;
        }

        // Lấy lớp của người chơi
        String playerClass = characterData.getCLASS();
        ItemStack weapon = player.getInventory().getItemInMainHand();

        // Kiểm tra nếu không cầm vũ khí hợp lệ
        if (!itemManager.isWeapon(weapon)) {
            return baseDmg;
        }

        String requiredClass = PlayerDataManager.getRequiredClass(weapon);
        // Kiểm tra nếu lớp nhân vật không phù hợp với vũ khí
        if (!requiredClass.equalsIgnoreCase(playerClass)) {
            return baseDmg;
        }

        // Chọn chỉ số dựa trên lớp nhân vật
        int stats;
        if ("PHAPSUNGUYENTO".equals(playerClass) || "MUCSU".equals(playerClass) || "THUATSI".equals(playerClass)) {
            stats = characterData.getSTATS().getAP();
        } else {
            stats = characterData.getSTATS().getSTR(); // Dùng STR nếu là chiến binh
        }

        // Chuyển đổi baseDmg thành int để tính toán
        int intBaseDmg = (int) baseDmg;

        // Tính sát thương cơ bản (bao gồm crit)
        double finalDamage = PlayerUntil.crit(stats, characterData.getSTATS().getDEX(), characterData.getSTATS().getID(), intBaseDmg, entity, "attack");

        // 🔥 Giảm sát thương nếu Soul thấp
        if (currentSoul < 20) {
            finalDamage *= 0.1; // Giảm 90%
        } else if (currentSoul < 50) {
            finalDamage *= 0.5; // Giảm 50%
        }

        // Gửi thông tin sát thương cho người chơi
        player.sendMessage("Calculated Damage: " + finalDamage);

        return finalDamage;
    }

    public static String getRequiredClass(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return null;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return null;
        }

        NamespacedKey key = new NamespacedKey(Main.getPlugin(), "class_required");
        PersistentDataContainer container = meta.getPersistentDataContainer();

        if (container.has(key, PersistentDataType.STRING)) {
            return container.get(key, PersistentDataType.STRING);
        }

        return null;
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
            case "XATHU":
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

    public static double getAttackCooldown(Player player, Double baseCooldown) {
        double attackCooldownMin = 0.3;  // Giá trị tối thiểu cho thời gian hồi chiêu
        double reductionFactor = 0.07;   // Hệ số giảm theo tốc độ tấn công

        // Lấy CharacterData của người chơi
        CharacterData characterData = getCharacterData(player);

        // Kiểm tra nếu characterData không tồn tại
        if (characterData == null) {
            return baseCooldown;  // Nếu không có dữ liệu nhân vật, trả về thời gian hồi chiêu cơ bản
        }

        // Lấy điểm tốc độ tấn công (ATKSPD) từ characterData
        int atkSpd = characterData.getSTATS().getATKSPD();

        // Tính toán thời gian hồi chiêu theo tốc độ tấn công
        double attackCooldown = baseCooldown - (atkSpd * reductionFactor);

        // Đảm bảo không nhỏ hơn giá trị tối thiểu
        return Math.max(attackCooldown, attackCooldownMin);
    }

    public static String getPlayerClass(Player player) {
        // Lấy CharacterData của người chơi
        CharacterData characterData = getCharacterData(player);

        // Kiểm tra nếu characterData không tồn tại
        if (characterData == null) {
            return "Unknown";  // Nếu không có dữ liệu nhân vật, trả về "Unknown"
        }

        // Lấy lớp của nhân vật từ characterData
        return characterData.getCLASS();
    }

    public static boolean isInPhanDmg(UUID playerUUID) {
        return PlayerDataListener.phanDmg.contains(playerUUID);
    }

    public static void resetPlayerSkills(String playerName) {
        if (playerName == null || playerName.isEmpty()) return;

        // Lấy dữ liệu của người chơi
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(playerName);
        UUID playerUUID = offlinePlayer.getUniqueId();

        PlayerData playerData = getPlayerDataCache().get(playerUUID);
        if (playerData == null) {
            Bukkit.getLogger().info("Không tìm thấy dữ liệu của người chơi: " + playerName);
            return;
        }

        // Lấy CharacterData của người chơi (ví dụ như chọn nhân vật gần nhất)
        CharacterData characterData = getCharacterData(offlinePlayer.getPlayer());
        if (characterData == null) {
            Bukkit.getLogger().info("Không tìm thấy dữ liệu nhân vật của người chơi: " + playerName);
            return;
        }

        // Tính điểm kỹ năng mới
        int skillPoints = characterData.getLEVEL() + 1;

        // Reset kỹ năng và slot kỹ năng của nhân vật
        characterData.getSKILLS().clear();
        characterData.getSLOTSKILL().clear();

        // Cập nhật điểm kỹ năng cho nhân vật
        characterData.getSTATS().setSkillPoints(skillPoints);

        // Nếu người chơi online, hiển thị lại kỹ năng
        Player playerOnline = Bukkit.getPlayer(playerName);
        if (playerOnline != null) {
            displaySkills(playerOnline);
        }

        Bukkit.getLogger().info("Đã reset kỹ năng và slot skill của người chơi: " + playerData.getName());
    }

    public static void resetPlayerPoints(String playerName) {
        if (playerName == null || playerName.isEmpty()) return;

        // Lấy dữ liệu của người chơi
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(playerName);
        UUID playerUUID = offlinePlayer.getUniqueId();

        PlayerData playerData = getPlayerDataCache().get(playerUUID);
        if (playerData == null) {
            Bukkit.getLogger().info("Không tìm thấy dữ liệu của người chơi: " + playerName);
            return;
        }

        // Lấy CharacterData của người chơi (ví dụ như chọn nhân vật gần nhất)
        CharacterData characterData = getCharacterData(offlinePlayer.getPlayer());
        if (characterData == null) {
            Bukkit.getLogger().info("Không tìm thấy dữ liệu nhân vật của người chơi: " + playerName);
            return;
        }

        // Tính điểm level (level - 1) * 3
        int levelPoints = (characterData.getLEVEL() - 1) * 3;

        // Reset lại tất cả stats của nhân vật
        characterData.resetStats();
        characterData.resetElements();
        // Đặt lại tổng điểm
        characterData.getSTATS().settotalPoints(levelPoints);

        // Nếu người chơi online, chỉnh sửa tốc độ di chuyển
        Player player = Bukkit.getPlayer(playerUUID);
        if (player != null) {
            player.setWalkSpeed(0.2f);  // Đặt lại tốc độ di chuyển về mặc định
        }

        Bukkit.getLogger().info("Đã reset điểm và stats của nhân vật người chơi: " + playerName);
    }

    public static CharacterData getCharacterData(Player player) {
        PlayerData playerData = PlayerDataManager.playerDataCache.get(player.getUniqueId());

        // Kiểm tra xem playerData có tồn tại không
        if (playerData == null) {
            return null;  // Không có dữ liệu người chơi, trả về null
        }

        // Lấy ID của nhân vật đã chọn gần đây (có thể là lastCharacterSelect)
        int characterId = playerData.getLastCharacterSelect();

        // Lấy thông tin nhân vật theo ID từ playerData
        return playerData.getCharacters().get(characterId);  // Trả về dữ liệu của nhân vật
    }

    public static void setPlayerSuffix(Player player, String suffix) {
        Team team = scoreboard.getTeam(player.getName());
        if (team == null) {
            team = scoreboard.registerNewTeam(player.getName());
        }

        String formattedSuffix = ChatColor.translateAlternateColorCodes('&', " " + suffix);
        team.setSuffix(formattedSuffix);
        team.addEntry(player.getName()); // Thêm player vào team

        // Cập nhật tên trong TAB
        player.setPlayerListName(player.getName() + formattedSuffix);

        // Cập nhật Scoreboard cho tất cả người chơi
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            onlinePlayer.setScoreboard(scoreboard);
        }
    }

    public static void removePlayerSuffix(Player player) {
        Team team = scoreboard.getTeam(player.getName());
        if (team != null) {
            team.removeEntry(player.getName());
            team.unregister();
        }

        // Xóa suffix trong TAB
        player.setPlayerListName(player.getName());

        // Cập nhật Scoreboard cho tất cả người chơi
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            onlinePlayer.setScoreboard(scoreboard);
        }
    }

    public static int getPlayerKiller(Player player){
        PlayerData playerData = PlayerDataManager.playerDataCache.get(player.getUniqueId());
        int currentKiller = playerData.getKILLER();

        return currentKiller;
    }

    public static List<PlayerData> getAllPlayerData() {
        List<PlayerData> playerDataList = new ArrayList<>();

        if (!playerFolder.exists() || !playerFolder.isDirectory()) {
            return playerDataList;
        }

        File[] files = playerFolder.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null) return playerDataList;

        for (File file : files) {
            try {
                String jsonData = new String(Files.readAllBytes(file.toPath()));
                PlayerData pd = PlayerData.fromJson(jsonData);
                if (pd != null) {
                    playerDataList.add(pd);
                    // Optional: cache luôn trong playerDataCache nếu cần
                    playerDataCache.put(pd.getUUID(), pd);
                }
            } catch (IOException e) {
                e.printStackTrace();
                // Có thể log lỗi nhưng tiếp tục load các file còn lại
            }
        }

        return playerDataList;
    }

    public static void setPlayerClass(Player player, String className) {
        CharacterData playerData = PlayerDataManager.getCharacterData(player);

        if (playerData != null) {
            // Kiểm tra nếu className thay đổi và hợp lệ
            if (className != null && !className.isEmpty()) {
                PlayerData playerData2 = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
                playerData.setCLASS(className);
                // Cập nhật lại dữ liệu của người chơi trong cache
                PlayerDataManager.getPlayerDataCache().put(player.getUniqueId(), playerData2);
            } else {
                // Thêm hành động khi className không hợp lệ, có thể thông báo cho người chơi
                player.sendMessage("Invalid class name.");
            }
        } else {
            // Thêm xử lý nếu không tìm thấy dữ liệu người chơi
            player.sendMessage("Player data not found.");
        }
    }
}
