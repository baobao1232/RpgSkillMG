package king.rpgtest.CombatSystem;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Cast.CastManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import java.util.*;

/** Cancels server-side hand swing while casting or during a normal-attack cooldown.
 * Does not use material cooldowns, since those may belong to unrelated skills/items.
 */
public final class AttackSwingGuard implements Listener {
    private record Attack(long expires,int tick){}
    private static final Map<UUID,Attack> attacks=new HashMap<>();
    private static final Map<UUID,Integer> swings=new HashMap<>();
    public static void start(){Bukkit.getPluginManager().registerEvents(new AttackSwingGuard(),Main.getPlugin());}
    public static void record(Player p,long started,double seconds){
        if(Double.isFinite(seconds)&&seconds>0)
            attacks.put(p.getUniqueId(),new Attack(started+(long)Math.ceil(seconds*1000),Bukkit.getCurrentTick()));
    }
    @EventHandler(priority=EventPriority.HIGHEST)
    public void swing(PlayerAnimationEvent e){
        Player p=e.getPlayer();
        if(CastManager.isCasting(p.getName())){e.setCancelled(true);return;}
        UUID id=p.getUniqueId();
        Attack a=attacks.get(id);
        int tick=Bukkit.getCurrentTick();
        if(a!=null&&System.currentTimeMillis()<a.expires()){
            // The initial successful attack's swing packet can arrive after its damage event.
            // Keep one legitimate swing on that tick, but suppress repeated swings.
            if(a.tick()!=tick||Objects.equals(swings.get(id),tick)){e.setCancelled(true);return;}
        }else if(a!=null)attacks.remove(id);
        if(!e.isCancelled())swings.put(id,tick);
    }
    @EventHandler public void quit(PlayerQuitEvent e){clear(e.getPlayer());}
    @EventHandler public void death(PlayerDeathEvent e){clear(e.getEntity());}
    private static void clear(Player p){attacks.remove(p.getUniqueId());swings.remove(p.getUniqueId());}
    public static void shutdown(){attacks.clear();swings.clear();}
}
