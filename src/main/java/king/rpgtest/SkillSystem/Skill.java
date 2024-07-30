package king.rpgtest.SkillSystem;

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


    public Skill(String name, int levelRequired, int damage, int cooldown, int mana, String getclassNAME, int level, int maxlevel) {
        this.name = name;
        this.levelRequired = levelRequired;
        this.damage = damage;
        this.cooldown = cooldown;
        this.mana = mana;
        this.getclassNAME = getclassNAME;
        this.level = level;
        this.maxlevel = maxlevel;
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

    public abstract void use(Player player);
}