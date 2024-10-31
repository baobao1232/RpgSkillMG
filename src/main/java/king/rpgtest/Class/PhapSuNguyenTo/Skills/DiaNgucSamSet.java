package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.Random;

public class DiaNgucSamSet extends Skill {
    private static final int RADIUS = 5; // Radius của kỹ năng
    private static final int STRIKE_COUNT = 10; // Số lần đánh sấm sét
    private static final int DURATION = 5; // Thời gian duy trì (giây)
    private static final int DAMAGE_INTERVAL = 1; // Khoảng thời gian giữa các lần gây sát thương (giây)

    public DiaNgucSamSet(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }

    @Override
    public void use(Player caster) {

        if (!canActiveSkill(caster)) {
            return;
        }

        activateSkill(caster);
        // Lấy vị trí của caster ngay khi bắt đầu kỹ năng
        PlayerDataManager.sendCountdownTitle(caster, 5);
        final Location center = caster.getLocation();
        Random random = new Random();

        // Tạo độ trễ 5 giây trước khi kích hoạt kỹ năng
        new BukkitRunnable() {
            @Override
            public void run() {
                deactivateSkill(caster);
                // Triệu hồi sấm sét và gây sát thương liên tục sau khi chờ 5 giây
                new BukkitRunnable() {
                    int elapsedTime = 0;

                    @Override
                    public void run() {
                        // Triệu hồi sấm sét tại vị trí cố định
                        for (int i = 0; i < STRIKE_COUNT; i++) {
                            double x = (random.nextDouble() - 0.5) * RADIUS * 2; // Ngẫu nhiên trong khoảng -RADIUS đến RADIUS
                            double z = (random.nextDouble() - 0.5) * RADIUS * 2; // Ngẫu nhiên trong khoảng -RADIUS đến RADIUS
                            Location strikeLocation = center.clone().add(x, 0, z);
                            strikeLocation.setY(center.getWorld().getHighestBlockYAt(strikeLocation)); // Điều chỉnh vị trí để trên mặt đất

                            // Gọi sấm sét không gây sát thương
                            strikeLocation.getWorld().strikeLightningEffect(strikeLocation);
                        }

                        List<Entity> nearbyEntities = center.getWorld().getEntities();
                        for (Entity entity : nearbyEntities) {
                            if (entity.getLocation().distance(center) <= RADIUS && entity instanceof LivingEntity) {
                                LivingEntity livingEntity = (LivingEntity) entity;

                                // Kiểm tra nếu entity không phải là caster
                                if (livingEntity != caster) {
                                    // Gây sát thương
                                    livingEntity.damage(5.0);
                                    // Tạo hiệu ứng nổ không gây sát thương tại vị trí của entity
                                    livingEntity.getWorld().createExplosion(livingEntity.getLocation(), 0, false, false);
                                }
                            }
                        }

                        elapsedTime++;

                        // Dừng lại sau 5 giây
                        if (elapsedTime >= DURATION) {
                            cancel();
                        }
                    }
                }.runTaskTimer(Main.getPlugin(), 0, DAMAGE_INTERVAL * 20); // 20 ticks = 1 giây
            }
        }.runTaskLater(Main.getPlugin(), 5 * 20); // Chờ 5 giây (5 * 20 ticks) trước khi kích hoạt kỹ năng
    }

}
