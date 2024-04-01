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

    // Constructor
    public PlayerData(UUID UUID, String NAME, String CLASS, int LEVEL, int EXP, Stats STATS) {
        this.UUID = UUID;
        this.NAME = NAME;
        this.CLASS = CLASS;
        this.LEVEL = LEVEL;
        this.EXP = EXP;
        this.STATS = STATS;
    }

    // Getters
    public UUID getUUID() {
        return UUID;
    }

    public Stats getStats() {
        return STATS;
    }

    public int getSTR() {
        return STATS.getSTR(); // Đây là một ví dụ, bạn có thể tính toán dựa trên các thuộc tính khác nếu cần thiết
    }

    // Other getters and setters for NAME, CLASS, LEVEL, EXP, STATS
    public static PlayerData fromJson(String json) {
        Gson gson = new Gson();
        return gson.fromJson(json, PlayerData.class);
    }

    // Phương thức để chuyển đổi thành chuỗi JSON
    public String toJSON() {
        return "{\"UUID\":\"" + UUID.toString() + "\",\"NAME\":\"" + NAME + "\",\"CLASS\":\"" + CLASS + "\",\"LEVEL\":" + LEVEL + ",\"EXP\":" + EXP + ",\"STATS\":" + STATS.toJSON() + "}";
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
}
