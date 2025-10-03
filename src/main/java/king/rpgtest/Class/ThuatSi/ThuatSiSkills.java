package king.rpgtest.Class.ThuatSi;

import king.rpgtest.Class.ThuatSi.Skills.*;
import king.rpgtest.Class.ThuatSi.Skills.BuffSkills.TamThucSieuViet;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class ThuatSiSkills extends Skill {

    // Map ánh xạ tên kỹ năng với lớp kỹ năng tương ứng
    private static final Map<String, Class<? extends Skill>> skillMap = new HashMap<>();

    static {
        skillMap.put("Bạo Liệt Hoả", BaoLietHoa.class);
        skillMap.put("Bóng Lửa", BongLua.class);
        skillMap.put("Tứ Tinh Quang Lao", TuTinhQuangLao.class);
        skillMap.put("Huyết Phệ", HuyetPhe.class);
        skillMap.put("Mũi Tên Nguyền Rủa", MuiTenNguyenRua.class);
        skillMap.put("Tâm Thức Siêu Việt", TamThucSieuViet.class);
        skillMap.put("Huyết Linh Thuật", HuyetLinhThuat.class);
        skillMap.put("Quỷ Ám", QuyAm.class);
        skillMap.put("U Hồn Đeo Bám", UHonDeoBam.class);
        skillMap.put("Cánh Cửa Tử Vong", CanhCuaTuvong.class);
    }

    public ThuatSiSkills(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast, prerequisites, sound);
    }

    @Override
    public void use(Player player) {
        // Kiểm tra tên kỹ năng có trong skillMap không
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
