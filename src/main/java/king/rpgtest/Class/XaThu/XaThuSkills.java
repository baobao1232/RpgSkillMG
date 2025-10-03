package king.rpgtest.Class.XaThu;

import king.rpgtest.Class.XaThu.Skills.*;
import king.rpgtest.Class.XaThu.Skills.BuffSkills.KhongCheHoaLuc;
import king.rpgtest.Class.XaThu.Skills.PassiveSkills.KhiTheBungNo;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class XaThuSkills extends Skill {

    // Map ánh xạ tên kỹ năng với lớp kỹ năng tương ứng
    private static final Map<String, Class<? extends Skill>> skillMap = new HashMap<>();

    static {
        skillMap.put("Phẫn Hoả Tiễn", PhanHoaTien.class);
        skillMap.put("Loạn Kích Tiễn", LoanKichTien.class);
        skillMap.put("Cơn Thịnh Nộ", ConThinhNo.class);
        skillMap.put("Liên Hoàn Tiễn", LienHoanTien.class);
        skillMap.put("Khống Chế Hoả Lực", KhongCheHoaLuc.class);
        skillMap.put("Bộc Phá", BocPha.class);
        skillMap.put("Khí Thế Bùng Nổ", KhiTheBungNo.class);
        skillMap.put("Xuyên Vân Tiễn", XuyenVanTien.class);
        skillMap.put("Viêm Tiễn Truy Tung", ViemTienTruyTung.class);
        skillMap.put("Trọng Lực Tiẽn", TrongLucTien.class);
        skillMap.put("Thiên Hoả Loạn Tiễn", ThienHoaLoanTien.class);
    }

    public XaThuSkills(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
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
