package king.rpgtest.Class.MucSu.Skills.MucSu1;

import king.rpgtest.Class.MucSu.MucSuListener;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.Collection;
import java.util.List;

public class AmChuThanhGia extends Skill {

    public AmChuThanhGia(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel);
    }

    private final int damage = super.getDamage();
    private final int levelreq = super.getLevelRequired();
    private final int cooldown = super.getCooldown();
    private final int mana = super.getMana();
    private final String getclass = super.getclassNAME();
    private final String name = super.getName();
    private final int level = super.getLevel();
    private final int maxlevel = super.getmaxLevel();

    private BukkitTask lightCircleTask;
    private int timeactive = 2 * 20;

    @Override
    public void use(Player caster) {
        if (!canActiveSkill(caster)) {
            caster.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        activateSkill(caster);

        PotionEffect slowness = new PotionEffect(PotionEffectType.SLOW, timeactive, 5); // 1 = mức độ chậm
        caster.addPotionEffect(slowness);
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(caster.getUniqueId());

        Integer skillLevel = playerData.getSkillLevel(name);
        double radius;

        if (skillLevel == 1 || skillLevel == 2) {
            radius = 4.0;
        } else if (skillLevel >= 3) {
            radius = 4.0 + (skillLevel - 2) * 1.5;
        } else {
            radius = 0;
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                deactivateSkill(caster);


                Location center = caster.getLocation();
                Collection<Entity> nearEntity = caster.getWorld().getNearbyEntities(center, radius, radius, radius);
                createLightCircle(center, radius);

                for (Entity entity : nearEntity){
                    if (entity instanceof Player){
                        Player nearPlayer = (Player) entity;
                        if(nearPlayer != caster){
                            nearPlayer.addPotionEffect(new PotionEffect(PotionEffectType.CONFUSION, 200, 1)); // 200 ticks (10 giây), cấp độ 1
                            nearPlayer.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 200, 1)); // 200 ticks (10 giây), cấp độ 1
                            nearPlayer.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 200, 1));
                            nearPlayer.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 200, 0)); // 200 ticks (10 giây), cấp độ 0
                        }
                    }
                }
            }
        }.runTaskLater(Main.getPlugin(), timeactive);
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
