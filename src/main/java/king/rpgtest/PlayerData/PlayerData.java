package king.rpgtest.PlayerData;

import com.google.gson.Gson;
import org.bukkit.configuration.file.FileConfiguration;
import java.util.*;

public class PlayerData {
    private static Map<Integer, Integer> expRequirements = new HashMap<>();

    private UUID UUID;
    private String NAME;
    private String REG_DATE;
    private Map<Integer, CharacterData> characters;  // Thêm map để quản lý nhiều nhân vật
    private List<String> FRIENDSLIST;
    private List<String> FPENDING;
    private List<String> FINVITE;
    private List<String> ENEMIESLIST;
    private int currentFriendPage;
    private int currentDeathId;
    private Map<Integer, String> deathInventory;
    private List<String> HORSEINVENTORY;
    private int lastCharacterSelect; // ID nhân vật đã chọn gần nhất
    private int KILLER;
    private int unlockedSlots;

    // Constructor
    public PlayerData(UUID UUID, String NAME, String REG_DATE, Map<Integer, CharacterData> characters,
                      List<String> FRIENDSLIST, List<String> FPENDING, List<String> FINVITE, List<String> ENEMIESLIST,
                      int currentFriendPage, int currentDeathId, Map<Integer, String> deathInventory, List<String> HORSEINVENTORY,
                      int lastCharacterSelect, int KILLER, int unlockedSlots) {
        this.UUID = UUID;
        this.NAME = NAME;
        this.REG_DATE = REG_DATE;
        this.characters = characters;
        this.FRIENDSLIST = FRIENDSLIST;
        this.FPENDING = FPENDING;
        this.FINVITE = FINVITE;
        this.ENEMIESLIST = ENEMIESLIST;
        this.currentFriendPage = currentFriendPage;
        this.currentDeathId = currentDeathId;
        this.deathInventory = deathInventory;
        this.HORSEINVENTORY = HORSEINVENTORY;
        this.lastCharacterSelect = lastCharacterSelect;
        this.KILLER = KILLER;
        this.unlockedSlots = unlockedSlots; // 🟢 gán vào

    }

    // Getters and setters
    public UUID getUUID() {
        return UUID;
    }

    public void setUUID(UUID UUID) {
        this.UUID = UUID;
    }

    public String getName() {
        return NAME;
    }

    public void setName(String NAME) {
        this.NAME = NAME;
    }

    public String getREG_DATE() {
        return REG_DATE;
    }

    public void setREG_DATE(String REG_DATE) {
        this.REG_DATE = REG_DATE;
    }

    public Map<Integer, CharacterData> getCharacters() {
        return characters;
    }

    public void setCharacters(Map<Integer, CharacterData> characters) {
        this.characters = characters;
    }

    public List<String> getFriendsList() {
        return FRIENDSLIST;
    }

    public void setFriendsList(List<String> FRIENDSLIST) {
        this.FRIENDSLIST = FRIENDSLIST;
    }

    public void addFriend(String newFriend) {
        if (!FRIENDSLIST.contains(newFriend)) {
            FRIENDSLIST.add(newFriend);
        }
    }

    public boolean removeFriend(String friendName) {
        return FRIENDSLIST.remove(friendName);
    }

    public List<String> getPendingFriends() {
        return FPENDING;
    }

    public void setPendingFriends(List<String> FPENDING) {
        this.FPENDING = FPENDING;
    }

    public List<String> getFriendInvites() {
        return FINVITE;
    }

    public void setFriendInvites(List<String> FINVITE) {
        this.FINVITE = FINVITE;
    }

    public int getCurrentFriendPage() {
        return currentFriendPage;
    }

    public void setCurrentFriendPage(int currentFriendPage) {
        this.currentFriendPage = currentFriendPage;
    }

    public int getCurrentDeathId() {
        return currentDeathId;
    }

    public void setCurrentDeathId(int currentDeathId) {
        this.currentDeathId = currentDeathId;
    }

    public Map<Integer, String> getDeathInventory() {
        return deathInventory;
    }

    public void setDeathInventory(Map<Integer, String> deathInventory) {
        this.deathInventory = deathInventory;
    }

    public List<String> getHorseInventory(){
        return HORSEINVENTORY;
    }

    public void setHorseInventory(List<String> HORSEINVENTORY){
        this.HORSEINVENTORY = HORSEINVENTORY;
    }

    public int getLastCharacterSelect() {
        return lastCharacterSelect;
    }

    public void setLastCharacterSelect(int lastCharacterSelect) {
        this.lastCharacterSelect = lastCharacterSelect;
    }

    // Enemy management methods
    public List<String> getEnemiesList() {
        return ENEMIESLIST;
    }

    public void setEnemiesList(List<String> ENEMIESLIST) {
        this.ENEMIESLIST = ENEMIESLIST;
    }

    public void addEnemy(String enemyName) {
        if (!ENEMIESLIST.contains(enemyName)) {
            ENEMIESLIST.add(enemyName);
        }
    }

    public void removeEnemy(String enemyName) {
        ENEMIESLIST.remove(enemyName);
    }

    public boolean isEnemy(String playerName) {
        return ENEMIESLIST.contains(playerName);
    }

    public int getKILLER() { return KILLER; }

    public void setKILLER(int KILLER) { this.KILLER = KILLER; }

    public int getUnlockedSlots() {
        return unlockedSlots;
    }

    public void setUnlockedSlots(int unlockedSlots) {
        this.unlockedSlots = unlockedSlots;
    }


    // Convert PlayerData to JSON string
    public static PlayerData fromJson(String json) {
        Gson gson = new Gson();
        return gson.fromJson(json, PlayerData.class);
    }

    public String toJson() {
        Gson gson = new Gson();
        return gson.toJson(this);
    }


    // Load EXP requirements from the configuration file
    public static void loadExpRequirements(FileConfiguration config) {
        expRequirements.clear();  // Xóa map cũ
        for (String key : config.getConfigurationSection("levels").getKeys(false)) {
            int level = Integer.parseInt(key);  // Lấy cấp độ
            int exp = config.getInt("levels." + key);  // Lấy EXP yêu cầu cho cấp độ
            expRequirements.put(level, exp);  // Lưu vào map
        }
    }

    // Get the EXP requirement for a specific level
    public static int getExpRequirementForLevel(int level) {
        return expRequirements.getOrDefault(level, 0);  // Trả về EXP yêu cầu cho cấp độ, mặc định là 0 nếu không có
    }

}
