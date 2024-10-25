package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

public class LietDiemXungKich extends Skill {

    public LietDiemXungKich(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }

    @Override
    public void use(Player caster){
        //Tạo 1 trận lữa dưới chận target, lấy target làm trung tâm hất tung tất cả LivingEntity luôn cả target trong radius của trận đó
    }
}
