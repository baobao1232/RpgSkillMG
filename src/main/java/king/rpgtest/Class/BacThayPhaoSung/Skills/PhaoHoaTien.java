package king.rpgtest.Class.BacThayPhaoSung.Skills;

import king.rpgtest.SkillSystem.Skill;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;

public class PhaoHoaTien extends Skill {

    // Bắn ra 8 quả hoả tiễn bay lại tất cả livingEntity trong tầm
    public PhaoHoaTien(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }

    private final int damage = super.getDamage();
    private final int levelreq = super.getLevelRequired();
    private final int cooldown = super.getCooldown();
    private final int mana = super.getMana();
    private final String getclass = super.getclassNAME();
    private final String name = super.getName();
    private final int level = super.getLevel();
    private final int maxlevel = super.getmaxLevel();

    public void use(Player player) {
        player.sendMessage("A du chua code");
    }
}
