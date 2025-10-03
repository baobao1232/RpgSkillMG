package king.rpgtest.Class.KiemKhach.Skills;

import king.rpgtest.Class.KiemKhach.KiemKhachListener;
import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.*;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.PlayerUntil;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import king.rpgtest.effect.EffectManager;
import org.bukkit.*;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class TamDoanTram extends Skill {
    public TamDoanTram(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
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

        List<Player> partyMembers = PartyManager.getPartyMembers(caster);

        // Tính toán vị trí khu vực tấn công
        double radius = 3.0; // Bán kính ngang của khu vực tấn công
        double height = 2.0; // Chiều cao khu vực tấn công

        // Lưu tất cả LivingEntity trong khu vực tấn công vào danh sách
        List<LivingEntity> livingEntities = caster.getNearbyEntities(radius, height, radius).stream()
                .filter(entity -> entity instanceof LivingEntity
                        && !(entity instanceof ArmorStand) // Bỏ qua ArmorStand
                        && entity != caster
                        && !partyMembers.contains(entity))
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

                if (attackIndex == 0) {
                    SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2201, 2207, 3, 90, 90, 0, 0);
                } else if (attackIndex == 1) {
                    SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2201, 2207, 3, 90, 30, 0, 0);
                } else if (attackIndex == 2) {
                    SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2201, 2207, 3, 90, 120, 0, 0);
                }
                EffectManager.HieuUngToaRa(caster, KiemKhachListener.kiemkhach_Color);

                // Kiểm tra tất cả các LivingEntity trong phạm vi
                for (LivingEntity target : livingEntities) {
                    if (SkillManager.isTargetInParty(caster, target)){
                        continue;
                    }

                    if (target instanceof ArmorStand){
                        continue;
                    }

                    // Gây sát thương
                    DamageSystem.dealDamage(caster, target, damage, true, false, 1.5);

                    // Tính toán vector knockback
                    Vector knockbackDirection = target.getLocation().toVector().subtract(caster.getLocation().toVector()).normalize(); // Tính vector từ caster đến entity
                    double knockbackStrength = 0.3; // Cường độ knockback
                    target.setVelocity(knockbackDirection.multiply(knockbackStrength).setY(0.3)); // Đẩy lùi lên trên
                    caster.swingMainHand();

                }

                attackIndex++; // Tăng chỉ số tấn công
                deactivateSkill(caster);
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 10L); // Thực thi sau 0 tick và mỗi 20 tick (1 giây) giữa các lần tấn công
    }
}
