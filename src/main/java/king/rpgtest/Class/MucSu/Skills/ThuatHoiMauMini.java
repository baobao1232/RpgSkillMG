package king.rpgtest.Class.MucSu.Skills;

import io.lumine.mythic.bukkit.utils.adventure.title.Title;
import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class ThuatHoiMauMini extends Skill {
    public ThuatHoiMauMini(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel);
    }

    private final int damage = super.getDamage();
    private final int levelreq = super.getLevelRequired();
    private final int cooldown = super.getCooldown();
    private final int mana = super.getMana();
    private final String getclass = super.getclassNAME();
    private final String name = super.getName();
    private final int level = super.getLevel();
    private final int maxlevel = super.getmaxLevel();

    @Override
    public void use(Player caster) {
        // Hiển thị Title cho người chơi
        caster.sendTitle("Đang sử dụng skill!", "Chờ 3 giây...", 10, 70, 20);

        // Kích hoạt skill sau 3 giây
        new BukkitRunnable() {
            @Override
            public void run() {
                // Hồi máu cho người chơi
                if (caster.isOnline()) {
                    caster.setHealth(Math.min(caster.getHealth() + 100, caster.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue()));
                }
            }
        }.runTaskLater(Main.getPlugin(), 60L); // 60L tương ứng với 3 giây
    }
}
