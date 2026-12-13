package king.rpgtest.Class.XaThu.Skills.BuffSkills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.CharacterData;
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

import java.util.List;
import java.util.Map;

public class KhongCheHoaLuc extends Skill {

    //buff tang gi do cho player
    public KhongCheHoaLuc(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }

    private final int damage = super.getDamage();

    private final String name = super.getName();
    private final int timecast = 3;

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

    public void ThucHienSkill(Player caster){
        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        int levelSkill = playerData.getSkillLevel(name);
        int time = (3 + 1) * levelSkill;
        int buffAmount = (levelSkill == 1 ) ? 5 : (levelSkill == 2) ? 10 : (levelSkill == 3) ? 20 : (levelSkill == 4) ? 40 : 1;

        List<Player> memberPartys = PartyManager.getPartyMembers(caster);

        for(Player member : memberPartys){
            PlayerData memberData = PlayerDataManager.getPlayerDataCache().get(member.getUniqueId());

            if (Buff.hasBuff(member, name)) {
                member.sendMessage("Bạn đã có buff " + name + ", không thể nhận thêm.");
                continue; // Nếu đã có buff, bỏ qua thành viên này
            }

            caster.swingMainHand();
            SkillManager.itemdisplaySkill(member, null, Material.PAPER, 2815, 2821, 2,90,0,0,0);
            caster.getWorld().playSound(member.getLocation(), "entity.player.levelup", 1.0f, 1.0f); // Âm thanh buff sức mạnh
            // Tạo buff
            Buff dexBuff = new Buff(name, "DEX", buffAmount, time, Buff.BuffType.BUFF);

            // Áp dụng buff cho từng thành viên
            CharacterData buffCharacter = PlayerDataManager.getCharacterData(member);
            if (buffCharacter == null || !dexBuff.install(member, () -> {
                if (PlayerDataManager.getCharacterData(member) == buffCharacter)
                    PlayerDataManager.modifyStat(member.getUniqueId(),"DEX",buffAmount,false);
            })) continue;

            // Tăng sức mạnh cho member
            PlayerDataManager.modifyStat(member.getUniqueId(), "DEX", buffAmount, true);
            member.sendMessage("Bạn nhận được buff tăng 10% tỉ lệ crit từ Khống Chế Hoả Lực!");


        }
        deactivateSkill(caster); // Đảm bảo kỹ năng bị hủy sau khi sử dụng
    }
}
