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
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast, prerequisites);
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

        deactivateSkill(caster);

        Location startLocation = caster.getEyeLocation();
        Vector direction = startLocation.getDirection().normalize();
        Vector perpendicular = direction.clone().rotateAroundY(Math.PI / 2).normalize().multiply(0.5);

        int[] modelIds = {4100001, 4100002, 4100003, 4100004, 4100005, 4100006};
        int[] modelIndexes = {0, 0, 0};

        ItemDisplay[] itemDisplays = new ItemDisplay[3];
        Location[] baseLocations = new Location[3];
        int[] steps = new int[]{0, 0, 0};
        boolean[] active = new boolean[]{false, false, false};

        itemDisplays[0] = spawnAndRotateItemDisplay(startLocation.clone().add(perpendicular.clone().multiply(-1)), modelIds[modelIndexes[0]], -90, 0, 0);
        baseLocations[0] = startLocation.clone().add(perpendicular.clone().multiply(-1));

        if (levelSkill > 5) {
            itemDisplays[1] = spawnAndRotateItemDisplay(startLocation.clone(), modelIds[modelIndexes[1]], -90, 0, 0);
            baseLocations[1] = startLocation.clone();
        }

        if (levelSkill >= 10) {
            itemDisplays[2] = spawnAndRotateItemDisplay(startLocation.clone().add(perpendicular.clone()), modelIds[modelIndexes[2]], -90, 0, 0);
            baseLocations[2] = startLocation.clone().add(perpendicular.clone());
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                for (int i = 0; i < itemDisplays.length; i++) {
                    if (itemDisplays[i] != null && itemDisplays[i].isValid()) {
                        modelIndexes[i] = (modelIndexes[i] + 1) % modelIds.length;
                        updateItemDisplay(itemDisplays[i], modelIds[modelIndexes[i]]);
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 2L);

        new BukkitRunnable() {
            int ticks = 0;
            final double maxDistance = 10.0;

            @Override
            public void run() {
                if (ticks == 4) active[0] = true;
                if (ticks == 0) active[1] = true;
                if (ticks == 6) active[2] = true;

                boolean allRemoved = true;
                for (ItemDisplay itemDisplay : itemDisplays) {
                    if (itemDisplay != null && itemDisplay.isValid()) {
                        allRemoved = false;
                        break;
                    }
                }
                if (allRemoved) {
                    cancel();
                    return;
                }

                for (int i = 0; i < itemDisplays.length; i++) {
                    caster.swingMainHand();
                    ItemDisplay item = itemDisplays[i];
                    if (item == null || !item.isValid() || baseLocations[i] == null || !active[i]) continue;

                    steps[i]++;
                    Location next = baseLocations[i].clone().add(direction.clone().multiply(0.5 * steps[i]));
                    item.teleport(next);

                    if (!next.getBlock().isPassable() || next.distance(startLocation) > maxDistance || checkEntityHit(item, caster, startLocation)) {
                        SkillManager.itemdisplaySkill(caster, item.getLocation(), Material.PAPER, 2726, 2731, 1, 0, 0, 0, 0);
                        removeAll(itemDisplays);
                        cancel();
                        return;
                    }
                }

                ticks++;
            }

            private void removeAll(ItemDisplay[] items) {
                for (ItemDisplay i : items) {
                    if (i != null && i.isValid()) i.remove();
                }
            }

            private boolean checkEntityHit(ItemDisplay item, Player caster, Location origin) {
                List<LivingEntity> entities = item.getNearbyEntities(0.5, 0.5, 0.5).stream()
                        .filter(e -> e instanceof LivingEntity)
                        .map(e -> (LivingEntity) e)
                        .filter(e -> !(e instanceof ArmorStand))
                        .filter(e -> !SkillManager.isTargetInParty(caster, e))
                        .filter(e -> e != caster)
                        .toList();

                for (LivingEntity entity : entities) {
                    DamageSystem.dealDamage(caster, entity, damage, true, false, 1.4);
                    Vector knockback = entity.getLocation().toVector().subtract(origin.toVector()).normalize().multiply(1.0);
                    entity.setVelocity(knockback);
                    SkillManager.itemdisplaySkill(caster, entity.getLocation(), Material.PAPER, 2726, 2731, 1, 0, 0, 0, 0);
                    return true;
                }
                return false;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L);
    }

    private ItemDisplay spawnAndRotateItemDisplay(Location location, int modelId, float angleX, float angleY, float angleZ) {
        ItemDisplay itemDisplay = (ItemDisplay) location.getWorld().spawn(location, ItemDisplay.class);
        updateItemDisplay(itemDisplay, modelId);

        Transformation transformation = itemDisplay.getTransformation();
        Quaternionf rotation = new Quaternionf().rotateX((float) Math.toRadians(angleX))
                .mul(new Quaternionf().rotateY((float) Math.toRadians(angleY)))
                .mul(new Quaternionf().rotateZ((float) Math.toRadians(angleZ)));

        Transformation newTransformation = new Transformation(
                transformation.getTranslation(),
                rotation,
                new Vector3f(1.0f, 1.0f, 1.0f),
                transformation.getRightRotation()
        );
        itemDisplay.setTransformation(newTransformation);
        return itemDisplay;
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

}