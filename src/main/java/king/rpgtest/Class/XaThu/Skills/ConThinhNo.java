package king.rpgtest.Class.XaThu.Skills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Map;

public class ConThinhNo extends Skill {
    public ConThinhNo(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }

    private final int damage = super.getDamage();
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

    private void ThucHienSkill(Player caster){

        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        int skillLevel = playerData.getSkillLevel(name);
        Location location = caster.getLocation(); // Lấy vị trí của người chơi
        int particleCount = 200; // Số lượng particle tăng lên
        double baseRadius = 1.0; // Bán kính tối thiểu của hình cầu
        double maxRadius = baseRadius + (skillLevel * 1.5); // Bán kính tối đa dựa trên cấp độ kỹ năng
        int scale = (int) maxRadius + 2;

        int duration = 30; // Thời gian hiệu ứng trong ticks (1.5 giây)

        // Lấy danh sách các thành viên trong party của caster
        List<Player> partyMembers = PartyManager.getPartyMembers(caster);
        SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2745, 2751, scale, 0,0,0,0);
        SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2745, 2751, scale, 90,0,0,0);
        SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2745, 2751, scale, 90,45,0,0);
        SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2745, 2751, scale, 90,-45,0,0);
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

                        if (entity instanceof ArmorStand){
                            continue;
                        }

                        // Tính toán hướng để hất tung
                        Vector direction = entity.getLocation().toVector().subtract(location.toVector()).normalize().multiply(3); // Hất tung ra ngoài 3m
                        entity.setVelocity(direction); // Hất tung entity
                    }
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
