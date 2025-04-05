package king.rpgtest.Class.KiemKhach.Skills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataListener;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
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
import java.util.UUID;
import java.util.stream.Collectors;

public class TamDoanTram extends Skill {
    public TamDoanTram(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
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

    private void ThucHienSkill(Player caster){
        PlayerDataManager.showHoloSkill(caster, "Tam Đoạn Trảm");
        dealDamage(caster); // Gọi phương thức gây sát thương
    }

    private void dealDamage(Player caster) {
        UUID playerID = caster.getUniqueId();
        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        if (playerData == null) {
            caster.sendMessage(PlayerDataManager.rpgprefix + "Không tìm thấy thông tin stats của bạn, vui lòng thoát ra vào lại");
            return;
        }

        int levelSkill = playerData.getSkillLevel(name);
        int basedamage = (damage + levelSkill) * 3;

        Location casterLocation = caster.getLocation();
        List<Player> partyMembers = PartyManager.getPartyMembers(caster);

        // Tính toán vị trí khu vực tấn công
        double radius = 3.0; // Bán kính ngang của khu vực tấn công
        double height = 2.0; // Chiều cao khu vực tấn công

        // Lưu tất cả LivingEntity trong khu vực tấn công vào danh sách
        List<LivingEntity> livingEntities = caster.getNearbyEntities(radius, height, radius).stream()
                .filter(entity -> entity instanceof LivingEntity && entity != caster && !partyMembers.contains(entity))
                .map(entity -> (LivingEntity) entity)
                .collect(Collectors.toList());

        // Sử dụng BukkitRunnable thay thế Thread.sleep()
        new BukkitRunnable() {
            int attackIndex = 0;

            @Override
            public void run() {
                if (PlayerDeathManager.isPlayerDead(caster.getUniqueId())){
                    cancel();
                    deactivateSkill(caster);
                    return;
                }

                if (attackIndex >= 3) { // Thực hiện 3 lần tấn công
                    cancel(); // Hủy nếu đã tấn công đủ số lần
                    deactivateSkill(caster);
                    return;
                }

                // Kiểm tra tất cả các LivingEntity trong phạm vi
                for (LivingEntity target : livingEntities) {
                    int finalDmg = SkillManager.tinhDmgSkill(caster, basedamage, name, 1.5, target);
                    if (SkillManager.isTargetInParty(caster, target)){
                        continue;
                    }

                    if (target instanceof ArmorStand){
                        continue;
                    }

                    if (target instanceof Player && SkillManager.onPhanDmg((Player) target)){
                        caster.damage(finalDmg);
                        PlayerDataManager.showHologram(caster, "attack", finalDmg);
                        continue;
                    }

                    // Gây sát thương
                    SkillManager.gaydmgSkill(caster, target, finalDmg);

                    // Tính toán vector knockback
                    Vector knockbackDirection = target.getLocation().toVector().subtract(caster.getLocation().toVector()).normalize(); // Tính vector từ caster đến entity
                    double knockbackStrength = 0.3; // Cường độ knockback
                    target.setVelocity(knockbackDirection.multiply(knockbackStrength).setY(0.3)); // Đẩy lùi lên trên
                    caster.swingMainHand();

                    if (attackIndex == 0) {
                        SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2201, 2207, 3, 90, 90, 0, 0);
                    } else if (attackIndex == 1) {
                        SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2201, 2207, 3, 90, 30, 0, 0);
                    } else if (attackIndex == 2) {
                        SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2201, 2207, 3, 90, 120, 0, 0);
                    }
                }

                attackIndex++; // Tăng chỉ số tấn công
                deactivateSkill(caster);
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 10L); // Thực thi sau 0 tick và mỗi 20 tick (1 giây) giữa các lần tấn công
    }
}
