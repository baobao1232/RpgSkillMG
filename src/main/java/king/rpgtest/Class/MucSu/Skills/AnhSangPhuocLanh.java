package king.rpgtest.Class.MucSu.Skills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.effect.HealParticles;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class AnhSangPhuocLanh extends Skill {

    private final double radius = 5.0; // Bán kính vòng ánh sáng
    private final int initialDuration = 60; // Thời gian vòng tồn tại (giây)
    private Location skillLocation; // Biến trường để lưu trữ vị trí

    public AnhSangPhuocLanh(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel);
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
        skillLocation = player.getLocation(); // Cập nhật biến trường

        // Tạo vòng ánh sáng
        createLightCircle();

        // Hồi máu cho party đứng trong vòng
        new BukkitRunnable() {
            private int duration = initialDuration; // Thay đổi biến cục bộ thành biến trường

            @Override
            public void run() {
                if (duration <= 0) {
                    cancel(); // Hủy công việc khi hết thời gian
                    return;
                }

                healPlayersInArea(player);

                duration--;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 60L); // Cập nhật mỗi giây
    }

    private void createLightCircle() {
        new BukkitRunnable() {
            @Override
            public void run() {
                // Tạo vòng ánh sáng xung quanh vị trí
                for (int i = 0; i < 360; i += 10) {
                    double angle = i * Math.PI / 180;
                    double x = radius * Math.cos(angle);
                    double z = radius * Math.sin(angle);
                    Location particleLocation = skillLocation.clone().add(x, 0, z);
                    // Sử dụng Particle.REDSTONE với màu xanh lá cây
                    particleLocation.getWorld().spawnParticle(Particle.REDSTONE, particleLocation, 1, new Particle.DustOptions(Color.GREEN, 1.0f));
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 5L); // Cập nhật mỗi 5 tick để tạo vòng ánh sáng
    }

    private void healPlayersInArea(Player originPlayer) {
//        for (Entity entity : skillLocation.getWorld().getNearbyEntities(skillLocation, radius, radius, radius)) {
//            if (entity instanceof Player) {
//                Player player = (Player) entity;
//                if (player.getLocation().distance(skillLocation) <= radius) {
//                    double healAmount = 2.0; // Số máu hồi
//                    PlayerDataManager.showHologram(player, "+ " + healAmount);
//                    HealParticles.createHealParticles(player);
//                    player.setHealth(Math.min(player.getHealth() + healAmount, player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue()));
//                }
//            }
//        }

        // Hồi máu cho thành viên trong team của player gốc
        // Giả sử bạn có một phương thức để lấy tất cả các thành viên trong party của player
        // Tùy thuộc vào cách bạn quản lý party, bạn có thể cần phải điều chỉnh phương thức này
        for (Player partyMember : PartyManager.getPartyMembers(originPlayer)) {
            if (partyMember.getLocation().distance(skillLocation) <= radius) {
                double healAmount = 2.0; // Số máu hồi
                PlayerDataManager.showHologram(partyMember, "+ " + healAmount);
                HealParticles.createHealParticles(partyMember);
                partyMember.setHealth(Math.min(partyMember.getHealth() + healAmount, partyMember.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue()));
            }
        }
    }
}
