package king.rpgtest.SkillSystem;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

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

    public Skill(String name, int levelRequired, int damage, int cooldown, int mana, String getclassNAME, int level, int maxlevel, int modelId, String cast) {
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
    protected boolean canActiveSkill(Player player){
        for(Skill skill : SkillManager.getSkillsList()){
            if(skill != this && SkillManager.isSkillActive(SkillManager.extractName(skill.getName()))){
                player.sendMessage("Một kỹ năng khác đang được kích hoạt. Vui lòng đợi.");
                return false;
            }
        }
        return true;
    }

    public String getCast(){
        return cast;
    }

    protected void activateSkill(Player player) {
        SkillManager.setSkillActive(this.getName(), true);
    }


    protected void deactivateSkill(Player player) {
        SkillManager.setSkillActive(this.getName(), false);
    }

    public abstract void use(Player player);
}