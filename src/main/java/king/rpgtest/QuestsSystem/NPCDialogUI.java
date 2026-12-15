package king.rpgtest.QuestsSystem;
import king.rpgtest.QuestsSystem.dialogengine.*;
import net.citizensnpcs.api.npc.NPC;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import java.util.*;

public final class NPCDialogUI {
    private NPCDialogUI(){}
    public record Button(String label,String action){}
    public static void show(Player p,NPC npc,String heading,String message,String token,List<Button> buttons,YamlConfiguration config,int[] ignored){
        int width=Math.max(160,Math.min(360,config.getInt("text.width",300)));
        int top=Math.max(0,Math.min(4,config.getInt("text.top-padding",2)));
        List<QuestLayout.Choice> choices=new ArrayList<>();
        for(Button b:buttons)choices.add(new QuestLayout.Choice(b.label(),b.action()));
        choices.add(new QuestLayout.Choice("Rời đi","close"));
        DialogLayout layout=QuestLayout.create(npc.getName(),heading,message,choices,config.getInt("canvas.width",360),config.getInt("canvas.top",12));
        if(config.getBoolean("canvas.experimental-panel",false)){
            CanvasDialogRenderer.show(p,layout,token,width,top);
        }else if(config.getBoolean("canvas.experimental-bitmap",false)){
            BitmapDialogRenderer.show(p,layout,token,width,top);
        }else{
            NativeDialogRenderer.show(p,layout,token,width,top);
        }
    }
}
