package king.rpgtest.Class.BacThayPhaoSung.Skills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PhaoDongBang extends Skill {

    // Lưu trữ trạng thái của các block đã biến thành băng
    private Map<Location, Material> originalBlocks = new HashMap<>();

    public PhaoDongBang(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }

    @Override
    public void use(Player player) {
        if (!canActiveSkill(player)) {
            player.sendMessage("Bạn đang sử dụng kỹ năng, vui lòng chờ");
            return;
        }

        activateSkill(player);
        List<Player> partyMembers = PartyManager.getPartyMembers(player);

        ItemStack displayItem = createCustomItem(Material.FIREWORK_STAR, 123456);
        Location spawnLocation = player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(1.5));
        ItemDisplay itemDisplay = (ItemDisplay) player.getWorld().spawn(spawnLocation, ItemDisplay.class);
        itemDisplay.setItemStack(displayItem);

        // Thực hiện chuyển động của ItemDisplay
        Vector direction = player.getEyeLocation().getDirection().normalize().multiply(1.0);
        new BukkitRunnable() {
            @Override
            public void run() {
                deactivateSkill(player);
                if (!itemDisplay.isValid() || player.isDead()) {
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                // Di chuyển ItemDisplay
                moveItem(itemDisplay, direction);

                // Tìm kiếm LivingEntity gần nhất
                LivingEntity target = findTarget(itemDisplay, player, partyMembers);
                if (target != null) {
//                    player.sendMessage("Đã trúng mục tiêu: " + target.getName());
                    fireGround(target.getLocation()); // Đóng băng tại vị trí của mục tiêu
                    itemDisplay.remove();
                    deactivateSkill(player);
                    cancel();
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L);
    }

    private LivingEntity findTarget(ItemDisplay itemDisplay, Player player, List<Player> partyMembers) {
        for (Entity entity : itemDisplay.getNearbyEntities(0.5, 0.5, 0.5)) {
            if (entity instanceof LivingEntity && !entity.equals(player)) {
                if (entity instanceof Player && partyMembers.contains(entity)) {
                    continue; // Bỏ qua các đồng đội
                }
                return (LivingEntity) entity; // Trả về LivingEntity đầu tiên trúng
            }
        }
        return null; // Không có mục tiêu nào
    }

    private void fireGround(Location location) {
        int radius = 5; // Bán kính đóng băng
        boolean[] hasFrozen = {false}; // Sử dụng mảng boolean để kiểm tra có block nào được đóng băng không

        // Lưu lại các block đã đóng băng và khôi phục sau 15 giây
        Map<Location, Material> frozenBlocks = new HashMap<>();

        // Tạo một hàm Runnable để đóng băng từng block
        new BukkitRunnable() {
            int count = 0; // Biến đếm số block đã đóng băng

            @Override
            public void run() {
                // Chọn ngẫu nhiên số lượng block để đóng băng (1, 2 hoặc 3)
                int blocksToFreeze = (int) (Math.random() * 3) + 1; // 1 đến 3 block

                for (int i = 0; i < blocksToFreeze; i++) {
                    // Chọn một vị trí ngẫu nhiên trong bán kính
                    int xOffset = (int) (Math.random() * (2 * radius + 1)) - radius; // Từ -radius đến radius
                    int zOffset = (int) (Math.random() * (2 * radius + 1)) - radius; // Từ -radius đến radius
                    Location blockLocation = location.clone().add(xOffset, -1, zOffset);

                    // Kiểm tra loại block hiện tại
                    Material currentMaterial = blockLocation.getBlock().getType();
                    if (currentMaterial != Material.AIR && currentMaterial != Material.MAGMA_BLOCK) {
                        // Lưu trạng thái block cũ
                        frozenBlocks.put(blockLocation.clone(), currentMaterial);
                        // Đổi thành magma
                        blockLocation.getBlock().setType(Material.MAGMA_BLOCK);
                        hasFrozen[0] = true; // Đã có block được đóng băng

                        // Thêm lửa lên block magma
                        Location fireLocation = blockLocation.clone().add(0, 1, 0); // Đặt lửa ở trên block magma
                        fireLocation.getBlock().setType(Material.FIRE); // Đặt lửa

                        // Hiệu ứng hạt (Particle) cho từng block
                        blockLocation.getWorld().spawnParticle(Particle.SNOWBALL, blockLocation, 50);
                        blockLocation.getWorld().playSound(blockLocation, Sound.BLOCK_GLASS_BREAK, 1.0f, 1.0f);
                    }
                }

                count++;
                // Dừng sau khi đã thực hiện một số lần nhất định (ví dụ 10 lần)
                if (count >= 30) {
                    this.cancel();
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Chạy mỗi 1 tick

        // Khôi phục lại block cũ sau 15 giây
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Map.Entry<Location, Material> entry : frozenBlocks.entrySet()) {
                    Location loc = entry.getKey();
                    Material material = entry.getValue();
                    // Khôi phục block mà không cần kiểm tra kiểu hiện tại
                    loc.getBlock().setType(material);

                    // Xóa lửa nếu có ở vị trí trên block
                    Location fireLocation = loc.clone().add(0, 1, 0);
                    if (fireLocation.getBlock().getType() == Material.FIRE) {
                        fireLocation.getBlock().setType(Material.AIR); // Xóa lửa
                    }
                }
                // Xóa tất cả các entry trong frozenBlocks sau khi đã khôi phục
                frozenBlocks.clear();
            }
        }.runTaskLater(Main.getPlugin(), 300L); // 300 ticks = 15 seconds

        // Kiểm tra có block nào đã được đóng băng hay không
//        if (!hasFrozen[0]) {
//            location.getWorld().getPlayers().forEach(p -> p.sendMessage("Không có block nào để đóng băng!"));
//        }
    }

    private ItemStack createCustomItem(Material material, int customModelData) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(customModelData);
            item.setItemMeta(meta);
        }
        return item;
    }

    private void moveItem(ItemDisplay itemDisplay, Vector direction) {
        Location currentLocation = itemDisplay.getLocation().add(direction);
        itemDisplay.teleport(currentLocation);
    }
}
