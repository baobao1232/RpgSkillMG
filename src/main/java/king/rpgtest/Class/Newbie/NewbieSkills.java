package king.rpgtest.Class.Newbie;

import king.rpgtest.Class.Newbie.Skills.ChanDong;
import king.rpgtest.Class.Newbie.Skills.ThuatHoiMau;
import king.rpgtest.Class.Newbie.Skills.XungKich;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

public class NewbieSkills extends Skill {

    public NewbieSkills(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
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
            case "Chấn Động":
                new ChanDong(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel,modelId,cast).use(player);
                break;
            case "Xung Kích":
                new XungKich(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel,modelId,cast).use(player);
                break;
            case "Thuật Hồi Máu":
                new ThuatHoiMau(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel,modelId,cast).use(player);
                break;
            default:
                break;
        }
    }
}
