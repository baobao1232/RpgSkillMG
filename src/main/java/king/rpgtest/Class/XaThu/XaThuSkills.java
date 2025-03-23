package king.rpgtest.Class.XaThu;

import king.rpgtest.Class.XaThu.Skills.*;
import king.rpgtest.Class.XaThu.Skills.BuffSkills.KhongCheHoaLuc;
import king.rpgtest.Class.XaThu.Skills.PassiveSkills.KhiTheBungNo;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

public class XaThuSkills extends Skill {

    public XaThuSkills(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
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
            case "Liệt Hoả Tiễn":
                new LietHoaTien(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Loạn Kích Tiễn":
                new LoanKichTien(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Cơn Thịnh Nộ":
                new ConThinhNo(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Liên Hoàn Tiễn":
                new LienHoanTien(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Thiên Hoả Loạn Tiễn":
                new ThienHoaLoanTien(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Bộc Phá":
                new BocPha(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Viêm Tiễn Truy Tung":
                new ViemTienTruyTung(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Huyền Băng Tiễn":
                new HuyenBangTien(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Trọng Lực Tiẽn":
                new TrongLucTien(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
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
