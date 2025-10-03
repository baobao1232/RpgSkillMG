package king.rpgtest.Class.XaThu.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class TrongLucTien extends Skill {
    public TrongLucTien(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }

    private double distanceTravelled = 0; // Chuyển biến thành thuộc tính của lớp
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

    private void ThucHienSkill(Player player){
        Location spawnLocation = player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(1.5));

        ItemDisplay itemDisplay = (ItemDisplay) player.getWorld().spawn(spawnLocation, ItemDisplay.class);
        itemDisplay.setItemStack(createCustomItem());

        Vector direction = player.getEyeLocation().getDirection().normalize().multiply(1.5);
         

        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        int skillLevel = playerData.getSkillLevel(name);

        final double maxDistance = skillLevel + 3;
        new BukkitRunnable() {
            @Override
            public void run() {
                deactivateSkill(player);
                if (!itemDisplay.isValid() || player.isDead() || distanceTravelled >= maxDistance) {
                    deactivateSkill(player);
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                if (PlayerDeathManager.isPlayerDead(player.getUniqueId())){
                    deactivateSkill(player);
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                // Di chuyển viên đạn
                moveItem(itemDisplay, direction);
                distanceTravelled += direction.length();
                Location itemLocation = itemDisplay.getLocation();

                // Kiểm tra va chạm với LivingEntity
                Set<LivingEntity> affectedEntities = new HashSet<>();
                for (Entity entity : itemDisplay.getNearbyEntities(1.0, 1.0, 1.0)) { // Kiểm tra vùng 1 khối xung quanh
                    if (entity instanceof LivingEntity target && !(entity instanceof ArmorStand) && !entity.equals(player)) {

                        if(SkillManager.isTargetInParty(player, target)){
                            continue;
                        }
                        SkillManager.itemdisplaySkill(target, null, Material.PAPER, 2494, 2499, skillLevel, 90,0,0,0);
                        player.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, itemLocation, 1);
                        player.getWorld().playSound(itemLocation, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);
                        triggerSlowEffect(itemLocation, affectedEntities, player, skillLevel);
                        itemDisplay.remove();
                        cancel();
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 1L, 1L);
        deactivateSkill(player);
    }


    private ItemStack createCustomItem() {
        // Tạo vật phẩm tùy chỉnh (pháo)
        ItemStack item = new ItemStack(Material.FIREWORK_STAR);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(90106);
            item.setItemMeta(meta);
        }
        return item;
    }

    private void triggerSlowEffect(Location location, Set<LivingEntity> affectedEntities, Player player, int levelSkill) {

        // Hiển thị particles tại vị trí viên pháo va chạm
        double radius = 2.0 * levelSkill; // Đường kính vùng ảnh hưởng
        int particles = 30; // Số lượng particles hiển thị
        int time = levelSkill + 1;
        int particleDuration = time * 20; // Thời gian duy trì particles (ticks)

        // Vòng lặp để tạo particles theo thời gian
        new BukkitRunnable() {
            int ticksElapsed = 0;

            @Override
            public void run() {
                if (ticksElapsed >= particleDuration) {
                    cancel();
                    return;
                }

                // Tạo particles tại vị trí
                for (int i = 0; i < particles; i++) {
                    double angle = 2 * Math.PI * i / particles; // Tính toán góc
                    double x = radius * Math.cos(angle);
                    double z = radius * Math.sin(angle);
                    Location particleLocation = location.clone().add(x, -0.5, z); // Sử dụng yOffset

                    // Sử dụng particle REDSTONE
                    location.getWorld().spawnParticle(Particle.REDSTONE, particleLocation, 1, new Particle.DustOptions(Color.RED, 1)); // Tùy chọn particle dust
                }

                ticksElapsed++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Tạo particles mỗi tick

        // Tạo một hình tròn xung quanh vị trí
        for (Entity entity : location.getWorld().getEntities()) {
            if (entity instanceof LivingEntity && entity.getLocation().distance(location) <= radius && !entity.equals(player)) {
                // Áp dụng hiệu ứng làm chậm
                ((LivingEntity) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOW, time * 20, 3)); // Thời gian duy trì hiệu ứng
            }
        }

        new BukkitRunnable() {
            int ticksElapsed = 0; // Theo dõi thời gian đã trôi qua

            @Override
            public void run() {
                if (ticksElapsed >= particleDuration) {
                    cancel();
                    return;
                }

                // Thêm hạt ngẫu nhiên trong vòng tròn
                int particleCount = 10; // Số lượng hạt bạn muốn tạo mỗi lần
                for (int i = 0; i < particleCount; i++) {
                    double xOffset = (Math.random() * 2 - 1) * radius; // Tọa độ X ngẫu nhiên
                    double zOffset = (Math.random() * 2 - 1) * radius; // Tọa độ Z ngẫu nhiên

                    // Kiểm tra xem điểm có nằm trong vòng tròn không
                    if (xOffset * xOffset + zOffset * zOffset <= radius * radius) {
                        Location particleLocation = location.clone().add(xOffset, 0, zOffset); // Tọa độ của hạt

                        // Tạo hạt tại vị trí đã tính toán
                        location.getWorld().spawnParticle(Particle.REDSTONE, particleLocation, 0, new Particle.DustOptions(Color.RED, 1)); // Thay đổi loại hạt và màu sắc nếu cần
                    }
                }

                ticksElapsed++; // Tăng thời gian đã trôi qua
            }
        }.runTaskTimer(Main.getPlugin(), 0, 1L); // Tạo particles mỗi 5 ticks

        // Phát âm thanh tại vị trí viên pháo va chạm
        location.getWorld().playSound(location, Sound.ENTITY_SLIME_JUMP, 1.0f, 1.0f);
    }

    private void moveItem(ItemDisplay itemDisplay, Vector direction) {
        Location currentLocation = itemDisplay.getLocation().add(direction);
        itemDisplay.teleport(currentLocation);
    }
}
