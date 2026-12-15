package king.rpgtest.QuestsSystem;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.citizensnpcs.api.npc.NPC;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import java.util.*;

/** One native text body. No overlapping glyphs, per-row widgets, skulls or forced resource pack. */
public final class NPCDialogUI {
    private NPCDialogUI(){}
    public record Button(String label,String action){}
    private static final Key TEXT=Key.key("minecraft:default");
    private static Component text(String s,NamedTextColor color){
        return Component.text(s,color).font(TEXT).decoration(TextDecoration.ITALIC,false);
    }
    public static void show(Player p,NPC npc,String heading,String message,String token,List<Button> buttons,YamlConfiguration layout,int[] ignored){
        if(QuestDialogBackends.show(p,npc,heading,message,token,buttons))return;
        int panelWidth=Math.max(160,Math.min(360,layout.getInt("text.width",300)));
        int topPadding=Math.max(0,Math.min(4,layout.getInt("text.top-padding",2)));
        Component body=Component.empty();
        for(int i=0;i<topPadding;i++)body=body.append(Component.newline());
        if(!heading.isBlank())body=body.append(text(heading,NamedTextColor.GOLD)).append(Component.newline()).append(Component.newline());
        body=body.append(text(message,NamedTextColor.WHITE)).append(Component.newline()).append(Component.newline());
        List<Button> choices=new ArrayList<>(buttons);choices.add(new Button("Rời đi","close"));
        List<ActionButton> actions=new ArrayList<>();
        int buttonWidth=Math.max(100,Math.min(360,layout.getInt("text-buttons.width",panelWidth)));
        for(Button choice:choices){
            var key=Key.key("rpgquest","dialog/"+token+"/"+choice.action().replace(':','/'));
            actions.add(ActionButton.builder(text("> "+choice.label(),choice.action().equals("close")?NamedTextColor.GRAY:NamedTextColor.YELLOW))
                .width(buttonWidth)
                .action(DialogAction.staticAction(ClickEvent.custom(key,BinaryTagHolder.binaryTagHolder("{}")))).build());
        }
        List<DialogBody> content=List.of(DialogBody.plainMessage(body,panelWidth));
        p.showDialog(Dialog.create(d->d.empty()
            .base(DialogBase.builder(Component.empty()).body(content).canCloseWithEscape(true).pause(false).afterAction(DialogBase.DialogAfterAction.NONE).build())
            .type(DialogType.multiAction(actions,null,1))));
    }
}
