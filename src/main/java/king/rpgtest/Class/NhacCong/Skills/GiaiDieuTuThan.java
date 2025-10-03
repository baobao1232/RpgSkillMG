package king.rpgtest.Class.NhacCong.Skills;

import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.*;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.Map;

public class GiaiDieuTuThan extends Skill {

    public GiaiDieuTuThan(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }

    @Override
    public void use(Player caster) {
        long timecast = 3000; // thời gian niệm
        if (!canActiveSkill(caster)) {
            caster.sendMessage(ChatColor.RED + "Bạn không thể sử dụng kỹ năng lúc này.");
            return;
        }

        activateSkill(caster);

        new CastHandler(
                this,
                getCast(),
                caster,
                () -> thucHienSkill(caster),
                () -> deactivateSkill(caster),
                timecast
        ).start();
    }

    private void thucHienSkill(Player caster) {
        double radius = 5.0;
        double damage = getDamage();
        World world = caster.getWorld();
        Location center = caster.getLocation();

        // Tìm tất cả sinh vật trong vùng ảnh hưởng
        SkillManager.itemdisplaySkill(caster, null,Material.PAPER, 2494, 2499, 3,90,0,0,0);
        for (Entity entity : world.getNearbyEntities(center, radius, radius, radius)) {
            if (!(entity instanceof LivingEntity) || entity == caster || entity instanceof ArmorStand) continue;

            LivingEntity target = (LivingEntity) entity;

            // Gây sát thương
            DamageSystem.dealDamage(caster, target, 0, true, false, 1.3);

            // Knockback nhẹ
            Vector knockback = target.getLocation().toVector().subtract(caster.getLocation().toVector()).normalize().multiply(0.8).setY(0.4);
            target.setVelocity(knockback);

            // Particle nổ trên mục tiêu
            SkillManager.itemdisplaySkill(caster, target.getLocation().add(0, 1, 0), Material.PAPER, 2726, 2731, 1, 0, 0, 0, 0);
        }

        // Particle âm nhạc + explosion tại trung tâm
        Location loc = center.clone().add(0, 1.5, 0);
        for (int i = 0; i < 10; i++) {
            double xOffset = (Math.random() - 0.5) * 1.5;
            double zOffset = (Math.random() - 0.5) * 1.5;
            double yOffset = Math.random() * 0.3;
            float noteColor = (float) (Math.random()); // từ 0.0 đến 1.0

            world.spawnParticle(
                    Particle.NOTE,
                    loc.clone().add(xOffset, yOffset, zOffset),
                    0,
                    0, 0, 0,
                    noteColor
            );
        }

        world.playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1f, 1f);
        caster.sendMessage(ChatColor.GOLD + "🌪️ Bạn đã sử dụng Giai Điệu Phá Hủy!");
    }
}
