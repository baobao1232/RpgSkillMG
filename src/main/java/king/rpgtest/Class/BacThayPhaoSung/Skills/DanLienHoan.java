package king.rpgtest.Class.BacThayPhaoSung.Skills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Bukkit;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.List;

public class DanLienHoan extends Skill {
    // bắn liên tục ra như galing gun về hướng mặt player
    public DanLienHoan(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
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
        int numBullets = level * 3; // Số đạn sẽ bằng level của skill * 5
        double maxDistance = 10.0; // Đạn bay tối đa 10m
        double bulletSpeed = 2.0; // Tốc độ bay của đạn (có thể điều chỉnh)

        // Tạo ItemStack cho đạn với CustomModelData
        ItemStack bulletItem = new ItemStack(Material.PAPER);
        ItemMeta meta = bulletItem.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(123456); // CustomModelData cho item
            bulletItem.setItemMeta(meta);
        }

        List<Player> partyMembers = PartyManager.getPartyMembers(player);

        new BukkitRunnable() {
            int count = 0;

            @Override
            public void run() {
                if (count >= numBullets) {
                    cancel(); // Dừng khi đã bắn đủ số đạn
                    return;
                }

                // Lấy vị trí tay phải của người chơi
                Location eyeLocation = player.getEyeLocation();
                Vector direction = eyeLocation.getDirection().normalize().multiply(bulletSpeed); // Tăng tốc độ tại đây

                // Tính toán vector tay phải
                Vector right = direction.clone().crossProduct(new Vector(0, 1, 0)).normalize().multiply(0.5); // Điều chỉnh khoảng cách

                // Lấy vị trí tay phải với độ lệch ngẫu nhiên
                double randomXOffset = (Math.random() - 0.5) * 0.5; // Độ lệch ngẫu nhiên trong khoảng -0.25 đến 0.25
                double randomYOffset = (Math.random() - 0.5) * 0.5;
                double randomZOffset = (Math.random() - 0.5) * 0.5;
                Location bulletSpawnLoc = eyeLocation.clone().add(right).add(randomXOffset, randomYOffset, randomZOffset);

                // Spawn ItemDisplay ở vị trí đã điều chỉnh
                ItemDisplay bullet = (ItemDisplay) player.getWorld().spawn(bulletSpawnLoc, ItemDisplay.class);
                bullet.setItemStack(bulletItem); // Đặt item với CustomModelData làm đạn
                bullet.setGravity(false); // Tắt trọng lực nếu muốn đạn bay thẳng

                // Đặt hướng bay cho đạn
                new BukkitRunnable() {
                    double distanceTravelled = 0;

                    @Override
                    public void run() {
                        // Cập nhật vị trí đạn
                        bullet.teleport(bullet.getLocation().add(direction));

                        // Kiểm tra va chạm bằng ray trace
                        RayTraceResult result = bullet.getWorld().rayTrace(bullet.getLocation(), direction, 0.5, FluidCollisionMode.NEVER, true, 0.5, entity -> entity instanceof LivingEntity && entity != player);

                        if (result != null) {
                            if (result.getHitEntity() instanceof LivingEntity) {
                                LivingEntity hitEntity = (LivingEntity) result.getHitEntity();

                                // Kiểm tra nếu hitEntity là thành viên trong party
                                if (hitEntity instanceof Player && partyMembers.contains((Player) hitEntity)) {
                                    // Nếu là thành viên trong party, bỏ qua va chạm và tiếp tục bay
                                    return;
                                }

                                // Nếu va chạm với thực thể không phải thành viên trong party
                                hitEntity.damage(damage); // Gây sát thương
                                bullet.getWorld().createExplosion(bullet.getLocation(), 0, false); // Tạo hiệu ứng nổ (chỉ hình ảnh, không phá hủy block)
                                bullet.remove(); // Xóa đạn sau va chạm
                                cancel();
                            } else if (result.getHitBlock() != null) {
                                // Nếu va chạm với block
                                bullet.getWorld().createExplosion(bullet.getLocation(), 0, false); // Tạo hiệu ứng nổ (chỉ hình ảnh, không phá hủy block)
                                bullet.remove(); // Xóa đạn
                                cancel();
                            }
                        }

                        // Kiểm tra nếu đã bay hết 10m
                        distanceTravelled += 0.5; // Mỗi bước ray trace đi 0.5m
                        if (distanceTravelled >= maxDistance) {
                            bullet.remove(); // Xóa đạn khi hết tầm
                            cancel();
                        }
                    }
                }.runTaskTimer(Main.getPlugin(), 0, 1); // Chạy task kiểm tra va chạm mỗi tick

                count++;
            }
        }.runTaskTimer(Main.getPlugin(), 0, 2); // Lặp lại task mỗi 2 ticks để bắn liên tục
    }

}
