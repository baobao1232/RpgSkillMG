package king.rpgtest.Class.MucSu.Skills.MucSu1;

import king.rpgtest.Class.MucSu.MucSuListener;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.Collection;

public class KhucHatRuNuThan extends Skill {

    public KhucHatRuNuThan(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast);
    }


    private final String name = super.getName();
    private BukkitTask lightCircleTask;
    private int timeactive;

    @Override
    public void use(Player caster) {
        if (!canActiveSkill(caster)) {
            caster.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        activateSkill(caster);
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(caster.getUniqueId());

        int skillLevel = playerData.getSkillLevel(name);
        switch(skillLevel){
            case 1: timeactive = 13; break;
            case 2: timeactive = 10; break;
            case 3: timeactive = 6; break;
            case 4: timeactive = 3; break;
            default: timeactive = 13; break;
        }
        PlayerDataManager.sendCountdownTitle(caster, timeactive);

        double radius;

        switch(skillLevel){
            case 1: radius = 4.0; break;
            case 2: radius = 4.5; break;
            case 3: radius = 5.0; break;
            case 4: radius = 6.0; break;
            default: radius = 4.0; break;
        }

        int timeNgu;

        switch (skillLevel){
            case 1: timeNgu = 1;break;
            case 2: timeNgu = 2;break;
            case 3: timeNgu = 3;break;
            case 4: timeNgu = 4;break;
            default: timeNgu = 1;break;
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                deactivateSkill(caster);

                Location center = caster.getLocation();
                Collection<Entity> nearEntities = caster.getWorld().getNearbyEntities(center, radius, radius, radius);
                createLightCircle(center, radius);

                for (Entity entity : nearEntities) {
                    if (!(entity instanceof LivingEntity) || entity == caster) {
                        continue;
                    }

                    if (entity instanceof Player && SkillManager.isTargetInParty(caster, (Player) entity)) {
                        continue;
                    }

                    SkillManager.applyNgu((LivingEntity) entity, timeNgu);
                }
            }
        }.runTaskLater(Main.getPlugin(), timeactive * 20L);

    }

    private void createLightCircle(Location center, double finalRadius) {
        if (lightCircleTask != null) {
            lightCircleTask.cancel(); // Hủy task ánh sáng nếu đã tồn tại
        }

        // Bán kính hiện tại
        final double initialRadius = 0.0;
        final double increment = 2; // Tốc độ tăng bán kính
        final int updateInterval = 5; // Khoảng thời gian giữa các lần cập nhật (tick)

        lightCircleTask = new BukkitRunnable() {
            private double currentRadius = initialRadius;

            @Override
            public void run() {
                // Xóa particles của vòng ánh sáng trước đó
                // Không có cách chính thức để xóa particles đã được sinh ra, bạn cần phải tạo các particles mới mỗi lần.

                // Tạo vòng ánh sáng mới với bán kính hiện tại
                int particlesPerCircle = 360 / 5; // Tăng độ phân giải vòng tròn
                for (int i = 0; i < particlesPerCircle; i++) {
                    double angle = (i * 360.0 / particlesPerCircle) * Math.PI / 180;
                    double x = currentRadius * Math.cos(angle);
                    double z = currentRadius * Math.sin(angle);
                    Location particleLocation = center.clone().add(x, 0, z);

                    particleLocation.getWorld().spawnParticle(Particle.REDSTONE, particleLocation, 1, new Particle.DustOptions(MucSuListener.mucSu_Color, 1f));
                }

                // Tăng bán kính cho lần cập nhật tiếp theo
                currentRadius += increment;

                // Nếu bán kính đã đạt đến kích thước cuối cùng, hủy task
                if (currentRadius >= finalRadius) {
                    cancel();
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, updateInterval); // Cập nhật mỗi `updateInterval` tick
    }
}
