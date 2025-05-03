package king.rpgtest.Class.KiemKhach.Skills;

import king.rpgtest.Class.KiemKhach.KiemKhachListener;
import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerUntil;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import king.rpgtest.effect.ChemKiemNguocLen;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class RutDaoTram extends Skill {
    public RutDaoTram(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites);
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
        // Lấy target trong phạm vi 2m phía trước mặt caster
        LivingEntity target = SkillManager.LayTargetTrongTamNhin(caster, 2);

        if (target == null) {
            caster.sendMessage("Không tìm thấy mục tiêu!");
            deactivateSkill(caster);
            return;  // Nếu không có mục tiêu, kết thúc
        }
        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        int levelSkill = playerData.getSkillLevel(name);
        int basedmg = damage + levelSkill * 3;
        int finaldmg = SkillManager.tinhDmgSkill(caster, basedmg, name, 1.6, target);
        // Hất tung mục tiêu lên không (khoảng cách 4m)
        SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2201, 2207, 3, 90, 90, 0, 0);
        caster.swingMainHand();
        target.setVelocity(new Vector(0, 1.5, 0));  // Thực thể sẽ bị hất lên cao

        // Gây sát thương sau khi hất tung
        SkillManager.gaydmgSkill(caster, target, finaldmg / 2); // Gây sát thương cho mục tiêu

        // Teleport caster ra sau lưng target và gây thêm sát thương khi tiếp cận
        new BukkitRunnable() {
            @Override
            public void run() {
                deactivateSkill(caster);
                if (target != null && target.isValid()) {
                    // Tính toán vị trí sau lưng mục tiêu
                    Location targetBehind = target.getLocation().add(target.getLocation().getDirection().multiply(-2));

                    // Teleport caster đến vị trí sau lưng mục tiêu
                    caster.teleport(targetBehind);

                    // Gây sát thương khi chém vào mục tiêu
                    SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2201, 2207, 3, 90, 0, 0, 0);
                    SkillManager.gaydmgSkill(caster, target, finaldmg / 2); // Gây sát thương khi tiếp cận
                    caster.swingMainHand();
                    // Tính toán hướng văng theo mặt của caster (xéo xuống đất)
                    Vector direction = caster.getEyeLocation().getDirection(); // Lấy hướng nhìn từ mắt của caster
                    direction.setY(-1.0); // Đặt giá trị Y âm để mục tiêu văng xuống đất

                    // Tính toán vận tốc xéo theo hướng caster (nhưng phải yếu hơn 1 chút để không văng quá xa)
                    double speed = 1.2; // Tốc độ văng ra, có thể điều chỉnh theo ý muốn
                    Vector velocity = direction.multiply(speed).setY(-1.0); // Giảm tốc độ Y để mục tiêu văng xuống đất

                    // Áp dụng vận tốc cho target
                    target.setGravity(true); // Đảm bảo trọng lực được bật
                    target.setVelocity(velocity);

                    // Tạo hiệu ứng khói hoặc hiệu ứng đặc biệt khi mục tiêu văng xuống
                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            if (target.isOnGround()) { // Kiểm tra nếu target đã chạm đất
                                target.getWorld().spawnParticle(Particle.EXPLOSION_HUGE, target.getLocation(), 1);
                                target.getWorld().playSound(target.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);
                                cancel(); // Dừng runnable khi đã xử lý xong
                            }
                        }
                    }.runTaskTimer(Main.getPlugin(), 0L, 2L); // Kiểm tra mỗi 2 tick (0.1 giây)
                }
            }
        }.runTaskLater(Main.getPlugin(), 20); // Đợi 1 tick (0.05 giây) để teleport và chém
    }

}
