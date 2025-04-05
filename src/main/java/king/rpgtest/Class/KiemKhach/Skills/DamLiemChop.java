package king.rpgtest.Class.KiemKhach.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerUntil;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.stream.Collectors;

public class DamLiemChop extends Skill {
    public DamLiemChop(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast);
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
                .filter(entity -> entity.getLocation().distance(startLocation.clone().add(direction.clone().multiply(2))) <= 3)
                .collect(Collectors.toList());

        if (!targets.isEmpty()) {
            // Nếu có mục tiêu, gây sát thương cho mục tiêu đầu tiên
            LivingEntity target = targets.get(0);
            if (SkillManager.isTargetInParty(caster, target)) {
                return;
            }

            caster.swingMainHand();
            int finalDmg = SkillManager.tinhDmgSkill(caster, baseDamage, name, 1.5, target);

            // Kiểm tra xem mục tiêu có phải là Player và có thể phản đòn không
            if (target instanceof Player && SkillManager.onPhanDmg((Player) target)) {
                // Phản sát thương cho caster
                caster.damage(finalDmg);
                PlayerDataManager.showHologram(caster, "attack", (int) finalDmg); // Hiển thị hologram cho caster
                return; // Dừng lại sau khi phản đòn
            }

            // Gây sát thương cho mục tiêu
            for (int j = 0; j < levelSkill * 2; j++) {
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        // Gây sát thương cho mục tiêu
                        SkillManager.gaydmgSkill(caster, target, finalDmg);
                        spawnModel(target);
                        caster.getWorld().playSound(target.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, 1.0f);

                    }
                }.runTaskLater(Main.getPlugin(), 5); // Chạy mỗi lần cách nhau 0.5 giây (10 ticks)
            }
        }
        deactivateSkill(caster);
    }
    private void spawnModel(LivingEntity target){
        new BukkitRunnable() {
            @Override
            public void run() {
                SkillManager.itemdisplaySkill(target,null, Material.PAPER, 2195, 2200, 1, 0, 0, 0, 0);
            }
        }.runTaskLater(Main.getPlugin(), 6L); // 6 ticks = 0.3 giây

        new BukkitRunnable() {
            @Override
            public void run() {
                SkillManager.itemdisplaySkill(target,null, Material.PAPER, 2195, 2200, 1, 0, 45, 0, 0);
            }
        }.runTaskLater(Main.getPlugin(), 12L); // 12 ticks = 0.6 giây

        new BukkitRunnable() {
            @Override
            public void run() {
                SkillManager.itemdisplaySkill(target,null, Material.PAPER, 2195, 2200, 1, 0, -45, 0, 0);
            }
        }.runTaskLater(Main.getPlugin(), 18L); // 18 ticks = 0.9 giây
    }
}
