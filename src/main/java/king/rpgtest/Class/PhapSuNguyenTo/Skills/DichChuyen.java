package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.Map;

public class DichChuyen extends Skill {

    public DichChuyen(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }

    private final String name = super.getName();

    @Override
    public void use(Player caster) {
        // Lấy dữ liệu kỹ năng của người chơi
        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        int levelSkill = playerData.getSkillLevel(name);
        int[] distanceTable = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        int khoangcach = (levelSkill >= 1 && levelSkill <= 9) ? distanceTable[levelSkill] : 1;

        // Lấy hướng nhìn và vị trí ban đầu
        SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2679, 2685, 2, 0, 0, 0, 0);
        Location currentLocation = caster.getLocation();
        Vector direction = currentLocation.getDirection().normalize();
        World world = caster.getWorld();

        Location destination = currentLocation.clone(); // Vị trí cuối cùng để dịch chuyển
        boolean hasObstacle = false;

        // Xử lý trên trục thẳng theo hướng nhìn
        for (int i = 1; i <= khoangcach; i++) {
            Location nextLocation = currentLocation.clone().add(direction.clone().multiply(i));

            // Nếu gặp vật cản cứng (block solid)
            if (world.getBlockAt(nextLocation).getType().isSolid()) {
                destination = nextLocation.add(0, 1, 0); // Điều chỉnh lên trên vật cản
                hasObstacle = true;
                break;
            } else {
                destination = nextLocation; // Tiếp tục tiến tới
            }
        }

        // Dịch chuyển người chơi đến vị trí đã tính
        caster.teleport(destination);
        SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2679, 2685, 2, 0, 0, 0, 0);

        // Gửi tin nhắn dựa trên kết quả
        if (hasObstacle) {
            caster.sendMessage(ChatColor.RED + "Dịch chuyển bị chặn bởi chướng ngại vật!");
        } else {
            caster.sendMessage(ChatColor.GREEN + "Bạn đã được dịch chuyển về phía trước!");
        }
    }


}
