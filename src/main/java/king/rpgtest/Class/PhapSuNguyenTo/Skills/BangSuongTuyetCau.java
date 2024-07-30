package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.effect.LamCham;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.concurrent.atomic.AtomicBoolean;

public class BangSuongTuyetCau extends Skill {
    public BangSuongTuyetCau(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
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
        Location standLocation = eyeLocation.clone().add(0, 2, 0); // Đặt ArmorStand trên đầu người chơi

        // Tạo ArmorStand sau 1 giây
        Bukkit.getScheduler().runTaskLater(Main.getPlugin(), () -> {
            ArmorStand armorStand = (ArmorStand) player.getWorld().spawnEntity(standLocation, EntityType.ARMOR_STAND);
            armorStand.setArms(false);
            armorStand.setBasePlate(false);
            armorStand.setGravity(false);
            armorStand.setHelmet(new ItemStack(Material.ICE));
            player.setPassenger(armorStand);

            // Bắn cục Flame
            Vector direction = eyeLocation.getDirection();
            Location projectileLocation = eyeLocation.clone().add(direction.multiply(2)); // Đặt vị trí xuất phát của Flame
            Vector velocity = direction.multiply(0.5); // Tốc độ Flame

            // Sử dụng AtomicBoolean để lưu trữ trạng thái của Flame
            AtomicBoolean iceStopped = new AtomicBoolean(false);

            Bukkit.getScheduler().runTaskTimer(Main.getPlugin(), () -> {
                // Kiểm tra trạng thái của Flame
                if (iceStopped.get()) {
                    return; // Nếu Flame đã dừng, không cần thực hiện gì nữa
                }

                // Tạo hiệu ứng Flame xung quanh điểm bắn
                for (int i = 0; i < 10; i++) { // Tạo 10 hạt Flame xung quanh
                    double offsetX = (Math.random() - 0.5) * 0.5; // Tạo ngẫu nhiên offset trong khoảng -0.25 đến 0.25
                    double offsetY = (Math.random() - 0.5) * 0.5;
                    double offsetZ = (Math.random() - 0.5) * 0.5;
                    Location flameLocation = projectileLocation.clone().add(offsetX, offsetY, offsetZ);
                    player.getWorld().spawnParticle(Particle.SNOWBALL, flameLocation, 1, 0, 0, 0, 0);
                }

                // Tạo hiệu ứng Flame tại vị trí bắn
                player.getWorld().spawnParticle(Particle.SNOWBALL, projectileLocation, 5, 0.1, 0.1, 0.1, 0.05);

                // Kiểm tra va chạm với entity
                for (Entity entity : player.getWorld().getNearbyEntities(projectileLocation, 1, 1, 1)) {
                    if (entity instanceof LivingEntity && !entity.equals(player)) {
                        // Gây sát thương nếu va chạm với một sinh vật sống khác người chơi
                        ((LivingEntity) entity).damage(damage, player);
                        armorStand.remove(); // Xóa ArmorStand khi Flame gây sát thương
                        iceStopped.set(true); // Đặt trạng thái Flame dừng
                        if (Math.random() < 0.5) { // Xác suất 50%
                            Location entityLocation = entity.getLocation(); // Lấy vị trí của entity
                            int radius = 2; // Đặt bán kính là 2 (có thể điều chỉnh)

                            // Tạo block Ice bao phủ đối tượng
                            createCoveringIceBlocks(entityLocation, radius);

                            // Lập lịch xoá block Ice sau 3 giây
                            Bukkit.getScheduler().runTaskLater(Main.getPlugin(), () -> {
                                removeCoveringIceBlocks(entityLocation, radius);
                            }, 60L); // 20 ticks/s * 3s = 60 ticks
                        }

                        // Tạo hiệu ứng bùng nổ FLAME
                        explodeIce(projectileLocation);
                        return;
                    }
                }

                // Kiểm tra khoảng cách di chuyển của Flame
                double distance = projectileLocation.distance(eyeLocation);
                if (distance >= 10) {
                    armorStand.remove(); // Xóa ArmorStand nếu Flame đã bay quá 10m
                    iceStopped.set(true); // Đặt trạng thái Flame dừng
                    return;
                }

                // Di chuyển ice
                projectileLocation.add(velocity);

                // Kiểm tra va chạm với block
                if (projectileLocation.getBlock().getType().isSolid()) {
                    armorStand.remove(); // Xóa ArmorStand nếu Flame va chạm với block
                    iceStopped.set(true); // Đặt trạng thái Flame dừng
                    return;
                }
            }, 0L, 1L); // Lặp lại mỗi tick
        }, 20L); // Đợi 1 giây trước khi tạo ArmorStand và bắn Flame
    }

    private void explodeIce(Location location) {
        // Tạo hiệu ứng bùng nổ FLAME
        location.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, location, 1, 0, 0, 0, 0);
        location.getWorld().spawnParticle(Particle.SNOWBALL, location, 50, 0.5, 0.5, 0.5, 0.1);
        location.getWorld().playSound(location, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);
    }

    private void createCoveringIceBlocks(Location location, int radius) {
        World world = location.getWorld();
        int centerX = location.getBlockX();
        int centerY = location.getBlockY();
        int centerZ = location.getBlockZ();

        for (int x = centerX - radius; x <= centerX + radius; x++) {
            for (int y = centerY - radius; y <= centerY + radius; y++) {
                for (int z = centerZ - radius; z <= centerZ + radius; z++) {
                    Location blockLocation = new Location(world, x, y, z);
                    if (blockLocation.distanceSquared(location) <= radius * radius) {
                        if (blockLocation.getBlock().getType() == Material.AIR) {
                            blockLocation.getBlock().setType(Material.ICE);
                        }
                    }
                }
            }
        }
    }

    private void removeCoveringIceBlocks(Location location, int radius) {
        World world = location.getWorld();
        int centerX = location.getBlockX();
        int centerY = location.getBlockY();
        int centerZ = location.getBlockZ();

        for (int x = centerX - radius; x <= centerX + radius; x++) {
            for (int y = centerY - radius; y <= centerY + radius; y++) {
                for (int z = centerZ - radius; z <= centerZ + radius; z++) {
                    Location blockLocation = new Location(world, x, y, z);
                    if (blockLocation.getBlock().getType() == Material.ICE) {
                        blockLocation.getBlock().setType(Material.AIR);
                    }
                }
            }
        }
    }
}
