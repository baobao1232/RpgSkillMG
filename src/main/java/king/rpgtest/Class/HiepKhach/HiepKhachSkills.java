package king.rpgtest.Class.HiepKhach;

import king.rpgtest.Class.HiepKhach.Skills.DamLiemChop;
import king.rpgtest.Class.HiepKhach.Skills.NganQuangLacNhan;
import king.rpgtest.Class.HiepKhach.Skills.XienLien;
import king.rpgtest.SkillSystem.Skill;

import org.bukkit.entity.Player;

public class HiepKhachSkills extends Skill {
    public HiepKhachSkills(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission);
    }

    private final int damage = getDamage();
    private final int levelreq = getLevelRequired();
    private final int cooldown = getCooldown();
    private final int mana = getMana();
    private final String getclass = getclassNAME();
    private final String name = getName();

    @Override
    public void use(Player player) {
        // Thực hiện logic cụ thể cho kỹ năng chiến binh ở đây
        switch (name) {
            case "Xiên Liên":
                new XienLien(name, levelreq, damage, cooldown, mana, getclass).use(player);
                break;
            case "Đâm Liên Chớp":
                new DamLiemChop(name,levelreq, damage, cooldown, mana, getclass).use(player);
                break;
            case "Ngân Quang Lạc Nhẫn":
                new NganQuangLacNhan(name,levelreq, damage, cooldown, mana, getclass).use(player);
                break;
            default:
                // Xử lý nếu tên kỹ năng không khớp với bất kỳ phương thức nào
                break;
        }
    }
}
