package king.rpgtest.Class.TrieuHoiSu;

import king.rpgtest.Class.TrieuHoiSu.Skills.TrieuHoiSoi;
import king.rpgtest.Class.TrieuHoiSu.Skills.TrieuHoiGriffin;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class TrieuHoiSuSkills extends Skill {
    private static final Map<String, Class<? extends Skill>> skillMap = new HashMap<>();

    static {
        skillMap.put("Triệu Hồi Sói", TrieuHoiSoi.class);
        skillMap.put("Triệu Hồi Griffin", TrieuHoiGriffin.class);
        // Bạn có thể thêm các kỹ năng khác ở đây nếu có
    }

    public TrieuHoiSuSkills(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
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
