package king.rpgtest.Class.Newbie;

import king.rpgtest.Class.Newbie.Skills.ChanDong;
import king.rpgtest.Class.Newbie.Skills.ThuatHoiMau;
import king.rpgtest.Class.Newbie.Skills.XungKich;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

public class NewbieSkills extends Skill {

    public NewbieSkills(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId);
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
            case "Chấn Động":
                new ChanDong(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel,modelId).use(player);
                break;
            case "Xung Kích":
                new XungKich(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel,modelId).use(player);
                break;
            case "Thuật Hồi Máu":
                new ThuatHoiMau(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel,modelId).use(player);
                break;
            default:
                break;
        }
    }
}
