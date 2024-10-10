package king.rpgtest.Class.BacThayPhaoSung.Skills.BuffSkills;

import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

public class KhongCheHoaLuc extends Skill {

    //buff tang gi do cho player
    public KhongCheHoaLuc(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }

    private final int damage = super.getDamage();
    private final int levelreq = super.getLevelRequired();
    private final int cooldown = super.getCooldown();
    private final int mana = super.getMana();
    private final String getclass = super.getclassNAME();
    private final String name = super.getName();
    private final int level = super.getLevel();
    private final int maxlevel = super.getmaxLevel();

    @Override
    public void use(Player caster){

    }
}
