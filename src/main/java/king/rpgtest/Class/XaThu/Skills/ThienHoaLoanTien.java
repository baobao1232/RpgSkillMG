package king.rpgtest.Class.XaThu.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.EulerAngle;
import org.bukkit.util.Vector;

import java.util.*;

public class ThienHoaLoanTien extends Skill {

    public ThienHoaLoanTien(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }

    String name = super.getName();
    int damage = super.getDamage();
    private final Set<UUID> affectedEntities = new HashSet<>(); // Lưu trữ các thực thể bị ảnh hưởng gần đây
    private final long cooldownTime = 20L; // Thời gian chờ trước khi một thực thể có thể bị ảnh hưởng lại (1 giây)
    private static final long ENTITY_COOLDOWN_TICKS = 20L;
    private static final int BULLET_COUNT_LIMIT = 50;
    private static final int BULLET_RADIUS = 5;
    private static final double BULLET_DROP_SPEED = -0.9;

    @Override
    public void use(Player caster) {
        if (!canActiveSkill(caster)) {
            caster.sendMessage(ChatColor.RED + "Bạn không thể sử dụng kỹ năng lúc này.");
            return;
        }

        activateSkill(caster);

        new CastHandler(
                this,
                getCast(),
                caster,
                () -> executeSkill(caster),
                () -> deactivateSkill(caster),
                5000
        ).start();
    }

    private void executeSkill(Player caster) {
        Location spawnLocation = caster.getLocation().add(caster.getLocation().getDirection().multiply(5)).add(0, 5, 0);
        ArmorStand armorStand = spawnArmorStand(spawnLocation);
        armorStand.setVelocity(new Vector(0, 5, 0));

        playSound(armorStand.getLocation(), Sound.ENTITY_SLIME_JUMP);
        displayParticles(armorStand);
        monitorLanding(armorStand, caster);
    }

    private ArmorStand spawnArmorStand(Location location) {
        ArmorStand stand = (ArmorStand) location.getWorld().spawnEntity(location, EntityType.ARMOR_STAND);
        stand.setVisible(false);
        stand.setGravity(true);
        stand.setInvulnerable(true);
        ItemStack paper = new ItemStack(Material.PAPER);
        ItemMeta meta = paper.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(181001);
            paper.setItemMeta(meta);
        }
        stand.getEquipment().setHelmet(paper);
        return stand;
    }

    private void displayParticles(ArmorStand stand) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!stand.isValid()) {
                    cancel();
                    return;
                }
                displayCircle(stand.getLocation(), BULLET_RADIUS);
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 5L);
    }

    private void displayCircle(Location center, int radius) {
        World world = center.getWorld();
        for (int angle = 0; angle < 360; angle += 15) {
            double rad = Math.toRadians(angle);
            double x = radius * Math.cos(rad);
            double z = radius * Math.sin(rad);
            Location loc = center.clone().add(x, 0, z);
            world.spawnParticle(Particle.REDSTONE, loc, 1, new Particle.DustOptions(Color.RED, 1));
        }
    }

    private void monitorLanding(ArmorStand armorStand, Player caster) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (armorStand.isOnGround()) {
                    playSound(armorStand.getLocation(), Sound.BLOCK_ANVIL_LAND);
                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            deactivateSkill(caster);
                            rainBullets(caster, armorStand);
                        }
                    }.runTaskLater(Main.getPlugin(), 60L);
                    cancel();
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L);
    }

    private void rainBullets(Player caster, ArmorStand armorStand) {
        Location center = armorStand.getLocation().clone().add(0, 10, 0);
        List<ItemDisplay> bullets = new ArrayList<>();

        new BukkitRunnable() {
            int bulletCount = 0;

            @Override
            public void run() {
                if (bulletCount >= BULLET_COUNT_LIMIT || !armorStand.isValid()) {
                    cancel();
                    cleanup(armorStand, bullets);
                    return;
                }

                Location dropLoc = center.clone().add(randomOffset(BULLET_RADIUS), 0, randomOffset(BULLET_RADIUS));
                ItemDisplay bullet = spawnBullet(dropLoc);
                bullets.add(bullet);
                moveAndDamageBullet(bullet, caster, armorStand);
                bulletCount++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 2L);
    }

    private ItemDisplay spawnBullet(Location loc) {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(90106);
            item.setItemMeta(meta);
        }
        ItemDisplay bullet = (ItemDisplay) loc.getWorld().spawn(loc, ItemDisplay.class);
        bullet.setItemStack(item);
        bullet.setRotation(0f, 90f);
        return bullet;
    }

    private void moveAndDamageBullet(ItemDisplay bullet, Player caster, ArmorStand armorStand) {
        new BukkitRunnable() {
            final Vector velocity = new Vector(0, BULLET_DROP_SPEED, 0);

            @Override
            public void run() {
                if (!bullet.isValid()) {
                    cancel();
                    return;
                }

                Location loc = bullet.getLocation().add(velocity);
                bullet.teleport(loc);

                for (Entity entity : bullet.getNearbyEntities(BULLET_RADIUS, BULLET_RADIUS, BULLET_RADIUS)) {
                    if (entity instanceof LivingEntity target &&
                            !target.equals(caster) &&
                            !target.equals(armorStand) &&
                            !(target instanceof ArmorStand) &&
                            (!(target instanceof Player) || !SkillManager.isTargetInParty(caster, target))) {

                        UUID uuid = target.getUniqueId();
                        if (!affectedEntities.contains(uuid)) {
                            DamageSystem.dealDamage(caster, target, getDamage(), true, false, 2.0);
                            affectedEntities.add(uuid);
                            Bukkit.getScheduler().runTaskLater(Main.getPlugin(), () -> affectedEntities.remove(uuid), ENTITY_COOLDOWN_TICKS);
                        }
                    }
                }

                if (!loc.getBlock().getType().isAir()) {
                    bullet.remove();
                    SkillManager.itemdisplaySkill(caster, loc, Material.PAPER, 2726, 2731, 2, 0, 0, 0, 0);
                    cancel();
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L);
    }

    private void playSound(Location location, Sound sound) {
        location.getWorld().playSound(location, sound, 1.0f, 1.0f);
    }

    private double randomOffset(int range) {
        return (Math.random() * range * 2) - range;
    }

    private void cleanup(ArmorStand armorStand, List<ItemDisplay> bullets) {
        bullets.forEach(Entity::remove);
        armorStand.remove();
    }
}
