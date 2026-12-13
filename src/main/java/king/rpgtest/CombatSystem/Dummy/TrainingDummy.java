package king.rpgtest.CombatSystem.Dummy;

import king.rpgtest.Main;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.EntitiesUnloadEvent;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import java.io.File;
import java.util.*;

public final class TrainingDummy implements Listener {
    private static final String TAG = "rpg_training_dummy", DISPLAY_TAG = "rpg_training_dummy_display";
    private static final Map<String, Definition> DEFINITIONS = new LinkedHashMap<>();
    private static final Map<UUID, Session> ACTIVE = new HashMap<>();
    private static final Map<String, Session> LOADED = new HashMap<>();
    private static BukkitTask task;
    private static YamlConfiguration config;
    private static final class Definition {
        String id, world, name = "Training Dummy";
        double x,y,z, yaw, hp=0, def=0, eva=0, height=2.65;
        Material helmet=Material.CARVED_PUMPKIN, chest=Material.LEATHER_CHESTPLATE;
        Location location() {
            World w=Bukkit.getWorld(world);
            return w==null?null:new Location(w,x,y,z,(float)yaw,0);
        }
    }
    private static final class Stats {
        long start,last;
        double total,peak,latest;
        int hits,skills,misses,crits;
        final Map<String,Double> breakdown=new LinkedHashMap<>();
        double duration(){return start==0?0:Math.max(1,(last-start)/1000.0);}
        double dps(){return start==0?0:total/duration();}
    }
    private static final class Session {
        final Definition def;
        final Zombie target;
        final TextDisplay display;
        final Map<UUID,Stats> players=new HashMap<>();
        final Map<UUID,Deque<String>> history=new HashMap<>();
        Stats shown=new Stats();
        String attacker="-";
        double health;
        long respawnAt;
        String lastText="";
        Session(Definition def,Zombie target,TextDisplay display){this.def=def;this.target=target;this.display=display;health=def.hp;}
    }
    private static File file(){return new File(Main.getPlugin().getDataFolder(),"combat/dummy.yml");}
    public static void start(){
        if(task!=null)return;
        if(!file().exists())Main.getPlugin().saveResource("combat/dummy.yml",false);
        config=new YamlConfiguration();
        try{config.load(file());}catch(Exception e){Main.getPlugin().getLogger().warning("Dummy config invalid: "+e.getMessage());return;}
        ConfigurationSection section=config.getConfigurationSection("dummies");
        if(section!=null)for(String id:section.getKeys(false)){
            ConfigurationSection c=section.getConfigurationSection(id);if(c==null)continue;
            Definition d=new Definition();d.id=id;d.world=c.getString("world","");
            d.x=c.getDouble("x");d.y=c.getDouble("y");d.z=c.getDouble("z");d.yaw=c.getDouble("yaw");
            d.name=c.getString("name","Training Dummy");d.hp=safe(c.getDouble("hp"),0,1e9,0);
            d.def=safe(c.getDouble("def"),0,1e9,0);d.eva=safe(c.getDouble("eva"),0,1e9,0);
            d.height=safe(c.getDouble("height",2.65),.5,10,2.65);
            Material h=Material.matchMaterial(c.getString("helmet","CARVED_PUMPKIN"));if(h!=null&&h.isItem())d.helmet=h;
            Material chest=Material.matchMaterial(c.getString("chest","LEATHER_CHESTPLATE"));if(chest!=null&&chest.isItem())d.chest=chest;
            if(Double.isFinite(d.x)&&Double.isFinite(d.y)&&Double.isFinite(d.z))DEFINITIONS.put(id,d);
        }
        for(World w:Bukkit.getWorlds())for(Entity e:w.getEntities())if(e.getScoreboardTags().contains(TAG)||e.getScoreboardTags().contains(DISPLAY_TAG))e.remove();
        Bukkit.getPluginManager().registerEvents(new TrainingDummy(),Main.getPlugin());
        for(Definition d:DEFINITIONS.values())load(d);
        task=Bukkit.getScheduler().runTaskTimer(Main.getPlugin(),TrainingDummy::tick,5L,5L);
    }
    private static double safe(double v,double min,double max,double fallback){return Double.isFinite(v)?Math.max(min,Math.min(max,v)):fallback;}
    private static boolean save(){
        config.set("dummies",null);
        for(Definition d:DEFINITIONS.values()){
            String k="dummies."+d.id+".";
            config.set(k+"world",d.world);config.set(k+"x",d.x);config.set(k+"y",d.y);config.set(k+"z",d.z);config.set(k+"yaw",d.yaw);
            config.set(k+"name",d.name);config.set(k+"hp",d.hp);config.set(k+"def",d.def);config.set(k+"eva",d.eva);
            config.set(k+"height",d.height);config.set(k+"helmet",d.helmet.name());config.set(k+"chest",d.chest.name());
        }
        try{
            java.nio.file.Path dest=file().toPath(), temp=java.nio.file.Files.createTempFile(dest.getParent(),"dummy",".tmp");
            try{java.nio.file.Files.writeString(temp,config.saveToString(),java.nio.charset.StandardCharsets.UTF_8);
                try{java.nio.file.Files.move(temp,dest,java.nio.file.StandardCopyOption.REPLACE_EXISTING,java.nio.file.StandardCopyOption.ATOMIC_MOVE);}
                catch(java.nio.file.AtomicMoveNotSupportedException e){java.nio.file.Files.move(temp,dest,java.nio.file.StandardCopyOption.REPLACE_EXISTING);}
            }finally{java.nio.file.Files.deleteIfExists(temp);}
            return true;
        }catch(Exception e){Main.getPlugin().getLogger().warning("Dummy save failed: "+e.getMessage());return false;}
    }
    private static void load(Definition d){
        if(LOADED.containsKey(d.id))return;
        Location at=d.location();if(at==null||!at.getWorld().isChunkLoaded(at.getBlockX()>>4,at.getBlockZ()>>4))return;
        Zombie z=at.getWorld().spawn(at,Zombie.class,m->{
            m.addScoreboardTag(TAG);m.setPersistent(false);m.setRemoveWhenFarAway(false);
            m.setAI(false);m.setSilent(true);m.setGravity(false);m.setBaby(false);
            m.setCanPickupItems(false);m.setCollidable(false);m.setShouldBurnInDay(false);
            m.setCustomNameVisible(false);m.setConversionTime(-1);
            if(m.getEquipment()!=null){m.getEquipment().clear();m.getEquipment().setHelmet(new ItemStack(d.helmet));m.getEquipment().setChestplate(new ItemStack(d.chest));}
        });
        try{
            TextDisplay display=at.getWorld().spawn(at.clone().add(0,d.height,0),TextDisplay.class,e->{
                e.addScoreboardTag(DISPLAY_TAG);e.setPersistent(false);e.setGravity(false);
                e.setBillboard(Display.Billboard.CENTER);e.setShadowed(true);e.setSeeThrough(false);
                e.setDefaultBackground(false);e.setBackgroundColor(Color.fromARGB(100,0,0,0));e.setLineWidth(300);e.setViewRange(1);
            });
            Session s=new Session(d,z,display);ACTIVE.put(z.getUniqueId(),s);LOADED.put(d.id,s);render(s);
        }catch(RuntimeException ex){z.remove();Main.getPlugin().getLogger().warning("Dummy spawn: "+ex.getMessage());}
    }
    public static boolean isDummy(Entity e){return e!=null&&ACTIVE.containsKey(e.getUniqueId());}
    public static double defense(Entity e){Session s=ACTIVE.get(e.getUniqueId());return s==null?0:s.def.def;}
    public static double evasion(Entity e){Session s=ACTIVE.get(e.getUniqueId());return s==null?0:s.def.eva;}
    public static boolean record(Player p,LivingEntity target,double damage,boolean skill,boolean crit,boolean miss){
        Session s=ACTIVE.get(target.getUniqueId());if(s==null)return false;
        if(!Double.isFinite(damage)||damage<0||s.respawnAt!=0)return true;
        long now=System.currentTimeMillis();
        Stats a=s.players.get(p.getUniqueId());
        long idle=Math.max(1000,config.getLong("session-idle-seconds",10)*1000L);
        if(a==null||now-a.last>=idle){
            if(a!=null){
                Deque<String> h=s.history.computeIfAbsent(p.getUniqueId(),k->new ArrayDeque<>());
                h.addFirst(summary(a));while(h.size()>10)h.removeLast();
            }
            a=new Stats();a.start=now;s.players.put(p.getUniqueId(),a);
        }
        a.last=now;s.shown=a;s.attacker=p.getName();
        if(miss)a.misses++;
        else{
            a.hits++;if(skill)a.skills++;if(crit)a.crits++;
            a.total+=damage;a.latest=damage;a.peak=Math.max(a.peak,damage);
            a.breakdown.merge(skill?"Kỹ năng (gộp)":"Đánh thường",damage,Double::sum);
            if(damage>0)target.playHurtAnimation(1);
            if(s.def.hp>0){s.health=Math.max(0,s.health-damage);if(s.health==0)s.respawnAt=now+Math.max(1,config.getLong("respawn-seconds",3))*1000;}
        }
        render(s);return true;
    }
    private static String fmt(double n){return String.format(Locale.US,"%,.1f",n);}
    private static String summary(Stats a){return "Damage "+fmt(a.total)+" | DPS "+fmt(a.dps())+" | Hit "+a.hits+" | Crit "+fmt(a.hits==0?0:100.0*a.crits/a.hits)+"%";}
    private static void render(Session s){
        Stats a=s.shown;
        String text="§6§l"+s.def.name+"\n§aHP: "+(s.def.hp==0?"∞":fmt(s.health)+"/"+fmt(s.def.hp))
            +" §8| §7DEF: "+fmt(s.def.def)+" | EVA: "+fmt(s.def.eva)
            +"\n§fDamage: §e"+fmt(a.total)+" §8| §fDPS: §b"+fmt(a.dps())
            +"\n§fĐòn cuối: §e"+fmt(a.latest)+" §8| §fMax: §c"+fmt(a.peak)
            +"\n§fHit: §a"+a.hits+" §8| §fMiss: §7"+a.misses+" §8| §fCrit: §e"+fmt(a.hits==0?0:100.0*a.crits/a.hits)+"%"
            +"\n§7"+s.attacker+(s.respawnAt!=0?" §c(Đang hồi phục)":"");
        for(String effect:king.rpgtest.SkillSystem.Buff.StatusEffect.describe(s.target))text+="\n§d"+effect;
        if(!text.equals(s.lastText)){s.display.text(LegacyComponentSerializer.legacySection().deserialize(text));s.lastText=text;}
    }
    private static void tick(){
        long now=System.currentTimeMillis();
        for(Session s:new ArrayList<>(ACTIVE.values())){
            Location anchor=s.def.location();
            if(anchor==null||!s.target.isValid()||s.target.isDead()||!s.display.isValid()){unload(s);continue;}
            if(!s.target.getWorld().equals(anchor.getWorld())||s.target.getLocation().distanceSquared(anchor)>.0004)s.target.teleport(anchor);
            s.target.setVelocity(new Vector());
            Location above=anchor.clone().add(0,s.def.height,0);
            if(!s.display.getWorld().equals(above.getWorld())||s.display.getLocation().distanceSquared(above)>.0004)s.display.teleport(above);
            if(s.respawnAt!=0&&now>=s.respawnAt){s.health=s.def.hp;s.respawnAt=0;}
            render(s);
        }
    }
    private static void unload(Session s){king.rpgtest.SkillSystem.Buff.StatusEffect.clear(s.target);ACTIVE.remove(s.target.getUniqueId());LOADED.remove(s.def.id);s.target.remove();s.display.remove();}
    private static Session nearest(Player p){
        Session best=null;double dist=100;
        for(Session s:ACTIVE.values()){Location l=s.def.location();if(l==null||!l.getWorld().equals(p.getWorld()))continue;double n=l.distanceSquared(p.getLocation());if(n<=dist){dist=n;best=s;}}
        return best;
    }
    private static void spawn(Player p){
        long limit=config.getLong("max-dummies",-1);
        if(limit>=0&&DEFINITIONS.size()>=limit){p.sendMessage("§cĐã đạt giới hạn cấu hình.");return;}
        Location at=p.getLocation();double yaw=Math.toRadians(at.getYaw());at.add(-Math.sin(yaw)*2,0,Math.cos(yaw)*2);at.setPitch(0);
        if(!at.getBlock().isPassable()||!at.clone().add(0,1,0).getBlock().isPassable()){p.sendMessage("§cKhông đủ chỗ.");return;}
        Definition d=new Definition();d.id=UUID.randomUUID().toString();d.world=at.getWorld().getName();d.x=at.getX();d.y=at.getY();d.z=at.getZ();d.yaw=at.getYaw();
        DEFINITIONS.put(d.id,d);if(!save()){DEFINITIONS.remove(d.id);p.sendMessage("§cKhông lưu được dummy.");return;}load(d);p.sendMessage("§aĐã lưu dummy.");
    }
    private static void reset(Session s){s.players.clear();s.history.clear();s.shown=new Stats();s.attacker="-";s.health=s.def.hp;s.respawnAt=0;render(s);}
    private static final class Edit implements InventoryHolder{
        final String id;final Inventory inv;
        Edit(String id){this.id=id;inv=Bukkit.createInventory(this,27,"Training Dummy Editor");}
        public Inventory getInventory(){return inv;}
    }
    private static void button(Inventory inv,int slot,Material mat,String title,String... lore){
        ItemStack item=new ItemStack(mat);ItemMeta meta=item.getItemMeta();meta.setDisplayName(title);meta.setLore(Arrays.asList(lore));item.setItemMeta(meta);inv.setItem(slot,item);
    }
    private static void edit(Player p,Session s){
        Edit e=new Edit(s.def.id);Definition d=s.def;
        button(e.inv,10,Material.GOLDEN_APPLE,"§aHP: "+fmt(d.hp),"§7Left +100 | Right -100","§7Shift: 1000 | 0 = bất tử");
        button(e.inv,12,Material.IRON_CHESTPLATE,"§bDEF: "+fmt(d.def),"§7Left +1 | Right -1","§7Shift: 10");
        button(e.inv,14,Material.FEATHER,"§eEVA: "+fmt(d.eva),"§7Left +10 | Right -10","§7Shift: 100");
        button(e.inv,16,Material.NAME_TAG,"§fTextDisplay: "+fmt(d.height),"§7Left +0.1 | Right -0.1");
        button(e.inv,22,Material.BARRIER,"§cReset thống kê");
        p.openInventory(e.inv);
    }
    @EventHandler public void editClick(InventoryClickEvent e){
        if(!(e.getView().getTopInventory().getHolder() instanceof Edit editor))return;e.setCancelled(true);
        if(!(e.getWhoClicked() instanceof Player p)||!p.hasPermission("rpgtest.rpg.admin"))return;
        if(e.getRawSlot()<0||e.getRawSlot()>=27)return;
        Session s=LOADED.get(editor.id);if(s==null){p.closeInventory();return;}
        double sign=e.isRightClick()?-1:1,mult=e.isShiftClick()?10:1;Definition d=s.def;
        switch(e.getRawSlot()){
            case 10 -> {d.hp=safe(d.hp+sign*100*mult,0,1e9,0);s.health=d.hp;s.respawnAt=0;}
            case 12 -> d.def=safe(d.def+sign*mult,0,1e9,0);
            case 14 -> d.eva=safe(d.eva+sign*10*mult,0,1e9,0);
            case 16 -> d.height=safe(d.height+sign*.1,.5,10,2.65);
            case 22 -> reset(s);
            default -> {return;}
        }
        if(!save())p.sendMessage("§cKhông lưu được thay đổi.");render(s);Bukkit.getScheduler().runTask(Main.getPlugin(),()->{if(p.isOnline()&&LOADED.get(editor.id)==s&&p.getOpenInventory().getTopInventory().getHolder()==editor)edit(p,s);});
    }
    @EventHandler public void drag(InventoryDragEvent e){if(e.getView().getTopInventory().getHolder() instanceof Edit)e.setCancelled(true);}
    public static void command(Player p,String[] args){
        if(!p.hasPermission("rpgtest.rpg.admin")){p.sendMessage("§cKhông có quyền.");return;}
        if(task==null){p.sendMessage("§cDummy chưa khởi tạo; kiểm tra config.");return;}
        String sub=args.length<2?"help":args[1].toLowerCase(Locale.ROOT);
        if(sub.equals("spawn")){spawn(p);return;}
        if(sub.equals("removeall")){var old=new LinkedHashMap<>(DEFINITIONS);DEFINITIONS.clear();if(!save()){DEFINITIONS.putAll(old);p.sendMessage("§cKhông lưu được.");return;}for(Session s:new ArrayList<>(ACTIVE.values()))unload(s);p.sendMessage("§aĐã xóa toàn bộ.");return;}
        if(!Set.of("edit","reset","remove","report").contains(sub)){p.sendMessage("§e/rpg dummy <spawn|edit|reset|report|remove|removeall>");return;}
        Session s=nearest(p);if(s==null){p.sendMessage("§cKhông có dummy trong 10 block.");return;}
        switch(sub){
            case "edit" -> edit(p,s);
            case "reset" -> {reset(s);p.sendMessage("§aĐã reset.");}
            case "remove" -> {DEFINITIONS.remove(s.def.id);if(save()){unload(s);p.sendMessage("§aĐã xóa.");}else{DEFINITIONS.put(s.def.id,s.def);p.sendMessage("§cKhông lưu được.");}}
            case "report" -> {Player target=args.length>2?Bukkit.getPlayerExact(args[2]):p;if(target==null){p.sendMessage("§cKhông có player.");return;}Stats a=s.players.get(target.getUniqueId());if(a==null){p.sendMessage("§7Chưa có thống kê.");return;}p.sendMessage("§6"+target.getName()+" §f"+summary(a));a.breakdown.forEach((k,v)->p.sendMessage("§7"+k+": §e"+fmt(v)));for(String h:s.history.getOrDefault(target.getUniqueId(),new ArrayDeque<>()))p.sendMessage("§8Lượt trước: "+h);}
        }
    }
    @EventHandler(priority=EventPriority.HIGHEST) public void protect(EntityDamageEvent e){if(isDummy(e.getEntity()))e.setCancelled(true);}
    @EventHandler(priority=EventPriority.LOWEST) public void noLoot(EntityDeathEvent e){if(isDummy(e.getEntity())){e.getDrops().clear();e.setDroppedExp(0);Session s=ACTIVE.get(e.getEntity().getUniqueId());unload(s);Bukkit.getScheduler().runTaskLater(Main.getPlugin(),()->{if(DEFINITIONS.containsKey(s.def.id))load(s.def);},20L);}}
    @EventHandler public void chunkLoad(ChunkLoadEvent e){int x=e.getChunk().getX(),z=e.getChunk().getZ();String world=e.getWorld().getName();Bukkit.getScheduler().runTask(Main.getPlugin(),()->{for(Definition d:DEFINITIONS.values())if(d.world.equals(world)&&((int)Math.floor(d.x)>>4)==x&&((int)Math.floor(d.z)>>4)==z)load(d);});}
    @EventHandler public void chunkUnload(EntitiesUnloadEvent e){for(Entity entity:e.getEntities()){Session s=ACTIVE.get(entity.getUniqueId());if(s!=null)unload(s);}}
    public static void shutdown(){if(task!=null){task.cancel();task=null;}for(Session s:new ArrayList<>(ACTIVE.values()))unload(s);DEFINITIONS.clear();}
}
