package king.rpgtest.Class.MucSu.Skills.MucSu1;

import king.rpgtest.Class.MucSu.MucSuListener;
import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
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
import org.bukkit.util.Vector;

import java.util.List;

public class LinhHonBatDiet extends Skill {
    public LinhHonBatDiet(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast);
    }


    private final String name = super.getName();
    private int timeCast;
    @Override
    public void use(Player caster) {
        long timecast = 5000;
        if (!canActiveSkill(caster)) {
            caster.sendMessage(ChatColor.RED + "Bạn không thể sử dụng kỹ năng lúc này.");
            return;
        }

        activateSkill(caster);

        new CastHandler(
                getCast(),
                caster,
                () -> ThucHienSkill(caster),
                () -> deactivateSkill(caster),
                timecast
        ).start();
    }

    private void ThucHienSkill(Player player){
        double radius = 1.0; // Bán kính tìm kiếm ArmorStand
        Location location = player.getLocation();

        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        int levelSkill = playerData.getSkillLevel(name);
        switch(levelSkill){
            case 1: timeCast = 20; break;
            case 2: timeCast = 10; break;
            default: timeCast = 20; break;
        }
        startParticles(player, timeCast);
        PlayerDataManager.sendCountdownTitle(player, timeCast);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
                    player.sendMessage(ChatColor.RED + "Bạn đã chết và không thể hồi sinh ai đó.");
                    deactivateSkill(player);
                    cancel(); // Hủy runnable nếu caster đã chết
                    return;
                }

                deactivateSkill(player); // Hủy kích hoạt kỹ năng sau khi niệm chú xong
                for (Entity entity : player.getNearbyEntities(radius, radius, radius)) {
                    if (entity instanceof ArmorStand) {
                        ArmorStand armorStand = (ArmorStand) entity;
                        PersistentDataContainer container = armorStand.getPersistentDataContainer();

                        // Lấy thông tin từ MetaData
                        String playerName = container.get(new NamespacedKey(Main.getPlugin(), "player_deadth_name"), PersistentDataType.STRING);

                        if (playerName != null) {
                            List<Player> partyMembers = PartyManager.getPartyMembers(player);
                            boolean isInParty = partyMembers.stream()
                                    .anyMatch(partyMember -> partyMember.getName().equals(playerName));

                            if (isInParty) {
                                Player deadPlayer = player.getServer().getPlayer(playerName);
                                if (deadPlayer != null) {
                                    // Kiểm tra trạng thái chết
                                    if (PlayerDeathManager.isPlayerDead(deadPlayer.getUniqueId())) {
                                        new BukkitRunnable() {
                                            @Override
                                            public void run() {
                                                deadPlayer.teleport(location); // Di chuyển đến vị trí người chơi hiện tại
                                                deadPlayer.setGameMode(org.bukkit.GameMode.SURVIVAL);
                                                revivePlayer(deadPlayer, levelSkill);
                                                deadPlayer.sendMessage(ChatColor.GREEN + "Bạn đã được hồi sinh với 1/10 sức khỏe!");
                                                // Xóa ArmorStand
                                                armorStand.remove();
                                                deadPlayer.resetTitle();
                                                // Xóa khỏi danh sách chết
                                                PlayerDeathManager.removeDeadPlayer(deadPlayer.getUniqueId());
                                            }
                                        }.runTaskLater(Main.getPlugin(), 20L); // Chạy sau 1 giây
                                    } else {
                                        player.sendMessage(ChatColor.RED + "Player " + playerName + " is not dead.");
                                    }
                                } else {
                                    player.sendMessage(ChatColor.RED + "Player " + playerName + " not found online.");
                                }
                            } else {
                                player.sendMessage(ChatColor.RED + " Người này " + playerName + " không có trong party.");
                            }
                        }
                    }
                }
            }
        }.runTaskLater(Main.getPlugin(), timeCast * 20L); //20L = 1s
    }


    public void startParticles(Player player, int time) {
        // Tạo item Paper với CustomModelData = 130319
        ItemStack paperItem = new ItemStack(Material.PAPER);
        ItemMeta paperMeta = paperItem.getItemMeta();
        if (paperMeta != null) {
            paperMeta.setCustomModelData(130319); // Gán CustomModelData = 130319
            paperItem.setItemMeta(paperMeta);
        }

        // Lấy vị trí hiện tại của player và tạo ra ItemDisplay
        Location startLocation = player.getLocation().add(0, 5, 0); // Vị trí bắt đầu cách player 5 block lên trên
        ItemDisplay itemDisplay = (ItemDisplay) player.getWorld().spawnEntity(startLocation, EntityType.ITEM_DISPLAY);
        itemDisplay.setItemStack(paperItem); // Gắn item Paper vào ItemDisplay

        // Tính toán khoảng cách hạ xuống mỗi lần
        double fallDistance = 5.0 / time; // Số block cần di chuyển trong 1 giây (5 block xuống trong `time` giây)
        double stepDistance = fallDistance / 20; // Số block di chuyển mỗi tick (20 ticks = 1 giây)

        // Tạo một BukkitRunnable để hạ item từ từ xuống
        new BukkitRunnable() {
            private int elapsedTime = 0;

            @Override
            public void run() {
                if (elapsedTime < time * 20) { // Thực hiện mỗi tick trong tổng số time giây
                    // Cập nhật vị trí của ItemDisplay, di chuyển mượt mà
                    Location currentLocation = itemDisplay.getLocation();
                    itemDisplay.teleport(currentLocation.add(0, -stepDistance, 0)); // Di chuyển item xuống từ từ

                    elapsedTime++;
                } else {
                    // Sau khi hết thời gian, dừng di chuyển và gửi thông điệp cho người chơi
                    VongTronBungRa.VongTronBungRa(player, 3, 2.0, 50, 254, 253, 167, 0);
                    itemDisplay.remove(); // Xóa ItemDisplay
                    this.cancel(); // Dừng BukkitRunnable
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Chạy mỗi tick (1 tick = 1/20 giây) để tạo chuyển động mượt mà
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
