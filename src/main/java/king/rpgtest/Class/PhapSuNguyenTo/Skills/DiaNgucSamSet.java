package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

public class DiaNgucSamSet extends Skill {

    public DiaNgucSamSet(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }

    @Override
    public void use(Player caster){
        // Triệu hồi 1 trận sấm set ở trong radius lấy caster làm trung tâm.
    }
}
