package king.rpgtest.Class.KiemKhach.Skills;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerUntil;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class XienLien extends Skill {
    public XienLien(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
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
    public void use(Player player) {
        if (!canActiveSkill(player)) {
            player.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        activateSkill(player);

        UUID playerID = player.getUniqueId();
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(playerID);

        if (playerData == null) {
            player.sendMessage(PlayerDataManager.rpgprefix + "Không tìm thấy thông tin stats của bạn, vui lòng thoát ra vào lại");
            return;
        }

        int playerSTR = playerData.getStats().getSTR();
        int playerDEX = playerData.getStats().getDEX();

        // Lấy tất cả entity trong phạm vi tầm nhìn của người chơi
        List<Entity> nearbyEntities = player.getNearbyEntities(5, 5, 5);
        LivingEntity nearestEntity = null; // Đổi thành LivingEntity
        double nearestDistanceSquared = Double.MAX_VALUE;

        Vector direction = player.getEyeLocation().getDirection();
        Location eyeLocation = player.getEyeLocation();

        for (Entity entity : nearbyEntities) {
            // Kiểm tra xem entity có phải là LivingEntity không
            if (entity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) entity; // Chuyển đổi entity thành LivingEntity

                // Tính khoảng cách giữa người chơi và entity
                double distanceSquared = livingEntity.getLocation().distanceSquared(eyeLocation);

                // Kiểm tra xem entity có nằm trong tầm nhìn của người chơi không
                if (livingEntity.getLocation().toVector().subtract(eyeLocation.toVector()).normalize().dot(direction) > 0.9) {
                    // Nếu khoảng cách nhỏ hơn khoảng cách gần nhất hiện tại, cập nhật entity gần nhất
                    if (distanceSquared < nearestDistanceSquared) {
                        nearestDistanceSquared = distanceSquared;
                        nearestEntity = livingEntity; // Cập nhật nearestEntity
                    }
                }
            }
        }

        // nearestEntity giờ đây chứa LivingEntity gần nhất mà người chơi nhìn thấy

        // Kiểm tra xem có entity gần nhất nào không
        if (nearestEntity != null) {
            // Tính sát thương cho đối tượng gần nhất
            int totalDamage = PlayerUntil.crit(playerSTR, playerDEX, damage, nearestEntity, "skill");

            // Hất tung entity lên
            Location liftedLocation = nearestEntity.getLocation().clone().add(0, 4, 0); // Hất lên 4 mét
            nearestEntity.teleport(liftedLocation);
            player.getWorld().spawnParticle(Particle.SWEEP_ATTACK, liftedLocation, 5, 0, 0, 0, 0); // Giảm số lượng particles xuống còn 5

            // Gây sát thương cho entity
            if (nearestEntity instanceof Damageable) {
                ((Damageable) nearestEntity).damage(totalDamage, player);
            }
            deactivateSkill(player);
            // Gửi tin nhắn cho người chơi để thông báo rằng kỹ năng đã được sử dụng thành công
            player.sendMessage(PlayerDataManager.rpgprefix + "Bạn đã sử dụng kỹ năng Xiên Lên và hất tung đối phương lên 4 mét!");
            player.sendMessage(PlayerDataManager.rpgprefix + "Và gây " + totalDamage + " sát thương cho đối phương ");
        } else {
            // Nếu không tìm thấy entity gần nhất, gửi một tin nhắn cảnh báo
            player.sendMessage(PlayerDataManager.rpgprefix + "Không tìm thấy đối tượng để hất tung hoặc đối tượng không ở đủ gần!");
        }
    }


}
