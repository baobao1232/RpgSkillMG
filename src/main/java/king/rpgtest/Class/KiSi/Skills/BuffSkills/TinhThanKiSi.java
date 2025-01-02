package king.rpgtest.Class.KiSi.Skills.BuffSkills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Map;

public class TinhThanKiSi extends Skill {

    private final SkillManager skillManager = new SkillManager(Main.getPlugin());

    public TinhThanKiSi(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast);
    }

    private final String name = super.getName();
    private final int time = 10;
    private int timecast;
    @Override
    public void use(Player caster) {
        //Buff lên tăng máu, giáp cho player, đồng thời rs cooldown toàn biij kĩ năng của player.

        if (!canActiveSkill(caster)) {
            caster.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        activateSkill(caster);
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(caster.getUniqueId());
        int levelSkill = playerData.getSkillLevel(name);

        timecast = (levelSkill == 1) ? 15 : (levelSkill == 2) ? 10 : (levelSkill == 3) ? 7 : (levelSkill == 4) ? 4 : (levelSkill == 5) ? 2 : 15;
        double ratebuff = (levelSkill == 1) ? 0.1 : (levelSkill == 2) ? 0.2 : (levelSkill == 3) ? 0.3 : (levelSkill == 4) ? 0.4 : (levelSkill == 5) ? 0.5 : 0.1;
        SkillManager.castSpell(caster, Material.PAPER, 191210, 1, 0,0,150, timecast);
        // Khởi tạo BukkitRunnable để chờ 1 giây trước khi kích hoạt kỹ năng
        new BukkitRunnable() {
            @Override
            public void run() {
                deactivateSkill(caster);
                PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(caster.getUniqueId());
                int currentHP = playerData.getStats().getHP();
                int currentDEF = playerData.getStats().getDEF();

                int hpAmount = (int) (currentHP * ratebuff); // Tính 20% hp
                int defAmount = (int) (currentDEF * ratebuff);

                Map<String, Buff> playerBuffs = Buff.getActiveBuffForPlayer(caster);
                if (playerBuffs.containsKey(name)) {
                    Buff existTinhThanKSi = playerBuffs.get(name);
                    existTinhThanKSi.extend(timecast); // Kéo dài thời gian stun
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
