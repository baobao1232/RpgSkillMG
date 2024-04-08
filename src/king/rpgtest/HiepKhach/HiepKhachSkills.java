package king.rpgtest.HiepKhach;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.Skill;
import king.rpgtest.effect.SwordSlashEffect;
import org.bukkit.*;

import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import org.bukkit.util.Vector;

import java.util.List;
import java.util.UUID;

public class HiepKhachSkills extends Skill {
    public HiepKhachSkills(String name, int damage, int cooldown, String getClassPermission) {
        super(name, damage, cooldown, getClassPermission);
    }

    private final int damage = getDamage();
    private final int cooldown = getCooldown();
    private final String getclass = getClassPermission();
    private final String name = getName();

    @Override
    public void use(Player player) {
        // Thực hiện logic cụ thể cho kỹ năng chiến binh ở đây
        switch (name) {
            case "Xiên Liên":
                new XienLien(name, damage, cooldown, getclass).use(player);
                break;
            case "Đâm Liên Chớp":
                damLienChop(player);
                break;
            case "Ngân Quang Lạc Nhẫn":
                nganQuangLacNhan(player);
                break;
            default:
                // Xử lý nếu tên kỹ năng không khớp với bất kỳ phương thức nào
                break;
        }
    }

    private void damLienChop(Player player) {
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

    private void nganQuangLacNhan(Player player) {
        if (!player.isOnGround() && player.getVelocity().getY() > 0) {
            double range = 5.0;
            List<Entity> nearbyEntities = player.getNearbyEntities(range, range, range);
            double radius = 5.0;
            int particleCount = 100;
            Particle particleType = Particle.CRIT;

            SwordSlashEffect.createSwordSlashEffect(player, radius, particleCount, particleType);

            for (Entity entity : nearbyEntities) {
                if (entity instanceof LivingEntity && entity != player) {
                    ((LivingEntity) entity).damage(damage, player);
                }
            }

            if (nearbyEntities.isEmpty()) {
                player.sendMessage(ChatColor.YELLOW + "Không có mục tiêu nào trong phạm vi của kỹ năng này.");
            }
        } else {
            player.sendMessage(ChatColor.RED + "Bạn cần phải nhảy lên trước khi sử dụng kỹ năng này.");
            return;
        }
    }







}
