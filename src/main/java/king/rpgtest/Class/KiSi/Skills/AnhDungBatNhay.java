package king.rpgtest.Class.KiSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;

public class AnhDungBatNhay extends Skill {

    public AnhDungBatNhay(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }

    @Override
    public void use(Player player) {
        if (!canActiveSkill(player)) {
            player.sendMessage("Bạn đang sử dụng kỹ năng, vui lòng chờ.");
            return;
        }

        activateSkill(player);
        player.sendMessage("Bạn đã sử dụng 'Anh Dũng Bật Nhảy'!");

        // Nhảy về phía trước (3m)
        Vector jumpDirection = player.getLocation().getDirection().multiply(1.5).setY(1);
        player.setVelocity(jumpDirection); // Nhảy theo hướng

        // Chạy kiểm tra tiếp đất sau 1 tick (0.05 giây)
        new BukkitRunnable() {
            @Override
            public void run() {
                // Kiểm tra tiếp đất sau 10 ticks (0.5 giây)
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        if (player.isOnGround()) {
                            onLand(player); // Gọi khi tiếp đất
                            cancel(); // Dừng task
                        }
                    }
                }.runTaskTimer(Main.getPlugin(), 0, 2); // Kiểm tra mỗi 2 tick (0.1 giây)
            }
        }.runTaskLater(Main.getPlugin(), 10); // Trì hoãn 1 tick để đảm bảo người chơi đã nhảy
    }

    private void onLand(Player player) {
        Location location = player.getLocation();
        List<LivingEntity> nearbyEntities = player.getWorld().getNearbyEntities(location, 5, 5, 5)
                .stream()
                .filter(entity -> entity instanceof LivingEntity && entity != player)
                .map(entity -> (LivingEntity) entity)
                .toList(); // Chuyển đổi danh sách

        for (LivingEntity entity : nearbyEntities) {
            double distance = entity.getLocation().distance(location);

            if (distance <= 2) {
                // Gây sát thương cho những thực thể trong phạm vi 2m
                entity.damage(getDamage());
            } else if (distance <= 5) {
                // Hất tung những thực thể trong phạm vi 5m
                Vector knockback = entity.getLocation().toVector()
                        .subtract(location.toVector())
                        .normalize()
                        .multiply(0.5)
                        .setY(0.5); // Hất tung lên
                entity.setVelocity(knockback);
            }
        }

        deactivateSkill(player); // Kết thúc skill
        player.sendMessage("Kỹ năng 'Anh Dũng Bật Nhảy' đã kết thúc."); // Thông báo khi kết thúc kỹ năng
    }

}
