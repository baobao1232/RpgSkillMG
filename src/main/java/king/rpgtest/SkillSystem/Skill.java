package king.rpgtest.SkillSystem;

import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Map;

public abstract class Skill {

    private final String name;
    private final int levelRequired;
    private final int damage;
    private final int cooldown;
    private final int mana;
    private final String getclassNAME;
    private int level;
    private int maxlevel;
    private int modelId;
    private final String cast;
    private Map<String, Integer> prerequisites;
    private final String sound;

    public Skill(String name, int levelRequired, int damage, int cooldown, int mana, String getclassNAME,
                 int level, int maxlevel, int modelId, String cast,
                 Map<String, Integer> prerequisites, String sound) {
        this.name = name;
        this.levelRequired = levelRequired;
        this.damage = damage;
        this.cooldown = cooldown;
        this.mana = mana;
        this.getclassNAME = getclassNAME;
        this.level = level;
        this.maxlevel = maxlevel;
        this.modelId = modelId;
        this.cast = cast;
        this.prerequisites = prerequisites;
        this.sound = sound; // new
    }


    public String getclassNAME(){
        return getclassNAME;
    }

    public String getName() {
        return name;
    }

    public int getLevelRequired(){
        return levelRequired;
    }

    public int getDamage() {
        return damage;
    }

    public int getMana(){
        return mana;
    }

    public int getCooldown() {
        return cooldown;
    }

    public int getLevel() { return level; }

    public int getmaxLevel() { return maxlevel; }

    public int getmodelId() { return modelId; }

    public Map<String, Integer> getPrerequisites() {
        return prerequisites;
    }

    public void setPrerequisites(Map<String, Integer> prerequisites) {
        this.prerequisites = prerequisites;
    }

    protected boolean canActiveSkill(Player player){
        for(Skill skill : SkillManager.getSkillsList()){
            if(skill != this && SkillManager.isSkillActive(SkillManager.extractName(skill.getName()))){
                player.sendMessage("Một kỹ năng khác đang được kích hoạt. Vui lòng đợi.");
                return false;
            }
        }
        return true;
    }

    public void useForNPC(Player npcPlayer) {
        Bukkit.getLogger().info("🎯 === SKILL.useForNPC() CALLED ===");
        Bukkit.getLogger().info("🎯 Skill: " + this.getName());
        Bukkit.getLogger().info("🎯 NPC Player: " + npcPlayer.getName());

        try {
            // Thử gọi ThucHienSkill bằng reflection
            java.lang.reflect.Method thucHienMethod = this.getClass().getDeclaredMethod("ThucHienSkill", Player.class);
            thucHienMethod.setAccessible(true);
            thucHienMethod.invoke(this, npcPlayer);
            Bukkit.getLogger().info("🎯 ✅ ThucHienSkill completed");
        } catch (NoSuchMethodException e) {
            Bukkit.getLogger().warning("🎯 ❌ ThucHienSkill method not found, trying use()...");
            // Nếu không có ThucHienSkill, gọi use() và bắt lỗi
            try {
                this.use(npcPlayer);
            } catch (Exception ex) {
                Bukkit.getLogger().warning("🎯 ❌ use() also failed: " + ex.getMessage());
            }
        } catch (Exception e) {
            Bukkit.getLogger().warning("🎯 ❌ ThucHienSkill failed: " + e.getMessage());
            // Thử gọi use() nếu ThucHienSkill thất bại
            try {
                this.use(npcPlayer);
            } catch (Exception ex) {
                Bukkit.getLogger().warning("🎯 ❌ use() also failed: " + ex.getMessage());
            }
        }
    }

    public String getCast(){
        return cast;
    }

    protected void activateSkill(Player player) {
        SkillManager.setSkillActive(this.getName(), true);
    }


    public void deactivateSkill(Player player) {
        SkillManager.setSkillActive(this.getName(), false);
    }

    public String getSound() {
        return sound;
    }

    public void playSound(Player player, Location loc) {
        String soundName = getSound();
        if (soundName == null || soundName.isEmpty()) {
            soundName = "ENTITY_EXPERIENCE_ORB_PICKUP"; // sound mặc định
        }

        try {
            player.getWorld().playSound(
                    loc,
                    org.bukkit.Sound.valueOf(soundName),
                    1.0f,
                    1.0f
            );
        } catch (IllegalArgumentException e) {
            Bukkit.getLogger().warning("[SkillSystem] Invalid sound for skill: "
                    + getName() + " -> " + soundName);
        }
    }

    public abstract void use(Player player);
}