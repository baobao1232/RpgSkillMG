package king.rpgtest.Class.MucSu;

import king.rpgtest.Class.MucSu.Skills.MucSu1.*;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class MucSuSkills extends Skill {

    // Map ánh xạ tên kỹ năng với lớp kỹ năng tương ứng
    private static final Map<String, Class<? extends Skill>> skillMap = new HashMap<>();

    static {
        skillMap.put("Sóng Ánh Sáng", SongAnhSang.class);
        skillMap.put("Hào Quang Hộ Mệnh", HaoQuangHoMenh.class);
        skillMap.put("Thánh Quang Trị Liệu", ThanhQuangTriLieu.class);
        skillMap.put("Thiên Phạt", ThienPhat.class);
        skillMap.put("Ánh Sáng Phước Lành", AnhSangPhuocLanh.class);
        skillMap.put("Lời Chúc Phúc Của Thần", LoiChucPhucCuaThan.class);
        skillMap.put("Linh Hồn Bất Diệt", LinhHonBatDiet.class);
        skillMap.put("Khúc Hát Ru Nữ Thần", KhucHatRuNuThan.class);
        skillMap.put("Ngọn Lửa Thần Thánh", NgonLuaThanThanh.class);
        skillMap.put("Thánh Quang", ThanhQuang.class);
    }

    public MucSuSkills(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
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