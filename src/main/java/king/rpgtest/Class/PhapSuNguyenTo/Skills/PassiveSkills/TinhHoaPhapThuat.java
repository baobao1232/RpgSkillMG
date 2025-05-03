package king.rpgtest.Class.PhapSuNguyenTo.Skills.PassiveSkills;

import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

import java.util.Map;

public class TinhHoaPhapThuat extends Skill {

    public TinhHoaPhapThuat(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites);
    }

    @Override
    public void use(Player caster){
        //Tăng mạnh AP của player
    }

    public void applyTinhHoaPhapThuat(Player caster){
        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        int currentLevel = playerData.getSkillLevel(super.getName());

        // Tổng điểm STR cần thêm
        int totalAdditionalAP = 0;
        for (int level = 1; level <= currentLevel; level++) {
            switch (level) {
                case 1:
                    totalAdditionalAP = 2;
                    break;
                case 2:
                    totalAdditionalAP = 4;
                    break;
                case 3:
                    totalAdditionalAP = 6;
                    break;
                case 4:
                    totalAdditionalAP = 8;
                    break;
                case 5:
                    totalAdditionalAP = 10;
                    break;
                case 6:
                    totalAdditionalAP = 12;
                    break;
                case 7:
                    totalAdditionalAP = 14;
                    break;
                case 8:
                    totalAdditionalAP = 16;
                    break;
                case 9:
                    totalAdditionalAP = 18;
                    break;
                case 10:
                    totalAdditionalAP = 20;
                    break;
                default:
                    break;
            }
        }

        // Cập nhật điểm STR cho người chơi
        PlayerDataManager.modifyStat(caster.getUniqueId(), "DEF", totalAdditionalAP, true);
    }
}
