package king.rpgtest.PlayerData;

public class Stats {

    private int HP;
    private int MP;
    private int STR;
    private int DEX;
    private int AP;
    private int SPD;
    private int DEF;
    private int XPBONUS;
    private int ATKSPD;
    private int totalPoints;
    private int skillPoints;

    public Stats(int HP, int MP, int STR, int DEX, int AP, int SPD, int DEF, int XPBONUS, int ATKSPD, int totalPoints, int skillPoints) {
        this.HP = HP;
        this.MP = MP;
        this.STR = STR;
        this.DEX = DEX;
        this.AP = AP;
        this.SPD = SPD;
        this.DEF = DEF;
        this.XPBONUS = XPBONUS;
        this.ATKSPD = ATKSPD;
        this.totalPoints = totalPoints;
        this.skillPoints = skillPoints;

    }

    // Getters và setters
    public int getSTR() {
        return STR;
    }

    public void setSTR(int STR) {
        this.STR = STR;
    }

    public int getHP() {
        return HP;
    }

    public void setHP(int HP) {
        this.HP = HP;
    }

    public int getMP() {
        return MP;
    }

    public void setMP(int MP) {
        this.MP = MP;
    }

    public int getDEX() {
        return DEX;
    }

    public void setDEX(int DEX) {
        this.DEX = DEX;
    }

    public int getAP() {
        return AP;
    }

    public void setAP(int AP) {
        this.AP = AP;
    }

    public int getSPD() {
        return SPD;
    }

    public void setSPD(int SPD) {
        this.SPD = SPD;
    }

    public int getDEF() {
        return DEF;
    }

    public void setDEF(int DEF) {
        this.DEF = DEF;
    }

    public int getXPBONUS() {
        return XPBONUS;
    }

    public void setXPBONUS(int XPBONUS) {
        this.XPBONUS = XPBONUS;
    }

    public int getATKSPD() { return ATKSPD; }

    public void setATKSPD(int ATKSPD) { this.ATKSPD = ATKSPD; }

    public int gettotalPoints() {
        return totalPoints;
    }

    public void settotalPoints(int totalPoints){
        this.totalPoints = totalPoints;
    }

    public int getSkillPoints() { return skillPoints; }

    public void setSkillPoints(int skillPoints) { this.skillPoints = skillPoints; }

    public String toJSON() {
        return "{\"HP\":" + HP + ",\"MP\":" + MP + ",\"STR\":" + STR + ",\"DEX\":" + DEX + ",\"AP\":" + AP + ",\"SPD\":" + SPD + ",\"DEF\":" + DEF + ",\"XPBONUS\":" + XPBONUS + ",\"totalPoints\":" + totalPoints + ",\"skillPoints\":" + skillPoints + "}";
    }
}
