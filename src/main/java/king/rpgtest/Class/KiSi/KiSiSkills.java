package king.rpgtest.Class.KiSi;

import king.rpgtest.Class.KiSi.Skills.*;
import king.rpgtest.Class.KiSi.Skills.BuffSkills.PhanCongBaoTap;
import king.rpgtest.Class.KiSi.Skills.BuffSkills.TinhNhuNuocDong;
import king.rpgtest.Class.KiSi.Skills.BuffSkills.TinhThanKiSi;
import king.rpgtest.Class.KiSi.Skills.PassiveSkills.CoThu;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class KiSiSkills extends Skill {
    // Map ánh xạ tên kỹ năng với lớp tương ứng
    private static final Map<String, Class<? extends Skill>> skillMap = new HashMap<>();

    static {
        skillMap.put("Lạc Phượng Kích", LacPhuongKich.class);
        skillMap.put("Thuẫn Kích", ThuanKich.class);
        skillMap.put("Gầm Rú", GamRu.class);
        skillMap.put("Khiêu Khích", KhieuKhich.class);
        skillMap.put("Anh Dũng Bật Nhảy", AnhDungBatNhay.class);
        skillMap.put("Thuẫn Phản", ThuanPhan.class);
        skillMap.put("Cố Thủ", CoThu.class);
        skillMap.put("Phản Công Bão Táp", PhanCongBaoTap.class);
        skillMap.put("Tinh Thần Kị Sĩ", TinhThanKiSi.class);
        skillMap.put("Tĩnh Như Nước Đọng", TinhNhuNuocDong.class);
    }

    public KiSiSkills(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast, prerequisites, sound);
    }

    @Override
    public void use(Player player) {
        // Kiểm tra tên kỹ năng có trong map không
        Class<? extends Skill> skillClass = skillMap.get(getName());

        if (skillClass != null) {
            try {
                // Tạo đối tượng kỹ năng thông qua reflection và truyền các tham số
                Skill skill = skillClass.getConstructor(String.class, int.class, int.class, int.class, int.class, String.class, int.class, int.class, int.class, String.class, Map.class, String.class)
                        .newInstance(getName(), getLevelRequired(), getDamage(), getCooldown(), getMana(), getclassNAME(), getLevel(), getmaxLevel(), getmodelId(), getCast(), getPrerequisites(), getSound());

                // Sử dụng kỹ năng
                skill.use(player);
            } catch (Exception e) {
                e.printStackTrace(); // Xử lý lỗi nếu có vấn đề khi tạo đối tượng kỹ năng
            }
        }
    }
}
