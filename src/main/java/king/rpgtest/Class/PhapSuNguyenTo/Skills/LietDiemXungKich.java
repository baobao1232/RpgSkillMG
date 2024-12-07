package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.stream.Collectors;

public class LietDiemXungKich extends Skill {
    private static final int RADIUS = 5; // Radius để hất tung
    private static final double RANGE = 15; // Khoảng cách nhìn vào mục tiêu

    public LietDiemXungKich(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId);
    }

    @Override
    public void use(Player caster) {
        LivingEntity target = SkillManager.LayTargetTrongTamNhin(caster, RANGE);

        if (target != null) {
            // Kích hoạt kỹ năng sau 3 giây
            new BukkitRunnable() {
                @Override
                public void run() {
                    // Lấy vị trí của mục tiêu
                    Location targetLocation = target.getLocation();

                    // Lấy danh sách các LivingEntity trong radius
                    List<LivingEntity> entitiesInRadius = target.getWorld().getEntitiesByClass(LivingEntity.class)
                            .stream()
                            .filter(entity -> entity.getLocation().distance(targetLocation) <= RADIUS)
                            .collect(Collectors.toList());

                    // Hất tung mục tiêu và tất cả LivingEntity trong radius
                    for (LivingEntity entity : entitiesInRadius) {
                        entity.setVelocity(entity.getLocation().getDirection().multiply(1.5).setY(1)); // Điều chỉnh lực hất tung
                    }

                    caster.sendMessage("Kỹ năng đã được kích hoạt, tất cả đã bị hất tung!"); // Thông báo cho người chơi
                }
            }.runTaskLater(Main.getPlugin(), 3 * 20); // Kích hoạt sau 3 giây (3 giây * 20 ticks)
        } else {
            caster.sendMessage("Không có mục tiêu nào trong tầm nhìn."); // Thông báo cho người chơi nếu không có mục tiêu
        }
    }
}
