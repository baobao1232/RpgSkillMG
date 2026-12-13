package king.rpgtest.SkillSystem.Buff;

import king.rpgtest.Main;
import org.bukkit.Bukkit;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Buff {
    public enum BuffType { BUFF, DEBUFF }
    private final String name, statType;
    private final int amount;
    private final BuffType buffType;
    private volatile int duration;
    private volatile long startTime;
    private UUID owner;
    private Runnable cleanup;
    private static BukkitTask task;
    private static final Map<UUID,ConcurrentHashMap<String,Buff>> activeBuffs=new ConcurrentHashMap<>();
    public Buff(String name,String statType,int amount,int duration,BuffType buffType){
        this.name=name;this.statType=statType;this.amount=amount;this.duration=duration;this.buffType=buffType;
    }
    public String getName(){return name;}
    public String getStatType(){return statType;}
    public int getAmount(){return amount;}
    public int getDuration(){return duration;}
    public long getStartTime(){return startTime;}
    public BuffType getBuffType(){return buffType;}
    public long remainingMillis(){return Math.max(0,startTime+duration*1000L-System.currentTimeMillis());}
    public static void start(){
        if(task==null)task=Bukkit.getScheduler().runTaskTimer(Main.getPlugin(),()->{
            for(var group:activeBuffs.entrySet())for(Buff b:group.getValue().values())if(b.remainingMillis()==0)b.finish();
        },1L,1L);
    }
    public void apply(LivingEntity entity){
        if(entity instanceof Player p)install(p,null);
    }
    // Explicit opt-in cleanup: legacy marker buffs must never automatically modify stats.
    public boolean install(Player p,Runnable onEnd){
        if(p==null||duration<=0||owner!=null)return false;
        var map=activeBuffs.computeIfAbsent(p.getUniqueId(),k->new ConcurrentHashMap<>());
        Buff previous=map.get(name);
        if(previous!=null){
            if(previous.remainingMillis()>0)return false;
            previous.finish();
            map=activeBuffs.computeIfAbsent(p.getUniqueId(),k->new ConcurrentHashMap<>());
        }
        owner=p.getUniqueId();startTime=System.currentTimeMillis();cleanup=onEnd;
        map.put(name,this);return true;
    }
    private void finish(){
        if(owner==null)return;
        var map=activeBuffs.get(owner);
        if(map==null||!map.remove(name,this))return;
        if(map.isEmpty())activeBuffs.remove(owner,map);
        Runnable action=cleanup;cleanup=null;
        if(action!=null)try{action.run();}catch(RuntimeException e){Main.getPlugin().getLogger().warning("Buff cleanup "+name+": "+e.getMessage());}
    }
    public void remove(Player p){if(p!=null&&p.getUniqueId().equals(owner))finish();}
    public static void removeBuffByName(Player p,String name){
        if(p==null)return;var map=activeBuffs.get(p.getUniqueId());
        if(map!=null){Buff b=map.get(name);if(b!=null)b.finish();}
    }
    public static void removeAllBuffs(Player p){
        if(p==null)return;var map=activeBuffs.get(p.getUniqueId());
        if(map!=null)for(Buff b:new ArrayList<>(map.values()))b.finish();
    }
    public static boolean hasBuff(Player p,String name){
        if(p==null)return false;var map=activeBuffs.get(p.getUniqueId());Buff b=map==null?null:map.get(name);
        return b!=null&&b.remainingMillis()>0;
    }
    public static boolean hasAnyBuff(Player p){return !getActiveBuffForPlayer(p).isEmpty();}
    public static Map<String,Buff> getActiveBuffForPlayer(Player p){
        Map<String,Buff> result=new LinkedHashMap<>();if(p==null)return result;
        var map=activeBuffs.get(p.getUniqueId());if(map!=null)map.forEach((k,b)->{if(b.remainingMillis()>0)result.put(k,b);});
        return result;
    }
    public void extend(int additionalSeconds){
        if(owner==null||additionalSeconds<=0)return;
        var map=activeBuffs.get(owner);
        if(map!=null&&map.get(name)==this&&remainingMillis()>0)duration=(int)Math.min(Integer.MAX_VALUE,(long)duration+additionalSeconds);
    }
    public static void shutdown(){
        if(task!=null){task.cancel();task=null;}
        for(var map:activeBuffs.values())for(Buff b:new ArrayList<>(map.values()))b.finish();
        activeBuffs.clear();
    }
}
