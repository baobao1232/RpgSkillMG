package king.rpgtest.Class.MucSu.Skills.MucSu1;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import king.rpgtest.effect.HealParticles;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class ThanhQuangTriLieu extends Skill {
    public ThanhQuangTriLieu(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast);
    }


    private final String name = super.getName();
    private int castTime;
    @Override
    public void use(Player caster) {
        if (!canActiveSkill(caster)) {
            caster.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(caster.getUniqueId());
        int levelSkill = playerData.getSkillLevel(name);

        switch(levelSkill){
            case 1: castTime = 10; break;
            case 2: castTime = 7; break;
            case 3: castTime = 5; break;
            case 4: castTime = 2; break;
            default: castTime = 10; break;
        }
        activateSkill(caster);

        PlayerDataManager.sendCountdownTitle(caster, castTime);

        // Kích hoạt skill sau 5 giây
        new BukkitRunnable() {
            @Override
            public void run() {
                deactivateSkill(caster);
                // Hồi máu cho người chơi
                if (caster.isOnline()) {
                    // Lấy danh sách các thành viên trong party
                    for (Player member : PartyManager.getPartyMembers(caster)) {
                        // Loại bỏ việc hồi máu cho chính người gửi
                        if (member.equals(caster)) {
                            continue;
                        }

                        // Kiểm tra khoảng cách
                        double distance = caster.getLocation().distance(member.getLocation());
                        if (distance <= 20) { // Khoảng cách 20 mét
                            // Tính toán lượng máu hồi phục
                            int totalHeal = SkillManager.healAmout(caster, 5, 0.5);
                            double currentHealth = member.getHealth();
                            // Áp dụng hồi máu cho thành viên
                            member.setHealth(currentHealth + totalHeal);
                            PlayerDataManager.showHologram(member, "buff", totalHeal);
                            // Hiển thị hiệu ứng hồi máu
                            HealParticles.createHealParticles(member);
                        }
                    }
                }
            }
        }.runTaskLater(Main.getPlugin(), castTime * 20L); // 100L tương ứng với 5 giây
    }


}
