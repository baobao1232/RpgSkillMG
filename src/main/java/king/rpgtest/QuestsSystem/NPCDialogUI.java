package king.rpgtest.QuestsSystem;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.citizensnpcs.api.npc.NPC;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import java.util.*;

/** Native Paper layout: item portrait with adjacent prose and a multi-action button grid. */
public final class NPCDialogUI {
    private NPCDialogUI(){}
    public record Button(String label,String action){}
    private static int bound(YamlConfiguration y,String path,int fallback,int min,int max){return Math.max(min,Math.min(max,y.getInt(path,fallback)));}
    public static void show(Player p,NPC npc,String heading,String text,String token,List<Button> buttons,YamlConfiguration layout){
        List<DialogBody> body=new ArrayList<>();
        if(layout.getBoolean("decoration.enabled",false)){
            String font=layout.getString("decoration.font","rpgquest:dialog");
            String glyph=layout.getString("decoration.glyph","\uE000");
            try{body.add(DialogBody.plainMessage(Component.text(glyph).font(Key.key(font)).color(NamedTextColor.WHITE)));}catch(IllegalArgumentException ignored){}
        }
        Component message=Component.text(heading,NamedTextColor.GOLD).append(Component.newline()).append(Component.newline()).append(Component.text(text,NamedTextColor.WHITE));
        body.add(DialogBody.item(NPCPortrait.create(npc),DialogBody.plainMessage(message,bound(layout,"text.width",220,1,1024)),false,false,bound(layout,"portrait.width",80,1,256),bound(layout,"portrait.height",80,1,256)));
        List<ActionButton> actions=new ArrayList<>();
        for(Button b:buttons)actions.add(ActionButton.builder(Component.text(b.label())).width(bound(layout,"buttons.width",104,1,1024)).action(DialogAction.staticAction(ClickEvent.runCommand("/rpg quest dialogue "+token+" "+b.action()))).build());
        ActionButton exit=ActionButton.builder(Component.text("Tạm biệt")).width(bound(layout,"buttons.width",104,1,1024)).build();
        p.showDialog(Dialog.create(d->d.empty().base(DialogBase.builder(Component.text(npc.getName(),NamedTextColor.GOLD)).body(body).canCloseWithEscape(true).build()).type(DialogType.multiAction(actions,exit,bound(layout,"buttons.columns",3,1,4)))));
    }
}
