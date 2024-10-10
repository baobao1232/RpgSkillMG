package king.rpgtest.Class.KiemKhach.Skills;

import io.lumine.mythic.bukkit.utils.particles.Particles;
import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;

public class LuoiKiemBaoTap extends Skill {

    public LuoiKiemBaoTap(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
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
    private final int time = 10; // Thời gian hoạt động của skill (giây)
    private final double maxRadius = 5; // Bán kính tối đa của lốc xoáy
    private final double height = 5; // Chiều cao của lốc xoáy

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
        // Lấy hướng mà người chơi đang nhìn
        Vector direction = caster.getLocation().getDirection().normalize();

        // Lấy danh sách party members
        List<Player> partyMembers = PartyManager.getPartyMembers(caster);

        // Khởi chạy một task định kỳ để tạo lốc xoáy
        new BukkitRunnable() {
            int distanceTraveled = 0;  // Đếm số block đã di chuyển

            @Override
            public void run() {
                if (distanceTraveled >= 6) {  // Dừng lại sau khi đi được 6 blocks
                    this.cancel();
                    return;
                }

                // Vị trí hiện tại của lốc xoáy, di chuyển dần về phía trước
                Location tornadoLocation = caster.getLocation().add(direction.clone().multiply(distanceTraveled));
                caster.swingMainHand();
                // Lấy các thực thể xung quanh tại vị trí lốc xoáy
                double radius = 1.5;
                for (Entity entity : tornadoLocation.getWorld().getNearbyEntities(tornadoLocation, radius, radius, radius)) {
                    if (entity instanceof LivingEntity) {
                        LivingEntity livingEntity = (LivingEntity) entity;

                        // Kiểm tra nếu thực thể không phải là party member
                        if (!(livingEntity instanceof Player) || !partyMembers.contains((Player) livingEntity)) {
                            // Gây sát thương cho thực thể
                            livingEntity.damage(5.0);

                            // Hất tung thực thể lên cao 3m
                            Vector knockback = livingEntity.getVelocity().setY(1.0);  // Hất lên cao
                            livingEntity.setVelocity(knockback);
                        }
                    }
                }

                // Tạo lốc xoáy bằng particles với nhiều lớp (xoắn ốc và cao dần)
                for (double y = 0; y <= 2; y += 0.5) {  // 4 lớp từ 0 đến 2 blocks chiều cao
                    for (int angle = 0; angle < 360; angle += 20) {  // Các particles xếp thành hình tròn
                        double radians = Math.toRadians(angle);
                        double x = Math.cos(radians) * (1.5 - y * 0.5);  // Bán kính nhỏ dần theo chiều cao
                        double z = Math.sin(radians) * (1.5 - y * 0.5);
                        Location particleLocation = tornadoLocation.clone().add(x, y + 0.5, z);

                        // Tạo particles SWEEP_ATTACK và SMOKE_NORMAL
                        caster.getWorld().spawnParticle(Particle.SWEEP_ATTACK, particleLocation, 0);
                        caster.getWorld().spawnParticle(Particle.SMOKE_NORMAL, particleLocation, 0);
                    }
                }

                // Di chuyển lốc xoáy thêm 1 block về phía trước
                distanceTraveled++;
            }
        }.runTaskTimer(Main.getPlugin(), 0, 2);  // Chạy mỗi 2 ticks (0.1 giây)

        deactivateSkill(caster);
    }


}
