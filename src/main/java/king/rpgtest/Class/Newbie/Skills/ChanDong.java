package king.rpgtest.Class.Newbie.Skills;

import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Map;

public class ChanDong extends Skill {

    public ChanDong(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }

    private final int damage = super.getDamage();
    private final String name = super.getName();

    @Override
    public void use(Player caster) {
        long timecast = 5000;
        if (!canActiveSkill(caster)) {
            caster.sendMessage(ChatColor.RED + "Bạn không thể sử dụng kỹ năng lúc này.");
            return;
        }

        activateSkill(caster);

        new CastHandler(
                this,
                getCast(),
                caster,
                () -> ThucHienSkill(caster),
                () -> deactivateSkill(caster),
                timecast
        ).start();
    }

    private void ThucHienSkill(Player caster){

        Location playerLoc = caster.getLocation(); // Lấy vị trí người chơi
        Vector direction = playerLoc.getDirection(); // Hướng mà người chơi đang nhìn

        // Tính toán vị trí phía trước mặt player (2 block trước và 2 block ngang)
        Location targetLoc = playerLoc.add(direction.multiply(2)); // Vị trí cách 2 block trước mặt
        caster.swingMainHand();
        caster.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, targetLoc, 1); // Hiệu ứng nổ lớn

        // Lấy tất cả các thực thể sống (LivingEntity) trong phạm vi 2 block xung quanh vị trí đó
        List<LivingEntity> entities = caster.getWorld().getNearbyEntities(targetLoc, 2, 2, 2).stream()
                .filter(e -> e instanceof LivingEntity && !(e instanceof ArmorStand)) // Bỏ qua ArmorStand
                .map(e -> (LivingEntity) e)
                .toList();

        // Gây sát thương và hất văng các thực thể tìm được
        deactivateSkill(caster);
        for (LivingEntity entity : entities) {
            if (entity != caster) { // Đảm bảo không đánh chính mình
                if (entity instanceof Player && SkillManager.isTargetInParty(caster, entity)){
                    continue;
                }

                if (entity instanceof ArmorStand) {
                    continue;
                }

                DamageSystem.dealDamage(caster, entity, 0, true, false, 1.5);
                SkillManager.itemdisplaySkill(entity,null, Material.PAPER, 2726, 2731,1,0,0,0, 0);
                // Hướng vector hất văng: tính từ vị trí player đến vị trí thực thể, đẩy ngược ra
                Vector knockbackDirection = entity.getLocation().toVector().subtract(playerLoc.toVector()).normalize();
                knockbackDirection.multiply(1.5); // Tăng lực đẩy
                knockbackDirection.setY(0.5); // Thêm chiều cao để hất tung lên

                entity.setVelocity(knockbackDirection); // Áp dụng lực hất văng
            }
        }
    }
}
