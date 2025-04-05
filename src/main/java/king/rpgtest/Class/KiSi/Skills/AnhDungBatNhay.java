package king.rpgtest.Class.KiSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;

public class AnhDungBatNhay extends Skill {

    public AnhDungBatNhay(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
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
                this,
                getCast(),
                caster,
                () -> ThucHienSkill(caster),
                () -> deactivateSkill(caster),
                timecast
        ).start();
    }

    private void ThucHienSkill(Player player){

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
        SkillManager.itemdisplaySkill(player,null, Material.PAPER, 191100, 191107, 4,90,0,0,0);
        player.swingMainHand();
        for (LivingEntity entity : nearbyEntities) {
            double distance = entity.getLocation().distance(location);
            int finaldmg = SkillManager.tinhDmgSkill(player, damage, name, 1.5, entity);
            if (distance <= 2) {
                // Gây sát thương cho những thực thể trong phạm vi 2m
                SkillManager.gaydmgSkill(player, entity, finaldmg);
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
//        player.sendMessage("Kỹ năng 'Anh Dũng Bật Nhảy' đã kết thúc."); // Thông báo khi kết thúc kỹ năng
    }

}
