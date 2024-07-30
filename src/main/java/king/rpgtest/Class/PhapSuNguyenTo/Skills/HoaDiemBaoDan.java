package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.effect.LamCham;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;

import java.util.concurrent.atomic.AtomicBoolean;

public class HoaDiemBaoDan extends Skill {

    public HoaDiemBaoDan(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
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

    public void use(Player player) {
        Location eyeLocation = player.getEyeLocation();
        Location standLocation = eyeLocation.clone().add(0,0,2);
        LamCham.SlowEffect(player, 20, 3);

        // Tạo ArmorStand sau 1 giây
        Bukkit.getScheduler().runTaskLater(Main.getPlugin(), () -> {
            ArmorStand armorStand = (ArmorStand) player.getWorld().spawnEntity(standLocation, EntityType.ARMOR_STAND);
            armorStand.setArms(false);
            armorStand.setBasePlate(false);
            armorStand.setGravity(false);
            armorStand.setInvisible(true);

            ItemStack paper = new ItemStack(Material.PAPER);
            ItemMeta meta = paper.getItemMeta();
            meta.setCustomModelData(1);
            paper.setItemMeta(meta);
            armorStand.setHelmet(new ItemStack(paper));

            // Bắn cục Flame
            Vector direction = eyeLocation.getDirection();
            Location projectileLocation = eyeLocation.clone().add(direction.multiply(2)); // Đặt vị trí xuất phát của Flame
            Vector velocity = direction.multiply(0.5); // Tốc độ Flame

            // Sử dụng AtomicBoolean để lưu trữ trạng thái của Flame
            AtomicBoolean flameStopped = new AtomicBoolean(false);

            Bukkit.getScheduler().runTaskTimer(Main.getPlugin(), () -> {
                // Kiểm tra trạng thái của Flame
                if (flameStopped.get()) {
                    return; // Nếu Flame đã dừng, không cần thực hiện gì nữa
                }

                // Tạo hiệu ứng Flame xung quanh điểm bắn
                for (int i = 0; i < 10; i++) { // Tạo 10 hạt Flame xung quanh
                    double offsetX = (Math.random() - 0.5) * 0.5; // Tạo ngẫu nhiên offset trong khoảng -0.25 đến 0.25
                    double offsetY = (Math.random() - 0.5) * 0.5;
                    double offsetZ = (Math.random() - 0.5) * 0.5;
                    Location flameLocation = projectileLocation.clone().add(offsetX, offsetY, offsetZ);
                    player.getWorld().spawnParticle(Particle.FLAME, flameLocation, 1, 0, 0, 0, 0);
                }

                // Tạo hiệu ứng Flame tại vị trí bắn
                player.getWorld().spawnParticle(Particle.FLAME, projectileLocation, 5, 0.1, 0.1, 0.1, 0.05);

                // Kiểm tra va chạm với entity
                for (Entity entity : player.getWorld().getNearbyEntities(projectileLocation, 1, 1, 1)) {
                    if (entity instanceof LivingEntity && !entity.equals(player)) {
                        // Gây sát thương nếu va chạm với một sinh vật sống khác người chơi
                        ((LivingEntity) entity).damage(damage, player);
                        armorStand.remove(); // Xóa ArmorStand khi Flame gây sát thương
                        flameStopped.set(true); // Đặt trạng thái Flame dừng
                        // Tạo hiệu ứng bùng nổ FLAME
                        explodeFlame(projectileLocation);
                        return;
                    }
                }

                // Kiểm tra khoảng cách di chuyển của Flame
                double distance = projectileLocation.distance(eyeLocation);
                if (distance >= 15) {
                    armorStand.remove(); // Xóa ArmorStand nếu Flame đã bay quá 10m
                    flameStopped.set(true); // Đặt trạng thái Flame dừng
                    return;
                }

                // Di chuyển Flame
                projectileLocation.add(velocity);

                // Kiểm tra va chạm với block
                if (projectileLocation.getBlock().getType().isSolid()) {
                    armorStand.remove(); // Xóa ArmorStand nếu Flame va chạm với block
                    flameStopped.set(true); // Đặt trạng thái Flame dừng
                    return;
                }
            }, 0L, 1L); // Lặp lại mỗi tick
        }, 20L); // Đợi 1 giây trước khi tạo ArmorStand và bắn Flame
    }

    private void explodeFlame(Location location) {
        // Tạo hiệu ứng bùng nổ FLAME
        location.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, location, 1, 0, 0, 0, 0);
        location.getWorld().spawnParticle(Particle.FLAME, location, 50, 0.5, 0.5, 0.5, 0.1);
        location.getWorld().playSound(location, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);
    }
}
