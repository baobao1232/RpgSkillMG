package king.rpgtest.Class.TrieuHoiSu.Skills;

import king.rpgtest.Class.TrieuHoiSu.TrieuHoiSuListener;
import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class SummonSoi extends Skill {
    private TrieuHoiSuListener trieuHoiSuListener;

    public SummonSoi(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId);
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
//        if (!canActiveSkill(player)) {
//            player.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
//            return;
//        }
//
//        activateSkill(player);
//
//        // Triệu hồi con sói
//        Location loc = player.getLocation();
//        Wolf wolf = (Wolf) player.getWorld().spawnEntity(loc, org.bukkit.entity.EntityType.WOLF);
//
//        // Đặt tên cho sói và thiết lập chủ
//        wolf.setOwner(player);
//        wolf.setCustomName(player.getName() + "'s Wolf");
//        wolf.setCustomNameVisible(true);
//
//        // Thiết lập sức khỏe và sát thương cho sói
//        wolf.setHealth(20.0); // Thiết lập sức khỏe tối đa (20 = 10 trái tim)
//
//        // Thêm sói và chủ của nó vào listener
//        trieuHoiSuListener.addSummon(wolf, player);
//
//        // Tạo một BukkitRunnable để xóa sói sau 5 phút (300 giây)
//        new BukkitRunnable() {
//            @Override
//            public void run() {
//                if (wolf.isValid()) { // Kiểm tra xem sói có còn hợp lệ không
//                    wolf.remove(); // Xóa sói
//                    trieuHoiSuListener.removeSummon(wolf); // Xóa sói khỏi danh sách
//                    deactivateSkill(player);
//                }
//            }
//        }.runTaskLater(Main.getPlugin(Main.class), 300 * 20); // 20 ticks = 1 giây, 300 giây = 6000 ticks
    }
}
