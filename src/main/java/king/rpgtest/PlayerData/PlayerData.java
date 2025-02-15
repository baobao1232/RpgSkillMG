package king.rpgtest.PlayerData;

import com.google.gson.Gson;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.*;

public class PlayerData {
    private UUID UUID;
    private String NAME;
    private String REG_DATE;
    private String CLASS;
    private List<String> SUBCLASS;
    private int LEVEL;
    private int EXP;
    private int EXP_REQUIRED_FOR_NEXT_LEVEL;
    private Stats STATS;
    private Map<Integer, String> SLOTSKILL;
    private int CURRENTHP;
    private int CURRENTMP;
    private int MAXHP;
    private int MAXMP;
    private List<String> FRIENDSLIST;
    private List<String> FPENDING;
    private List<String> FINVITE;
    private List<String> ENEMIESLIST;
    private Map<String, Integer> ELEMENTS;
    private Map<String, Integer> SKILLS;
    private int currentFriendPage;
    private int KILL;

    // Map để lưu số EXP yêu cầu cho từng level
    private static Map<Integer, Integer> expRequirements = new HashMap<>();
    private int currentDeathId;
    private Map<Integer, String> deathInventory;


    // Constructor
    public PlayerData(UUID UUID, String NAME, String REG_DATE, String CLASS, List<String> SUBCLASS, int LEVEL, int EXP, int EXP_REQUIRED_FOR_NEXT_LEVEL,
                      Stats STATS, Map<Integer, String> SLOTSKILL, int CURRENTHP, int CURRENTMP, int MAXHP, int MAXMP,
                      List<String> FRIENDSLIST, List<String> FPENDING, List<String> FINVITE, List<String> ENEMIESLIST,
                      Map<String, Integer> ELEMENTS, Map<String, Integer> SKILLS, int currentFriendPage, int KILL,
                      int currentDeathId, Map<Integer, String> deathInventory) { // Thêm các tham số mới vào constructor
        this.UUID = UUID;
        this.NAME = NAME;
        this.REG_DATE = REG_DATE;
        this.CLASS = CLASS;
        this.SUBCLASS = SUBCLASS;
        this.LEVEL = LEVEL;
        this.EXP = EXP;
        this.EXP_REQUIRED_FOR_NEXT_LEVEL = expRequirements.getOrDefault(LEVEL, 0);
        this.STATS = STATS;
        this.SLOTSKILL = SLOTSKILL;
        this.CURRENTHP = CURRENTHP;
        this.CURRENTMP = CURRENTMP;
        this.MAXHP = MAXHP;
        this.MAXMP = MAXMP;
        this.FRIENDSLIST = FRIENDSLIST;
        this.FPENDING = FPENDING;
        this.FINVITE = FINVITE;
        this.ENEMIESLIST = ENEMIESLIST;
        this.ELEMENTS = ELEMENTS;
        this.SKILLS = SKILLS;
        this.currentFriendPage = currentFriendPage;
        this.KILL = KILL;
        this.currentDeathId = currentDeathId;
        this.deathInventory = deathInventory;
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

    public String getCLASS() {
        return CLASS;
    }

    public void setCLASS(String CLASS) {
        this.CLASS = CLASS;
    }

    public List<String> getSUBCLASS(){
        return SUBCLASS;
    }

    public void setSUBCLASS(List<String> SUBCLASS){
        this.SUBCLASS = SUBCLASS;
    }

    public int getLEVEL() {
        return LEVEL;
    }

    public void setLEVEL(int LEVEL) {
        this.LEVEL = LEVEL;
        this.EXP_REQUIRED_FOR_NEXT_LEVEL = expRequirements.getOrDefault(LEVEL, 0); // Cập nhật EXP khi level thay đổi
    }

    public int getEXP() {
        return EXP;
    }

    public void setEXP(int EXP) {
        this.EXP = EXP;
    }

    public int getEXPRequiredForNextLevel() {
        return EXP_REQUIRED_FOR_NEXT_LEVEL;
    }

    public static int getExpRequirementForLevel(int level) {
        return expRequirements.getOrDefault(level, 0);
    }

    public void setEXPRequiredForNextLevel(int expRequired) {
        this.EXP_REQUIRED_FOR_NEXT_LEVEL = expRequired;
    }

    public Stats getStats() {
        return STATS;
    }

    public void setStats(Stats STATS) {
        this.STATS = STATS;
    }

    public int getCURRENTHP() {
        return CURRENTHP;
    }

    public void setCURRENTHP(int CURRENTHP) {
        this.CURRENTHP = CURRENTHP;
    }

    public int getMAXHP() {
        return STATS.getHP() * 10;
    }

    public void setMAXHP(int MAXHP) {
        this.MAXHP = MAXHP;
    }

    public int getCURRENTMP() {
        return CURRENTMP;
    }

    public void setCURRENTMP(int CURRENTMP) {
        this.CURRENTMP = CURRENTMP;
    }

    public int getMAXMP() {
        return STATS.getMP() * 5;
    }

    public void setMAXMP(int MAXMP) {
        this.MAXMP = MAXMP;
    }

    public List<String> getFriendsList() {
        return FRIENDSLIST;
    }

    public void setFriendsList(List<String> FRIENDSLIST) {
        this.FRIENDSLIST = FRIENDSLIST;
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

    public List<String> getEnemiesList() {
        return ENEMIESLIST;
    }

    public void setEnemiesList(List<String> ENEMIESLIST) {
        this.ENEMIESLIST = ENEMIESLIST;
    }

    public Map<String, Integer> getElements() {
        return ELEMENTS;
    }

    public void setElements(Map<String, Integer> ELEMENTS) {
        this.ELEMENTS = ELEMENTS;
    }

    public Map<String, Integer> getSkills() {
        return SKILLS;
    }

    public void setSkills(Map<String, Integer> SKILLS) {
        this.SKILLS = SKILLS;
    }

    public int getCurrentFriendPage() {
        return currentFriendPage;
    }

    public void setCurrentFriendPage(int currentFriendPage) {
        this.currentFriendPage = currentFriendPage;
    }

    public int getKILL() {
        return KILL;
    }

    public void setKILL(int KILL) {
        this.KILL = KILL;
    }

    public Map<Integer, String> getSLOTSKILL() {
        return SLOTSKILL;
    }

    public void setSLOTSKILL(Map<Integer, String> SLOTSKILL) {
        this.SLOTSKILL = SLOTSKILL;
    }

    public void clearSkills() {
        this.SLOTSKILL.clear();
    }

    // Skill-related methods
    public void setSkillLevel(String skillName, int level) {
        this.SKILLS.put(skillName, level);
    }

    public void learnSkill(String skillName, int level) {
        this.SKILLS.put(skillName, level);
    }

    public boolean hasSkill(String skillName) {
        return this.SKILLS.containsKey(skillName);
    }

    public Integer getSkillLevel(String skillName) {
        return this.SKILLS.getOrDefault(skillName, 0);  // Trả về 0 nếu không tìm thấy skillName trong SKILLS
    }

    public void removeSkill(String skillName) {
        this.SKILLS.remove(skillName);
    }

    public void resetStats() {
        this.STATS.setHP(1);
        this.STATS.setMP(1);
        this.setCURRENTMP(5);
        this.STATS.setSTR(1);
        this.STATS.setDEX(1);
        this.STATS.setAP(1);
        this.STATS.setSPD(1);
        this.STATS.setDEF(1);
        this.STATS.setXPBONUS(1);
        this.STATS.setATKSPD(1);
        this.getStats().settotalPoints(0);

    }


    // Friend and enemy management
    public void addFriend(String newFriend) {
        if (!FRIENDSLIST.contains(newFriend)) {
            FRIENDSLIST.add(newFriend);
        }
    }

    public boolean removeFriend(String friendName) {
        return FRIENDSLIST.remove(friendName);
    }

    public void addEnemy(String newEnemy) {
        if (!ENEMIESLIST.contains(newEnemy)) {
            ENEMIESLIST.add(newEnemy);
        }
    }

    public void clearEnemies() {
        ENEMIESLIST.clear();
    }

    public void removeEnemy(String enemyName) {
        ENEMIESLIST.remove(enemyName);
    }

    // Mana-related methods
    public void consumeFoodToRestoreMP(int foodLevel, Player player) {
        int mpRestoreAmount = 0;
        if (foodLevel >= 10 && foodLevel < 20) {
            mpRestoreAmount = 1;
        } else if (foodLevel >= 20) {
            mpRestoreAmount = 2;
        }

        if (mpRestoreAmount > 0) {
            restoreMP(mpRestoreAmount, player);
        }
    }

    public void restoreMP(int mpRestoreAmount, Player player) {
        int currentMP = getCURRENTMP();
        int maxMP = getMAXMP();

        if (currentMP < maxMP) {
            int newMP = currentMP + mpRestoreAmount;
            if (newMP > maxMP) {
                newMP = maxMP;
            }

            if (mpRestoreAmount > 0) {
                PlayerDataManager.showHologram(player, "mp", mpRestoreAmount);
            }

            setCURRENTMP(newMP);
        }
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

    public static PlayerData fromJson(String json) {
        Gson gson = new Gson();
        return gson.fromJson(json, PlayerData.class);
    }

    // Phương thức để tải EXP từ config
    public static void loadExpRequirements(FileConfiguration config) {
        expRequirements.clear();
        for (String key : config.getConfigurationSection("levels").getKeys(false)) {
            int level = Integer.parseInt(key);
            int exp = config.getInt("levels." + key);
            expRequirements.put(level, exp);
        }
    }
}
