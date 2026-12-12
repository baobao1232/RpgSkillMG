package king.rpgtest.Class.NhacCong.Skills;

import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.*;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.RayTraceResult;

import java.util.Map;

public class SongXungKich extends Skill {

    public SongXungKich(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }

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

    public void ThucHienSkill(Player player){
        int maxDistance = 10; // tầm bắn
        double damage = getDamage(); // từ hệ thống skill
        World world = player.getWorld();

        RayTraceResult result = player.getWorld().rayTraceEntities(
                player.getEyeLocation(),
                player.getLocation().getDirection(),
                maxDistance,
                0.5,
                entity -> entity instanceof LivingEntity
                        && !(entity instanceof ArmorStand)
                        && entity != player
        );


        // Particle hiệu ứng đường đi
        for (int i = 1; i <= maxDistance; i++) {
            Location point = player.getEyeLocation().clone().add(player.getLocation().getDirection().multiply(i));
            world.spawnParticle(Particle.SONIC_BOOM, point, 1, 0, 0, 0, 0);
        }

        if (result != null && result.getHitEntity() instanceof LivingEntity) {
            LivingEntity target = (LivingEntity) result.getHitEntity();

            DamageSystem.dealDamage(player, target, 0, true, false, 1.5);
            target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 40, 0)); // Slowness 2s


            target.getWorld().spawnParticle(Particle.NOTE, target.getLocation().add(0, 2.2, 0), 8, 0.5, 0.3, 0.5, 1);
            target.getWorld().spawnParticle(Particle.CRIT, target.getLocation().add(0,1,0), 10, 0.3, 0.3, 0.3, 0.2);
            target.getWorld().playSound(target.getLocation(), Sound.ENTITY_ENDER_DRAGON_HURT, 1f, 1.2f);
        } else {
            player.sendMessage(ChatColor.GRAY + "💨 Sóng âm không trúng mục tiêu nào.");
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ARROW_SHOOT, 1f, 1.8f);
        }
    }

}
