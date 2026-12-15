package king.rpgtest.QuestsSystem.dialogengine;

import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import java.util.*;

/** All choices use native hitboxes and the existing server-side session validation. */
public final class DialogueActions {
    private DialogueActions(){}
    public static List<ActionButton> build(DialogLayout layout,String token,int width){
        List<ActionButton> actions=new ArrayList<>();
        for(var el:layout.choices()){
            Key key=Key.key("rpgquest","dialog/"+token+"/"+el.action().replace(':','/'));
            actions.add(ActionButton.builder(Component.text("> "+el.value(),el.action().equals("close")?NamedTextColor.GRAY:NamedTextColor.YELLOW))
                .width(width).action(DialogAction.staticAction(ClickEvent.custom(key,BinaryTagHolder.binaryTagHolder("{}")))).build());
        }
        return actions;
    }
}
