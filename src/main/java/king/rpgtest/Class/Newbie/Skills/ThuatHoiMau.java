package king.rpgtest.Class.Newbie.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import king.rpgtest.effect.HealParticles;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class ThuatHoiMau extends Skill {

    public ThuatHoiMau(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast);
    }

    @Override
    public void use(Player caster) {
        // Hồi một lượng máu cho bản thân
        int totalHeal = SkillManager.healAmout(caster, 3, 0.5); // Lượng máu hồi phục
        double newHealth = Math.min(caster.getHealth() + totalHeal, caster.getMaxHealth());
        PlayerDataManager.sendCountdownTitle(caster, 3);

        new BukkitRunnable(){
            @Override
            public void run() {
                if(PlayerDeathManager.isPlayerDead(caster.getUniqueId())){
                    cancel();
                }
                caster.setHealth(newHealth);
                HealParticles.createHealParticles(caster);
                PlayerDataManager.showHologram(caster, "buff", totalHeal);
                cancel();
            }
        }.runTaskLater(Main.getPlugin(), 60L);
    }
}
