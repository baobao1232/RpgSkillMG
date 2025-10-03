package king.rpgtest.Class.KiSi.Skills;

import king.rpgtest.Class.KiSi.KiSiListener;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataListener;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Map;

public class ThuanPhan extends Skill {

    public ThuanPhan(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }

    private final String name = super.getName();
    private int timePhan;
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

    private void ThucHienSkill(Player player){
        deactivateSkill(player);
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        int levelSkill = playerData.getSkillLevel(name);
        timePhan = (levelSkill == 1) ? 3 : (levelSkill == 2) ? 5 : (levelSkill == 3) ? 9 : 3;
        Buff thuanPhan = new Buff(name, "none", 0, timePhan, Buff.BuffType.BUFF);
        thuanPhan.apply(player);

        PlayerDataListener.phanDmg.add(player.getUniqueId());
//        SkillManager.itemdisplaySkillbuff(player, Material.PAPER, 2216, 2219, 1, 0,0,0);
        SkillManager.itemdisplaySkill(player,null, Material.PAPER, 2191, 2194, 1, 0,0,0, timePhan);
        // Sau 10s sẽ xóa caster khỏi hash phanDmg
        new BukkitRunnable() {
            @Override
            public void run() {
                thuanPhan.remove(player);
                PlayerDataListener.phanDmg.remove(player.getUniqueId());
            }
        }.runTaskLater(Main.getPlugin(), timePhan * 20L); // 20L = 1 giaay
    }
}
