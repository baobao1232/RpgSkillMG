package king.rpgtest.Class.KiSi.Skills.BuffSkills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class TinhThanKiSi extends Skill {

    private final SkillManager skillManager = new SkillManager(Main.getPlugin());

    public TinhThanKiSi(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }

    private final String name = super.getName();
    private final int time = 10;
    private final int timecast = 3;
    @Override
    public void use(Player caster) {
        //Buff lên tăng máu, giáp cho player, đồng thời rs cooldown toàn biij kĩ năng của player.

        if (!canActiveSkill(caster)) {
            caster.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        activateSkill(caster);
        // Thông báo cho người chơi về việc gồng kỹ năng
        PlayerDataManager.sendCountdownTitle(caster,timecast);
        PotionEffect slows = new PotionEffect(PotionEffectType.SLOW,timecast,5);
        caster.addPotionEffect(slows);

        // Khởi tạo BukkitRunnable để chờ 1 giây trước khi kích hoạt kỹ năng
        new BukkitRunnable() {
            @Override
            public void run() {
                deactivateSkill(caster);
                PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(caster.getUniqueId());
                int currentHP = playerData.getStats().getHP();
                int currentDEF = playerData.getStats().getDEF();

                int hpAmount = (int) (currentHP * 0.2); // Tính 20% hp
                int defAmount = (int) (currentDEF * 0.2);

                if (Buff.hasBuff(caster, name)) {
                    caster.sendMessage("Bạn đã có buff " + name + ", không thể nhận thêm.");
                    return;
                }

                caster.swingMainHand();
                caster.getWorld().playSound(caster.getLocation(), "entity.player.levelup", 1.0f, 1.0f); // Âm thanh buff sức mạnh
                // Tạo buff
                Buff hpBuff = new Buff(name, "HP", hpAmount, time, Buff.BuffType.BUFF);
                Buff strBuff = new Buff(name, "DEF", defAmount, time, Buff.BuffType.BUFF);

                // Áp dụng buff cho từng thành viên
                hpBuff.apply(caster);
                strBuff.apply(caster);

                // Tăng sức mạnh cho member
                PlayerDataManager.modifyStat(caster.getUniqueId(), "HP", hpAmount, true);
                PlayerDataManager.modifyStat(caster.getUniqueId(), "DEF", defAmount, true);
                skillManager.removeCooldown(caster);
                PlayerDataManager.displaySkills(caster);

                new BukkitRunnable() {
                    @Override
                    public void run() {
                        PlayerDataManager.modifyStat(caster.getUniqueId(), "HP", hpAmount, false);
                        PlayerDataManager.modifyStat(caster.getUniqueId(), "DEF", defAmount, false);
                    }
                }.runTaskLater(Main.getPlugin(), time * 20L);
            }
        }.runTaskLater(Main.getPlugin(), timecast * 20L); // Chờ 20 ticks (1 giây) trước khi kích hoạt kỹ năng
    }
}
