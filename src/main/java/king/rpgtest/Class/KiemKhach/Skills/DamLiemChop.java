package king.rpgtest.Class.KiemKhach.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerUntil;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.stream.Collectors;

public class DamLiemChop extends Skill {
    public DamLiemChop(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast);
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
                getCast(),
                caster,
                () -> ThucHienSkill(caster),
                () -> deactivateSkill(caster),
                timecast
        ).start();
    }

    private void ThucHienSkill(Player caster){
        PlayerDataManager.showHoloSkill(caster, name);
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(caster.getUniqueId());
        int levelSkill = playerData.getSkillLevel(name);
        int baseDamage = damage + levelSkill * 3;
        Vector direction = caster.getLocation().getDirection().normalize();

        // Tạo vị trí bắt đầu (ngay trước mặt người chơi, cao hơn 1 block)
        Location startLocation = caster.getLocation().add(direction.clone().multiply(1.5)).add(0, 1, 0);

        // Kiểm tra xem có LivingEntity nào trong khoảng cách 2 block ở trước mặt không
        List<LivingEntity> targets = caster.getWorld().getEntitiesByClass(LivingEntity.class).stream()
                .filter(entity -> entity.getLocation().distance(startLocation.clone().add(direction.clone().multiply(2))) <= 3)
                .collect(Collectors.toList());

        if (!targets.isEmpty()) {
            // Nếu có mục tiêu, gây sát thương cho mục tiêu đầu tiên
            LivingEntity target = targets.get(0);
            if(SkillManager.isTargetInParty(caster, target)){
                return;
            }

            caster.swingMainHand();
            int finalDmg = SkillManager.tinhDmgSkill(caster, baseDamage, name, 1.5, target);

            // Kiểm tra xem mục tiêu có phải là Player và có thể phản đòn không
            if (target instanceof Player && SkillManager.onPhanDmg((Player) target)) {
                // Phản sát thương cho caster
                caster.damage(finalDmg);
                PlayerDataManager.showHologram(caster, "attack", (int) finalDmg); // Hiển thị hologram cho caster
                return; // Dừng lại sau khi phản đòn
            }

            // Gây sát thương cho mục tiêu
            for (int j = 0; j < levelSkill * 2; j++) {
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        // Gây sát thương cho mục tiêu
                        SkillManager.gaydmgSkill(caster, target, finalDmg);
                        caster.getWorld().playSound(target.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, 1.0f);

                    }
                }.runTaskLater(Main.getPlugin(), 5); // Chạy mỗi lần cách nhau 0.5 giây (10 ticks)
            }
        }
        deactivateSkill(caster);
        // Dù có mục tiêu hay không, vẫn gọi hiệu ứng particles
        startParticles(caster, direction, startLocation, levelSkill);
    }

    // Phương thức để bắt đầu hiệu ứng particles
    private void startParticles(Player player, Vector direction, Location startLocation, int levelSkill) {
        // Tạo DustOptions cho particle REDSTONE với màu đỏ
        Particle.DustOptions dustOptions = new Particle.DustOptions(Color.RED, 1);
        int solan = levelSkill * 2;
        for (int j = 0; j < solan; j++) { // Chạy 3 lần
            new BukkitRunnable() {
                double distanceTraveled = 0;

                @Override
                public void run() {
                    // Nếu particle đã di chuyển được 2 blocks thì dừng
                    if (distanceTraveled > 2) {
                        this.cancel();
                        return;
                    }

                    // Tạo vị trí hiện tại cho particle
                    double randomOffsetX = (Math.random() - 0.5) * 0.5; // Ngẫu nhiên từ -0.25 đến 0.25
                    double randomOffsetZ = (Math.random() - 0.5) * 0.5; // Ngẫu nhiên từ -0.25 đến 0.25

                    Location currentLocation = startLocation.clone().add(direction.clone().multiply(distanceTraveled))
                            .add(randomOffsetX, 0, randomOffsetZ);

                    // Tạo particles REDSTONE tại vị trí tính toán
                    for (int i = 0; i < 10; i++) { // Tạo 10 particles
                        player.getWorld().spawnParticle(Particle.REDSTONE, currentLocation, 0, dustOptions);
                    }

                    // Tăng khoảng cách di chuyển của particles
                    distanceTraveled += 0.7; // Điều chỉnh khoảng cách di chuyển
                }
            }.runTaskTimer(Main.getPlugin(), 5, 1); // Chạy mỗi tick (20 lần mỗi giây), cách nhau 5 ticks
        }
    }

}
