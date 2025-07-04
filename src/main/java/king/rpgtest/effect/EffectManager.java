package king.rpgtest.effect;

import king.rpgtest.Main;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Random;

public class EffectManager {

    public static void HieuUngToaRa(Player nguoiChoi, Color mau) {
        Location viTriNguoiChoi = nguoiChoi.getLocation().add(0, 1.0, 0); // Vị trí gần đầu người chơi
        Particle.DustOptions hieuUngMau = new Particle.DustOptions(mau, 1.5F); // Cỡ hạt

        Random ngauNhien = new Random();
        for (int i = 0; i < 20; i++) { // Số lượng particles tỏa ra
            double lechX = (ngauNhien.nextDouble() * 2) - 1.0; // Lệch trái/phải
            double lechY = ngauNhien.nextDouble() * 0.5;       // Lệch cao lên một chút
            double lechZ = (ngauNhien.nextDouble() * 2) - 1.0; // Lệch trước/sau

            Location viTriHat = viTriNguoiChoi.clone().add(lechX, lechY, lechZ); // Vị trí hạt particle
            nguoiChoi.getWorld().spawnParticle(Particle.REDSTONE, viTriHat, 0, hieuUngMau); // Tạo particle
        }
    }

    public static void HieuUngChopParticlesXungQuanh(Player player, Color color, int soluong, double radius) {
        World world = player.getWorld();
        Location center = player.getLocation();
        Random random = new Random();

        new BukkitRunnable() {
            int ticks = 0;
            final int maxTicks = 5; // Hiệu ứng kéo dài khoảng 2 giây (40 ticks)

            @Override
            public void run() {
                if (ticks++ >= maxTicks || !player.isOnline()) {
                    cancel();
                    return;
                }

                for (int i = 0; i < soluong; i++) {
                    if (random.nextBoolean()) { // Ngẫu nhiên chớp chớp
                        double angle = random.nextDouble() * 2 * Math.PI;
                        double x = Math.cos(angle) * radius;
                        double z = Math.sin(angle) * radius;
                        double y = random.nextDouble() * 2; // Tăng chiều cao ngẫu nhiên một chút

                        Location loc = center.clone().add(x, y, z);

                        // Redstone particle với màu
                        Particle.DustOptions dustOptions = new Particle.DustOptions(color, 1.5F);
                        world.spawnParticle(Particle.REDSTONE, loc, 0, dustOptions);
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 5L); // Mỗi 5 ticks sẽ cập nhật hiệu ứng
    }

    public static void LapLanhXungQuanhPlayer(Player player, Color color, int soLuong) {
        World world = player.getWorld();
        Location center = player.getLocation().add(0, 1, 0); // Vị trí phát từ ngực người chơi
        Random random = new Random();

        double radius = 1.5; // Bán kính ngẫu nhiên quanh player

        for (int i = 0; i < soLuong; i++) {
            double angle = 2 * Math.PI * random.nextDouble();
            double distance = radius * random.nextDouble(); // Khoảng cách ngẫu nhiên từ 0 đến radius
            double x = Math.cos(angle) * distance;
            double z = Math.sin(angle) * distance;
            double y = (random.nextDouble() * 1.5) - 0.75; // Lên/xuống từ ngực người chơi

            Location loc = center.clone().add(x, y, z);

            Particle.DustOptions dust = new Particle.DustOptions(color, 1.5F);

            world.spawnParticle(Particle.REDSTONE, loc, 1, 0, 0, 0, 0, dust);
        }
    }

    public static void VongTronBungRa(Player player,Location loc, double radius, double vantoc, int soluong, Color color, int duration) {
        if (duration > 0) {
            VongTronBungRa.VongTronDuyTri(player, loc, radius, vantoc, soluong, color, duration);
        } else {
            VongTronBungRa.VongTronMotLan(player, loc, radius, vantoc, soluong, color);
        }
    }

    public static void VongTronThuLai(LivingEntity target, Location center, double startRadius, double speed, int particleCount, Color color) {
        if (center == null || center.getWorld() == null) return;

        Location fixedCenter = center.clone().add(0, 1, 0); // nâng lên 1 block để dễ thấy

        new BukkitRunnable() {
            double currentRadius = startRadius;

            @Override
            public void run() {
                if (!target.isValid() || currentRadius <= 0) {
                    cancel();
                    return;
                }

                for (int i = 0; i < particleCount; i++) {
                    double angle = (2 * Math.PI / particleCount) * i;
                    double x = currentRadius * Math.cos(angle);
                    double z = currentRadius * Math.sin(angle);

                    Location particleLocation = fixedCenter.clone().add(x, 0, z);

                    center.getWorld().spawnParticle(
                            Particle.REDSTONE,
                            particleLocation,
                            0,
                            new Particle.DustOptions(color, 1.0f)
                    );
                }

                currentRadius -= speed;
                if (currentRadius < 0) {
                    currentRadius = 0;
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 2L);
    }


}
