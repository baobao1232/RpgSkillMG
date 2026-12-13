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
import org.bukkit.util.Vector;

import java.util.Map;

public class PhanHoaTien extends Skill {

    public PhanHoaTien(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast, prerequisites, sound);
    }


    private final int damage = super.getDamage();
    private final String name = super.getName();


    @Override
    public void use(Player caster) {
        Bukkit.getLogger().info("gi do");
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

    public void ThucHienSkill(Player player) {
        Location startLoc = player.getEyeLocation();
        Vector direction = startLoc.getDirection().normalize();
        World world = player.getWorld();

        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setCustomModelData(2770); // Gán model item 123
            item.setItemMeta(meta);
        }

        ItemDisplay itemDisplay = world.spawn(startLoc, ItemDisplay.class);
        itemDisplay.setItemStack(item);

        double speed = 0.7;
        Vector velocity = direction.clone().multiply(speed);

        new BukkitRunnable() {
            double distanceTraveled = 0;

            @Override
            public void run() {
                distanceTraveled += speed;
                if (distanceTraveled >= 10) {
                    itemDisplay.remove();
                    this.cancel();
                    return;
                }

                Location currentLoc = itemDisplay.getLocation();
                Location nextLoc = currentLoc.add(velocity);

                if (nextLoc.getBlock().getType().isSolid()) {
                    itemDisplay.remove();
                    this.cancel();
                    return;
                }

                itemDisplay.teleport(nextLoc);

                for (Entity entity : nextLoc.getWorld().getNearbyEntities(nextLoc, 0.5, 0.5, 0.5)) {
                    if (entity instanceof LivingEntity && !entity.equals(player)) {
                        if (SkillManager.isTargetInParty(player, (LivingEntity) entity)) {
                            continue;
                        }
                        LivingEntity target = (LivingEntity) entity;
                        king.rpgtest.CombatSystem.AttributedEffects.burn(player,target,40);
                        DamageSystem.dealDamage(player, target, damage, true, false, 1.6);
                        itemDisplay.remove();
                        this.cancel();
                        return;
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L);
    }

}
