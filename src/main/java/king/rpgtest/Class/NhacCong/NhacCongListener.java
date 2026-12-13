package king.rpgtest.Class.NhacCong;

import king.rpgtest.Main;
import king.rpgtest.Hook.WorldGuardHook;
import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.PlayerData.*;
import king.rpgtest.SkillSystem.Cast.CastManager;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.scheduler.BukkitRunnable;
import java.util.*;

public class NhacCongListener implements Listener {
    public static Color nhaccong_color=Color.fromRGB(3,252,169);
    public static net.md_5.bungee.api.ChatColor nhaccong_color_chat=net.md_5.bungee.api.ChatColor.of("#03fca9");
    private final Map<UUID,Long> attacks=new HashMap<>();
    @EventHandler public void melee(EntityDamageByEntityEvent e){
        if(e.getCause()!=EntityDamageEvent.DamageCause.ENTITY_ATTACK||!(e.getDamager() instanceof Player p))return;
        CharacterData d=PlayerDataManager.getCharacterData(p);
        if(d!=null&&"NHACCONG".equalsIgnoreCase(d.getCLASS())&&ItemManager.isWeaponItem(p.getInventory().getItemInMainHand()))e.setCancelled(true);
    }
    @EventHandler public void attack(PlayerInteractEvent e){
        Player p=e.getPlayer();CharacterData d=PlayerDataManager.getCharacterData(p);
        if(d==null||!"NHACCONG".equalsIgnoreCase(d.getCLASS())||e.getHand()!=EquipmentSlot.HAND)return;
        if(!ItemManager.isWeaponItem(p.getInventory().getItemInMainHand()))return;
        if(e.getAction()==Action.LEFT_CLICK_AIR||e.getAction()==Action.LEFT_CLICK_BLOCK){e.setCancelled(true);return;}
        if(e.getAction()!=Action.RIGHT_CLICK_AIR)return;
        e.setCancelled(true);
        if(CastManager.isCasting(p.getName())||!ItemManager.checkAndWarn(p,p.getInventory().getItemInMainHand())||!WorldGuardHook.isPvPEnabled(p.getLocation()))return;
        double cooldown=PlayerDataManager.getAttackCooldown(p,3.0);
        long now=System.currentTimeMillis();
        if(now-attacks.getOrDefault(p.getUniqueId(),0L)<cooldown*1000)return;
        attacks.put(p.getUniqueId(),now);
        king.rpgtest.CombatSystem.AttackSwingGuard.record(p,now,cooldown);
        p.setCooldown(p.getInventory().getItemInMainHand().getType(),(int)(cooldown*20));
        p.swingMainHand();p.playSound(p.getLocation(),Sound.BLOCK_NOTE_BLOCK_HARP,1,1);
        Location origin=p.getEyeLocation();var direction=origin.getDirection().normalize();
        var session=king.rpgtest.SkillSystem.ExecutionSession.capture(p);
        new BukkitRunnable(){
            int ticks;
            public void run(){
                if(!session.valid()||ticks>=17){cancel();return;}
                Location at=origin.clone().add(direction.clone().multiply(++ticks*1.2));
                if(!at.getWorld().isChunkLoaded(at.getBlockX()>>4,at.getBlockZ()>>4)||at.getBlock().getType().isSolid()){cancel();return;}
                at.getWorld().spawnParticle(Particle.NOTE,at,1);
                for(Entity entity:at.getWorld().getNearbyEntities(at,.6,.6,.6)){
                    if(entity instanceof LivingEntity target&&DamageSystem.canHit(p,target)){
                        DamageSystem.dealDamage(p,target,0,false,false,1.0);cancel();return;
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(),0,1);
    }
    @EventHandler public void quit(PlayerQuitEvent e){attacks.remove(e.getPlayer().getUniqueId());}
}
