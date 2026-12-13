package king.rpgtest.CombatSystem.Statistics;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.*;
import king.rpgtest.PartySystem.PartyManager;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitTask;
import net.kyori.adventure.text.Component;
import java.util.*;

public final class CombatStatistics implements Listener {
    private record Key(UUID account,int character){}
    static final class Totals {
        double damage,healing,overheal,taken,manaUsed,manaRestored,threat,peak,pet;
        long hits,crits,misses,casts;
    }
    static final class Session {
        final long start=System.currentTimeMillis();
        long last=start;
        final String name,job;
        final Totals total=new Totals();
        final Map<String,Totals> skills=new LinkedHashMap<>();
        Session(CharacterData c){name=c.getNAME();job=c.getCLASS();}
        double seconds(){return Math.max(1,(last-start)/1000.0);}
    }
    private static final Map<Key,Session> active=new HashMap<>();
    private static final Map<Key,Deque<Session>> history=new LinkedHashMap<>();
    private static final Set<UUID> meters=new HashSet<>();
    private static BukkitTask task;
    private static Key key(Player p){
        if(p==null||p.hasMetadata("NPC"))return null;
        PlayerData a=PlayerDataManager.getPlayerDataCache().get(p.getUniqueId());
        return a==null||PlayerDataManager.getCharacterData(p)==null?null:new Key(p.getUniqueId(),a.getLastCharacterSelect());
    }
    private static void finish(Key k){
        Session s=active.remove(k);if(s==null)return;
        Deque<Session> h=history.computeIfAbsent(k,x->new ArrayDeque<>());
        h.addFirst(s);while(h.size()>10)h.removeLast();
        while(history.size()>512)history.remove(history.keySet().iterator().next());
    }
    private static Session touch(Player p){
        Key k=key(p);if(k==null)return null;
        Session s=active.get(k);long now=System.currentTimeMillis();
        if(s!=null&&now-s.last>10000){finish(k);s=null;}
        if(s==null){s=new Session(PlayerDataManager.getCharacterData(p));active.put(k,s);}
        s.last=now;return s;
    }
    static Session report(Player p){Key k=key(p);if(k==null)return null;Session s=active.get(k);return s!=null?s:history.getOrDefault(k,new ArrayDeque<>()).peekFirst();}
    static List<Session> history(Player p){Key k=key(p);return k==null?List.of():new ArrayList<>(history.getOrDefault(k,new ArrayDeque<>()));}
    private static void hit(Totals t,double amount,boolean crit,boolean miss){if(miss){t.misses++;return;}if(amount<=0)return;t.hits++;if(crit)t.crits++;t.damage+=amount;t.peak=Math.max(t.peak,amount);}
    public static void damage(Player p,LivingEntity target,String label,double amount,boolean crit,boolean miss){
        if(!Double.isFinite(amount)||(!miss&&amount<=0))return;
        Session s=touch(p);if(s!=null){hit(s.total,amount,crit,miss);hit(s.skills.computeIfAbsent(label,k->new Totals()),amount,crit,miss);if(label.equals("Pet"))s.total.pet+=amount;}
        if(!miss&&target instanceof Player victim){Session v=touch(victim);if(v!=null)v.total.taken+=amount;}
    }
    public static void heal(Player p,double requested,double actual){if(!Double.isFinite(requested)||requested<=0)return;Session s=touch(p);if(s!=null){s.total.healing+=actual;s.total.overheal+=Math.max(0,requested-actual);}}
    public static void mana(Player p,double used,double restored){if(used<=0&&restored<=0)return;Session s=touch(p);if(s!=null){s.total.manaUsed+=Math.max(0,used);s.total.manaRestored+=Math.max(0,restored);}}
    public static void threat(Player p,double amount){if(amount<=0||!Double.isFinite(amount))return;Session s=touch(p);if(s!=null)s.total.threat+=amount;}
    public static void cast(Player p,String name){Session s=touch(p);if(s!=null){s.total.casts++;s.skills.computeIfAbsent(name,k->new Totals()).casts++;}}
    public static void end(Player p){Key k=key(p);if(k!=null)finish(k);}
    public static void start(){
        Bukkit.getPluginManager().registerEvents(new CombatStatistics(),Main.getPlugin());
        task=Bukkit.getScheduler().runTaskTimer(Main.getPlugin(),()->{
            long now=System.currentTimeMillis();
            for(Key k:new ArrayList<>(active.keySet()))if(now-active.get(k).last>10000)finish(k);
            for(UUID id:meters){Player p=Bukkit.getPlayer(id);if(p!=null){Session s=active.get(key(p));if(s!=null)p.sendActionBar(Component.text("DPS "+fmt(s.total.damage/s.seconds())+"   |   HPS "+fmt(s.total.healing/s.seconds())));}}
        },20,20);
    }
    public static void shutdown(){if(task!=null)task.cancel();active.clear();history.clear();meters.clear();}
    @EventHandler public void quit(PlayerQuitEvent e){end(e.getPlayer());meters.remove(e.getPlayer().getUniqueId());}
    @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true) public void nativeTaken(EntityDamageEvent e){
        if(e.getCause()==EntityDamageEvent.DamageCause.CUSTOM||!(e.getEntity() instanceof Player p)||e.getFinalDamage()<=0)return;
        Session s=touch(p);if(s!=null)s.total.taken+=Math.min(p.getHealth(),e.getFinalDamage());
    }
    static String fmt(double n){return String.format(Locale.US,"%,.1f",n);}
    static List<Player> party(Player p){Set<Player> list=new LinkedHashSet<>();list.add(p);List<Player> members=PartyManager.getPartyMembers(p);if(members!=null)list.addAll(members);return list.stream().filter(x->x!=null&&x.isOnline()).toList();}
    public static boolean command(Player p,String[] args){
        String page=args.length<2?"stats":args[1].toLowerCase(Locale.ROOT);
        if(page.equals("meter")){boolean on=meters.add(p.getUniqueId());if(!on)meters.remove(p.getUniqueId());p.sendMessage(on?"§aDPS meter bật":"§7DPS meter tắt");return true;}
        if(!Set.of("stats","skills","party","history","report","detail","skilldetail","session").contains(page))return false;
        int index=0;String detail=args.length>2?args[2]:"";
        try{index=Integer.parseInt(detail);}catch(NumberFormatException ignored){}
        CombatDialog.open(p,page,index,detail);return true;
    }
}
