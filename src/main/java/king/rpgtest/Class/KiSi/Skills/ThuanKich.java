package king.rpgtest.Class.KiSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Buff.SkillEffects;
import king.rpgtest.SkillSystem.Buff.StatusEffect;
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
import java.util.Map;

public class ThuanKich extends Skill {

    public ThuanKich(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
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

    public void ThucHienSkill(Player player) {
        List<Player> partyMembers = PartyManager.getPartyMembers(player);
        ItemStack shieldItem = createCustomItem(Material.SHIELD, 123456); // Tạo item shield
        Location spawnLocation = player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(1.5));
        ItemDisplay itemDisplay = (ItemDisplay) player.getWorld().spawn(spawnLocation, ItemDisplay.class);
        itemDisplay.setItemStack(shieldItem);

        Vector direction = player.getEyeLocation().getDirection().normalize().multiply(1.5);
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        int levelSkill = playerData.getSkillLevel(name);
        int timeStun = Math.min(levelSkill, 5); // Thời gian choáng dựa trên cấp kỹ năng (1-5)
        final int maxDistance = levelSkill * 2;
        final double speed = 1.0; // Tốc độ bay của item

        new BukkitRunnable() {
            double distanceTravelled = 0;

            @Override
            public void run() {
                // Kiểm tra điều kiện dừng sớm
                if (PlayerDeathManager.isPlayerDead(player.getUniqueId()) || !itemDisplay.isValid()) {
                    deactivateSkill(player);
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                LivingEntity target = findTarget(itemDisplay, player, partyMembers);
                Block blockInFront = itemDisplay.getLocation().getBlock(); // Kiểm tra block phía trước

                // Nếu có mục tiêu trúng, xử lý ngay
                if (target != null) {
                    if (target instanceof Player) StatusEffect.apply(target, timeStun, SkillEffects.STUN);

                    SkillManager.itemdisplaySkill(player, target.getLocation().add(0, 1, 0), Material.PAPER, 2726, 2731, 1, 0, 0, 0, 0);
                    int dealt=DamageSystem.dealDamage(player, target, damage, true, false, 1.3);
                    king.rpgtest.CombatSystem.Mobs.ThreatManager.bonus(player,target,dealt);
                    applySlowEffect(target); // Gây hiệu ứng slow

                    itemDisplay.remove();
                    deactivateSkill(player);
                    cancel();
                    return;
                }

                // Nếu item đã bay đủ xa hoặc gặp vật cản
                if (distanceTravelled >= maxDistance || blockInFront.getType() != Material.AIR) {
                    if (blockInFront.getType() != Material.AIR) {
                        SkillManager.itemdisplaySkill(player, itemDisplay.getLocation().add(0, 1, 0), Material.PAPER, 2726, 2731, 1, 0, 0, 0, 0);
                        knockBackNearbyEntities(itemDisplay.getLocation(), player); // Hất entity xung quanh
                    }
                    itemDisplay.remove();
                    deactivateSkill(player);
                    cancel();
                    return; // Kết thúc hàm nếu đã xử lý xong
                }

                // Di chuyển item về phía trước nếu không có sự kiện dừng nào
                moveItem(itemDisplay, direction.clone().multiply(speed));
                distanceTravelled += speed;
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

    private void applySlowEffect(LivingEntity target) {
        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 1)); // Slow 3 giây, level 2
    }

    private void knockBackNearbyEntities(Location location, Player player) {
        Collection<Entity> nearbyEntities = player.getWorld().getNearbyEntities(location, 3.0, 3.0, 3.0); // Bán kính 3m
        for (Entity entity : nearbyEntities) {
            if (entity instanceof LivingEntity && !(entity instanceof ArmorStand)) {
                Vector knockback = entity.getLocation().toVector()
                        .subtract(location.toVector())
                        .normalize()
                        .multiply(1.0) // Độ mạnh của lực đẩy theo chiều ngang
                        .setY(0.5); // Độ mạnh của lực đẩy theo chiều cao
                entity.setVelocity(knockback); // Hất các entity xung quanh
            }
        }
    }

    private void moveItem(ItemDisplay itemDisplay, Vector direction) {
        Location currentLocation = itemDisplay.getLocation().add(direction);
        itemDisplay.teleport(currentLocation);
    }
}
