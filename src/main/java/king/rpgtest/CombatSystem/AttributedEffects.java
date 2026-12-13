package king.rpgtest.CombatSystem;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.LastDamagerTracker;
import king.rpgtest.CombatSystem.Mobs.ThreatManager;
import king.rpgtest.SkillSystem.ExecutionSession;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.entity.*;
import org.bukkit.potion.*;
import java.util.*;
public final class AttributedEffects implements Listener {
    private record Key(UUID target,EntityDamageEvent.DamageCause cause){}
    private record Effect(Player owner,ExecutionSession session,long expires){}
    private static final Map<Key,Effect> effects=new HashMap<>();
    public static void start(){
        Bukkit.getPluginManager().registerEvents(new AttributedEffects(),Main.getPlugin());
        Bukkit.getScheduler().runTaskTimer(Main.getPlugin(),()->effects.entrySet().removeIf(e->e.getValue().expires()<System.currentTimeMillis()||Bukkit.getEntity(e.getKey().target())==null),20,20);
    }
    private static void track(Player owner,LivingEntity target,EntityDamageEvent.DamageCause cause,int ticks){
        effects.put(new Key(target.getUniqueId(),cause),new Effect(owner,ExecutionSession.capture(owner),System.currentTimeMillis()+Math.max(0,ticks)*50L));
    }
    public static void burn(Player owner,LivingEntity target,int ticks){
        if(!DamageSystem.canHit(owner,target))return;
        target.setFireTicks(ticks);track(owner,target,EntityDamageEvent.DamageCause.FIRE_TICK,ticks);
    }
    public static void poison(Player owner,LivingEntity target,int ticks,int amplifier){
        if(!DamageSystem.canHit(owner,target))return;
        if(target.addPotionEffect(new PotionEffect(PotionEffectType.POISON,ticks,amplifier)))track(owner,target,EntityDamageEvent.DamageCause.POISON,ticks);
    }
    @EventHandler(priority=EventPriority.HIGH,ignoreCancelled=true)
    public void validate(EntityDamageEvent e){
        if(!(e.getEntity() instanceof LivingEntity target))return;
        Effect f=effects.get(new Key(target.getUniqueId(),e.getCause()));
        if(f!=null&&(!f.session().valid()||!DamageSystem.canHit(f.owner(),target)))e.setCancelled(true);
        if(e instanceof EntityDamageByEntityEvent hit){
            Entity source=hit.getDamager();
            if(source instanceof Projectile projectile&&projectile.getShooter() instanceof Entity shooter)source=shooter;
            if(source instanceof LivingEntity l){
                Player owner=king.rpgtest.Class.TrieuHoiSu.PetManager.ownerOf(l);
                if(owner!=null&&!DamageSystem.canHit(owner,target))e.setCancelled(true);
            }
        }
    }
    @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)
    public void credit(EntityDamageEvent e){
        if(!(e.getEntity() instanceof LivingEntity target)||e.getFinalDamage()<=0)return;
        Effect f=effects.get(new Key(target.getUniqueId(),e.getCause()));
        Player owner=f!=null?f.owner():null;
        if(owner==null&&e instanceof EntityDamageByEntityEvent hit){
            Entity source=hit.getDamager();
            if(source instanceof Projectile projectile&&projectile.getShooter() instanceof Entity shooter)source=shooter;
            if(source instanceof LivingEntity l)owner=king.rpgtest.Class.TrieuHoiSu.PetManager.ownerOf(l);
        }
        if(owner==null||!DamageSystem.canHit(owner,target))return;
        king.rpgtest.CombatSystem.Statistics.CombatStatistics.damage(owner,target,f==null?"Pet":e.getCause()==EntityDamageEvent.DamageCause.POISON?"Độc":"Thiêu đốt",Math.min(target.getHealth(),e.getFinalDamage()),false,false);
        LastDamagerTracker.setLastDamager(target,owner);
        if(f!=null)ThreatManager.damage(owner,target,e.getFinalDamage());
        king.rpgtest.effect.CombatHolograms.show(owner,target,f==null?"damage":e.getCause()==EntityDamageEvent.DamageCause.POISON?"poison":"fire",Math.min(target.getHealth(),e.getFinalDamage()),null);
    }
    @EventHandler public void death(EntityDeathEvent e){effects.keySet().removeIf(k->k.target().equals(e.getEntity().getUniqueId()));}
}
