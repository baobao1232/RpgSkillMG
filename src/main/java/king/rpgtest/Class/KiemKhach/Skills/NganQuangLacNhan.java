package king.rpgtest.Class.KiemKhach.Skills;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.effect.SwordSlashEffect;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public class NganQuangLacNhan extends Skill {

    public NganQuangLacNhan(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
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

    @Override
    public void use(Player player) {
        if (!canActiveSkill(player)) {
            player.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        activateSkill(player);

        // Kiểm tra xem người chơi có đang ở trên không
        if (player.isOnGround()) {
            // Tạo hiệu ứng nhảy lên
            player.setVelocity(player.getVelocity().setY(0.5)); // Đẩy người chơi nhảy lên
            //player.sendMessage(ChatColor.YELLOW + "Bạn đã nhảy lên! Kích hoạt kỹ năng...");

            // Đợi một khoảng thời gian ngắn rồi kích hoạt kỹ năng
            new BukkitRunnable() {
                @Override
                public void run() {
                    kichhoat(player); // Kích hoạt kỹ năng
                }
            }.runTaskLater(Main.getPlugin(), 10); // Kích hoạt kỹ năng sau 10 ticks (0.5 giây)
        } else {
            // Nếu người chơi đang trên không trung, kích hoạt kỹ năng ngay lập tức
            kichhoat(player); // Kích hoạt kỹ năng
        }
    }

    private void kichhoat(Player player) {
        double range = 5.0;
        double damage = 5.0; // Đặt mức sát thương mong muốn
        List<Entity> nearbyEntities = player.getNearbyEntities(range, range, range);
        double radius = 5.0;
        int particleCount = 100;
        Particle particleType = Particle.CRIT;

        // Tạo hiệu ứng chém kiếm
        SwordSlashEffect.createSwordSlashEffect(player, radius, particleCount, particleType);

        // Gây sát thương cho các thực thể trong phạm vi
        for (Entity entity : nearbyEntities) {
            if (entity instanceof LivingEntity && entity != player) {
                LivingEntity livingEntity = (LivingEntity) entity;

                // Gây sát thương
                player.swingMainHand();

                // In ra HP hiện tại của thực thể trước khi gây sát thương
                double currentHealth = livingEntity.getHealth();
                livingEntity.damage(damage);
            }
        }


        // Thông báo nếu không có mục tiêu trong phạm vi
        if (nearbyEntities.isEmpty()) {
            player.sendMessage(ChatColor.YELLOW + "Không có mục tiêu nào trong phạm vi của kỹ năng này.");
        }

        // Hạ người chơi xuống đất bằng cách đặt lại vận tốc Y
        player.setVelocity(player.getVelocity().setY(-1)); // Đẩy người chơi xuống đất nhanh hơn

        // Đợi một khoảng thời gian để chắc chắn người chơi đã đáp xuống đất
        new BukkitRunnable() {
            @Override
            public void run() {
                createLandingDustEffect(player);
                deactivateSkill(player);
            }
        }.runTaskLater(Main.getPlugin(), 5); // Kích hoạt sau 1 tick
    }

    private void createLandingDustEffect(Player player) {
        Location playerLocation = player.getLocation();
        World world = player.getWorld();

        // Tạo hiệu ứng nổ tại vị trí người chơi đáp
        world.createExplosion(playerLocation, 0, false, false); // Nổ không gây sát thương hoặc phá hủy block

        // Vòng lặp để tạo hiệu ứng block nứt xung quanh người chơi
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                // Lấy block hiện tại
                Block block = playerLocation.clone().add(x, -1, z).getBlock();

                // Kiểm tra xem block có phải là solid block không
                if (!block.isEmpty() && block.getType().isSolid()) {
                    // Tạo hiệu ứng BLOCK_CRACK với block dưới chân
                    for (int i = 0; i < 10; i++) { // Số lượng particles
                        // Tạo vị trí ngay trên block để tạo hiệu ứng nứt
                        Location particleLocation = block.getLocation().clone().add(
                                Math.random() - 0.5, // Vị trí ngẫu nhiên x
                                0.5, // Vị trí bay lên một chút
                                Math.random() - 0.5 // Vị trí ngẫu nhiên z
                        );

                        // Tạo hiệu ứng block nứt
                        world.spawnParticle(
                                Particle.BLOCK_CRACK, // Loại particle
                                particleLocation, // Vị trí particle
                                1, // Số lượng mỗi lần sinh ra
                                0, 0, 0, // Không có tốc độ bay
                                block.getBlockData() // Lấy thông tin block để tạo particle đúng loại
                        );
                    }
                }
            }
        }
    }



}
