package king.rpgtest.Class.KiemKhach.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class HoiPhongThuc extends Skill {

    public HoiPhongThuc(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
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
        Vector direction = caster.getLocation().getDirection().normalize();
        Location eyeLocation = caster.getEyeLocation();
        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        int levelSkill = playerData.getSkillLevel(name);

        // Tìm kiếm mục tiêu trong tầm nhìn
        LivingEntity target = SkillManager.LayTargetTrongTamNhin(caster, levelSkill * 3); // Lấy một mục tiêu duy nhất
        if (target != null) { // Kiểm tra xem có mục tiêu nào không
            if (target instanceof Player && SkillManager.isTargetInParty(caster, target)) {
                return; // Nếu mục tiêu là đồng đội thì không xử lý
            }
            if (target != caster) { // Kiểm tra mục tiêu không phải là caster
                Location entityLocation = target.getLocation();
                Vector toEntity = entityLocation.toVector().subtract(eyeLocation.toVector()).normalize();

                if (direction.dot(toEntity) > 0.8) {
                    // Các hành động tiếp theo như gây sát thương, v.v.
                }
            }
        }

        if (target == null) {
            //caster.sendMessage("Không có mục tiêu trong tầm nhìn.");
            deactivateSkill(caster);
            return;
        }

        // Lưu trữ target vào biến final
        final LivingEntity finalTarget = target;

        int basedmg = damage + levelSkill * 3;
        int finaldmg = SkillManager.tinhDmgSkill(caster, basedmg, name, 1.7, target);
        int timestun;
        switch (levelSkill){
            case 1: timestun = 2; break;
            case 2: timestun = 3; break;
            case 3: timestun = 5; break;
            default: timestun = 0; return;
        }

        SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2109, 2112, 3, 0,-90,0,0);
        // Di chuyển caster về phía mục tiêu
        new BukkitRunnable() {
            private int steps = 0; // Biến để theo dõi số bước di chuyển
            private final int maxSteps = 25; // Giảm số bước di chuyển tối đa
            private final double stepDistance = 0.7; // Tăng khoảng cách di chuyển mỗi bước

            @Override
            public void run() {
                // Kiểm tra khoảng cách đến mục tiêu
                double distanceToTarget = caster.getLocation().distance(finalTarget.getLocation());
                if (distanceToTarget <= 2 || steps >= maxSteps || caster.isDead() || finalTarget.isDead()) {
                    this.cancel(); // Dừng nếu đã di chuyển đủ số bước hoặc đã đến gần mục tiêu hoặc một trong hai người chơi đã chết

                    // Tạo particles sau khi lướt xong
                    for (int angle = 0; angle < 360; angle += 20) {
                        double radians = Math.toRadians(angle);
                        double x = Math.cos(radians) * 1.0;
                        double z = Math.sin(radians) * 1.0;
                        Location particleLocation = finalTarget.getLocation().add(x, 1, z);

                        // Tạo particle
                        caster.getWorld().spawnParticle(Particle.EXPLOSION_NORMAL, particleLocation, 1);
                    }

                    // Nếu đến gần mục tiêu, thực hiện động tác vung tay và gây sát thương
                    if (distanceToTarget <= 2) {
                        if (finalTarget instanceof Player && SkillManager.onPhanDmg((Player) finalTarget)) {
                            caster.damage(finaldmg);
                            caster.sendMessage("Phan dmg ne ");
                            PlayerDataManager.showHologram(caster, "phandon", finaldmg);
                            this.cancel();
                            return;
                        }

                        caster.swingMainHand();
                        SkillManager.gaydmgSkill(caster, finalTarget, finaldmg);
                        SkillManager.applyStun(finalTarget, timestun);
                        SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2201, 2204, levelSkill* 2, 90, 0, 0, 0);
                        caster.getWorld().playSound(
                                caster.getLocation(),                 // Vị trí phát âm thanh
                                Sound.ENTITY_PLAYER_ATTACK_SWEEP,    // Âm thanh khi chém quét
                                1.0f,                                // Âm lượng
                                1.0f                                 // Cao độ
                        );
                    }
                    deactivateSkill(caster);
                    return;
                }

                // Tính toán vị trí mới
                Vector moveDirection = finalTarget.getLocation().toVector().subtract(caster.getLocation().toVector()).normalize();
                Location newLocation = caster.getLocation().add(moveDirection.multiply(stepDistance));
                caster.teleport(newLocation); // Di chuyển caster tới vị trí mới

                steps++; // Tăng số bước lên
                deactivateSkill(caster);
            }

        }.runTaskTimer(Main.getPlugin(), 0, 1); // Chạy mỗi tick
    }
}
