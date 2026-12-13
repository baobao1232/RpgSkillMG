package king.rpgtest.Class.KiSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Map;

public class KhieuKhich extends Skill {

    public KhieuKhich(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }

    private final String name = super.getName();
    private int timeKeo;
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

    public void ThucHienSkill(Player player){
        deactivateSkill(player);
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        int levelSkill = playerData.getSkillLevel(name);

        int radius = switch (levelSkill) {
            case 1 -> 2;
            case 2 -> 5;
            case 3 -> 7;
            default -> 1;
        };

        int cuongcheTime = switch (levelSkill) {
            case 1 -> 2;
            case 2 -> 4;
            case 3 -> 5;
            default -> 1;
        };

        Vector eyeDirection = player.getEyeLocation().getDirection().normalize();

        // Lọc thực thể sống trong bán kính, chỉ lấy những entity trước mặt
        List<LivingEntity> nearbyEntities = player.getNearbyEntities(radius, radius, radius).stream()
                .filter(e -> e instanceof LivingEntity && !(e instanceof ArmorStand)) // Bỏ qua ArmorStand
                .map(e -> (LivingEntity) e)
                .filter(entity -> {
                    Vector toEntity = entity.getLocation().toVector().subtract(player.getLocation().toVector()).normalize();
                    return player.getEyeLocation().getDirection().dot(toEntity) > 0.5; // Trong khoảng 60 độ trước mặt
                })
                .toList();

        SkillManager.itemdisplaySkill(player,null, Material.PAPER, 2182, 2186, 2, 0, 0, 0, 0);

        for(LivingEntity entity:nearbyEntities)
            king.rpgtest.CombatSystem.Mobs.ThreatManager.taunt(player,entity,cuongcheTime);

        new BukkitRunnable() {
            long endTime = System.currentTimeMillis() + (cuongcheTime * 1000);

            @Override
            public void run() {
                if (!player.isOnline() || PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
                    deactivateSkill(player);
                    cancel();
                    return;
                }

                if (System.currentTimeMillis() >= endTime) {
                    cancel();
                    return;
                }

                for (LivingEntity entity : nearbyEntities) {
                    if (!entity.isDead()) {
                        // Mob sẽ bị cưỡng chế tấn công player
                        if (entity instanceof Mob mob) {
                            if(!king.rpgtest.CombatSystem.Mobs.ThreatManager.manages(mob))mob.setTarget(player);
                        } else {
                            // Player hoặc các entity khác thì kéo về phía caster
                            Vector dir = player.getLocation().toVector().subtract(entity.getLocation().toVector()).normalize();
                            entity.setVelocity(dir.multiply(0.2));
                        }

                        // Nếu là người chơi, khoá kỹ năng
                        if (entity instanceof Player targetPlayer) {
                            SkillManager.lockAllSkills(targetPlayer, cuongcheTime);
                        }
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 2L); // Mỗi 0.1s
    }


}
