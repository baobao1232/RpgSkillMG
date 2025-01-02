package king.rpgtest.Class.BacThayPhaoSung.Skills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;

public class ConThinhNo extends Skill {
    public ConThinhNo(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast);
    }

    private final int damage = super.getDamage();
    private final String name = super.getName();

    public void use(Player caster) {
        if(!canActiveSkill(caster)){
            return;
        }
        activateSkill(caster);
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(caster.getUniqueId());
        int skillLevel = playerData.getSkillLevel(name);
        Location location = caster.getLocation(); // Lấy vị trí của người chơi
        int particleCount = 200; // Số lượng particle tăng lên
        double baseRadius = 1.0; // Bán kính tối thiểu của hình cầu
        double maxRadius = baseRadius + (skillLevel * 0.7); // Bán kính tối đa dựa trên cấp độ kỹ năng
        int duration = 30; // Thời gian hiệu ứng trong ticks (1.5 giây)

        // Lấy danh sách các thành viên trong party của caster
        List<Player> partyMembers = PartyManager.getPartyMembers(caster);

        new BukkitRunnable() {
            int ticks = 0; // Biến để theo dõi thời gian

            @Override
            public void run() {
                if (PlayerDeathManager.isPlayerDead(caster.getUniqueId())) {
                    deactivateSkill(caster);
                    cancel();
                    return;
                }

                if (ticks > duration) { // Dừng khi hết thời gian
                    deactivateSkill(caster);
                    cancel();
                    return;
                }

                deactivateSkill(caster);

                // Tăng bán kính theo thời gian, giới hạn ở bán kính tối đa
                double currentRadius = Math.min(maxRadius, baseRadius * (1 + (double) ticks * 9 / duration)); // Nhân với 4 để tăng tốc độ

                // Lấy danh sách các LivingEntity trong bán kính maxRadius
                for (LivingEntity entity : caster.getWorld().getLivingEntities()) {
                    if (entity.getLocation().distance(location) <= currentRadius && entity != caster) { // Kiểm tra xem entity có trong bán kính không
                        // Kiểm tra nếu entity là một thành viên trong party, nếu có thì bỏ qua
                        if (entity instanceof Player && partyMembers.contains(entity)) {
                            continue; // Bỏ qua thành viên trong party
                        }

                        // Tính toán hướng để hất tung
                        Vector direction = entity.getLocation().toVector().subtract(location.toVector()).normalize().multiply(3); // Hất tung ra ngoài 3m
                        entity.setVelocity(direction); // Hất tung entity
                    }
                }

                for (int i = 0; i < particleCount; i++) {
                    double theta = Math.random() * Math.PI; // Góc trên trục y
                    double phi = Math.random() * 2 * Math.PI; // Góc trên mặt phẳng x-z

                    // Sử dụng currentRadius để giữ particles trong bán kính của skill
                    double radius = currentRadius; // Giữ particles trong currentRadius
                    double x = radius * Math.sin(theta) * Math.cos(phi);
                    double y = radius * Math.cos(theta);
                    double z = radius * Math.sin(theta) * Math.sin(phi);

                    // Tạo particle ở vị trí tương ứng
                    location.add(x, y, z);
                    caster.getWorld().spawnParticle(Particle.REDSTONE, location, 1, new Particle.DustOptions(org.bukkit.Color.fromRGB(255, 0, 0), 1));
                    location.subtract(x, y, z); // Quay lại vị trí gốc
                }

                // Kiểm tra và dừng nếu currentRadius đạt maxRadius
                if (currentRadius >= maxRadius) {
                    cancel();
                }

                ticks++; // Tăng số ticks
            }

        }.runTaskTimer(Main.getPlugin(), 0, 1); // Giữ lại khoảng thời gian 1 tick cho tốc độ nhanh
    }

}
