package king.rpgtest.Class.BacThayPhaoSung.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerDataListener;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class PhaoHoaTien extends Skill {

    private final int damage = super.getDamage();
    private final int radius = 10; // Bán kính tìm kiếm LivingEntity
    private final Random random = new Random(); // Đối tượng để tạo ngẫu nhiên

    // Bộ chứa các ItemDisplay đang hoạt động để theo dõi và kiểm tra khi cần hủy Runnable
    private final Set<ItemDisplay> activeDisplays = new HashSet<>();

    // Các loại block mà ItemDisplay có thể bay xuyên qua

    public PhaoHoaTien(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }

    @Override
    public void use(Player caster) {
        Location startLocation = caster.getLocation().add(0, 2, 0); // Tạo ItemDisplay cao hơn caster 5 đơn vị
        Set<LivingEntity> targets = new HashSet<>();

        // Lấy tất cả các thực thể trong bán kính radius xung quanh caster
        for (Entity entity : caster.getNearbyEntities(radius, radius, radius)) {
            if (entity instanceof LivingEntity && entity != caster) {
                targets.add((LivingEntity) entity);
            }
        }

        // Tạo một ItemStack cho pháo hoa với CustomModelData 123
        ItemStack fireworkItem = new ItemStack(Material.PAPER);
        ItemMeta meta = fireworkItem.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("PhaoHoaTien");
            meta.setCustomModelData(123); // Thiết lập CustomModelData cho pháo hoa
            fireworkItem.setItemMeta(meta);
        }

        // Tạo một ItemDisplay cho mỗi LivingEntity và chạy BukkitRunnable để di chuyển
        for (LivingEntity target : targets) {
            ItemDisplay fireworkDisplay = caster.getWorld().spawn(startLocation, ItemDisplay.class);
            fireworkDisplay.setItemStack(fireworkItem);
            fireworkDisplay.setGravity(false); // Đảm bảo ItemDisplay không chịu ảnh hưởng của trọng lực
            fireworkDisplay.setPersistent(false); // Đảm bảo nó sẽ không tồn tại mãi mãi
            activeDisplays.add(fireworkDisplay); // Thêm vào danh sách hoạt động

            // Khởi động BukkitRunnable để cập nhật vị trí của ItemDisplay và kiểm tra va chạm
            new BukkitRunnable() {
                double t = 0; // Thời gian để điều khiển tốc độ di chuyển

                @Override
                public void run() {
                    // Kiểm tra nếu mục tiêu hoặc ItemDisplay đã bị xóa
                    if (fireworkDisplay.isDead() || target.isDead()) {
                        fireworkDisplay.remove();
                        activeDisplays.remove(fireworkDisplay); // Xóa khỏi danh sách hoạt động
                        if (activeDisplays.isEmpty()) { // Kiểm tra nếu tất cả ItemDisplay đã bị xóa
                            this.cancel(); // Hủy Runnable
                        }
                        return;
                    }

                    // Cập nhật vị trí của mục tiêu và tính hướng di chuyển mỗi vòng lặp
                    Vector direction = target.getLocation().toVector().subtract(fireworkDisplay.getLocation().toVector()).normalize().multiply(1.2); // Tăng hệ số lên 1.2

                    // Thêm hiệu ứng ngẫu nhiên vào quỹ đạo di chuyển
                    double randomYOffset = (random.nextDouble() - 0.5) * 0.2; // Giảm mức độ offset ngẫu nhiên trên trục Y
                    double randomXOffset = (random.nextDouble() - 0.5) * 0.1; // Giảm mức độ offset ngẫu nhiên trên trục X
                    double randomZOffset = (random.nextDouble() - 0.5) * 0.1; // Giảm mức độ offset ngẫu nhiên trên trục Z

                    Location loc = fireworkDisplay.getLocation();
                    loc.add(direction); // Di chuyển từng bước theo hướng chính
                    loc.add(randomXOffset, randomYOffset, randomZOffset); // Thêm di chuyển ngẫu nhiên
                    fireworkDisplay.teleport(loc);

                    // Tạo particle redstone ở phía sau ItemDisplay
                    Particle.DustOptions dustOptions = new Particle.DustOptions(Color.RED, 1.0F);
                    fireworkDisplay.getWorld().spawnParticle(Particle.REDSTONE, loc, 2, 0.1, 0.1, 0.1, dustOptions);

                    // Kiểm tra va chạm với block
                    Block block = loc.getBlock();
                    if (block.getType() != Material.AIR && !SkillManager.passThroughBlocks.contains(block.getType())) {
                        // Nổ nếu va chạm với block không nằm trong danh sách block bán trong suốt
                        target.getWorld().createExplosion(loc, 0, false, false); // Tạo hiệu ứng nổ
                        fireworkDisplay.remove(); // Xóa ItemDisplay
                        activeDisplays.remove(fireworkDisplay); // Xóa khỏi danh sách hoạt động
                        if (activeDisplays.isEmpty()) { // Kiểm tra nếu tất cả ItemDisplay đã bị xóa
                            this.cancel(); // Hủy Runnable
                        }
                        return;
                    }

                    // Kiểm tra nếu ItemDisplay đã đến gần mục tiêu
                    if (loc.distanceSquared(target.getLocation()) < 0.5) { // Sử dụng distanceSquared để tối ưu hóa
                        if (target instanceof Player && PlayerDataListener.phanDmg.contains(target.getUniqueId())) {
                            // Quay lại hướng người chơi nếu có phản đòn
                            Vector returnDirection = caster.getLocation().toVector().subtract(fireworkDisplay.getLocation().toVector()).normalize().multiply(0.5);

                            Location returnLocation = fireworkDisplay.getLocation();
                            returnLocation.add(returnDirection);
                            fireworkDisplay.teleport(returnLocation);

                            // Kiểm tra nếu đã quay về gần caster
                            if (loc.distance(caster.getLocation()) < 0.5) {
                                target.damage(damage, caster); // Gây sát thương cho mục tiêu
                                target.getWorld().createExplosion(target.getLocation(), 0, false, false); // Gây hiệu ứng nổ không phá hủy

                                // Xóa ItemDisplay và dừng task
                                fireworkDisplay.remove();
                                activeDisplays.remove(fireworkDisplay); // Xóa khỏi danh sách hoạt động
                                if (activeDisplays.isEmpty()) { // Kiểm tra nếu tất cả ItemDisplay đã bị xóa
                                    this.cancel(); // Hủy Runnable
                                }
                            }
                            return;
                        }

                        // Gây sát thương và hiệu ứng nổ nếu không có phản đòn
                        target.damage(damage, caster); // Gây sát thương cho mục tiêu
                        target.getWorld().createExplosion(target.getLocation(), 0, false, false); // Gây hiệu ứng nổ không phá hủy

                        // Xóa ItemDisplay và dừng task
                        fireworkDisplay.remove();
                        activeDisplays.remove(fireworkDisplay); // Xóa khỏi danh sách hoạt động
                        if (activeDisplays.isEmpty()) { // Kiểm tra nếu tất cả ItemDisplay đã bị xóa
                            this.cancel(); // Hủy Runnable
                        }
                    }

                    t += 0.5; // Cập nhật t cho quỹ đạo ngẫu nhiên
                }

            }.runTaskTimer(Main.getPlugin(), 0, 1);
        }
    }
}