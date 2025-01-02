package king.rpgtest.Class.MucSu.Skills.MucSu1;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import king.rpgtest.effect.HealParticles;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class HaoQuangHoMenh extends Skill {
    public HaoQuangHoMenh(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast);
    }

    private final String name = super.getName();

    @Override
    public void use(Player caster) {
        synchronized (this) {
            if (!canActiveSkill(caster)) {
                caster.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
                return;
            }

            activateSkill(caster);

            PlayerDataManager.sendCountdownTitle(caster, 3);

            new BukkitRunnable() {
                @Override
                public void run() {
                    if (caster.isOnline()) {
                        HealParticles.createHealParticles(caster);
                        int totalHeal = SkillManager.healAmout(caster, 5, 0.5);
                        double maxHealth = caster.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue();
                        caster.setHealth(Math.min(caster.getHealth() + totalHeal, maxHealth));
                        PlayerDataManager.showHologram(caster, "buff", totalHeal);
                        deactivateSkill(caster);
                    }
                }
            }.runTaskLater(Main.getPlugin(), 60L);
        }
    }
}
