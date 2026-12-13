package king.rpgtest.Class.PhapSuNguyenTo.Skills.PassiveSkills;

import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;

import java.util.Map;

public class TinhHoaPhapThuat extends Skill {

    public TinhHoaPhapThuat(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }

    @Override
    public void use(Player caster){
        //Tăng mạnh AP của player
    }

    public void applyTinhHoaPhapThuat(Player caster){
        CharacterData data=PlayerDataManager.getCharacterData(caster);
        if(data!=null){int level=data.getSkillLevel(getName());data.updatePassive(getName(),level,level);}
    }
}
