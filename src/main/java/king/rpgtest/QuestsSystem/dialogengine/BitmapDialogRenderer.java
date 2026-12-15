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

/**
 * Experimental bitmap backend. One composed header glyph strip, no overlapping
 * rows or spoofed click coordinates. Native ActionButtons remain authoritative.
 * Does not implement a screen-space shader or true inline hover.
 */
public final class BitmapDialogRenderer {
    private static final Key FONT=Key.key("rpgdialog","panel");
    private BitmapDialogRenderer(){}
    public static void show(Player p,DialogLayout layout,String token,int width,int top){
        Component header=Component.empty();
        // Each tile is 16px, with 1px negative advance cancelling vanilla glyph spacing.
        for(int i=0;i<16;i++){
            header=header.append(Component.text(String.valueOf((char)(0xE000+i)),NamedTextColor.WHITE).font(FONT));
            if(i<15)header=header.append(Component.text("\uE100").font(FONT));
        }
        Component body=Component.empty();
        for(int i=0;i<top;i++)body=body.append(Component.newline());
        for(var el:layout.elements()){
            if(el.kind()!=DialogLayout.Kind.TEXT||el.id().equals("npc")||el.value().isBlank())continue;
            body=body.append(Component.text(el.value(),el.id().equals("heading")?NamedTextColor.GOLD:NamedTextColor.WHITE)).append(Component.newline());
        }
        List<ActionButton> buttons=new ArrayList<>();
        for(var el:layout.choices()){
            Key key=Key.key("rpgquest","dialog/"+token+"/"+el.action().replace(':','/'));
            buttons.add(ActionButton.builder(Component.text("> "+el.value(),el.action().equals("close")?NamedTextColor.GRAY:NamedTextColor.YELLOW))
                .width(width).action(DialogAction.staticAction(ClickEvent.custom(key,BinaryTagHolder.binaryTagHolder("{}")))).build());
        }
        List<DialogBody> bodies=List.of(DialogBody.plainMessage(header,Math.max(272,width)),DialogBody.plainMessage(body,width));
        p.showDialog(Dialog.create(d->d.empty()
            .base(DialogBase.builder(Component.empty()).body(bodies).canCloseWithEscape(true).pause(false).afterAction(DialogBase.DialogAfterAction.NONE).build())
            .type(DialogType.multiAction(buttons,null,1))));
    }
}
