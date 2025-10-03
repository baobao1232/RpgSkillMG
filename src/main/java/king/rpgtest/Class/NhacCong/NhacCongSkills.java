package king.rpgtest.Class.NhacCong;

import king.rpgtest.Class.NhacCong.Skills.GiaiDieuTuThan;
import king.rpgtest.Class.NhacCong.Skills.SongXungKich;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class NhacCongSkills extends Skill{

    private static final Map<String, Class<? extends Skill>> skillMap = new HashMap<>();

    static {
        skillMap.put("Sóng Xung Kích", SongXungKich.class);
        skillMap.put("Giai Điệu Tử Thần", GiaiDieuTuThan.class);
    }

    public NhacCongSkills(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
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
