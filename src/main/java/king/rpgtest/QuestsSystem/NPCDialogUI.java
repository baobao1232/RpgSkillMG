package king.rpgtest.QuestsSystem;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.set.RegistrySet;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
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
    // Native plain messages are centered by the client. Pad logical rows on the
    // right to equal approximate vanilla font widths, without any custom glyphs.
    private record Row(String value,NamedTextColor color,Button choice){}
    private static int glyphWidth(int cp){
        if(cp==' '||cp==0xA0)return 4;
        if(cp=='i'||cp=='!'||cp=='.'||cp==','||cp==':'||cp==';'||cp=='|'||cp=='\'')return 2;
        if(cp=='l')return 3;
        if(cp=='I'||cp=='['||cp==']'||cp=='t'||cp=='"'||cp=='('||cp==')')return 4;
        if(cp=='f'||cp=='k'||cp=='<'||cp=='>')return 5;
        if(Character.getType(cp)==Character.NON_SPACING_MARK)return 0;
        return cp<128?6:8;
    }
    private static int width(String value){return value.codePoints().map(NPCDialogUI::glyphWidth).sum();}
    private static List<String> wrap(String value,int limit){
        List<String> out=new ArrayList<>();
        for(String paragraph:value.split("\\R",-1)){
            StringBuilder line=new StringBuilder();
            for(String word:paragraph.split(" +")){
                if(line.length()>0&&width(line+" "+word)>limit){out.add(line.toString());line.setLength(0);}
                if(line.length()>0)line.append(' ');
                for(int cp:word.codePoints().toArray()){
                    if(line.length()>0&&width(line.toString())+glyphWidth(cp)>limit){out.add(line.toString());line.setLength(0);}
                    line.appendCodePoint(cp);
                }
            }
            out.add(line.toString());
        }
        return out;
    }
    private static void addRows(List<Row> rows,String value,NamedTextColor color,Button choice,int limit){
        for(String line:wrap(value,limit))rows.add(new Row(line,color,choice));
    }
    public static void show(Player p,NPC npc,String heading,String message,String token,List<Button> buttons,YamlConfiguration layout,int[] ignored){
        int panelWidth=Math.max(120,Math.min(300,layout.getInt("text.width",240)));
        boolean left=layout.getBoolean("text.approximate-left-align",true);
        int limit=panelWidth-24;
        List<Row> rows=new ArrayList<>();
        if(!heading.isBlank()){
            addRows(rows,heading,NamedTextColor.GOLD,null,limit);
            rows.add(new Row("",NamedTextColor.WHITE,null));
        }
        addRows(rows,message,NamedTextColor.WHITE,null,limit);
        rows.add(new Row("",NamedTextColor.WHITE,null));
        List<Button> choices=new ArrayList<>(buttons);choices.add(new Button("Rời đi","close"));
        for(Button choice:choices)addRows(rows,"> "+choice.label(),choice.action().equals("close")?NamedTextColor.GRAY:NamedTextColor.YELLOW,choice,limit);
        int max=rows.stream().mapToInt(row->width(row.value())).max().orElse(0);
        int topPadding=Math.max(0,Math.min(8,layout.getInt("text.top-padding",3)));
        Component body=Component.empty();
        for(int i=0;i<topPadding;i++)body=body.append(text("\u00a0",NamedTextColor.WHITE)).append(Component.newline());
        for(int i=0;i<rows.size();i++){
            Row row=rows.get(i);
            Component line=text(row.value(),row.color());
            Button choice=row.choice();
            if(choice!=null){
                var key=Key.key("rpgquest","dialog/"+token+"/"+choice.action().replace(':','/'));
                line=line.decoration(TextDecoration.UNDERLINED,true)
                    .clickEvent(ClickEvent.custom(key,BinaryTagHolder.binaryTagHolder("{}")))
                    .hoverEvent(HoverEvent.showText(text(choice.label(),NamedTextColor.GOLD)
                        .append(Component.newline()).append(text("Nhấn chuột trái để chọn",NamedTextColor.GRAY))));
            }
            body=body.append(line);
            if(left&&!row.value().isEmpty()){
                int pad=Math.max(0,(max-width(row.value())+2)/4);
                // Padding is a separate non-interactive component.
                if(pad>0)body=body.append(text("\u00a0".repeat(pad),NamedTextColor.WHITE).decoration(TextDecoration.UNDERLINED,false));
            }
            if(i+1<rows.size())body=body.append(Component.newline());
        }
        List<DialogBody> content=List.of(DialogBody.plainMessage(body,panelWidth));
        p.showDialog(Dialog.create(d->d.empty()
            .base(DialogBase.builder(Component.empty()).body(content).canCloseWithEscape(true).pause(false).afterAction(DialogBase.DialogAfterAction.NONE).build())
            .type(DialogType.dialogList(RegistrySet.valueSet(RegistryKey.DIALOG,List.<Dialog>of()),null,1,100))));
    }
}
