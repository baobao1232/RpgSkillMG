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
import static king.rpgtest.CombatSystem.Statistics.CombatStatistics.*;

public final class CombatDialog {
    private static ActionButton button(String title,String page){
        return ActionButton.builder(Component.text(title)).width(140)
            .action(DialogAction.staticAction(ClickEvent.runCommand("/rpg combat "+page))).build();
    }
    private static void line(List<DialogBody> body,String label,String value,NamedTextColor color){
        body.add(DialogBody.plainMessage(Component.text(label+"  ",NamedTextColor.GRAY).append(Component.text(value,color))));
    }
    public static void open(Player p,String page){
        List<DialogBody> body=new ArrayList<>();
        Session s=report(p);
        if(page.equals("party")){
            body.add(DialogBody.plainMessage(Component.text("Phiên gần nhất của từng thành viên (không phải cùng một Boss)",NamedTextColor.GRAY)));
            for(Player member:party(p)){Session r=report(member);if(r!=null)line(body,r.name+" • "+r.job,"DMG "+fmt(r.total.damage)+" | Heal "+fmt(r.total.healing),NamedTextColor.GOLD);}
        }else if(page.equals("history")){
            for(Session r:history(p))line(body,r.name+" • "+fmt(r.seconds())+"s","DMG "+fmt(r.total.damage)+" | Heal "+fmt(r.total.healing),NamedTextColor.GOLD);
            if(body.isEmpty())body.add(DialogBody.plainMessage(Component.text("Chưa có phiên đã kết thúc.")));
        }else if(s==null){
            body.add(DialogBody.plainMessage(Component.text("Chưa có dữ liệu chiến đấu. Hãy thử đánh hình nhân.")));
        }else{
            line(body,s.name,s.job+" • "+fmt(s.seconds())+"s",NamedTextColor.YELLOW);
            Totals t=s.total;
            if(page.equals("skills")){
                body.add(DialogBody.plainMessage(Component.text("Cast theo tên; hit legacy chưa gắn tên được nhóm riêng.",NamedTextColor.GRAY)));
                s.skills.entrySet().stream().sorted((a,b)->Double.compare(b.getValue().damage,a.getValue().damage)).limit(24).forEach(e->{
                    Totals v=e.getValue();line(body,e.getKey(),"DMG "+fmt(v.damage)+" | Hit "+v.hits+" | Cast "+v.casts,NamedTextColor.GOLD);
                });
            }else{
                line(body,"Tổng sát thương",fmt(t.damage),NamedTextColor.GOLD);
                line(body,"DPS / Đòn cao nhất",fmt(t.damage/s.seconds())+" / "+fmt(t.peak),NamedTextColor.YELLOW);
                line(body,"Hồi máu / HPS",fmt(t.healing)+" / "+fmt(t.healing/s.seconds()),NamedTextColor.GREEN);
                line(body,"Overheal",fmt(t.overheal),NamedTextColor.GREEN);
                line(body,"Sát thương nhận",fmt(t.taken),NamedTextColor.RED);
                line(body,"Chí mạng / Trượt",t.crits+" / "+t.misses+" (hit "+t.hits+")",NamedTextColor.YELLOW);
                line(body,"Mana dùng / hồi",fmt(t.manaUsed)+" / "+fmt(t.manaRestored),NamedTextColor.AQUA);
                line(body,"Threat / Pet damage",fmt(t.threat)+" / "+fmt(t.pet),NamedTextColor.LIGHT_PURPLE);
                line(body,"Cast hoàn tất",Long.toString(t.casts),NamedTextColor.WHITE);
            }
        }
        List<ActionButton> buttons=List.of(button("Tổng quan","stats"),button("Kỹ năng","skills"),button("Tổ đội","party"),button("Lịch sử","history"),button("Làm mới",page));
        p.showDialog(Dialog.create(b->b.empty().base(DialogBase.builder(Component.text("THỐNG KÊ CHIẾN ĐẤU",NamedTextColor.GOLD)).body(body).canCloseWithEscape(true).build()).type(DialogType.multiAction(buttons,null,2))));
    }
}
