package king.rpgtest.Class.KiemKhach.Skills.BuffSkills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public class KiemDinhThienHa extends Skill {

    public KiemDinhThienHa(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast);
    }


    private final String name = super.getName();
    private final int time = 10;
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
                getCast(),
                caster,
                () -> ThucHienSkill(caster),
                () -> deactivateSkill(caster),
                timecast
        ).start();
    }

    private void ThucHienSkill(Player caster){
        // Thông báo cho người chơi về việc gồng kỹ năng
        PlayerDataManager.sendCountdownTitle(caster,timecast);

        // Khởi tạo BukkitRunnable để chờ 1 giây trước khi kích hoạt kỹ năng
        new BukkitRunnable() {
            @Override
            public void run() {
                // Lấy danh sách thành viên trong party
                List<Player> partyMembers = PartyManager.getPartyMembers(caster);
                PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(caster.getUniqueId());
                int levelSkill = playerData.getSkillLevel(name);
                double buffpercentLevel = buffPercentLevel(levelSkill);

                // Buff tăng 20% sức mạnh cho mỗi thành viên trong party trong vòng 10 giây
                for (Player member : partyMembers) {
                    PlayerData memberData = PlayerDataManager.getPlayerDataCache().get(member.getUniqueId());
                    int currentStrength = memberData.getStats().getSTR(); // Lấy chỉ số sức mạnh hiện tại
                    int buffAmount = (int) (currentStrength * buffpercentLevel);

                    if (Buff.hasBuff(member, name)) {
                        member.sendMessage("Bạn đã có buff " + name + ", không thể nhận thêm.");
                        continue; // Nếu đã có buff, bỏ qua thành viên này
                    }
                    caster.swingMainHand();
                    caster.getWorld().playSound(member.getLocation(), "entity.player.levelup", 1.0f, 1.0f); // Âm thanh buff sức mạnh
                    SkillManager.itemdisplaySkillbuff(member, Material.PAPER, 2187, 2190, 1, 0, 90, 0);
//                    startParticles(member);

                    // Tạo buff
                    Buff strengthBuff = new Buff(name, "STR", buffAmount, time, Buff.BuffType.BUFF);

                    // Áp dụng buff cho từng thành viên
                    strengthBuff.apply(member);

                    // Tăng sức mạnh cho member
                    PlayerDataManager.modifyStat(member.getUniqueId(), strengthBuff.getStatType(), buffAmount, true);
                    member.sendMessage("Bạn nhận được buff tăng 20% sức mạnh từ KiemDinhThienHa!");

                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            PlayerDataManager.modifyStat(member.getUniqueId(), strengthBuff.getStatType(), buffAmount, false);
                        }
                    }.runTaskLater(Main.getPlugin(), time * 20L);
                }

                deactivateSkill(caster); // Đảm bảo kỹ năng bị hủy sau khi sử dụng
            }
        }.runTaskLater(Main.getPlugin(), timecast * 20L); // Chờ 20 ticks (1 giây) trước khi kích hoạt kỹ năng
    }

    private double buffPercentLevel(int level){
        switch(level){
            case 1: return 0.1;
            case 2: return 0.15;
            case 3: return 0.25;
            case 4: return 0.35;
            case 5: return 0.45;
            default: return 0.0;
        }
    }
}
