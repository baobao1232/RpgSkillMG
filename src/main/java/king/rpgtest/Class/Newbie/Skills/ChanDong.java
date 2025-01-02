package king.rpgtest.Class.Newbie.Skills;

import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.List;

public class ChanDong extends Skill {

    public ChanDong(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast);
    }

    @Override
    public void use(Player caster) {
        if (!canActiveSkill(caster)) {
            caster.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        activateSkill(caster);

        Location playerLoc = caster.getLocation(); // Lấy vị trí người chơi
        Vector direction = playerLoc.getDirection(); // Hướng mà người chơi đang nhìn

        // Tính toán vị trí phía trước mặt player (2 block trước và 2 block ngang)
        Location targetLoc = playerLoc.add(direction.multiply(2)); // Vị trí cách 2 block trước mặt
        caster.swingMainHand();
        caster.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, targetLoc, 3); // Hiệu ứng nổ lớn

        // Lấy tất cả các thực thể sống (LivingEntity) trong phạm vi 2 block xung quanh vị trí đó
        List<LivingEntity> entities = caster.getWorld().getNearbyEntities(targetLoc, 2, 2, 2).stream()
                .filter(e -> e instanceof LivingEntity) // Chỉ lấy các LivingEntity
                .map(e -> (LivingEntity) e)
                .toList();

        // Gây sát thương và hất văng các thực thể tìm được
        deactivateSkill(caster);
        for (LivingEntity entity : entities) {
            if (entity != caster) { // Đảm bảo không đánh chính mình
                entity.damage(5);

                // Hướng vector hất văng: tính từ vị trí player đến vị trí thực thể, đẩy ngược ra
                Vector knockbackDirection = entity.getLocation().toVector().subtract(playerLoc.toVector()).normalize();
                knockbackDirection.multiply(1.5); // Tăng lực đẩy
                knockbackDirection.setY(0.5); // Thêm chiều cao để hất tung lên

                entity.setVelocity(knockbackDirection); // Áp dụng lực hất văng
            }
        }
    }
}
