package king.rpgtest.Class.KiemKhach.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerUntil;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.stream.Collectors;

public class DamLiemChop extends Skill {
    public DamLiemChop(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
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
    public void use(Player caster) {
        if (!canActiveSkill(caster)) {
            caster.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        activateSkill(caster);

        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(caster.getUniqueId());
        int playerSTR = playerData.getStats().getSTR();
        int playerDEX = playerData.getStats().getDEX();
        double bonusDmg = playerSTR * 0.6;
        int bonusDmgInt = (int) bonusDmg;

        Vector direction = caster.getLocation().getDirection().normalize();

        // Tạo vị trí bắt đầu (ngay trước mặt người chơi, cao hơn 1 block)
        Location startLocation = caster.getLocation().add(direction.clone().multiply(1.5)).add(0, 1, 0);

        // Kiểm tra xem có LivingEntity nào trong khoảng cách 2 block ở trước mặt không
        List<LivingEntity> targets = caster.getWorld().getEntitiesByClass(LivingEntity.class).stream()
                .filter(entity -> entity.getLocation().distance(startLocation.clone().add(direction.clone().multiply(2))) <= 2)
                .collect(Collectors.toList());

        if (!targets.isEmpty()) {
            // Nếu có mục tiêu, gây sát thương cho mục tiêu đầu tiên
            LivingEntity target = targets.get(0);
            double finalDmg = PlayerUntil.crit(playerSTR, playerDEX, bonusDmgInt, target, "skill");
            // Gây sát thương cho mục tiêu
            for (int j = 0; j < 3; j++) { // Gây sát thương 3 lần
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        // Gây sát thương cho mục tiêu
                        target.damage(finalDmg); // Gây 1 điểm sát thương mỗi lần
                        PlayerDataManager.showHologram(target, "attack", (int) finalDmg);
                        // Tạo hiệu ứng âm thanh
                        caster.getWorld().playSound(target.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, 1.0f);

                    }
                }.runTaskLater(Main.getPlugin(), j * 10); // Chạy mỗi lần cách nhau 0.5 giây (10 ticks)
            }
        }
        deactivateSkill(caster);
        // Dù có mục tiêu hay không, vẫn gọi hiệu ứng particles
        startParticles(caster, direction, startLocation);
    }

    // Phương thức để bắt đầu hiệu ứng particles
    private void startParticles(Player player, Vector direction, Location startLocation) {
        // Tạo DustOptions cho particle REDSTONE với màu đỏ
        Particle.DustOptions dustOptions = new Particle.DustOptions(Color.RED, 1);

        for (int j = 0; j < 3; j++) { // Chạy 3 lần
            new BukkitRunnable() {
                double distanceTraveled = 0;

                @Override
                public void run() {
                    // Nếu particle đã di chuyển được 2 blocks thì dừng
                    if (distanceTraveled > 2) {
                        this.cancel();
                        return;
                    }

                    // Kích hoạt hoạt động đánh
                    player.swingMainHand();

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
            }.runTaskTimer(Main.getPlugin(), j * 5, 1); // Chạy mỗi tick (20 lần mỗi giây), cách nhau 5 ticks
        }
    }

}
