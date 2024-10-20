package king.rpgtest.Class.MucSu.Skills.MucSu1;

import king.rpgtest.Class.MucSu.MucSuListener;
import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public class LinhHonBatDiet extends Skill {
    public LinhHonBatDiet(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }

    private final int damage = super.getDamage();
    private final int levelreq = super.getLevelRequired();
    private final int cooldown = super.getCooldown();
    private final int mana = super.getMana();
    private final String getclass = super.getclassNAME();
    private final String name = super.getName();
    private final int level = super.getLevel();
    private final int maxlevel = super.getmaxLevel();

    @Override
    public void use(Player player) {
        double radius = 1.0; // Bán kính tìm kiếm ArmorStand
        int time = 5 * 20;
        Location location = player.getLocation();

        if (!canActiveSkill(player)) {
            player.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        activateSkill(player);
        startParticles(player, time);
        PotionEffect slowness = new PotionEffect(PotionEffectType.SLOW, time, 5); // 1 = mức độ chậm
        player.addPotionEffect(slowness);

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
                                        int skillLevel = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId()).getSkillLevel(name);

                                        new BukkitRunnable() {
                                            @Override
                                            public void run() {
                                                deadPlayer.teleport(location); // Di chuyển đến vị trí người chơi hiện tại
                                                deadPlayer.setGameMode(org.bukkit.GameMode.SURVIVAL);
                                                revivePlayer(deadPlayer, skillLevel);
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
                                player.sendMessage(ChatColor.RED + "Player " + playerName + " is not in your party.");
                            }
                        }
                    }
                }
            }
        }.runTaskLater(Main.getPlugin(), 100L);
    }


    public void startParticles(Player player, int time) {
        // Thời gian duy trì hiệu ứng (5 giây)
        final int duration = time; // 100 ticks = 5 giây

        // Chiều dài của cây thánh giá
        final double verticalLength = 2.0; // Chiều dài của trục Y
        final double horizontalLength = verticalLength * 2.0 / 3.0; // Chiều dài của trục X (2/3 chiều dài của trục Y)
        final double circleRadius = 1.0; // Bán kính của vòng tròn quay

        // Tạo một BukkitRunnable để lặp lại việc phát particles
        new BukkitRunnable() {
            int ticksLeft = duration;
            double angle = 0; // Góc hiện tại

            @Override
            public void run() {
                if (ticksLeft <= 0) {
                    this.cancel(); // Hủy task khi hết thời gian
                    return;
                }

                // Vị trí trên đầu của người chơi
                Location location = player.getLocation().add(0, 3, 0);

                // Tạo các particles dọc theo trục Y (thẳng đứng)
                for (double y = -verticalLength / 2; y <= verticalLength / 2; y += 0.6) {
                    Location verticalParticle = location.clone().add(0, y, 0);
                    player.getWorld().spawnParticle(Particle.REDSTONE, verticalParticle, 0, new Particle.DustOptions(MucSuListener.mucSu_Color, 1));
                }

                // Tạo các particles theo trục X (ngang) tại y = 0 (giữa trục Y)
                for (double x = -horizontalLength / 2; x <= horizontalLength / 2; x += 0.4) {
                    Location horizontalParticle = location.clone().add(x, 0, 0);
                    player.getWorld().spawnParticle(Particle.REDSTONE, horizontalParticle, 0, new Particle.DustOptions(MucSuListener.mucSu_Color, 1));
                }

                // Tạo particles quay vòng
                double rad = Math.toRadians(angle);
                double xOffset = circleRadius * Math.cos(rad);
                double zOffset = circleRadius * Math.sin(rad);
                Location circleParticleLocation = location.clone().add(xOffset, -1, zOffset);

                // Phát particles quay vòng
                player.getWorld().spawnParticle(Particle.REDSTONE, circleParticleLocation, 0, new Particle.DustOptions(MucSuListener.mucSu_Color, 1));

                // Cập nhật góc để tạo hiệu ứng quay vòng
                angle += 5; // Điều chỉnh tốc độ quay tại đây

                ticksLeft--; // Giảm thời gian còn lại
            }
        }.runTaskTimer(Main.getPlugin(), 0, 1); // 1 tick = 1/20 giây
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
