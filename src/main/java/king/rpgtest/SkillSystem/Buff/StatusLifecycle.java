package king.rpgtest.SkillSystem.Buff;

import king.rpgtest.Main;
import org.bukkit.Bukkit;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.world.EntitiesUnloadEvent;
import org.bukkit.event.inventory.*;
import java.util.*;

public final class StatusLifecycle implements Listener {
    public static void start(){
        Buff.start();StatusEffect.start();
        Bukkit.getPluginManager().registerEvents(new StatusLifecycle(),Main.getPlugin());
    }
    public static void clear(Player p){king.rpgtest.CombatSystem.Statistics.CombatStatistics.end(p);king.rpgtest.SkillSystem.ExecutionSession.invalidate(p);king.rpgtest.Class.TrieuHoiSu.PetManager.removeAllPets(p);king.rpgtest.SkillSystem.SkillManager.clearExecution(p);StatusEffect.clear(p);Buff.removeAllBuffs(p);}
    public static void shutdown(){for(Player p:Bukkit.getOnlinePlayers())king.rpgtest.SkillSystem.SkillManager.clearExecution(p);king.rpgtest.SkillSystem.SkillManager.clearExecutions();StatusEffect.shutdown();Buff.shutdown();}
    @EventHandler(priority=EventPriority.LOWEST)
    public void quit(PlayerQuitEvent e){clear(e.getPlayer());}
    @EventHandler(priority=EventPriority.LOWEST)
    public void death(EntityDeathEvent e){
        if(e.getEntity() instanceof Player p)clear(p);else StatusEffect.clear(e.getEntity());
    }
    @EventHandler public void unload(EntitiesUnloadEvent e){
        for(Entity entity:e.getEntities())if(entity instanceof LivingEntity living)StatusEffect.clear(living);
    }
    @EventHandler public void click(InventoryClickEvent e){
        if(e.getView().getTitle().equals("Buff của bạn"))e.setCancelled(true);
    }
    @EventHandler public void drag(InventoryDragEvent e){
        if(e.getView().getTitle().equals("Buff của bạn"))e.setCancelled(true);
    }
    public static void command(Player p,String[] args){
        if(!p.hasPermission("rpgtest.rpg.admin")){p.sendMessage("§cKhông có quyền.");return;}
        if(args.length<2){p.sendMessage("§e/rpg status <info [player]|clear [player]|inspect>");return;}
        if(args[1].equalsIgnoreCase("inspect")){
            var ray=p.getWorld().rayTraceEntities(p.getEyeLocation(),p.getEyeLocation().getDirection(),10,.5,e->e instanceof LivingEntity&&!e.equals(p)&&!(e instanceof ArmorStand));
            if(ray==null||!(ray.getHitEntity() instanceof LivingEntity living)){p.sendMessage("§cKhông thấy mục tiêu.");return;}
            p.sendMessage("§e"+living.getName()+" §7"+StatusEffect.describe(living));return;
        }
        Player target=args.length>2?Bukkit.getPlayerExact(args[2]):p;
        if(target==null){p.sendMessage("§cKhông tìm thấy người chơi.");return;}
        if(args[1].equalsIgnoreCase("clear")){
            // Only managed effects with known cleanup are safely removed.
            clear(target);p.sendMessage("§aĐã xóa hiệu ứng được quản lý.");return;
        }
        if(args[1].equalsIgnoreCase("info")){
            p.sendMessage("§6Hiệu ứng của "+target.getName());
            Buff.getActiveBuffForPlayer(target).forEach((name,b)->p.sendMessage("§e"+name+" §7"+String.format(Locale.US,"%.1fs",b.remainingMillis()/1000.0)+" | "+b.getStatType()+" "+b.getAmount()));
            return;
        }
        p.sendMessage("§e/rpg status <info [player]|clear [player]|inspect>");
    }
}
