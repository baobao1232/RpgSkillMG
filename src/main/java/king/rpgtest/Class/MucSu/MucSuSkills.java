package king.rpgtest.Class.MucSu;

import king.rpgtest.Class.MucSu.Skills.*;
import king.rpgtest.Class.PhapSuNguyenTo.Skills.AmDaPhiAnh;
import king.rpgtest.Class.PhapSuNguyenTo.Skills.BangSuongTuyetCau;
import king.rpgtest.Class.PhapSuNguyenTo.Skills.HoaDiemBaoDan;
import king.rpgtest.Class.PhapSuNguyenTo.Skills.VongQuangDien;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

public class MucSuSkills extends Skill {

    public MucSuSkills(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel);
    }

    private final int damage = super.getDamage();
    private final int levelreq = super.getLevelRequired();
    private final int cooldown = super.getCooldown();
    private final int mana = super.getMana();
    private final String getclass = super.getclassNAME();
    private final String name = super.getName();
    private final int level = super.getLevel();
    private final int maxlevel = super.getmaxLevel();

    @Override
    public void use(Player player) {
        switch (name) {
            case "Thuật Hồi Máu Mini":
                new ThuatHoiMauMini(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel).use(player);
                break;
            case "Thuật Trị Liệu Mini":
                new ThuatTriLieuMini(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel).use(player);
                break;
            case "Ánh Sáng Phước Lành":
                new AnhSangPhuocLanh(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel).use(player);
                break;
            case "Thánh Trừng":
                new ThanhTrung(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel).use(player);
                break;
            case "Lời Nguyện Cầu":
                new LoiNguyenCau(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel).use(player);
                break;
            case "Thánh Giá Trảm":
                new ThanhGiaTram(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel).use(player);
            default:
                break;
        }
    }

}
