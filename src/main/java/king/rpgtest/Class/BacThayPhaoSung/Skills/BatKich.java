package king.rpgtest.Class.BacThayPhaoSung.Skills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;

public class BatKich extends Skill {

    public BatKich(String name, int levelreq, int damage, int cooldown, int mana,
                   String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }

    @Override
    public void use(Player player) {
        if (!canActiveSkill(player)) {
            player.sendMessage("Bạn đang sử dụng kỹ năng, vui lòng chờ");
            return;
        }

        activateSkill(player);
        List<Player> partyMembers = PartyManager.getPartyMembers(player);

        ItemStack displayItem = createCustomItem(Material.FIREWORK_STAR, 123456);
        Location spawnLocation = player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(1.5));
        ItemDisplay itemDisplay = (ItemDisplay) player.getWorld().spawn(spawnLocation, ItemDisplay.class);
        itemDisplay.setItemStack(displayItem);

        Vector direction = player.getEyeLocation().getDirection().normalize().multiply(2.0);
        final int maxDistance = 10;

        new BukkitRunnable() {
            double distanceTravelled = 0;

            @Override
            public void run() {
                if (!itemDisplay.isValid() || player.isDead()) {
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                LivingEntity target = findTarget(itemDisplay, player, partyMembers);
                if (target != null || distanceTravelled >= maxDistance || itemDisplay.isOnGround()) {
                    triggerExplosion(player, itemDisplay.getLocation());

                    if (target != null) {
                        dealDamageAndKnockback(target);
                    }

                    itemDisplay.remove();
                    deactivateSkill(player);
                    cancel();
                } else {
                    moveItem(itemDisplay, direction);
                    distanceTravelled += direction.length();
                }
            }
        }.runTaskTimer(Main.getPlugin(), 1L, 1L);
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

    private LivingEntity findTarget(ItemDisplay itemDisplay, Player player, List<Player> partyMembers) {
        for (Entity entity : itemDisplay.getNearbyEntities(0.5, 0.5, 0.5)) {
            if (entity instanceof LivingEntity && !entity.equals(player)) {
                if (entity instanceof Player && partyMembers.contains(entity)) {
                    continue;
                }
                return (LivingEntity) entity;
            }
        }
        return null;
    }

    private void triggerExplosion(Player player, Location location) {
        player.getWorld().spawnParticle(Particle.EXPLOSION_NORMAL, location, 1);
        player.getWorld().playSound(location, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);
    }

    private void dealDamageAndKnockback(LivingEntity target) {
        target.damage(super.getDamage());
        Vector knockback = new Vector(0, 1.2, 0); // Hất mạnh hơn theo trục Y
        target.setVelocity(knockback);
    }

    private void moveItem(ItemDisplay itemDisplay, Vector direction) {
        Location currentLocation = itemDisplay.getLocation().add(direction);
        itemDisplay.teleport(currentLocation);
    }
}
