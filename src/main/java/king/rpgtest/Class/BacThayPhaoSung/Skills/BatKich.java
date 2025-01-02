package king.rpgtest.Class.BacThayPhaoSung.Skills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataListener;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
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

    public BatKich(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast);
    }
    private final int damage = super.getDamage();
    private final String name = super.getName();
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
                deactivateSkill(player);
                if (!itemDisplay.isValid() || player.isDead() || PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                LivingEntity target = findTarget(itemDisplay, player, partyMembers);
                int finaldmg = SkillManager.tinhDmgSkill(player, damage, name, 1.6, target);

                // Kiểm tra nếu đã đạt maxDistance mà chưa có target
                if (distanceTravelled >= maxDistance && target == null) {
                    player.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, itemDisplay.getLocation(), 1);
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                if (target != null) {
                    // Nếu target là Player và thuộc phanDmg, dừng lại ngay lập tức
                    if (target instanceof Player && PlayerDataListener.phanDmg.contains(target.getUniqueId())) {
                        player.damage(finaldmg, target);
                        itemDisplay.remove();
                        cancel();
                        return;
                    }

                    // Nếu target không thuộc phanDmg, thực hiện nổ và gây sát thương
                    triggerExplosion(player, itemDisplay.getLocation());
                    target.setVelocity(target.getVelocity().setY(1.0));
                    target.damage(finaldmg, player);
                    itemDisplay.remove();
                    cancel();

                } else {
                    // Nếu chưa có target và chưa vượt quá maxDistance, di chuyển tiếp viên đạn
                    moveItem(itemDisplay, direction);
                    distanceTravelled += direction.length(); // Cập nhật khoảng cách di chuyển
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

    private void moveItem(ItemDisplay itemDisplay, Vector direction) {
        Location currentLocation = itemDisplay.getLocation().add(direction);
        itemDisplay.teleport(currentLocation);
    }
}
