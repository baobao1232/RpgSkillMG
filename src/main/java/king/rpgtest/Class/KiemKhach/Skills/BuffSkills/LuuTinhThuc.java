package king.rpgtest.Class.KiemKhach.Skills.BuffSkills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public class LuuTinhThuc extends Skill {

    public LuuTinhThuc(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast);
    }

    private final String name = super.getName();
    private final int castTime = 3;
    @Override
    public void use(Player caster) {
        if (!canActiveSkill(caster)) {
            caster.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        activateSkill(caster);

        kickhoat(caster);
    }

    private void kickhoat(Player caster){
        PlayerDataManager.sendCountdownTitle(caster, castTime);
        PotionEffect slows = new PotionEffect(PotionEffectType.SLOW,castTime,5);
        caster.addPotionEffect(slows);
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(caster.getUniqueId());
        int levelSkill = playerData.getSkillLevel(name);
        int time = 3 * levelSkill;

        new BukkitRunnable(){
            @Override
            public void run(){
                if (PlayerDeathManager.isPlayerDead(caster.getUniqueId())){
                    cancel();
                    return;
                }

                if (Buff.hasBuff(caster, getName())) {
                    caster.sendMessage("Bạn đã có buff " + name + ", không thể nhận thêm.");
                    return;
                }


                List<Player> partyMembers = PartyManager.getPartyMembers(caster);

                for (Player member : partyMembers){
                    PlayerData memberData = PlayerDataManager.getPlayerDataCache().get(member.getUniqueId());
                    int currentHP = memberData.getStats().getHP();
                    //member.sendMessage("hp " + currentHP);
                    int buffHPamout = currentHP >= 5 ? (int) (currentHP * 0.2) : 1; // Đảm bảo buffHPamount tối thiểu là 1
                    int currentDEF = memberData.getStats().getDEF();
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
                    SkillManager.itemdisplaySkill(member, Material.PAPER,2191, 2194, 1, 0, 0, 0, time);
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

        }.runTaskLater(Main.getPlugin(), castTime * 20L);
    }

}
