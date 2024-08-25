package king.rpgtest.Class.MucSu.Skills;

import io.lumine.mythic.bukkit.utils.adventure.title.Title;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.effect.HealParticles;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class ThuatHoiMauMini extends Skill {
    public ThuatHoiMauMini(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel);
    }

    private final int damage = super.getDamage();
    private final int levelreq = super.getLevelRequired();
    private final int cooldown = super.getCooldown();
    private final int mana = super.getMana();
    private final String getclass = super.getclassNAME();
    private final String name = super.getName();
    private final int level = super.getLevel();
    private final int maxlevel = super.getmaxLevel();

    @Override
    public void use(Player caster) {
        synchronized (this) {
            if (!canActiveSkill(caster)) {
                caster.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
                return;
            }

            activateSkill(caster);

            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(caster.getUniqueId());
            int playerAP = playerData.getStats().getAP();
            PlayerDataManager.sendCountdownTitle(caster, 3);

            new BukkitRunnable() {
                @Override
                public void run() {
                    if (caster.isOnline()) {
                        HealParticles.createHealParticles(caster);
                        double maxHealth = caster.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue();
                        double total = maxHealth + playerAP;
                        double healAmount = total * 0.30;
                        int intheal = (int) healAmount;
                        caster.setHealth(Math.min(caster.getHealth() + healAmount, maxHealth));
                        PlayerDataManager.showHologram(caster, "buff", intheal);
                        deactivateSkill(caster);
                    }
                }
            }.runTaskLater(Main.getPlugin(), 60L);
        }
    }
}
