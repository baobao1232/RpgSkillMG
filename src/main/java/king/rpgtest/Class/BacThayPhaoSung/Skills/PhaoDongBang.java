package king.rpgtest.Class.BacThayPhaoSung.Skills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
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
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PhaoDongBang extends Skill {

    // Lưu trữ trạng thái của các block đã biến thành băng

    public PhaoDongBang(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast);
    }
    private Map<Location, Material> originalBlocks = new HashMap<>();
    String name = super.getName();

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

    private void ThucHienSkill(Player player){
        List<Player> partyMembers = PartyManager.getPartyMembers(player);

        ItemStack displayItem = createCustomItem(Material.FIREWORK_STAR, 151519);
        Location spawnLocation = player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(1.5));
        ItemDisplay itemDisplay = (ItemDisplay) player.getWorld().spawn(spawnLocation, ItemDisplay.class);
        itemDisplay.setItemStack(displayItem);
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        int levelskill = playerData.getSkillLevel(name);

        int duraFreeze = levelskill + 1;
        // Thực hiện chuyển động của ItemDisplay
        Vector direction = player.getEyeLocation().getDirection().normalize().multiply(1.5);
        new BukkitRunnable() {
            @Override
            public void run() {
                deactivateSkill(player);
                if (PlayerDeathManager.isPlayerDead(player.getUniqueId())){
                    deactivateSkill(player);
                    itemDisplay.remove();
                    cancel();
                    return;
                }
                if (!itemDisplay.isValid()) {
                    deactivateSkill(player);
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
                    freezeGround(player, target, levelskill, duraFreeze); // Đóng băng tại vị trí của mục tiêu
                    target.setFreezeTicks(duraFreeze);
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

    private void freezeGround(Player player, LivingEntity target, int levelSkill, int duraFreeze) {

        Location location = target.getLocation();
        int radius = 3 * levelSkill;
        boolean[] hasFrozen = {false}; // Sử dụng mảng boolean để kiểm tra có block nào được đóng băng không
        // Lưu lại các block đã đóng băng và khôi phục sau thời gian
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
                    if (currentMaterial != Material.AIR && currentMaterial != Material.ICE && currentMaterial != Material.SNOW_BLOCK) {
                        // Lưu trạng thái block cũ
                        frozenBlocks.put(blockLocation.clone(), currentMaterial);
                        // Đổi thành băng
                        blockLocation.getBlock().setType(Material.ICE);
                        hasFrozen[0] = true; // Đã có block được đóng băng

                        // Hiệu ứng tuyết rơi trên từng block
                        Location snowLocation = blockLocation.clone().add(0, 1, 0); // Vị trí tuyết trên block băng
                        snowLocation.getWorld().spawnParticle(Particle.SNOW_SHOVEL, snowLocation, 10);
                        blockLocation.getWorld().playSound(blockLocation, Sound.BLOCK_GLASS_BREAK, 1.0f, 1.0f);
                    }
                }

                count++;
                // Dừng sau khi đã thực hiện một số lần nhất định (ví dụ 30 lần)
                if (count >= 40) {
                    this.cancel();
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Chạy mỗi 1 tick

        // Thêm hiệu ứng tuyết rơi từ từ trong toàn bộ khu vực
        new BukkitRunnable() {
            int ticksPassed = 0;

            @Override
            public void run() {
                // Tạo hiệu ứng tuyết rơi từ từ trên toàn bộ khu vực trong bán kính
                for (int x = -radius; x <= radius; x++) {
                    for (int z = -radius; z <= radius; z++) {
                        Location effectLocation = location.clone().add(x, 5, z); // Tạo tuyết từ cao xuống
                        effectLocation.getWorld().spawnParticle(Particle.SNOWFLAKE, effectLocation, 1, 0, -1, 0, 0.01); // Tạo hiệu ứng tuyết rơi từ từ
                    }
                }

                ticksPassed++;

                // Dừng lại sau khi đã chạy đủ thời gian
                if (ticksPassed >= duraFreeze) {
                    this.cancel();
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 10L); // Hiệu ứng chạy mỗi 10 ticks (~ nửa giây)

        // Đóng băng các LivingEntity trong bán kính
        if (target instanceof Player){
            Player targetPlayer = (Player) target;

            if (SkillManager.isTargetInParty(player, targetPlayer)){
                return;
            }

            targetPlayer.setFreezeTicks(duraFreeze * 20);
            if (Math.random() <= 0.3){
                SkillManager.applyFreeze(targetPlayer, duraFreeze);
            }
        }else{
            target.setFreezeTicks(duraFreeze * 20); // Đặt số ticks bị đóng băng
            // Mob dính hiệu ứng đóng băng 100%
            SkillManager.applyFreeze(target, duraFreeze);
        }

        for (Entity nearbyEntity : target.getNearbyEntities(radius, radius, radius)) {
            if (nearbyEntity instanceof LivingEntity nearbyLivingEntity && !nearbyEntity.equals(target)) {
                if (nearbyEntity instanceof Player && SkillManager.isTargetInParty(player, (LivingEntity) nearbyEntity)){
                    continue;
                }

                nearbyLivingEntity.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, duraFreeze * 20, 2)); // Slow cấp 2
            }
        }

        // Khôi phục lại block cũ và xóa tuyết sau thời gian đã chỉ định
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Map.Entry<Location, Material> entry : frozenBlocks.entrySet()) {
                    Location loc = entry.getKey();
                    Material material = entry.getValue();
                    loc.getBlock().setType(material);

                    Location snowLocation = loc.clone().add(0, 1, 0);
                    if (snowLocation.getBlock().getType() == Material.SNOW) {
                        snowLocation.getBlock().setType(Material.AIR);
                    }
                }
                frozenBlocks.clear();
            }
        }.runTaskLater(Main.getPlugin(), duraFreeze * 20L); // time * 20L để chuyển từ giây sang ticks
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
