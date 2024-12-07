package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class DichChuyen extends Skill {

    public DichChuyen(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId);
    }

    @Override
    public void use(Player caster) {
        if (!canActiveSkill(caster)) {
            caster.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }
        activateSkill(caster);

        // Tính toán vị trí mới
        Location currentLocation = caster.getLocation();
        Location newLocation = currentLocation.add(currentLocation.getDirection().multiply(3)); // Di chuyển 3m về phía trước

        // Kiểm tra vị trí có hợp lệ không
        if (newLocation.getBlock().isEmpty() || newLocation.getBlock().isLiquid()) {
            // Kiểm tra khối bên dưới
            if (newLocation.getBlock().getRelative(0, -1, 0).getType().isSolid()) {
                caster.teleport(newLocation); // Dịch chuyển người chơi
                caster.sendMessage("Bạn đã dịch chuyển tới vị trí mới!");
            } else {
                caster.sendMessage("Không thể dịch chuyển tới vị trí đó!");
            }
        } else {
            caster.sendMessage("Không thể dịch chuyển tới vị trí đó!");
        }

        deactivateSkill(caster);
    }

}
