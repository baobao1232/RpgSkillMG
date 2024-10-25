package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

public class KhongDoTuyetDoi extends Skill {

    public KhongDoTuyetDoi(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }

    @Override
    public void use(Player caster){
        //bắn ra itemdisplay, trúng mục tiêu sẽ khiến mục tiêu bị đóng băng
    }
}
