package king.rpgtest.CombatSystem.Mobs;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.*;
import org.bukkit.persistence.PersistentDataType;
import java.util.*;

/** Optional encounter controller. MythicMobs retains navigation and skill execution. */
public final class MobBehavior {
    private MobBehavior(){}
    public enum Mode { MYTHIC, PASSIVE, NEUTRAL, AGGRESSIVE, ASSIST }
    public record Phase(String id,double hp,double damage,double speed,boolean tauntImmune,double incoming,String message){}
    public record Rules(Mode mode,double detection,double chase,boolean returnHome,double assist,boolean boss,int enrage,double enrageDamage,List<Phase> phases){}
    private static final class State {
        final Rules rules; final double speed; final Location home;
        final Set<String> fired=new HashSet<>();
        long started,lastScan; Phase phase; boolean enraged;
        State(LivingEntity e,Rules r){rules=r;home=e.getLocation();var a=e.getAttribute(Attribute.MOVEMENT_SPEED);speed=a==null?0:a.getBaseValue();}
    }
    private static final Map<UUID,State> states=new HashMap<>();
    private static NamespacedKey key(String s){return new NamespacedKey(Main.getPlugin(),s);}
    private static double number(ConfigurationSection c,String k,double d,double lo,double hi){double n=c.getDouble(k,d);return Double.isFinite(n)?Math.max(lo,Math.min(hi,n)):d;}
    public static Rules parse(ConfigurationSection c){
        List<Phase> phases=new ArrayList<>();
        var section=c.getConfigurationSection("boss.phases");
        if(section!=null)for(String id:section.getKeys(false)){
            var p=section.getConfigurationSection(id);if(p==null)continue;
            if(!id.matches("[a-zA-Z0-9_-]{1,48}"))throw new IllegalArgumentException("Invalid boss phase ID "+id);
            phases.add(new Phase(id,number(p,"hp-percent",50,1,99),number(p,"damage-multiplier",1,0,10),number(p,"speed-multiplier",1,0,3),p.getBoolean("taunt-immune",false),number(p,"incoming-multiplier",1,0,5),p.getString("message","")));
        }
        phases.sort(Comparator.comparingDouble(Phase::hp).reversed().thenComparing(Phase::id));
        return new Rules(Mode.valueOf(c.getString("ai.behavior","MYTHIC").toUpperCase(Locale.ROOT)),number(c,"ai.detection-range",16,1,64),number(c,"ai.chase-range",-1,-1,256),c.getBoolean("ai.return-to-spawn",true),number(c,"ai.assist-range",8,1,32),c.getBoolean("boss.enabled",false),(int)number(c,"boss.enrage-after",0,0,86400),number(c,"boss.enrage-damage-multiplier",1.5,1,10),List.copyOf(phases));
    }
    public static void bind(LivingEntity e,Rules r){states.put(e.getUniqueId(),new State(e,r));}
    public static void remove(UUID id){states.remove(id);}
    public static void shutdown(){states.clear();}
    public static double chase(LivingEntity e,double fallback){State s=states.get(e.getUniqueId());return s==null||s.rules.chase<2?fallback:s.rules.chase;}
    public static boolean returnHome(LivingEntity e,boolean fallback){State s=states.get(e.getUniqueId());return s==null||s.rules.mode==Mode.MYTHIC?fallback:s.rules.returnHome;}
    public static boolean passive(LivingEntity e){State s=states.get(e.getUniqueId());return s!=null&&s.rules.mode==Mode.PASSIVE;}
    public static boolean neutral(LivingEntity e){State s=states.get(e.getUniqueId());return s!=null&&s.rules.mode==Mode.NEUTRAL;}
    public static boolean tauntImmune(LivingEntity e){State s=states.get(e.getUniqueId());return s!=null&&s.phase!=null&&s.phase.tauntImmune;}
    public static double outgoing(LivingEntity e){State s=states.get(e.getUniqueId());return s==null?1:(s.phase==null?1:s.phase.damage)*(s.enraged?s.rules.enrageDamage:1);}
    public static double incoming(LivingEntity e){State s=states.get(e.getUniqueId());return s==null||s.phase==null?1:s.phase.incoming;}
    public static String label(LivingEntity e){State s=states.get(e.getUniqueId());if(s==null||!s.rules.boss)return "";return (s.phase==null?"":"§6"+s.phase.id)+(s.enraged?" §cCUỒNG NỘ":"");}
    private static boolean eligible(Player p){return p.isOnline()&&!p.isDead()&&p.getGameMode()==GameMode.SURVIVAL&&PlayerDataManager.getCharacterData(p)!=null&&!king.rpgtest.PlayerDeathSystem.PlayerDeathManager.isPlayerDead(p.getUniqueId())&&!p.hasMetadata("NPC");}
    public static void engage(LivingEntity e){State s=states.get(e.getUniqueId());if(s!=null&&s.started==0)s.started=System.currentTimeMillis();}
    public static void reset(LivingEntity e){
        State s=states.get(e.getUniqueId());if(s==null)return;
        s.started=0;s.phase=null;s.enraged=false;s.fired.clear();
        var a=e.getAttribute(Attribute.MOVEMENT_SPEED);if(a!=null)a.setBaseValue(s.speed);
        e.getPersistentDataContainer().remove(key("boss_phase"));e.getPersistentDataContainer().remove(key("boss_enraged"));
    }
    private static void announce(LivingEntity e,String message){if(message.isBlank())return;for(Player p:e.getWorld().getPlayers())if(p.getLocation().distanceSquared(e.getLocation())<=64*64)p.sendMessage(ChatColor.translateAlternateColorCodes('&',message));}
    public static void tick(LivingEntity e){
        State s=states.get(e.getUniqueId());if(s==null)return;
        long now=System.currentTimeMillis();
        if(e instanceof Mob mob&&mob.hasAI()&&now-s.lastScan>=1000){
            s.lastScan=now;
            if(s.rules.mode==Mode.PASSIVE)mob.setTarget(null);
            else if(s.rules.mode==Mode.AGGRESSIVE&&mob.getTarget()==null){
                Player closest=null;double distance=s.rules.detection*s.rules.detection;
                for(Player p:e.getWorld().getPlayers())if(eligible(p)&&mob.hasLineOfSight(p)){
                    double d=p.getLocation().distanceSquared(e.getLocation());if(d<distance&&p.getLocation().distanceSquared(s.home)<=chase(e,30)*chase(e,30)){distance=d;closest=p;}
                }
                if(closest!=null)ThreatManager.provoke(mob,closest);
            }
        }
        if(!s.rules.boss||s.started==0)return;
        double hp=100*e.getHealth()/Math.max(1,e.getMaxHealth());
        for(Phase p:s.rules.phases)if(hp<=p.hp&&s.fired.add(p.id)){
            s.phase=p;
            var a=e.getAttribute(Attribute.MOVEMENT_SPEED);if(a!=null)a.setBaseValue(Math.min(1,s.speed*p.speed));
            e.getPersistentDataContainer().set(key("boss_phase"),PersistentDataType.STRING,p.id);
            announce(e,p.message);
        }
        if(!s.enraged&&s.rules.enrage>0&&now-s.started>=s.rules.enrage*1000L){
            s.enraged=true;e.getPersistentDataContainer().set(key("boss_enraged"),PersistentDataType.BYTE,(byte)1);announce(e,"&cBoss đã cuồng nộ!");
        }
    }
    public static void assist(LivingEntity attacked,Player p){
        State origin=states.get(attacked.getUniqueId());if(origin==null)return;
        for(Entity nearby:attacked.getNearbyEntities(32,16,32))if(nearby instanceof Mob mob&&mob.getTarget()==null){
            State s=states.get(mob.getUniqueId());if(s==null||s.rules.mode!=Mode.ASSIST||!mob.hasAI())continue;
            MobStats a=MobManager.stats(attacked),b=MobManager.stats(mob);
            if(a!=null&&b!=null&&a.id().equals(b.id())&&mob.getLocation().distanceSquared(attacked.getLocation())<=s.rules.assist*s.rules.assist)ThreatManager.provoke(mob,p);
        }
    }
}
