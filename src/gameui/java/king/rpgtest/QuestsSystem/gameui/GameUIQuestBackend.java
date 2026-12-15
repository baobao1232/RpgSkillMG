package king.rpgtest.QuestsSystem.gameui;

import dev.hexacore.gameui.api.GameUIApiProvider;
import dev.hexacore.gameui.api.click.ClickContext;
import dev.hexacore.gameui.api.dialog.AbstractDialogGui;
import dev.hexacore.gameui.api.dialog.layout.DialogLayout;
import dev.hexacore.gameui.api.dialog.part.HoverStyle;
import dev.hexacore.gameui.api.dialog.part.RectElementPart;
import dev.hexacore.gameui.api.event.GameUILoadedEvent;
import dev.hexacore.gameui.api.event.GuiCloseEvent;
import dev.hexacore.gameui.api.model.gui.GuiType;
import dev.hexacore.gameui.api.model.other.ClickType;
import dev.hexacore.gameui.api.model.other.WidthAlignment;
import dev.hexacore.gameui.api.model.other.HeightAlignment;
import dev.hexacore.gameui.api.model.part.ImageElementPart;
import dev.hexacore.gameui.api.model.part.TextElementPart;
import king.rpgtest.Main;
import king.rpgtest.QuestsSystem.NPCDialogManager;
import king.rpgtest.QuestsSystem.NPCDialogUI;
import king.rpgtest.QuestsSystem.QuestDialogBackend;
import net.citizensnpcs.api.npc.NPC;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.event.*;
import java.util.*;

/** Uses the supplied GameUI public API, not copied implementation/shaders. */
public final class GameUIQuestBackend implements QuestDialogBackend,Listener {
    private enum Type implements GuiType { NPC_QUEST_DIALOG }
    private static final int ROWS=10;
    private final Map<UUID,QuestView> opened=new HashMap<>();
    private DialogLayout layout;
    private boolean running;
    private YamlConfiguration config;
    private boolean registered(){
        var api=GameUIApiProvider.find().orElse(null);
        if(api==null||layout==null)return false;
        return api.getGuiApi().isRegistered(layout);
    }
    @Override public void start(YamlConfiguration config){
        this.config=config;running=true;
        layout=makeLayout();
        Bukkit.getPluginManager().registerEvents(this,Main.getPlugin());
        register();
    }
    private void register(){
        if(!running||registered())return;
        var api=GameUIApiProvider.find().orElse(null);
        if(api!=null)api.getGuiApi().register(layout);
    }
    @EventHandler public void loaded(GameUILoadedEvent event){
        if(!running)return;
        try{register();}catch(RuntimeException|LinkageError ex){Main.getPlugin().getLogger().warning("GameUI layout registration: "+ex);}
    }
    private TextElementPart.TextElementPartBuilder<?,?> text(String id,float x,float y,int width,int height,int color){
        return TextElementPart.builder().id(id).text(" ").dynamic(true).spriteFont("minecraft")
            .x(x).y(y).width(width).height(height).layer(3).color(color).shadow(false)
            .widthAlignment(WidthAlignment.LEFT).heightAlignment(HeightAlignment.TOP)
            .textAlignment(TextDisplay.TextAlignment.LEFT);
    }
    private DialogLayout makeLayout(){
        // Layout is registered once, so GameUI can compile its pack. All content is per player.
        int w=440,h=280;
        var b=DialogLayout.builder(Main.getPlugin(),Type.NPC_QUEST_DIALOG)
            .title("").size(w,h).escapeCloses(true).closeButton("");
        b.add(RectElementPart.builder().id("frame").x(0).y(0).width(w).height(h)
            .widthAlignment(WidthAlignment.LEFT).heightAlignment(HeightAlignment.TOP)
            .color(0x856B45).opacity(255).layer(0).build());
        String background=config.getString("gameui.background-image","");
        if(background!=null&&!background.isBlank()){
            b.add(ImageElementPart.builder().id("background").sprite(background)
                .x(2).y(2).width(w-4).height(h-4).layer(1)
                .widthAlignment(WidthAlignment.LEFT).heightAlignment(HeightAlignment.TOP).build());
        }else{
            b.add(RectElementPart.builder().id("background").x(2).y(2).width(w-4).height(h-4)
                .widthAlignment(WidthAlignment.LEFT).heightAlignment(HeightAlignment.TOP)
                .color(0x211D19).opacity(235).layer(1).build());
        }
        String portrait=config.getString("gameui.portrait-image","");
        if(portrait!=null&&!portrait.isBlank()){
            b.add(ImageElementPart.builder().id("portrait").sprite(portrait)
                .x(12).y(15).width(100).height(100).layer(2)
                .widthAlignment(WidthAlignment.LEFT).heightAlignment(HeightAlignment.TOP).build());
        }else{
            b.add(RectElementPart.builder().id("portrait").x(12).y(15).width(100).height(100)
                .widthAlignment(WidthAlignment.LEFT).heightAlignment(HeightAlignment.TOP)
                .color(0x38302A).opacity(255).layer(2).build());
        }
        b.add(text("npc_name",12,122,100,30,0xE3BC6E).maxLines(2).build());
        b.add(text("heading",126,13,300,20,0xE3BC6E).maxLines(1).build());
        b.add(text("message",126,37,300,64,0xFFFFFF).maxLines(5).lineHeight(11).build());
        for(int i=0;i<ROWS;i++){
            b.add(text("choice_"+i,126,103+i*16,300,15,0xFFDC67)
                .maxLines(1).clickId("choice_"+i).clickCooldown(3).hideable(true)
                .startHidden(true).hover(HoverStyle.wash(0xFFFFFF,100)).build());
        }
        return b.build();
    }
    @Override public boolean show(Player p,NPC npc,String heading,String message,String token,List<NPCDialogUI.Button> choices){
        var api=GameUIApiProvider.find().orElse(null);
        if(!running||api==null||!api.isLoaded())return false;
        if(!registered())register();
        if(!registered())return false;
        List<NPCDialogUI.Button> rows=new ArrayList<>(choices);rows.add(new NPCDialogUI.Button("Rời đi","close"));
        if(rows.size()>ROWS)throw new IllegalArgumentException("Too many quest dialogue choices: "+rows.size());
        QuestView view=opened.get(p.getUniqueId());
        boolean reuse=view!=null&&view.isOpen()&&view.npcId==npc.getId();
        if(!reuse){
            close(p);view=new QuestView(p,npc.getId());opened.put(p.getUniqueId(),view);
        }
        view.apply(npc.getName(),heading,message,token,rows);
        if(reuse)view.update();else view.show();
        return true;
    }
    @Override public void close(Player p){
        QuestView view=opened.remove(p.getUniqueId());if(view!=null)view.close();
    }
    @Override public void shutdown(){
        running=false;
        List<QuestView> views=new ArrayList<>(opened.values());opened.clear();
        for(QuestView v:views)try{v.close();}catch(RuntimeException ignored){}
        HandlerList.unregisterAll(this);
    }
    private final class QuestView extends AbstractDialogGui {
        final int npcId;
        String token="";
        List<NPCDialogUI.Button> rows=List.of();
        long lastUpdate;
        QuestView(Player p,int npcId){super(p,layout);this.npcId=npcId;}
        void apply(String npcName,String heading,String message,String token,List<NPCDialogUI.Button> rows){
            this.token=token;this.rows=List.copyOf(rows);lastUpdate=System.nanoTime();
            setPlainText("npc_name",npcName);setPlainText("heading",heading);setPlainText("message",message);
            for(int i=0;i<ROWS;i++){
                String id="choice_"+i;boolean visible=i<rows.size();
                setPlainText(id,visible?"> "+rows.get(i).label():" ");
                setVisible(id,visible);
            }
        }
        @Override public void onClick(ClickContext context){
            if(context.getClickType()!=ClickType.LEFT)return;
            String id=context.getClickId();if(id==null||!id.startsWith("choice_"))return;
            int index;try{index=Integer.parseInt(id.substring(7));}catch(NumberFormatException ex){return;}
            // Ignore clicks queued immediately after the visible row mapping changes.
            if(index<0||index>=rows.size()||System.nanoTime()-lastUpdate<150_000_000L)return;
            String capturedToken=token,action=rows.get(index).action();
            Player p=getPlayer();
            Bukkit.getScheduler().runTask(Main.getPlugin(),()->{
                if(p.isOnline()&&opened.get(p.getUniqueId())==this&&isOpen()&&token.equals(capturedToken))
                    NPCDialogManager.command(p,new String[]{"quest","dialogue",capturedToken,action});
            });
        }
        @Override public void onClose(GuiCloseEvent.Reason reason){opened.remove(getPlayer().getUniqueId(),this);}
    }
}
