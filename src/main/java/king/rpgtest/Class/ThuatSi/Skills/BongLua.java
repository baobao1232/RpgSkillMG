package king.rpgtest.Class.ThuatSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.effect.VongTronBungRa;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class BongLua extends Skill {

    public BongLua(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId);
    }


    private final String name = super.getName();
    @Override
    public void use(Player caster) {
        if (!canActiveSkill(caster)) {
            return;
        }

        activateSkill(caster);
        double radius = 5.0; // Điều chỉnh bán kính theo ý muốn
        int duration = 5 * 20; // Thời gian hiệu ứng (5 giây)

        // Gọi hàm tạo vòng tròn

        PlayerDataManager.sendCountdownTitle(caster, 5);
        new BukkitRunnable(){
            @Override
            public void run() {
                if (PlayerDeathManager.isPlayerDead(caster.getUniqueId())) {
                    deactivateSkill(caster);
                    cancel(); // Hủy runnable nếu caster đã chết
                    return;
                }

                deactivateSkill(caster);
                caster.swingMainHand();
                VongTronBungRa.VongTronBungRa(caster, radius,0.5,150, 56, 44, 45, 0);
                Buff BongLuaDeBuff = new Buff(name, "None", 0, duration, Buff.BuffType.DEBUFF);


                for (Entity entity : caster.getWorld().getNearbyEntities(caster.getLocation(), radius, radius, radius)) {
                    if (entity instanceof LivingEntity && entity != caster) { // Kiểm tra xem entity có phải là LivingEntity và không phải là caster
                        LivingEntity livingEntity = (LivingEntity) entity;
                        // Hiệu ứng Slow
                        BongLuaDeBuff.apply(livingEntity);
                        livingEntity.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, duration, 3));

                        // Hiệu ứng Lửa Thiêu Đốt
                        new BukkitRunnable() {
                            int burnTime = duration / 20; // Tổng số lần thiêu đốt
                            int count = 0;

                            @Override
                            public void run() {
                                if (count >= burnTime || livingEntity.isDead()) {
                                    if (livingEntity instanceof Player) {
                                        BongLuaDeBuff.remove((Player) livingEntity); // Chỉ áp dụng cho Player
                                    }
                                    cancel();
                                    return;
                                }

                                livingEntity.setFireTicks(20); // Đốt lửa trong 1 giây
                                livingEntity.getWorld().spawnParticle(Particle.SMOKE_NORMAL, entity.getLocation(), 5, 0.2, 0.5, 0.2, 0.01);
                                count++;
                            }
                        }.runTaskTimer(Main.getPlugin(), 0, 20); // Gọi mỗi giây
                    }
                }
            }
        }.runTaskLater(Main.getPlugin(), 5 * 20L);

    }
}
