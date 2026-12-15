package king.rpgtest.QuestsSystem.dialogengine;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import java.util.*;

/** Optional art panel rendered by a single body; no global vanilla texture changes. */
public final class CanvasDialogRenderer {
    private CanvasDialogRenderer(){}
    public static void show(Player player,DialogLayout layout,String token,int width,int top){
        Component panel=Component.empty();
        for(int i=0;i<CanvasFont.ROWS;i++){
            if(i>0)panel=panel.append(Component.newline());
            panel=panel.append(CanvasFont.row(i));
        }
        Component text=Component.empty();
        for(int i=0;i<top;i++)text=text.append(Component.newline());
        for(var el:layout.elements()){
            if(el.kind()!=DialogLayout.Kind.TEXT||el.id().equals("npc")||el.value().isBlank())continue;
            text=text.append(Component.text(el.value(),el.id().equals("heading")?NamedTextColor.GOLD:NamedTextColor.WHITE)).append(Component.newline());
        }
        // Native layout controls the actual positioning. No glyphs are placed over buttons.
        List<DialogBody> bodies=List.of(DialogBody.plainMessage(panel,CanvasFont.WIDTH+8),DialogBody.plainMessage(text,width));
        var actions=DialogueActions.build(layout,token,width);
        player.showDialog(Dialog.create(d->d.empty()
            .base(DialogBase.builder(Component.empty()).body(bodies).canCloseWithEscape(true).pause(false).afterAction(DialogBase.DialogAfterAction.NONE).build())
            .type(DialogType.multiAction(actions,null,1))));
    }
}
