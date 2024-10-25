package king.rpgtest.Class.PhapSuNguyenTo.Skills.PassiveSkills;

import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

public class TinhHoaPhapThuat extends Skill {

    public TinhHoaPhapThuat(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }

    @Override
    public void use(Player caster){
        //Tăng mạnh AP của player
    }
}
