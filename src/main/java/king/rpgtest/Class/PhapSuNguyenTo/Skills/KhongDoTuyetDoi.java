package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import com.google.common.util.concurrent.AtomicDouble;
import king.rpgtest.Class.PhapSuNguyenTo.PhapSuNguyenToListener;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Buff.SkillEffects;
import king.rpgtest.SkillSystem.Buff.StatusEffect;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class KhongDoTuyetDoi extends Skill {

    public KhongDoTuyetDoi(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }
    private final String name = super.getName();

    @Override
    public void use(Player caster) {
        long timecast = 5000;
        if (!canActiveSkill(caster)) {
            caster.sendMessage(ChatColor.RED + "Bạn không thể sử dụng kỹ năng lúc này.");
            return;
        }

        activateSkill(caster);

        new CastHandler(
                this,
                getCast(),
                caster,
                () -> ThucHienSkill(caster),
                () -> deactivateSkill(caster),
                timecast
        ).start();
    }

    private void ThucHienSkill(Player caster){

        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        int levelSkill = playerData.getSkillLevel(name);
        int radius = (levelSkill == 1)? 2: (levelSkill == 2)? 4: (levelSkill == 4)? 5: (levelSkill == 6)? 7: 2;
        int dura = (levelSkill == 1)? 1:
                (levelSkill == 2)? 2:
                        (levelSkill == 3)? 3:
                                (levelSkill == 4)? 4:
                                        (levelSkill == 5)? 5:
                                                (levelSkill == 6)? 6: 1;
        ItemStack displayItem = createCustomItem(Material.PAPER, 1311001);
        Location spawnLocation = caster.getEyeLocation().add(caster.getEyeLocation().getDirection().multiply(1.5));
        ItemDisplay itemDisplay = (ItemDisplay) caster.getWorld().spawn(spawnLocation, ItemDisplay.class);
        itemDisplay.setItemStack(displayItem);

        Vector direction = caster.getEyeLocation().getDirection().normalize().multiply(1.5);
        AtomicDouble distanceTraveled = new AtomicDouble(0); // Theo dõi khoảng cách đã bay

        new BukkitRunnable() {
            @Override
            public void run() {
                deactivateSkill(caster);

                // Kiểm tra nếu itemDisplay không còn hợp lệ hoặc caster đã chết
                if (!itemDisplay.isValid() || caster.isDead()) {
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                // Cập nhật vị trí của itemDisplay
                Location currentLocation = itemDisplay.getLocation();
                itemDisplay.setVelocity(direction);
                itemDisplay.teleport(currentLocation.add(direction));

                // Tính toán và cập nhật khoảng cách đã bay
                distanceTraveled.addAndGet(direction.length());

                // Nếu vượt quá 15m, xóa itemDisplay và hủy Runnable
                if (distanceTraveled.get() > 15) {
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                // Kiểm tra va chạm với LivingEntity
                for (Entity entity : itemDisplay.getNearbyEntities(0.5, 0.5, 0.5)) {
                    if (entity instanceof LivingEntity && entity != caster) {
                        LivingEntity target = (LivingEntity) entity;

                        // Áp dụng hiệu ứng đóng băng
                        StatusEffect.apply(target,dura, SkillEffects.FREEZE);
                        // Thay block dưới chân mục tiêu thành băng ngẫu nhiên
                        replaceGroundBlocksRandomly(target.getLocation(), Material.ICE, radius, dura);

                        itemDisplay.remove(); // Xóa itemDisplay
                        cancel();
                        return;
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Thực hiện mỗi tick
    }

    private void replaceGroundBlocksRandomly(Location targetLocation, Material replaceMaterial, int radius, int durationSeconds) {
        World world = targetLocation.getWorld();
        if (world == null) return;

        Map<Location, Material> originalBlocks = new HashMap<>(); // Lưu trạng thái ban đầu của block
        Random random = new Random(); // Tạo đối tượng Random

        // Lấy vị trí mặt đất dưới chân mục tiêu
        Location center = targetLocation.clone();
        center.setY(center.getY() - 1); // Lấy block ngay dưới chân mục tiêu

        // Thay thế block ngẫu nhiên trong bán kính
        for (int i = 0; i < radius * radius * 4; i++) { // Số lượng block tỉ lệ với bán kính
            // Tạo tọa độ ngẫu nhiên trong bán kính
            double angle = random.nextDouble() * 2 * Math.PI; // Góc ngẫu nhiên
            double distance = random.nextDouble() * radius; // Khoảng cách ngẫu nhiên
            double x = Math.cos(angle) * distance;
            double z = Math.sin(angle) * distance;

            // Tính vị trí block
            Location blockLocation = center.clone().add(x, 0, z).getBlock().getLocation();

            // Lưu block ban đầu nếu chưa lưu
            if (!originalBlocks.containsKey(blockLocation)) {
                originalBlocks.put(blockLocation, blockLocation.getBlock().getType());
            }

            // Thay thế block bằng vật liệu (nếu block không phải là không khí)
            if (blockLocation.getBlock().getType() != Material.AIR) {
                blockLocation.getBlock().setType(replaceMaterial);
            }
        }

        // Duy trì particles tại các block thay thế
        new BukkitRunnable() {
            @Override
            public void run() {
                if (originalBlocks.isEmpty()) {
                    cancel(); // Dừng nếu không còn block để xử lý
                    return;
                }

                // Tạo particles trên các block đã thay thế
                for (Location blockLocation : originalBlocks.keySet()) {
                    Particle.DustOptions dustOptions = new Particle.DustOptions(PhapSuNguyenToListener.phapsu_Color, 0.5F); // Particles Redstone màu đỏ
                    Location particleLocation = blockLocation.clone().add(0.5, 1, 0.5); // Dịch lên trên block
                    world.spawnParticle(Particle.REDSTONE, particleLocation, 3, 0.2, 0.2, 0.2, dustOptions); // Phát particles
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 10L); // Cập nhật particles mỗi 10 tick

        // Khôi phục block sau durationSeconds
        new BukkitRunnable() {
            @Override
            public void run() {
                // Khôi phục block về trạng thái ban đầu
                for (Map.Entry<Location, Material> entry : originalBlocks.entrySet()) {
                    Location location = entry.getKey();
                    Material originalMaterial = entry.getValue();
                    location.getBlock().setType(originalMaterial);
                }

                // Xóa dữ liệu block đã khôi phục
                originalBlocks.clear();
            }
        }.runTaskLater(Main.getPlugin(), durationSeconds * 20L); // Sau durationSeconds giây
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
}
