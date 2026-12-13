package king.rpgtest.CombatSystem;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.File;

/** Resource-pack animation is optional until its frame mapping is verified. */
public final class SwordAttackVisual {
    private static YamlConfiguration cfg;
    public static void reload() {
        File f = new File(Main.getPlugin().getDataFolder(),"combat/attack-visuals.yml");
        if (!f.exists()) Main.getPlugin().saveResource("combat/attack-visuals.yml",false);
        cfg = YamlConfiguration.loadConfiguration(f);
    }
    public static void play(Player p) {
        if (cfg == null) reload();
        if (cfg.getBoolean("kiemkhach.custom-model.enabled",false)) {
            int first=cfg.getInt("kiemkhach.custom-model.first",2702);
            int last=cfg.getInt("kiemkhach.custom-model.last",2708);
            if(first>0 && last>=first && (long)last-first<=100) {
                SkillManager.itemdisplaySkill(p,null,Material.PAPER,first,last,2,0,0,180,0);
                return;
            }
        }
        if(cfg.getBoolean("kiemkhach.sweep-particle",true))
            p.getWorld().spawnParticle(Particle.SWEEP_ATTACK,p.getLocation().add(p.getLocation().getDirection().setY(0).normalize()).add(0,1,0),1,0,0,0,0);
    }
}
