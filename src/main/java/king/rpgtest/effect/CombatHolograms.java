package king.rpgtest.effect;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import org.bukkit.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import java.io.File;
import java.util.*;

public final class CombatHolograms implements Listener {
    private static YamlConfiguration config=new YamlConfiguration(),prefs=new YamlConfiguration();
    private static File settingsFile;
    private static final Map<Key,Pending> pending=new HashMap<>();
    private static org.bukkit.scheduler.BukkitTask task;
    private static long tick;
    private record Key(UUID source,UUID target,String kind){}
    private static final class Pending {
        final Location at;final Set<UUID> viewers;final long deadline;
        double sum;int hits;
        Pending(Location at,Set<UUID> viewers,long deadline,double sum){this.at=at;this.viewers=viewers;this.deadline=deadline;this.sum=sum;hits=1;}
    }
    private static final String[] OPTIONS={"own","incoming","party","other","heal","skill","critical","reward","merge"};
    private static final String[] TITLES={"Sát thương bản thân","Sát thương nhận vào","Sát thương đồng đội","Sát thương người khác","Hồi máu / Mana","Tên kỹ năng","Chí mạng nổi bật","EXP / tiền thưởng","Gom nhiều hit"};
    public static void start(){
        reload();
        settingsFile=new File(Main.getPlugin().getDataFolder(),"combat/hologram-players.yml");
        prefs=YamlConfiguration.loadConfiguration(settingsFile);
        Bukkit.getPluginManager().registerEvents(new CombatHolograms(),Main.getPlugin());
        task=Bukkit.getScheduler().runTaskTimer(Main.getPlugin(),CombatHolograms::flush,1,1);
    }
    public static void reload(){
        File f=new File(Main.getPlugin().getDataFolder(),"combat/hologram.yml");
        if(!f.exists())Main.getPlugin().saveResource("combat/hologram.yml",false);
        try{YamlConfiguration next=new YamlConfiguration();next.load(f);config=next;}
        catch(Exception e){Main.getPlugin().getLogger().warning("Hologram config: "+e.getMessage());}
        NativeHologramManager.setMaxActive((int)n("performance.max-active-displays",2048,64,8192));
    }
    public static void shutdown(){
        if(task!=null)task.cancel();task=null;pending.clear();
    }
    private static double n(String path,double fallback,double min,double max){
        double v=config.getDouble(path,fallback);
        return Double.isFinite(v)?Math.max(min,Math.min(max,v)):fallback;
    }
    private static boolean option(Player p,String key){
        return prefs.getBoolean(p.getUniqueId()+"."+key,!Set.of("party","other","merge").contains(key));
    }
    private static Set<UUID> viewers(Player source,Entity target,String kind){
        Set<UUID> result=new HashSet<>();
        double range=n("performance.max-view-distance",32,4,128);
        Location at=target.getLocation();
        List<Player> party=source==null?Collections.emptyList():PartyManager.getPartyMembers(source);
        for(Player p:target.getWorld().getPlayers()){
            if(p.getLocation().distanceSquared(at)>range*range)continue;
            String opt;
            if(kind.equals("skill"))opt="skill";
            else if(kind.equals("heal")||kind.equals("mana")||kind.equals("mana-loss"))opt="heal";
            else if(kind.equals("exp")||kind.equals("money"))opt="reward";
            else if(source!=null&&p.equals(source))opt="own";
            else if(p.equals(target))opt="incoming";
            else if(source!=null&&party!=null&&party.contains(p))opt="party";
            else if(source==null)opt="other"; // Legacy API lacks source attribution.
            else opt="other";
            if(p.hasMetadata("NPC"))continue;
            boolean companion=king.rpgtest.NPCSystem.CompanionAI.isBot(source)||king.rpgtest.NPCSystem.CompanionAI.isBot(target);
            boolean ownerOrParty=companion&&((source!=null&&king.rpgtest.NPCSystem.CompanionAI.mayInvite(p,source))||(target instanceof Player bot&&king.rpgtest.NPCSystem.CompanionAI.mayInvite(p,bot))||(source!=null&&party.contains(p))||(target instanceof Player bot&&PartyManager.getPartyMembers(bot).contains(p)));
            if(option(p,opt)||ownerOrParty&&config.getBoolean("companions.show-to-party",true))result.add(p.getUniqueId());
        }
        return result;
    }
    private static String format(String kind,double amount,int hits,String label){
        String fallback=switch(kind){
            case "critical"->"&6✦ {amount}!";
            case "magic"->"&b-{amount}";
            case "fire"->"&c-{amount}";
            case "ice"->"&b-{amount}";
            case "poison"->"&a-{amount}";
            case "wilted"->"&5-{amount}";
            case "heal"->"&a+{amount} HP";
            case "mana"->"&b+{amount} MP";
            case "mana-loss"->"&b-{amount} MP";
            case "miss"->"&7MISS";
            case "block"->"&eBLOCK";
            case "immune"->"&fIMMUNE";
            case "absorb"->"&bABSORB {amount}";
            case "reflect"->"&c-{amount}";
            case "exp"->"&a+{amount} EXP";
            case "money"->"&6+{amount} $";
            case "skill"->"&6✦ {label} ✦";
            case "status"->"&e{label}";
            default->"&f-{amount}";
        };
        String value=java.math.BigDecimal.valueOf(amount).stripTrailingZeros().toPlainString();
        String text=config.getString(kind+".format",fallback).replace("{amount}",value).replace("{label}",label==null?"":label);
        return hits>1?text+"\n§7"+hits+" Hits":text;
    }
    private static void spawn(Location at,String kind,double amount,int hits,String label,Set<UUID> viewers){
        if(viewers.isEmpty()||!at.isWorldLoaded())return;
        int life=(int)n(kind+".duration",kind.equals("critical")?30:20,4,100);
        float scale=(float)n(kind+".scale",kind.equals("critical")?1.3:.8,.2,3);
        double rise=n(kind+".rise-height",kind.equals("skill")?.15:kind.equals("critical")?1.2:.8,0,4);
        float view=(float)(n("performance.max-view-distance",32,4,128)/64.0);
        NativeHologramManager.combat(UUID.randomUUID().toString(),at,format(kind,amount,hits,label),life,rise,scale,view,viewers);
    }
    public static void show(Player source,Entity target,String kind,double amount,String label){
        if(target==null||!Double.isFinite(amount)||!config.getBoolean("enabled",true)||!config.getBoolean(kind+".enabled",true))return;
        Set<UUID> viewers=viewers(source,target,kind);
        if(viewers.isEmpty())return;
        Location at=target.getLocation().add((Math.random()-.5)*.7,target.getHeight()+.25,(Math.random()-.5)*.7);
        if(kind.equals("skill"))at=target.getLocation().add(0,target.getHeight()+(king.rpgtest.NPCSystem.CompanionAI.isBot(target)?1.55:.75),0);
        else if(king.rpgtest.NPCSystem.CompanionAI.isBot(target))at.add(0,1.1,0);
        Set<UUID> plain=new HashSet<>(),merge=new HashSet<>(),noCrit=new HashSet<>();
        boolean damage=Set.of("damage","critical","magic","fire","ice","poison","wilted").contains(kind);
        for(UUID id:viewers){
            Player p=Bukkit.getPlayer(id);if(p==null)continue;
            if(kind.equals("critical")&&!option(p,"critical"))noCrit.add(id);
            else if(damage&&source!=null&&config.getBoolean("multi-hit.enabled",true)&&option(p,"merge"))merge.add(id);
            else plain.add(id);
        }
        spawn(at,kind,amount,1,label,plain);
        spawn(at,"damage",amount,1,label,noCrit);
        if(!merge.isEmpty()){
            Key key=new Key(source.getUniqueId(),target.getUniqueId(),kind);
            Pending prev=pending.get(key);
            if(prev!=null&&!prev.viewers.equals(merge)){spawn(prev.at,kind,prev.sum,prev.hits,null,prev.viewers);pending.remove(key);prev=null;}
            if(prev==null){
                if(pending.size()>=2048){spawn(at,kind,amount,1,label,merge);return;}
                pending.put(key,new Pending(at,Set.copyOf(merge),tick+(long)n("multi-hit.merge-window-ticks",5,1,20),amount));
            }else{prev.sum+=amount;prev.hits++;}
        }
    }
    private static void flush(){
        tick++;
        Iterator<Map.Entry<Key,Pending>> it=pending.entrySet().iterator();
        while(it.hasNext()){var e=it.next();Pending p=e.getValue();if(tick>=p.deadline){it.remove();spawn(p.at,e.getKey().kind(),p.sum,p.hits,null,p.viewers);}}
    }
    public static void legacy(Entity entity,String type,int amount){
        String kind=switch(type.toLowerCase(Locale.ROOT)){
            case "attack"->"damage";case "buff"->"heal";case "mp"->amount<0?"mana-loss":"mana";case "exp"->"exp";
            case "né","ne","miss"->"miss";case "phan","phandon"->"reflect";case "block"->"block";
            case "absorb"->"absorb";case "immune"->"immune";default->null;
        };
        if(kind!=null)show(entity instanceof Player p?p:null,entity,kind,Math.abs((double)amount),null);
    }
    private static final class Menu implements InventoryHolder {
        final Inventory inv=Bukkit.createInventory(this,27,"Combat Hologram");
        public Inventory getInventory(){return inv;}
    }
    public static void open(Player p){
        Menu m=new Menu();
        for(int i=0;i<OPTIONS.length;i++){
            boolean on=option(p,OPTIONS[i]);
            ItemStack item=new ItemStack(on?Material.LIME_DYE:Material.GRAY_DYE);
            ItemMeta meta=item.getItemMeta();meta.setDisplayName("§f"+TITLES[i]);meta.setLore(List.of(on?"§aBẬT":"§cTẮT","§7Bấm để thay đổi"));item.setItemMeta(meta);m.inv.setItem(9+i,item);
        }
        p.openInventory(m.inv);
    }
    @EventHandler public void click(InventoryClickEvent e){
        if(!(e.getView().getTopInventory().getHolder() instanceof Menu))return;
        e.setCancelled(true);
        if(!(e.getWhoClicked() instanceof Player p))return;
        int i=e.getRawSlot()-9;if(i<0||i>=OPTIONS.length||!e.isLeftClick())return;
        prefs.set(p.getUniqueId()+"."+OPTIONS[i],!option(p,OPTIONS[i]));
        try{prefs.save(settingsFile);}catch(Exception ex){p.sendMessage("§cKhông lưu được cài đặt.");}
        Bukkit.getScheduler().runTask(Main.getPlugin(),()->{if(p.isOnline()&&p.getOpenInventory().getTopInventory().getHolder() instanceof Menu)open(p);});
    }
    @EventHandler public void drag(InventoryDragEvent e){if(e.getView().getTopInventory().getHolder() instanceof Menu)e.setCancelled(true);}
}
