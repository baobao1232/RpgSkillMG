// Trong file Skill.java
package king.rpgtest;

import org.bukkit.entity.Player;

public abstract class Skill {

    private final String name;
    private final int damage;
    private final int cooldown;

    public Skill(String name, int damage, int cooldown) {
        this.name = name;
        this.damage = damage;
        this.cooldown = cooldown;
    }

    public String getName() {
        return name;
    }

    public int getDamage() {
        return damage;
    }

    public int getCooldown() {
        return cooldown;
    }

    public abstract void use(Player player);
}
