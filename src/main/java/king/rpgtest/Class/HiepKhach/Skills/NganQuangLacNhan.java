package king.rpgtest.Class.HiepKhach.Skills;

import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.effect.SwordSlashEffect;
import org.bukkit.ChatColor;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import java.util.List;

public class NganQuangLacNhan extends Skill {

    public NganQuangLacNhan(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }
    private final int damage = super.getDamage();
    private final int levelreq = super.getLevelRequired();
    private final int cooldown = super.getCooldown();
    private final int mana = super.getMana();
    private final String getclass = super.getclassNAME();
    private final String name = super.getName();
    private final int level = super.getLevel();
    private final int maxlevel = super.getmaxLevel();

    @Override
    public void use(Player player){
        if (!player.isOnGround() && player.getVelocity().getY() > 0) {
            double range = 5.0;
            List<Entity> nearbyEntities = player.getNearbyEntities(range, range, range);
            double radius = 5.0;
            int particleCount = 100;
            Particle particleType = Particle.CRIT;

            SwordSlashEffect.createSwordSlashEffect(player, radius, particleCount, particleType);

            for (Entity entity : nearbyEntities) {
                if (entity instanceof LivingEntity && entity != player) {
                    ((LivingEntity) entity).damage(damage, player);
                }
            }

            if (nearbyEntities.isEmpty()) {
                player.sendMessage(ChatColor.YELLOW + "Không có mục tiêu nào trong phạm vi của kỹ năng này.");
            }
        } else {
            player.sendMessage(ChatColor.RED + "Bạn cần phải nhảy lên trước khi sử dụng kỹ năng này.");
            return;
        }
    }
}
