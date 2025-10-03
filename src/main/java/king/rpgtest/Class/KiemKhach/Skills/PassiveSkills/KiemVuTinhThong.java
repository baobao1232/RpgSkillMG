package king.rpgtest.Class.KiemKhach.Skills.PassiveSkills;

import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.entity.Player;

import java.util.Map;

public class KiemVuTinhThong extends Skill {

    public KiemVuTinhThong(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }
    private final int damage = super.getDamage();
    private final String name = super.getName();

    @Override
    public void use(Player caster) {

    }

    public void applyPassiveKiemVuTinhThong(Player player) {
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        int currentLevel = playerData.getSkillLevel(name);

        // Tổng điểm STR cần thêm
        int totalAdditionalSTR = 0;

        // Tính tổng điểm STR từ tất cả các cấp độ đã đạt được
        for (int level = 1; level <= currentLevel; level++) {
            switch (level) {
                case 1:
                    totalAdditionalSTR = 3;
                    break;
                case 2:
                    totalAdditionalSTR = 5;
                    break;
                case 3:
                    totalAdditionalSTR = 7;
                    break;
                case 4:
                    totalAdditionalSTR = 9;
                    break;
                case 5:
                    totalAdditionalSTR = 15;
                    break;
                default:
                    break;
            }
        }

        // Cập nhật điểm STR cho người chơi
        PlayerDataManager.modifyStat(player.getUniqueId(), "STR", totalAdditionalSTR, true);
    }

}
