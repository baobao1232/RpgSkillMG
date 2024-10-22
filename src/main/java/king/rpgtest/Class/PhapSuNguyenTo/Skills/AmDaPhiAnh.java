package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.Set;

public class AmDaPhiAnh extends Skill {

    public AmDaPhiAnh(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel);
    }

    private final int damage = super.getDamage();
    private final int levelreq = super.getLevelRequired();
    private final int cooldown = super.getCooldown();
    private final int mana = super.getMana();
    private final String getclass = super.getclassNAME();
    private final String name = super.getName();
    private final int level = super.getLevel();
    private final int maxlevel = super.getmaxLevel();

    public void use(Player caster) {
        // Lấy vị trí và hướng nhìn của người chơi
        Location eyeLocation = caster.getEyeLocation();
        Vector direction = eyeLocation.getDirection();

        // Lấy đối tượng gần nhất mà người chơi đang nhìn vào
        LivingEntity target = SkillManager.LayTargetTrongTamNhin(caster, 20);

        if (target != null) {
            // Hất tung đối tượng lên
            target.setVelocity(new Vector(0, 1, 0)); // Điều chỉnh vector tùy theo độ mạnh muốn hất tung

            // Tạo hiệu ứng hạt particles xung quanh đối tượng một lần
            attachParticlesToEntity(target);

            // Tạo runnable để quay đối tượng
            new BukkitRunnable() {
                private int ticks = 0;
                private final double rotationSpeed = 5; // Tốc độ quay (độ mỗi tick)

                @Override
                public void run() {
                    ticks++;
                    if (!target.isValid() || ticks >= 100) { // Hủy sau 5 giây (20 ticks * 5 giây = 100 ticks)
                        cancel(); // Hủy runnable nếu đối tượng đã bị loại bỏ từ thế giới hoặc đã qua thời gian quy định
                        return;
                    }

                    // Lấy vị trí hiện tại của đối tượng
                    Location targetLocation = target.getLocation();

                    // Quay đối tượng
                    targetLocation.setYaw((float)(targetLocation.getYaw() + rotationSpeed)); // Quay yaw
                    targetLocation.setPitch((float)(targetLocation.getPitch() + rotationSpeed / 2)); // Quay pitch (có thể điều chỉnh)

                    // Thiết lập lại vị trí của đối tượng
                    target.teleport(targetLocation);
                }
            }.runTaskTimer(Main.getPlugin(), 0L, 1L);
        }
    }


    // Phương thức để tạo hiệu ứng hạt particles xung quanh đối tượng
    private void attachParticlesToEntity(Entity entity) {
        World world = entity.getWorld();
        Location entityLocation = entity.getLocation();
        double yOffset = 1.5; // Độ cao của particles so với đối tượng

        // Tạo particles ban đầu tại vị trí của đối tượng
        for (int i = 0; i < 20; i++) { // Số lượng hạt particles
            double radius = 1.0; // Bán kính xung quanh đối tượng
            double angle = Math.random() * Math.PI * 2; // Góc ngẫu nhiên
            double offsetX = Math.cos(angle) * radius;
            double offsetZ = Math.sin(angle) * radius;
            Location particleLocation = entityLocation.clone().add(offsetX, yOffset, offsetZ);
            world.spawnParticle(Particle.REDSTONE, particleLocation, 1, new Particle.DustOptions(Color.BLACK, 1)); // Thay đổi kiểu particles tùy ý
        }

        // Tạo runnable để cập nhật vị trí của particles
        BukkitRunnable particleTask = new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                ticks++;
                // Kiểm tra xem đối tượng có còn tồn tại không
                if (!entity.isValid() || ticks >= 100) { // Hủy sau 5 giây (20 ticks * 5 giây = 100 ticks)
                    cancel(); // Hủy runnable nếu đối tượng đã bị loại bỏ từ thế giới hoặc đã qua thời gian quy định
                    return;
                }

                // Cập nhật vị trí của particles theo vị trí của đối tượng
                Location updatedLocation = entity.getLocation().clone().add(0, yOffset, 0);
                for (int i = 0; i < 20; i++) { // Số lượng hạt particles
                    double radius = 1.0; // Bán kính xung quanh đối tượng
                    double angle = Math.random() * Math.PI * 2; // Góc ngẫu nhiên
                    double offsetX = Math.cos(angle) * radius;
                    double offsetZ = Math.sin(angle) * radius;
                    Location particleLocation = updatedLocation.clone().add(offsetX, 0, offsetZ);
                    world.spawnParticle(Particle.REDSTONE, particleLocation, 1, new Particle.DustOptions(Color.BLACK, 1)); // Thay đổi kiểu particles tùy ý
                }
            }
        };

        // Lập lịch cho runnable bắt đầu chạy ngay và lặp lại mỗi tick
        particleTask.runTaskTimer(Main.getPlugin(), 0L, 1L);
    }

    // Phương thức để quay một thực thể xung quanh một trục và một góc cho trước
    private void rotateEntityAroundAxis(Entity entity, Location center, Vector axis, double angle) {
        Location entityLocation = entity.getLocation();
        Vector toCenter = center.toVector().subtract(entityLocation.toVector());
        Vector rotatedVector = toCenter.clone().rotateAroundAxis(axis, angle);
        Location rotatedLocation = center.clone().add(rotatedVector);

        // Đảm bảo rằng độ cao không bị thay đổi
        rotatedLocation.setY(entityLocation.getY());

        entity.teleport(rotatedLocation);
    }

    private LivingEntity getNearestLivingEntity(Player player, Vector direction) {
        Location eyeLocation = player.getEyeLocation();
        double maxDistance = 50; // Khoảng cách tối đa để tìm kiếm đối tượng

        // Duyệt qua tất cả các thực thể trong phạm vi nhìn thấy
        for (Entity entity : eyeLocation.getWorld().getNearbyEntities(eyeLocation, maxDistance, maxDistance, maxDistance)) {
            if (entity instanceof LivingEntity && entity != player) {
                // Kiểm tra xem đối tượng có trong tầm nhìn của người chơi không
                Vector toEntity = entity.getLocation().toVector().subtract(eyeLocation.toVector());
                double dot = toEntity.normalize().dot(direction);
                if (dot > 0.99) {
                    return (LivingEntity) entity; // Trả về đối tượng gần nhất mà người chơi đang nhìn vào
                }
            }
        }
        return null; // Không tìm thấy đối tượng nào
    }
}
