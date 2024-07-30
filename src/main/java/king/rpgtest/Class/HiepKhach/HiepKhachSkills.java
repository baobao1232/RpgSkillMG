package king.rpgtest.Class.HiepKhach;

import king.rpgtest.Class.HiepKhach.Skills.DamLiemChop;
import king.rpgtest.Class.HiepKhach.Skills.NganQuangLacNhan;
import king.rpgtest.Class.HiepKhach.Skills.XienLien;
import king.rpgtest.SkillSystem.Skill;

import org.bukkit.entity.Player;

public class HiepKhachSkills extends Skill {
    public HiepKhachSkills(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }

    private final int damage = getDamage();
    private final int levelreq = getLevelRequired();
    private final int cooldown = getCooldown();
    private final int mana = getMana();
    private final String getclass = getclassNAME();
    private final String name = getName();
    private final int level = getLevel();
    private final int maxlevel = getmaxLevel();

    @Override
    public void use(Player player) {
        switch (name) {
            case "Xiên Liên":
                new XienLien(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel).use(player);
                break;
            case "Đâm Liên Chớp":
                new DamLiemChop(name,levelreq, damage, cooldown, mana, getclass, level, maxlevel).use(player);
                break;
            case "Ngân Quang Lạc Nhẫn":
                new NganQuangLacNhan(name,levelreq, damage, cooldown, mana, getclass, level, maxlevel).use(player);
                break;
            default:
                break;
        }
    }
}
