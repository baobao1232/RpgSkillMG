package king.rpgtest.QuestsSystem;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.*;
import king.rpgtest.ItemSystem.*;
import king.rpgtest.CombatSystem.Mobs.*;
import king.rpgtest.PartySystem.EncounterRewards;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.time.temporal.WeekFields;
import java.util.*;

/** Main-thread quest state. Durable claim reservation deliberately fails closed. */
public final class QuestManager {
    public enum Type {MAIN,SIDE,DAILY,WEEKLY,CLASS,HIDDEN,REPEATABLE,PARTY,WORLD}
    public enum Goal {KILL_MOB,KILL_BOSS,COLLECT_ITEM,DELIVER_ITEM,TALK_NPC,VISIT_LOCATION,REACH_LEVEL,UPGRADE_ITEM,SOCKET_RUNE,IDENTIFY_ITEM,SALVAGE_ITEM,COMPLETE_QUEST,HEAL_PARTY}
    public record Objective(String id,Goal type,String target,int amount,String label){}
    public record Reward(int exp,double money,List<String> items,int statPoints,int skillPoints){}
    public record Quest(String id,String name,String description,Type type,int level,List<String> classes,List<String> requires,int start,int finish,boolean share,List<Objective> goals,Reward reward){}
    private record Key(UUID account,int character){}
    private static final Map<String,Quest> defs=new TreeMap<>();
    public enum StageMode {ALL,ANY,SEQUENTIAL}
    public record Stage(String id,String name,StageMode mode,List<Objective> goals,List<String> dialogue,String message){}
    private record Plan(List<Stage> stages,boolean automatic,String message){}
    private static final Map<String,Plan> plans=new HashMap<>();
    public static List<Stage> stages(Quest q){Plan p=plans.get(q.id());return p==null?List.of(new Stage("legacy",q.name(),StageMode.ALL,q.goals(),List.of(),"")):p.stages();}
    public static int stageIndex(Player p,Quest q){
        if(!status(p,q).equals("ACTIVE"))return 0;
        YamlConfiguration y=state(key(p));return y==null?0:Math.max(0,Math.min(stages(q).size(),y.getInt(path(q)+".stage-index",0)));
    }
    public static Stage currentStage(Player p,Quest q){int i=stageIndex(p,q);List<Stage> list=stages(q);return i<list.size()?list.get(i):null;}
    public static List<Objective> currentGoals(Player p,Quest q){
        Stage stage=currentStage(p,q);return stage==null?List.of():stage.goals();
    }
    public static List<Objective> activeGoals(Player p,Quest q){
        Stage stage=currentStage(p,q);if(stage==null)return List.of();
        if(stage.mode()!=StageMode.SEQUENTIAL)return stage.goals();
        return stage.goals().stream().filter(o->progress(p,q,o)<o.amount()).findFirst().map(List::of).orElse(List.of());
    }
    public static boolean automatic(Quest q){Plan p=plans.get(q.id());return p!=null&&p.automatic();}
    public static boolean staged(Quest q){return plans.containsKey(q.id());}
    private static List<Objective> readGoals(ConfigurationSection section,String prefix,Map<String,String> waypoints){
        if(section==null)throw new IllegalArgumentException("missing objectives");
        List<Objective> goals=new ArrayList<>();
        for(String k:section.getKeys(false)){
            if(!validId(k))throw new IllegalArgumentException("invalid objective id");
            ConfigurationSection o=section.getConfigurationSection(k);if(o==null)throw new IllegalArgumentException(k);
            Goal type=Goal.valueOf(o.getString("type","").toUpperCase(Locale.ROOT));String target=o.getString("target","*");
            int count=o.getInt("amount",1);if(count<1||count>1000000)throw new IllegalArgumentException("amount");
            String key=prefix.isEmpty()?k:prefix+"/"+k;
            goals.add(new Objective(key,type,target,count,o.getString("label",type+" "+target)));
            waypoints.put(key,o.getString("waypoint",""));
        }
        if(goals.isEmpty()||goals.size()>32)throw new IllegalArgumentException("objective count");
        return List.copyOf(goals);
    }
    private static Plan readPlan(YamlConfiguration c,Map<String,String> waypoints){
        ConfigurationSection section=c.getConfigurationSection("stages");if(section==null)return null;
        List<Stage> list=new ArrayList<>();
        List<String> order=c.getStringList("stage-order");if(order.isEmpty())order=new ArrayList<>(section.getKeys(false));
        if(order.size()!=section.getKeys(false).size()||!new HashSet<>(order).equals(section.getKeys(false)))throw new IllegalArgumentException("invalid stage order");
        for(String key:order){
            if(!validId(key))throw new IllegalArgumentException("invalid stage id");
            ConfigurationSection st=section.getConfigurationSection(key);if(st==null)throw new IllegalArgumentException(key);
            StageMode mode=StageMode.valueOf(st.getString("mode","ALL").toUpperCase(Locale.ROOT));
            list.add(new Stage(key,st.getString("name",key),mode,readGoals(st.getConfigurationSection("objectives"),key,waypoints),List.copyOf(st.getStringList("dialogue")),st.getString("complete-message","")));
        }
        if(list.isEmpty()||list.size()>32)throw new IllegalArgumentException("stage count");
        return new Plan(List.copyOf(list),c.getBoolean("completion.automatic",true),c.getString("completion.message","Đã hoàn thành nhiệm vụ!"));
    }
    private static final Map<String,Map<String,String>> navigation=new HashMap<>();
    public static String navigationWaypoint(String quest,String objective){return navigation.getOrDefault(quest,Map.of()).getOrDefault(objective,"");}
    private static final Map<String,Map<String,List<String>>> dialogues=new HashMap<>();
    public static List<String> dialogPages(String id,String mode){return dialogues.getOrDefault(id,Map.of()).getOrDefault(mode,List.of());}
    private static final Map<Key,YamlConfiguration> states=new HashMap<>();
    private static final Set<UUID> deaths=new HashSet<>();
    private static final Set<Key> failed=new HashSet<>();
    private static File folder,data;
    private static org.bukkit.scheduler.BukkitTask ticker;
    private static final ZoneId ZONE=ZoneId.of("Asia/Ho_Chi_Minh");
    private QuestManager(){}
    public static void start(){
        folder=new File(Main.getPlugin().getDataFolder(),"quests");folder.mkdirs();
        data=new File(Main.getPlugin().getDataFolder(),"quest-data");data.mkdirs();
        for(String name:List.of("first_adventure","forest_wolf_hunt","daily_training","equipment_master","weekly_world_boss")){
            File f=new File(folder,name+".yml");if(!f.exists())Main.getPlugin().saveResource("quests/"+name+".yml",false);
        }
        reload();
        QuestArrow.start();
        QuestEditor.start();
        NPCDialogManager.start();
        Bukkit.getPluginManager().registerEvents(new QuestsGuiListener(),Main.getPlugin());
        ticker=Bukkit.getScheduler().runTaskTimer(Main.getPlugin(),()->{
            for(Player p:Bukkit.getOnlinePlayers())if(key(p)!=null)scan(p);
            QuestsGuiListener.markers();
        },20L,20L);
    }
    public static void shutdown(){NPCDialogManager.shutdown();QuestEditor.shutdown();QuestArrow.shutdown();if(ticker!=null)ticker.cancel();QuestsGuiListener.clearMarkers();states.clear();failed.clear();deaths.clear();}
    private static String id(String s){return s==null?"":s.toLowerCase(Locale.ROOT).trim();}
    private static boolean validId(String s){return s.matches("[a-z0-9_-]{1,64}");}
    public static void reload(){
        Map<String,Quest> next=new TreeMap<>();Map<String,Plan> nextPlans=new HashMap<>();Map<String,Map<String,String>> nextNavigation=new HashMap<>();Map<String,Map<String,List<String>>> nextDialogs=new HashMap<>();File[] files=folder.listFiles((d,n)->n.endsWith(".yml"));if(files==null)return;
        for(File f:files)try{
            YamlConfiguration c=new YamlConfiguration();c.load(f);if(!c.getBoolean("enabled",true))continue;
            String qid=id(c.getString("id",f.getName().replace(".yml","")));if(!validId(qid)||next.containsKey(qid))throw new IllegalArgumentException("invalid/duplicate id");
            Map<String,String> waypoints=new HashMap<>();Plan plan=readPlan(c,waypoints);
            List<Objective> goals=plan==null?readGoals(c.getConfigurationSection("objectives"),"",waypoints):plan.stages().stream().flatMap(st->st.goals().stream()).toList();
            double money=c.getDouble("rewards.money");if(!Double.isFinite(money)||money<0||money>1e9)throw new IllegalArgumentException("money");
            Reward reward=new Reward(Math.max(0,Math.min(1000000,c.getInt("rewards.exp"))),money,List.copyOf(c.getStringList("rewards.items")),Math.max(0,Math.min(1000,c.getInt("rewards.stat-points"))),Math.max(0,Math.min(1000,c.getInt("rewards.skill-points"))));
            next.put(qid,new Quest(qid,c.getString("name",qid),c.getString("description",""),Type.valueOf(c.getString("type","SIDE").toUpperCase(Locale.ROOT)),Math.max(1,c.getInt("requirements.level",1)),List.copyOf(c.getStringList("requirements.classes")),List.copyOf(c.getStringList("requirements.completed-quests")),c.getInt("npc.start",-1),c.getInt("npc.finish",-1),c.getBoolean("party.share-kill-progress",false),List.copyOf(goals),reward));
            if(plan!=null)nextPlans.put(qid,plan);nextNavigation.put(qid,waypoints);
            Map<String,List<String>> pages=new HashMap<>();for(String mode:List.of("offer","progress","complete"))pages.put(mode,List.copyOf(c.getStringList("dialog."+mode)));nextDialogs.put(qid,pages);
        }catch(Exception ex){Main.getPlugin().getLogger().warning("Quest "+f.getName()+": "+ex.getMessage());}
        defs.clear();defs.putAll(next);plans.clear();plans.putAll(nextPlans);navigation.clear();navigation.putAll(nextNavigation);dialogues.clear();dialogues.putAll(nextDialogs);
    }
    public static Collection<Quest> definitions(){return Collections.unmodifiableCollection(defs.values());}
    public static Quest get(String id){return defs.get(id(id));}
    public static String tracked(Player p){YamlConfiguration y=state(key(p));return y==null?"":y.getString("tracked","");}
    public static boolean track(Player p,Quest q){Key k=key(p);YamlConfiguration y=state(k);if(y==null||q==null)return false;String s=status(p,q);if(!s.equals("ACTIVE")&&!(s.equals("NEW")&&eligible(p,q)&&q.type()!=Type.HIDDEN))return false;y.set("tracked",q.id);if(!save(k,y))return false;QuestArrow.forget(p);p.sendMessage("§aTheo dõi: "+q.name);return true;}
    public static void untrack(Player p){Key k=key(p);YamlConfiguration y=state(k);if(y!=null){y.set("tracked",null);save(k,y);}QuestArrow.forget(p);p.sendMessage("§eĐã tắt chỉ hướng nhiệm vụ.");}
    private static Key key(Player p){
        if(!PlayerDataManager.canReceiveRpgExp(p)||p.isDead())return null;
        PlayerData account=PlayerDataManager.getPlayerDataCache().get(p.getUniqueId());return account==null?null:new Key(p.getUniqueId(),account.getLastCharacterSelect());
    }
    private static File file(Key k){return new File(data,k.account+"_"+k.character+".yml");}
    private static YamlConfiguration state(Key k){
        if(k==null||failed.contains(k))return null;
        return states.computeIfAbsent(k,x->{YamlConfiguration y=new YamlConfiguration();File f=file(x);if(f.exists())try{y.load(f);}catch(Exception ex){failed.add(x);Main.getPlugin().getLogger().severe("Quest data unreadable "+f);return null;}return y;});
    }
    private static boolean save(Key k,YamlConfiguration y){
        File f=file(k);Path tmp=f.toPath().resolveSibling(f.getName()+".tmp");
        try{
            y.save(tmp.toFile());
            try(var channel=java.nio.channels.FileChannel.open(tmp,StandardOpenOption.WRITE)){channel.force(true);}
            Files.move(tmp,f.toPath(),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);return true;
        }catch(IOException ex){failed.add(k);states.remove(k);Main.getPlugin().getLogger().severe("Quest save failed "+f+": "+ex.getMessage());return false;}
    }
    public static void unload(Player p){NPCDialogManager.clear(p);QuestArrow.forget(p);states.keySet().removeIf(k->k.account.equals(p.getUniqueId()));failed.removeIf(k->k.account.equals(p.getUniqueId()));}
    private static String path(Quest q){return "quests."+q.id;}
    private static String cycle(Quest q){
        LocalDate d=LocalDate.now(ZONE);
        return switch(q.type){case DAILY->d.toString();case WEEKLY->d.get(WeekFields.ISO.weekBasedYear())+"-"+d.get(WeekFields.ISO.weekOfWeekBasedYear());default->"once";};
    }
    public static String status(Player p,Quest q){
        YamlConfiguration y=state(key(p));if(y==null)return "LOCKED";
        String root=path(q),s=y.getString(root+".status","NEW");
        if(s.equals("CLAIMING")||s.equals("STAGE_DELIVERING"))return s;
        if((q.type==Type.DAILY||q.type==Type.WEEKLY)&&!cycle(q).equals(y.getString(root+".cycle")))return "NEW";
        if(s.equals("DONE")&&q.type==Type.REPEATABLE)return "NEW";
        return s;
    }
    public static boolean eligible(Player p,Quest q){
        YamlConfiguration y=state(key(p));CharacterData c=PlayerDataManager.getCharacterData(p);
        return y!=null&&c!=null&&c.getLEVEL()>=q.level&&(q.classes.isEmpty()||q.classes.stream().anyMatch(s->s.equalsIgnoreCase(c.getCLASS())))&&q.requires.stream().allMatch(s->validId(s)&&y.getBoolean("quests."+s+".ever-completed"));
    }
    public static boolean nearNpc(Player p,int id){
        if(id<0)return true;
        var npc=net.citizensnpcs.api.CitizensAPI.getNPCRegistry().getById(id);
        return npc!=null&&npc.isSpawned()&&npc.getEntity()!=null&&npc.getEntity().getWorld().equals(p.getWorld())&&npc.getEntity().getLocation().distanceSquared(p.getLocation())<=36;
    }
    public static boolean accept(Player p,Quest q){
        Key k=key(p);YamlConfiguration y=state(k);if(y==null||!status(p,q).equals("NEW")||!eligible(p,q)||!nearNpc(p,q.start))return false;
        String root=path(q);y.set(root+".progress",null);y.set(root+".stage-index",0);y.set(root+".stage-id",stages(q).getFirst().id());y.set(root+".status","ACTIVE");y.set(root+".cycle",cycle(q));y.set("tracked",q.id);
        if(!save(k,y))return false;
        QuestArrow.forget(p);p.sendMessage("§aĐã nhận: "+q.name+" §7(đang theo dõi)");scan(p);return true;
    }
    private static String itemId(ItemStack i){String name=ItemInstance.definition(i);return name==null?"":id(name.replaceFirst("(?i)\\.yml$",""));}
    private static int count(Player p,String target){int n=0;for(ItemStack i:p.getInventory().getStorageContents())if(i!=null&&itemId(i).equals(id(target)))n+=i.getAmount();return n;}
    public static int progress(Player p,Quest q,Objective o){
        YamlConfiguration y=state(key(p));if(y==null)return 0;
        if(!status(p,q).equals("ACTIVE"))return status(p,q).equals("DONE")?o.amount():0;
        if(staged(q)&&!currentGoals(p,q).contains(o))return Math.min(o.amount,Math.max(0,y.getInt(path(q)+".progress."+o.id)));
        if(o.type==Goal.COLLECT_ITEM||o.type==Goal.DELIVER_ITEM)return Math.min(o.amount,count(p,o.target));
        if(o.type==Goal.REACH_LEVEL)return Math.min(o.amount,PlayerDataManager.getCharacterData(p).getLEVEL());
        return Math.min(o.amount,Math.max(0,y.getInt(path(q)+".progress."+o.id)));
    }
    public static boolean ready(Player p,Quest q){return status(p,q).equals("ACTIVE")&&(staged(q)?stageIndex(p,q)>=stages(q).size():q.goals.stream().allMatch(o->progress(p,q,o)>=o.amount));}
    private static boolean stageReady(Player p,Quest q,Stage stage){
        return stage.mode()==StageMode.ANY?stage.goals().stream().anyMatch(o->progress(p,q,o)>=o.amount):stage.goals().stream().allMatch(o->progress(p,q,o)>=o.amount);
    }
    private static final Set<Key> advancing=new HashSet<>();
    private static void advance(Player p){
        Key k=key(p);YamlConfiguration y=state(k);if(y==null||!advancing.add(k))return;
        try{
            for(Quest q:new ArrayList<>(defs.values())){
                if(!staged(q)||!status(p,q).equals("ACTIVE"))continue;
                String root=path(q);int i=stageIndex(p,q);Stage st=currentStage(p,q);
                if(st!=null){
                    String stored=y.getString(root+".stage-id",st.id());
                    if(!stored.equals(st.id()))continue; // incompatible live edits require admin review
                    if(!stageReady(p,q,st))continue;
                    List<Objective> finished=st.mode()==StageMode.ANY?st.goals().stream().filter(o->progress(p,q,o)>=o.amount).limit(1).toList():st.goals();
                    ItemStack[] before=copy(p.getInventory().getStorageContents()),after=copy(before);
                    boolean ok=true;boolean delivery=false;
                    for(Objective o:finished)if(o.type==Goal.DELIVER_ITEM){delivery=true;if(!consume(after,o.target,o.amount)){ok=false;break;}}
                    if(!ok)continue;
                    // Reserve consumption before changing inventory. A crash leaves a locked state, not duplicate delivery.
                    if(delivery){y.set(root+".status","STAGE_DELIVERING");if(!save(k,y))return;p.getInventory().setStorageContents(after);}
                    for(Objective o:finished)y.set(root+".progress."+o.id,o.amount);
                    i++;y.set(root+".stage-index",i);y.set(root+".stage-id",i<stages(q).size()?stages(q).get(i).id():"END");y.set(root+".status","ACTIVE");
                    if(!save(k,y))return;
                    if(!st.message().isBlank())p.sendMessage(st.message());else p.sendMessage("§a[Quest] Hoàn thành: "+st.name());
                    if(i<stages(q).size())p.sendMessage("§e[Quest] Giai đoạn "+(i+1)+"/"+stages(q).size()+": "+stages(q).get(i).name());
                    if(q.id().equals(tracked(p)))QuestArrow.forget(p);
                }
                if(ready(p,q)&&automatic(q))claim(p,q);
            }
        }finally{advancing.remove(k);}
    }
    public static void record(Player p,Goal type,String target,int amount){
        Key k=key(p);YamlConfiguration y=state(k);if(y==null||amount<=0)return;boolean changed=false;
        for(Quest q:defs.values())if(status(p,q).equals("ACTIVE"))for(Objective o:activeGoals(p,q)){
            if(o.type!=type||!(o.target.equals("*")||id(o.target).equals(id(target))))continue;
            String path=path(q)+".progress."+o.id;int old=y.getInt(path),next=(int)Math.min(o.amount,(long)old+amount);
            if(next>old){y.set(path,next);changed=true;p.sendMessage("§7[Quest] "+q.name+": "+o.label+" §e"+next+"/"+o.amount);}
        }
        if(changed&&save(k,y))advance(p);
    }
    public static void scan(Player p){
        Key k=key(p);YamlConfiguration y=state(k);if(y==null)return;boolean changed=false;
        for(Quest q:defs.values())if(status(p,q).equals("ACTIVE"))for(Objective o:activeGoals(p,q))if(o.type==Goal.VISIT_LOCATION&&progress(p,q,o)<o.amount){
            try{String[] a=o.target.split(",");if(a.length!=5)continue;Location loc=new Location(Bukkit.getWorld(a[0]),Double.parseDouble(a[1]),Double.parseDouble(a[2]),Double.parseDouble(a[3]));double r=Double.parseDouble(a[4]);if(loc.getWorld()!=null&&loc.getWorld().equals(p.getWorld())&&r>0&&p.getLocation().distanceSquared(loc)<=r*r){y.set(path(q)+".progress."+o.id,o.amount);changed=true;}}catch(RuntimeException ignored){}
        }
        if(changed&&!save(k,y))return;advance(p);
    }
    public static void kill(LivingEntity mob,Player killer,MobStats def){
        if(mob instanceof Player||mob instanceof ArmorStand||!deaths.add(mob.getUniqueId()))return;
        Bukkit.getScheduler().runTaskLater(Main.getPlugin(),()->deaths.remove(mob.getUniqueId()),200L);
        if(killer!=null&&killer.hasMetadata("NPC"))return;
        var result=EncounterRewards.resolve(mob,killer,def);
        Set<Player> recipients=new LinkedHashSet<>(result.recipients());if(killer!=null&&!result.boss())recipients.add(killer);
        Set<String> targets=new HashSet<>();targets.add(mob.getType().name());if(def!=null){targets.add(def.id());targets.add(def.mythic());}
        for(Player p:recipients){
            Key k=key(p);YamlConfiguration y=state(k);if(y==null)continue;boolean changed=false;
            for(Quest q:defs.values())if(status(p,q).equals("ACTIVE")&&(q.share||p.equals(killer)))for(Objective o:activeGoals(p,q)){
                if(o.type!=Goal.KILL_MOB&&o.type!=Goal.KILL_BOSS)continue;
                if(o.type==Goal.KILL_BOSS&&(def==null||(!result.boss()&&!def.rank().name().contains("BOSS"))))continue;
                if(!o.target.equals("*")&&targets.stream().noneMatch(x->x.equalsIgnoreCase(o.target)))continue;
                String path=path(q)+".progress."+o.id;int old=y.getInt(path);if(old<o.amount){y.set(path,old+1);changed=true;p.sendMessage("§7[Quest] "+q.name+": "+o.label+" §e"+(old+1)+"/"+o.amount);}
            }
            if(changed&&save(k,y))advance(p);
        }
    }
    private static ItemStack[] copy(ItemStack[] a){return Arrays.stream(a).map(i->i==null?null:i.clone()).toArray(ItemStack[]::new);}
    private static boolean consume(ItemStack[] items,String target,int need){
        for(int i=0;i<items.length&&need>0;i++){ItemStack item=items[i];if(item==null||!itemId(item).equals(id(target)))continue;int take=Math.min(need,item.getAmount());need-=take;item.setAmount(item.getAmount()-take);if(item.getAmount()==0)items[i]=null;}return need==0;
    }
    public static boolean claim(Player p,Quest q){
        Key k=key(p);YamlConfiguration y=state(k);if(y==null||!ready(p,q)||(!automatic(q)&&!nearNpc(p,q.finish)))return false;
        if(king.rpgtest.CombatSystem.CombatTag.deny(p,"trade"))return false;
        Reward reward=q.reward;var economy=Main.getEconomy();if(reward.money>0&&economy==null)return false;
        ItemStack[] before=copy(p.getInventory().getStorageContents()),after=copy(before);
        if(!staged(q))for(Objective o:q.goals)if(o.type==Goal.DELIVER_ITEM&&!consume(after,o.target,o.amount))return false;
        List<ItemStack> rewards=new ArrayList<>();ItemManager manager=new ItemManager(Main.getPlugin());
        try{for(String spec:reward.items){String[] parts=spec.trim().split("\\s+");int amount=parts.length==2?Integer.parseInt(parts[1]):1;if(amount<1||amount>64||!validId(parts[0]))return false;for(int i=0;i<amount;i++){ItemStack item=manager.loadItemFromFileWithName(parts[0]);if(item==null||item.getType().isAir())return false;rewards.add(item);}}}catch(RuntimeException ex){return false;}
        var preview=Bukkit.createInventory(null,36);preview.setStorageContents(after);
        for(ItemStack item:rewards)if(!preview.addItem(item.clone()).isEmpty()){p.sendMessage("§cTúi đồ không đủ chỗ.");return false;}
        String root=path(q);y.set(root+".status","CLAIMING");y.set(root+".claim-id",UUID.randomUUID().toString());if(!save(k,y))return false;
        try{
            p.getInventory().setStorageContents(preview.getStorageContents());
            if(reward.money>0&&!economy.depositPlayer(p,reward.money).transactionSuccess()){p.getInventory().setStorageContents(before);y.set(root+".status","ACTIVE");save(k,y);return false;}
            CharacterData c=PlayerDataManager.getCharacterData(p);
            c.getSTATS().settotalPoints(c.getSTATS().gettotalPoints()+reward.statPoints);
            c.getSTATS().setSkillPoints(c.getSTATS().getSkillPoints()+reward.skillPoints);
            PlayerDataManager.updatePlayerExpAndLevel(p,reward.exp);
            PlayerDataManager.savePlayerData(PlayerDataManager.getPlayerDataCache().get(p.getUniqueId()),k.character);
            y.set(root+".status","DONE");if(q.id.equals(y.getString("tracked")))y.set("tracked",null);y.set(root+".ever-completed",true);y.set(root+".completed-at",System.currentTimeMillis());
            if(!save(k,y))return false;
            p.sendMessage("§aHoàn thành: "+q.name);if(staged(q))p.sendMessage(plans.get(q.id()).message());record(p,Goal.COMPLETE_QUEST,q.id,1);return true;
        }catch(RuntimeException ex){Main.getPlugin().getLogger().log(java.util.logging.Level.SEVERE,"Quest claim needs admin review "+k+" "+q.id,ex);return false;}
    }
    public static void abandon(Player p,Quest q){
        Key k=key(p);YamlConfiguration y=state(k);if(y==null||!status(p,q).equals("ACTIVE"))return;
        y.set(path(q)+".status","NEW");if(q.id.equals(y.getString("tracked")))y.set("tracked",null);y.set(path(q)+".progress",null);y.set(path(q)+".stage-index",null);y.set(path(q)+".stage-id",null);if(save(k,y))p.sendMessage("§eĐã bỏ nhiệm vụ "+q.name);
    }
    public static void command(Player p,String[] args){
        if(args.length>1&&args[1].equalsIgnoreCase("dialogue")){NPCDialogManager.command(p,args);return;}
        if(args.length>1&&Set.of("editor","create","edit").contains(args[1].toLowerCase(Locale.ROOT))){QuestEditor.command(p,args);return;}
        if(args.length==1||args[1].equalsIgnoreCase("list")){QuestsGui.openQuestGUI(p);return;}
        if(args[1].equalsIgnoreCase("reload")&&p.hasPermission("rpgtest.rpg.admin")){reload();p.sendMessage("§aLoaded "+defs.size()+" quests");return;}
        if(args[1].equalsIgnoreCase("untrack")){untrack(p);return;}
        if(args.length<3){p.sendMessage("§e/rpg quest list|accept|claim|abandon|track <id>; /rpg quest untrack");return;}
        Quest q=get(args[2]);if(q==null){p.sendMessage("§cKhông tìm thấy nhiệm vụ.");return;}
        switch(args[1].toLowerCase(Locale.ROOT)){case "accept"->{if(!accept(p,q))p.sendMessage("§cChưa đủ điều kiện nhận nhiệm vụ.");}case "claim"->{if(!claim(p,q))p.sendMessage("§cChưa thể trả nhiệm vụ; kiểm tra tiến độ, NPC và túi đồ.");}case "abandon"->abandon(p,q);case "track"->{if(!track(p,q))p.sendMessage("§cKhông thể theo dõi nhiệm vụ.");}default->QuestsGui.openQuestGUI(p);}
    }
}
