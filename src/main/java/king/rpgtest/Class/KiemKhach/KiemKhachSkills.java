package king.rpgtest.Class.KiemKhach;

import king.rpgtest.Class.KiemKhach.Skills.*;
import king.rpgtest.Class.KiemKhach.Skills.BuffSkills.KiemDinhThienHa;
import king.rpgtest.Class.KiemKhach.Skills.BuffSkills.LuuTinhThuc;
import king.rpgtest.Class.KiemKhach.Skills.LuoiKiemBaoTap;
import king.rpgtest.SkillSystem.Skill;

import org.bukkit.entity.Player;

public class KiemKhachSkills extends Skill {
    public KiemKhachSkills(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast);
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
            case "Xiên Liên":
                new XienLien(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Đâm Liên Chớp":
                new DamLiemChop(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Ngân Quang Lạc Nhẫn":
                new NganQuangLacNhan(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Rút Đao Trảm":
                new RutDaoTram(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Tam Đoạn Trảm":
                new TamDoanTram(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Kiếm Định Thiên Hạ":
                new KiemDinhThienHa(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Lưỡi Kiếm Bão Táp":
                new LuoiKiemBaoTap(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Hồi Phong Thức":
                new HoiPhongThuc(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Lưu Tinh Thức":
                new LuuTinhThuc(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            default:
                break;
        }
    }
}
