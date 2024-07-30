package king.rpgtest.Class.HiepKhach.Skills;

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
        UUID playerID = player.getUniqueId();
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(playerID);

        if(playerData == null){
            player.sendMessage(PlayerDataManager.rpgprefix + "Không tìm thấy thông tin stats của bạn, vui lòng thoát ra vào lại");
            return;
        }

        if(playerData.getCURRENTMP() >= getMana()){
            int playerSTR = playerData.getStats().getSTR();
            int playerDEX = playerData.getStats().getDEX();

            // Lấy tất cả entity trong phạm vi tầm nhìn của người chơi
            List<Entity> nearbyEntities = player.getNearbyEntities(5, 5, 5);

            // Tạo một RayTraceResult để lưu trữ thông tin về entity gần nhất
            Entity nearestEntity = null;
            double nearestDistanceSquared = Double.MAX_VALUE;

            // Duyệt qua danh sách các entity và tìm entity gần nhất mà người chơi đang nhìn thấy
            for (Entity entity : nearbyEntities) {
                // Kiểm tra xem entity có phải là LivingEntity không
                if (entity instanceof LivingEntity) {
                    // Tính khoảng cách giữa người chơi và entity
                    double distanceSquared = entity.getLocation().distanceSquared(player.getLocation());

                    // Nếu khoảng cách nhỏ hơn khoảng cách gần nhất hiện tại, cập nhật entity gần nhất
                    if (distanceSquared < nearestDistanceSquared) {
                        nearestDistanceSquared = distanceSquared;
                        nearestEntity = entity;
                    }
                }
            }

            // Kiểm tra xem có entity gần nhất nào không
            if (nearestEntity != null) {
                if(nearestEntity instanceof Player){
                    UUID enittyID = nearestEntity.getUniqueId();
                    PlayerData entityData = PlayerDataManager.getPlayerDataCache().get(enittyID);
                    int entityDEF = entityData.getStats().getDEF();
                    int totalDamage = PlayerUntil.critPlayer(playerSTR, playerDEX, damage, entityDEF);
                    // Hất tung entity lên
                    Location liftedLocation = nearestEntity.getLocation().clone().add(0, 4, 0); // Hất lên 2 mét
                    nearestEntity.teleport(liftedLocation);
                    player.getWorld().spawnParticle(Particle.SWEEP_ATTACK, liftedLocation, 5, 0, 0, 0, 0); // Giảm số lượng particles xuống còn 5

                    // Gây sát thương cho entity
                    if (nearestEntity instanceof Damageable) {
                        ((Damageable) nearestEntity).damage(totalDamage, player);
                    }

                    // Gửi tin nhắn cho người chơi để thông báo rằng kỹ năng đã được sử dụng thành công
                    player.sendMessage(PlayerDataManager.rpgprefix + "Bạn đã sử dụng kỹ năng Xiên Lên và hất tung đối phương lên 2 mét!");
                    player.sendMessage(PlayerDataManager.rpgprefix + "Và gây " + totalDamage + " sát thương cho đối phương ");
                    int newCurrentMana = playerData.getCURRENTMP() - mana;
                    playerData.setCURRENTMP(newCurrentMana);
                }else{

                    int totalDamage = PlayerUntil.critMob(playerSTR,playerDEX,damage);
                    // Hất tung entity lên
                    Location liftedLocation = nearestEntity.getLocation().clone().add(0, 4, 0); // Hất lên 2 mét
                    nearestEntity.teleport(liftedLocation);
                    player.getWorld().spawnParticle(Particle.SWEEP_ATTACK, liftedLocation, 5, 0, 0, 0, 0); // Giảm số lượng particles xuống còn 5

                    // Gây sát thương cho entity
                    if (nearestEntity instanceof Damageable) {
                        ((Damageable) nearestEntity).damage(totalDamage, player);
                    }

                    // Gửi tin nhắn cho người chơi để thông báo rằng kỹ năng đã được sử dụng thành công
                    player.sendMessage(PlayerDataManager.rpgprefix + "Bạn đã sử dụng kỹ năng Xiên Lên và hất tung đối phương lên 2 mét!");
                    player.sendMessage(PlayerDataManager.rpgprefix + "Và gây " + totalDamage + " sát thương cho đối phương ");
                    int newCurrentMana = playerData.getCURRENTMP() - mana;
                    playerData.setCURRENTMP(newCurrentMana);
                }
            } else {
                // Nếu không tìm thấy entity gần nhất, gửi một tin nhắn cảnh báo
                player.sendMessage(PlayerDataManager.rpgprefix + "Không tìm thấy đối tượng để hất tung hoặc đối tượng không ở đủ gần!");
            }
        }else{
            player.sendMessage(PlayerDataManager.rpgprefix + "Bạn không đủ mana để sử dụng kỹ năng này");
        }

    }
}
