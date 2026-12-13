package king.rpgtest.CombatSystem;

import king.rpgtest.Main;
import king.rpgtest.CombatSystem.Dummy.TrainingDummy;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerData.PlayerDataListener;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.*;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.*;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.Team;
import org.bukkit.persistence.PersistentDataType;
import java.io.File;
import java.util.*;

public final class CombatTag implements Listener {
    private enum Mode { PVE, PVP }
    private static final class State {
        long pve,pvp;
        String applied="";
        Team team;
    }
    private static final Map<UUID,State> states=new HashMap<>();
    private static YamlConfiguration cfg=new YamlConfiguration();
    private static BukkitTask task;
    private static Mode mode(State s){
        long now=System.currentTimeMillis();
        return s==null?null:s.pvp>now?Mode.PVP:s.pve>now?Mode.PVE:null;
    }
    public static void reload(){
        File f=new File(Main.getPlugin().getDataFolder(),"combat/combat-tag.yml");
        if(!f.exists())Main.getPlugin().saveResource("combat/combat-tag.yml",false);
        YamlConfiguration next=new YamlConfiguration();
        try{next.load(f);cfg=next;}catch(Exception e){Main.getPlugin().getLogger().warning("Combat tag config: "+e.getMessage());}
        for(Player p:Bukkit.getOnlinePlayers())refresh(p);
    }
    public static void start(){
        reload();
        Bukkit.getPluginManager().registerEvents(new CombatTag(),Main.getPlugin());
        task=Bukkit.getScheduler().runTaskTimer(Main.getPlugin(),()->{
            for(UUID id:new ArrayList<>(states.keySet())){
                Player p=Bukkit.getPlayer(id);
                if(p!=null)refresh(p);else states.remove(id);
            }
        },5L,5L);
    }
    private static boolean eligible(Player p){
        return p.isOnline()&&!p.isDead()&&p.getGameMode()!=GameMode.CREATIVE&&p.getGameMode()!=GameMode.SPECTATOR
                &&!PlayerDeathManager.isPlayerDead(p.getUniqueId())&&PlayerDataManager.getCharacterData(p)!=null;
    }
    private static void mark(Player p,Mode mode){
        if(!eligible(p))return;
        String path=mode.name().toLowerCase(Locale.ROOT);
        if(!cfg.getBoolean(path+".enabled",true))return;
        int seconds=Math.max(1,Math.min(3600,cfg.getInt(path+".duration",mode==Mode.PVP?30:10)));
        State s=states.computeIfAbsent(p.getUniqueId(),k->new State());
        long end=System.currentTimeMillis()+seconds*1000L;
        if(mode==Mode.PVP)s.pvp=Math.max(s.pvp,end);else s.pve=Math.max(s.pve,end);
        refresh(p);
    }
    private static Entity source(Entity e){
        if(e instanceof Projectile projectile&&projectile.getShooter() instanceof Entity shooter)return shooter;
        if(e instanceof Tameable tame&&tame.getOwner() instanceof Player p)return p;
        String owner=e.getPersistentDataContainer().get(new NamespacedKey(Main.getPlugin(),"shooter_uuid"),PersistentDataType.STRING);
        if(owner!=null)try{Player p=Bukkit.getPlayer(UUID.fromString(owner));if(p!=null)return p;}catch(IllegalArgumentException ignored){}
        return e;
    }
    public static void hit(Entity attacker,LivingEntity victim){
        if(attacker==null||victim==null||victim instanceof ArmorStand)return;
        if(cfg.getBoolean("training-dummy.ignore-combat-tag",true)&&(TrainingDummy.isDummy(victim)||(attacker instanceof LivingEntity l&&TrainingDummy.isDummy(l))))return;
        Entity from=source(attacker);
        if(from.equals(victim))return;
        if(from instanceof Player a&&victim instanceof Player b){
            if(!eligible(a)||!eligible(b)||SkillManager.isTargetInParty(a,b))return;
            mark(a,Mode.PVP);mark(b,Mode.PVP);
        }else if(from instanceof Player a&&victim instanceof LivingEntity){mark(a,Mode.PVE);}
        else if(victim instanceof Player b&&from instanceof LivingEntity){mark(b,Mode.PVE);}
    }
    // The existing scoreboard team owns the prefix and base suffix. Only append/remove our own icon.
    public static void refresh(Player p){
        State s=states.get(p.getUniqueId());if(s==null)return;
        Mode mode=eligible(p)?mode(s):null;
        Team team=Bukkit.getScoreboardManager().getMainScoreboard().getTeam(p.getName());
        if(s.team!=null&&s.team!=team)strip(s);
        if(team==null&&mode!=null){PlayerDataListener.setNametag(p);team=Bukkit.getScoreboardManager().getMainScoreboard().getTeam(p.getName());}
        if(team!=null){
            String current=team.getSuffix();
            String base=!s.applied.isEmpty()&&current.endsWith(s.applied)?current.substring(0,current.length()-s.applied.length()):current;
            String icon=mode==null?"":ChatColor.translateAlternateColorCodes('&',cfg.getString(mode.name().toLowerCase(Locale.ROOT)+".icon",mode==Mode.PVP?"&c⚔":"&6⚔"));
            String extra=icon.isEmpty()?"":" "+icon;
            if(!current.equals(base+extra))team.setSuffix(base+extra);
            s.team=team;s.applied=extra;
        }
        if(mode==null)states.remove(p.getUniqueId());
    }
    private static void strip(State s){
        if(s.team!=null&&!s.applied.isEmpty())try{
            String old=s.team.getSuffix();
            if(old.endsWith(s.applied))s.team.setSuffix(old.substring(0,old.length()-s.applied.length()));
        }catch(IllegalStateException ignored){}
        s.team=null;s.applied="";
    }
    public static void clear(Player p){State s=states.remove(p.getUniqueId());if(s!=null)strip(s);}
    public static void shutdown(){
        if(task!=null){task.cancel();task=null;}
        for(State s:states.values())strip(s);states.clear();
    }
    public static boolean restricted(Player p,String action){
        Mode mode=mode(states.get(p.getUniqueId()));
        if(mode==null)return false;
        boolean fallback=!action.equals("equipment-change");
        if(action.equals("teleport")&&mode==Mode.PVE)fallback=false;
        boolean global=cfg.getBoolean("restrictions."+action,fallback);
        return cfg.getBoolean(mode.name().toLowerCase(Locale.ROOT)+".restrictions."+action,global);
    }
    public static boolean deny(Player p,String action){
        if(!restricted(p,action))return false;
        p.sendMessage("§cKhông thể thực hiện thao tác này khi đang chiến đấu.");return true;
    }
    @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)
    public void damage(EntityDamageByEntityEvent e){
        if(e.getFinalDamage()>0&&e.getEntity() instanceof LivingEntity target)hit(e.getDamager(),target);
    }
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void teleport(PlayerTeleportEvent e){
        // Permit skill movement (PLUGIN cause), respawn/death, and explicitly configured causes.
        if(PlayerDeathManager.isPlayerDead(e.getPlayer().getUniqueId()))return;
        if(!cfg.getStringList("teleport-block-causes").contains(e.getCause().name()))return;
        if(deny(e.getPlayer(),"teleport"))e.setCancelled(true);
    }
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void commands(PlayerCommandPreprocessEvent e){
        String cmd=e.getMessage().split("\\s+",2)[0].substring(1).toLowerCase(Locale.ROOT);
        if(cmd.contains(":"))cmd=cmd.substring(cmd.lastIndexOf(':')+1);
        String action=null;
        if(cfg.getStringList("teleport-commands").contains(cmd))action="teleport";
        else if(cfg.getStringList("trade-commands").contains(cmd))action="trade";
        if(action!=null&&deny(e.getPlayer(),action))e.setCancelled(true);
    }
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void equipment(InventoryClickEvent e){
        if(!(e.getWhoClicked() instanceof Player p)||!restricted(p,"equipment-change"))return;
        // Armor, off-hand, number-key weapon swaps, and shift equip.
        if(e.getSlotType()==InventoryType.SlotType.ARMOR||e.getClickedInventory()==p.getInventory()&&e.getSlot()==40
                ||e.getClick()==ClickType.SWAP_OFFHAND||e.getClick()==ClickType.NUMBER_KEY&&e.getHotbarButton()<=2
                ||e.getClickedInventory()==p.getInventory()&&e.getSlot()>=0&&e.getSlot()<=2||e.isShiftClick()){
            e.setCancelled(true);deny(p,"equipment-change");
        }
    }
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void drag(InventoryDragEvent e){
        if(!(e.getWhoClicked() instanceof Player p)||!restricted(p,"equipment-change"))return;
        for(int raw:e.getRawSlots())if(e.getView().getInventory(raw)==p.getInventory()){
            int slot=e.getView().convertSlot(raw);
            if(slot<=2||slot>=36){e.setCancelled(true);deny(p,"equipment-change");return;}
        }
    }
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void swap(PlayerSwapHandItemsEvent e){if(deny(e.getPlayer(),"equipment-change"))e.setCancelled(true);}
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void mount(org.bukkit.event.vehicle.VehicleEnterEvent e){if(e.getEntered() instanceof Player p&&e.getVehicle() instanceof AbstractHorse&&deny(p,"summon-horse"))e.setCancelled(true);}
    @EventHandler public void quit(PlayerQuitEvent e){clear(e.getPlayer());}
    @EventHandler public void death(PlayerDeathEvent e){clear(e.getEntity());}
    public static void command(Player p,String[] args){
        if(!p.hasPermission("rpgtest.rpg.admin")){p.sendMessage("§cKhông có quyền.");return;}
        Player target=args.length>2?Bukkit.getPlayerExact(args[2]):p;
        if(target==null){p.sendMessage("§cKhông tìm thấy người chơi.");return;}
        if(args[1].equalsIgnoreCase("clear")){clear(target);p.sendMessage("§aĐã xóa Combat Tag.");return;}
        State s=states.get(target.getUniqueId());Mode mode=mode(s);
        long remaining=mode==null?0:((mode==Mode.PVP?s.pvp:s.pve)-System.currentTimeMillis()+999)/1000;
        p.sendMessage("§e"+target.getName()+": "+(mode==null?"IDLE":mode.name()+" "+remaining+"s"));
    }
}
