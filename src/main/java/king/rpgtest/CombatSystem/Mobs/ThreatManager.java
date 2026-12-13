package king.rpgtest.CombatSystem.Mobs;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.*;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.Class.TrieuHoiSu.PetManager;
import org.bukkit.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.entity.*;
import java.io.File;
import java.util.*;

public final class ThreatManager {
    private ThreatManager(){}
    private static YamlConfiguration config=new YamlConfiguration();
    private static final Map<UUID,Encounter> encounters=new HashMap<>();
    private static final Set<UUID> debug=new HashSet<>();
    private static final class Encounter {
        final Mob mob;
        final Location home;
        final Map<UUID,Double> points=new HashMap<>();
        UUID forced;
        long forcedUntil;
        boolean returning;
        Encounter(Mob mob){this.mob=mob;home=mob.getLocation().clone();}
    }
    public static void reload(){
        File f=new File(Main.getPlugin().getDataFolder(),"combat/threat.yml");
        if(!f.exists())Main.getPlugin().saveResource("combat/threat.yml",false);
        try{YamlConfiguration next=new YamlConfiguration();next.load(f);config=next;}
        catch(Exception e){Main.getPlugin().getLogger().warning("Threat config: "+e.getMessage());}
    }
    private static boolean enabled(){return config.getBoolean("enabled",true);}
    private static double n(String key,double fallback,double min,double max){
        double v=config.getDouble(key,fallback);
        return Double.isFinite(v)?Math.max(min,Math.min(max,v)):fallback;
    }
    private static double range(Encounter e){return MobBehavior.chase(e.mob,n("chase-range",30,2,256));}
    public static void bind(LivingEntity entity){
        if(entity instanceof Mob mob)encounters.putIfAbsent(mob.getUniqueId(),new Encounter(mob));
    }
    public static void remove(UUID id){encounters.remove(id);}
    public static void shutdown(){encounters.clear();debug.clear();}
    private static Player player(UUID id){Player p=Bukkit.getPlayer(id);if(p!=null)return p;for(var u:king.rpgtest.NPCSystem.NPCManager.getInstance().getAllNPCs())if(u.getEntity() instanceof Player bot&&bot.getUniqueId().equals(id))return bot;return null;}
    private static boolean eligible(Player p){
        return p!=null&&(p.isOnline()||king.rpgtest.NPCSystem.CompanionAI.isBot(p))&&!p.isDead()&&p.getGameMode()!=GameMode.CREATIVE&&p.getGameMode()!=GameMode.SPECTATOR
                &&!PlayerDeathManager.isPlayerDead(p.getUniqueId())&&(!p.hasMetadata("NPC")||king.rpgtest.NPCSystem.CompanionAI.isBot(p))&&PlayerDataManager.getCharacterData(p)!=null;
    }
    private static boolean valid(Encounter e,Player p){
        return eligible(p)&&p.getWorld().equals(e.home.getWorld())&&p.getLocation().distanceSquared(e.home)<=range(e)*range(e);
    }
    private static Player owner(Entity source){
        if(source instanceof Projectile projectile&&projectile.getShooter() instanceof Entity shooter)source=shooter;
        if(source instanceof Player p)return p;
        if(source instanceof LivingEntity l){
            Player p=PetManager.ownerOf(l);
            if(p!=null)return p;
        }
        return null;
    }
    private static double multiplier(Player p){
        String cls=PlayerDataManager.getCharacterData(p).getCLASS();
        return n("class-multiplier."+cls.toUpperCase(Locale.ROOT),1,0,100);
    }
    private static void add(Encounter e,Player p,double amount){
        if(!enabled()||MobBehavior.passive(e.mob)||e.returning||!valid(e,p)||!Double.isFinite(amount)||amount<=0)return;
        king.rpgtest.CombatSystem.Statistics.CombatStatistics.threat(p,amount);
        double v=e.points.merge(p.getUniqueId(),amount,(a,b)->Math.min(1e12,a+b));
        if(debug.contains(p.getUniqueId()))p.sendMessage("§7[Threat] "+e.mob.getName()+" +"+Math.round(amount)+" = "+Math.round(v));
    }
    public static boolean engaged(LivingEntity target){Encounter e=encounters.get(target.getUniqueId());return e!=null&&!e.points.isEmpty();}
    public static void provoke(Mob mob,Player player){Encounter e=encounters.get(mob.getUniqueId());if(e!=null&&valid(e,player)){add(e,player,1);if(!e.points.isEmpty()){MobBehavior.engage(mob);mob.setTarget(player);}}}
    public static boolean manages(LivingEntity target){return enabled()&&encounters.containsKey(target.getUniqueId());}
    public static boolean returning(LivingEntity target){
        Encounter e=encounters.get(target.getUniqueId());return enabled()&&e!=null&&e.returning;
    }
    public static void damage(Entity source,LivingEntity target,double amount){
        Encounter e=encounters.get(target.getUniqueId());
        Player p=owner(source);
        if(e==null||!valid(e,p))return;
        boolean first=e.points.isEmpty();
        MobBehavior.engage(target);
        add(e,p,Math.min(amount,target.getHealth())*multiplier(p));
        if(first&&!e.points.isEmpty())MobBehavior.assist(target,p);
    }
    public static void bonus(Player p,LivingEntity target,double amount){
        Encounter e=encounters.get(target.getUniqueId());if(e!=null)add(e,p,amount*n("shield-hit-bonus-multiplier",1,0,100));
    }
    public static boolean taunt(Player p,LivingEntity target,int seconds){
        Encounter e=encounters.get(target.getUniqueId());
        if(!enabled()||e==null)return false;
        if(e.returning||!valid(e,p)||MobBehavior.passive(target)||MobBehavior.tauntImmune(target))return true;
        double highest=e.points.values().stream().mapToDouble(Double::doubleValue).max().orElse(0);
        e.points.put(p.getUniqueId(),Math.max(e.points.getOrDefault(p.getUniqueId(),0.0),highest*n("taunt.multiplier",1.2,1,10)+1));
        MobBehavior.engage(target);
        e.forced=p.getUniqueId();e.forcedUntil=System.currentTimeMillis()+seconds*1000L;
        king.rpgtest.PartySystem.EncounterRewards.tank(p,target);
        if(e.mob.hasAI())e.mob.setTarget(p);
        return true;
    }
    public static double heal(Player caster,Player target,double requested){
        if(!eligible(target)||!Double.isFinite(requested)||requested<=0)return 0;
        double amount=Math.min(requested,Math.max(0,target.getMaxHealth()-target.getHealth()));
        king.rpgtest.CombatSystem.Statistics.CombatStatistics.heal(caster,requested,amount);
        if(amount<=0)return 0;
        target.setHealth(target.getHealth()+amount);
        if(!caster.equals(target)&&king.rpgtest.PartySystem.PartyManager.getPartyMembers(caster).contains(target))king.rpgtest.QuestsSystem.QuestManager.record(caster,king.rpgtest.QuestsSystem.QuestManager.Goal.HEAL_PARTY,"*",(int)Math.floor(amount));
        king.rpgtest.PartySystem.EncounterRewards.support(caster,target,amount);
        king.rpgtest.effect.CombatHolograms.show(caster,target,"heal",amount,null);
        if(enabled()&&eligible(caster))for(Encounter e:encounters.values())
            if(valid(e,caster)&&e.points.containsKey(target.getUniqueId()))
                add(e,caster,amount*n("heal-multiplier",.5,0,100));
        return amount;
    }
    private static void reset(Encounter e){
        MobBehavior.reset(e.mob);
        king.rpgtest.PartySystem.EncounterRewards.clear(e.mob.getUniqueId());
        e.points.clear();e.forced=null;e.forcedUntil=0;
        e.mob.setTarget(null);
        if(MobBehavior.returnHome(e.mob,config.getBoolean("return-to-spawn",true))&&e.mob.getWorld().equals(e.home.getWorld())){
            e.returning=true;
            if(!e.mob.teleport(e.home)){e.returning=false;return;}
        }
        if(config.getBoolean("heal-on-reset",true))e.mob.setHealth(e.mob.getMaxHealth());
        e.returning=false;
    }
    public static void tick(LivingEntity entity){
        Encounter e=encounters.get(entity.getUniqueId());
        if(e==null||!enabled()||!e.mob.hasAI())return;
        if(!e.mob.getWorld().equals(e.home.getWorld())){e.points.clear();e.forced=null;e.mob.setTarget(null);return;}
        if(MobBehavior.passive(entity)){e.points.clear();e.forced=null;e.mob.setTarget(null);return;}
        boolean engaged=!e.points.isEmpty()||e.forced!=null;
        if(e.mob.getLocation().distanceSquared(e.home)>range(e)*range(e) && MobBehavior.returnHome(e.mob,config.getBoolean("return-to-spawn",true))){reset(e);return;}
        e.points.keySet().removeIf(id->!valid(e,player(id)));
        Player forced=e.forced==null?null:player(e.forced);
        if(System.currentTimeMillis()<e.forcedUntil&&valid(e,forced)){
            if(!forced.equals(e.mob.getTarget()))e.mob.setTarget(forced);
            return;
        }
        e.forced=null;
        LivingEntity current=e.mob.getTarget();
        if(!engaged&&current instanceof Player p&&valid(e,p)&&e.points.isEmpty()){if(MobBehavior.neutral(entity))e.mob.setTarget(null);else {e.points.put(p.getUniqueId(),1.0);MobBehavior.engage(entity);}}
        if(e.points.isEmpty()){
            if(engaged){reset(e);return;}
            // Respect MythicMobs/vanilla detection and passive AI: no forced proximity aggro.
            return;
        }
        var best=e.points.entrySet().stream().max(Map.Entry.comparingByValue()).orElse(null);
        if(best==null)return;
        Player target=player(best.getKey());
        if(current instanceof Player p&&valid(e,p)){
            double old=e.points.getOrDefault(p.getUniqueId(),0.0);
            if(old>0&&best.getValue()<old*n("target-switch-threshold",1.15,1,10))return;
        }
        if(target!=null&&!target.equals(current))e.mob.setTarget(target);
    }
    public static String targetName(LivingEntity entity){
        if(!(entity instanceof Mob mob))return null;
        LivingEntity t=mob.getTarget();
        if(t==null||!t.isValid()||t.isDead()||!t.getWorld().equals(mob.getWorld()))return null;
        if(t instanceof Player p&&!eligible(p))return null;
        return t instanceof Player p?p.getName():t.getName();
    }
    public static void command(Player p,LivingEntity entity,String[] args){
        if(args.length>2&&args[2].equalsIgnoreCase("debug")){
            boolean on=debug.add(p.getUniqueId());if(!on)debug.remove(p.getUniqueId());
            p.sendMessage("§eThreat debug: "+on);return;
        }
        Encounter e=entity==null?null:encounters.get(entity.getUniqueId());
        if(e==null){p.sendMessage("§cHãy nhìn vào quái RPG có AI.");return;}
        if(args[1].equalsIgnoreCase("reset")){reset(e);p.sendMessage("§aĐã reset quái.");return;}
        if(args.length>2&&args[2].equalsIgnoreCase("clear")){e.points.clear();e.forced=null;e.forcedUntil=0;e.mob.setTarget(null);p.sendMessage("§aĐã xóa Threat.");return;}
        p.sendMessage("§6Target: "+Objects.toString(targetName(entity),"Không có"));
        e.points.entrySet().stream().sorted(Map.Entry.<UUID,Double>comparingByValue().reversed()).forEach(x->{
            Player player=Bukkit.getPlayer(x.getKey());
            p.sendMessage("§7"+(player==null?x.getKey():player.getName())+" §e"+Math.round(x.getValue()));
        });
    }
}
