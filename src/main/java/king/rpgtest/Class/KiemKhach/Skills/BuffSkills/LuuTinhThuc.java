package king.rpgtest.Class.KiemKhach.Skills.BuffSkills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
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

public class LuuTinhThuc extends Skill {

    public LuuTinhThuc(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }

    private final String name = super.getName();
    private final int castTime = 3;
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
        int time = 3 * levelSkill;

        List<Player> partyMembers = PartyManager.getPartyMembers(caster);

        for (Player member : partyMembers){
            if (Buff.hasBuff(member, name)){
                continue;
            }

            CharacterData memberData = PlayerDataManager.getCharacterData(member);
            int currentHP = memberData.getSTATS().getHP();
            //member.sendMessage("hp " + currentHP);
            int buffHPamout = currentHP >= 5 ? (int) (currentHP * 0.2) : 1; // Đảm bảo buffHPamount tối thiểu là 1
            int currentDEF = memberData.getSTATS().getDEF();
            //member.sendMessage("def " + currentDEF);
            int buffDEFamout = currentDEF >= 5 ? (int) (currentDEF * 0.2) : 1; // Đảm bảo buffHPamount tối thiểu là 1


            if(Buff.hasBuff(member, name)){
                continue;
            }

            caster.swingMainHand();

            Buff hpBuff = new Buff(name, "HP", buffHPamout, time, Buff.BuffType.BUFF);
            Buff defBuff = new Buff(name, "DEF", buffDEFamout, time, Buff.BuffType.BUFF);
            //member.sendMessage("amount HP " + buffHPamout);
            //member.sendMessage("amount DEF " + buffDEFamout);
            hpBuff.apply(member);
            defBuff.apply(member);

            PlayerDataManager.modifyStat(member.getUniqueId(), hpBuff.getStatType(), hpBuff.getAmount(), true);
            PlayerDataManager.modifyStat(member.getUniqueId(), defBuff.getStatType(), defBuff.getAmount(), true);
            member.sendMessage("Bạn nhận được buff tăng 20% " + buffHPamout + " máu và "+ buffDEFamout +" phòng thủ!");
            SkillManager.itemdisplaySkill(member,null, Material.PAPER,2191, 2194, 1, 0, 0, 0, time);
            new BukkitRunnable() {
                @Override
                public void run() {
                    PlayerDataManager.modifyStat(member.getUniqueId(), hpBuff.getStatType(), hpBuff.getAmount(), false);
                    PlayerDataManager.modifyStat(member.getUniqueId(), defBuff.getStatType(), defBuff.getAmount(), false);
                }
            }.runTaskLater(Main.getPlugin(), time * 20L);

        }
        deactivateSkill(caster); // Đảm bảo kỹ năng bị hủy sau khi sử dụng
    }

}
