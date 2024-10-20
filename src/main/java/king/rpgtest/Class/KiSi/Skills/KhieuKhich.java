package king.rpgtest.Class.KiSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class KhieuKhich extends Skill {

    public KhieuKhich(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }

    @Override
    public void use(Player player) {
        if (!canActiveSkill(player)) {
            player.sendMessage("Bạn đang sử dụng kỹ năng, vui lòng chờ");
            return;
        }

        activateSkill(player);
        LivingEntity target = findTarget(player);

        if (target != null) {
            if (target instanceof Player) {
                // Nếu target là Player, khóa kỹ năng của người chơi
                SkillManager.lockAllSkills((Player) target, 3000); // 3 giây khoá skill
            }

            // Kéo đối tượng về phía người chơi
            pullEntity(target, player);
        } else {
            player.sendMessage("Không tìm thấy đối tượng để kéo.");
        }

        deactivateSkill(player); // Hủy kích hoạt kỹ năng sau khi sử dụng
    }

    private LivingEntity findTarget(Player player) {
        // Kiểm tra các thực thể xung quanh người chơi trong phạm vi 2 block
        for (LivingEntity entity : player.getWorld().getLivingEntities()) {
            if (!entity.equals(player) && entity.getLocation().distance(player.getLocation()) <= 2.0) {
                return entity; // Trả về LivingEntity đầu tiên tìm thấy
            }
        }
        return null; // Không tìm thấy đối tượng
    }

    private void pullEntity(LivingEntity target, Player player) {
        new BukkitRunnable() {
            int ticks = 0; // Đếm thời gian

            @Override
            public void run() {

                if (PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
                    deactivateSkill(player);
                    cancel(); // Hủy runnable nếu caster đã chết
                    return;
                }

                if (ticks >= 60 || target.isDead() || !target.isValid()) {
                    cancel(); // Hủy task khi hết thời gian hoặc đối tượng không còn hợp lệ
                    return;
                }

                // Tính toán vị trí mới
                Location newLocation = player.getLocation().add(0, 0, -0.2); // Kéo lại 0.2 block về phía người chơi
                target.teleport(newLocation); // Di chuyển đối tượng đến vị trí mới

                ticks++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L);
    }

}
