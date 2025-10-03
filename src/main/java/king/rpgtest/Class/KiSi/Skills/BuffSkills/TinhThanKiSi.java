package king.rpgtest.Class.KiSi.Skills.BuffSkills;

import king.rpgtest.Class.KiSi.KiSiListener;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import king.rpgtest.effect.EffectManager;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Map;

public class TinhThanKiSi extends Skill {

    private final SkillManager skillManager = new SkillManager(Main.getPlugin());

    public TinhThanKiSi(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }

    private final String name = super.getName();
    private int timebuff;
    private int timecast;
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
        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        int levelSkill = playerData.getSkillLevel(name);

        timecast = (levelSkill == 1) ? 15 : (levelSkill == 2) ? 10 : (levelSkill == 3) ? 7 : (levelSkill == 4) ? 4 : (levelSkill == 5) ? 2 : 15;
        timebuff = 15 * levelSkill;
        double ratebuff = (levelSkill == 1) ? 0.1 : (levelSkill == 2) ? 0.2 : (levelSkill == 3) ? 0.3 : (levelSkill == 4) ? 0.4 : (levelSkill == 5) ? 0.5 : 0.1;
        deactivateSkill(caster);
        int currentHP = playerData.getSTATS().getHP();
        int currentDEF = playerData.getSTATS().getDEF();

        int hpAmount = (int) (currentHP * ratebuff); // Tính 20% hp
        int defAmount = (int) (currentDEF * ratebuff);
        caster.sendMessage("CurrentHP: " + currentHP + " Current Ratebuff: " + ratebuff);
        caster.sendMessage("hpamount = " + hpAmount);

        Map<String, Buff> playerBuffs = Buff.getActiveBuffForPlayer(caster);
        if (playerBuffs.containsKey(name)) {
            Buff existTinhThanKSi = playerBuffs.get(name);
            caster.swingMainHand();
            SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2216, 2219,2,0,0,0, 0);
            EffectManager.LapLanhXungQuanhPlayer(caster, KiSiListener.kiSi_color, 10);
            existTinhThanKSi.extend(timecast); // Kéo dài thời gian
            return;
        }

        caster.swingMainHand();
        SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 2216, 2219,2,0,0,0, 0);
        EffectManager.LapLanhXungQuanhPlayer(caster, KiSiListener.kiSi_color, 10);
        caster.getWorld().playSound(caster.getLocation(), "entity.player.levelup", 1.0f, 1.0f); // Âm thanh buff sức mạnh
        // Tạo buff
        Buff hpBuff = new Buff(name, "HP", hpAmount, timebuff, Buff.BuffType.BUFF);
        Buff strBuff = new Buff(name, "DEF", defAmount, timebuff, Buff.BuffType.BUFF);

        // Áp dụng buff cho từng thành viên
        hpBuff.apply(caster);
        strBuff.apply(caster);

        // Tăng sức mạnh cho member
        PlayerDataManager.modifyStat(caster.getUniqueId(), "HP", hpAmount, true);
        PlayerDataManager.modifyStat(caster.getUniqueId(), "DEF", defAmount, true);
//        skillManager.removeCooldown(caster);
        PlayerDataManager.displaySkills(caster);

        new BukkitRunnable() {
            @Override
            public void run() {
                PlayerDataManager.modifyStat(caster.getUniqueId(), "HP", hpAmount, false);
                PlayerDataManager.modifyStat(caster.getUniqueId(), "DEF", defAmount, false);
            }
        }.runTaskLater(Main.getPlugin(), timebuff * 20L);
    }
}
