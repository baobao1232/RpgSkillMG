package king.rpgtest.Class.XaThu.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.DamageSystem;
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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class XuyenVanTien extends Skill {

    // Lưu trữ trạng thái của các block đã biến thành băng

    public XuyenVanTien(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }
    private Map<Location, Material> originalBlocks = new HashMap<>();
    String name = super.getName();
    int damage = super.getDamage();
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
        Location startLocation = caster.getEyeLocation();
        Vector direction = startLocation.getDirection().normalize();

        ItemDisplay itemDisplay = (ItemDisplay) caster.getWorld().spawnEntity(startLocation, EntityType.ITEM_DISPLAY);
        updateItemDisplay(itemDisplay, 90106);

        Transformation transformation = itemDisplay.getTransformation();
        Transformation newTransformation = new Transformation(
                transformation.getTranslation(),
                new Quaternionf().rotateXYZ(0, 0, 0),
                new Vector3f(1.5f, 1.5f, 1.5f), // Scale tùy chỉnh
                transformation.getRightRotation()
        );

        itemDisplay.setTransformation(newTransformation);
        SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 90107, 90110, 2, 0, 0, 90, 0);

        new BukkitRunnable() {
            int ticks = 0;
            final double maxDistance = 10.0;
            Location currentLocation = startLocation.clone();

            @Override
            public void run() {
                if (!itemDisplay.isValid() || currentLocation.distance(startLocation) >= maxDistance) {
                    SkillManager.itemdisplaySkill(caster, currentLocation, Material.PAPER, 2726, 2730, 2, 0, 0, 0, 0);
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                // Di chuyển mỗi tick
                currentLocation.add(direction.clone().multiply(1.0));
                itemDisplay.teleport(currentLocation);
                itemDisplay.getWorld().spawnParticle(Particle.SMOKE_NORMAL, currentLocation, 5, 0.5, 0.5, 0.5, 0.1);
                // Kiểm tra va chạm với Block
                if (!currentLocation.getBlock().isPassable()) {
                    SkillManager.itemdisplaySkill(caster, currentLocation, Material.PAPER, 2726, 2730, 2, 0, 0, 0, 0);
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
                    DamageSystem.dealDamage(caster, entity, damage, true, false, 1.4);

                    // Knockback đẩy entity ngược lại
                    Vector knockbackDirection = entity.getLocation().toVector().subtract(startLocation.toVector()).normalize().multiply(1.0);
                    entity.setVelocity(knockbackDirection);
                    Location entityLoc = entity.getLocation();
                    entityLoc.setY(entityLoc.getY() + 5.0);

                    SkillManager.itemdisplaySkill(entity, entityLoc, Material.PAPER, 181002, 181006, 3, 90, 0, 0, 0);
                    SkillManager.itemdisplaySkill(entity, null, Material.PAPER, 2726, 2730, 2, 0, 0, 0, 0);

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


//    SkillManager.itemdisplaySkill(player, null, Material.PAPER, 90107, 90110, 2, 0, 0, 90, 0);
//    ItemStack displayItem = createCustomItem(Material.PAPER, 9096);
}
