package king.rpgtest.Class.XaThu.Skills.PassiveSkills;

import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

import java.util.Map;

public class KhiTheBungNo extends Skill {

    public KhiTheBungNo(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }

    @Override
    public void use(Player caster) {

    }

    public void applyPassiveKhiTheBungNo(Player player) {
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        int currentLevel = playerData.getSkillLevel(super.getName());

        // Tổng điểm SPD cần thêm
        int totalAdditionalSPD = 0;

        // Tính tổng điểm SPD từ tất cả các cấp độ đã đạt được
        for (int level = 1; level <= currentLevel; level++) {
            switch (level) {
                case 1:
                    totalAdditionalSPD += 2;
                    break;
                case 2:
                    totalAdditionalSPD += 2;
                    break;
                case 3:
                    totalAdditionalSPD += 3;
                    break;
                case 4:
                    totalAdditionalSPD += 4;
                    break;
                case 5:
                    totalAdditionalSPD += 7;
                    break;
                default:
                    break;
            }
        }

        // Cập nhật điểm STR cho người chơi
        PlayerDataManager.modifyStat(player.getUniqueId(), "SPD", totalAdditionalSPD, true);
    }
}
