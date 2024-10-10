package king.rpgtest.Class.BacThayPhaoSung;

import king.rpgtest.Class.BacThayPhaoSung.Skills.BatKich;
import king.rpgtest.Class.BacThayPhaoSung.Skills.PhaoChongTank;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Location;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class BacThayPhaoSungSkills extends Skill {

    public BacThayPhaoSungSkills(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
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
    public void use(Player player) {
        switch (name) {
            case "Bạt Kích":
                new BatKich(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel).use(player);
                break;
            case "Pháo Chống Tank":
                new PhaoChongTank(name, levelreq, damage, cooldown, mana, getclass, level, maxlevel).use(player);
                break;
            default:
                break;
        }
    }
}
