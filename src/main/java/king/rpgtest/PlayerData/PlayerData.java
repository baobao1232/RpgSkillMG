package king.rpgtest.PlayerData;

import com.google.gson.*;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PlayerData {
    private UUID UUID;
    private String NAME;
    private String CLASS;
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
    // Constructor
    public PlayerData(UUID UUID, String NAME, String CLASS, int LEVEL, int EXP, int EXP_REQUIRED_FOR_NEXT_LEVEL, Stats STATS, Map<Integer, String> SLOTSKILL, int CURRENTHP, int CURRENTMP, int MAXHP, int MAXMP, List<String> FRIENDSLIST, List<String> FPENDING, List<String> FINVITE, List<String> ENEMIESLIST, Map<String, Integer> ELEMENTS, Map<String, Integer> SKILLS, int currentFriendPage) {
        this.UUID = UUID;
        this.NAME = NAME;
        this.CLASS = CLASS;
        this.LEVEL = LEVEL;
        this.EXP = EXP;
        this.EXP_REQUIRED_FOR_NEXT_LEVEL = EXP_REQUIRED_FOR_NEXT_LEVEL;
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
    }

    // Getters and setters

    public Map<String, Integer> getSkills() {
        return SKILLS;
    }

    public void setSkills(Map<String, Integer> SKILLS) {
        this.SKILLS = SKILLS;
    }

    public void setSkillLevel(String skillName, int level) {
        this.SKILLS.put(skillName, level);
    }


    public void learnSkill(String skillName, int level) {
        this.SKILLS.put(skillName, level);
    }

    public Integer getSkillLevel(String skillName) {
        return this.SKILLS.get(skillName);
    }

    public void removeSkill(String skillName) {
        this.SKILLS.remove(skillName);
    }

    public Map<String, Integer> getElements() {
        return ELEMENTS;
    }

    public void setElements(Map<String, Integer> ELEMENTS) {
        this.ELEMENTS = ELEMENTS;
    }

    public UUID getUUID() {
        return UUID;
    }

    public String getName(){
        return NAME;
    }

    public int getLEVEL(){
        return LEVEL;
    }

    public void setLEVEL(int LEVEL){
        this.LEVEL = LEVEL;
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

    public void setEXPRequiredForNextLevel(int expRequired) {
        this.EXP_REQUIRED_FOR_NEXT_LEVEL = expRequired;
    }


    public Stats getStats() {
        return STATS;
    }

    public void setStats(Stats stats) {
        this.STATS = stats;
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

    public void consumeFoodToRestoreMP(int foodLevel,Player player) {
        int mpRestoreAmount = 0;
        // Kiểm tra nếu food level đủ lớn để hồi mana
        if (foodLevel >= 10 && foodLevel < 20) {
            // Nếu food level từ 10 đến 19, hồi mana một cách chậm
            mpRestoreAmount = 1;
        } else if (foodLevel >= 20) {
            // Nếu food level là 20, hồi mana một cách nhanh chóng
            mpRestoreAmount = 3;
        }

        // Gọi phương thức restoreMP chỉ khi có mana được hồi
        if (mpRestoreAmount > 0) {
            restoreMP(mpRestoreAmount, player);
        }
    }

    // Phương thức hồi mana
    public void restoreMP(int mpRestoreAmount, Player player) {
        int currentMP = getCURRENTMP();
        int maxMP = getMAXMP();

        // Kiểm tra nếu currentMP chưa đạt tới maxMP
        if (currentMP < maxMP) {
            // Tính toán mana mới
            int newMP = currentMP + mpRestoreAmount;
            // Đảm bảo mana không vượt quá giá trị tối đa
            if (newMP > maxMP) {
                newMP = maxMP;
            }

            if (mpRestoreAmount > 0) {
                PlayerDataManager.showHologram(player, "mp", mpRestoreAmount);
            }

            // Đặt giá trị mana mới
            setCURRENTMP(newMP);
        }
    }

    public String getCLASS() {
        return CLASS;
    }

    public void setCLASS(String CLASS){
        this.CLASS = CLASS;
    }

    public Map<Integer, String> getSLOTSKILL() {
        return SLOTSKILL;
    }

    public void clearSkills() {
        this.SLOTSKILL.clear();
    }

    //Friends list

    public List<String> getFriendsList() {
        return FRIENDSLIST;
    }

    public void setFriendsList(List<String> friendsList) {
        this.FRIENDSLIST = friendsList;
    }

    public List<String> getPendingFriends() {
        return FPENDING;
    }

    public void setPendingFriends(List<String> pendingFriends) {
        this.FPENDING = pendingFriends;
    }

    public List<String> getFriendInvites() {
        return FINVITE;
    }

    public void setFriendInvites(List<String> friendInvites) {
        this.FINVITE = friendInvites;
    }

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

    public void removeEnemy(String enemyName) {
        ENEMIESLIST.remove(enemyName);
    }

    public int getCurrentFriendPage() {
        return currentFriendPage;
    }

    public void setCurrentFriendPage(int currentFriendPage) {
        this.currentFriendPage = currentFriendPage;
    }

    public static PlayerData fromJson(String json) {
        Gson gson = new Gson();
        return gson.fromJson(json, PlayerData.class);
    }
}
