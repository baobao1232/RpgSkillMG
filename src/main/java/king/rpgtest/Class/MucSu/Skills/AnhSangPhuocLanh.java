package king.rpgtest.Class.MucSu.Skills;

import king.rpgtest.Class.MucSu.MucSuListener;
import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import king.rpgtest.effect.HealParticles;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

public class AnhSangPhuocLanh extends Skill {

    public AnhSangPhuocLanh(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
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

    private final double radius = 1.5; // Bán kính vòng ánh sáng
    private final int initialDuration = 60; // Thời gian vòng tồn tại (giây)
    private Location skillLocation;
    private BukkitTask lightCircleTask;
    private BukkitTask healTask;

    @Override
    public void use(Player player) {
        if (!canActiveSkill(player)) {
            player.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        activateSkill(player);

        skillLocation = player.getLocation(); // Cập nhật biến trường
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        Integer skillLevel = playerData.getSkillLevel(name);

        double finalRadius = skillLevel * radius;
        int totalHeal = SkillManager.healAmout(player, 3, 0.5);


        PotionEffect slowness = new PotionEffect(PotionEffectType.SLOW, 5 * 20, 5); // 1 = mức độ chậm
        player.addPotionEffect(slowness);

        // Hiển thị hologram ngay lập tức
        ItemStack paperitem = new ItemStack(Material.PAPER);
        PlayerDataManager.showHologramSkill(player, paperitem, 1311401, 1311405, 5, "DAU");

        // Sau 5 giây, hủy kích hoạt kỹ năng
        new BukkitRunnable() {
            @Override
            public void run() {
                deactivateSkill(player); // Hủy kích hoạt kỹ năng sau khi niệm chú xong

                // Bắt đầu hồi máu và tạo vòng ánh sáng
                healTask = new BukkitRunnable() {
                    private int duration = initialDuration;

                    @Override
                    public void run() {
                        if (duration <= 0) {
                            cancel();
                            if (lightCircleTask != null) {
                                lightCircleTask.cancel(); // Hủy task ánh sáng khi thời gian kết thúc
                            }
                            return;
                        }

                        createLightCircle(finalRadius);
                        healPlayersInArea(player, finalRadius, totalHeal);
                        duration--;
                    }
                }.runTaskTimer(Main.getPlugin(), 0L, 60L); // Cập nhật mỗi giây

                // Tạo vòng ánh sáng sau khi hồi máu đã được kích hoạt
                lightCircleTask = new BukkitRunnable() {
                    @Override
                    public void run() {
                        // Tạo vòng ánh sáng xung quanh vị trí
                        int particlesPerCircle = 360 / 5; // Tăng độ phân giải vòng tròn
                        for (int i = 0; i < particlesPerCircle; i++) {
                            double angle = (i * 360.0 / particlesPerCircle) * Math.PI / 180;
                            double x = finalRadius * Math.cos(angle);
                            double z = finalRadius * Math.sin(angle);
                            Location particleLocation = skillLocation.clone().add(x, 0, z);
                            Color lightYellow = Color.fromRGB(54, 255, 148);

                            particleLocation.getWorld().spawnParticle(Particle.REDSTONE, particleLocation, 1, new Particle.DustOptions(lightYellow, 1f));
                        }
                    }
                }.runTaskTimer(Main.getPlugin(), 0L, 5L); // Cập nhật mỗi 5 tick để tạo vòng ánh sáng
            }
        }.runTaskLater(Main.getPlugin(), 100L); // 100L tương ứng với 5 giây
    }



    private void createLightCircle(double finalRadius) {
        if (lightCircleTask != null) {
            lightCircleTask.cancel(); // Hủy task ánh sáng nếu đã tồn tại
        }

        lightCircleTask = new BukkitRunnable() {
            @Override
            public void run() {
                // Tạo vòng ánh sáng xung quanh vị trí
                int particlesPerCircle = 360 / 5; // Tăng độ phân giải vòng tròn
                for (int i = 0; i < particlesPerCircle; i++) {
                    double angle = (i * 360.0 / particlesPerCircle) * Math.PI / 180;
                    double x = finalRadius * Math.cos(angle);
                    double z = finalRadius * Math.sin(angle);
                    Location particleLocation = skillLocation.clone().add(x, 0, z);
                    Color lightYellow = Color.fromRGB(54, 255, 148);

                    particleLocation.getWorld().spawnParticle(Particle.REDSTONE, particleLocation, 1, new Particle.DustOptions(lightYellow, 1f));
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 5L); // Cập nhật mỗi 5 tick để tạo vòng ánh sáng
    }

    private void healPlayersInArea(Player originPlayer, double finalRadius, int totalHeal) {
        for (Player partyMember : PartyManager.getPartyMembers(originPlayer)) {
            double distance = partyMember.getLocation().distance(skillLocation);
            if (distance <= finalRadius) {
                PlayerDataManager.showHologram(partyMember, "buff", totalHeal);
                HealParticles.createHealParticles(partyMember);
                partyMember.setHealth(Math.min(partyMember.getHealth() + totalHeal, partyMember.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue()));
            }
        }
    }

}