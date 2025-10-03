package king.rpgtest.Class.ThuatSi.Skills.BuffSkills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Map;

public class TamThucSieuViet extends Skill {

    public TamThucSieuViet(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }
    String name = super.getName();
    int timeBuff = 60;

    @Override
    public void use(Player caster) {
        long timecast = 5000;
        if (!canActiveSkill(caster)) {
            caster.sendMessage(ChatColor.RED + "Bạn không thể sử dụng kỹ năng lúc này.");
            return;
        }

        activateSkill(caster);

        new CastHandler(
                this,
                getCast(),
                caster,
                () -> ThucHienSkill(caster),
                () -> deactivateSkill(caster),
                timecast
        ).start();
    }


    private void ThucHienSkill(Player caster){
        if (Buff.hasBuff(caster, getName())) {
            caster.sendMessage("Bạn đã có buff " + name + ", không thể nhận thêm.");
            return;
        }

        Buff newBuff = new Buff(name, "Bỏ qua cast", 0, timeBuff, Buff.BuffType.BUFF);
        newBuff.apply(caster);
        deactivateSkill(caster);
    }
}
