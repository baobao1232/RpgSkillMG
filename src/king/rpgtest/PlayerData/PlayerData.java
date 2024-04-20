package king.rpgtest.PlayerData;

import com.google.gson.Gson;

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

    // Constructor
    public PlayerData(UUID UUID, String NAME, String CLASS, int LEVEL, int EXP, int EXP_REQUIRED_FOR_NEXT_LEVEL, Stats STATS, Map<Integer, String> SLOTSKILL, int CURRENTHP, int CURRENTMP, int MAXHP, int MAXMP) {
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
        calculateExpRequiredForNextLevel();
    }



    // Getters and setters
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
        checkLevelUp();
    }

    public int getEXPRequiredForNextLevel() {
        return EXP_REQUIRED_FOR_NEXT_LEVEL;
    }

    public void setEXPRequiredForNextLevel(int expRequired) {
        this.EXP_REQUIRED_FOR_NEXT_LEVEL = expRequired;
    }

    public void checkLevelUp() {
        while (EXP >= EXP_REQUIRED_FOR_NEXT_LEVEL) {
            LEVEL++;
            EXP -= EXP_REQUIRED_FOR_NEXT_LEVEL;
            calculateExpRequiredForNextLevel();
        }
    }

    public void calculateExpRequiredForNextLevel() {
        // Đặt quy tắc tính EXP cần cho cấp độ tiếp theo tại đây
        EXP_REQUIRED_FOR_NEXT_LEVEL = (int) (EXP_REQUIRED_FOR_NEXT_LEVEL * 1.5);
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
        return STATS.getMP() * 2;
    }

    public void setMAXMP(int MAXMP) {
        this.MAXMP = MAXMP;
    }

    // Other methods
    public int calculateMaxHP() {
        return STATS.getHP() * 10;
    }

    public int calculateMaxMP() {
        return STATS.getMP() * 10;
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

    public static PlayerData fromJson(String json) {
        Gson gson = new Gson();
        return gson.fromJson(json, PlayerData.class);
    }


    public String toJSON() {
        return "{\n" +
                "  \"UUID\": \"" + UUID.toString() + "\",\n" +
                "  \"NAME\": \"" + NAME + "\",\n" +
                "  \"CLASS\": \"" + CLASS + "\",\n" +
                "  \"LEVEL\": " + LEVEL + ",\n" +
                "  \"EXP\": " + EXP + ",\n" +
                "  \"EXP_REQUIRED_FOR_NEXT_LEVEL\": " + EXP_REQUIRED_FOR_NEXT_LEVEL + ",\n" +
                "  \"STATS\": " + STATS.toJSON() + ",\n" +
                "  \"SLOTSKILL\": " + SLOTSKILL + ",\n" +
                "  \"CURRENTHP\": " + CURRENTHP + ",\n" +
                "  \"CURRENTMP\": " + CURRENTMP + ",\n" +
                "  \"MAXHP\": " + calculateMaxHP() + ",\n" +
                "  \"MAXMP\": " + calculateMaxMP() + "\n" +
                "}";

    }

}
