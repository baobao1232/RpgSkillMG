package king.rpgtest.Class.XaThu.Skills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerDataListener;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;

public class LietHoaTien extends Skill {

    public LietHoaTien(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast);
    }
    private final int damage = super.getDamage();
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
        List<Player> partyMembers = PartyManager.getPartyMembers(player);

        ItemStack displayItem = createCustomItem(Material.PAPER, 90106);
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
                    deactivateSkill(player);
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                if (target != null) {
                    // Nếu target là Player và thuộc phanDmg, dừng lại ngay lập tức
                    if (target instanceof Player && PlayerDataListener.phanDmg.contains(target.getUniqueId())) {
                        SkillManager.gaydmgSkill((Player) target, player, finaldmg);
                        itemDisplay.remove();
                        deactivateSkill(player);
                        cancel();
                        return;
                    }

                    // Nếu target không thuộc phanDmg, thực hiện nổ và gây sát thương
                    SkillManager.itemdisplaySkill(target,target.getLocation(), Material.PAPER, 2726, 2731, 2,0,90,0,0);
                    triggerExplosion(player, itemDisplay.getLocation());
                    target.setVelocity(target.getVelocity().setY(1.0));
                    SkillManager.gaydmgSkill(player, target, finaldmg);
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
