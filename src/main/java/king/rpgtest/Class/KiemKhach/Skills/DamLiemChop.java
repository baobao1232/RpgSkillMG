package king.rpgtest.Class.KiemKhach.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerUntil;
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
import java.util.stream.Collectors;

public class DamLiemChop extends Skill {
    public DamLiemChop(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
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

    private void ThucHienSkill(Player caster) {
        PlayerDataManager.showHoloSkill(caster, name);
        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        int levelSkill = playerData.getSkillLevel(name);
        int baseDamage = damage + levelSkill * 3;
        Vector direction = caster.getLocation().getDirection().normalize();

        // Tạo vị trí bắt đầu (ngay trước mặt người chơi, cao hơn 1 block)
        Location startLocation = caster.getLocation().add(direction.clone().multiply(1.5)).add(0, 1, 0);

        // Kiểm tra xem có LivingEntity nào trong khoảng cách 2 block ở trước mặt không
        List<LivingEntity> targets = caster.getWorld().getEntitiesByClass(LivingEntity.class).stream()
                .filter(entity -> !(entity instanceof ArmorStand))
                .filter(entity -> entity.getLocation().distance(startLocation.clone().add(direction.clone().multiply(2))) <= 3)
                .collect(Collectors.toList());


        if (!targets.isEmpty()) {
            // Nếu có mục tiêu, gây sát thương cho mục tiêu đầu tiên
            LivingEntity target = targets.get(0);
            if (SkillManager.isTargetInParty(caster, target)) {
                return;
            }

            caster.swingMainHand();

            // Gây sát thương cho mục tiêu
            for (int j = 0; j < levelSkill * 2; j++) {
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        if (target.isDead()){
                            cancel();
                            deactivateSkill(caster);
                            return;
                        }
                        // Gây sát thương cho mục tiêu
                        DamageSystem.dealDamage(caster, target, damage, false, false, 1.5);
                        spawnModel(caster, target);
                        caster.getWorld().playSound(target.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, 1.0f);

                    }
                }.runTaskLater(Main.getPlugin(), 5); // Chạy mỗi lần cách nhau 0.5 giây (10 ticks)
            }
        }
        deactivateSkill(caster);
    }
    

    private void spawnModel(Player caster, LivingEntity target){
        Location frontLoc = caster.getLocation().clone();
        frontLoc.add(frontLoc.getDirection().normalize().multiply(1)); // tiến 1 block
        frontLoc.setY(frontLoc.getY() + 1.2); // nâng lên ngang ngực

        new BukkitRunnable() {
            @Override
            public void run() {
                caster.swingMainHand();

                SkillManager.itemdisplaySkill(caster,frontLoc, Material.PAPER, 2195, 2200, 1, 0, 0, 0, 0);
                SkillManager.itemdisplaySkill(target, null, Material.PAPER, 2563, 2570, 2,0,0,0,0);
            }
        }.runTaskLater(Main.getPlugin(), 6L); // 6 ticks = 0.3 giây

        new BukkitRunnable() {
            @Override
            public void run() {
                caster.swingMainHand();
                SkillManager.itemdisplaySkill(caster,frontLoc, Material.PAPER, 2195, 2200, 1, 0, 0, 0, 0);
                SkillManager.itemdisplaySkill(target, null, Material.PAPER, 2563, 2570, 2,0,0,0,0);
            }
        }.runTaskLater(Main.getPlugin(), 12L); // 12 ticks = 0.6 giây

        new BukkitRunnable() {
            @Override
            public void run() {
                caster.swingMainHand();
                SkillManager.itemdisplaySkill(caster,frontLoc, Material.PAPER, 2195, 2200, 1, 0, 0, 0, 0);
                SkillManager.itemdisplaySkill(target, null, Material.PAPER, 2563, 2570, 2,0,0,0,0);
            }
        }.runTaskLater(Main.getPlugin(), 18L); // 18 ticks = 0.9 giây
    }
}
