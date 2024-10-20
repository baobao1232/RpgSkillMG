package king.rpgtest.Class.KiSi.Skills;

import king.rpgtest.Class.KiSi.KiSiListener;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerDataListener;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class ThuanPhan extends Skill {

    public ThuanPhan(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }

    @Override
    public void use(Player player) {
        if (!canActiveSkill(player)) {
            player.sendMessage("Bạn đang sử dụng kỹ năng, vui lòng chờ");
            return;
        }

        activateSkill(player);

        PlayerDataListener.phanDmg.add(player.getUniqueId());

        // Sau 10s sẽ xóa caster khỏi hash phanDmg
        new BukkitRunnable() {
            @Override
            public void run() {
                PlayerDataListener.phanDmg.remove(player.getUniqueId());
            }
        }.runTaskLater(Main.getPlugin(), 200L); // 200L = 10 giây (1 giây = 20 ticks)
        deactivateSkill(player);
    }
}
