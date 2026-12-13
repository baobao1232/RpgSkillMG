package king.rpgtest;
import org.bukkit.entity.LivingEntity;
import king.rpgtest.CombatSystem.DamageEngine;
public class PlayerUntil {
    public static int crit(int stats, int dex, int id, int baseDamage, LivingEntity entity, String type) {
        return DamageEngine.calculate(type.contains("skill") ? baseDamage : (double)stats + baseDamage,
                dex, id, entity, type.contains("ignoreDef"), false).damage();
    }
}
