package king.rpgtest.Class.Newbie.Skills;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.List;

public class XungKich extends Skill {

    public XungKich(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast);
    }

    @Override
    public void use(Player caster) {
        // Kiểm tra xem player có mục tiêu không
        LivingEntity target = SkillManager.LayTargetTrongTamNhin(caster, 10); // Lấy LivingEntity mà player đang nhìn trong khoảng cách 10m

        if (target != null) {
            // Tính toán vector di chuyển theo hướng mục tiêu
            Location casterLocation = caster.getLocation();
            Location targetLocation = target.getLocation();
            Vector direction = targetLocation.toVector().subtract(casterLocation.toVector()).normalize();

            // Lướt theo hướng mục tiêu
            caster.setVelocity(direction.multiply(1.7)); // Đẩy player với tốc độ lướt (có thể điều chỉnh)

            // Sử dụng BukkitRunnable để liên tục kiểm tra khoảng cách và dừng khi gần tới mục tiêu
            new BukkitRunnable() {
                @Override
                public void run() {
                    double distance = caster.getLocation().distance(targetLocation);

                    // Kiểm tra nếu player gần target dưới 1 block thì dừng lại
                    if (distance < 1) {
                        caster.setVelocity(new Vector(0, 0, 0)); // Dừng lại
                        caster.swingMainHand();
                        // Gây sát thương cho mục tiêu
                        target.damage(5); // Gây sát thương cho mục tiêu

                        // Thông báo cho player
                        caster.sendMessage("Bạn đã lướt tới và tấn công " + target.getName());

                        // Hủy tác vụ kiểm tra
                        cancel();
                    }
                }
            }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Kiểm tra mỗi tick (20 lần 1 giây)
        } else {
            caster.sendMessage("Không có mục tiêu nào trong tầm nhìn.");
        }
    }
}
