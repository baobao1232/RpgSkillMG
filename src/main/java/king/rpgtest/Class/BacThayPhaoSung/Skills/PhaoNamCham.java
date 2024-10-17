package king.rpgtest.Class.BacThayPhaoSung.Skills;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.Set;

public class PhaoNamCham extends Skill {
    public PhaoNamCham(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }

    private double distanceTravelled = 0; // Chuyển biến thành thuộc tính của lớp
    private final int time = 10; // Thời gian duy trì hiệu ứng (giây)

    @Override
    public void use(Player player) {
        if (!canActiveSkill(player)) {
            player.sendMessage("Bạn đang sử dụng kỹ năng, vui lòng chờ");
            return;
        }

        activateSkill(player);
        Location spawnLocation = player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(1.5));

        ItemDisplay itemDisplay = (ItemDisplay) player.getWorld().spawn(spawnLocation, ItemDisplay.class);
        itemDisplay.setItemStack(createCustomItem());

        Vector direction = player.getEyeLocation().getDirection().normalize().multiply(1.5);
        final double maxDistance = 10;

        new BukkitRunnable() {
            @Override
            public void run() {
                deactivateSkill(player);
                if (!itemDisplay.isValid() || player.isDead() || distanceTravelled >= maxDistance) {
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                // Di chuyển viên đạn
                moveItem(itemDisplay, direction);
                distanceTravelled += direction.length();
                Location itemLocation = itemDisplay.getLocation();

                // Kiểm tra va chạm với LivingEntity
                Set<LivingEntity> affectedEntities = new HashSet<>();
                for (Entity entity : itemDisplay.getNearbyEntities(1.0, 1.0, 1.0)) { // Kiểm tra vùng 1 khối xung quanh
                    if (entity instanceof LivingEntity && !entity.equals(player)) {

                        player.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, itemLocation, 1);
                        player.getWorld().playSound(itemLocation, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);
                        triggerSlowEffect(itemLocation, affectedEntities, player);
                        itemDisplay.remove();
                        cancel();
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 1L, 1L);
    }


    private ItemStack createCustomItem() {
        // Tạo vật phẩm tùy chỉnh (pháo)
        ItemStack item = new ItemStack(Material.FIREWORK_STAR);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(123456);
            item.setItemMeta(meta);
        }
        return item;
    }

    private void triggerSlowEffect(Location location, Set<LivingEntity> affectedEntities, Player player) {
        // Hiển thị particles tại vị trí viên pháo va chạm
        double radius = 5.0; // Đường kính vùng ảnh hưởng
        int particles = 30; // Số lượng particles hiển thị
        int particleDuration = time * 20; // Thời gian duy trì particles (ticks)

        // Vòng lặp để tạo particles theo thời gian
        new BukkitRunnable() {
            int ticksElapsed = 0;

            @Override
            public void run() {
                if (ticksElapsed >= particleDuration) {
                    cancel();
                    return;
                }

                // Tạo particles tại vị trí
                for (int i = 0; i < particles; i++) {
                    double angle = 2 * Math.PI * i / particles; // Tính toán góc
                    double x = radius * Math.cos(angle);
                    double z = radius * Math.sin(angle);
                    Location particleLocation = location.clone().add(x, -0.5, z); // Sử dụng yOffset

                    // Sử dụng particle REDSTONE
                    location.getWorld().spawnParticle(Particle.REDSTONE, particleLocation, 1, new Particle.DustOptions(Color.RED, 1)); // Tùy chọn particle dust
                }

                ticksElapsed++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Tạo particles mỗi tick

        // Tạo một hình tròn xung quanh vị trí để kiểm tra các LivingEntity
        for (Entity entity : location.getWorld().getEntities()) {
            if (entity instanceof LivingEntity && entity.getLocation().distance(location) <= radius && !entity.equals(player)) {
                // Áp dụng hiệu ứng làm chậm
                ((LivingEntity) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOW, time * 20, 3)); // Thời gian duy trì hiệu ứng
            }
        }

        // Phát âm thanh tại vị trí viên pháo va chạm
        location.getWorld().playSound(location, Sound.ENTITY_SLIME_JUMP, 1.0f, 1.0f);
    }

    private void moveItem(ItemDisplay itemDisplay, Vector direction) {
        Location currentLocation = itemDisplay.getLocation().add(direction);
        itemDisplay.teleport(currentLocation);
    }
}
