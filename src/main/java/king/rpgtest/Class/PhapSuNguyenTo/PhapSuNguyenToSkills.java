package king.rpgtest.Class.PhapSuNguyenTo;

import king.rpgtest.Class.PhapSuNguyenTo.Skills.*;
import king.rpgtest.Class.PhapSuNguyenTo.Skills.BuffSkills.ChuyenTamToanPhan;
import king.rpgtest.Class.PhapSuNguyenTo.Skills.MuaSaoBang;
import king.rpgtest.Class.PhapSuNguyenTo.Skills.PassiveSkills.TinhHoaPhapThuat;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class PhapSuNguyenToSkills extends Skill {

    // Map ánh xạ tên kỹ năng với lớp kỹ năng tương ứng
    private static final Map<String, Class<? extends Skill>> skillMap = new HashMap<>();

    static {
        skillMap.put("Hoả Diễm Bạo Đạn", HoaDiemBaoDan.class);
        skillMap.put("Vòng Quang Điện", VongQuangDien.class);
        skillMap.put("Ám Dạ Phi Ảnh", AmDaPhiAnh.class);
        skillMap.put("Chuyên Tâm Toàn Phần", ChuyenTamToanPhan.class);
        skillMap.put("Dịch Chuyển", DichChuyen.class);
        skillMap.put("Mưa Sao Băng", MuaSaoBang.class);
        skillMap.put("Tinh Hoa Pháp Thuạt", TinhHoaPhapThuat.class);
        skillMap.put("Địa Ngục Sấm Sét", DiaNgucSamSet.class);
        skillMap.put("Không Độ Tuyệt Đối", KhongDoTuyetDoi.class);
        skillMap.put("Liệt Diễm Xung Kích", LietDiemXungKich.class);
    }

    public PhapSuNguyenToSkills(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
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
