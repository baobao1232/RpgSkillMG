package king.rpgtest.Class.Newbie.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Map;

public class XungKich extends Skill {

    public XungKich(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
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
        // Kiểm tra xem player có mục tiêu không
        int range = SkillManager.getLevelSkill(caster, name) + 4;
        LivingEntity target = SkillManager.LayTargetTrongTamNhin(caster, range); // Lấy LivingEntity mà player đang nhìn trong khoảng cách 10m

        if (target == null) {
            caster.sendMessage("Không có mục tiêu nào trong tầm nhìn.");
            deactivateSkill(caster);
            return;
        }

        if (SkillManager.isTargetInParty(caster, target)){
            deactivateSkill(caster);
            return;
        }

        // Tính toán vector di chuyển theo hướng mục tiêu
        Location casterLocation = caster.getLocation();
        Location targetLocation = target.getLocation();
        Vector direction = targetLocation.toVector().subtract(casterLocation.toVector()).normalize();

        // Lướt theo hướng mục tiêu
        caster.setVelocity(direction.multiply(1.7)); // Đẩy player với tốc độ lướt (có thể điều chỉnh)
        SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2109, 2112, 2, 90,0,90,0);
        // Sử dụng BukkitRunnable để liên tục kiểm tra khoảng cách và dừng khi gần tới mục tiêu
        new BukkitRunnable() {
            @Override
            public void run() {
                double distance = caster.getLocation().distance(targetLocation);

                // Kiểm tra nếu player gần target dưới 1 block thì dừng lại
                if (target instanceof Player && PlayerDeathManager.isPlayerDead(target.getUniqueId())){
                    deactivateSkill(caster);
                    cancel();
                    return;
                }

                if (PlayerDeathManager.isPlayerDead(caster.getUniqueId())){
                    deactivateSkill(caster);
                    cancel();
                    return;
                }

                if (distance < 1) {
                    caster.setVelocity(new Vector(0, 0, 0));
                    caster.swingMainHand();
                    caster.playSound(caster.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, 1.0f);
                    int finalDamage = DamageSystem.dealDamage(caster, target, 0, true, false, 1.3);

//                        // Thông báo cho player
//                        caster.sendMessage("Bạn đã lướt tới và tấn công " + target.getName());
                    deactivateSkill(caster);
                    // Hủy tác vụ kiểm tra
                    cancel();
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Kiểm tra mỗi tick (20 lần 1 giây)

        deactivateSkill(caster);
    }
}
