package king.rpgtest.Class.MucSu;

import king.rpgtest.Class.MucSu.Skills.MucSu1.*;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

public class MucSuSkills extends Skill {

    public MucSuSkills(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast);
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
            case "Hào Quang Hộ Mệnh":
                new HaoQuangHoMenh(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Thánh Quang Trị Liệu":
                new ThanhQuangTriLieu(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Ánh Sáng Phước Lành":
                new AnhSangPhuocLanh(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Thiên Phạt":
                new ThienPhat(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Lời Chúc Phúc Của Thần":
                new LoiChucPhucCuaThan(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Sóng Ánh Sáng":
                new SongAnhSang(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Ngọn Lửa Thần Thánh":
                new NgonLuaThanThanh(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Linh Hồn Bất Diệt":
                new LinhHonBatDiet(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Khúc Hát Ru Nữ Thần":
                new KhucHatRuNuThan(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Thánh Quang":
                new ThanhQuang(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            default:
                break;
        }
    }

}
