package king.rpgtest.PlayerData;

import com.google.gson.Gson;

import java.util.UUID;

public class PlayerData {
    private UUID UUID;
    private String NAME;
    private String CLASS;
    private int LEVEL;
    private int EXP;
    private Stats STATS;
    private int CURRENTHP;
    private int CURRENTMP;
    private int MAXHP;
    private int MAXMP;

    // Constructor
    public PlayerData(UUID UUID, String NAME, String CLASS, int LEVEL, int EXP, Stats STATS, int CURRENTHP, int CURRENTMP, int MAXHP, int MAXMP) {
        this.UUID = UUID;
        this.NAME = NAME;
        this.CLASS = CLASS;
        this.LEVEL = LEVEL;
        this.EXP = EXP;
        this.STATS = STATS;
        this.CURRENTHP = CURRENTHP;
        this.CURRENTMP = CURRENTMP;
        this.MAXHP = MAXHP;
        this.MAXMP = MAXMP;
    }

    // Getters
    public UUID getUUID() {
        return UUID;
    }

    public Stats getStats() {
        return STATS;
    }
    public void setStats(Stats stats) {
        this.STATS = stats;
    }
    //get
    public int getSTR() {
        return STATS.getSTR();
    }

    // Other getters and setters for NAME, CLASS, LEVEL, EXP, STATS
    public static PlayerData fromJson(String json) {
        Gson gson = new Gson();
        return gson.fromJson(json, PlayerData.class);
    }

    // Phương thức để chuyển đổi thành chuỗi JSON
    public String toJSON() {
        return "{\"UUID\":\"" + UUID.toString() + "\",\"NAME\":\"" + NAME + "\",\"CLASS\":\"" + CLASS + "\",\"LEVEL\":" + LEVEL + ",\"EXP\":" + EXP + ",\"STATS\":" + STATS.toJSON() + ",\"CURRENTHP\":" + CURRENTHP + ",\"CURRENTMP\":" + CURRENTMP + ",\"MAXHP\":" + calculateMaxHP() + ",\"MAXMP\":" + calculateMaxMP() + "}";
    }


    // Phương thức setter để đặt giá trị cho EXP
    public void setEXP(int exp) {
        this.EXP = exp;
    }

    // Phương thức getter để lấy giá trị của EXP
    public int getEXP() {
        return EXP;
    }

    public String getName(){
        return NAME;
    }

    //HP
    public int getMAXHP() {
        return MAXHP;
    }

    public void setMAXHP(int MAXHP) {
        this.MAXHP = MAXHP;
    }

    public int getCURRENTHP() {
        return CURRENTHP;
    }

    public void setCURRENTHP(int CURRENTHP) {
        this.CURRENTHP = CURRENTHP;
    }

    public int calculateMaxHP() {
        return STATS.getHP() * 10;
    }

    //MP
    public int getMAXMP() {
        return MAXMP;
    }

    public void setMAXMP(int MAXMP) {
        this.MAXMP = MAXMP;
    }

    public int getCURRENTMP() {
        return CURRENTMP;
    }

    public void setCURRENTMP(int CURRENTMP) {
        this.CURRENTMP = CURRENTMP;
    }

    public int calculateMaxMP() {
        return STATS.getMP() * 10;
    }

    public int getDEF(){
        return STATS.getDEF();
    }

    public int getDEX(){
        return STATS.getDEX();
    }

    public int getLEVEL(){
        return LEVEL;
    }

}
