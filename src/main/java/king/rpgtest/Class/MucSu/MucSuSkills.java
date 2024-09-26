package king.rpgtest.Class.MucSu;

import king.rpgtest.Class.MucSu.Skills.MucSu1.*;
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
            case "Hào Quang Hộ Mệnh":
                new HaoQuangHoMenh(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel).use(player);
                break;
            case "Thánh Quang Trị Liệu":
                new ThanhQuangTriLieu(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel).use(player);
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
            case "Sóng Ánh Sáng":
                new SongAnhSang(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel).use(player);
                break;
            case "Ngọn Lửa Thần Thánh":
                new NgonLuaThanThanh(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel).use(player);
                break;
            case "Linh Hồn Bất Diệt":
                new LinhHonBatDiet(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel).use(player);
                break;
            case "Ám Chú Thánh Giá":
                new AmChuThanhGia(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel).use(player);
                break;
            case "Ánh Sáng Thánh Giới":
                new AnhSangThanhGioi(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel).use(player);
                break;
            default:
                break;
        }
    }

}
