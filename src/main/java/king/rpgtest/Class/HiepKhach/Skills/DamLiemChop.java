package king.rpgtest.Class.HiepKhach.Skills;

import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.List;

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
    public void use(Player player) {
        // Lấy tất cả entity trong phạm vi tầm nhìn của người chơi
        List<Entity> nearbyEntities = player.getNearbyEntities(5, 5, 5);

        // Số lần chọt tối đa
        int maxHits = 3;

        // Biến đếm số lần chọt
        int hits = 0;

        // Lặp qua các entity gần nhất
        for (Entity entity : nearbyEntities) {
            // Kiểm tra xem entity có phải là LivingEntity không
            if (entity instanceof LivingEntity && entity != player) {
                Location playerLoc = player.getEyeLocation();
                Location entityLoc = entity.getLocation();

                // Tính toán vector hướng từ player đến entity
                Vector direction = entityLoc.subtract(playerLoc).toVector().normalize();

                // Tính toán khoảng cách giữa player và entity
                double distance = playerLoc.distance(entityLoc);

                // Tính toán số bước particles
                int steps = (int) (distance / 0.5); // mỗi particles cách nhau 0.5 block

                // Lặp qua các bước để hiển thị particles và gây sát thương tương ứng
                for (int i = 0; i < steps; i++) {
                    Location particleLoc = playerLoc.clone().add(direction.clone().multiply(i * 0.5));
                    // Hiển thị nhiều particles hơn tại vị trí hiện tại của entity
                    for (int j = 0; j < 5; j++) { // Số lượng particles
                        player.getWorld().spawnParticle(Particle.CRIT, particleLoc, 1);
                    }

                    // Kiểm tra nếu chưa đạt đến số lần chọt tối đa
                    if (hits < maxHits) {
                        // Gây sát thương cho entity tương ứng
                        ((LivingEntity) entity).damage(damage, player);
                        player.sendMessage("Damage applied: " + damage);
                        hits++; // Tăng số lần chọt lên sau mỗi lần chọt
                    }
                }
            }
        }

        // Gửi tin nhắn cho người chơi để thông báo rằng kỹ năng đã được sử dụng thành công
        player.sendMessage("Bạn đã sử dụng kỹ năng Đâm Liên Chớp và tấn công đối thủ " + hits + " lần!");
    }
}
