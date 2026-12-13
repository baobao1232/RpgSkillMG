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
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Map;

public class GamRu extends Skill {

    private int radius; // Bán kính tác dụng của skill

    public GamRu(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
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

    public void ThucHienSkill(Player player){
        deactivateSkill(player);
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        int levelSkill = playerData.getSkillLevel(name);

        int radius = (levelSkill == 1) ? 2 : (levelSkill == 2) ? 5 : (levelSkill == 3) ? 7 : 1;
        int cuongcheTime = (levelSkill == 1) ? 2 : (levelSkill == 2) ? 4 : (levelSkill == 3) ? 5 : 1;
        // Lấy danh sách các thực thể sống xung quanh trong bán kính 10 block
        List<LivingEntity> nearbyEntities = player.getNearbyEntities(radius, radius, radius).stream()
                .filter(entity -> entity instanceof LivingEntity && !(entity instanceof ArmorStand))
                .map(entity -> (LivingEntity) entity)
                .toList();

        // Khóa skill của các player trong danh sách ngay lập tức
        for (LivingEntity entity : nearbyEntities) {
            if (entity instanceof Player) {
                Player targetPlayer = (Player) entity;
                SkillManager.lockAllSkills(targetPlayer, cuongcheTime); // Khóa skill trong cuongcheTime giây
            }
        }

        SkillManager.itemdisplaySkill(player,null, Material.PAPER, 2182, 2186, 2, 0,0,0, 0);
        SkillManager.itemdisplaySkill(player, null, Material.PAPER, 2815, 2821, 4, 90,0,0,0);
        // Tạo task cưỡng chế di chuyển trong 3 giây
        for(LivingEntity entity:nearbyEntities)
            king.rpgtest.CombatSystem.Mobs.ThreatManager.taunt(player,entity,cuongcheTime);

        new BukkitRunnable() {
            long endTime = System.currentTimeMillis() + (cuongcheTime * 1000); // 3 giây

            @Override
            public void run() {

                if (!player.isOnline() || PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
                    deactivateSkill(player);
                    cancel(); // Hủy runnable nếu caster đã chết
                    return;
                }

                if (System.currentTimeMillis() >= endTime) {
                    cancel(); // Dừng task sau 3 giây
                } else {
                    for (LivingEntity entity : nearbyEntities) {
                        if (!entity.isDead()) {
                            // Nếu là mob (quái), chuyển mục tiêu sang player
                            if (entity instanceof Mob) {
                                if(!king.rpgtest.CombatSystem.Mobs.ThreatManager.manages(entity))((Mob) entity).setTarget(player);
                            } else {
                                // Tính toán vector hướng đến player và kéo entity về phía player
                                Vector direction = player.getLocation().toVector().subtract(entity.getLocation().toVector()).normalize();
                                entity.setVelocity(direction.multiply(0.2)); // Điều chỉnh lực kéo
                            }
                        }
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 2L); // Chạy mỗi 2 tick (0.1 giây)
    }
}
