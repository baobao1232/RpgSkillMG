package king.rpgtest.SkillSystem.Buff;

import org.bukkit.*;
import org.bukkit.boss.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.*;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.ArmorStand;
import org.bukkit.util.Transformation;

import java.util.*;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.SkillManager;

public class StatusEffect {

    public enum DisplayType { ARMOR_STAND, ITEM_DISPLAY }

    public final String name;
    public final Buff.BuffType type;
    public final int modelData;
    public final DisplayType displayType;
    public final boolean lockSkills;
    public final List<PotionEffect> potionEffects;
    public final boolean rotate;
    public final Vector scale;
    public final String displayName;

    public StatusEffect(String name, Buff.BuffType type, int modelData, DisplayType displayType,
                        boolean lockSkills, List<PotionEffect> potionEffects,
                        boolean rotate, Vector scale, String displayName) {
        this.name = name;
        this.type = type;
        this.modelData = modelData;
        this.displayType = displayType;
        this.lockSkills = lockSkills;
        this.potionEffects = potionEffects;
        this.rotate = rotate;
        this.scale = scale;
        this.displayName = displayName;
    }

    private static final String TAG="rpg_status_display";
    private static final Map<UUID,State> states=new HashMap<>();
    private static org.bukkit.scheduler.BukkitTask task;
    private static final class Active {
        final StatusEffect effect;
        final Entity display;
        final long expires;
        Buff marker;
        float angle;
        Active(StatusEffect e,Entity d,long end){effect=e;display=d;expires=end;}
    }
    private static final class State {
        final LivingEntity target;
        final boolean ai,gravity,silent;
        final Map<String,Active> effects=new LinkedHashMap<>();
        final Map<org.bukkit.potion.PotionEffectType,PotionEffect> originals=new HashMap<>();
        final Map<org.bukkit.potion.PotionEffectType,PotionEffect> applied=new HashMap<>();
        final long started=System.currentTimeMillis();
        State(LivingEntity t){target=t;ai=t.hasAI();gravity=t.hasGravity();silent=t.isSilent();}
    }
    public static void start(){
        if(task!=null)return;
        for(World w:Bukkit.getWorlds())for(Entity e:w.getEntities())if(e.getScoreboardTags().contains(TAG))e.remove();
        task=Bukkit.getScheduler().runTaskTimer(Main.getPlugin(),StatusEffect::tick,1L,2L);
    }
    public static void apply(LivingEntity target,long durationSec,StatusEffect effect){
        if(target==null||!target.isValid()||target.isDead()||durationSec<=0||effect==null)return;
        if(effect.type==Buff.BuffType.DEBUFF&&king.rpgtest.CombatSystem.Mobs.MobBehavior.controlImmune(target))return;
        State s=states.computeIfAbsent(target.getUniqueId(),k->new State(target));
        Active old=s.effects.get(effect.name);
        if(old==null)king.rpgtest.effect.CombatHolograms.show(null,target,"status",0,effect.name);
        // Preserve existing no-stack behavior for identical effects; longer reapplications refresh.
        long expires=System.currentTimeMillis()+Math.min(Integer.MAX_VALUE,durationSec)*1000L;
        if(old!=null&&old.expires>=expires)return;
        if(old!=null){old.display.remove();if(old.marker!=null&&target instanceof Player p)old.marker.remove(p);}
        Active a=new Active(effect,createDisplay(target,effect),expires);
        s.effects.put(effect.name,a);
        if(target instanceof Player p){
            a.marker=new Buff(effect.name,"none",0,(int)Math.min(Integer.MAX_VALUE,durationSec),effect.type);
            a.marker.apply(p);
            refreshPotions(s);
        }else{
            target.setAI(false);target.setSilent(true);target.setVelocity(new Vector());target.setGravity(false);
            if(target instanceof Mob m)m.setTarget(null);
        }
    }
    public static boolean locksSkills(Player p){
        State s=states.get(p.getUniqueId());if(s==null)return false;
        long now=System.currentTimeMillis();
        return s.effects.values().stream().anyMatch(a->a.effect.lockSkills&&a.expires>now);
    }
    private static void refreshPotions(State s){
        if(!(s.target instanceof Player p))return;
        Map<org.bukkit.potion.PotionEffectType,PotionEffect> wanted=new HashMap<>();
        long now=System.currentTimeMillis();
        for(Active a:s.effects.values())for(PotionEffect e:a.effect.potionEffects){
            int ticks=(int)Math.min(e.getDuration(),Math.max(1,(a.expires-now+49)/50));
            PotionEffect candidate=new PotionEffect(e.getType(),ticks,e.getAmplifier(),e.isAmbient(),e.hasParticles(),e.hasIcon());
            wanted.merge(e.getType(),candidate,(x,y)->x.getAmplifier()>y.getAmplifier()||(x.getAmplifier()==y.getAmplifier()&&x.getDuration()>=y.getDuration())?x:y);
        }
        for(var type:new HashSet<>(s.applied.keySet())){
            if(wanted.containsKey(type))continue;
            PotionEffect ours=s.applied.remove(type),current=p.getPotionEffect(type);
            boolean owned=current==null||current.getAmplifier()==ours.getAmplifier()&&current.getDuration()<=ours.getDuration()+2;
            PotionEffect original=s.originals.remove(type);
            if(owned){p.removePotionEffect(type);if(original!=null){int left=original.getDuration()-(int)((now-s.started)/50);if(left>0)p.addPotionEffect(new PotionEffect(type,left,original.getAmplifier(),original.isAmbient(),original.hasParticles(),original.hasIcon()));}}
        }
        for(var entry:wanted.entrySet()){
            var type=entry.getKey();PotionEffect next=entry.getValue();
            if(!s.originals.containsKey(type))s.originals.put(type,p.getPotionEffect(type));
            PotionEffect current=p.getPotionEffect(type);
            if(current==null||current.getAmplifier()<=next.getAmplifier()){p.addPotionEffect(next);s.applied.put(type,next);}
        }
    }
    private static Entity createDisplay(LivingEntity target,StatusEffect effect){
        Location loc=target.getLocation();
        ItemStack item=new ItemStack(Material.PAPER);ItemMeta meta=item.getItemMeta();
        if(meta!=null){meta.setCustomModelData(effect.modelData);item.setItemMeta(meta);}
        if(effect.displayType==DisplayType.ARMOR_STAND){
            return target.getWorld().spawn(loc,ArmorStand.class,e->{e.addScoreboardTag(TAG);e.setPersistent(false);e.setInvisible(true);e.setMarker(true);e.setGravity(false);e.getEquipment().setHelmet(item);});
        }
        return target.getWorld().spawn(loc,ItemDisplay.class,e->{e.addScoreboardTag(TAG);e.setPersistent(false);e.setGravity(false);e.setItemStack(item);e.setCustomName(effect.displayName);e.setCustomNameVisible(true);
            e.setTransformation(new Transformation(new Vector3f(),new Quaternionf(),new Vector3f((float)effect.scale.getX(),(float)effect.scale.getY(),(float)effect.scale.getZ()),new Quaternionf()));});
    }
    private static void tick(){
        long now=System.currentTimeMillis();
        for(State s:new ArrayList<>(states.values())){
            if(!s.target.isValid()||s.target.isDead()){clear(s.target);continue;}
            boolean changed=false;
            for(Active a:new ArrayList<>(s.effects.values())){
                if(a.expires<=now){s.effects.remove(a.effect.name,a);a.display.remove();if(a.marker!=null&&s.target instanceof Player p)a.marker.remove(p);changed=true;continue;}
                if(a.display.isValid()){Location l=s.target.getLocation();if(a.effect.rotate){a.angle=(a.angle-5+360)%360;l.setYaw(a.angle);}a.display.teleport(l);}
            }
            if(s.effects.isEmpty()){clear(s.target);continue;}
            if(changed)refreshPotions(s);
        }
    }
    public static void clear(LivingEntity target){
        State s=states.remove(target.getUniqueId());if(s==null)return;
        for(Active a:s.effects.values()){a.display.remove();if(a.marker!=null&&target instanceof Player p)a.marker.remove(p);}
        s.effects.clear();
        if(target instanceof Player)refreshPotions(s);
        else if(target.isValid()&&!target.isDead()){target.setAI(s.ai);target.setGravity(s.gravity);target.setSilent(s.silent);}
    }
    public static List<String> describe(LivingEntity target){
        State s=states.get(target.getUniqueId());if(s==null)return List.of();
        long now=System.currentTimeMillis();List<String> out=new ArrayList<>();
        for(Active a:s.effects.values())if(a.expires>now)out.add(a.effect.name+": "+String.format(Locale.US,"%.1fs",(a.expires-now)/1000.0));
        return out;
    }
    public static void shutdown(){
        if(task!=null){task.cancel();task=null;}
        for(State s:new ArrayList<>(states.values()))clear(s.target);
    }
}
