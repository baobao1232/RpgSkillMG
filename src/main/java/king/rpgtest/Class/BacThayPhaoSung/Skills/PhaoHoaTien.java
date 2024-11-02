package king.rpgtest.Class.BacThayPhaoSung.Skills;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;
import org.bukkit.scheduler.BukkitRunnable;
import java.util.HashSet;
import java.util.Set;

public class PhaoHoaTien extends Skill {

    public PhaoHoaTien(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }

    private final int damage = super.getDamage();
    private final int radius = 10; // Bán kính tìm kiếm LivingEntity

    public void use(Player caster) {
        // check all livinEntity trong radius laasy cater lafm trung tam
        // sao do voi moi LivingEntity thi call 1 itemdisplay hoa tien
        // bay toi vi tri cua target do roi no gay dmg, hat tung

    }
}
