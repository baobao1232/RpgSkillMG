package king.rpgtest.Class.BacThayPhaoSung.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataListener;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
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
    private final String name = super.getName();
    private final Random random = new Random(); // Đối tượng để tạo ngẫu nhiên

    // Bộ chứa các ItemDisplay đang hoạt động để theo dõi và kiểm tra khi cần hủy Runnable
    private final Set<ItemDisplay> activeDisplays = new HashSet<>();

    // Các loại block mà ItemDisplay có thể bay xuyên qua

    public PhaoHoaTien(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast);
    }

    @Override
    public void use(Player caster) {
        long timecast = 5000;
        if (!canActiveSkill(caster)) {
            caster.sendMessage(ChatColor.RED + "Bạn không thể sử dụng kỹ năng lúc này.");
            return;
        }

        activateSkill(caster);

        new CastHandler(
                getCast(),
                caster,
                () -> ThucHienSkill(caster),
                () -> deactivateSkill(caster),
                timecast
        ).start();
    }

    private void ThucHienSkill(Player caster){
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(caster.getUniqueId());
        int skillLevel = playerData.getSkillLevel(name);
        int radius = 3 * skillLevel;

        Location startLocation = caster.getLocation().add(0, 2, 0); // Vị trí bắt đầu, cách caster 2 đơn vị
        Set<LivingEntity> targets = new HashSet<>();

        // Lấy tất cả các thực thể trong bán kính radius xung quanh caster
        for (Entity entity : caster.getNearbyEntities(radius, radius, radius)) {
            if (entity instanceof LivingEntity && entity != caster) {
                if (SkillManager.isTargetInParty(caster, (LivingEntity) entity)) {
                    continue;
                }

                targets.add((LivingEntity) entity);
            }
        }

        // Tạo một ItemStack cho pháo hoa
        ItemStack fireworkItem = new ItemStack(Material.PAPER);
        ItemMeta meta = fireworkItem.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("PhaoHoaTien");
            meta.setCustomModelData(151519); // Thiết lập CustomModelData cho pháo hoa
            fireworkItem.setItemMeta(meta);
        }

        // Tạo một ItemDisplay cho mỗi LivingEntity và bắt đầu di chuyển
        for (LivingEntity target : targets) {
            ItemDisplay fireworkDisplay = caster.getWorld().spawn(startLocation, ItemDisplay.class);
            fireworkDisplay.setItemStack(fireworkItem);
            fireworkDisplay.setGravity(false); // Tắt trọng lực
            fireworkDisplay.setPersistent(false); // Đảm bảo nó không tồn tại mãi mãi
            activeDisplays.add(fireworkDisplay); // Thêm vào danh sách hiển thị

            int finaldmg = SkillManager.tinhDmgSkill(caster, damage, name, 1.8, target);

            new BukkitRunnable() {
                double t = 0; // Thời gian để điều khiển tốc độ
                boolean isRising = true; // Cờ kiểm tra xem nó đang bay lên hay di chuyển về phía mục tiêu
                double riseHeight = 5.0; // Chiều cao tối đa để bay lên
                Location initialLocation = fireworkDisplay.getLocation(); // Lưu lại vị trí ban đầu

                @Override
                public void run() {
                    // Nếu mục tiêu hoặc ItemDisplay đã bị xóa, hủy task
                    if (fireworkDisplay.isDead() || target.isDead()) {
                        deactivateSkill(caster);
                        fireworkDisplay.remove();
                        activeDisplays.remove(fireworkDisplay);
                        if (activeDisplays.isEmpty()) {
                            this.cancel();
                        }
                        return;
                    }

                    Location loc = fireworkDisplay.getLocation();

                    if (isRising) {
                        // Giai đoạn 1: Bay lên
                        loc.add(0, 0.3, 0); // Di chuyển lên
                        fireworkDisplay.teleport(loc); // Cập nhật lại vị trí của ItemDisplay
                        if (loc.getY() - initialLocation.getY() >= riseHeight) {
                            isRising = false; // Dừng bay lên khi đạt chiều cao mong muốn
                        }
                    } else {
                        // Giai đoạn 2: Di chuyển về phía mục tiêu
                        Vector direction = target.getLocation().toVector().subtract(loc.toVector()).normalize().multiply(1.3); // Di chuyển về phía mục tiêu
                        double randomYOffset = (random.nextDouble() - 0.5) * 0.2;
                        double randomXOffset = (random.nextDouble() - 0.5) * 0.1;
                        double randomZOffset = (random.nextDouble() - 0.5) * 0.1;

                        loc.add(direction); // Di chuyển về phía mục tiêu
                        loc.add(randomXOffset, randomYOffset, randomZOffset); // Thêm offset ngẫu nhiên
                        fireworkDisplay.teleport(loc); // Cập nhật lại vị trí của ItemDisplay

                        // Tạo hiệu ứng particle
                        Particle.DustOptions dustOptions = new Particle.DustOptions(Color.RED, 1.0F);
                        fireworkDisplay.getWorld().spawnParticle(Particle.REDSTONE, loc, 2, 0.1, 0.1, 0.1, dustOptions);

                        // Kiểm tra va chạm với block
                        Block block = loc.getBlock();
                        if (block.getType() != Material.AIR && !SkillManager.passThroughBlocks.contains(block.getType())) {
                            target.getWorld().createExplosion(loc, 0, false, false);
                            fireworkDisplay.remove();
                            activeDisplays.remove(fireworkDisplay);
                            if (activeDisplays.isEmpty()) {
                                this.cancel();
                            }
                            return;
                        }

                        // Kiểm tra nếu ItemDisplay đến gần mục tiêu
                        if (loc.distanceSquared(target.getLocation()) < 0.5) {
                            if (target instanceof Player && PlayerDataListener.phanDmg.contains(target.getUniqueId())) {
                                target.damage(finaldmg, caster);
                                target.getWorld().createExplosion(target.getLocation(), 0, false, false);
                                fireworkDisplay.remove();
                                activeDisplays.remove(fireworkDisplay);
                                if (activeDisplays.isEmpty()) {
                                    this.cancel();
                                }
                                return;
                            }

                            target.damage(finaldmg, caster);
                            target.getWorld().createExplosion(target.getLocation(), 0, false, false);
                            fireworkDisplay.remove();
                            activeDisplays.remove(fireworkDisplay);
                            if (activeDisplays.isEmpty()) {
                                this.cancel();
                            }
                        }
                    }

                    t += 0.5; // Cập nhật thời gian cho chuyển động ngẫu nhiên
                }
            }.runTaskTimer(Main.getPlugin(), 0, 1);
            deactivateSkill(caster);
        }
    }

}