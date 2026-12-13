package king.rpgtest.Class.ThuatSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Cast.CastManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import king.rpgtest.effect.VongTronBungRa;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.*;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Map;

public class BongLua extends Skill {

    public BongLua(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }


    private final String name = super.getName();
    private final int damage = super.getDamage();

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

    public void ThucHienSkill(Player caster){
        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        int levelSkill = playerData.getSkillLevel(name);
        var session=king.rpgtest.SkillSystem.ExecutionSession.capture(caster);

        double radius = (levelSkill == 1) ? 2 :
                (levelSkill == 2) ? 3:
                        (levelSkill == 3) ? 4:
                                (levelSkill == 4) ? 5:
                                        (levelSkill == 5) ? 6:
                                                (levelSkill == 6) ? 7:
                                                        (levelSkill == 7) ? 8 : 1;
        int scale = (levelSkill == 1) ? 2 : (levelSkill == 4 ) ? 4 : (levelSkill == 7) ? 6 : 1;
        int timedot = (levelSkill == 1) ? 2 : (levelSkill == 4) ? 4 : (levelSkill == 7) ? 6 : 1;
        int duration = timedot * 20; // Thời gian hiệu ứng (5 giây)

        // Thực hiện hiệu ứng kỹ năng
        SkillManager.itemdisplaySkill(caster, null, Material.PAPER,167801, 167806, scale, 90,0,0,0);
        Buff BongLuaDeBuff = new Buff(name, "None", 0, duration, Buff.BuffType.DEBUFF);

        for (Entity entity : caster.getWorld().getNearbyEntities(caster.getLocation(), radius, radius, radius)) {
            if (entity instanceof LivingEntity && entity != caster) { // Kiểm tra xem entity có phải là LivingEntity và không phải là caster
                if (entity instanceof ArmorStand) continue;
                if (entity.getType() == EntityType.ITEM_DISPLAY) continue;

                LivingEntity livingEntity = (LivingEntity) entity;

                if(SkillManager.isTargetInParty(caster, livingEntity)){
                    continue;
                }

                DamageSystem.dealDamage(caster, livingEntity, damage, true, false, 1.3);
                // Áp dụng hiệu ứng Slow
                BongLuaDeBuff.apply(livingEntity);
                livingEntity.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, duration, 3));

                // Áp dụng hiệu ứng Lửa Thiêu Đốt
                new BukkitRunnable() {
                    int burnTime = duration / 20; // Tổng số lần thiêu đốt
                    int count = 0;

                    @Override
                    public void run() {
                        if(!session.valid()||!livingEntity.isValid()){cancel();return;}
                        if (count >= burnTime || livingEntity.isDead()) {
                            if (livingEntity instanceof Player) {
                                BongLuaDeBuff.remove((Player) livingEntity); // Chỉ áp dụng cho Player
                            }
                            cancel();
                            return;
                        }
                        king.rpgtest.CombatSystem.AttributedEffects.burn(caster,livingEntity,timedot * 20); // Đốt lửa trong 1 giây
                        livingEntity.getWorld().spawnParticle(Particle.SMOKE, entity.getLocation(), 5, 0.2, 0.5, 0.2, 0.01);
                        count++;
                    }
                }.runTaskTimer(Main.getPlugin(), 0, 20); // Gọi mỗi giây
            }
        }
        deactivateSkill(caster); // Hủy kích hoạt kỹ năng khi hoàn tất
    }

}
