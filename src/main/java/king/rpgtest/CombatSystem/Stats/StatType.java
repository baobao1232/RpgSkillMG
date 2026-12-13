package king.rpgtest.CombatSystem.Stats;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.Stats;
import java.util.Locale;
public enum StatType {
    HP, MP, STR, DEX, AP, SPD, DEF, XPBONUS, ATKSPD, ID, BA, EVA, CDR,
    HPREGEN, MPREGEN, FIRE, ICE, POISON, WILTED, TOTALPOINTS, SKILLPOINTS;
    public static StatType parse(String key) {
        if (key == null) return null;
        try { return valueOf(key.trim().toUpperCase(Locale.ROOT)); }
        catch (IllegalArgumentException ex) { return null; }
    }
    public double read(CharacterData data) {
        if (data == null || data.getSTATS() == null) return 0;
        Stats s = data.getSTATS();
        return switch (this) {
            case HP -> s.getHP(); case MP -> s.getMP(); case STR -> s.getSTR();
            case DEX -> s.getDEX(); case AP -> s.getAP(); case SPD -> s.getSPD();
            case DEF -> s.getDEF(); case XPBONUS -> s.getXPBONUS(); case ATKSPD -> s.getATKSPD();
            case ID -> s.getID(); case BA -> s.getBA(); case EVA -> s.getEVA(); case CDR -> s.getCDR();
            case HPREGEN -> s.getHpRegen(); case MPREGEN -> s.getMpRegen();
            case TOTALPOINTS -> s.gettotalPoints(); case SKILLPOINTS -> s.getSkillPoints();
            case FIRE, ICE, POISON, WILTED -> data.getELEMENTS() == null ? 0 : data.getELEMENTS().getOrDefault(name(), 0);
        };
    }
}
