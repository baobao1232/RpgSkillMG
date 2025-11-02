package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.Class.PhapSuNguyenTo.PhapSuNguyenToListener;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LietDiemXungKich extends Skill {
    private static final double RANGE = 15; // Khoảng cách nhìn vào mục tiêu

    public LietDiemXungKich(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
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

    public void ThucHienSkill(Player caster){

        LivingEntity target = SkillManager.LayTargetTrongTamNhin(caster, RANGE);
        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        int levelSkill = playerData.getSkillLevel(name);

        int RADIUS = (levelSkill == 1) ? 2 :
                (levelSkill == 2) ? 3 :
                        (levelSkill == 3) ? 4 :
                                (levelSkill == 4) ? 5 :
                                        (levelSkill == 5) ? 6 :
                                                (levelSkill == 6) ? 7 : 2;
        deactivateSkill(caster);
        if (target != null) {
            // Phát particles REDSTONE trước khi thực hiện kỹ năng
            new BukkitRunnable() {
                int duration = 0; // Biến đếm thời gian (ticks)

                @Override
                public void run() {
                    if (duration >= 3 * 20){
                        this.cancel();
                    }
                    if (!target.isValid()){
                        this.cancel();
                        return;

                    }
                    if (target instanceof Player){
                        if (PlayerDeathManager.isPlayerDead(target.getUniqueId())){
                            this.cancel();
                            return;
                        }
                    }
                    Location particleLocation = target.getLocation().add(0, 1.5, 0);
                    // Phát particles REDSTONE
                    target.getWorld().spawnParticle(Particle.REDSTONE, particleLocation, 5, 0.2, 0.2, 0.2, new Particle.DustOptions(PhapSuNguyenToListener.phapsu_Color, 1.0F));

                    duration++; // Tăng thời gian mỗi lần chạy
                }
            }.runTaskTimer(Main.getPlugin(), 0, 1); // Phát particles mỗi 5 ticks (1/4 giây)


            // Kích hoạt kỹ năng sau 3 giây
            new BukkitRunnable() {
                @Override
                public void run() {
                    if (!target.isValid()){
                        cancel();
                        return;

                    }

                    if (target instanceof Player){
                        if (PlayerDeathManager.isPlayerDead(target.getUniqueId())){
                            cancel();
                            return;
                        }
                    }

                    // Lấy vị trí của mục tiêu
                    Location targetLocation = target.getLocation();
                    SkillManager.itemdisplaySkill(target,null, Material.PAPER, 2383, 2388, 4, 90, 0, 0, 0);
                    int finalDamage = DamageSystem.dealDamage(caster, target, damage, true, false, 1.7);
                    // Lấy danh sách các LivingEntity trong radius
                    List<LivingEntity> entitiesInRadius = target.getWorld().getEntitiesByClass(LivingEntity.class)
                            .stream()
                            .filter(entity -> entity.getLocation().distance(targetLocation) <= RADIUS)
                            .collect(Collectors.toList());

                    // Hất tung mục tiêu và tất cả LivingEntity trong radius
                    for (LivingEntity entity : entitiesInRadius) {
                        if (entity instanceof ArmorStand) continue;

                        DamageSystem.dealDamage(caster, entity, damage, true, false, 1.7);

                        // Tính hướng hất ra
                        Vector knockback = entity.getLocation().toVector().subtract(targetLocation.toVector());

                        // Nếu vector độ dài = 0, tức trùng vị trí -> bỏ qua normalize để tránh NaN
                        if (knockback.lengthSquared() == 0) {
                            knockback = new Vector(0, 1, 0); // Hất thẳng lên nhẹ để tránh NaN
                        } else {
                            knockback.normalize().multiply(1.5);
                            knockback.setY(1.0);
                        }

                        // Kiểm tra xem vector có giá trị hợp lệ không trước khi set
                        if (Double.isFinite(knockback.getX()) &&
                                Double.isFinite(knockback.getY()) &&
                                Double.isFinite(knockback.getZ())) {
                            entity.setVelocity(knockback);
                        }
                    }

                    //caster.sendMessage("Kỹ năng đã được kích hoạt, tất cả đã bị hất tung!");

                }
            }.runTaskLater(Main.getPlugin(), 3 * 20); // Kích hoạt sau 3 giây (3 giây * 20 ticks)
        } else {
            caster.sendMessage("Không có mục tiêu nào trong tầm nhìn."); // Thông báo cho người chơi nếu không có mục tiêu
        }
    }

}
