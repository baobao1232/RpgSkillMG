package king.rpgtest.Class.KiSi.Skills.BuffSkills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class TinhNhuNuocDong extends Skill {

    public TinhNhuNuocDong(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast);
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
                getCast(),
                caster,
                () -> ThucHienSkill(caster),
                () -> deactivateSkill(caster),
                timecast
        ).start();
    }

    private void ThucHienSkill(Player caster){
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(caster.getUniqueId());
        int levelSkill = playerData.getSkillLevel(name);

        timecast = (levelSkill == 1) ? 25 : (levelSkill == 2) ? 18 : (levelSkill == 3) ? 10 : 25;
        timebuff = (levelSkill == 1) ? 9 : (levelSkill == 2) ? 15 : (levelSkill == 3) ? 25 : 9;
        SkillManager.castSpell(caster, Material.PAPER, 191210, 1, 0,0,150,timecast);

        deactivateSkill(caster);
        Buff noDebuffBuff = new Buff(name, "None", 0, timebuff, Buff.BuffType.BUFF);
        noDebuffBuff.apply(caster);

        deactivateSkill(caster);
        // Tự động xóa buff sau 10 giây
        new BukkitRunnable() {
            @Override
            public void run() {
                noDebuffBuff.remove(caster);
            }
        }.runTaskLater(Main.getPlugin(), timebuff * 20L); // 200 ticks = 10 giây
    }
}
