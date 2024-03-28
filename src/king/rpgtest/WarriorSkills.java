package king.rpgtest;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class WarriorSkills extends Skill {

    public WarriorSkills(String name, int damage, int cooldown) {
        super(name, damage, cooldown);
    }

    @Override
    public void use(Player player) {
        // Thực hiện logic cụ thể cho kỹ năng chiến binh ở đây
        String name = getName();
        switch (name) {
            case "Xiên Liên":
                xienLen(player);
                break;
            case "Đâm Liên Chớp":
                damLienChop(player);
                break;
            case "Nhảy hai lần":
                nhayHaiLan(player);
                break;
            default:
                // Xử lý nếu tên kỹ năng không khớp với bất kỳ phương thức nào
                break;
        }
    }

    private void xienLen(Player player) {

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
            // Hất tung entity lên
            Location liftedLocation = nearestEntity.getLocation().clone().add(0, 4, 0); // Hất lên 2 mét
            nearestEntity.teleport(liftedLocation);
            player.getWorld().spawnParticle(Particle.SWEEP_ATTACK, liftedLocation, 5, 0, 0, 0, 0); // Giảm số lượng particles xuống còn 5

            // Gây sát thương cho entity
            if (nearestEntity instanceof Damageable) {
                double damageAmount = 5.0; // Số lượng sát thương bạn muốn gây
                ((Damageable) nearestEntity).damage(damageAmount, player);
            }

            // Gửi tin nhắn cho người chơi để thông báo rằng kỹ năng đã được sử dụng thành công
            player.sendMessage("Bạn đã sử dụng kỹ năng Xiên Lên và hất tung đối phương lên 2 mét!");
        } else {
            // Nếu không tìm thấy entity gần nhất, gửi một tin nhắn cảnh báo
            player.sendMessage("Không tìm thấy đối tượng để hất tung hoặc đối tượng không ở đủ gần!");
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
                        double damageAmount = 5.0; // Lượng sát thương bạn muốn gây
                        ((LivingEntity) entity).damage(damageAmount, player);
                        player.sendMessage("Damage applied: " + damageAmount);
                        hits++; // Tăng số lần chọt lên sau mỗi lần chọt
                    }
                }
            }
        }

        // Gửi tin nhắn cho người chơi để thông báo rằng kỹ năng đã được sử dụng thành công
        player.sendMessage("Bạn đã sử dụng kỹ năng Đâm Liên Chớp và tấn công đối thủ " + hits + " lần!");
    }



    private void nhayHaiLan(Player player) {
        Location location = player.getLocation();
        location.add(0, 1, 0);
        player.teleport(location);
        location.add(0, 1, 0);
        player.teleport(location);
    }



}
