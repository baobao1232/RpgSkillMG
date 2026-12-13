package king.rpgtest.NPCSystem;

import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.Stats;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;

import java.util.*;

public class NPCSkillUser {
    private final LivingEntity npc;
    private final String className;
    private final String npcName;
    private int mana;
    private int maxMana;
    private int health;
    private int maxHealth;
    private final CharacterData npcData;
    private final int level;
    private long lastCombatTime = 0;
    private static final long COMBAT_TIMEOUT = 10000; // 10 seconds

    public NPCSkillUser(LivingEntity npc, String className, String npcName, int level) {
        this.npc = npc;
        this.className = className;
        this.npcName = npcName;
        this.level = level;
        this.maxMana = calculateMaxMana(level);
        this.mana = maxMana;
        this.maxHealth = calculateMaxHealth(level);
        this.health = maxHealth;
        this.npcData = createNPCData(level);

        // Set health for NPC entity
        npc.setMaxHealth(maxHealth);
        npc.setHealth(health);
    }

    private int calculateMaxMana(int level) {
        return 100 + (level * 20);
    }

    private int calculateMaxHealth(int level) {
        return Math.min(1024,100 + (level * 10));
    }

    private CharacterData createNPCData(int level) {
        // Tạo stats cho NPC với đầy đủ tham số
        Stats stats = createNPCStats(level);

        // Tạo các map cần thiết
        Map<Integer, String> slotSkill = new HashMap<>();
        Map<String, Integer> elements = new HashMap<>();
        Map<String, Integer> skills = new HashMap<>();

        // Khởi tạo elements
        elements.put("FIRE", 0);
        elements.put("WILTED", 0);
        elements.put("POISON", 0);
        elements.put("ICE", 0);

        // Tạo CharacterData với đầy đủ tham số
        CharacterData data = new CharacterData(
                npcName,                    // NAME
                className,                  // CLASS
                new ArrayList<>(),          // SUBCLASS (empty list)
                level,                      // LEVEL
                0,                          // EXP
                calculateNextLevelExp(level), // EXP_REQUIRED_FOR_NEXT_LEVEL
                stats,                      // STATS
                slotSkill,                  // SLOTSKILL
                health,                     // CURRENTHP
                mana,                       // CURRENTMP
                maxHealth,                  // MAXHP
                maxMana,                    // MAXMP
                elements,                   // ELEMENTS
                skills,                     // SKILLS
                0,                          // KILL
                0,                          // SOUL
                npc.getLocation(),          // location
                ""                          // inventory (empty)
        );

        return data;
    }

    private Stats createNPCStats(int level) {
        // Tính toán stats dựa trên level và class
        int baseHP = 100 + (level * 10);
        int baseMP = 100 + (level * 5);
        int baseSTR = 10 + level;
        int baseDEX = 10 + level;
        int baseAP = 10 + level;
        int baseSPD = 100;
        int baseDEF = 5 + (level / 2);
        int xpBonus = 0;
        int atkSpd = 100;
        int baseID = 10 + level;
        int baseBA = 10 + level;
        double cdr = Math.min(level * 0.01, 0.4);
        int eva = 5 + (level / 3);
        int hpRegen = 1 + (level / 10);
        int mpRegen = 2 + (level / 5);
        int totalPoints = 0;
        int skillPoints = 0;

        // Điều chỉnh stats theo class
        switch (className.toUpperCase()) {
            case "KIEMKHACH":
                baseSTR += level * 2;
                baseDEX += level;
                break;
            case "MUCSU":
                baseAP += level * 2;
                baseMP += level * 3;
                break;
            case "PHAPSUNGUYENTO":
                baseAP += level * 3;
                baseMP += level * 4;
                break;
            case "THUATSI":
                baseAP += level * 2;
                baseID += level;
                break;
            case "XATHU":
                baseDEX += level * 2;
                baseSTR += level;
                break;
            case "TRIEUHOISU":
                baseAP += level;
                baseBA += level * 2;
                break;
            case "KISI":
                baseSTR += level;
                baseDEF += level;
                break;
            case "NHACCONG":
                baseBA += level * 2;
                baseAP += level;
                break;
            case "NEWBIE":
                // Balanced stats for newbie
                baseSTR += level;
                baseDEX += level;
                baseAP += level;
                break;
        }

        // Tạo Stats object với đầy đủ tham số
        return new Stats(
                baseHP,         // HP
                baseMP,         // MP
                baseSTR,        // STR
                baseDEX,        // DEX
                baseAP,         // AP
                baseSPD,        // SPD
                baseDEF,        // DEF
                xpBonus,        // XPBONUS
                atkSpd,         // ATKSPD
                baseID,         // ID
                baseBA,         // BA
                cdr,            // CDR
                eva,            // EVA
                hpRegen,        // hpRegen
                mpRegen,        // mpRegen
                totalPoints,    // totalPoints
                skillPoints     // skillPoints
        );
    }

    private int calculateNextLevelExp(int level) {
        return level * 100 + 1000;
    }

    public boolean canUseSkill(Skill skill) {
        return mana >= skill.getMana() && !isSkillLocked() && !npc.isDead();
    }

    public int getMana() {
        return npcData.getCURRENTMP();
    }

    public void setMana(int mana) {
        this.mana = Math.min(mana, maxMana);
        npcData.setCURRENTMP(this.mana);
    }

    public void reduceMana(int amount) {
        this.mana = Math.max(0, getMana() - amount);
        npcData.setCURRENTMP(this.mana);
    }

    public int getHealth() {
        return (int)Math.ceil(npc.getHealth());
    }

    public void setHealth(int health) {
        this.health = Math.min(health, maxHealth);
        npcData.setCURRENTHP(this.health);

        // FIX: CẬP NHẬT ENTITY HEALTH
        if (npc.isValid() && !npc.isDead()) {
            double healthPercent = (double) this.health / this.maxHealth;
            double entityHealth = healthPercent * npc.getMaxHealth();
            npc.setHealth(Math.max(0.5, entityHealth));
        }
    }

    public void damage(int amount) {
        this.health = Math.max(0, getHealth() - amount);
        npcData.setCURRENTHP(this.health);

        // FIX: CẬP NHẬT HEALTH CHO ENTITY ĐÚNG CÁCH
        if (npc.isValid() && !npc.isDead()) {
            // TÍNH PHẦN TRĂM HEALTH VÀ ÁNH XẠ SANG MINECRAFT HEALTH (20 MAX)
            double healthPercent = (double) this.health / this.maxHealth;
            double entityHealth = healthPercent * npc.getMaxHealth();
            npc.setHealth(Math.max(0.5, entityHealth)); // GIỮ TỐI THIỂU 0.5 ĐỂ KHÔNG CHẾT NGAY
        }
    }

    public Location getLocation() {
        return npc.getLocation();
    }

    public World getWorld() {
        return npc.getWorld();
    }

    public LivingEntity getEntity() {
        return npc;
    }

    public String getName() {
        return npcName;
    }

    public String getClassName() {
        return className;
    }

    public CharacterData getCharacterData() {
        return npcData;
    }

    public int getLevel() {
        return level;
    }

    public int getSkillLevel(String skillName) {
        // SỬA: skills map có thể null
        Map<String, Integer> skills = npcData.getSKILLS();
        if (skills == null) return 0;

        Integer level = skills.get(skillName);
        return level != null ? level : 0;
    }

    public void setSkillLevel(String skillName, int level) {
        npcData.getSKILLS().put(skillName, level);
    }

    public boolean hasSkill(String skillName) {
        Map<String, Integer> skills = npcData.getSKILLS();
        if (skills == null) return false;
        return skills.containsKey(skillName) && skills.get(skillName) > 0;
    }

    private boolean isSkillLocked() {
        return false;
    }

    public void regenerateMana() {
        mana=npcData.getCURRENTMP();
        if (mana < maxMana) {
            int before=mana;
            mana = Math.min(maxMana, mana + Math.max(1, maxMana / 200));
            npcData.setCURRENTMP(mana);
            if(npc instanceof org.bukkit.entity.Player p&&CompanionAI.isBot(p)&&mana>before)king.rpgtest.effect.CombatHolograms.show(p,p,"mana",mana-before,null);
        }
    }

    public void regenerateHealth() {
        health=(int)Math.ceil(npc.getHealth());
        if (health < maxHealth) {
            health = Math.min(maxHealth, health + Math.max(1,maxHealth / 200));
            npcData.setCURRENTHP(health);
            npc.setHealth(health);
        }
    }

    public boolean isAlive() {
        return npc.isValid()&&!npc.isDead()&&npc.getHealth()>0;
    }

    // Combat state methods
    public void setInCombat() {
        this.lastCombatTime = System.currentTimeMillis();
    }

    public boolean isInCombat() {
        return (System.currentTimeMillis() - lastCombatTime) < COMBAT_TIMEOUT;
    }

    public long getLastCombatTime() {
        return lastCombatTime;
    }

    // Method để lấy stat values trực tiếp
    public int getSTR() {
        return npcData.getSTATS().getSTR();
    }

    public int getDEX() {
        return npcData.getSTATS().getDEX();
    }

    public int getAP() {
        return npcData.getSTATS().getAP();
    }

    public int getID() {
        return npcData.getSTATS().getID();
    }

    public int getBA() {
        return npcData.getSTATS().getBA();
    }

    public double getCDR() {
        return npcData.getSTATS().getCDR();
    }


}