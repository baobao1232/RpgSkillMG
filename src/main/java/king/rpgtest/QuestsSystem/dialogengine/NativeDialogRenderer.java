package king.rpgtest.QuestsSystem.dialogengine;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import java.util.*;

/** Native fallback: layout positions and images are NOT honored by this backend. */
public final class NativeDialogRenderer {
    private NativeDialogRenderer(){}
    public static void show(Player p,DialogLayout layout,String token,int width,int top){
        Component text=Component.empty();
        for(int i=0;i<top;i++)text=text.append(Component.newline());
        for(var e:layout.elements()){
            if(e.kind()!=DialogLayout.Kind.TEXT||e.id().equals("npc")||e.value().isBlank())continue;
            text=text.append(Component.text(e.value(),e.id().equals("heading")?NamedTextColor.GOLD:NamedTextColor.WHITE)).append(Component.newline());
        }
        List<ActionButton> actions=new ArrayList<>();
        for(var e:layout.choices()){
            Key key=Key.key("rpgquest","dialog/"+token+"/"+e.action().replace(':','/'));
            actions.add(ActionButton.builder(Component.text("> "+e.value(),e.action().equals("close")?NamedTextColor.GRAY:NamedTextColor.YELLOW))
                .width(width).action(DialogAction.staticAction(ClickEvent.custom(key,BinaryTagHolder.binaryTagHolder("{}")))).build());
        }
        List<DialogBody> bodies=List.of(DialogBody.plainMessage(text,width));
        p.showDialog(Dialog.create(d->d.empty()
            .base(DialogBase.builder(Component.empty()).body(bodies).canCloseWithEscape(true).pause(false).afterAction(DialogBase.DialogAfterAction.NONE).build())
            .type(DialogType.multiAction(actions,null,1))));
    }
}
