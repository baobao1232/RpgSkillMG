package king.rpgtest.Class.TrieuHoiSu;

import king.rpgtest.Class.PhapSuNguyenTo.Skills.VongQuangDien;
import king.rpgtest.Class.TrieuHoiSu.Skills.SummonSoi;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

public class TrieuHoiSuSkills extends Skill {
    public TrieuHoiSuSkills(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId);
    }

    private final int damage = super.getDamage();
    private final int levelreq = super.getLevelRequired();
    private final int cooldown = super.getCooldown();
    private final int mana = super.getMana();
    private final String getclass = super.getclassNAME();
    private final String name = super.getName();
    private final int level = super.getLevel();
    private final int maxlevel = super.getmaxLevel();
    private final int modelId = super.getmodelId();
    @Override
    public void use(Player player) {
        switch (name) {
            case "Triệu Hồi Sói":
                new SummonSoi(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId).use(player);
                break;
            default:
                break;
        }
    }
}
