package king.rpgtest.Class.PhapSuNguyenTo;

import king.rpgtest.Class.PhapSuNguyenTo.Skills.*;
import king.rpgtest.Class.PhapSuNguyenTo.Skills.BuffSkills.ChuyenTamToanPhan;
import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.effect.LamCham;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.concurrent.atomic.AtomicBoolean;

public class PhapSuNguyenToSkills extends Skill {

    public PhapSuNguyenToSkills(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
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
            case "Vòng Quang Điện":
                new VongQuangDien(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Hoả Diễm Bạo Đạn":
                new HoaDiemBaoDan(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Ám Dạ Phi Ảnh":
                new AmDaPhiAnh(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Chuyên Tâm Toàn Phần":
                new ChuyenTamToanPhan(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Dịch Chuyển":
                new DichChuyen(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Địa Ngục Sấm Sét":
                new DiaNgucSamSet(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Không Độ Tuyệt Đối":
                new KhongDoTuyetDoi(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            case "Liệt Diễm Xung Kích":
                new LietDiemXungKich(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel, modelId, cast).use(player);
                break;
            default:
                break;
        }
    }
}
