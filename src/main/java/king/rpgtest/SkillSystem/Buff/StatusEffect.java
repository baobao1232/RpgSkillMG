package king.rpgtest.SkillSystem.Buff;

import org.bukkit.*;
import org.bukkit.boss.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.*;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.ArmorStand;
import org.bukkit.util.Transformation;

import java.util.*;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.SkillManager;

public class StatusEffect {

    public enum DisplayType { ARMOR_STAND, ITEM_DISPLAY }

    public final String name;
    public final Buff.BuffType type;
    public final int modelData;
    public final DisplayType displayType;
    public final boolean lockSkills;
    public final List<PotionEffect> potionEffects;
    public final boolean rotate;
    public final Vector scale;
    public final String displayName;

    public StatusEffect(String name, Buff.BuffType type, int modelData, DisplayType displayType,
                        boolean lockSkills, List<PotionEffect> potionEffects,
                        boolean rotate, Vector scale, String displayName) {
        this.name = name;
        this.type = type;
        this.modelData = modelData;
        this.displayType = displayType;
        this.lockSkills = lockSkills;
        this.potionEffects = potionEffects;
        this.rotate = rotate;
        this.scale = scale;
        this.displayName = displayName;
    }

    private static final Map<LivingEntity, Entity> displays = new HashMap<>();

    public static void apply(LivingEntity target, long durationSec, StatusEffect effect) {
        removeDisplay(target);
        createDisplay(target, effect);

        Buff buff = new Buff(effect.name, "none", 0, (int) durationSec, effect.type);

        if (target.getType() == EntityType.PLAYER) {
            Player player = (Player) target;
            buff.apply(player);
            if (effect.lockSkills) SkillManager.lockAllSkills(player, durationSec);
            effect.potionEffects.forEach(player::addPotionEffect);
        } else {
            target.setAI(false);
            target.setSilent(true);
            target.setVelocity(new Vector(0, 0, 0));
            target.setGravity(false);
            if (target instanceof Mob mob) mob.setTarget(null);
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!target.isValid()) return;

                if (target.getType() == EntityType.PLAYER) {
                    Player player = (Player) target;
                    Buff.getActiveBuffForPlayer(player).remove(effect.name);
                    if (effect.lockSkills) SkillManager.unlockAllSkills(player);
                    effect.potionEffects.forEach(p -> player.removePotionEffect(p.getType()));
                } else {
                    target.setAI(true);
                    target.setGravity(true);
                    target.setSilent(false);
                }
                removeDisplay(target);
            }
        }.runTaskLater(Main.getPlugin(), durationSec * 20L);
    }

    private static void createDisplay(LivingEntity target, StatusEffect effect) {
        Location loc = target.getLocation().clone().add(0, 0, 0);

        if (effect.displayType == DisplayType.ARMOR_STAND) {
            ArmorStand armorStand = target.getWorld().spawn(loc, ArmorStand.class);
            armorStand.setInvisible(true);
            armorStand.setMarker(true);
            armorStand.setGravity(false);
            ItemStack item = new ItemStack(Material.PAPER);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setCustomModelData(effect.modelData);
                item.setItemMeta(meta);
            }
            armorStand.getEquipment().setHelmet(item);
            displays.put(target, armorStand);

            new BukkitRunnable() {
                float angle = 0;
                @Override
                public void run() {
                    if (!armorStand.isValid() || !target.isValid() || !displays.containsKey(target)) {
                        cancel();
                        return;
                    }
                    angle = (angle - 5 + 360) % 360;
                    Location follow = target.getLocation().clone().add(0, 0, 0);
                    follow.setYaw(angle);
                    armorStand.teleport(follow);
                }
            }.runTaskTimer(Main.getPlugin(), 0L, 2L);
        } else {
            ItemDisplay display = target.getWorld().spawn(loc, ItemDisplay.class);
            ItemStack item = new ItemStack(Material.PAPER);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setCustomModelData(effect.modelData);
                item.setItemMeta(meta);
            }
            display.setItemStack(item);
            display.setCustomName(effect.displayName);
            display.setCustomNameVisible(true);
            display.setTransformation(new Transformation(
                    new Vector3f(0, 0, 0),
                    new Quaternionf(),
                    new Vector3f((float) effect.scale.getX(), (float) effect.scale.getY(), (float) effect.scale.getZ()),
                    new Quaternionf()
            ));
            displays.put(target, display);

            new BukkitRunnable() {
                @Override
                public void run() {
                    if (!display.isValid() || !target.isValid() || !displays.containsKey(target)) {
                        cancel();
                        return;
                    }
                    Location follow = target.getLocation().clone().add(0, 0, 0);
                    display.teleport(follow);
                }
            }.runTaskTimer(Main.getPlugin(), 0L, 2L);
        }
    }

    private static void removeDisplay(LivingEntity target) {
        Entity display = displays.remove(target);
        if (display != null && display.isValid()) display.remove();
    }
}
