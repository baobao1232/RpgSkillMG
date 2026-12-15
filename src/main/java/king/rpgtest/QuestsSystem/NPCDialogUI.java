package king.rpgtest.QuestsSystem;

import king.rpgtest.Main;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.citizensnpcs.api.npc.NPC;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import java.util.*;
import java.util.function.Consumer;

/** Chat is the default. Optional GamelifeUI is loaded only when available. */
public final class NPCDialogUI {
    private NPCDialogUI(){}
    public record Button(String label,String action){}
    private static Plugin engine(){Plugin p=Bukkit.getPluginManager().getPlugin("GamelifeUI");return p!=null&&p.isEnabled()?p:null;}
    public static void show(Player p,NPC npc,String heading,String message,String token,List<Button> buttons){
        Plugin ui=engine();
        if(ui!=null){
            try{
                Class<?> choice=Class.forName(ui.getClass().getName()+"$Choice",true,ui.getClass().getClassLoader());
                var constructor=choice.getConstructor(String.class,String.class);
                List<Object> rows=new ArrayList<>();
                Map<String,String> actions=new HashMap<>();
                for(int i=0;i<buttons.size();i++){
                    Button b=buttons.get(i);String id="choice_"+i;
                    rows.add(constructor.newInstance(b.label(),id));actions.put(id,b.action());
                }
                Consumer<String> callback=id->{String action=actions.get(id);if(action!=null)NPCDialogManager.command(p,new String[]{"quest","dialogue",token,action});};
                ui.getClass().getMethod("open",Plugin.class,Player.class,String.class,String.class,String.class,List.class,Consumer.class)
                    .invoke(ui,Main.getPlugin(),p,npc.getName(),heading,message,rows,callback);
                return;
            }catch(ReflectiveOperationException|RuntimeException|LinkageError ex){
                Main.getPlugin().getLogger().warning("GamelifeUI unavailable; using chat: "+ex);
            }
        }
        p.sendMessage(Component.text("──── "+npc.getName()+" ────",NamedTextColor.GOLD));
        if(!heading.isBlank())p.sendMessage(Component.text(heading,NamedTextColor.YELLOW));
        p.sendMessage(Component.text(message,NamedTextColor.WHITE));
        List<Button> choices=new ArrayList<>(buttons);choices.add(new Button("Rời đi","close"));
        for(Button b:choices){
            p.sendMessage(Component.text("  » "+b.label(),b.action().equals("close")?NamedTextColor.GRAY:NamedTextColor.YELLOW)
                .clickEvent(ClickEvent.runCommand("/rpg quest dialogue "+token+" "+b.action()))
                .hoverEvent(HoverEvent.showText(Component.text("Bấm để chọn",NamedTextColor.WHITE))));
        }
    }
    public static void close(Player p){
        Plugin ui=engine();if(ui==null)return;
        try{ui.getClass().getMethod("close",Plugin.class,Player.class).invoke(ui,Main.getPlugin(),p);}
        catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
    }
}
