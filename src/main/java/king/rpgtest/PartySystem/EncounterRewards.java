package king.rpgtest.PartySystem;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.*;
import king.rpgtest.CombatSystem.Mobs.*;
import king.rpgtest.Class.TrieuHoiSu.PetManager;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.File;
import java.util.*;

/** Damage belongs to the party instance at the time of participation, not the current leader. */
public final class EncounterRewards {
    private EncounterRewards(){}
    private record Actor(UUID account,int character){}
    private record Group(UUID id,boolean party){}
    private static final class Entry { final Group group; double damage; long last; Entry(Group g){group=g;} }
    private static final class Encounter { final Map<Actor,Entry> entries=new HashMap<>(); }
    public record Result(Set<UUID> owners,List<Player> recipients,boolean boss,Player representative){}
    private static final Map<UUID,Encounter> fights=new HashMap<>();
    private static final Map<UUID,Result> results=new HashMap<>();
    private static YamlConfiguration cfg=new YamlConfiguration();
    private static NamespacedKey key(String s){return new NamespacedKey(Main.getPlugin(),s);}
    public static void reload(){File f=new File(Main.getPlugin().getDataFolder(),"party/rewards.yml");if(!f.exists())Main.getPlugin().saveResource("party/rewards.yml",false);cfg=YamlConfiguration.loadConfiguration(f);}
    public static int maxMembers(){return Math.max(2,Math.min(20,cfg.getInt("party.max-members",5)));}
    private static Actor actor(Player p){if(p==null||p.hasMetadata("NPC"))return null;PlayerData a=PlayerDataManager.getPlayerDataCache().get(p.getUniqueId());return a==null||PlayerDataManager.getCharacterData(p)==null?null:new Actor(p.getUniqueId(),a.getLastCharacterSelect());}
    private static boolean eligible(Player p){return actor(p)!=null&&p.isOnline()&&!p.isDead()&&p.getGameMode()==GameMode.SURVIVAL&&!king.rpgtest.PlayerDeathSystem.PlayerDeathManager.isPlayerDead(p.getUniqueId());}
    private static Group group(Player p){UUID id=PartyManager.rewardPartyId(p);return id==null?new Group(p.getUniqueId(),false):new Group(id,true);}
    private static Player owner(Entity source){if(source instanceof Projectile p&&p.getShooter() instanceof Entity e)source=e;if(source instanceof Player p)return p;if(source instanceof LivingEntity l)return PetManager.ownerOf(l);return null;}
    public static void damage(Entity source,LivingEntity target,double amount){
        if(target instanceof Player||target instanceof ArmorStand||king.rpgtest.CombatSystem.Dummy.TrainingDummy.isDummy(target)||!Double.isFinite(amount)||amount<=0||ThreatManager.returning(target))return;
        Player p=owner(source);if(!eligible(p))return;
        var a=actor(p);var e=fights.computeIfAbsent(target.getUniqueId(),x->new Encounter());
        Entry entry=e.entries.computeIfAbsent(a,x->new Entry(group(p)));
        // Changing groups never transfers accumulated damage or adds damage to the old group.
        if(!entry.group.equals(group(p)))return;
        entry.damage+=Math.min(target.getHealth(),amount);entry.last=System.currentTimeMillis();
    }
    public static void support(Player caster,Player target,double actual){
        if(!eligible(caster)||!eligible(target)||caster.equals(target)||actual<=0||!Double.isFinite(actual))return;
        Group g=group(caster);if(!g.party||!g.equals(group(target)))return;
        long now=System.currentTimeMillis();
        for(var pair:fights.entrySet()){
            Entity entity=Bukkit.getEntity(pair.getKey());
            if(!(entity instanceof LivingEntity mob)||!near(caster,mob)||!near(target,mob))continue;
            Entry t=pair.getValue().entries.get(actor(target));
            if(t==null||t.damage<=0||!t.group.equals(g)||now-t.last>window())continue;
            Entry e=pair.getValue().entries.computeIfAbsent(actor(caster),x->new Entry(g));
            if(e.group.equals(g))e.last=now;
        }
    }
    public static void tank(Player p,LivingEntity mob){
        if(!eligible(p))return;Encounter f=fights.get(mob.getUniqueId());if(f==null)return;
        Group g=group(p);if(f.entries.values().stream().noneMatch(e->e.group.equals(g)&&e.damage>0))return;
        Entry e=f.entries.computeIfAbsent(actor(p),x->new Entry(g));if(e.group.equals(g))e.last=System.currentTimeMillis();
    }
    private static long window(){return 1000L*Math.max(1,Math.min(3600,cfg.getInt("experience.contribution-seconds",60)));}
    private static boolean near(Player p,LivingEntity mob){double r=Math.max(1,Math.min(256,cfg.getDouble("experience.radius",40)));return p.getWorld().equals(mob.getWorld())&&p.getLocation().distanceSquared(mob.getLocation())<=r*r;}
    public static Result resolve(LivingEntity mob,Player killer,MobStats def){
        UUID id=mob.getUniqueId();Result old=results.get(id);if(old!=null)return old;
        Encounter f=fights.getOrDefault(id,new Encounter());
        boolean boss=def!=null&&def.lootType()==MobStats.LootType.WORLD_BOSS;
        Group winner=killer==null?null:group(killer);
        if(boss){
            Map<Group,Double> scores=new HashMap<>();
            f.entries.values().forEach(e->{if(e.damage>0)scores.merge(e.group,e.damage,Double::sum);});
            winner=scores.entrySet().stream().sorted(Comparator.<Map.Entry<Group,Double>>comparingDouble(Map.Entry::getValue).reversed().thenComparing(e->e.getKey().id.toString())).map(Map.Entry::getKey).findFirst().orElse(null);
        }
        Set<UUID> owners=new HashSet<>();List<Player> recipients=new ArrayList<>();Player rep=null;double highest=-1;
        if(!boss&&killer!=null)owners.add(killer.getUniqueId());
        long now=System.currentTimeMillis();
        for(var pair:f.entries.entrySet()){
            Actor a=pair.getKey();Entry e=pair.getValue();if(!e.group.equals(winner))continue;
            Player p=Bukkit.getPlayer(a.account);
            if(boss&&e.damage>0&&p==null)owners.add(a.account);
            if(!eligible(p)||!a.equals(actor(p))||!e.group.equals(group(p))||!near(p,mob)||now-e.last>window())continue;
            if(boss)owners.add(a.account);
            recipients.add(p);if(e.damage>highest){highest=e.damage;rep=p;}
        }
        if(!boss&&eligible(killer)&&near(killer,mob)&&!recipients.contains(killer)){recipients.add(killer);rep=killer;}
        if(!boss&&killer!=null)rep=killer;
        Result result=new Result(Set.copyOf(owners),List.copyOf(recipients),boss,rep);
        results.put(id,result);
        if(boss&&winner!=null){String name=rep==null?"nhóm chiến thắng":rep.getName();Bukkit.broadcastMessage("§6World Boss: quyền nhặt đồ thuộc về "+name+(winner.party?" và tổ đội":""));}
        Bukkit.getScheduler().runTaskLater(Main.getPlugin(),()->{results.remove(id);fights.remove(id);},200L);
        return result;
    }
    private static final Set<PlayerExpChangeEvent> distributedExp=Collections.newSetFromMap(new IdentityHashMap<>());
    public static boolean isDistributedExp(PlayerExpChangeEvent event){return distributedExp.contains(event);}
    public static void exp(Result r,LivingEntity mob,MobStats def,int base){
        if(base<=0||r.recipients.isEmpty())return;
        List<Player> players=r.recipients;double bonus=cfg.getDouble("experience.bonus-per-member",.3);if(!Double.isFinite(bonus))bonus=.3;
        double each=base*(1+(players.size()-1)*Math.max(0,Math.min(1,bonus)))/players.size();
        for(Player p:players){
            if(!eligible(p))continue;
            int gap=def==null?0:Math.abs(PlayerDataManager.getCharacterData(p).getLEVEL()-def.level());
            List<Integer> gaps=cfg.getIntegerList("experience.level-gap");List<Double> factors=cfg.getDoubleList("experience.level-factors");
            if(gaps.size()!=4||factors.size()!=5){gaps=List.of(5,10,15,20);factors=List.of(1.0,.8,.5,.2,0.0);}
            int i=0;while(i<4&&gap>gaps.get(i))i++;
            double factor=factors.get(i);if(!Double.isFinite(factor))factor=0;
            int amount=(int)Math.min(Integer.MAX_VALUE,Math.floor(each*Math.max(0,Math.min(1,factor))));
            if(amount<=0)continue;
            PlayerExpChangeEvent event=new PlayerExpChangeEvent(p,amount);distributedExp.add(event);
            try{Bukkit.getPluginManager().callEvent(event);}finally{distributedExp.remove(event);}
            if(event.getAmount()>0)PlayerDataManager.updatePlayerExpAndLevel(p,event.getAmount());
        }
    }
    public static int lifetime(Result r){return Math.max(1,Math.min(300,cfg.getInt(r.boss?"loot.world-boss-seconds":"loot.normal-seconds",r.boss?120:30)));}
    public static void protect(Item item,Result r){item.getPersistentDataContainer().set(key("loot_owners"),PersistentDataType.STRING,String.join(",",r.owners.stream().map(UUID::toString).toList()));}
    public static boolean locked(Item item){return item.getPersistentDataContainer().has(key("loot_owners"),PersistentDataType.STRING);}
    public static boolean allowed(Item item,Player p){String raw=item.getPersistentDataContainer().get(key("loot_owners"),PersistentDataType.STRING);return raw==null||Arrays.asList(raw.split(",")).contains(p.getUniqueId().toString());}
    public static void clear(UUID id){fights.remove(id);}
    public static void shutdown(){fights.clear();results.clear();}
}
