package king.rpgtest.effect;

import king.rpgtest.Main;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class HinhThoi {
    public static void hinhThoi(Player player, String vitri, int size, int timeInSeconds) {
        // Tạo particles Redstone với màu đỏ
        Particle.DustOptions dust = new Particle.DustOptions(Color.RED, 0.5f); // Kích cỡ particle 0.5 (có thể điều chỉnh)

        // Lấy vị trí hiện tại của người chơi
        Location location = player.getLocation();

        switch (vitri.toLowerCase()) {
            case "lung":
                // Đặt particle phía sau lưng player
                Vector direction = player.getLocation().getDirection().normalize();
                location.add(direction.multiply(-1)); // Lùi ra phía sau lưng
                location.add(0, 1.5, 0); // Đặt particle ngang với lưng
                break;

            case "chan":
                // Đặt particle dưới chân player
                location.add(0, 0, 0); // Không thay đổi chiều cao
                break;

            default:
                // Nếu vị trí không hợp lệ, thoát khỏi hàm
                player.sendMessage("Vị trí không hợp lệ! Vui lòng chọn 'lung' hoặc 'chan'.");
                return;
        }

        // Tạo runnable để duy trì particles trong thời gian đã định
        new BukkitRunnable() {
            private int ticks = 0;
            private final int maxTicks = timeInSeconds * 20; // Chuyển đổi thời gian từ giây sang ticks (1 giây = 20 ticks)

            @Override
            public void run() {
                if (ticks >= maxTicks) {
                    cancel(); // Hủy runnable khi đã hết thời gian
                    return;
                }

                // Vẽ hình thoi với particles quanh vị trí đã xác định
                for (double x = -size; x <= size; x += 0.1) {
                    double z = (size - Math.abs(x)); // Hình thoi với đường chéo có độ dài size
                    player.getWorld().spawnParticle(Particle.REDSTONE, location.clone().add(x, 0, z), 1, dust); // Phía trên
                    player.getWorld().spawnParticle(Particle.REDSTONE, location.clone().add(x, 0, -z), 1, dust); // Phía dưới
                }

                ticks++; // Tăng số ticks đã trôi qua
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Chạy mỗi tick (1L = 1 tick)
    }
}
