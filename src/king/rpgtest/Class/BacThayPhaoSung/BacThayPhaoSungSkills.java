package king.rpgtest.Class.BacThayPhaoSung;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Location;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class BacThayPhaoSungSkills extends Skill {
    private static Set<Arrow> batkichArrows = new HashSet<>();
    private static int batkichDamage;
    private final int mana = getMana();
    public BacThayPhaoSungSkills(String name, int damage, int cooldown, int mana, String getClassPermission){
        super(name, damage, cooldown, mana, getClassPermission);
        batkichDamage = damage;
    }

    @Override
    public void use(Player player) {
        String name = getName();
        switch (name) {
            case "Bạt Kích":
                batkichDamage = getDamage();
                batKich(player, batkichDamage);
                break;
            // Các kỹ năng khác...
            default:
                break;
        }
    }

    public static void batKich(Player player, int damage) {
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

    public static void handleBatkichEvent(Player shooter, Entity targetEntity, int damage) {
        UUID playerID = shooter.getUniqueId();
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(playerID);
        int playerSTR = playerData.getStats().getSTR();
        int totalDamage = playerSTR * damage;

        // Gây sát thương cho thực thể
        if (targetEntity instanceof LivingEntity) {
            LivingEntity target = (LivingEntity) targetEntity;
            target.damage(totalDamage);

            // Tính toán vị trí mới để hất tung đối tượng lên 2 mét
            Location liftedLocation = target.getLocation().clone().add(0, 4, 0);

            // Di chuyển đối tượng đến vị trí mới để hất tung
            target.teleport(liftedLocation);
        }
    }



}
