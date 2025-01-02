package king.rpgtest.Class.BacThayPhaoSung;

import king.rpgtest.Class.BacThayPhaoSung.Skills.*;
import king.rpgtest.Class.BacThayPhaoSung.Skills.BuffSkills.KhongCheHoaLuc;
import king.rpgtest.Class.BacThayPhaoSung.Skills.PassiveSkills.KhiTheBungNo;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

public class BacThayPhaoSungSkills extends Skill {

    public BacThayPhaoSungSkills(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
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
    private final String cast = super.getCast();
    @Override
    public void use(Player player) {
        switch (name) {
            case "Bạt Kích":
                new BatKich(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Pháo Chống Tank":
                new PhaoChongTank(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Cơn Thịnh Nộ":
                new ConThinhNo(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Đạn Liên Hoàn":
                new DanLienHoan(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Nhiệt Cảm Phi Đạn":
                new NhietCamPhiDan(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Pháo Canon":
                new PhaoCanon(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Pháo Hoả Tiễn":
                new PhaoHoaTien(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Pháo Đóng Băng":
                new PhaoDongBang(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Pháo Trọng Lực":
                new PhaoTrongLuc(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Khống Chế Hoả Lực":
                new KhongCheHoaLuc(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Khí Thế Bùng Nổ":
                new KhiTheBungNo(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            default:
                break;
        }
    }
}
