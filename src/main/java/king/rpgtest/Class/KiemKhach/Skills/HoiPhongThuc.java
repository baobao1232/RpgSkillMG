package king.rpgtest.Class.KiemKhach.Skills;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class HoiPhongThuc extends Skill {

    public HoiPhongThuc(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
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
        if(!canActiveSkill(caster)){
            caster.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        activateSkill(caster);

        kickhoat(caster);
    }

    private void kickhoat(Player caster) {
        Vector direction = caster.getLocation().getDirection().normalize();
        Location eyeLocation = caster.getEyeLocation();
        LivingEntity target = null;

        System.out.println("Đang tìm kiếm mục tiêu...");

        // Tìm kiếm mục tiêu trong tầm nhìn
        for (Entity entity : caster.getNearbyEntities(8, 8, 8)) {
            if (entity instanceof LivingEntity && entity != caster) {
                Location entityLocation = entity.getLocation();
                Vector toEntity = entityLocation.toVector().subtract(eyeLocation.toVector()).normalize();

                if (direction.dot(toEntity) > 0.8) {
                    target = (LivingEntity) entity;
                    System.out.println("Đã tìm thấy mục tiêu: " + target.getName());
                    break;
                }
            }
        }

        if (target == null) {
            caster.sendMessage("Không có mục tiêu trong tầm nhìn.");
            System.out.println("Không tìm thấy mục tiêu.");
            deactivateSkill(caster);
            return;
        }

        // Lưu trữ target vào biến final
        final LivingEntity finalTarget = target;

        // Di chuyển caster về phía mục tiêu
        new BukkitRunnable() {
            private int steps = 0; // Biến để theo dõi số bước di chuyển
            private final int maxSteps = 25; // Giảm số bước di chuyển tối đa
            private final double stepDistance = 0.7; // Tăng khoảng cách di chuyển mỗi bước

            @Override
            public void run() {
                // Kiểm tra khoảng cách đến mục tiêu
                double distanceToTarget = caster.getLocation().distance(finalTarget.getLocation());
                if (distanceToTarget <= 2 || steps >= maxSteps || caster.isDead() || finalTarget.isDead()) {
                    this.cancel(); // Dừng nếu đã di chuyển đủ số bước hoặc đã đến gần mục tiêu hoặc một trong hai người chơi đã chết

                    // Tạo particles sau khi lướt xong
                    for (int angle = 0; angle < 360; angle += 20) {
                        double radians = Math.toRadians(angle);
                        double x = Math.cos(radians) * 1.0;
                        double z = Math.sin(radians) * 1.0;
                        Location particleLocation = finalTarget.getLocation().add(x, 1, z);

                        // Tạo particle
                        caster.getWorld().spawnParticle(Particle.EXPLOSION_NORMAL, particleLocation, 1);
                        System.out.println("Particles được tạo tại: " + particleLocation.toString());
                    }

                    // Nếu đến gần mục tiêu, thực hiện động tác vung tay và gây sát thương
                    if (distanceToTarget <= 2) {
                        caster.swingMainHand();
                        finalTarget.damage(damage, caster);
                        System.out.println("Sát thương gây ra: " + damage);
                    }

                    deactivateSkill(caster);
                    return;
                }

                // Tính toán vị trí mới
                Vector moveDirection = finalTarget.getLocation().toVector().subtract(caster.getLocation().toVector()).normalize();
                Location newLocation = caster.getLocation().add(moveDirection.multiply(stepDistance));
                caster.teleport(newLocation); // Di chuyển caster tới vị trí mới

                steps++; // Tăng số bước lên
            }
        }.runTaskTimer(Main.getPlugin(), 0, 1); // Chạy mỗi tick
    }


}
