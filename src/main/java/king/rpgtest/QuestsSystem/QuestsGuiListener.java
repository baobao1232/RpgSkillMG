package king.rpgtest.QuestsSystem;
import king.rpgtest.Main;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.event.NPCRightClickEvent;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.inventory.*;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import java.util.*;
public final class QuestsGuiListener implements Listener {
    private record Marker(UUID player,int npc){}
    private static final Map<Marker,TextDisplay> displays=new HashMap<>();
    @EventHandler public void npc(NPCRightClickEvent e){
        Player p=e.getClicker();int id=e.getNPC().getId();
        if(!NPCDialogManager.relevant(id)||!QuestManager.nearNpc(p,id)||!king.rpgtest.PlayerData.PlayerDataManager.canReceiveRpgExp(p)||p.isDead())return;
        if(e.getNPC().getEntity()==null||king.rpgtest.NPCSystem.CompanionAI.isBot(e.getNPC().getEntity()))return;
        QuestManager.record(p,QuestManager.Goal.TALK_NPC,Integer.toString(id),1);NPCDialogManager.open(p,e.getNPC());
    }
    @EventHandler(priority=EventPriority.MONITOR) public void death(EntityDeathEvent e){
        var mob=e.getEntity();Player killer=king.rpgtest.PlayerData.LastDamagerTracker.getLastDamager(mob);if(killer==null)killer=mob.getKiller();
        QuestManager.kill(mob,killer,king.rpgtest.CombatSystem.Mobs.MobManager.rewardDefinition(mob));
    }
    @EventHandler public void click(InventoryClickEvent e){
        if(!(e.getView().getTopInventory().getHolder() instanceof QuestsGui.Menu m))return;e.setCancelled(true);
        if(!(e.getWhoClicked() instanceof Player p)||e.getRawSlot()<0||e.getRawSlot()>=54)return;
        if(e.getRawSlot()==45||e.getRawSlot()==53){QuestsGui.open(p,m.npc,m.page+(e.getRawSlot()==45?-1:1));return;}
        if(e.getRawSlot()==49){QuestManager.untrack(p);Bukkit.getScheduler().runTask(Main.getPlugin(),()->p.closeInventory());return;}
        var q=QuestManager.get(m.quests.get(e.getRawSlot()));if(q==null)return;
        if(e.isShiftClick()&&e.isRightClick())QuestManager.abandon(p,q);
        else if(e.isRightClick()){if(QuestManager.track(p,q))Bukkit.getScheduler().runTask(Main.getPlugin(),()->p.closeInventory());else p.sendMessage("§cKhông thể theo dõi nhiệm vụ.");return;}
        else if(e.isLeftClick()){if(QuestManager.ready(p,q)){if(!QuestManager.claim(p,q))p.sendMessage("§cKhông thể trả nhiệm vụ tại đây.");}else if(!QuestManager.accept(p,q))p.sendMessage("§7Kiểm tra điều kiện và tiến độ.");}
        QuestsGui.open(p,m.npc,m.page);
    }
    @EventHandler public void drag(InventoryDragEvent e){if(e.getView().getTopInventory().getHolder() instanceof QuestsGui.Menu)e.setCancelled(true);}
    @EventHandler public void quit(PlayerQuitEvent e){QuestManager.unload(e.getPlayer());}
    public static void markers(){
        Set<Marker> keep=new HashSet<>();
        Set<Integer> ids=new HashSet<>();for(var q:QuestManager.definitions()){if(q.start()>=0)ids.add(q.start());if(q.finish()>=0)ids.add(q.finish());}
        for(Player p:Bukkit.getOnlinePlayers()){
            if(!king.rpgtest.PlayerData.PlayerDataManager.canReceiveRpgExp(p))continue;
            for(int id:ids){
                var npc=CitizensAPI.getNPCRegistry().getById(id);if(npc==null||!npc.isSpawned())continue;
                Entity entity=npc.getEntity();if(entity==null||!entity.getWorld().equals(p.getWorld())||entity.getLocation().distanceSquared(p.getLocation())>1024)continue;
                String text=null;int priority=0;
                for(var q:QuestManager.definitions()){
                    String s=QuestManager.status(p,q);String candidate=null;int rank=0;
                    if(q.finish()==id&&QuestManager.ready(p,q)){candidate="§a?";rank=5;}
                    else if(q.start()==id&&s.equals("NEW")&&QuestManager.eligible(p,q)){candidate=q.type()==QuestManager.Type.DAILY?"§b!":"§e!";rank=4;}
                    else if((q.start()==id||q.finish()==id)&&s.equals("ACTIVE")){candidate="§7?";rank=3;}
                    else if(q.start()==id&&s.equals("NEW")&&q.type()!=QuestManager.Type.HIDDEN){candidate="§c!";rank=1;}
                    if(rank>priority){priority=rank;text=candidate;}
                }
                if(text==null)continue;Marker key=new Marker(p.getUniqueId(),id);keep.add(key);TextDisplay d=displays.get(key);
                Location at=entity.getLocation().add(0,entity.getHeight()+.7,0);
                if(d==null||!d.isValid()||!d.getWorld().equals(at.getWorld())){if(d!=null)d.remove();d=at.getWorld().spawn(at,TextDisplay.class,x->{x.setPersistent(false);x.setGravity(false);x.setVisibleByDefault(false);x.setBillboard(Display.Billboard.CENTER);x.setDefaultBackground(false);x.setBackgroundColor(Color.fromARGB(0,0,0,0));x.setTeleportDuration(2);x.addScoreboardTag("rpgtest_quest_marker");});displays.put(key,d);p.showEntity(Main.getPlugin(),d);}
                d.text(net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacySection().deserialize(text));d.teleport(at);
            }
        }
        displays.entrySet().removeIf(entry->{if(keep.contains(entry.getKey()))return false;entry.getValue().remove();return true;});
    }
    public static void clearMarkers(){displays.values().forEach(Entity::remove);displays.clear();}
}
