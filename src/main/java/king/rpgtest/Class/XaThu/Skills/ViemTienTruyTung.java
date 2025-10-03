package king.rpgtest.Class.XaThu.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerDataListener;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class ViemTienTruyTung extends Skill {

    private final int damage = super.getDamage();
    private final String name = super.getName();
    private final Random random = new Random();

    private final Set<ItemDisplay> activeDisplays = new HashSet<>();

    public ViemTienTruyTung(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }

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
        int skillLevel = playerData.getSkillLevel(name);
        int radius = 3 * skillLevel;

        Location startLocation = caster.getLocation().add(0, 2, 0);
        Set<LivingEntity> targets = new HashSet<>();

        for (Entity entity : caster.getNearbyEntities(radius, radius, radius)) {
            if (entity instanceof LivingEntity && !(entity instanceof ArmorStand) && entity != caster) {
                if (SkillManager.isTargetInParty(caster, (LivingEntity) entity)) {
                    continue;
                }
                targets.add((LivingEntity) entity);
            }
        }

        ItemStack fireworkItem = new ItemStack(Material.PAPER);
        ItemMeta meta = fireworkItem.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("PhaoHoaTien");
            meta.setCustomModelData(90106);
            fireworkItem.setItemMeta(meta);
        }

        for (LivingEntity target : targets) {
            ItemDisplay fireworkDisplay = caster.getWorld().spawn(startLocation, ItemDisplay.class);
            fireworkDisplay.setItemStack(fireworkItem);
            fireworkDisplay.setGravity(false);
            fireworkDisplay.setPersistent(false);
            activeDisplays.add(fireworkDisplay);

            SkillManager.itemdisplaySkill(target, null,Material.PAPER, 2782, 2788, 1,0,0,0,0);
            new BukkitRunnable() {
                boolean isRising = true;
                double riseHeight = 5.0;
                Location initialLocation = fireworkDisplay.getLocation();

                @Override
                public void run() {
                    if (fireworkDisplay.isDead() || target.isDead()) {
                        deactivateSkill(caster);
                        fireworkDisplay.remove();
                        activeDisplays.remove(fireworkDisplay);
                        if (activeDisplays.isEmpty()) {
                            this.cancel();
                        }
                        return;
                    }

                    Location loc = fireworkDisplay.getLocation();

                    if (isRising) {
                        loc.add(0, 0.3, 0);
                        fireworkDisplay.teleport(loc);
                        if (loc.getY() - initialLocation.getY() >= riseHeight) {
                            isRising = false;
                        }
                    } else {
                        Location targetLocation = target.getLocation().add(0, target.getHeight() / 2, 0);
                        Vector direction = targetLocation.toVector().subtract(loc.toVector()).normalize().multiply(1.0);

                        double randomYOffset = (random.nextDouble() - 0.5) * 0.05;
                        double randomXOffset = (random.nextDouble() - 0.5) * 0.05;
                        double randomZOffset = (random.nextDouble() - 0.5) * 0.05;

                        loc.add(direction);
                        loc.add(randomXOffset, randomYOffset, randomZOffset);
                        fireworkDisplay.teleport(loc);

                        Particle.DustOptions dustOptions = new Particle.DustOptions(Color.RED, 1.0F);
                        fireworkDisplay.getWorld().spawnParticle(Particle.REDSTONE, loc, 2, 0.1, 0.1, 0.1, dustOptions);

                        Block block = loc.getBlock();
                        if (block.getType() != Material.AIR && !SkillManager.passThroughBlocks.contains(block.getType())) {
                            target.getWorld().createExplosion(loc, 0, false, false);
                            fireworkDisplay.remove();
                            activeDisplays.remove(fireworkDisplay);
                            if (activeDisplays.isEmpty()) {
                                this.cancel();
                            }
                            return;
                        }

                        if (loc.distanceSquared(target.getLocation()) < 0.5) {
                            if (target instanceof Player && PlayerDataListener.phanDmg.contains(target.getUniqueId())) {
                                DamageSystem.dealDamage((Player) target, caster, damage, true, false, 1.7);
                                target.getWorld().createExplosion(target.getLocation(), 0, false, false);
                                fireworkDisplay.remove();
                                activeDisplays.remove(fireworkDisplay);
                                if (activeDisplays.isEmpty()) {
                                    this.cancel();
                                }
                                return;
                            }
                            SkillManager.itemdisplaySkill(target, null, Material.PAPER, 2726, 2731, 1, 0, 0, 0, 0);

                            DamageSystem.dealDamage(caster, target, damage, true, false, 1.8);

                            target.getWorld().createExplosion(target.getLocation(), 0, false, false);
                            fireworkDisplay.remove();
                            activeDisplays.remove(fireworkDisplay);
                            if (activeDisplays.isEmpty()) {
                                this.cancel();
                            }
                        }
                    }
                }
            }.runTaskTimer(Main.getPlugin(), 0, 1);
            deactivateSkill(caster);
        }
    }
}
