package king.rpgtest.Class.MucSu.Skills.MucSu1;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import king.rpgtest.effect.HealParticles;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Map;

public class ThanhQuangTriLieu extends Skill {
    public ThanhQuangTriLieu(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }
    private final String name = super.getName();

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
        for (Player member : PartyManager.getPartyMembers(caster)) {
            // Loại bỏ việc hồi máu cho chính người gửi
            if (member.equals(caster)) {
                continue;
            }

            // Kiểm tra khoảng cách
            double distance = caster.getLocation().distance(member.getLocation());
            if (distance <= 20) { // Khoảng cách 20 mét
                // Tính toán lượng máu hồi phục
                int totalHeal = SkillManager.healAmout(caster, 5, 0.5, name);
                double currentHealth = member.getHealth();
                // Áp dụng hồi máu cho thành viên
                king.rpgtest.CombatSystem.Mobs.ThreatManager.heal(caster,member,totalHeal);
                PlayerDataManager.showHologram(member, "buff", totalHeal);
                // Hiển thị hiệu ứng hồi máu
                HealParticles.createHealParticles(member);
            }
        }
        deactivateSkill(caster);
    }


}
