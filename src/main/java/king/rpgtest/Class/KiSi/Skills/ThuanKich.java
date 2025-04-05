package king.rpgtest.Class.KiSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Collection;
import java.util.List;

public class ThuanKich extends Skill {

    public ThuanKich(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast);
    }

    private final int damage = super.getDamage();
    private final String name = super.getName();
    private int timeStun;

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

    private void ThucHienSkill(Player player) {
        List<Player> partyMembers = PartyManager.getPartyMembers(player);

        ItemStack shieldItem = createCustomItem(Material.SHIELD, 123456); // Tạo item shield
        Location spawnLocation = player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(1.5));
        ItemDisplay itemDisplay = (ItemDisplay) player.getWorld().spawn(spawnLocation, ItemDisplay.class);
        itemDisplay.setItemStack(shieldItem);

        Vector direction = player.getEyeLocation().getDirection().normalize().multiply(1.5);
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        int levelSkill = playerData.getSkillLevel(name);
        int timeStun = (levelSkill == 1) ? 1 : (levelSkill == 2) ? 2 : (levelSkill == 3) ? 3 : (levelSkill == 4) ? 4 : (levelSkill == 5) ? 5 : 1;
        final int maxDistance = levelSkill * 2;
        final double speed = 1.0; // Tốc độ bay của item

        // Biến cờ để dừng việc di chuyển khi cần thiết
        new BukkitRunnable() {
            double distanceTravelled = 0;

            @Override
            public void run() {
                deactivateSkill(player);
                // Hủy task nếu người chơi chết
                if (PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
                    deactivateSkill(player);
                    cancel(); // Hủy runnable nếu caster đã chết
                    return;
                }

                // Dừng task nếu item không còn tồn tại
                if (!itemDisplay.isValid()) {
                    deactivateSkill(player);
                    itemDisplay.remove();
                    cancel(); // Hủy task để giải phóng bộ nhớ
                    return;
                }

                // Tìm kiếm target
                LivingEntity target = findTarget(itemDisplay, player, partyMembers);
                Block blockInFront = itemDisplay.getLocation().getBlock(); // Kiểm tra block phía trước
                int finaldmg = SkillManager.tinhDmgSkill(player, damage, name, 1.3, target);
                if (target != null) {
                    if (target instanceof Player) {
                        SkillManager.applyStun(target, timeStun);
                    }
                    triggerExplosion(player, itemDisplay.getLocation());
                    SkillManager.gaydmgSkill(player, target, finaldmg);
                    applySlowEffect(target); // Áp dụng hiệu ứng Slow
                    itemDisplay.remove();
                    deactivateSkill(player);
                    cancel(); // Hủy task
                } else if (distanceTravelled >= maxDistance) {
                    itemDisplay.remove(); // Xóa item sau khi đã bay 10m
                    deactivateSkill(player);
                    cancel(); // Hủy task
                } else if (blockInFront.getType() != Material.AIR) {
                    triggerExplosion(player, itemDisplay.getLocation());
                    knockBackNearbyEntities(itemDisplay.getLocation(), player); // Hất entity xung quanh
                    itemDisplay.remove();
                    deactivateSkill(player);
                    cancel(); // Hủy task
                } else {
                    // Di chuyển item về phía trước
                    moveItem(itemDisplay, direction.clone().multiply(speed));
                    distanceTravelled += speed;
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
        for (Entity entity : itemDisplay.getNearbyEntities(1.0, 1.0, 1.0)) { // Tăng bán kính kiểm tra
            if (entity instanceof LivingEntity && !entity.equals(player)) {
                if (entity instanceof Player && partyMembers.contains(entity)) {
                    continue;
                }

                if (entity instanceof ArmorStand) {
                    continue;
                }
                return (LivingEntity) entity;
            }
        }
        return null;
    }

    private void triggerExplosion(Player player, Location location) {
        player.getWorld().spawnParticle(Particle.EXPLOSION_LARGE, location, 1);
        player.getWorld().playSound(location, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);
    }

    private void applySlowEffect(LivingEntity target) {
        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 60, 1)); // Slow 3 giây, level 2
    }

    private void knockBackNearbyEntities(Location location, Player player) {
        Collection<Entity> nearbyEntities = player.getWorld().getNearbyEntities(location, 3.0, 3.0, 3.0); // Bán kính 3m
        for (Entity entity : nearbyEntities) {
            if (entity instanceof LivingEntity) {
                Vector knockback = entity.getLocation().toVector()
                        .subtract(location.toVector())
                        .normalize()
                        .multiply(1.0) // Độ mạnh của lực đẩy theo chiều ngang
                        .setY(0.5); // Độ mạnh của lực đẩy theo chiều cao, đã giảm xuống
                entity.setVelocity(knockback); // Hất các entity xung quanh
            }
        }
    }


    private void moveItem(ItemDisplay itemDisplay, Vector direction) {
        Location currentLocation = itemDisplay.getLocation().add(direction);
        itemDisplay.teleport(currentLocation);
    }
}
