package king.rpgtest.Class.Newbie.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import king.rpgtest.effect.HealParticles;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Map;

public class ThuatHoiMau extends Skill {

    public ThuatHoiMau(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }

    private final String name = super.getName();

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

        int totalHeal = SkillManager.healAmout(caster, 3, 0.5, name);
        double newHealth = Math.min(caster.getHealth() + totalHeal, caster.getMaxHealth());


        if(PlayerDeathManager.isPlayerDead(caster.getUniqueId())){
            deactivateSkill(caster);
            return;
        }

        caster.setHealth(newHealth);
        HealParticles.createHealParticles(caster);
        PlayerDataManager.showHologram(caster, "buff", totalHeal);
        deactivateSkill(caster);
    }
}
