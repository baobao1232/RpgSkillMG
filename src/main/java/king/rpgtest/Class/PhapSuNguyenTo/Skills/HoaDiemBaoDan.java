package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;
import java.util.Map;

public class HoaDiemBaoDan extends Skill {

    public HoaDiemBaoDan(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites);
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

    private void ThucHienSkill(Player caster) {
        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        int levelSkill = playerData.getSkillLevel(name);
        int timecast = switch (levelSkill) {
            case 1 -> 15;
            case 2 -> 10;
            case 3 -> 7;
            case 4 -> 5;
            case 5 -> 3;
            default -> 15;
        };

        deactivateSkill(caster);

        Location startLocation = caster.getEyeLocation();
        Vector direction = startLocation.getDirection().normalize();

        // Tạo danh sách Model ID để thay đổi liên tục
        final int[] modelIds = {4100401, 4100404,4100403,4100404};
        final int[] index = {0};

        // Tạo ItemDisplay
        ItemDisplay itemDisplay = (ItemDisplay) caster.getWorld().spawnEntity(startLocation, EntityType.ITEM_DISPLAY);
        updateItemDisplay(itemDisplay, modelIds[index[0]]);

        // Thiết lập transform ban đầu
        Transformation transformation = itemDisplay.getTransformation();
        Transformation newTransformation = new Transformation(
                transformation.getTranslation(),
                new Quaternionf().rotateXYZ(0, 0, 0),
                new Vector3f(1.5f, 1.5f, 1.5f), // Scale tùy chỉnh
                transformation.getRightRotation()
        );
        itemDisplay.setTransformation(newTransformation);

        // Runnable thay đổi model ID liên tục
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!itemDisplay.isValid()) {
                    cancel();
                    return;
                }
                index[0] = (index[0] + 1) % modelIds.length;
                updateItemDisplay(itemDisplay, modelIds[index[0]]);
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 5L); // Cập nhật mỗi 5 tick (0.25 giây)

        // Di chuyển item
        new BukkitRunnable() {
            int ticks = 0;
            final double maxDistance = 10.0;
            Location currentLocation = startLocation.clone();

            @Override
            public void run() {
                if (!itemDisplay.isValid() || currentLocation.distance(startLocation) >= maxDistance) {
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                // Di chuyển mỗi tick
                currentLocation.add(direction.clone().multiply(0.5));
                itemDisplay.teleport(currentLocation);

                // Kiểm tra va chạm với Block
                if (!currentLocation.getBlock().isPassable()) {
                    explodeEffect(currentLocation);
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                // Kiểm tra va chạm với Entity
                List<LivingEntity> nearbyEntities = itemDisplay.getNearbyEntities(0.5, 0.5, 0.5).stream()
                        .filter(e -> e instanceof LivingEntity) // Chỉ lấy LivingEntity
                        .map(e -> (LivingEntity) e)
                        .filter(e -> !(e instanceof ArmorStand)) // Không phải ArmorStand
                        .filter(e -> !SkillManager.isTargetInParty(caster, e)) // Không thuộc party
                        .filter(e -> e != caster) // Không tự va vào chính mình
                        .toList();

                for (LivingEntity entity : nearbyEntities) {
                    int finalDamage = DamageSystem.dealDamage(caster, entity, damage, true, false, 1.4);

                    // Knockback đẩy entity ngược lại
                    Vector knockbackDirection = entity.getLocation().toVector().subtract(startLocation.toVector()).normalize().multiply(1.0);
                    entity.setVelocity(knockbackDirection);

                    // Gây hiệu ứng nổ
                    explodeEffect(entity.getLocation());

                    itemDisplay.remove();
                    cancel();
                    return;
                }
                ticks++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L);
    }

    private void updateItemDisplay(ItemDisplay itemDisplay, int modelId) {
        ItemStack itemStack = new ItemStack(Material.PAPER);
        ItemMeta meta = itemStack.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(modelId);
            itemStack.setItemMeta(meta);
        }
        itemDisplay.setItemStack(itemStack);
    }

    private void explodeEffect(Location location) {
        World world = location.getWorld();
        if (world != null) {
            world.spawnParticle(Particle.EXPLOSION_LARGE, location, 1, 0, 0, 0, 0);
            world.playSound(location, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);
        }
    }
}
