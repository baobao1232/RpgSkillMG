package king.rpgtest.Class.MucSu.Skills.MucSu1;

import king.rpgtest.Class.MucSu.MucSuListener;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import king.rpgtest.effect.XoanOcQuanhNguoiChoi;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.Map;

public class NgonLuaThanThanh extends Skill {

    public NgonLuaThanThanh(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }

    private final String name = super.getName();
    private int timeLock;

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

    private void ThucHienSkill(Player player){
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        int levelSkill = playerData.getSkillLevel(name);

        timeLock = (levelSkill == 1) ? 1 : (levelSkill == 2) ? 2 : (levelSkill == 3) ? 3 : (levelSkill == 4) ? 4 : (levelSkill == 5) ? 5 : 1;

        deactivateSkill(player);

        createFireEffect(player);

        // Kiểm tra người chơi trong phạm vi 1 block quanh targetLocation
        checkPlayersInRange(player, timeLock);
    }

    private void createFireEffect(Player player) {
        Location eyeLocation = player.getEyeLocation();
        Vector direction = eyeLocation.getDirection().normalize();

        // Tạo ray trace để tìm block mà người chơi đang nhìn vào
        RayTraceResult rayTraceResult = player.getWorld().rayTraceBlocks(eyeLocation, direction, 15); // 15 block là phạm vi tìm kiếm

        if (rayTraceResult != null && rayTraceResult.getHitBlock() != null) {
            // Xác định vị trí của block mà người chơi đang nhìn vào
            Location hitBlockLocation = rayTraceResult.getHitBlock().getLocation();

            // Xác định điểm chính xác trên bề mặt block nơi người chơi nhìn trúng
            Location targetLocation = hitBlockLocation.clone().add(0.5, 0.5, 0.5); // Vị trí giữa block

            // Xác định mặt của block mà người chơi đang nhìn vào
            Vector normal = rayTraceResult.getHitBlockFace().getDirection();
            targetLocation.add(normal.multiply(0.5)); // Đẩy lên trên bề mặt block

            // Tạo particles kiểu Redstone tại vị trí này
            for (int i = 0; i < 20; i++) { // 20 là số lượng particles bạn muốn tạo
                // Tạo một vector ngẫu nhiên trong phạm vi 0.5 block
                double x = (Math.random() - 0.5) * 0.5; // Giá trị ngẫu nhiên giữa -0.25 và 0.25
                double y = (Math.random() - 0.5) * 0.5;
                double z = (Math.random() - 0.5) * 0.5;

                // Tạo vị trí particle với biến thể ngẫu nhiên
                Location particleLocation = targetLocation.clone().add(x, y, z);

                // Tạo particle kiểu Redstone tại vị trí này
                player.getWorld().spawnParticle(Particle.REDSTONE, particleLocation, 1, new Particle.DustOptions(MucSuListener.mucSu_Color, 1)); // 1 là số lượng particles phát ra
            }
        }
    }

    private boolean checkPlayersInRange(Player player, int timeLock) {
        Location eyeLocation = player.getEyeLocation();
        Vector direction = eyeLocation.getDirection().normalize();

        // Tạo ray trace để tìm block mà người chơi đang nhìn vào
        RayTraceResult rayTraceResult = player.getWorld().rayTraceBlocks(eyeLocation, direction, 15); // 15 block là phạm vi tìm kiếm

        boolean playerInRange = false;

        if (rayTraceResult != null && rayTraceResult.getHitBlock() != null) {
            // Xác định vị trí của block mà người chơi đang nhìn vào
            Location hitBlockLocation = rayTraceResult.getHitBlock().getLocation();

            // Xác định điểm chính xác trên bề mặt block nơi người chơi nhìn trúng
            Location location = hitBlockLocation.clone().add(0.5, 0.5, 0.5); // Vị trí giữa block

            // Xác định mặt của block mà người chơi đang nhìn vào
            Vector normal = rayTraceResult.getHitBlockFace().getDirection();
            location.add(normal.multiply(0.5)); // Đẩy lên trên bề mặt block

            // In ra vị trí kiểm tra để debug
            Bukkit.getLogger().info("Kiểm tra vị trí: " + location.toString());

            // Kiểm tra các người chơi trong phạm vi 2 block quanh vị trí
            for (Entity entity : location.getWorld().getNearbyEntities(location, 1, 1, 1)) {
                if (entity instanceof Player) {
                    Player playertarget = (Player) entity;
                    // Đã tìm thấy một người chơi trong phạm vi
                    playerInRange = true;
                    SkillManager.lockAllSkills(playertarget, timeLock); //5s
                    XoanOcQuanhNguoiChoi.hieuUngXoanOc(entity, MucSuListener.mucSu_Color, timeLock);

                    Buff lockSkillDebuff = new Buff("Khóa kỹ năng", "SkillLock", 0, 5, Buff.BuffType.DEBUFF);
                    lockSkillDebuff.apply(playertarget); // Áp dụng debuff cho người chơi

                    entity.sendMessage("Ban da bi khoa skill trong 5s");
                    player.sendMessage("Ban da su dung skill dinh player " + entity.getName());
                    break;
                }
            }

            // Kiểm tra để xác nhận kết quả
            if (playerInRange) {
//                Bukkit.getLogger().info("Có người chơi trong phạm vi.");
            } else {
//                Bukkit.getLogger().info("Không có người chơi trong phạm vi.");
            }
        } else {
//            Bukkit.getLogger().info("Không tìm thấy block nào trong phạm vi ray trace.");
        }

        return playerInRange;
    }

}