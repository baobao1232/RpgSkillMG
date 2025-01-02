package king.rpgtest.Class.ThuatSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.effect.VongTronBungRa;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.stream.Collectors;

public class UHonDeoBam extends Skill {

    public UHonDeoBam(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast);
    }


    @Override
    public void use(Player caster) {
        double radius = 5.0; // Bán kính để tìm LivingEntity
        int duration = 100; // Thời gian tồn tại (5 giây)

        // Lấy danh sách các LivingEntity trong bán kính
        List<LivingEntity> entitiesInRange = caster.getWorld().getLivingEntities().stream()
                .filter(entity -> entity.getLocation().distance(caster.getLocation()) <= radius && entity != caster)
                .collect(Collectors.toList());

        // Kích hoạt hàm VongTronBungRa
        VongTronBungRa.VongTronBungRa(caster, radius, 0.5, 150, 56, 44, 45, 0);

        // Tạo ArmorStand cho mỗi LivingEntity
        for (LivingEntity entity : entitiesInRange) {
            // Tạo ArmorStand
            ArmorStand armorStand = caster.getWorld().spawn(entity.getLocation().add(0, 10, 0), ArmorStand.class);
            armorStand.setVisible(false);
            armorStand.setGravity(false);

            // Tạo ItemStack mà ArmorStand sẽ đeo
            ItemStack itemStack = new ItemStack(Material.DIAMOND_SWORD);
            armorStand.getEquipment().setItemInHand(itemStack);

            // Tạo Runnable để ArmorStand bám theo LivingEntity
            new BukkitRunnable() {
                int ticks = 0;

                @Override
                public void run() {
                    if (ticks < duration) {
                        // Cập nhật vị trí của ArmorStand để bám theo LivingEntity
                        Location newLocation = entity.getLocation().add(0, 1, 0); // Đặt cao hơn LivingEntity một chút
                        armorStand.teleport(newLocation);
                        ticks++;
                    } else {
                        armorStand.remove(); // Xóa ArmorStand sau khi thời gian hết
                        cancel(); // Dừng runnable
                    }
                }
            }.runTaskTimer(Main.getPlugin(), 0, 1); // Thay 'Main.getPlugin()' bằng instance của plugin của bạn

            // Áp dụng hiệu ứng cho LivingEntity
            entity.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, duration, 1)); // Làm chậm
            entity.addPotionEffect(new PotionEffect(PotionEffectType.POISON, duration, 1)); // Dính độc
            entity.addPotionEffect(new PotionEffect(PotionEffectType.CONFUSION, duration, 1)); // Chóng mặt
            // Khóa kỹ năng của LivingEntity (tuỳ thuộc vào hệ thống kỹ năng của bạn)
            // Thêm logic ở đây để khóa kỹ năng cho entity
        }
    }

}
