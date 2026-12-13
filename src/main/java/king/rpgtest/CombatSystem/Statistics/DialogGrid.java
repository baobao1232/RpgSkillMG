package king.rpgtest.CombatSystem.Statistics;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import java.util.*;

/** Native multiAction grid. Tiles are real buttons, not arbitrary body widgets. */
final class DialogGrid {
    private final List<ActionButton> cells=new ArrayList<>();
    private final List<DialogBody> body=new ArrayList<>();
    void header(Component text){body.add(DialogBody.plainMessage(text));}
    void cell(String label,String value,NamedTextColor color,String detail,String route){
        Component title=Component.text(label+" ",NamedTextColor.GRAY).append(Component.text(value,color));
        cells.add(ActionButton.builder(title).width(124).tooltip(Component.text(detail))
            .action(DialogAction.staticAction(ClickEvent.runCommand("/rpg combat "+route))).build());
    }
    void nav(String title,String route){cell(title,"",NamedTextColor.WHITE,title,route);}
    void show(Player p,String title){
        ActionButton exit=ActionButton.builder(Component.text("Đóng")).width(124).build();
        p.showDialog(Dialog.create(b->b.empty().base(DialogBase.builder(Component.text(title,NamedTextColor.GOLD))
            .body(body).canCloseWithEscape(true).build()).type(DialogType.multiAction(cells,exit,3))));
    }
}
