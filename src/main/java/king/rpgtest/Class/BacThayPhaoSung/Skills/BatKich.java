package king.rpgtest.Class.BacThayPhaoSung.Skills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Skill;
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
                deactivateSkill(player);
                if (!itemDisplay.isValid() || player.isDead()) {
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                if (PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                LivingEntity target = findTarget(itemDisplay, player, partyMembers);
                if (target != null || distanceTravelled >= maxDistance || itemDisplay.isOnGround()) {
                    triggerExplosion(player, itemDisplay.getLocation());

                    if (target != null) {
                        dealDamageAndKnockback(player, target);
                    }

                    itemDisplay.remove();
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

    private void dealDamageAndKnockback(Player player, LivingEntity target) {
        // Lấy dữ liệu của người chơi
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        if (playerData == null) {
            return; // Nếu không có dữ liệu, không thực hiện gì
        }

        // Lấy các giá trị cần thiết
        int skillLevel = playerData.getSkillLevel(super.getName());
        int baseDamage = getBaseDamageForLevel(skillLevel); // Lấy sát thương cơ bản dựa trên cấp độ kỹ năng
        int str = playerData.getStats().getSTR(); // Lấy chỉ số sức mạnh từ dữ liệu người chơi
        double strengthMultiplier = 1.5; // Hệ số sức mạnh, bạn có thể điều chỉnh
        double skillLevelMultiplier = 2.0; // Hệ số cấp độ kỹ năng, bạn có thể điều chỉnh

        // Tính sát thương
        double damage = baseDamage + (str * strengthMultiplier) + (skillLevel * skillLevelMultiplier);

        // Gây sát thương cho mục tiêu
        target.damage(damage);
        Vector knockback = new Vector(0, 1.0, 0); // Hất mạnh hơn theo trục Y
        target.setVelocity(knockback);
        PlayerDataManager.showHologram(target, "attack", (int) damage);
    }

    // Phương thức để lấy sát thương cơ bản theo cấp độ
    private int getBaseDamageForLevel(int level) {
        // Ví dụ: Sát thương cơ bản tăng theo cấp độ
        // Bạn có thể thay đổi công thức này theo ý muốn
        return 5 + (level * 3); // Sát thương cơ bản bắt đầu từ 5, tăng 3 mỗi cấp độ
    }

    private void moveItem(ItemDisplay itemDisplay, Vector direction) {
        Location currentLocation = itemDisplay.getLocation().add(direction);
        itemDisplay.teleport(currentLocation);
    }
}
