package king.rpgtest.Class.BacThayPhaoSung.Skills;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerUntil;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Location;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class BatKich extends Skill {

    public BatKich(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
        BatKich.batkichDamage = this.damage;
    }

    private final int damage = super.getDamage();
    private final int levelreq = super.getLevelRequired();
    private final int cooldown = super.getCooldown();
    private final int mana = super.getMana();
    private final String getclass = super.getclassNAME();
    private final String name = super.getName();
    private final int level = super.getLevel();
    private final int maxlevel = super.getmaxLevel();
    private static final Set<Arrow> batkichArrows = new HashSet<>();
    private static int batkichDamage;

    public void use(Player player) {
        // Tạo một mũi tên mới
        Arrow arrow = player.launchProjectile(Arrow.class);
        // Thêm mũi tên vào danh sách mũi tên "Bạt Kích"
        batkichArrows.add(arrow);
    }

    public static boolean isBatkichArrow(Arrow arrow) {
        // Kiểm tra xem mũi tên này có trong danh sách mũi tên "Bạt Kích" không
        return batkichArrows.contains(arrow);
    }

    public static int getDamageForBatkich() {
        return batkichDamage;
    }

    public static void handleBatkichEvent(Player shooter, Entity targetEntity, Arrow arrow, int damage) {
        UUID playerID = shooter.getUniqueId();
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(playerID);
        int playerSTR = playerData.getStats().getSTR();
        int playerDEX = playerData.getStats().getDEX();
        double bonusDmg = playerSTR * 0.6;
        int bonusDmgInt = (int) bonusDmg;

        // Gây sát thương cho thực thể
        if (targetEntity instanceof LivingEntity) {
            LivingEntity target = (LivingEntity) targetEntity;
            double finalDmg = PlayerUntil.crit(playerSTR, playerDEX, bonusDmgInt, target);
            target.damage(finalDmg);
            PlayerDataManager.showHologram(target,"attack", (int) finalDmg);
            // Tính toán vị trí mới để hất tung đối tượng lên 2 mét
            Location liftedLocation = target.getLocation().clone().add(0, 4, 0);

            // Di chuyển đối tượng đến vị trí mới để hất tung
            target.teleport(liftedLocation);

            // Xóa mũi tên sau khi đã xử lý
            removeBatkichArrow(arrow);
        }
    }

    public static void removeBatkichArrow(Arrow arrow) {
        // Xóa mũi tên khỏi danh sách sau khi đã được xử lý
        batkichArrows.remove(arrow);
    }
}
