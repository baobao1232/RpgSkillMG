package king.rpgtest.Class.TrieuHoiSu;

import king.rpgtest.Class.PhapSuNguyenTo.Skills.VongQuangDien;
import king.rpgtest.Class.TrieuHoiSu.Skills.SummonSoi;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

public class TrieuHoiSuSkills extends Skill {
    public TrieuHoiSuSkills(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast);
    }

    private final int damage = getDamage();
    private final int levelreq = getLevelRequired();
    private final int cooldown = getCooldown();
    private final int mana = getMana();
    private final String getclass = getclassNAME();
    private final String name = getName();
    private final int level = getLevel();
    private final int maxlevel = getmaxLevel();
    private final int modelId = getmodelId();
    private final String cast = getCast();
    @Override
    public void use(Player player) {
        switch (name) {
            case "Triệu Hồi Sói":
                new SummonSoi(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            default:
                break;
        }
    }
}
