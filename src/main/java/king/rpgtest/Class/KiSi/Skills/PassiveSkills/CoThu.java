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
        CharacterData data=PlayerDataManager.getCharacterData(player);
        if(data!=null){int level=data.getSkillLevel(getName());data.updatePassive(getName(),level,level);}
    }
}
