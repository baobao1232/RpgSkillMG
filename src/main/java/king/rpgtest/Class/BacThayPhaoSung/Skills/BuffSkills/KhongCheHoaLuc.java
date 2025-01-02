package king.rpgtest.Class.BacThayPhaoSung.Skills.BuffSkills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public class KhongCheHoaLuc extends Skill {

    //buff tang gi do cho player
    public KhongCheHoaLuc(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast);
    }

    private final int damage = super.getDamage();
    private final int levelreq = super.getLevelRequired();
    private final int cooldown = super.getCooldown();
    private final int mana = super.getMana();
    private final String getclass = super.getclassNAME();
    private final String name = super.getName();
    private final int level = super.getLevel();
    private final int maxlevel = super.getmaxLevel();
    private final int timecast = 3;
    @Override
    public void use(Player caster){
        if (!canActiveSkill(caster)) {
            caster.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        activateSkill(caster);

        PlayerDataManager.sendCountdownTitle(caster,timecast);
        PotionEffect slows = new PotionEffect(PotionEffectType.SLOW,timecast,5);
        caster.addPotionEffect(slows);
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(caster.getUniqueId());
        int levelSkill = playerData.getSkillLevel(name);
        int time = 3 * levelSkill;
        int buffAmount;

        switch (levelSkill) {
            case 1:
                buffAmount = 5; // 10% tỉ lệ crit cho level 1
                break;
            case 2:
                buffAmount = 10; // 15% tỉ lệ crit cho level 2
                break;
            case 3:
                buffAmount = 20; // 20% tỉ lệ crit cho level 3
                break;
            case 4:
                buffAmount = 40; // 30% tỉ lệ crit cho level 4
                break;
            default:
                buffAmount = 0; // Nếu không có level phù hợp, không tăng buff
                break;
        }
        new BukkitRunnable(){
            @Override
            public void run() {
                List<Player> memberPartys = PartyManager.getPartyMembers(caster);

                for(Player member : memberPartys){
                    PlayerData memberData = PlayerDataManager.getPlayerDataCache().get(member.getUniqueId());

                    if (Buff.hasBuff(member, name)) {
                        member.sendMessage("Bạn đã có buff " + name + ", không thể nhận thêm.");
                        continue; // Nếu đã có buff, bỏ qua thành viên này
                    }

                    caster.swingMainHand();
                    caster.getWorld().playSound(member.getLocation(), "entity.player.levelup", 1.0f, 1.0f); // Âm thanh buff sức mạnh
                    // Tạo buff
                    Buff dexBuff = new Buff(name, "DEX", buffAmount, time, Buff.BuffType.BUFF);

                    // Áp dụng buff cho từng thành viên
                    dexBuff.apply(member);

                    // Tăng sức mạnh cho member
                    PlayerDataManager.modifyStat(member.getUniqueId(), "DEX", buffAmount, true);
                    member.sendMessage("Bạn nhận được buff tăng 10% tỉ lệ crit từ Khống Chế Hoả Lực!");

                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            PlayerDataManager.modifyStat(member.getUniqueId(), "DEX", buffAmount, false);
                        }
                    }.runTaskLater(Main.getPlugin(), time * 20L);
                }
                deactivateSkill(caster); // Đảm bảo kỹ năng bị hủy sau khi sử dụng
            }
        }.runTaskLater(Main.getPlugin(), timecast * 20L);
    }
}
