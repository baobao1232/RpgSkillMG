package king.rpgtest.Class.ThuatSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class HuyetLinhThuat extends Skill {

    public HuyetLinhThuat(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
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

    public void ThucHienSkill(Player caster){
        deactivateSkill(caster);
        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        if(playerData==null)return;
        int levelSkill = playerData.getSkillLevel(name);

        double radius = 2 + levelSkill; // Bán kính để hút máu
        double chanceHut = (levelSkill == 1) ? 0.02 : (levelSkill == 3) ? 0.04 : (levelSkill == 5) ? 0.05 : (levelSkill == 7) ? 0.07 : 0.01;
        int scale = (int) radius + 2;
        double totalHealthStolen = 0; // Tổng số máu đã hút

        SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2744, 2751, scale, 90,0,0,0);
        // Lấy danh sách các LivingEntity trong bán kính
        List<LivingEntity> entitiesInRange = caster.getWorld().getLivingEntities().stream()
                .filter(entity -> entity.getLocation().distance(caster.getLocation()) <= radius && entity != caster)
                .collect(Collectors.toList());

        // Hút 5% máu từ mỗi LivingEntity
        for (LivingEntity entity : entitiesInRange) {
            double healthToSteal = entity.getHealth() * chanceHut; // 5% máu
            double drained=king.rpgtest.PlayerData.DamageSystem.dealFixedSkillDamage(caster,entity,healthToSteal,true);
            if(drained<=0)continue;
            totalHealthStolen+=drained;

            // Lấy vị trí của LivingEntity
            Location entityLocation = entity.getLocation();

            // Sử dụng Runnable để tạo particles bay lên và về caster
            new BukkitRunnable() {
                int ticks = 0; // Đếm số ticks đã trôi qua

                @Override
                public void run() {
                    if(!caster.isOnline()||caster.isDead()||king.rpgtest.PlayerDeathSystem.PlayerDeathManager.isPlayerDead(caster.getUniqueId())||PlayerDataManager.getCharacterData(caster)!=playerData||!caster.getWorld().equals(entityLocation.getWorld())){cancel();return;}
                    // Lấy vị trí hiện tại của caster mỗi lần lặp
                    Location casterLocation = caster.getLocation();

                    // Phần 1: Tạo particles bay lên
                    if (ticks < 10) { // 10 ticks để particles bay lên
                        entity.getWorld().spawnParticle(Particle.DUST,
                                entityLocation.add(0, 0.2, 0), // Tạo particles bay lên
                                1, new Particle.DustOptions(Color.fromRGB(255, 0, 0), 1.0f));
                    }
                    // Phần 2: Tạo particles bay từ entity về caster
                    else if (ticks < 30) { // Từ tick 10 đến tick 30 để particles quay về
                        // Tính toán vector hướng từ entity đến caster tại thời điểm này
                        Vector direction = casterLocation.toVector().subtract(entityLocation.toVector()).normalize();

                        double progress = (ticks - 10) / 20.0; // Tính toán tiến trình từ 0 đến 1
                        double offsetX = direction.getX() * progress * 0.5; // Độ lệch theo trục X
                        double offsetY = direction.getY() * progress * 0.5; // Độ lệch theo trục Y
                        double offsetZ = direction.getZ() * progress * 0.5; // Độ lệch theo trục Z

                        entity.getWorld().spawnParticle(Particle.DUST,
                                entityLocation.add(offsetX, offsetY, offsetZ), // Đổi vị trí particles
                                1, new Particle.DustOptions(Color.fromRGB(255, 0, 0), 1.0f));
                    } else {
                        cancel(); // Dừng runnable sau khi hoàn thành
                    }
                    ticks++;
                }
            }.runTaskTimer(Main.getPlugin(), 0, 1); // Thay 'Main.getPlugin()' bằng instance của plugin của bạn

        }

        // Hồi máu cho caster
        if (totalHealthStolen > 0) {
            king.rpgtest.CombatSystem.Mobs.ThreatManager.heal(caster,caster,totalHealthStolen);
        }
    }

}
