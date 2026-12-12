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
import king.rpgtest.NPCSystem.NPCManager;
import king.rpgtest.NPCSystem.NPCSkillUser;
import king.rpgtest.PlayerUntil;
import king.rpgtest.SkillSystem.Cast.CastManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillLore;
import king.rpgtest.SkillSystem.SkillManager;
import org.black_ixx.playerpoints.PlayerPoints;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.*;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.bukkit.util.Vector;
import net.md_5.bungee.api.ChatColor;

import java.io.*;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import static king.rpgtest.SkillSystem.SkillManager.getSkillByName;

public class PlayerDataManager {
    private static final Map<UUID, PlayerData> playerDataCache = new ConcurrentHashMap<>();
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
    private static final Set<String> ACTIVE_HOLOGRAMS = ConcurrentHashMap.newKeySet();
    private static final Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard(); // Scoreboard dùng chung cho toàn server
    private static final ItemStack EMPTY_SLOT_ITEM = new ItemStack(Material.GLASS);

    public static void loadPlayerData(Player player) {
        UUID playerUUID = player.getUniqueId();

        // ✅ OPTIMIZED: Early cache check
        if (playerDataCache.containsKey(playerUUID)) {
            applyPlayerData(player, playerDataCache.get(playerUUID));
            return;
        }

        File playerFile = new File(playerFolder, playerUUID + ".json");
        PlayerData playerData;

        if (playerFile.exists()) {
            try {
                // ✅ OPTIMIZED: Use Files.readString for better performance
                String jsonData = Files.readString(playerFile.toPath(), StandardCharsets.UTF_8);
                playerData = PlayerData.fromJson(jsonData);
                autoUpdateData(playerData);
                playerDataCache.put(playerUUID, playerData);
            } catch (IOException e) {
                Bukkit.getLogger().severe("❌ Lỗi khi tải dữ liệu cho " + player.getName() + ": " + e.getMessage());
                return;
            }
        } else {
            // ✅ OPTIMIZED: Create new data without redundant operations
            playerData = createNewPlayerData(player);
            playerDataCache.put(playerUUID, playerData);
        }

        applyPlayerData(player, playerData);
    }

    private static PlayerData createNewPlayerData(Player player) {

        String worldName = Main.getPlugin().getConfig().getString("Main-World");
        Location spawn = Bukkit.getWorld(worldName).getSpawnLocation();

        Stats stats = new Stats(
                1,1,1,1,1,1,1,1,1,0,0,0,0,0,0,0,0
        );

        Map<String, Integer> elements = new HashMap<>();
        elements.put("FIRE", 0);
        elements.put("ICE", 0);
        elements.put("POISON", 0);
        elements.put("WILTED", 0);

        CharacterData cd = new CharacterData(
                player.getName(),
                "NEWBIE",
                new ArrayList<>(),
                1,
                0,
                100,
                stats,
                new HashMap<>(),
                10,
                5,
                10,
                5,
                elements,
                new HashMap<>(),
                0,
                100,
                spawn,
                InventoryUtils.toBase64(player.getInventory())
        );

        Map<Integer, CharacterData> characters = new HashMap<>();
        characters.put(1, cd);

        Map<Integer, String> deathInv = new HashMap<>();
        deathInv.put(0, "1000000");

        PlayerData data = new PlayerData(
                player.getUniqueId(),
                player.getName(),
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                characters,
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>(),
                0,
                1000000,
                deathInv,
                new ArrayList<>(),
                1,
                0,
                3 // unlockedSlots default
        );

        // CHỈ CẦN AUTO-FILL 1 LẦN LÀ FIX TẤT CẢ FIELD THIẾU
        autoUpdateData(data);
        return data;
    }

    // ✅ OPTIMIZED: Tách method apply data để tái sử dụng
    private static void applyPlayerData(Player player, PlayerData data) {

        CharacterData cd = data.getCharacters().get(data.getLastCharacterSelect());
        if (cd == null) {
            player.sendMessage(ChatColor.RED + "❌ Không tìm thấy dữ liệu nhân vật.");
            return;
        }

        // INVENTORY
        player.getInventory().clear();
        if (cd.getInventoryBase64() != null) {
            InventoryUtils.fromBase64(player.getInventory(), cd.getInventoryBase64());
        }

        // HP
        int maxHP = cd.getMAXHP();
        int curHP = Math.min(cd.getCURRENTHP(), maxHP);
        cd.setCURRENTHP(curHP);

        AttributeInstance attr = player.getAttribute(Attribute.MAX_HEALTH);
        if (attr != null) attr.setBaseValue(maxHP);

        player.setHealth(curHP);
        player.setHealthScale(20);

        // MP
        cd.setCURRENTMP(Math.min(cd.getCURRENTMP(), cd.getMAXMP()));

        // TELEPORT
        if (cd.getLocation() != null) {
            player.teleport(cd.getLocation());
        }

        // LEVEL
        player.setLevel(cd.getLEVEL());

        // DISPLAY HOTBAR SKILLS
        displaySkills(player);
        king.rpgtest.ItemSystem.NativeEquipmentListener.queue(player);
    }

//    public static void loadPlayerData(Player player) {
//        UUID playerUUID = player.getUniqueId();
//        LocalDateTime currentTime = LocalDateTime.now();
//        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
//        String formattedTime = currentTime.format(formatter);
//
//        PlayerData playerData;
//
//        if (playerDataCache.containsKey(playerUUID)) {
//            playerData = playerDataCache.get(playerUUID);
//        } else {
//            File playerFile = new File(playerFolder, playerUUID + ".json");
//
//            if (playerFile.exists()) {
//                try {
//                    String jsonData = new String(Files.readAllBytes(Paths.get(playerFile.getPath())));
//                    playerData = PlayerData.fromJson(jsonData);
//                    playerDataCache.put(playerUUID, playerData);
//                } catch (IOException e) {
//                    e.printStackTrace();
//                    player.sendMessage(ChatColor.RED + "Đã xảy ra lỗi khi tải dữ liệu của bạn.");
//                    return;
//                }
//            } else {
//                Stats defaultStats = new Stats(1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0,0,0);
//                String mainWorld = Main.getPlugin().getConfig().getString("Main-World");
//                Location spawnLocation = Bukkit.getWorld(mainWorld).getSpawnLocation();
//                String defaultInvBase64 = InventoryUtils.toBase64(player.getInventory());
//
//                Map<String, Integer> defaultElements = new HashMap<>();
//                defaultElements.put("FIRE", 0);
//                defaultElements.put("POISON", 0);
//                defaultElements.put("WILTED", 0);
//                defaultElements.put("ICE", 0);
//
//                player.setHealth(10);
//
//                CharacterData characterData = new CharacterData(
//                        player.getName(), "NEWBIE", new ArrayList<>(), 1, 0, 100, defaultStats,
//                        new HashMap<>(), 10, 5, 10, 5, defaultElements, new HashMap<>(), 0, 100,
//                        spawnLocation, defaultInvBase64
//                );
//
//                Map<Integer, CharacterData> characters = new HashMap<>();
//                characters.put(1, characterData);
//
//                Map<Integer, String> deathInventory = new HashMap<>();
//                deathInventory.put(0, "1000000");
//
//                playerData = new PlayerData(
//                        playerUUID, player.getName(), formattedTime, characters,
//                        new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
//                        0, 1000000, deathInventory, new ArrayList<>(), 1, 0
//                );
//
//                player.teleport(spawnLocation);
//                playerDataCache.put(playerUUID, playerData);
//                savePlayerData(playerData, 1);
//            }
//        }
//
//        int lastCharacterSelectId = playerData.getLastCharacterSelect();
//        CharacterData characterData = playerData.getCharacters().get(lastCharacterSelectId);
//
//        if (characterData == null) {
//            player.sendMessage(ChatColor.RED + "❌ Lỗi: Không tìm thấy nhân vật được chọn.");
//            return;
//        }
//
//        player.getInventory().clear();
//
//        if (characterData.getInventoryBase64() != null) {
//            InventoryUtils.fromBase64(player.getInventory(), characterData.getInventoryBase64());
//        }
//
//        int maxHP = characterData.getMAXHP();
//        int currentHP = Math.min(characterData.getCURRENTHP(), maxHP);
//
//        player.sendMessage("CurrentHP của bạn là: " + currentHP);
//        player.sendMessage("Max HP của bạn là: " + maxHP);
//
//        characterData.setCURRENTHP(currentHP);
//
//        AttributeInstance attr = player.getAttribute(Attribute.MAX_HEALTH);
//        if (attr != null) {
//            attr.setBaseValue(maxHP);
//        }
//
//        player.setHealth(currentHP);
//        player.setHealthScaled(true);
//        player.setHealthScale(20.0);
//
//        int maxMP = characterData.getMAXMP();
//        if (characterData.getCURRENTMP() > maxMP) {
//            characterData.setCURRENTMP(maxMP);
//        } else {
//            characterData.setCURRENTMP(characterData.getCURRENTMP());
//        }
//
//        if (characterData.getLocation() != null) {
//            player.teleport(characterData.getLocation());
//        }
//
//        player.setLevel(characterData.getLEVEL());
//        displaySkills(player);
//    }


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
                    characterData.setCURRENTMP(characterData.getCURRENTMP());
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

            // Equipment contributions already tracked by the native ledger.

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
            Bukkit.getLogger().warning("Không tìm thấy người chơi có UUID " + playerUUID);
            return;
        }

        int selectedCharacterId = playerData.getLastCharacterSelect();
        CharacterData characterData = playerData.getCharacters().get(selectedCharacterId);

        if (characterData == null) {
            return;
        }

        Stats stats = characterData.getSTATS();
        Map<String, Integer> elements = characterData.getELEMENTS();
        String key = statType.toLowerCase();
        int intValue = value.intValue();
        double doubleValue = value.doubleValue();

        // ✅ OPTIMIZED: Sử dụng Map lookup thay vì switch case dài
        StatModifier modifier = STAT_MODIFIERS.get(key);
        if (modifier != null) {
            modifier.modify(player, stats, elements, characterData, intValue, doubleValue, isAddition);
        } else {
            Bukkit.getLogger().warning("Loại chỉ số không hợp lệ: " + statType);
        }
    }

    // ✅ OPTIMIZED: Functional interface cho stat modifiers
    @FunctionalInterface
    private interface StatModifier {
        void modify(Player player, Stats stats, Map<String, Integer> elements, CharacterData characterData,
                    int intValue, double doubleValue, boolean isAddition);
    }

    // ✅ OPTIMIZED: Stat modifiers map
    private static final Map<String, StatModifier> STAT_MODIFIERS = new HashMap<>();
    static {
        STAT_MODIFIERS.put("hp", (player, stats, elements, characterData, intValue, doubleValue, isAddition) -> {
            int newHP = stats.getHP() + (isAddition ? intValue : -intValue);
            stats.setHP(Math.max(0, newHP));
            updatePlayerMaxHealth(player, characterData);
        });

        STAT_MODIFIERS.put("mp", (player, stats, elements, characterData, intValue, doubleValue, isAddition) -> {
            int newMP = stats.getMP() + (isAddition ? intValue : -intValue);
            stats.setMP(Math.max(0, newMP));
            if (!isAddition && newMP < 0 && characterData.getMAXMP() > 5) {
                characterData.setMAXMP(characterData.getMAXMP() - 5);
            }
        });

        STAT_MODIFIERS.put("str", (player, stats, elements, characterData, intValue, doubleValue, isAddition) -> {
            int newSTR = stats.getSTR() + (isAddition ? intValue : -intValue);
            stats.setSTR(Math.max(1, newSTR));
        });

        STAT_MODIFIERS.put("dex", (player, stats, elements, characterData, intValue, doubleValue, isAddition) -> {
            int newDEX = stats.getDEX() + (isAddition ? intValue : -intValue);
            stats.setDEX(Math.max(1, newDEX));
        });

        STAT_MODIFIERS.put("ap", (player, stats, elements, characterData, intValue, doubleValue, isAddition) -> {
            int newAP = stats.getAP() + (isAddition ? intValue : -intValue);
            stats.setAP(Math.max(1, newAP));
        });

        STAT_MODIFIERS.put("spd", (player, stats, elements, characterData, intValue, doubleValue, isAddition) -> {
            int newSPD = stats.getSPD() + (isAddition ? intValue : -intValue);
            stats.setSPD(Math.max(1, newSPD));
            setPlayerSpeed(player, newSPD);
        });

        STAT_MODIFIERS.put("def", (player, stats, elements, characterData, intValue, doubleValue, isAddition) -> {
            int newDEF = stats.getDEF() + (isAddition ? intValue : -intValue);
            stats.setDEF(Math.max(1, newDEF));
        });

        STAT_MODIFIERS.put("xpbonus", (player, stats, elements, characterData, intValue, doubleValue, isAddition) -> {
            int newXPBonus = stats.getXPBONUS() + (isAddition ? intValue : -intValue);
            stats.setXPBONUS(Math.max(0, newXPBonus));
        });

        STAT_MODIFIERS.put("totalpoints", (player, stats, elements, characterData, intValue, doubleValue, isAddition) -> {
            int newTotalPoints = stats.gettotalPoints() + (isAddition ? intValue : -intValue);
            stats.settotalPoints(Math.max(0, newTotalPoints));
        });

        STAT_MODIFIERS.put("skillpoints", (player, stats, elements, characterData, intValue, doubleValue, isAddition) -> {
            int newSkillPoints = stats.getSkillPoints() + (isAddition ? intValue : -intValue);
            stats.setSkillPoints(Math.max(0, newSkillPoints));
        });

        STAT_MODIFIERS.put("atkspd", (player, stats, elements, characterData, intValue, doubleValue, isAddition) -> {
            int newAtkSPD = stats.getATKSPD() + (isAddition ? intValue : -intValue);
            stats.setATKSPD(Math.max(1, newAtkSPD));
        });

        STAT_MODIFIERS.put("level", (player, stats, elements, characterData, intValue, doubleValue, isAddition) -> {
            if (isAddition) {
                int newLevel = characterData.getLEVEL() + intValue;
                characterData.setLEVEL(newLevel);
                if (player != null) {
                    player.setLevel(newLevel);
                }
            }
        });

        STAT_MODIFIERS.put("soul", (player, stats, elements, characterData, intValue, doubleValue, isAddition) -> {
            if (isAddition) {
                int newSoul = characterData.getSOUL() + intValue;
                characterData.setSOUL(Math.min(newSoul, 100));
            }
        });

        STAT_MODIFIERS.put("id", (player, stats, elements, characterData, intValue, doubleValue, isAddition) -> {
            int newID = stats.getID() + (isAddition ? intValue : -intValue);
            stats.setID(Math.max(0, newID));
        });

        STAT_MODIFIERS.put("ba", (player, stats, elements, characterData, intValue, doubleValue, isAddition) ->
                stats.setBA(Math.max(0, stats.getBA() + (isAddition ? intValue : -intValue))));
        STAT_MODIFIERS.put("eva", (player, stats, elements, characterData, intValue, doubleValue, isAddition) ->
                stats.setEVA(Math.max(0, stats.getEVA() + (isAddition ? intValue : -intValue))));
        STAT_MODIFIERS.put("hpregen", (player, stats, elements, characterData, intValue, doubleValue, isAddition) -> {
            int newHpRegen = stats.getHpRegen() + (isAddition ? intValue : -intValue);
            stats.setHpRegen(Math.max(0, newHpRegen));
        });

        STAT_MODIFIERS.put("mpregen", (player, stats, elements, characterData, intValue, doubleValue, isAddition) -> {
            int newMpRegen = stats.getMpRegen() + (isAddition ? intValue : -intValue);
            stats.setMpRegen(Math.max(0, newMpRegen));
        });

        STAT_MODIFIERS.put("fire", (player, stats, elements, characterData, intValue, doubleValue, isAddition) -> {
            int currentFire = elements.getOrDefault("FIRE", 0);
            elements.put("FIRE", Math.max(0, currentFire + (isAddition ? intValue : -intValue)));
        });

        STAT_MODIFIERS.put("poison", (player, stats, elements, characterData, intValue, doubleValue, isAddition) -> {
            int currentPoison = elements.getOrDefault("POISON", 0);
            elements.put("POISON", Math.max(0, currentPoison + (isAddition ? intValue : -intValue)));
        });

        STAT_MODIFIERS.put("wilted", (player, stats, elements, characterData, intValue, doubleValue, isAddition) -> {
            int currentWilted = elements.getOrDefault("WILTED", 0);
            elements.put("WILTED", Math.max(0, currentWilted + (isAddition ? intValue : -intValue)));
        });

        STAT_MODIFIERS.put("ice", (player, stats, elements, characterData, intValue, doubleValue, isAddition) -> {
            int currentIce = elements.getOrDefault("ICE", 0);
            elements.put("ICE", Math.max(0, currentIce + (isAddition ? intValue : -intValue)));
        });

        STAT_MODIFIERS.put("cdr", (player, stats, elements, characterData, intValue, doubleValue, isAddition) -> {
            double newCDR = stats.getCDR() + (isAddition ? doubleValue : -doubleValue);
            stats.setCDR(Math.max(0.0, newCDR));
        });
    }

    // ✅ OPTIMIZED: Helper method
    private static void updatePlayerMaxHealth(Player player, CharacterData characterData) {
        if (player != null) {
            int maxHP = characterData.getMAXHP();
            double safeMaxHP = Math.max(1.0, maxHP);

            // Gán lại CURRENTHP nếu đang cao hơn MAXHP
            if (characterData.getCURRENTHP() > safeMaxHP) {
                characterData.setCURRENTHP((int) safeMaxHP);
            }

            AttributeInstance attr = player.getAttribute(Attribute.MAX_HEALTH);
            if (attr != null) {
                attr.setBaseValue(safeMaxHP);
            }
            player.setHealthScaled(true);
            player.setHealthScale(20.0);
        }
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
//                    player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(maxHP);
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
                        1, 1, 1, 1, 1, 1, 1, 0, 0, 1, 0, 0, 0,0, 0,0,0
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
            return;
        }

        int selectedCharacterId = playerData.getLastCharacterSelect();
        CharacterData characterData = playerData.getCharacters().get(selectedCharacterId);

        if (characterData == null || player.getGameMode() == GameMode.CREATIVE) {
            return;
        }

        Inventory hotbar = player.getInventory();
        Map<Integer, String> slotSkills = characterData.getSLOTSKILL();

        // ✅ OPTIMIZED: Sử dụng constant thay vì tạo mới
        for (int cacheSlot = 45; cacheSlot <= 53; cacheSlot++) {
            int invSlot = convertCacheslot(cacheSlot);
            if (invSlot < 0 || invSlot > 8) continue;

            String rawSkillName = slotSkills.get(cacheSlot);
            if (rawSkillName != null && !rawSkillName.isEmpty()) {
                String skillName = SkillManager.extractName(ChatColor.stripColor(rawSkillName));

                if (skillName != null) {
                    Skill skill = getSkillByName(skillName);
                    int skillLevel = characterData.getSkillLevel(skillName);

                    if (skill != null) {
                        ItemStack skillItem = createSkillItem(skillName);
                        Map<String, Integer> prerequisites = skill.getPrerequisites();

                        StringBuilder prereqString = new StringBuilder();
                        if (prerequisites != null && !prerequisites.isEmpty()) {
                            for (Map.Entry<String, Integer> entry : prerequisites.entrySet()) {
                                prereqString.append(entry.getKey())
                                        .append(" cấp ")
                                        .append(entry.getValue())
                                        .append(", ");
                            }
                            if (prereqString.length() > 2) {
                                prereqString.setLength(prereqString.length() - 2);
                            }
                        } else {
                            prereqString.append("Không có yêu cầu");
                        }

                        skillItem = SkillLore.addLore(skillItem, skill.getName(), skill.getDamage(), skill.getCooldown(),
                                skill.getMana(), skill.getLevelRequired(), skillLevel,
                                skill.getmaxLevel(), skill.getmodelId(), skill.getCast(),
                                player, "skill", prereqString.toString());

                        hotbar.setItem(invSlot, skillItem);
                        continue; // ✅ Skip empty slot if skill exists
                    }
                }
            }
            // ✅ Set empty slot once at the end
            hotbar.setItem(invSlot, EMPTY_SLOT_ITEM);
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

    public static int convertCacheslot(int cacheSlot) {
        switch (cacheSlot) {
            case 45: return 3; // phím 4
            case 46: return 4; // phím 5
            case 47: return 5; // phím 6
            case 48: return 6; // phím 7
            case 49: return 7; // phím 8
            case 50: return 8; // phím 9 (slot 0)
            default: return cacheSlot;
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

    public static void showHologram(Entity entity, String type, int amount) {
        Location entityLocation = entity.getLocation();
        double yOffset = 1.0;
        double distanceOffset = 1.0;

        Vector direction = entityLocation.getDirection().normalize().multiply(-distanceOffset);
        double randomOffsetX = (Math.random() * 0.6) - 0.3;
        double randomOffsetZ = (Math.random() * 0.6) - 0.3;

        Location location = entityLocation.clone()
                .add(direction)
                .add(randomOffsetX, yOffset, randomOffsetZ);

        String message = switch (type.toLowerCase()) {
            case "attack" -> "§fᏈ§c " + amount;
            case "buff" -> ChatColor.of("#36ff94") + "+ " + amount;
            case "mp" -> ChatColor.of("#31c9f7") + "Ꭴ " + amount;
            case "exp" -> ChatColor.of("#d7f542") + " " + amount + " Exp";
            case "phandon" -> "§fᎤ " + ChatColor.of("#d7f542") + "Ꮝ " + amount;
            default -> null;
        };

        if (message == null) return;

        String hologramName = "Holo_" + System.currentTimeMillis() + "_" + ThreadLocalRandom.current().nextInt(1000);

        try {
            Hologram hologram = DHAPI.createHologram(hologramName, location);
            DHAPI.addHologramLine(hologram, message);
            ACTIVE_HOLOGRAMS.add(hologramName);

            // ✅ OPTIMIZED: Sử dụng static inner class để tránh memory leak
            new HologramTask(hologram, hologramName).runTaskTimer(Main.getPlugin(), 0L, 1L);

        } catch (Exception e) {
            Bukkit.getLogger().warning("⚠️ Không thể tạo hologram: " + e.getMessage());
        }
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
            }, 40L); // 40 ticks tương đương 2 giây
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ✅ OPTIMIZED: Static inner class để tránh memory leak
    private static class HologramTask extends BukkitRunnable {
        private final Hologram hologram;
        private final String hologramName;
        private double movedY = 0;
        private static final double STEP_Y = 0.05;
        private static final double TARGET_Y_OFFSET = 1.2;

        public HologramTask(Hologram hologram, String hologramName) {
            this.hologram = hologram;
            this.hologramName = hologramName;
        }

        @Override
        public void run() {
            if (movedY >= TARGET_Y_OFFSET || hologram == null) {
                if (hologram != null) {
                    hologram.delete();
                }
                ACTIVE_HOLOGRAMS.remove(hologramName);
                cancel();
                return;
            }

            hologram.setLocation(hologram.getLocation().add(0, STEP_Y, 0));
            movedY += STEP_Y;
        }
    }

    public static void removeAllHolograms() {
        for (String holoName : new HashSet<>(ACTIVE_HOLOGRAMS)) {
            Hologram hologram = DHAPI.getHologram(holoName);
            if (hologram != null) {
                hologram.delete();
            }
        }
        ACTIVE_HOLOGRAMS.clear();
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
        if (player.hasMetadata("NPC")) {
            NPCSkillUser npcUser = NPCManager.getInstance().getNPC(player);
            if (npcUser != null) {
                return npcUser.getCharacterData();
            }
        }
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
            team.setSuffix(""); // Chỉ xoá suffix
            // KHÔNG xoá team, giữ nguyên prefix
        }

        player.setPlayerListName(team != null
                ? team.getPrefix() + player.getName() // Giữ nguyên prefix
                : player.getName());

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

    // ------------------ AUTO-UPDATE / MIGRATION UTILITIES ------------------
// Place these methods in PlayerDataManager (replace old autoUpdateData / helpers).

    // Registry: field name (upper-case) -> default keys for string->int maps
    private static final Map<String, List<String>> DEFAULT_MAP_KEYS = createDefaultMapKeys();

    private static Map<String, List<String>> createDefaultMapKeys() {
        Map<String, List<String>> m = new HashMap<>();
        m.put("ELEMENTS", List.of("FIRE", "ICE", "POISON", "WILTED"));
        m.put("SKILLS", List.of()); // keep empty if no default keys
        // add more map-field defaults here if needed in future
        return m;
    }

    /**
     * Entry point: auto-update a PlayerData instance (call immediately after gson.fromJson)
     */

    private static Stats createDefaultStats() {
        return new Stats(
                1, 1, 1, 1, 1,
                1, 1, 0, 0,
                1, 0, 0,
                0, 0, 0, 0, 0
        );
    }

    public static void autoUpdateData(PlayerData data) {
        if (data == null) return;

        try {
            autoFillObject(data);

            // ensure characters map exists
            if (data.getCharacters() == null) data.setCharacters(new HashMap<>());

            for (Map.Entry<Integer, CharacterData> e : data.getCharacters().entrySet()) {
                CharacterData cd = e.getValue();

                if (cd == null) {
                    cd = createMinimalCharacter(data.getName());
                    data.getCharacters().put(e.getKey(), cd);
                }

                autoFillObject(cd);

                // ❌ KHÔNG BAO GIỜ dùng new Stats()
                if (cd.getSTATS() == null) {
                    cd.setSTATS(createDefaultStats());
                }

                autoFillObject(cd.getSTATS());
            }

            if (data.getFriendsList() == null) data.setFriendsList(new ArrayList<>());
            if (data.getPendingFriends() == null) data.setPendingFriends(new ArrayList<>());
            if (data.getFriendInvites() == null) data.setFriendInvites(new ArrayList<>());
            if (data.getEnemiesList() == null) data.setEnemiesList(new ArrayList<>());

            if (data.getDeathInventory() == null) {
                Map<Integer,String> d = new HashMap<>();
                d.put(0, "1000000");
                data.setDeathInventory(d);
            }

            if (data.getHorseInventory() == null) data.setHorseInventory(new ArrayList<>());

            if (!data.getCharacters().containsKey(data.getLastCharacterSelect())) {
                data.setLastCharacterSelect(1);
            }

            if (data.getUnlockedSlots() <= 0) data.setUnlockedSlots(2);

        } catch (Exception ex) {
            Bukkit.getLogger().warning("autoUpdateData failed: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    /** Create a minimal CharacterData used as fallback when needed. */
    private static CharacterData createMinimalCharacter(String playerName) {
        Stats defaultStats = new Stats(1,1,1,1,1,1,1,1,1,0,0,0,0,0,0,0,0);
        Location spawn = Bukkit.getWorld(Main.getPlugin().getConfig().getString("Main-World")).getSpawnLocation();
        Map<String,Integer> defElements = new HashMap<>();
        defElements.put("FIRE",0); defElements.put("ICE",0); defElements.put("POISON",0); defElements.put("WILTED",0);
        return new CharacterData(playerName, "NEWBIE", new ArrayList<>(), 1, 0, 100,
                defaultStats, new HashMap<>(), 10,5,10,5, defElements, new HashMap<>(), 0, 100, spawn, null);
    }

    /**
     * Recursively fill missing fields for any object.
     * - Sets null fields to reasonable defaults
     * - Recurses into Lists/Maps/POJOs
     */
    private static void autoFillObject(Object obj) {
        if (obj == null) return;

        Class<?> cls = obj.getClass();
        Field[] fields = cls.getDeclaredFields();

        for (Field field : fields) {
            field.setAccessible(true);
            try {
                Object value = field.get(obj);
                Class<?> type = field.getType();

                // If value is null -> create a default
                if (value == null) {
                    Object defaultValue = createDefaultValue(field, type);
                    if (defaultValue != null) {
                        field.set(obj, defaultValue);
                        value = defaultValue;
                    }
                }

                // If still null (couldn't instantiate) -> skip recursion
                if (value == null) continue;

                // Recurse based on runtime type
                if (value instanceof Map<?, ?>) {
                    autoFillMap(field, (Map<?, ?>) value);
                } else if (value instanceof List<?>) {
                    autoFillList((List<?>) value);
                } else {
                    // avoid recursing into java builtin wrappers/strings/enums
                    if (!isSimpleType(type)) {
                        autoFillObject(value);
                    }
                }

            } catch (Exception ex) {
                // log only in debug-mode to avoid spam
                if (Main.getPlugin().getConfig().getBoolean("debug-mode", false)) {
                    Bukkit.getLogger().warning("autoFillObject failed on " + obj.getClass().getSimpleName() +
                            "." + field.getName() + " : " + ex.getMessage());
                    ex.printStackTrace();
                }
            }
        }
    }

    /** returns true if the class is a simple scalar type we shouldn't recurse into */
    private static boolean isSimpleType(Class<?> type) {
        return type.isPrimitive()
                || type == String.class
                || Number.class.isAssignableFrom(type)
                || type == Boolean.class
                || type.isEnum()
                || type == Character.class;
    }

    /**
     * Create a reasonable default value for a field (handles primitives, wrappers, List, Map, common types).
     * Uses field metadata (name) to help for map defaults.
     */
    private static Object createDefaultValue(Field field, Class<?> type) {
        try {
            // Strings
            if (type == String.class) return "";

            // Primitive types / wrappers
            if (type == int.class || type == Integer.class) return Integer.valueOf(0);
            if (type == long.class || type == Long.class) return Long.valueOf(0L);
            if (type == double.class || type == Double.class) return Double.valueOf(0.0);
            if (type == float.class || type == Float.class) return Float.valueOf(0f);
            if (type == short.class || type == Short.class) return Short.valueOf((short)0);
            if (type == byte.class || type == Byte.class) return Byte.valueOf((byte)0);
            if (type == boolean.class || type == Boolean.class) return Boolean.FALSE;
            if (type == char.class || type == Character.class) return Character.valueOf('\u0000');

            // Collection types
            if (List.class.isAssignableFrom(type)) return new ArrayList<>();
            if (Set.class.isAssignableFrom(type)) return new HashSet<>();
            if (Map.class.isAssignableFrom(type)) return new HashMap<>();

            // Inventory/ItemStack types or other Bukkit-specific: skip automatic creation (leave null)
            String typeName = type.getName();
            if (typeName.startsWith("org.bukkit.") || typeName.startsWith("net.md_5")) {
                return null;
            }

            // Otherwise attempt to create new instance via no-arg constructor
            try {
                Object instance = type.getDeclaredConstructor().newInstance();
                return instance;
            } catch (NoSuchMethodException ns) {
                // no default ctor -> return null
                return null;
            }
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * Auto-fill map:
     * - If key type is String and values are numeric (or null) and field name has a registry entry,
     *   add missing default keys with zero values.
     * - Recurse into nested maps/lists/objects found as values.
     *
     * Note: we don't rely on generic types at runtime; we check runtime classes of keys/values.
     */
    @SuppressWarnings("unchecked")
    private static void autoFillMap(Field owningField, Map<?, ?> map) {
        if (map == null) return;

        // Defensive: if map has String keys and Number/null values
        boolean keysAreString = map.keySet().stream().allMatch(k -> k instanceof String);
        boolean valuesAreNumberOrNull = map.values().stream().allMatch(v -> (v == null) || (v instanceof Number) || (v instanceof Map) || (v instanceof List) || !isSimpleType(v.getClass()));

        // If field name matches a known default-key registry and it's a String->Integer map,
        // then ensure keys exist with default Integer 0.
        if (owningField != null && keysAreString && valuesAreNumberOrNull) {
            String fieldName = owningField.getName().toUpperCase(Locale.ROOT);
            List<String> defaults = DEFAULT_MAP_KEYS.get(fieldName);
            if (defaults != null && !defaults.isEmpty()) {
                try {
                    Map<String, Integer> m = (Map<String, Integer>) map; // safe-ish due to runtime checks
                    for (String key : defaults) m.putIfAbsent(key, 0);
                } catch (ClassCastException ignored) {
                    // if cast fails, skip default key insertion
                }
            }
        }

        // Recurse into values
        for (Object val : map.values()) {
            if (val == null) continue;
            if (val instanceof Map<?, ?>) {
                autoFillMap(null, (Map<?, ?>) val); // nested map (no owning field info)
            } else if (val instanceof List<?>) {
                autoFillList((List<?>) val);
            } else if (!isSimpleType(val.getClass())) {
                autoFillObject(val);
            }
        }
    }

    /** overload for calls where we don't have owning Field metadata */
    private static void autoFillMap(Map<?, ?> map) {
        autoFillMap(null, map);
    }

    /** fill list items recursively */
    private static void autoFillList(List<?> list) {
        if (list == null) return;
        for (Object item : list) {
            if (item == null) continue;
            if (item instanceof Map<?, ?>) {
                autoFillMap((Map<?, ?>) item);
            } else if (item instanceof List<?>) {
                autoFillList((List<?>) item);
            } else if (!isSimpleType(item.getClass())) {
                autoFillObject(item);
            }
        }
    }

    public static boolean isInFront(Player p, Entity e, double range) {
        Vector toTarget = e.getLocation().toVector()
                .subtract(p.getLocation().toVector())
                .normalize();

        Vector facing = p.getLocation().getDirection().normalize();

        double dot = facing.dot(toTarget);

        return dot > 0.6 && p.getLocation().distance(e.getLocation()) <= range;
    }


// ------------------ END AUTO-UPDATE UTILITIES ------------------


}
