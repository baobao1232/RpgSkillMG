package king.rpgtest.PlayerData;

public class Stats {

    private int HP, MP, STR, DEX, AP, SPD, DEF, XPBONUS, ATKSPD, ID, BA, EVA, totalPoints, skillPoints;
    private int hpRegen, mpRegen;
    private double CDR;

    // Constructor
    public Stats(int HP, int MP, int STR, int DEX, int AP, int SPD, int DEF, int XPBONUS, int ATKSPD, int ID, int BA, double CDR, int EVA, int hpRegen, int mpRegen, int totalPoints, int skillPoints) {
        this.HP = HP;
        this.MP = MP;
        this.STR = STR;
        this.DEX = DEX;
        this.AP = AP;
        this.SPD = SPD;
        this.DEF = DEF;
        this.XPBONUS = XPBONUS;
        this.ATKSPD = ATKSPD;
        this.ID = ID;
        this.BA = BA;
        this.CDR = CDR;
        this.EVA = EVA;
        this.hpRegen = hpRegen;
        this.mpRegen = mpRegen;
        this.totalPoints = totalPoints;
        this.skillPoints = skillPoints;
    }

    // Getters and Setters
    public int getHP() { return HP; }
    public void setHP(int HP) { this.HP = HP; }

    public int getMP() { return MP; }
    public void setMP(int MP) { this.MP = MP; }

    public int getSTR() { return STR; }
    public void setSTR(int STR) { this.STR = STR; }

    public int getDEX() { return DEX; }
    public void setDEX(int DEX) { this.DEX = DEX; }

    public int getAP() { return AP; }
    public void setAP(int AP) { this.AP = AP; }

    public int getSPD() { return SPD; }
    public void setSPD(int SPD) { this.SPD = SPD; }

    public int getDEF() { return DEF; }
    public void setDEF(int DEF) { this.DEF = DEF; }

    public int getXPBONUS() { return XPBONUS; }
    public void setXPBONUS(int XPBONUS) { this.XPBONUS = XPBONUS; }

    public int getATKSPD() { return ATKSPD; }
    public void setATKSPD(int ATKSPD) { this.ATKSPD = ATKSPD; }

    public int getID() { return ID; }
    public void setID(int ID) { this.ID = ID; }

    public int getBA() { return BA; }
    public void setBA(int BA) { this.BA = BA; }

    public double getCDR() { return CDR; }
    public void setCDR(double CDR) { this.CDR = CDR; }

    public int getEVA() { return EVA; }
    public void setEVA(int EVA) { this.EVA = EVA; }

    public int getHpRegen() { return hpRegen; }
    public void setHpRegen(int hpRegen) { this.hpRegen = hpRegen; }

    public int getMpRegen() { return mpRegen; }
    public void setMpRegen(int mpRegen) { this.mpRegen = mpRegen; }

    public int gettotalPoints() { return totalPoints; }
    public void settotalPoints(int totalPoints) { this.totalPoints = totalPoints; }

    public int getSkillPoints() { return skillPoints; }
    public void setSkillPoints(int skillPoints) { this.skillPoints = skillPoints; }
}
