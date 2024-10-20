package king.rpgtest.Class.KiSi.Skills.BuffSkills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataListener;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public class PhanCongBaoTap extends Skill {

    public PhanCongBaoTap(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }
    private final String name = super.getName();
    private final int timecast = 3;
    private final int time = 10;

    @Override
    public void use(Player caster) {
        if (!canActiveSkill(caster)) {
            caster.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        // Kích hoạt buff cho tất cả thành viên trong party
        activateSkill(caster);
        List<Player> partyMembers = PartyManager.getPartyMembers(caster);
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(caster.getUniqueId());
        int currentDEF = playerData.getStats().getDEF(); // Lấy chỉ số sức mạnh hiện tại
        int buffAmount = (int) (currentDEF * 0.2); // Tính 20% sức mạnh

        for (Player member : partyMembers) {

            if (Buff.hasBuff(member, name)) {
                member.sendMessage("Bạn đã có buff " + name + ", không thể nhận thêm.");
                continue; // Nếu đã có buff, bỏ qua thành viên này
            }
            Buff strengthBuff = new Buff(name, "DEF", buffAmount, time, Buff.BuffType.BUFF);
            Buff phanDmg = new Buff(name + "phản dmg", "Phản Damage", 0, time, Buff.BuffType.BUFF);
            // Áp dụng buff cho từng thành viên
            strengthBuff.apply(member);
            phanDmg.apply(member);

            // Tăng sức mạnh cho member
            PlayerDataManager.modifyStat(member.getUniqueId(), strengthBuff.getStatType(), buffAmount, true);

            applyShield(member);
            deactivateSkill(caster); // Đảm bảo kỹ năng bị hủy sau khi sử dụng

        }

        // Đặt thời gian cho buff
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player member : partyMembers) {
                    // Hủy buff sau thời gian đã định
                    removeShield(member);
                    PlayerDataManager.modifyStat(member.getUniqueId(), "DEF", buffAmount, false);
                }
            }
        }.runTaskLater(Main.getPlugin(), time * 20L);
    }

    private void applyShield(Player player) {
        // Thêm player vào hashset phanDmg để phản sát thương
        PlayerDataListener.phanDmg.add(player.getUniqueId());
        player.sendMessage("Bạn đã nhận buff bảo vệ từ PartyShield!");
    }

    private void removeShield(Player player) {
        // Xóa player khỏi hashset phanDmg
        PlayerDataListener.phanDmg.remove(player.getUniqueId());
        player.sendMessage("Buff bảo vệ từ PartyShield đã hết hiệu lực!");
    }
}
