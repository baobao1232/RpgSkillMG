package king.rpgtest.Class.KiSi.Skills.BuffSkills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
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
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.Map;

public class PhanCongBaoTap extends Skill {

    public PhanCongBaoTap(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }
    private final String name = super.getName();
    private int timecast;
    private int time;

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

        timecast = (levelSkill == 1) ? 20 : (levelSkill == 2) ? 13 : (levelSkill == 3) ? 6 : 20;
        time = (levelSkill == 1) ? 4 : (levelSkill == 2) ? 8 : (levelSkill == 3) ? 15 : 3;

        deactivateSkill(caster);
        List<Player> partyMembers = PartyManager.getPartyMembers(caster);
        for (Player member : partyMembers) {
            Map<String, Buff> playerBuffs = Buff.getActiveBuffForPlayer(member);
            if (playerBuffs.containsKey(name)) {
                Buff existTinhThanKSi = playerBuffs.get(name);
                existTinhThanKSi.extend(time); // Kéo dài thời gian buff nếu đã tồn tại
                return;
            }
            SkillManager.itemdisplaySkill(member,null, Material.PAPER, 2216, 2219, 1, 0, 0, 0, time); // Hiển thị item skill
            Buff phanDmg = new Buff(name, "Phản Damage", 0, time, Buff.BuffType.BUFF);
            phanDmg.apply(member); // Áp dụng buff phản damage

            applyShield(member); // Áp dụng khiên

            // Tắt kỹ năng sau khi sử dụng
            deactivateSkill(caster);
        }

        // Đặt thời gian cho buff
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player member : partyMembers) {
                    removeShield(member); // Xóa khiên khi hết buff
                }
            }
        }.runTaskLater(Main.getPlugin(), time * 20L); // Xóa khiên sau khi buff hết thời gian
    }

    private void applyShield(Player player) {
        // Thêm player vào hashset phanDmg để phản sát thương
        PlayerDataListener.phanDmg.add(player.getUniqueId());
    }

    private void removeShield(Player player) {
        // Xóa player khỏi hashset phanDmg
        PlayerDataListener.phanDmg.remove(player.getUniqueId());
    }
}
