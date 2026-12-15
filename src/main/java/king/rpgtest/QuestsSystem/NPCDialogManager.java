package king.rpgtest.QuestsSystem;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerDataManager;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.npc.NPC;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import java.io.File;
import java.util.*;

public final class NPCDialogManager {
    private static final Map<UUID,Session> sessions=new HashMap<>();
    private static final Map<UUID,UUID> opening=new HashMap<>();
    private record View(int npc,int character,String quest,String mode,int page,int listPage,String heading,String text,List<NPCDialogUI.Button> choices){}
    private static final Map<UUID,View> views=new HashMap<>();

    private static YamlConfiguration layout=new YamlConfiguration();
    private static File folder;
    private static final long TIMEOUT=120000;
    private record Session(int npc,int character,String quest,String mode,int page,int listPage,String token,long expires){}
    private NPCDialogManager(){}
    public static void start(){
        folder=new File(Main.getPlugin().getDataFolder(),"npc-dialogs");folder.mkdirs();
        File f=new File(Main.getPlugin().getDataFolder(),"dialog-layout.yml");
        if(!f.exists())Main.getPlugin().saveResource("dialog-layout.yml",false);
        layout=YamlConfiguration.loadConfiguration(f);
        try{
            king.rpgtest.QuestsSystem.dialogengine.DialogPack.build(Main.getPlugin().getDataFolder().toPath().resolve("dialog-engine"));
        }catch(java.io.IOException|RuntimeException ex){
            Main.getPlugin().getLogger().warning("Dialog engine asset pack: "+ex);
        }
        org.bukkit.Bukkit.getPluginManager().registerEvents(new org.bukkit.event.Listener(){
            @org.bukkit.event.EventHandler public void onDialogClick(io.papermc.paper.event.player.PlayerCustomClickEvent e){
                var key=e.getIdentifier();if(!key.namespace().equals("rpgquest")||!key.value().startsWith("dialog/"))return;
                if(!(e.getCommonConnection() instanceof io.papermc.paper.connection.PlayerGameConnection connection))return;
                String[] parts=key.value().split("/",4);if(parts.length<3)return;
                String action=parts[2]+(parts.length==4?":"+parts[3]:"");
                Player p=connection.getPlayer();org.bukkit.Bukkit.getScheduler().runTask(Main.getPlugin(),()->{if(p.isOnline())command(p,new String[]{"quest","dialogue",parts[1],action});});
            }
        },Main.getPlugin());
        org.bukkit.Bukkit.getScheduler().runTaskTimer(Main.getPlugin(),()->{sessions.entrySet().removeIf(e->e.getValue().expires()<System.currentTimeMillis());views.keySet().retainAll(sessions.keySet());},200L,200L);
    }
    public static void shutdown(){sessions.clear();opening.clear();views.clear();}
    public static void clear(Player p){sessions.remove(p.getUniqueId());opening.remove(p.getUniqueId());views.remove(p.getUniqueId());}
    public static boolean configured(int id){return folder!=null&&new File(folder,id+".yml").isFile();}
    public static List<String> npcPages(int id){if(folder==null)return List.of();return YamlConfiguration.loadConfiguration(new File(folder,id+".yml")).getStringList("dialog");}
    private static int character(Player p){var a=PlayerDataManager.getPlayerDataCache().get(p.getUniqueId());return a==null?-1:a.getLastCharacterSelect();}
    private static boolean valid(Player p,NPC npc){
        return PlayerDataManager.canReceiveRpgExp(p)&&!p.isDead()&&npc!=null&&npc.isSpawned()&&npc.getEntity()!=null&&npc.getEntity().isValid()&&!king.rpgtest.NPCSystem.CompanionAI.isBot(npc.getEntity())&&QuestManager.nearNpc(p,npc.getId());
    }
    public static boolean relevant(int id){
        return configured(id)||QuestManager.definitions().stream().anyMatch(q->q.start()==id||q.finish()==id||q.goals().stream().anyMatch(o->o.type()==QuestManager.Goal.TALK_NPC&&o.target().equals(Integer.toString(id))));
    }
    private static List<QuestManager.Quest> quests(Player p,int npc){
        return QuestManager.definitions().stream().filter(q->{
            String s=QuestManager.status(p,q);
            if(s.equals("NEW"))return q.start()==npc&&QuestManager.eligible(p,q);
            return s.equals("ACTIVE")&&(q.start()==npc||q.finish()==npc||QuestManager.activeGoals(p,q).stream().anyMatch(o->o.type()==QuestManager.Goal.TALK_NPC&&o.target().equals(Integer.toString(npc))));
        }).sorted(Comparator.<QuestManager.Quest>comparingInt(q->QuestManager.ready(p,q)&&q.finish()==npc?0:QuestManager.status(p,q).equals("NEW")?1:2).thenComparing(QuestManager.Quest::id)).toList();
    }
    public static void open(Player p,NPC npc){
        if(!valid(p,npc))return;
        clear(p);
        // Empty portrait slot until a replacement PNG is supplied.
        // Render immediately. Skin fetching is optional and never gates dialogue.
        render(p,npc,"","menu",0,0);
        Session initial=sessions.get(p.getUniqueId());
        if(initial==null)return;
    }
    private static String mode(Player p,QuestManager.Quest q,int npc){
        String s=QuestManager.status(p,q);
        if(s.equals("NEW")&&q.start()==npc&&QuestManager.eligible(p,q))return "offer";
        if(s.equals("ACTIVE"))return QuestManager.ready(p,q)&&q.finish()==npc?"complete":"progress";
        return "";
    }
    private static String progress(Player p,QuestManager.Quest q){
        List<String> rows=new ArrayList<>();for(var o:QuestManager.currentGoals(p,q))rows.add(o.label()+": "+QuestManager.progress(p,q,o)+"/"+o.amount());return String.join("\n",rows);
    }
    private static String replace(String text,Player p,NPC npc,QuestManager.Quest q){
        String result=text.replace("{player}",p.getName()).replace("{npc}",npc.getName());
        if(q==null)return result;
        return result.replace("{quest}",q.name()).replace("{level}",Integer.toString(q.level())).replace("{progress}",progress(p,q)).replace("{reward_exp}",Integer.toString(q.reward().exp())).replace("{reward_money}",Double.toString(q.reward().money()));
    }
    private static List<String> pages(Player p,NPC npc,QuestManager.Quest q,String mode){
        List<String> list=q==null?npcPages(npc.getId()):QuestManager.dialogPages(q.id(),mode);
        if(q!=null&&mode.equals("progress")){var st=QuestManager.currentStage(p,q);if(st!=null&&!st.dialogue().isEmpty())list=st.dialogue();}
        if(!list.isEmpty())return list;
        return List.of(switch(mode){
            case "offer"->q.description().isBlank()?"Ta có nhiệm vụ dành cho con.":q.description();
            case "progress"->"Hãy tiếp tục nhiệm vụ.\n\n{progress}";
            case "complete"->"Tốt lắm, con đã hoàn thành nhiệm vụ!\n\nEXP: {reward_exp}\nVàng: {reward_money}";
            default->"Chào {player}, ta có thể giúp gì cho con?";
        });
    }
    private static void render(Player p,NPC npc,String quest,String mode,int page,int listPage){
        if(!valid(p,npc)){clear(p);return;}
        List<NPCDialogUI.Button> buttons=new ArrayList<>();String heading="",text;
        if(mode.equals("menu")){
            var list=quests(p,npc.getId());int max=Math.max(0,(list.size()-1)/5);listPage=Math.max(0,Math.min(listPage,max));
            text=replace(npcPages(npc.getId()).stream().findFirst().orElse("Chào {player}! Ta có thể giúp gì cho con?"),p,npc,null);
            for(int i=listPage*5;i<Math.min(list.size(),listPage*5+5);i++){
                var q=list.get(i);String m=mode(p,q,npc.getId());buttons.add(new NPCDialogUI.Button((m.equals("complete")?"? ":m.equals("offer")?"! ":"• ")+q.name(),"select:"+q.id()));
            }
            if(listPage>0)buttons.add(new NPCDialogUI.Button("Trang trước","prevlist"));
            if(listPage<max)buttons.add(new NPCDialogUI.Button("Trang sau","nextlist"));
            buttons.add(new NPCDialogUI.Button("Nói chuyện","talk"));
        }else{
            var q=quest.isEmpty()?null:QuestManager.get(quest);
            if(!mode.equals("talk")&&(q==null||!mode.equals(mode(p,q,npc.getId())))){render(p,npc,"","menu",0,listPage);return;}
            List<String> pages=pages(p,npc,q,mode);page=Math.max(0,Math.min(page,pages.size()-1));
            heading=q==null?"Nói chuyện":q.name();
            text=replace(pages.get(page),p,npc,q)+(pages.size()>1?"\n\n"+(page+1)+"/"+pages.size():"");
            if(page>0)buttons.add(new NPCDialogUI.Button("Quay lại","prev"));
            if(page+1<pages.size())buttons.add(new NPCDialogUI.Button("Tiếp tục","next"));
            else if(mode.equals("offer"))buttons.add(new NPCDialogUI.Button("Nhận nhiệm vụ","accept"));
            else if(mode.equals("complete"))buttons.add(new NPCDialogUI.Button("Trả nhiệm vụ","claim"));
            else if(mode.equals("progress"))buttons.add(new NPCDialogUI.Button("Theo dõi","track"));
            if(!mode.equals("talk"))buttons.add(new NPCDialogUI.Button("Nói chuyện","talk"));
            buttons.add(new NPCDialogUI.Button("Quay về hội thoại","menu"));
        }
        View next=new View(npc.getId(),character(p),quest,mode,page,listPage,heading,text,List.copyOf(buttons));
        Session existing=sessions.get(p.getUniqueId());
        if(existing!=null&&existing.expires()>System.currentTimeMillis()&&next.equals(views.get(p.getUniqueId()))){
            sessions.put(p.getUniqueId(),new Session(existing.npc(),existing.character(),existing.quest(),existing.mode(),existing.page(),existing.listPage(),existing.token(),System.currentTimeMillis()+TIMEOUT));return;
        }
        views.put(p.getUniqueId(),next);
        String token=UUID.randomUUID().toString();
        sessions.put(p.getUniqueId(),new Session(npc.getId(),character(p),quest,mode,page,listPage,token,System.currentTimeMillis()+TIMEOUT));
        try{NPCDialogUI.show(p,npc,heading,text,token,buttons,layout,null);}catch(RuntimeException|LinkageError ex){clear(p);Main.getPlugin().getLogger().log(java.util.logging.Level.WARNING,"NPC dialog failed for NPC "+npc.getId(),ex);p.sendMessage("§cKhông thể mở hội thoại NPC. Hãy báo admin kiểm tra console.");}
    }
    public static void command(Player p,String[] args){
        if(args.length!=4)return;Session s=sessions.get(p.getUniqueId());if(s==null||!s.token.equals(args[2])||s.expires<System.currentTimeMillis()||s.character!=character(p)){p.sendMessage("§cPhiên hội thoại đã hết hạn.");return;}
        NPC npc=CitizensAPI.getNPCRegistry().getById(s.npc);if(!valid(p,npc)){clear(p);p.sendMessage("§cHãy đến gần NPC.");return;}
        String action=args[3];
        if(action.startsWith("select:")&&s.mode.equals("menu")){
            var q=QuestManager.get(action.substring(7));if(q!=null&&quests(p,s.npc).contains(q)){render(p,npc,q.id(),mode(p,q,s.npc),0,s.listPage);return;}
        }
        switch(action){
            case "close"->{clear(p);p.closeDialog();}
            case "talk"->render(p,npc,"","talk",0,s.listPage);
            case "menu"->render(p,npc,"","menu",0,s.listPage);
            case "prevlist"->render(p,npc,"","menu",0,s.listPage-1);
            case "nextlist"->render(p,npc,"","menu",0,s.listPage+1);
            case "next"->render(p,npc,s.quest,s.mode,s.page+1,s.listPage);
            case "prev"->render(p,npc,s.quest,s.mode,s.page-1,s.listPage);
            case "accept","claim","track"->{
                var q=QuestManager.get(s.quest);boolean ok=false;
                if(q!=null&&s.mode.equals(mode(p,q,s.npc))&&s.page==pages(p,npc,q,s.mode).size()-1){
                    if(action.equals("accept")&&s.mode.equals("offer"))ok=QuestManager.accept(p,q);
                    if(action.equals("claim")&&s.mode.equals("complete"))ok=QuestManager.claim(p,q);
                    if(action.equals("track")&&s.mode.equals("progress"))ok=QuestManager.track(p,q);
                }
                if(!ok){p.sendMessage("§cChưa thể thực hiện hành động.");render(p,npc,s.quest,s.mode,s.page,s.listPage);return;}
                if(action.equals("track")){sessions.put(p.getUniqueId(),new Session(s.npc(),s.character(),s.quest(),s.mode(),s.page(),s.listPage(),s.token(),System.currentTimeMillis()+TIMEOUT));return;}
                render(p,npc,"","menu",0,s.listPage);
            }
            default->render(p,npc,"","menu",0,s.listPage);
        }
    }
}
