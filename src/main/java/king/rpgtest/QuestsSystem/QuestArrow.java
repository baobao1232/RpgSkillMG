package king.rpgtest.QuestsSystem;

import king.rpgtest.Main;
import net.citizensnpcs.api.CitizensAPI;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Vector3f;
import org.joml.Quaternionf;
import java.util.*;

/** Private three-piece horizontal arrow. Direction only, not obstacle-aware routing. */
public final class QuestArrow {
    private static final String TAG="rpgtest_quest_arrow";
    private static final Map<UUID,List<BlockDisplay>> arrows=new HashMap<>();
    private static final Map<UUID,String> notices=new HashMap<>();
    private static final Map<UUID,String> arrival=new HashMap<>();
    private static org.bukkit.scheduler.BukkitTask task;
    private QuestArrow(){}
    public static void start(){
        if(task!=null)return;
        for(World w:Bukkit.getWorlds())for(BlockDisplay d:w.getEntitiesByClass(BlockDisplay.class))if(d.getScoreboardTags().contains(TAG))d.remove();
        task=Bukkit.getScheduler().runTaskTimer(Main.getPlugin(),QuestArrow::tick,2L,2L);
    }
    public static void hide(Player p){hide(p.getUniqueId());}
    private static void hide(UUID id){arrival.remove(id);List<BlockDisplay> list=arrows.remove(id);if(list!=null)list.forEach(Entity::remove);}
    public static void forget(Player p){hide(p);notices.remove(p.getUniqueId());}
    public static void shutdown(){if(task!=null)task.cancel();task=null;for(UUID id:new ArrayList<>(arrows.keySet()))hide(id);notices.clear();}
    private static void notice(Player p,String text){if(!Objects.equals(notices.put(p.getUniqueId(),text),text)&&!text.isEmpty())p.sendMessage("§e[Quest] "+text);}
    private record Target(Location location,String name,double height,String key){}
    private static Target npc(int id){
        if(id<0)return null;
        var npc=CitizensAPI.getNPCRegistry().getById(id);if(npc==null)return null;
        Location loc=npc.isSpawned()&&npc.getEntity()!=null?npc.getEntity().getLocation():npc.getStoredLocation();
        return loc==null||loc.getWorld()==null?null:new Target(loc,npc.getName(),npc.isSpawned()&&npc.getEntity()!=null?npc.getEntity().getHeight():2.0,"npc:"+id);
    }
    private static Target target(Player p,QuestManager.Quest q){
        String status=QuestManager.status(p,q);
        if(status.equals("NEW"))return npc(q.start());
        if(!status.equals("ACTIVE"))return null;
        if(QuestManager.ready(p,q))return QuestManager.automatic(q)?null:npc(q.finish());
        for(var o:QuestManager.activeGoals(p,q))if(QuestManager.progress(p,q,o)<o.amount()){
            if(o.type()==QuestManager.Goal.TALK_NPC){try{Target target=npc(Integer.parseInt(o.target().trim()));if(target!=null)return target;}catch(NumberFormatException ignored){}continue;}
            if(o.type()==QuestManager.Goal.VISIT_LOCATION){
                try{String[] a=o.target().split(",");World w=Bukkit.getWorld(a[0]);if(w!=null)return new Target(new Location(w,Double.parseDouble(a[1]),Double.parseDouble(a[2]),Double.parseDouble(a[3])),o.label(),0,"location:"+o.target());}catch(RuntimeException ignored){}
            }
        }
        // A configured objective waypoint is authoritative for combat/collection objectives.
        for(var o:QuestManager.activeGoals(p,q))if(QuestManager.progress(p,q,o)<o.amount()){
            if(o.type()==QuestManager.Goal.TALK_NPC)continue;
            String waypoint=QuestManager.navigationWaypoint(q.id(),o.id());
            if(waypoint.isBlank())continue;
            try{String[] a=waypoint.split(",");if(a.length!=4)continue;World w=Bukkit.getWorld(a[0]);double x=Double.parseDouble(a[1]),y=Double.parseDouble(a[2]),z=Double.parseDouble(a[3]);if(w!=null&&Double.isFinite(x)&&Double.isFinite(y)&&Double.isFinite(z))return new Target(new Location(w,x,y,z),o.label(),0,"waypoint:"+o.id()+":"+waypoint);}catch(RuntimeException ignored){}
        }
        // Without a known objective destination, guide back to the quest contact.
        if(QuestManager.activeGoals(p,q).stream().anyMatch(o->o.type()==QuestManager.Goal.TALK_NPC&&QuestManager.progress(p,q,o)<o.amount()))return null;
        Target contact=npc(q.start());return contact!=null?contact:npc(q.finish());
    }
    private static BlockDisplay piece(Player p,Location at,float x,float z,float length,float angle){
        BlockDisplay d=at.getWorld().spawn(at,BlockDisplay.class,v->{
            v.addScoreboardTag(TAG);v.setPersistent(false);v.setGravity(false);v.setVisibleByDefault(false);
            v.setBillboard(Display.Billboard.FIXED);v.setBlock(Material.GOLD_BLOCK.createBlockData());
            v.setTeleportDuration(2);v.setViewRange(.7f);
            v.setBrightness(new Display.Brightness(15,15));
            v.setTransformation(new Transformation(new Vector3f(x,-.035f,z),new Quaternionf().rotateY(angle),new Vector3f(.12f,.07f,length),new Quaternionf()));
        });
        p.showEntity(Main.getPlugin(),d);return d;
    }
    private static void draw(Player p,Location at){
        UUID id=p.getUniqueId();List<BlockDisplay> list=arrows.get(id);
        if(list==null||list.stream().anyMatch(d->!d.isValid()||!d.getWorld().equals(at.getWorld()))){
            hide(id);list=new ArrayList<>();arrows.put(id,list);
            list.add(piece(p,at,-.06f,-.50f,.95f,0));
            list.add(piece(p,at,-.43f,.10f,.56f,(float)Math.PI/4));
            list.add(piece(p,at,.35f,.10f,.56f,-(float)Math.PI/4));
        }
        for(BlockDisplay d:list)d.teleport(at);
    }
    private static void tick(){
        Set<UUID> online=new HashSet<>();
        for(Player p:Bukkit.getOnlinePlayers()){
            UUID id=p.getUniqueId();online.add(id);
            if(p.isDead()||p.hasMetadata("NPC")||!king.rpgtest.PlayerData.PlayerDataManager.canReceiveRpgExp(p)){hide(id);continue;}
            String tracked=QuestManager.tracked(p);QuestManager.Quest q=QuestManager.get(tracked);
            if(q==null){hide(id);continue;}
            String state=QuestManager.status(p,q);
            if(!state.equals("ACTIVE")&&!state.equals("NEW")){hide(id);continue;}
            Target dest=target(p,q);
            if(dest==null){hide(id);notice(p,"Chưa có vị trí NPC/mục tiêu để chỉ hướng.");continue;}
            Location from=p.getLocation(),to=dest.location;
            if(!from.getWorld().equals(to.getWorld())){hide(id);notice(p,"NPC ở world "+to.getWorld().getName()+".");continue;}
            Vector delta=to.toVector().subtract(from.toVector());double horizontal=Math.hypot(delta.getX(),delta.getZ());
            String targetKey=q.id()+":"+dest.key();
            if(horizontal<=2.0&&Math.abs(delta.getY())<=2.5){hide(id);notice(p,"");continue;}
            boolean wasNear=targetKey.equals(arrival.get(id));
            if(horizontal<=(wasNear?8:6)&&Math.abs(delta.getY())<=(wasNear?5:4)){
                notice(p,"");
                Location at=to.clone().add(0,dest.height()+1.45+Math.sin(System.currentTimeMillis()/220.0)*.14,0);
                at.setYaw(from.getYaw());
                at.setPitch(90);
                draw(p,at);
                arrival.put(id,targetKey);
                continue;
            }
            arrival.remove(id);
            if(horizontal<.05){hide(id);notice(p,"Mục tiêu ở "+(delta.getY()>0?"phía trên":"phía dưới")+".");continue;}
            notice(p,"");
            Vector facing=from.getDirection().setY(0);
            if(facing.lengthSquared()<.001){double yaw=Math.toRadians(from.getYaw());facing=new Vector(-Math.sin(yaw),0,Math.cos(yaw));}
            Location at=from.clone().add(facing.normalize().multiply(1.65)).add(0,.75,0);
            at.setYaw((float)Math.toDegrees(Math.atan2(-delta.getX(),delta.getZ())));at.setPitch(0);
            draw(p,at);
        }
        for(UUID id:new ArrayList<>(arrows.keySet()))if(!online.contains(id))hide(id);
        notices.keySet().retainAll(online);
    }
}
