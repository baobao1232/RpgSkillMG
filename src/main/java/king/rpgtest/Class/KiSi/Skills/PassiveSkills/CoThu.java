package king.rpgtest.Class.KiSi.Skills.PassiveSkills;

import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

import java.util.Map;

public class CoThu extends Skill {

    public CoThu(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }

    @Override
    public void use(Player player) {
        // Tăng giap cho player
    }

    public void ThucHienSkill(Player player){
        applyCoThu(player);
    }

    public void applyCoThu(Player player){
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        int currentLevel = playerData.getSkillLevel(super.getName());

        // Tổng điểm STR cần thêm
        int totalAdditionalDEF = 0;
        for (int level = 1; level <= currentLevel; level++) {
            switch (level) {
                case 1:
                    totalAdditionalDEF = 3;
                    break;
                case 2:
                    totalAdditionalDEF = 5;
                    break;
                case 3:
                    totalAdditionalDEF = 7;
                    break;
                case 4:
                    totalAdditionalDEF = 9;
                    break;
                case 5:
                    totalAdditionalDEF = 15;
                    break;
                default:
                    break;
            }
        }

        // Cập nhật điểm STR cho người chơi
        PlayerDataManager.modifyStat(player.getUniqueId(), "DEF", totalAdditionalDEF, true);
    }
}
