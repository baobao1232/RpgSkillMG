package king.rpgtest.PlayerData;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;

import java.util.List;
import java.util.Map;

public class CharacterData {

    private String NAME;
    private String CLASS;
    private List<String> SUBCLASS;
    private int LEVEL;
    private int EXP;
    private int EXP_REQUIRED_FOR_NEXT_LEVEL;
    private Stats STATS;
    // Persist actual applied equipment deltas alongside effective stats.
    // Old JSON has no ledger; no destructive guesses about legacy bonuses.
    private Map<String, Integer> nativeEquipmentBonus;

    public Map<String, Integer> getNativeEquipmentBonus() {
        if (nativeEquipmentBonus == null) nativeEquipmentBonus = new java.util.HashMap<>();
        return nativeEquipmentBonus;
    }
    private Map<Integer, String> SLOTSKILL;
    private int CURRENTHP;
    private int CURRENTMP;
    private int MAXHP;
    private int MAXMP;
    private Map<String, Integer> ELEMENTS;
    private Map<String, Integer> SKILLS;
    private int KILL;
    private int SOUL;
    private SerializableLocation location; // Sử dụng class mới
    private String inventoryBase64; // 🔥 Lưu Inventory dưới dạng Base64

    // Constructor
    public CharacterData(String NAME, String CLASS, List<String> SUBCLASS, int LEVEL, int EXP, int EXP_REQUIRED_FOR_NEXT_LEVEL,
                         Stats STATS, Map<Integer, String> SLOTSKILL, int CURRENTHP, int CURRENTMP, int MAXHP, int MAXMP,
                         Map<String, Integer> ELEMENTS, Map<String, Integer> SKILLS, int KILL, int SOUL, Location location, String inventory) {
        this.NAME = NAME;
        this.CLASS = CLASS;
        this.SUBCLASS = SUBCLASS;
        this.LEVEL = LEVEL;
        this.EXP = EXP;
        this.EXP_REQUIRED_FOR_NEXT_LEVEL = EXP_REQUIRED_FOR_NEXT_LEVEL;
        this.STATS = STATS;
        this.SLOTSKILL = SLOTSKILL;
        this.CURRENTHP = CURRENTHP;
        this.CURRENTMP = CURRENTMP;
        this.MAXHP = MAXHP;
        this.MAXMP = MAXMP;
        this.ELEMENTS = ELEMENTS;
        this.SKILLS = SKILLS;
        this.KILL = KILL;
        this.SOUL = SOUL;
        this.location = SerializableLocation.fromLocation(location);
        this.inventoryBase64 = inventoryBase64; //
    }

    // Getters and setters
    public String getNAME() {
        return NAME;
    }

    public void setNAME(String NAME) {
        this.NAME = NAME;
    }

    public String getCLASS() {
        return CLASS;
    }

    public void setCLASS(String CLASS) {
        this.CLASS = CLASS;
    }

    public List<String> getSUBCLASS() {
        return SUBCLASS;
    }

    public void setSUBCLASS(List<String> SUBCLASS) {
        this.SUBCLASS = SUBCLASS;
    }

    public int getLEVEL() {
        return LEVEL;
    }

    public void setLEVEL(int LEVEL) {
        this.LEVEL = LEVEL;
    }

    public int getEXP() {
        return EXP;
    }

    public void setEXP(int EXP) {
        this.EXP = EXP;
    }

    public void addEXP(int amount) {
        if (amount <= 0) return;
        this.EXP += amount;
    }

    public int getEXP_REQUIRED_FOR_NEXT_LEVEL() {
        return EXP_REQUIRED_FOR_NEXT_LEVEL;
    }

    public void setEXP_REQUIRED_FOR_NEXT_LEVEL(int EXP_REQUIRED_FOR_NEXT_LEVEL) {
        this.EXP_REQUIRED_FOR_NEXT_LEVEL = EXP_REQUIRED_FOR_NEXT_LEVEL;
    }

    public Stats getSTATS() {
        return STATS;
    }

    public void setSTATS(Stats STATS) {
        nativeEquipmentBonus = null;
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

    public Map<String, Integer> getELEMENTS() {
        return ELEMENTS;
    }

    public void setELEMENTS(Map<String, Integer> ELEMENTS) {
        this.ELEMENTS = ELEMENTS;
    }

    public void setElementValue(String elementName, int value) {
        this.ELEMENTS.put(elementName, value);
    }
    // Phương thức để lấy giá trị của một yếu tố
    public int getElementValue(String elementName) {
        return this.ELEMENTS.getOrDefault(elementName, 0); // Trả về 0 nếu yếu tố không tồn tại
    }
    // Phương thức để xóa một yếu tố
    public void removeElement(String elementName) {
        this.ELEMENTS.remove(elementName);
    }

    public int getTotalElementalDamageBonus() {
        return getElementValue("FIRE") * 2
                + getElementValue("WILTED") * 2
                + getElementValue("POISON") * 2
                + getElementValue("ICE") * 2;
    }

    private Map<String,Integer> passiveBonusLedger;
    private int passiveValue(String name,int level){
        int l=Math.max(0,level);
        return switch(name){
            case "Cố Thủ","Kiếm Vũ Tinh Thông" -> new int[]{0,3,5,7,9,15}[Math.min(l,5)];
            case "Khí Thế Bùng Nổ" -> new int[]{0,2,4,7,11,18}[Math.min(l,5)];
            case "Tinh Hoa Pháp Thuật" -> Math.min(l,10)*2;
            default -> 0;
        };
    }
    public void updatePassive(String name,int previousLevel,int level){
        if(STATS==null)return;
        if(!java.util.Set.of("Cố Thủ","Kiếm Vũ Tinh Thông","Khí Thế Bùng Nổ","Tinh Hoa Pháp Thuật").contains(name))return;
        if(passiveBonusLedger==null)passiveBonusLedger=new java.util.HashMap<>();
        // Existing characters may contain historical bonuses. Adopt expected previous level without guessing excess.
        int old=passiveBonusLedger.getOrDefault(name,passiveValue(name,previousLevel));
        int value=passiveValue(name,level),delta=value-old;
        switch(name){
            case "Cố Thủ" -> STATS.setDEF(Math.max(0,STATS.getDEF()+delta));
            case "Kiếm Vũ Tinh Thông" -> STATS.setSTR(Math.max(0,STATS.getSTR()+delta));
            case "Khí Thế Bùng Nổ" -> STATS.setSPD(Math.max(0,STATS.getSPD()+delta));
            case "Tinh Hoa Pháp Thuật" -> STATS.setAP(Math.max(0,STATS.getAP()+delta));
        }
        passiveBonusLedger.put(name,value);
    }
    public void setSkillLevel(String skillName, int level) {
        int previous=getSkillLevel(skillName);
        this.SKILLS.put(skillName, level);
        updatePassive(skillName,previous,level);
    }
    public void clearPassiveBonuses(){
        for(String name:java.util.List.of("Cố Thủ","Kiếm Vũ Tinh Thông","Khí Thế Bùng Nổ","Tinh Hoa Pháp Thuật"))
            updatePassive(name,getSkillLevel(name),0);
    }

    public int getSkillLevel(String skillName) {
        // Kiểm tra xem kỹ năng có tồn tại trong map không
        if (SKILLS.containsKey(skillName)) {
            return SKILLS.get(skillName);
        }
        return 0;  // Nếu không tìm thấy kỹ năng, trả về cấp độ mặc định (0)
    }

    public Map<String, Integer> getSKILLS() {
        return SKILLS;
    }

    public void setSKILLS(Map<String, Integer> SKILLS) {
        this.SKILLS = SKILLS;
    }

    public boolean hasSkill(String skillName) {
        return this.SKILLS.containsKey(skillName);
    }

    public void clearSkills() {
        this.SLOTSKILL.clear();
    }

    public int getKILL() {
        return KILL;
    }

    public void setKILL(int KILL) {
        this.KILL = KILL;
    }

    public int getSOUL(){ return SOUL; }

    public void setSOUL(int SOUL) { this.SOUL = SOUL; }

    public Map<Integer, String> getSLOTSKILL() {
        return SLOTSKILL;
    }

    public void setSLOTSKILL(Map<Integer, String> SLOTSKILL) {
        this.SLOTSKILL = SLOTSKILL;
    }

    public void resetStats() {
        passiveBonusLedger=new java.util.HashMap<>();
        this.STATS.setHP(1);
        this.setCURRENTHP(10);
        this.STATS.setMP(1);
        this.setCURRENTMP(5);
        this.STATS.setSTR(1);
        this.STATS.setDEX(1);
        this.STATS.setAP(1);
        this.STATS.setSPD(1);
        this.STATS.setDEF(1);
        this.STATS.setXPBONUS(1);
        this.STATS.setATKSPD(1);
        this.getSTATS().settotalPoints(0);

    }

    public void resetElements() {
        if (this.ELEMENTS != null) {
            for (String key : this.ELEMENTS.keySet()) {
                this.ELEMENTS.put(key, 0);
            }
        }
    }

    // Phương thức mới để lấy EXP yêu cầu cho cấp độ tiếp theo
    public int getExpRequirementForLevel() {
        return PlayerData.getExpRequirementForLevel(this.LEVEL + 1);  // Trả về EXP yêu cầu cho cấp độ tiếp theo
    }

    public void consumeFoodToRestoreMP(int foodLevel, Player player, CharacterData data) {
        int mpRestoreAmount = 0;
        if (foodLevel >= 10 && foodLevel < 20) {
            mpRestoreAmount = 1;
        } else if (foodLevel >= 20) {
            mpRestoreAmount = 2;
        }

        // Lấy MP Regen từ stats và chuẩn hóa: mỗi 10 điểm regen = +1 MP/s
        int rawMpRegen = data.getSTATS().getMpRegen();
        int mpRegenBonus = (int)(rawMpRegen * 0.1); // chuẩn hóa lại

        mpRestoreAmount += mpRegenBonus;

        if (mpRestoreAmount > 0) {
            restoreMP(mpRestoreAmount, player, foodLevel);
        }
    }


    public void restoreMP(int mpRestoreAmount, Player player, int foodLevel) {
        int currentMP = getCURRENTMP();
        int maxMP = getMAXMP();

        // Nếu foodLevel dưới 10, trừ 1 MP
        if (foodLevel < 10) {
            if (currentMP > 0) {
                setCURRENTMP(currentMP - 1); // Giảm MP
                PlayerDataManager.showHologram(player, "mp", -1); // Hiện thông báo giảm MP
            }
            return; // Kết thúc hàm nếu foodLevel dưới 10
        }
        // Nếu foodLevel >= 10, thực hiện hồi phục MP
        if (currentMP < maxMP) {
            int newMP = currentMP + mpRestoreAmount;
            if (newMP > maxMP) {
                newMP = maxMP;
            }
            if (mpRestoreAmount > 0) {
                PlayerDataManager.showHologram(player, "mp", newMP-currentMP);
            }
            setCURRENTMP(newMP);
        }
    }

    public void autoRegenHP(Player player, CharacterData data) {
        int rawHpRegen = data.getSTATS().getHpRegen();

        if (rawHpRegen <= 1) {
            return;
        }

        int hpRegenBonus = (int)(rawHpRegen * 0.1);
        int currentHP = (int) player.getHealth();
        int maxHP = getMAXHP();


        if (currentHP < maxHP && hpRegenBonus > 0) {
            int newHP = Math.min(currentHP + hpRegenBonus, maxHP);
            player.setHealth(newHP);
            PlayerDataManager.showHologram(player, "buff", newHP-currentHP);
        }
    }


    // Getter và Setter cho Location
    public Location getLocation() {
        return location.toBukkitLocation();
    }

    public void setLocation(Location location) {
        this.location = SerializableLocation.fromLocation(location);
    }

    public String getInventoryBase64() {
        return inventoryBase64;
    }

    public void setInventoryBase64(String inventoryBase64) {
        this.inventoryBase64 = inventoryBase64;
    }
}
