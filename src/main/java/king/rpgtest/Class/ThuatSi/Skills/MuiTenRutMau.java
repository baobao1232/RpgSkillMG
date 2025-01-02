package king.rpgtest.Class.ThuatSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class MuiTenRutMau extends Skill {

    public MuiTenRutMau(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast);
    }

    private final String name = super.getName();

    public void use(Player caster) {
        int duration = 5;
        ItemStack arrowItem = new ItemStack(Material.ARROW);
        Item arrow = caster.getWorld().dropItem(caster.getEyeLocation(), arrowItem);
        arrow.setPickupDelay(Integer.MAX_VALUE); // Không cho phép nhặt lại
        arrow.setGravity(false); // Không rơi xuống

        // Đặt hướng và tốc độ bay của mũi tên
        Vector direction = caster.getLocation().getDirection().normalize().multiply(0.5);
        Buff MuiTenRutMauDebuff = new Buff(name, "None" , 0, duration, Buff.BuffType.DEBUFF);
        new BukkitRunnable() {
            double distanceTraveled = 0;
            double angle = 0;

            @Override
            public void run() {
                if (PlayerDeathManager.isPlayerDead(caster.getUniqueId())){
                    arrow.remove();
                    cancel();
                    return;
                }
                if (arrow.isDead() || distanceTraveled >= 10) {
                    arrow.remove();
                    cancel();
                    return;
                }

                // Di chuyển mũi tên
                arrow.setVelocity(direction);

                // Hiệu ứng hạt màu đen bay theo mũi tên
                double radius = 0.3; // Độ rộng xoắn ốc
                angle += Math.PI / 8; // Tốc độ xoay của các hạt
                double xOffset = Math.cos(angle) * radius;
                double yOffset = Math.sin(angle) * radius;

                // Phát hạt tại vị trí đã tính toán
                arrow.getWorld().spawnParticle(
                        Particle.REDSTONE,
                        arrow.getLocation().add(xOffset, yOffset, 0),
                        1, 0, 0, 0, 0,
                        new Particle.DustOptions(org.bukkit.Color.fromRGB(0, 0, 0), 1)
                );


                // Kiểm tra trúng mục tiêu
                for (Entity entity : arrow.getNearbyEntities(0.5, 0.5, 0.5)) {
                    if (entity instanceof LivingEntity && entity != caster) {
                        LivingEntity target = (LivingEntity) entity;

                        MuiTenRutMauDebuff.apply(target);
                        // Gây hiệu ứng độc
                        target.addPotionEffect(new PotionEffect(PotionEffectType.POISON, duration * 20, 1));

                        arrow.remove();
                        this.cancel();
                        return;
                    }
                }

                distanceTraveled += direction.length();
            }
        }.runTaskTimer(Main.getPlugin(), 0, 1); // Chạy mỗi tick
    }
}
