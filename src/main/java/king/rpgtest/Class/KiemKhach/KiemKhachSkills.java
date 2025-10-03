package king.rpgtest.Class.KiemKhach;

import king.rpgtest.Class.KiemKhach.Skills.*;
import king.rpgtest.Class.KiemKhach.Skills.BuffSkills.KiemDinhThienHa;
import king.rpgtest.Class.KiemKhach.Skills.BuffSkills.LuuTinhThuc;
import king.rpgtest.Class.KiemKhach.Skills.LuoiKiemBaoTap;
import king.rpgtest.Class.KiemKhach.Skills.PassiveSkills.KiemVuTinhThong;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class KiemKhachSkills extends Skill {
    private static final Map<String, Class<? extends Skill>> skillMap = new HashMap<>();

    static {
        skillMap.put("Xiên Liên", XienLien.class);
        skillMap.put("Đâm Liên Chớp", DamLiemChop.class);
        skillMap.put("Hồi Phong Thức", HoiPhongThuc.class);
        skillMap.put("Kiếm Định Thiên Hạ", KiemDinhThienHa.class);
        skillMap.put("Ngân Quang Lạc Nhẫn", NganQuangLacNhan.class);
        skillMap.put("Lưu Tinh Thức", LuuTinhThuc.class);
        skillMap.put("Rút Đao Trảm", RutDaoTram.class);
        skillMap.put("Tam Đoạn Trảm", TamDoanTram.class);
        skillMap.put("Kiếm Vũ Tinh Thông", KiemVuTinhThong.class);
        skillMap.put("Lưỡi Kiếm Bão Táp", LuoiKiemBaoTap.class);

    }

    public KiemKhachSkills(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast, prerequisites, sound);
    }

    @Override
    public void use(Player player) {
        // Kiểm tra xem tên kỹ năng có trong map không
        Class<? extends Skill> skillClass = skillMap.get(getName());

        if (skillClass != null) {
            try {
                Skill skill = skillClass.getConstructor(String.class, int.class, int.class, int.class, int.class, String.class, int.class, int.class, int.class, String.class, Map.class, String.class)
                        .newInstance(getName(), getLevelRequired(), getDamage(), getCooldown(), getMana(), getclassNAME(), getLevel(), getmaxLevel(), getmodelId(), getCast(), getPrerequisites(), getSound());

                skill.use(player);  // Gọi phương thức use của kỹ năng
            } catch (Exception e) {
                e.printStackTrace(); // Xử lý lỗi nếu có vấn đề khi tạo đối tượng kỹ năng
            }
        }
    }
}
