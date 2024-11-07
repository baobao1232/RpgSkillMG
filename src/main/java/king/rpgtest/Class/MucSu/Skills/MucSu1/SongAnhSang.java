package king.rpgtest.Class.MucSu.Skills.MucSu1;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerUntil;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class SongAnhSang extends Skill {
    public SongAnhSang(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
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
    public void use(Player player) {
        // Tạo một ItemStack giấy và hiển thị hologram
        ItemStack paperItem = new ItemStack(Material.PAPER);
        PlayerDataManager.showHologramSkill(player, paperItem, 2752, 2760, 1, "MAT");

        // Tạo hiệu ứng swing cho người chơi
        player.swingMainHand();
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        int playerAP = playerData.getStats().getAP();
        int playerDEX = playerData.getStats().getDEX();
        double bonusDmg = playerAP * 0.6;
        int bonusDmgInt = (int) bonusDmg;


        // Tạo một BukkitRunnable để trì hoãn việc thực thi vòng lặp
        new BukkitRunnable() {
            @Override
            public void run() {
                // Xác định hướng của người chơi và vị trí trước mặt
                Vector direction = player.getLocation().getDirection().normalize();
                Location locationInFront = player.getLocation().clone().add(direction.multiply(2)); // Vị trí cách người chơi 2 block

                // Tìm kiếm các entity trong khu vực xung quanh vị trí tính toán
                for (Entity entity : player.getNearbyEntities(3, 3, 3)) {
                    if (entity instanceof LivingEntity && !entity.equals(player)) {
                        LivingEntity livingEntity = (LivingEntity) entity;

                        // Kiểm tra nếu entity nằm gần vị trí trước mặt người chơi
                        if (livingEntity.getLocation().distance(locationInFront) < 2) {
                            // Gây sát thương cho đối tượng
                            double finalDmg = PlayerUntil.crit(playerAP, playerDEX, bonusDmgInt, livingEntity, "skill");
                            livingEntity.damage(finalDmg); // Sát thương 10 điểm (thay đổi theo yêu cầu của bạn)
                            PlayerDataManager.showHologram(livingEntity, "attack", (int) finalDmg);
                            // Tính toán knockback
                            Vector entityDirection = livingEntity.getLocation().getDirection().normalize();
                            Vector knockback = entityDirection.multiply(-1).setY(0).multiply(1.5); // Hất ngược 1.5 block về phía sau của entity
                            livingEntity.setVelocity(livingEntity.getVelocity().add(knockback));

                            // Thoát vòng lặp khi đã gây sát thương và hất tung xong
                            break;
                        }
                    }
                }
            }
        }.runTaskLater(Main.getPlugin(), 5L); // Trì hoãn 1 giây (20 ticks = 1 giây)
    }


//    @Override
//    public void use(Player player) {
//        // Lấy vị trí hiện tại của người chơi và hướng mà họ đang nhìn
//        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
//        int playerAP = playerData.getStats().getAP();
//
//        int newDmg = playerAP + damage;
//        Location playerLoc = player.getLocation();
//
//        ThanhGia.createCrossParticles(player, playerLoc, 1.5, 20);
//
//        // Lấy danh sách các thành viên trong party
//        List<Player> partyMembers = PartyManager.getPartyMembers(player);
//
//        // Gây sát thương cho các LivingEntity gần các vị trí thánh giá
//        List<Entity> nearbyEntities = player.getWorld().getNearbyEntities(playerLoc, 2, 2, 2).stream()
//                .filter(entity -> entity instanceof LivingEntity)  // Chỉ chọn các thực thể là LivingEntity
//                .filter(entity -> !(entity instanceof Player) || !partyMembers.contains(entity)) // Loại trừ chính người chơi và các thành viên trong party
//                .toList();
//
//        for (Entity entity : nearbyEntities) {
//            LivingEntity livingEntity = (LivingEntity) entity;
//            livingEntity.damage(newDmg, livingEntity);
//            PlayerDataManager.showHologram(livingEntity, "attack", newDmg);
//        }
//
//        player.swingMainHand();
//    }

}
