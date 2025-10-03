package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.Class.PhapSuNguyenTo.PhapSuNguyenToListener;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import king.rpgtest.effect.EffectManager;
import king.rpgtest.effect.VongTronBungRa;
import org.bukkit.*;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static king.rpgtest.Class.PhapSuNguyenTo.PhapSuNguyenToListener.phapsu_Color;

public class AmDaPhiAnh extends Skill {

    public AmDaPhiAnh(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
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

    private void ThucHienSkill(Player caster){
        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        int levelskill = playerData.getSkillLevel(name);

        double radius = (levelskill == 1) ? 2 : (levelskill == 3) ? 3 : (levelskill == 5) ? 4 : (levelskill == 7) ? 5 : 2;
        int dura = 3;
        deactivateSkill(caster);
        Location loc = caster.getLocation().clone();
        EffectManager.VongTronBungRa(caster, loc,  radius, 0.4, 70, phapsu_Color, 0);

        // Lấy vị trí của người chơi và bán kính tác động
        Location center = caster.getLocation();

        // Lấy danh sách tất cả các LivingEntity trong bán kính
        Set<LivingEntity> entitiesInRadius = new HashSet<>();
        for (LivingEntity entity : center.getWorld().getLivingEntities()) {
            if (entity.getLocation().distance(center) <= radius && entity != caster) {
                if(SkillManager.isTargetInParty(caster, entity)){
                    continue;
                }
                entitiesInRadius.add(entity);
            }
        }

        // Hất tung và tạo hiệu ứng particles cho từng entity
        for (LivingEntity target : entitiesInRadius) {
            // Hất tung lên không trung nhiều lần để đảm bảo hiệu quả với Player
            new BukkitRunnable() {
                int ticks = 0;

                @Override
                public void run() {
                    ticks++;
                    if (ticks >= dura * 20) { // Dừng sau 10 lần (0.5 giây)
                        deactivateSkill(caster);
                        cancel();
                        return;
                    }
                    target.setVelocity(new Vector(0, 0.4, 0)); // Điều chỉnh lực hất tung
                }
            }.runTaskTimer(Main.getPlugin(), 0L, 1L);

            // Tạo hiệu ứng particles xung quanh đối tượng
            attachParticlesToEntity(target);

            // Runnable để xử lý xoay hướng nhìn
            new BukkitRunnable() {
                private int ticks = 0;
                private final double rotationSpeed = 20; // Tốc độ quay mỗi tick

                @Override
                public void run() {
                    ticks++;
                    if (!target.isValid() || ticks >= 40) { // Hủy sau khoảng 2 giây (40 ticks)
                        deactivateSkill(caster);
                        cancel();
                        return;
                    }

                    // Lấy vị trí hiện tại của đối tượng
                    Location targetLocation = target.getLocation();

                    // Quay hướng nhìn của đối tượng (Yaw và Pitch)
                    targetLocation.setYaw((float) (targetLocation.getYaw() + rotationSpeed));
                    targetLocation.setPitch((float) (targetLocation.getPitch() + rotationSpeed / 2));

                    // Cập nhật hướng nhìn
                    target.teleport(targetLocation);
                }
            }.runTaskTimer(Main.getPlugin(), 0L, 1L);
            deactivateSkill(caster);
        }
    }

    // Phương thức để tạo hiệu ứng hạt particles xung quanh đối tượng
    private void attachParticlesToEntity(LivingEntity entity) {
        World world = entity.getWorld();
        double yOffset = 1.5; // Độ cao của particles so với đối tượng

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                ticks++;
                if (!entity.isValid() || ticks >= 40) { // Hủy sau khoảng 2 giây (40 ticks)
                    cancel();
                    return;
                }

                // Tạo hiệu ứng particles quanh đối tượng
                Location updatedLocation = entity.getLocation().clone().add(0, yOffset, 0);
                for (int i = 0; i < 20; i++) { // Số lượng hạt particles mỗi tick
                    double radius = 1.0;
                    double angle = Math.random() * Math.PI * 2; // Góc ngẫu nhiên
                    double offsetX = Math.cos(angle) * radius;
                    double offsetZ = Math.sin(angle) * radius;
                    Location particleLocation = updatedLocation.clone().add(offsetX, 0, offsetZ);
                    world.spawnParticle(Particle.REDSTONE, particleLocation, 1, new Particle.DustOptions(phapsu_Color, 1));
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L);
    }
}
