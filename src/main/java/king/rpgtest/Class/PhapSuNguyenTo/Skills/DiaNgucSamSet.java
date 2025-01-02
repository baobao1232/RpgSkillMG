package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import king.rpgtest.effect.VongTronBungRa;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.Random;

public class DiaNgucSamSet extends Skill {
    private static final int STRIKE_COUNT = 10; // Số lần đánh sấm sét
    private static final int DURATION = 5; // Thời gian duy trì (giây)
    private static final int DAMAGE_INTERVAL = 1; // Khoảng thời gian giữa các lần gây sát thương (giây)

    public DiaNgucSamSet(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast);
    }

    private final String name = super.getName();
    private final int damage = super.getDamage();
    @Override
    public void use(Player caster) {

        if (!canActiveSkill(caster)) {
            return;
        }

        activateSkill(caster);
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(caster.getUniqueId());
        int levelSkill = playerData.getSkillLevel(name);
        int timecast = (levelSkill == 1) ? 15 : (levelSkill == 2) ? 12 : (levelSkill == 3) ? 10 : (levelSkill == 4) ? 8 : (levelSkill == 6) ? 6 : (levelSkill == 7) ? 4 : 15;
        int RADIUS = (levelSkill == 1) ? 2:
                (levelSkill == 2) ? 3:
                        (levelSkill == 3)? 4:
                                (levelSkill == 4)? 5:
                                        (levelSkill == 5)? 6:
                                                (levelSkill == 6)? 7:
                                                        (levelSkill == 7)? 8: 1;
        int scale = (levelSkill == 1) ? 2 : (levelSkill == 4) ? 3 : (levelSkill == 7) ? 5 : 1;
        // Lấy vị trí của caster ngay khi bắt đầu kỹ năng
        SkillManager.castSpell(caster, Material.PAPER, 191210, 1, 0,0,150, timecast);
        SkillManager.castSpell(caster, Material.PAPER, 191210, 1, 150,0,0, timecast);
        final Location center = caster.getLocation();

        // Tạo độ trễ 5 giây trước khi kích hoạt kỹ năng
        new BukkitRunnable() {
            @Override
            public void run() {
                deactivateSkill(caster);
                SkillManager.itemdisplaySkill(caster, Material.PAPER, 1311301, 1311304, scale, 0,0,0,0);
                // Triệu hồi sấm sét và gây sát thương liên tục sau khi chờ 5 giây
                VongTronBungRa.VongTronBungRa(caster, RADIUS, 2.0, 100, 3,252,169, timecast);
                new BukkitRunnable() {
                    int elapsedTime = 0;

                    @Override
                    public void run() {
                        List<Entity> nearbyEntities = center.getWorld().getEntities();
                        for (Entity entity : nearbyEntities) {
                            if (entity.getLocation().distance(center) <= RADIUS && entity instanceof LivingEntity) {
                                LivingEntity livingEntity = (LivingEntity) entity;
                                int finaldmg = SkillManager.tinhDmgSkill(caster, damage, name, 1.6, livingEntity);

                                // Kiểm tra nếu entity không phải là caster
                                if (livingEntity != caster) {
                                    SkillManager.itemdisplaySkill(livingEntity, Material.PAPER, 2686, 2694, 2, 0,0,0,0);
                                    // Gây sát thương
                                    SkillManager.gaydmgSkill(caster, livingEntity, finaldmg);
                                    // Tạo hiệu ứng nổ không gây sát thương tại vị trí của entity
                                    livingEntity.getWorld().createExplosion(livingEntity.getLocation(), 0.5f, false, false);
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
        }.runTaskLater(Main.getPlugin(), timecast * 20L); // Chờ 5 giây (5 * 20 ticks) trước khi kích hoạt kỹ năng
    }

}
