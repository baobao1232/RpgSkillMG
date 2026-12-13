package king.rpgtest.CombatSystem.Mobs;

import io.lumine.mythic.bukkit.MythicBukkit;
import io.lumine.mythic.bukkit.events.MythicMobSpawnEvent;
import io.lumine.mythic.bukkit.BukkitAdapter;
import king.rpgtest.Main;
import king.rpgtest.CombatSystem.DamageEngine;
import king.rpgtest.PlayerData.*;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.world.EntitiesUnloadEvent;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.RayTraceResult;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import java.io.File;
import java.util.*;

public final class MobManager implements Listener {
    private static final Map<String,MobStats> defs=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    private static final Map<String,MobStats> byMythic=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    private static final Map<UUID,State> active=new HashMap<>();
    private static final String TAG="rpgtest_mob_label";
    private static BukkitTask ticker;
    private static final class State {
        final LivingEntity mob;
        MobStats stats;
        TextDisplay label;
        long showUntil,lastAttack;
        String lastText="";
        final boolean originalNameVisible;
        final net.kyori.adventure.text.Component originalName;
        State(LivingEntity mob,MobStats stats){this.mob=mob;this.stats=stats;this.originalNameVisible=mob.isCustomNameVisible();this.originalName=mob.customName();}
    }
    private static NamespacedKey key(){return new NamespacedKey(Main.getPlugin(),"rpg_mob_id");}
    private static File folder(){return new File(Main.getPlugin().getDataFolder(),"mobs");}
    public static void start(){
        reload();
        for(World w:Bukkit.getWorlds())for(TextDisplay d:w.getEntitiesByClass(TextDisplay.class))
            if(d.getScoreboardTags().contains(TAG))d.remove();
        Bukkit.getPluginManager().registerEvents(new MobManager(),Main.getPlugin());
        for(World w:Bukkit.getWorlds())for(LivingEntity e:w.getLivingEntities())restore(e);
        ticker=Bukkit.getScheduler().runTaskTimer(Main.getPlugin(),MobManager::tick,2L,2L);
    }
    public static void reload(){
        ThreatManager.reload();
        king.rpgtest.PartySystem.EncounterRewards.reload();
        File f=folder();f.mkdirs();
        if(!new File(f,"example_world_boss.yml").exists())Main.getPlugin().saveResource("mobs/example_world_boss.yml",false);
        File sample=new File(f,"forest_wolf.yml");
        if(!sample.exists())Main.getPlugin().saveResource("mobs/forest_wolf.yml",false);
        Map<String,MobStats> next=new TreeMap<>(String.CASE_INSENSITIVE_ORDER),types=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        File[] files=f.listFiles((dir,name)->name.endsWith(".yml"));
        if(files==null)return;
        Arrays.sort(files,Comparator.comparing(File::getName));
        for(File file:files)try{
            YamlConfiguration c=new YamlConfiguration();c.load(file);
            if(!c.getBoolean("enabled",true))continue;
            MobStats d=MobStats.parse(file.getName().substring(0,file.getName().length()-4),c);
            if(types.containsKey(d.mythic()))throw new IllegalArgumentException("Duplicate mythic-mob "+d.mythic());
            next.put(d.id(),d);types.put(d.mythic(),d);
        }catch(Exception ex){Main.getPlugin().getLogger().warning("Mob config "+file.getName()+": "+ex.getMessage());}
        defs.clear();defs.putAll(next);byMythic.clear();byMythic.putAll(types);WorldBossScheduler.reload(defs.values());
        // Existing mobs retain their spawn-time definition; reload applies to future spawns.
        Main.getPlugin().getLogger().info("Loaded "+defs.size()+" RPG mob definitions");
    }
    public static boolean hasAlive(String id){return active.values().stream().anyMatch(s->s.stats.id().equals(id)&&s.mob.isValid()&&!s.mob.isDead());}
    public static MobStats stats(LivingEntity mob){
        State s=active.get(mob.getUniqueId());
        return s==null?null:s.stats;
    }
    public static MobStats definition(String mythic){return byMythic.get(mythic);}
    public static MobStats rewardDefinition(LivingEntity mob){
        MobStats d=stats(mob);
        if(d!=null)return d;
        String id=mob.getPersistentDataContainer().get(key(),PersistentDataType.STRING);
        return id==null?null:defs.get(id);
    }
    private static void bind(LivingEntity mob,MobStats d,boolean fresh){
        if(mob instanceof Player||mob instanceof ArmorStand||king.rpgtest.CombatSystem.Dummy.TrainingDummy.isDummy(mob))return;
        if(active.containsKey(mob.getUniqueId()))return;
        var health=mob.getAttribute(Attribute.MAX_HEALTH);
        if(health!=null){
            double ratio=fresh?1:mob.getHealth()/Math.max(1,health.getValue());
            health.setBaseValue(d.hp());
            mob.setHealth(Math.min(health.getValue(),Math.max(.01,health.getValue()*ratio)));
        }
        var speed=mob.getAttribute(Attribute.MOVEMENT_SPEED);
        // Attribute value 0.25 is the reference for 100 SPD.
        if(speed!=null)speed.setBaseValue(.25*d.spd()/100.0);
        mob.getPersistentDataContainer().set(key(),PersistentDataType.STRING,d.id());
        State state=new State(mob,d);
        active.put(mob.getUniqueId(),state);
        hideOriginalName(state);
        MobBehavior.bind(mob,d.behavior());
        ThreatManager.bind(mob);
    }
    private static void restore(LivingEntity mob){
        if(mob.isDead())return;
        if(WorldBossScheduler.expired(mob)){mob.remove();return;}
        String id=mob.getPersistentDataContainer().get(key(),PersistentDataType.STRING);
        MobStats d=id==null?null:defs.get(id);
        if(d!=null)bind(mob,d,false);
    }
    @EventHandler(priority=EventPriority.MONITOR)
    public void spawn(MythicMobSpawnEvent e){
        if(!(e.getEntity() instanceof LivingEntity mob))return;
        MobStats d=byMythic.get(e.getMobType().getInternalName());
        if(d!=null)Bukkit.getScheduler().runTask(Main.getPlugin(),()->{if(mob.isValid()&&!mob.isDead())bind(mob,d,true);});
    }
    @EventHandler public void load(EntitiesLoadEvent e){for(Entity entity:e.getEntities())if(entity instanceof LivingEntity l)restore(l);}
    @EventHandler public void unload(EntitiesUnloadEvent e){for(Entity entity:e.getEntities())remove(entity.getUniqueId());}
    @EventHandler(priority=EventPriority.MONITOR)
    public void death(EntityDeathEvent e){WorldBossScheduler.death(e.getEntity());UUID id=e.getEntity().getUniqueId(); State s=active.get(id); if(s!=null)removeLabel(s); Bukkit.getScheduler().runTask(Main.getPlugin(),()->remove(id));}
    public static void touch(LivingEntity mob){
        State s=active.get(mob.getUniqueId());
        if(s!=null)s.showUntil=System.currentTimeMillis()+5000;
    }
    @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)
    public void hit(EntityDamageEvent e){if(e.getFinalDamage()>0&&e.getEntity() instanceof LivingEntity mob)touch(mob);}
    @EventHandler(priority=EventPriority.HIGH,ignoreCancelled=true)
    public void bossDamage(EntityDamageEvent e){
        if(e.getEntity() instanceof LivingEntity l){double damage=e.getDamage()*MobBehavior.incoming(l);e.setDamage(damage);}
    }
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void bossShield(EntityDamageEvent e){
        if(e.getEntity() instanceof LivingEntity l&&MobBehavior.absorb(l,e.getFinalDamage()))e.setCancelled(true);
    }
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void targetPolicy(EntityTargetLivingEntityEvent e){
        if(!(e.getEntity() instanceof Mob mob)||e.getTarget()==null)return;
        if(MobBehavior.passive(mob)||(MobBehavior.neutral(mob)&&!ThreatManager.engaged(mob)))e.setCancelled(true);
    }
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void protectReturning(EntityDamageEvent e){
        if(e.getEntity() instanceof LivingEntity l&&ThreatManager.returning(l))e.setCancelled(true);
    }
    @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true)
    public void threatHit(EntityDamageByEntityEvent e){
        // CUSTOM synthetic events are recorded after validation by DamageSystem.
        if(e.getCause()!=EntityDamageEvent.DamageCause.CUSTOM&&e.getEntity() instanceof LivingEntity l)
            { ThreatManager.damage(e.getDamager(),l,e.getFinalDamage()); king.rpgtest.PartySystem.EncounterRewards.damage(e.getDamager(),l,e.getFinalDamage()); }
    }
    @EventHandler(priority=EventPriority.HIGH,ignoreCancelled=true)
    public void melee(EntityDamageByEntityEvent e){
        if(!(e.getDamager() instanceof LivingEntity mob)||!(e.getEntity() instanceof Player victim))return;
        if(e.getCause()!=EntityDamageEvent.DamageCause.ENTITY_ATTACK)return;
        State s=active.get(mob.getUniqueId());
        if(s==null||!s.stats.overrideAttack())return;
        if(PlayerDataManager.getCharacterData(victim)==null)return;
        long now=System.currentTimeMillis();
        if(now-s.lastAttack<100000.0/s.stats.atkspd()){e.setCancelled(true);return;}
        s.lastAttack=now;
        var result=DamageEngine.calculate(s.stats.str(),(int)s.stats.dex(),0,victim,false,true);
        if(result.missed()){e.setCancelled(true);PlayerDataManager.showHologram(victim,"Né",0);return;}
        e.setDamage(result.damage()*MobBehavior.outgoing(mob));
    }
    public static double elementalBonus(CharacterData data,LivingEntity target){
        MobStats d=stats(target);
        if(d==null)return data.getTotalElementalDamageBonus();
        double total=0;
        for(String element:List.of("FIRE","ICE","POISON","WILTED"))
            total+=data.getElementValue(element)*2.0*(1-d.resist(element)/100.0);
        return total;
    }
    private static void hideOriginalName(State s){
        if(s.mob.isCustomNameVisible())s.mob.setCustomNameVisible(false);
        if(s.mob.customName()!=null)s.mob.customName(null);
    }
    private static void tick(){
        WorldBossScheduler.tick();
        for(State s:new ArrayList<>(active.values())){
            LivingEntity mob=s.mob;
            if(!mob.isValid()||mob.isDead()){remove(mob.getUniqueId());continue;}
            if(WorldBossScheduler.expired(mob)){mob.remove();remove(mob.getUniqueId());continue;}
            ThreatManager.tick(mob);
            MobBehavior.tick(mob);
            hideOriginalName(s);
            Location at=mob.getLocation().add(0,mob.getHeight()+s.stats.labelHeight(),0);
            if(s.label==null||!s.label.isValid()){
                s.label=at.getWorld().spawn(at,TextDisplay.class,d->{
                    d.addScoreboardTag(TAG);d.setPersistent(false);d.setGravity(false);
                    d.setBillboard(Display.Billboard.CENTER);d.setShadowed(true);d.setSeeThrough(false);
                    d.setDefaultBackground(false);d.setBackgroundColor(Color.fromARGB(0,0,0,0));
                    d.setViewRange(.75f);d.setTeleportDuration(2);d.setLineWidth(240);
                });s.lastText="";
            }
            if(!s.label.getWorld().equals(at.getWorld())){removeLabel(s);continue;}
            s.label.teleport(at);
            double hp=mob.getHealth(),max=mob.getMaxHealth();
            int bars=(int)Math.ceil(15*Math.min(1,Math.max(0,hp/Math.max(1,max))));
            String color=bars>9?"§a":bars>4?"§e":"§c";
            String text=s.stats.rank().color+s.stats.rank().label+"\n§7[Lv."+s.stats.level()+"] §f"+ChatColor.translateAlternateColorCodes('&',s.stats.name())
                    +"\n"+color+"▮".repeat(bars)+"§8"+"▮".repeat(15-bars);
            String phase=MobBehavior.label(mob);if(!phase.isBlank())text+="\n"+phase;
            String target=ThreatManager.targetName(mob);
            if(target!=null)text+="\n§c⚔ Target: "+target;
            if(!text.equals(s.lastText)){s.label.text(LegacyComponentSerializer.legacySection().deserialize(text));s.lastText=text;}
        }
    }
    private static void removeLabel(State s){if(s.label!=null)s.label.remove();s.label=null;}
    private static void restoreOriginalName(State s){
        if(!s.mob.isDead()){s.mob.customName(s.originalName);s.mob.setCustomNameVisible(s.originalNameVisible);}
    }
    private static void remove(UUID id){king.rpgtest.PartySystem.EncounterRewards.clear(id);ThreatManager.remove(id);MobBehavior.remove(id);State s=active.remove(id);if(s!=null){removeLabel(s);restoreOriginalName(s);}}
    public static void shutdown(){if(ticker!=null)ticker.cancel();ticker=null;for(State s:active.values()){removeLabel(s);restoreOriginalName(s);}active.clear();MobBehavior.shutdown();ThreatManager.shutdown();king.rpgtest.PartySystem.EncounterRewards.shutdown();}
    private static LivingEntity look(Player p){
        RayTraceResult ray=p.getWorld().rayTraceEntities(p.getEyeLocation(),p.getEyeLocation().getDirection(),12,.4,
                entity->entity instanceof LivingEntity l&&l!=p&&stats(l)!=null);
        return ray!=null&&ray.getHitEntity() instanceof LivingEntity l?l:null;
    }
    public static void command(Player p,String[] args){
        if(!p.hasPermission("rpgtest.rpg.admin")){p.sendMessage("§cKhông có quyền.");return;}
        String sub=args.length>1?args[1].toLowerCase(Locale.ROOT):"help";
        switch(sub){
            case "list" -> {p.sendMessage("§6RPG mobs: "+defs.size());for(MobStats d:defs.values())p.sendMessage("§e"+d.id()+" §7→ "+d.mythic()+" "+d.rank().label);}
            case "reload" -> {reload();p.sendMessage("§aĐã reload mobs; áp dụng cho quái spawn mới.");}
            case "spawn" -> {
                MobStats d=args.length>2?defs.get(args[2]):null;
                if(d==null){p.sendMessage("§c/rpg mob spawn <id>");return;}
                var type=MythicBukkit.inst().getMobManager().getMythicMob(d.mythic()).orElse(null);
                if(type==null){p.sendMessage("§cMythicMob chưa tồn tại: "+d.mythic());return;}
                var spawned=type.spawn(BukkitAdapter.adapt(p.getLocation().add(p.getLocation().getDirection().multiply(2))),1.0);
                p.sendMessage(spawned==null?"§cSpawn thất bại.":"§aĐã spawn "+d.id());
            }
            case "threat", "reset" -> ThreatManager.command(p,look(p),args);
            case "inspect" -> {
                LivingEntity mob=look(p);if(mob==null){p.sendMessage("§cHãy nhìn vào quái RPG.");return;}
                MobStats d=stats(mob);touch(mob);
                p.sendMessage("§6"+d.id()+" | "+d.rank()+" "+d.lootType()+" Lv."+d.level()+" | HP "+mob.getHealth()+"/"+mob.getMaxHealth());
                p.sendMessage("§7STR "+d.str()+" AP "+d.ap()+" DEF "+d.def()+" DEX "+d.dex()+" EVA "+d.eva()+" SPD "+d.spd()+" ATKSPD "+d.atkspd());
                p.sendMessage("§7Kháng: "+d.resistance());
            }
            case "edit" -> {
                MobStats d=args.length>2?defs.get(args[2]):null;
                if(d==null){LivingEntity mob=look(p);if(mob!=null)d=stats(mob);}
                if(d==null){p.sendMessage("§c/rpg mob edit <id>");return;}
                openEdit(p,d.id());
            }
            default -> p.sendMessage("§e/rpg mob <list|spawn|inspect|edit|reload|threat|reset>");
        }
    }
    private static final String[] FIELDS={"HP","STR","AP","DEF","DEX","EVA","SPD","ATKSPD"};
    private static final class Editor implements InventoryHolder{
        final String id;final Inventory inv;
        Editor(String id){this.id=id;inv=Bukkit.createInventory(this,27,"Mob RPG - "+id);}
        @Override public Inventory getInventory(){return inv;}
    }
    private static void openEdit(Player p,String id){
        MobStats d=defs.get(id);if(d==null)return;
        Editor h=new Editor(id);
        double[] values={d.hp(),d.str(),d.ap(),d.def(),d.dex(),d.eva(),d.spd(),d.atkspd()};
        for(int i=0;i<FIELDS.length;i++){
            ItemStack item=new ItemStack(Material.PAPER);ItemMeta meta=item.getItemMeta();
            meta.setDisplayName("§e"+FIELDS[i]+": "+values[i]);
            meta.setLore(List.of("§7Trái +1 | Phải -1","§7Shift: ±10","§aLưu ngay, áp dụng cho spawn mới"));
            item.setItemMeta(meta);h.inv.setItem(9+i,item);
        }
        p.openInventory(h.inv);
    }
    @EventHandler public void click(InventoryClickEvent e){
        if(!(e.getView().getTopInventory().getHolder() instanceof Editor h))return;
        e.setCancelled(true);
        if(!(e.getWhoClicked() instanceof Player p)||!p.hasPermission("rpgtest.rpg.admin"))return;
        int i=e.getRawSlot()-9;
        if(i<0||i>=FIELDS.length||!(e.isLeftClick()||e.isRightClick()))return;
        if(!defs.containsKey(h.id))return;
        File f=new File(folder(),h.id+".yml");
        try{
            YamlConfiguration c=new YamlConfiguration();c.load(f);
            String field="stats."+FIELDS[i];
            double[] values={defs.get(h.id).hp(),defs.get(h.id).str(),defs.get(h.id).ap(),defs.get(h.id).def(),defs.get(h.id).dex(),defs.get(h.id).eva(),defs.get(h.id).spd(),defs.get(h.id).atkspd()};
            double next=values[i]+(e.isLeftClick()?1:-1)*(e.isShiftClick()?10:1);
            c.set(field,Math.max(i==0||i==7?1:0,Math.min(i==0?1024:i>=6?1000:1000000,next)));
            MobStats.parse(h.id,c);c.save(f);reload();
            Bukkit.getScheduler().runTask(Main.getPlugin(),()->{if(p.isOnline())openEdit(p,h.id);});
        }catch(Exception ex){p.sendMessage("§cKhông lưu được: "+ex.getMessage());}
    }
    @EventHandler public void drag(InventoryDragEvent e){if(e.getView().getTopInventory().getHolder() instanceof Editor)e.setCancelled(true);}
}
