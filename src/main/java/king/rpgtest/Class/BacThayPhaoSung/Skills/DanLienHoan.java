package king.rpgtest.Class.BacThayPhaoSung.Skills;

import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Location;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class DanLienHoan extends Skill {
    // bắn liên tục ra như galing gun về hướng mặt player
    public DanLienHoan(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
        this.phaochongTankDamage = damage;
    }

    private final int damage = super.getDamage();
    private final int levelreq = super.getLevelRequired();
    private final int cooldown = super.getCooldown();
    private final int mana = super.getMana();
    private final String getclass = super.getclassNAME();
    private final String name = super.getName();
    private final int level = super.getLevel();
    private final int maxlevel = super.getmaxLevel();
    private static final Set<Arrow> phaochongTankArrows = new HashSet<>();
    private static int phaochongTankDamage;

    public void use(Player player) {
        // Tạo một mũi tên mới
        Arrow arrow = player.launchProjectile(Arrow.class);
        // Thêm mũi tên vào danh sách mũi tên "Bạt Kích"
        phaochongTankArrows.add(arrow);
    }

    public static boolean isPhaochongTankArrow(Arrow arrow) {
        // Kiểm tra xem mũi tên này có trong danh sách mũi tên "Bạt Kích" không
        return phaochongTankArrows.contains(arrow);
    }

    public static int getDamageForPhaochongTank() {
        return phaochongTankDamage;
    }

    public static void handlePhaochongTankEvent(Player shooter, Entity targetEntity, Arrow arrow, int damage) {

            // Xóa mũi tên khỏi danh sách sau khi đã xử lý
            removePhaochongTankArrow(arrow);
    }

    public static void removePhaochongTankArrow(Arrow arrow) {
        // Xóa mũi tên khỏi danh sách sau khi đã được xử lý
        phaochongTankArrows.remove(arrow);
    }
}
