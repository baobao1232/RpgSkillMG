package king.rpgtest.Class.MucSu.Skills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.effect.HealParticles;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.regex.Pattern;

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

    @Override
    public void use(Player player) {
        skillLocation = player.getLocation(); // Cập nhật biến trường
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        Integer skillLevel = playerData.getSkillLevel(name);

        double finalRadius = skillLevel * radius;
        ItemStack paperitem = new ItemStack(Material.PAPER);
        PotionEffect slowness = new PotionEffect(PotionEffectType.SLOW, 5 * 20, 1); // 1 = mức độ chậm
        player.addPotionEffect(slowness);

        // Hiển thị hologram ngay lập tức và cập nhật mỗi giây
        PlayerDataManager.showHologramSkill(player, paperitem, 1311401, 1311405, 5);

        // Kích hoạt skill hồi máu sau 5 giây
        new BukkitRunnable() {
            @Override
            public void run() {
                // Hồi máu cho party đứng trong vòng
                new BukkitRunnable() {
                    private int duration = initialDuration;

                    @Override
                    public void run() {
                        if (duration <= 0) {
                            cancel();
                            return;
                        }

                        createLightCircle(finalRadius);
                        healPlayersInArea(player, finalRadius);

                        duration--;
                    }
                }.runTaskTimer(Main.getPlugin(), 0L, 60L); // Cập nhật mỗi giây (20L = 1 giây)
            }
        }.runTaskLater(Main.getPlugin(), 100L); // 100L tương ứng với 5 giây
    }

    private void createLightCircle(double finalRadius) {
        new BukkitRunnable() {
            @Override
            public void run() {
                // Tạo vòng ánh sáng xung quanh vị trí
                int particlesPerCircle = 360 / 5; // Tăng độ phân giải vòng tròn
                for (int i = 0; i < particlesPerCircle; i++) {
                    double angle = (i * 360.0 / particlesPerCircle) * Math.PI / 180;
                    double x = finalRadius * Math.cos(angle);
                    double z = finalRadius * Math.sin(angle);
                    Location particleLocation = skillLocation.clone().add(x, 0, z);
                    Color lightYellow = Color.fromRGB(85, 242, 250);

                    particleLocation.getWorld().spawnParticle(Particle.REDSTONE, particleLocation, 1, new Particle.DustOptions(lightYellow, 1.0f));
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 5L); // Cập nhật mỗi 5 tick để tạo vòng ánh sáng
    }


    private void healPlayersInArea(Player originPlayer, double finalRadius) {
        for (Player partyMember : PartyManager.getPartyMembers(originPlayer)) {
            double distance = partyMember.getLocation().distance(skillLocation);
            if (distance <= finalRadius) {
                double healAmount = 2.0; // Số máu hồi

                // Ví dụ: Thông báo có màu sắc
                PlayerDataManager.showHologram(partyMember, ChatColor.of("#55f2fa") + "+ " + healAmount);

                // Hiển thị hologram với thông báo đã có màu sắc
                HealParticles.createHealParticles(partyMember);
                partyMember.setHealth(Math.min(partyMember.getHealth() + healAmount, partyMember.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue()));
            }
        }
    }


}