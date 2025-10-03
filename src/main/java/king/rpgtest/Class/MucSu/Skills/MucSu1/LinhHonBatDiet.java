package king.rpgtest.Class.MucSu.Skills.MucSu1;

import king.rpgtest.Class.MucSu.MucSuListener;
import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import king.rpgtest.effect.VongTronBungRa;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

import java.util.List;
import java.util.Map;

public class LinhHonBatDiet extends Skill {
    public LinhHonBatDiet(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }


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

    private void ThucHienSkill(Player player) {

        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        int levelSkill = playerData.getSkillLevel(name);
        int timecast = 3; // 3 giây chờ hồi sinh

        // Bắt đầu hiệu ứng xoay ItemDisplay
        startParticles(player, timecast);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
                    player.sendMessage(ChatColor.RED + "Bạn đã chết và không thể hồi sinh ai đó.");
                    deactivateSkill(player);
                    cancel();
                    return;
                }

                new BukkitRunnable() {
                    @Override
                    public void run() {
                        checkReviveTargets(player, levelSkill);
                    }
                }.runTaskLater(Main.getPlugin(), 40L); // Chạy sau 2 giây
            }
        }.runTaskLater(Main.getPlugin(), timecast * 20L); // Chạy sau 3 giây
        deactivateSkill(player);
    }

    public void startParticles(Player player, int time) {
        player.sendMessage("Con di me may");
        ItemStack paperItem = new ItemStack(Material.PAPER);
        ItemMeta paperMeta = paperItem.getItemMeta();
        if (paperMeta != null) {
            paperMeta.setCustomModelData(130319);
            paperItem.setItemMeta(paperMeta);
        }

        // **Tạo ItemDisplay ngay trên đầu player**
        Location spawnLocation = player.getLocation().add(0, 2.2, 0);
        ItemDisplay itemDisplay = (ItemDisplay) player.getWorld().spawnEntity(spawnLocation, EntityType.ITEM_DISPLAY);
        itemDisplay.setItemStack(paperItem);

        new BukkitRunnable() {
            float rotation = 0;
            int elapsedTime = 0;

            @Override
            public void run() {
                if (!player.isOnline() || elapsedTime >= time * 20) {
                    itemDisplay.remove();
                    this.cancel();
                    return;
                }

                // **Giữ ItemDisplay ở trên đầu player**
                Location newLocation = player.getLocation().add(0, 2.2, 0);
                itemDisplay.teleport(newLocation);

                // **Xoay quanh trục Y tại chỗ**
                rotation += 10;
                if (rotation >= 360) rotation -= 360;
                itemDisplay.setRotation(rotation, 0);

                elapsedTime++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L);
    }


    private void showReviveEffect(Player player) {
        Location loc = player.getLocation();

        // Hiệu ứng vòng sáng xung quanh
        for (int i = 0; i < 30; i++) {
            double angle = i * Math.PI / 15;
            double x = Math.cos(angle) * 1.8;
            double z = Math.sin(angle) * 1.8;
            Location particleLoc = loc.clone().add(x, 0.3, z);

            player.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, particleLoc, 1, 0, 0, 0, 0);
        }

        // Hiệu ứng ánh sáng từ mặt đất đi lên
        new BukkitRunnable() {
            int count = 0;
            @Override
            public void run() {
                if (count >= 10) {
                    this.cancel();
                    return;
                }

                player.getWorld().spawnParticle(Particle.END_ROD, loc.clone().add(0, count * 0.3, 0), 10, 0.3, 0.3, 0.3, 0.1);
                count++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 5L);

        // Hiệu ứng ánh sáng chớp lóe
        new BukkitRunnable() {
            @Override
            public void run() {
                player.getWorld().spawnParticle(Particle.FLASH, loc, 1);
            }
        }.runTaskLater(Main.getPlugin(), 20L); // Phát sáng sau 1 giây

        // Âm thanh mạnh hơn khi hồi sinh
        player.getWorld().playSound(loc, Sound.ENTITY_PLAYER_LEVELUP, 1.5f, 1.0f);
    }


    /**
     * Kiểm tra và hồi sinh người chơi nếu có trong phạm vi.
     */
    private void checkReviveTargets(Player player, int levelSkill) {
        double radius = 1.0;

        for (Entity entity : player.getNearbyEntities(radius, radius, radius)) {
            if (entity instanceof ArmorStand) {
                ArmorStand armorStand = (ArmorStand) entity;
                PersistentDataContainer container = armorStand.getPersistentDataContainer();

                String playerName = container.get(new NamespacedKey(Main.getPlugin(), "player_deadth_name"), PersistentDataType.STRING);
                if (playerName != null) {
                    List<Player> partyMembers = PartyManager.getPartyMembers(player);
                    boolean isInParty = partyMembers.stream().anyMatch(p -> p.getName().equals(playerName));

                    if (isInParty) {
                        Player deadPlayer = player.getServer().getPlayer(playerName);
                        if (deadPlayer != null && PlayerDeathManager.isPlayerDead(deadPlayer.getUniqueId())) {
                            showReviveEffect(player);
                            revivePlayer(deadPlayer, levelSkill);
                            deadPlayer.sendMessage(ChatColor.GREEN + "Bạn đã được hồi sinh!");
                            deadPlayer.teleport(armorStand.getLocation());
                            deadPlayer.setGameMode(org.bukkit.GameMode.SURVIVAL);
                            deadPlayer.resetTitle();
                            armorStand.remove();
                            PlayerDeathManager.removeDeadPlayer(deadPlayer.getUniqueId());
                            deactivateSkill(player);
                        }
                    } else {
                        player.sendMessage(ChatColor.RED + "Người này không có trong party.");
                    }
                }
            }
        }
    }

    public void revivePlayer(Player deadPlayer, int skillLevel) {
        // Lấy giá trị máu tối đa của người chơi
        double maxHealth = deadPlayer.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue();

        // Tính toán lượng máu hồi phục dựa trên cấp độ kỹ năng
        // Ví dụ: cứ mỗi cấp độ tăng thêm 10% máu hồi phục
        double healthRecoveryPercentage = 0.1 * skillLevel; // 10% tăng lên cho mỗi cấp độ
        if (healthRecoveryPercentage > 1.0) {
            healthRecoveryPercentage = 1.0; // Đảm bảo không hồi phục nhiều hơn 100% máu tối đa
        }

        double recoveryAmount = maxHealth * healthRecoveryPercentage;

        // Set health mới cho người chơi
        double newHealth = Math.min(deadPlayer.getHealth() + recoveryAmount, maxHealth);
        deadPlayer.setHealth(newHealth);
    }

}
