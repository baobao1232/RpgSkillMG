package king.rpgtest.CombatSystem;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.*;
import king.rpgtest.CombatSystem.Dummy.TrainingDummy;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.*;
import java.io.File;
import java.util.*;

public final class DamageEngine {
    private DamageEngine() {}
    private static YamlConfiguration config = new YamlConfiguration();
    private static final Set<UUID> DEBUG = new HashSet<>();
    public record Result(int damage, boolean critical, boolean missed) {}
    public static void reload() {
        SwordAttackVisual.reload();
        File file = new File(Main.getPlugin().getDataFolder(), "combat/damage.yml");
        if (!file.exists()) Main.getPlugin().saveResource("combat/damage.yml", false);
        YamlConfiguration next = new YamlConfiguration();
        try { next.load(file); config = next; }
        catch (Exception e) { Main.getPlugin().getLogger().warning("Damage config: " + e.getMessage()); }
    }
    public static double number(String key, double fallback, double min, double max) {
        double n = config.getDouble(key, fallback);
        return Double.isFinite(n) ? Math.max(min, Math.min(max, n)) : fallback;
    }
    public static double defense(LivingEntity target) {
        if (TrainingDummy.isDummy(target)) return TrainingDummy.defense(target);
        var mob=king.rpgtest.CombatSystem.Mobs.MobManager.stats(target);
        if(mob!=null)return mob.def();
        if (target instanceof Player p) {
            CharacterData data = PlayerDataManager.getCharacterData(p);
            if (data != null && data.getSTATS() != null) return data.getSTATS().getDEF();
        }
        return 0;
    }
    public static double evasion(LivingEntity target) {
        if (TrainingDummy.isDummy(target)) return TrainingDummy.evasion(target);
        var mob=king.rpgtest.CombatSystem.Mobs.MobManager.stats(target);
        if(mob!=null)return mob.eva();
        if (target instanceof Player p) {
            CharacterData data = PlayerDataManager.getCharacterData(p);
            if (data != null && data.getSTATS() != null) return data.getSTATS().getEVA();
        }
        return 0;
    }
    public static Result calculate(double raw, int dex, int id, LivingEntity target, boolean ignoreDef, boolean allowEvade) {
        if (!Double.isFinite(raw)) return new Result(0, false, true);
        double evade = Math.min(number("evasion.max-chance", .5, 0, 1),
                Math.max(0, evasion(target)) * number("evasion.chance-per-eva", .001, 0, 1));
        if (allowEvade && config.getBoolean("evasion.enabled", true) && Math.random() < evade)
            return new Result(0, false, true);
        double def = ignoreDef || !config.getBoolean("defense.enabled", true) ? 0 :
                Math.max(0, defense(target)) * number("defense.multiplier", 1, 0, 100);
        double damage = Math.max(number("damage.minimum", 1, 0, 100000), raw - def);
        double chance = Math.min(number("critical.max-chance", 1, 0, 1),
                Math.max(0, dex) * number("critical.chance-per-dex", .005, 0, 1));
        boolean crit = config.getBoolean("critical.enabled", true) && Math.random() < chance;
        if (crit) damage *= number("critical.multiplier", 2, 1, 100);
        damage += id;
        return new Result((int)Math.max(0, Math.min(Integer.MAX_VALUE, damage)), crit, false);
    }
    public static double soul(double damage, int soul) {
        if (!config.getBoolean("soul.enabled", true)) return damage;
        return damage * (soul < 20 ? number("soul.below-20-multiplier", .1, 0, 1) :
                soul < 50 ? number("soul.below-50-multiplier", .5, 0, 1) : 1);
    }
    public static boolean knockback() { return config.getBoolean("knockback.enabled", true); }
    public static void debug(Player p, double raw, Result r) {
        if (DEBUG.contains(p.getUniqueId())) p.sendMessage("§6[Combat] §7Raw: " + raw + " | Crit: " + r.critical()
                + " | Miss: " + r.missed() + " | Damage: " + r.damage());
    }
    public static void command(Player p, String[] args) {
        if (!p.hasPermission("rpgtest.rpg.admin")) { p.sendMessage("§cKhông có quyền."); return; }
        if (args.length > 1 && args[1].equalsIgnoreCase("reload")) { reload(); p.sendMessage("§aĐã reload damage.yml."); }
        else if (args.length > 1 && args[1].equalsIgnoreCase("debug")) {
            boolean enabled = DEBUG.add(p.getUniqueId());
            if (!enabled) DEBUG.remove(p.getUniqueId());
            p.sendMessage("§eCombat debug: " + enabled);
        } else p.sendMessage("§e/rpg combat <debug|reload>");
    }
}
