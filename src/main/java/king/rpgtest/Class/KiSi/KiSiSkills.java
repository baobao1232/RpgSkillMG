package king.rpgtest.Class.KiSi;

import king.rpgtest.Class.KiSi.Skills.*;
import king.rpgtest.Class.KiSi.Skills.BuffSkills.PhanCongBaoTap;
import king.rpgtest.Class.KiSi.Skills.BuffSkills.TinhNhuNuocDong;
import king.rpgtest.Class.KiSi.Skills.BuffSkills.TinhThanKiSi;
import king.rpgtest.Class.KiSi.Skills.PassiveSkills.CoThu;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

public class KiSiSkills extends Skill {
    public KiSiSkills(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast);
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
    private final String cast = getCast();
    @Override
    public void use(Player player) {
        switch (name) {
            case "Lạc Phượng Kích":
                new LacPhuongKich(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Thuẫn Kích":
                new ThuanKich(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Gầm Rú":
                new GamRu(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Khiêu Khích":
                new KhieuKhich(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Anh Dũng Bật Nhảy":
                new AnhDungBatNhay(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Thuẫn Phản":
                new ThuanPhan(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Cố Thủ":
                new CoThu(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Phản Công Bão Táp":
                new PhanCongBaoTap(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Tinh Thần Kị Sĩ":
                new TinhThanKiSi(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Tĩnh Như Nước Đọng":
                new TinhNhuNuocDong(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            default:
                break;
        }
    }
}
