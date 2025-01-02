package king.rpgtest.Class.ThuatSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public class CanhCuaTuvong extends Skill {

    public CanhCuaTuvong(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast);
    }

    @Override
    public void use(Player caster) {
        // Tạo ArmorStand ở phía sau lưng và dưới mặt đất 3 block
        Location standLocation = caster.getLocation().subtract(0, 3, 0).add(caster.getLocation().getDirection().multiply(-1));
        ArmorStand armorStand = caster.getWorld().spawn(standLocation, ArmorStand.class);
        armorStand.setGravity(false);
        //armorStand.setVisible(false);
        armorStand.setMarker(true); // ArmorStand không chiếm không gian

        // Di chuyển ArmorStand từ từ trồi lên ngang bằng vị trí của caster sau 1 giây
        new BukkitRunnable() {
            double yIncrement = 0.1;
            int ticks = 0;

            @Override
            public void run() {
                if (ticks >= 20) { // Sau 1 giây (20 ticks)
                    this.cancel();
                    pullEntities(caster, armorStand);
                } else {
                    standLocation.add(0, yIncrement, 0);
                    armorStand.teleport(standLocation);
                    ticks++;
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L);
    }

    private void pullEntities(Player caster, ArmorStand armorStand) {
        double radius = 10; // Phạm vi kéo
        List<LivingEntity> targets = new ArrayList<>();

        // Lấy tất cả LivingEntity trong phạm vi
        for (Entity entity : armorStand.getWorld().getNearbyEntities(armorStand.getLocation(), radius, radius, radius)) {
            if (entity instanceof LivingEntity && !entity.equals(caster)) {
                targets.add((LivingEntity) entity);
            }
        }

        // Kéo các mục tiêu từ từ về phía cánh cửa
        Location doorLocation = caster.getLocation().add(0, 0, 5); // Vị trí "cánh cửa"
        new BukkitRunnable() {
            int pullTicks = 0;

            @Override
            public void run() {
                if (pullTicks >= 140) { // Sau 7 giây (kéo trong 7 giây rồi gây sát thương
                    // Gây sát thương và tạo hiệu ứng nổ
                    for (LivingEntity target : targets) {
                        if(target.equals(caster)){
                            continue;
                        }
                        target.damage(10); // Gây 10 sát thương
                        // Tạo hiệu ứng nổ
                        target.getWorld().createExplosion(target.getLocation(), 1F, false, false);
                    }
                    armorStand.remove(); // Xóa ArmorStand
                    this.cancel(); // Dừng vòng lặp
                } else {
                    for (LivingEntity target : targets) {
                        Vector direction = doorLocation.toVector().subtract(target.getLocation().toVector()).normalize();
                        target.setVelocity(direction.multiply(0.1)); // Kéo từ từ

                        // Tạo hiệu ứng hạt nối từ target tới armorStand
                        Location start = target.getLocation();
                        Location end = armorStand.getLocation();
                        Vector particleDirection = end.toVector().subtract(start.toVector()).normalize();
                        double distance = start.distance(end);
                        double stepSize = 0.3; // Khoảng cách giữa mỗi particle
                        int steps = (int) (distance / stepSize);

                        for (int i = 0; i < steps; i++) {
                            Location point = start.clone().add(particleDirection.clone().multiply(i * stepSize));
                            armorStand.getWorld().spawnParticle(Particle.REDSTONE, point, 1, new Particle.DustOptions(Color.RED, 1));
                        }
                    }
                    pullTicks++;
                }
            }
        }.runTaskTimer(Main.getPlugin(), 60L, 1L); // Bắt đầu kéo sau 3 giây (60 ticks)
    }
}
