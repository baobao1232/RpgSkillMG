package king.rpgtest.Class.KiemKhach.Skills;

import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerUntil;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class TamDoanTram extends Skill {
    public TamDoanTram(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }
    private final int damage = super.getDamage();
    private final int levelreq = super.getLevelRequired();
    private final int cooldown = super.getCooldown();
    private final int mana = super.getMana();
    private final String getclass = super.getclassNAME();
    private final String name = super.getName();
    private final int level = super.getLevel();
    private final int maxlevel = super.getmaxLevel();


    @Override
    public void use(Player caster) {
        if (!canActiveSkill(caster)) {
            caster.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }
        PlayerDataManager.showHoloSkill(caster, "Tam Đoạn Trảm");
        activateSkill(caster);
        dealDamage(caster); // Gọi phương thức gây sát thương
    }

    private void dealDamage(Player caster) {
        UUID playerID = caster.getUniqueId();
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(playerID);
        if (playerData == null) {
            caster.sendMessage(PlayerDataManager.rpgprefix + "Không tìm thấy thông tin stats của bạn, vui lòng thoát ra vào lại");
            return;
        }

        int playerSTR = playerData.getStats().getSTR();
        int playerDEX = playerData.getStats().getDEX();
        double bonusDmg = playerSTR * 0.6;
        int bonusDmgInt = (int) bonusDmg;

        TamDoanTramparticles(caster);

        Location casterLocation = caster.getLocation();
        List<Player> partyMembers = PartyManager.getPartyMembers(caster);

        // Tính toán vị trí khu vực tấn công
        double radius = 3.0; // Bán kính ngang của khu vực tấn công
        double height = 2.0; // Chiều cao khu vực tấn công
        int attackCount = 3; // Số lần tấn công

        // Lưu tất cả LivingEntity trong khu vực tấn công vào danh sách
        List<LivingEntity> livingEntities = caster.getNearbyEntities(radius, height, radius).stream()
                .filter(entity -> entity instanceof LivingEntity && entity != caster && !partyMembers.contains(entity))
                .map(entity -> (LivingEntity) entity)
                .collect(Collectors.toList());

        // Tấn công tất cả thực thể trong khu vực 3 lần
        for (int i = 0; i < attackCount; i++) {

            // Kiểm tra tất cả các LivingEntity trong phạm vi
            for (Entity entity : caster.getNearbyEntities(radius, height, radius)) {
                if (entity instanceof LivingEntity && !entity.equals(caster)) {
                    LivingEntity target = (LivingEntity) entity;

                    double finalDmg = PlayerUntil.crit(playerSTR, playerDEX, bonusDmgInt, target, "skill");

                    // Gây sát thương
                    target.damage(finalDmg); // Gây sát thương

                    // Tính toán vector knockback
                    Vector knockbackDirection = target.getLocation().toVector().subtract(caster.getLocation().toVector()).normalize(); // Tính vector từ caster đến entity
                    double knockbackStrength = 0.5; // Cường độ knockback
                    target.setVelocity(knockbackDirection.multiply(knockbackStrength).setY(0.5)); // Đẩy lùi lên trên

                    PlayerDataManager.showHologram(target, "attack", (int) finalDmg);
                }
            }

            // Thêm thời gian trễ giữa các lần tấn công
            try {
                Thread.sleep(100); // 100ms giữa các đòn tấn công
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        deactivateSkill(caster);
    }


//    @Override
//    public void use(Player caster) {
//        // Lấy hướng nhìn của người chơi
//        Vector direction = caster.getLocation().getDirection().normalize();
//        Location origin = caster.getLocation().add(0, 1.5, 0); // Vị trí xuất phát (vị trí đầu người chơi)
//        TamDoanTramparticles(caster);
//
//        // Thực hiện tấn công 3 lần
//        for (int i = 0; i < 3; i++) {
//            // Tính toán vị trí tấn công (cách người chơi 1 block ngang và 3 block thẳng)
//            Location attackLocation = origin.clone().add(direction.clone().multiply(3)).add(0, 0, i);
//
//            // Kiểm tra tất cả các LivingEntity trong phạm vi
//            for (Entity entity : caster.getWorld().getNearbyEntities(attackLocation, 1, 1, 1)) {
//                if (entity instanceof LivingEntity && !entity.equals(caster)) {
//                    LivingEntity target = (LivingEntity) entity;
//                    caster.getWorld().playSound(target.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, 1.0f);
//                    caster.swingMainHand();
//                    // Gây sát thương
//                    int finaldmg = 5;
//                    target.damage(finaldmg); // Gây sát thương
//
//                    // Tính toán vector knockback
//                    Vector knockbackDirection = target.getLocation().toVector().subtract(caster.getLocation().toVector()).normalize(); // Tính vector từ caster đến entity
//                    double knockbackStrength = 0.5; // Cường độ knockback
//                    target.setVelocity(knockbackDirection.multiply(knockbackStrength).setY(0.5)); // Đẩy lùi lên trên
//
//                    PlayerDataManager.showHologram(target, "attack", finaldmg);
//                }
//            }
//
//            // Trả về vị trí gốc cho lần tấn công tiếp theo
//            origin = origin.add(direction.clone().multiply(1)); // Di chuyển lên 1 block cho lần tấn công tiếp theo
//        }
//    }

    private void TamDoanTramparticles(Player player) {
        Location eyeLocation = player.getEyeLocation();
        Vector direction = eyeLocation.getDirection();

        // Tùy chỉnh các thông số
        Particle particleType = Particle.REDSTONE; // Loại hạt: redstone
        double distance = 2.0; // Khoảng cách giữa các hạt
        int particleCount = 20; // Số lượng hạt trên mỗi đường cong
        double height = 0.5; // Chiều cao của vòng cung
        long delayBetweenCurves = 100; // Thời gian trễ giữa hai vòng cung (milliseconds)

        // Tạo vòng cung thứ nhất
        for (int i = 0; i < particleCount; i++) {

            double t = (double) i / (particleCount - 1); // Tính toán tỷ lệ
            double x = Math.sin(t * Math.PI) * distance; // Tính toán tọa độ X
            double z = Math.cos(t * Math.PI) * distance; // Tính toán tọa độ Z
            double y = height * Math.sin(t * Math.PI); // Tính toán tọa độ Y để tạo độ cao

            // Xoay tọa độ theo hướng nhìn của player
            double rotatedX = x * direction.getX() - z * direction.getZ();
            double rotatedZ = x * direction.getZ() + z * direction.getX();

            Location particleLocation = eyeLocation.clone().add(rotatedX, y, rotatedZ);
            player.swingMainHand();
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, 1.0f);
            player.getWorld().spawnParticle(particleType, particleLocation, 1, new Particle.DustOptions(Color.RED, 1));
        }

        // Thêm một khoảng thời gian trễ trước khi tạo vòng cung thứ hai
        try {
            Thread.sleep(delayBetweenCurves);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Tạo vòng cung thứ hai (chéo với vòng cung thứ nhất)
        for (int i = 0; i < particleCount; i++) {
            double t = (double) i / (particleCount - 1); // Tính toán tỷ lệ
            double x = Math.sin(t * Math.PI) * distance; // Tính toán tọa độ X
            double z = Math.cos(t * Math.PI) * distance; // Tính toán tọa độ Z
            double y = -height * Math.sin(t * Math.PI); // Tính toán tọa độ Y để tạo độ cao ngược lại

            // Xoay tọa độ theo hướng nhìn của player
            double rotatedX = x * direction.getX() - z * direction.getZ();
            double rotatedZ = x * direction.getZ() + z * direction.getX();

            Location particleLocation = eyeLocation.clone().add(rotatedX, y, rotatedZ);
            player.swingMainHand();
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, 1.0f);
            player.getWorld().spawnParticle(particleType, particleLocation, 1, new Particle.DustOptions(Color.RED, 1));
        }

        // Thêm một khoảng thời gian trễ trước khi tạo đường đâm thẳng
        try {
            Thread.sleep(delayBetweenCurves);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Tạo đường thẳng
        for (int i = 0; i < particleCount; i++) {
            double t = (double) i / (particleCount - 1); // Tính toán tỷ lệ
            double extendedDistance = distance * 1.5; // Tăng khoảng cách của hạt
            double offsetX = direction.getX() * t * extendedDistance; // Tính toán tọa độ X theo hướng nhìn
            double offsetY = direction.getY() * t * extendedDistance; // Tính toán tọa độ Y theo hướng nhìn
            double offsetZ = direction.getZ() * t * extendedDistance; // Tính toán tọa độ Z theo hướng nhìn

            Location particleLocation = eyeLocation.clone().add(offsetX, offsetY, offsetZ);
            player.swingMainHand();
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, 1.0f);
            player.getWorld().spawnParticle(particleType, particleLocation, 1, new Particle.DustOptions(Color.RED, 1));
        }

    }

}
