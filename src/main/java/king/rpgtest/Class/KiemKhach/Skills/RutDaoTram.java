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
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.UUID;

public class RutDaoTram extends Skill {
    public RutDaoTram(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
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
        PlayerDataManager.showHoloSkill(caster, "Rút Đau Trảm");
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


        rutdaotramParticles(caster);

        Location casterLocation = caster.getLocation();
        List<Player> partyMembers = PartyManager.getPartyMembers(caster);
        // Tính toán vị trí khu vực tấn công
        double radius = 1.5; // Bán kính ngang
        double height = 1.0; // Chiều cao
        Location attackLocation = casterLocation.add(casterLocation.getDirection().multiply(1)); // Vị trí tấn công cách caster 1 block về phía trước

        // Tìm tất cả các thực thể trong khu vực
        for (Entity entity : caster.getNearbyEntities(radius, height, radius)) {
            // Kiểm tra nếu thực thể là LivingEntity, không phải là caster, và không thuộc nhóm
            if (entity instanceof LivingEntity && entity != caster && !partyMembers.contains(entity)) {
                // Kiểm tra khoảng cách từ entity đến vị trí tấn công
                if (entity.getLocation().distance(attackLocation) <= radius) {
                    // Gây sát thương cho LivingEntity
                    caster.swingMainHand(); // Gọi swingMainHand()

                    LivingEntity livingEntity = (LivingEntity) entity;

                    double finalDmg = PlayerUntil.crit(playerSTR, playerDEX, bonusDmgInt, livingEntity, "skill");

                    // Chơi âm thanh tấn công
                    caster.getWorld().playSound(livingEntity.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, 1.0f);
                    // Gây sát thương
                    livingEntity.damage(finalDmg); // Gây 5 sát thương

                    // Tính toán vector knockback
                    Vector knockbackDirection = livingEntity.getLocation().toVector().subtract(caster.getLocation().toVector()).normalize(); // Tính vector từ caster đến entity
                    double knockbackStrength = 0.5; // Cường độ knockback
                    livingEntity.setVelocity(knockbackDirection.multiply(knockbackStrength).setY(0.5)); // Đẩy lùi lên trên

                    PlayerDataManager.showHologram(livingEntity, "attack", (int) finalDmg);
                }
            }
        }


        deactivateSkill(caster);
        // Tạo hiệu ứng hình ảnh nếu cần (ví dụ như hạt)
    }

    private void rutdaotramParticles(Player caster) {
        // Lấy vị trí mắt và vector hướng của người chơi
        Location eyeLocation = caster.getEyeLocation();
        Vector direction = eyeLocation.getDirection();

        for (double angle = 0; angle <= Math.PI; angle += 0.1) {
            // Tính toán tọa độ của mỗi hạt dựa trên góc và bán kính
            double x = Math.cos(angle) * 2;
            double y = 0.5;
            double z = Math.sin(angle) * 2;

            // Tạo một vector để biểu diễn vị trí của hạt
            Vector offset = new Vector(x, y, z);

            // Xoay vector offset quanh trục hướng nhìn một góc 90 độ
            offset.rotateAroundAxis(direction, Math.toRadians(90));

            // Tính toán vị trí hạt cuối cùng
            Location particleLocation = eyeLocation.clone().add(offset);

            // Tạo hạt màu đỏ tại vị trí đã tính toán
            caster.getWorld().spawnParticle(Particle.REDSTONE, particleLocation, 0, 0, 0, 0, new Particle.DustOptions(Color.RED, 1));
        }
    }


}
