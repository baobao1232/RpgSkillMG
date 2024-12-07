package king.rpgtest.Class.PhapSuNguyenTo.Skills.PassiveSkills;

import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

public class DiChuyenNgamPhep extends Skill {

    public DiChuyenNgamPhep(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId);
    }

    @Override
    public void use(Player caster){
        //Khi học skill sẽ có thể di chuyển bình thường trong trạng thái cast skill.
    }
}
