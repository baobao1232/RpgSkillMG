package king.rpgtest.CombatSystem.Mobs;

import king.rpgtest.Main;
import io.lumine.mythic.bukkit.MythicBukkit;
import io.lumine.mythic.bukkit.BukkitAdapter;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.*;
import org.bukkit.persistence.PersistentDataType;
import java.io.File;
import java.time.*;
import java.util.*;

public final class WorldBossScheduler {
    private WorldBossScheduler(){}
    public record Schedule(boolean enabled,ZoneId zone,List<LocalTime> times,List<String> locations,int warning,int lifetime){}
    private static final Map<String,Schedule> schedules=new HashMap<>();
    private static final Map<String,MobStats> definitions=new HashMap<>();
    private static final Set<String> warned=new HashSet<>();
    private static YamlConfiguration journal;
    private static File file;
    private static long lastTick;
    public static Schedule parse(ConfigurationSection c){
        if(!c.getBoolean("spawn.enabled",false))return new Schedule(false,ZoneId.of("Asia/Ho_Chi_Minh"),List.of(),List.of(),0,1800);
        List<LocalTime> times=c.getStringList("spawn.times").stream().map(LocalTime::parse).distinct().sorted().toList();
        List<String> locations=c.getStringList("spawn.locations");
        for(String raw:locations){String[] a=raw.split(",");if(a.length!=4)throw new IllegalArgumentException("Invalid spawn location "+raw);for(int i=1;i<4;i++)if(!Double.isFinite(Double.parseDouble(a[i].trim())))throw new IllegalArgumentException("Invalid coordinate");}
        if(times.isEmpty()||locations.isEmpty())throw new IllegalArgumentException("Missing spawn.times or spawn.locations");
        return new Schedule(true,ZoneId.of(c.getString("spawn.timezone","Asia/Ho_Chi_Minh")),times,List.copyOf(locations),Math.max(0,Math.min(3600,c.getInt("spawn.announce-before",300))),Math.max(60,Math.min(86400,c.getInt("spawn.lifetime",1800))));
    }
    public static void reload(Collection<MobStats> defs){
        if(journal==null){file=new File(Main.getPlugin().getDataFolder(),"world-boss-state.yml");journal=YamlConfiguration.loadConfiguration(file);}
        schedules.clear();definitions.clear();warned.clear();
        for(MobStats d:defs)if(d.schedule().enabled()&&d.lootType()==MobStats.LootType.WORLD_BOSS){schedules.put(d.id(),d.schedule());definitions.put(d.id(),d);}
    }
    private static boolean save(){try{
        File tmp=new File(file.getParentFile(),file.getName()+".tmp");journal.save(tmp);
        try{java.nio.file.Files.move(tmp.toPath(),file.toPath(),java.nio.file.StandardCopyOption.ATOMIC_MOVE,java.nio.file.StandardCopyOption.REPLACE_EXISTING);}catch(java.nio.file.AtomicMoveNotSupportedException e){java.nio.file.Files.move(tmp.toPath(),file.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);}
        return true;
    }catch(Exception e){Main.getPlugin().getLogger().warning("World boss state: "+e.getMessage());return false;}}
    private static NamespacedKey key(String name){return new NamespacedKey(Main.getPlugin(),name);}
    public static void tick(){
        long now=System.currentTimeMillis();if(journal==null||now-lastTick<1000)return;lastTick=now;
        for(var entry:schedules.entrySet()){
            String id=entry.getKey();Schedule s=entry.getValue();ZonedDateTime current=Instant.ofEpochMilli(now).atZone(s.zone());
            for(LocalTime time:s.times()){
                ZonedDateTime at=current.toLocalDate().atTime(time).atZone(s.zone());long delta=at.toInstant().toEpochMilli()-now;
                String token=at.toLocalDate()+"_"+time;
                if(delta>0&&delta<=s.warning()*1000L&&warned.add(id+token))Bukkit.broadcastMessage("§eWorld Boss "+definitions.get(id).name()+" xuất hiện sau "+((delta+999)/1000)+" giây.");
                if(delta>0||delta< -60000||token.equals(journal.getString(id+".last-slot")))continue;
                journal.set(id+".last-slot",token);
                // Reserve the slot before spawning: crash can skip a spawn, but cannot replay it.
                if(!save())continue;
                if(journal.getLong(id+".expires")>now||MobManager.hasAlive(id))continue;
                List<Location> locations=new ArrayList<>();
                for(String raw:s.locations()){String[] a=raw.split(",");World w=Bukkit.getWorld(a[0].trim());if(w!=null)locations.add(new Location(w,Double.parseDouble(a[1].trim()),Double.parseDouble(a[2].trim()),Double.parseDouble(a[3].trim())));}
                if(locations.isEmpty())continue;
                Location loc=locations.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(locations.size()));
                var type=MythicBukkit.inst().getMobManager().getMythicMob(definitions.get(id).mythic()).orElse(null);if(type==null)continue;
                long expires=now+s.lifetime()*1000L;
                journal.set(id+".expires",expires);if(!save())continue;
                loc.getChunk().load();
                var spawned=type.spawn(BukkitAdapter.adapt(loc),1.0);
                if(spawned==null){journal.set(id+".expires",0);save();continue;}
                var entity=spawned.getEntity().getBukkitEntity();
                entity.getPersistentDataContainer().set(key("scheduled_boss_until"),PersistentDataType.LONG,expires);
                entity.getPersistentDataContainer().set(key("scheduled_boss_id"),PersistentDataType.STRING,id);
                Bukkit.broadcastMessage("§6World Boss xuất hiện: "+definitions.get(id).name()+" §e"+loc.getWorld().getName()+" "+loc.getBlockX()+", "+loc.getBlockY()+", "+loc.getBlockZ());
            }
        }
        if(warned.size()>1024)warned.clear();
    }
    public static boolean expired(LivingEntity e){Long end=e.getPersistentDataContainer().get(key("scheduled_boss_until"),PersistentDataType.LONG);return end!=null&&end<=System.currentTimeMillis();}
    public static void death(LivingEntity e){
        String id=e.getPersistentDataContainer().get(key("scheduled_boss_id"),PersistentDataType.STRING);Long end=e.getPersistentDataContainer().get(key("scheduled_boss_until"),PersistentDataType.LONG);
        if(journal!=null&&id!=null&&end!=null&&journal.getLong(id+".expires")==end){journal.set(id+".expires",0);save();}
    }
}
