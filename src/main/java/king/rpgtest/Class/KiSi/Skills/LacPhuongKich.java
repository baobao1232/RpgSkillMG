package king.rpgtest.Class.KiSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class LacPhuongKich extends Skill {
    private final Random random = new Random();

    public LacPhuongKich(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }

    private final String name = super.getName();
    private final int damage = super.getDamage();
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

    private void ThucHienSkill(Player player){

        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        Integer skillLevel = playerData.getSkillLevel(name);

        int radius = Math.min(skillLevel * 2, 5); // Giới hạn bán kính tối đa là 5
        int blockCount = Math.min(radius * 3, 30); // Giới hạn số lượng khối tối đa là 15


        // Tạo hiệu ứng khi người chơi thực hiện động tác swing
        player.swingMainHand();
        SkillManager.itemdisplaySkill(player,null, Material.PAPER, 191100, 191107, 2, 0, -90, 0, 0);
        // Gọi hàm để tạo hiệu ứng động đất
        createEarthquakeEffect(player.getLocation(), radius, blockCount, player);
    }

    private void createEarthquakeEffect(Location center, int radius, int blockCount, Player player) {
        List<Block> affectedBlocks = new ArrayList<>();
        List<ItemDisplay> itemDisplays = new ArrayList<>();
        SkillManager.itemdisplaySkill(player, player.getLocation(), Material.PAPER, 2508, 2513,3,0,0,0,0);

        // Lấy các khối dưới đất trong bán kính
        for (int i = 0; i < blockCount; i++) {
            double x = random.nextDouble() * radius * 2 - radius;
            double z = random.nextDouble() * radius * 2 - radius;
            Location blockLocation = center.clone().add(x, -1, z); // Lấy vị trí khối dưới đất

            // Kiểm tra khối có phải là một khối hợp lệ không
            Block block = blockLocation.getBlock();
            if (!block.isEmpty() && block.getType().isSolid()) {
                affectedBlocks.add(block);

                // Tạo ItemDisplay cho hiệu ứng khối nhảy
                ItemStack itemStack = new ItemStack(block.getType());
                ItemDisplay itemDisplay = (ItemDisplay) block.getWorld().spawnEntity(block.getLocation().clone().add(0.5, 0.5, 0.5), EntityType.ITEM_DISPLAY);
                itemDisplay.setItemStack(itemStack);
                itemDisplays.add(itemDisplay);
            }
        }

        // Gây sát thương và hất tung các LivingEntity trong bán kính
        for (Entity entity : center.getWorld().getNearbyEntities(center, radius, radius, radius)) {
            if (!(entity instanceof LivingEntity target)) continue;
            if (target instanceof ArmorStand) continue;
            if (target.equals(player)) continue;

            DamageSystem.dealDamage(player, target, damage, true, false, 1.5);

            target.setVelocity(target.getVelocity().add(new Vector(0, 1, 0)));
        }


        deactivateSkill(player);

        // Tạo hiệu ứng nhảy cho tất cả các ItemDisplay trong một BukkitRunnable
        new BukkitRunnable() {
            double t = 0;
            double ySpeed = 0.2; // Tốc độ block nhảy lên

            @Override
            public void run() {
                if (t > 20) { // Sau 20 ticks (1 giây), block sẽ rơi xuống và hiệu ứng kết thúc
                    for (ItemDisplay display : itemDisplays) {
                        // Tạo hiệu ứng nổ tại vị trí ItemDisplay
//                        Location explosionLocation = display.getLocation();
//                        explosionLocation.getWorld().createExplosion(explosionLocation, 0, false, false); // Tạo hiệu ứng nổ nhỏ
                        display.remove(); // Xóa tất cả ItemDisplay
                    }
                    cancel(); // Dừng BukkitRunnable
                    return;
                }

                // Di chuyển tất cả các ItemDisplay lên trên
                for (ItemDisplay display : itemDisplays) {
                    Location loc = display.getLocation();
                    loc.add(0, ySpeed, 0); // Di chuyển block lên
                    display.teleport(loc); // Cập nhật vị trí của ItemDisplay
                }

                ySpeed -= 0.02; // Giảm tốc độ để tạo hiệu ứng rơi dần
                t++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Chạy mỗi tick
    }
}
