package king.rpgtest.Class.ThuatSi;

import king.rpgtest.Class.ThuatSi.Skills.*;
import king.rpgtest.Class.ThuatSi.Skills.BuffSkills.TamThucSieuViet;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

public class ThuatSiSkills extends Skill {

    public ThuatSiSkills(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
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
    private final String cast = super.getCast();
    @Override
    public void use(Player player) {
        switch (name) {
            case "Tâm Thức Siêu Việt":
                new TamThucSieuViet(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Bóng Lửa":
                new BongLua(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Làn Sóng Hắc Ám":
                new LanSongHacAm(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Tứ Tinh Lao Quang":
                new TuTinhQuangLao(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Mũi Tên Nguyền Rủa":
                new MuiTenNguyenRua(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Mũi Tên Rút Máu":
                new MuiTenRutMau(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Quỷ Ám":
                new QuyAm(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Thuật Hút Máu":
                new ThuatHutMau(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "U Hồn Đeo Bám":
                new UHonDeoBam(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Cánh Cửa Tử Vong":
                new CanhCuaTuvong(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            default:
                break;
        }
    }
}
