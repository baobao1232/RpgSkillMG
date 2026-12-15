package king.rpgtest.QuestsSystem;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.citizensnpcs.api.npc.NPC;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import java.util.*;

/** Minimal Paper fallback; custom UI engine development lives in GamelifeUI. */
public final class NPCDialogUI {
    private NPCDialogUI(){}
    public record Button(String label,String action){}
    public static void show(Player p,NPC npc,String heading,String message,String token,List<Button> buttons,YamlConfiguration config,int[] ignored){
        int width=Math.max(160,Math.min(360,config.getInt("text.width",300)));
        int top=Math.max(0,Math.min(4,config.getInt("text.top-padding",0)));
        Component body=Component.empty();
        for(int i=0;i<top;i++)body=body.append(Component.newline());
        if(!heading.isBlank())body=body.append(Component.text(heading,NamedTextColor.GOLD)).append(Component.newline());
        body=body.append(Component.text(message,NamedTextColor.WHITE));
        List<Button> choices=new ArrayList<>(buttons);choices.add(new Button("Rời đi","close"));
        List<ActionButton> actions=new ArrayList<>();
        for(Button choice:choices){
            Key key=Key.key("rpgquest","dialog/"+token+"/"+choice.action().replace(':','/'));
            actions.add(ActionButton.builder(Component.text("> "+choice.label(),choice.action().equals("close")?NamedTextColor.GRAY:NamedTextColor.YELLOW))
                .width(width).action(DialogAction.staticAction(ClickEvent.custom(key,BinaryTagHolder.binaryTagHolder("{}")))).build());
        }
        List<DialogBody> bodies=List.of(DialogBody.plainMessage(body,width));
        p.showDialog(Dialog.create(d->d.empty()
            .base(DialogBase.builder(Component.empty()).body(bodies).canCloseWithEscape(true).pause(false).afterAction(DialogBase.DialogAfterAction.NONE).build())
            .type(DialogType.multiAction(actions,null,1))));
    }
}
