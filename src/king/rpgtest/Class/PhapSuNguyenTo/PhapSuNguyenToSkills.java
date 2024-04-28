package king.rpgtest.Class.PhapSuNguyenTo;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.effect.LamCham;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.concurrent.atomic.AtomicBoolean;

public class PhapSuNguyenToSkills extends Skill {
    private final LamCham lamCham = new LamCham();
    private static final Material WEAPON_TYPE = Material.WOODEN_SWORD;
    private static final int BASE_DAMAGE = 5;
    private final int damage = getDamage();
    private final int mana = getMana();
    public PhapSuNguyenToSkills(String name, int damage, int cooldown, int mana, String getClassPermission) {
        super(name, damage, cooldown, mana, getClassPermission);
    }

    @Override
    public void use(Player player) {
        // Thực hiện logic cụ thể cho kỹ năng pháp sư ở đây
        String name = getName();
        switch (name) {
            case "Vòng Quang Điện":
                vongQuangDien(player);
                break;
            case "Hoả Diễm Bạo Đạn":
                hoaDiemBaoDan(player);
                break;
            case "Băng Sương Tuyết Cầu":
                bangSuongTuyetCau(player);
                break;
            case "Ám Dạ Phi Ảnh":
                amDaPhiAnh(player);
                break;
            default:
                // Xử lý nếu tên kỹ năng không khớp với bất kỳ phương thức nào
                break;
        }
    }

    private void vongQuangDien(Player player) {
        int duration = 20 * 20; // 20 giây
        int radius = 1; // Bán kính của vòng particles
        int particlesCount = 20; // Số lượng particles tạo ra

        double[] angle = {0}; // Biến góc là một mảng chứa một double

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks >= duration) {
                    cancel();
                    return;
                }

                Location center = player.getLocation();
                World world = player.getWorld();

                for (int i = 0; i < particlesCount; i++) {
                    double radians = Math.toRadians(angle[0] + i * (360.0 / particlesCount));
                    double x = center.getX() + radius * Math.cos(radians);
                    double z = center.getZ() + radius * Math.sin(radians);

                    Location particleLocation = new Location(world, x, center.getY(), z);
                    world.spawnParticle(Particle.CRIT_MAGIC, particleLocation, 1);
                }

                // Gây sát thương cho các sinh vật trong bán kính vòng particles
                for (Entity entity : player.getNearbyEntities(radius, radius, radius)) {
                    if (entity instanceof LivingEntity && !(entity instanceof Player) && entity.getLocation().distance(center) <= radius) {
                        ((LivingEntity) entity).damage(damage); // Gây sát thương
                        Vector direction = entity.getLocation().toVector().subtract(center.toVector()).normalize().multiply(1.0);
                        direction.setY(0.8); // Hất ngược lên
                        entity.setVelocity(direction);
                    }
                }

                angle[0] += 10; // Tăng giá trị của góc để particles chạy quanh vòng
                ticks++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Lặp lại mỗi tick
    }

    private void hoaDiemBaoDan(Player player) {
        Location eyeLocation = player.getEyeLocation();
        Location standLocation = eyeLocation.clone().add(0,0,2);
        lamCham.SlowEffect(player, 20, 3);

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

    private void bangSuongTuyetCau(Player player) {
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

    private void amDaPhiAnh(Player caster) {
        // Lấy vị trí và hướng nhìn của người chơi
        Location eyeLocation = caster.getEyeLocation();
        Vector direction = eyeLocation.getDirection();

        // Lấy đối tượng gần nhất mà người chơi đang nhìn vào
        LivingEntity target = getNearestLivingEntity(caster, direction);

        if (target != null) {
            // Hất tung đối tượng lên
            target.setVelocity(new Vector(0, 1, 0)); // Điều chỉnh vector tùy theo độ mạnh muốn hất tung

            // Quay đối tượng xung quanh trục y (tạo hiệu ứng quay vòng)
            rotateEntityAroundAxis(target, caster.getLocation(), new Vector(0, 1, 0), Math.PI); // Góc quay 180 độ

            // Tạo hiệu ứng hạt particles xung quanh đối tượng
            attachParticlesToEntity(target);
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
