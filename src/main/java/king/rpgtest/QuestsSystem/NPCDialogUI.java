package king.rpgtest.QuestsSystem;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.set.RegistrySet;
import io.papermc.paper.registry.data.dialog.DialogBase;
import net.kyori.adventure.text.event.HoverEvent;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.*;
import net.citizensnpcs.api.npc.NPC;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import java.util.*;

public final class NPCDialogUI {
    private NPCDialogUI(){}
    public record Button(String label,String action){}
    private static int bound(YamlConfiguration y,String path,int fallback,int min,int max){return Math.max(min,Math.min(max,y.getInt(path,fallback)));}
    private static final Key FONT=Key.key("rpgquest:frame");
    private static final Key TEXT_FONT=Key.key("minecraft:default");
    private static Component glyph(String s){return Component.text(s).font(FONT).color(NamedTextColor.WHITE).decoration(TextDecoration.ITALIC,false);}
    private static int width(String s){
        int n=0;for(int cp:s.codePoints().toArray()){
            n+=cp==' '?4:"il.,:;!|'".indexOf(cp)>=0?2:"It[]()".indexOf(cp)>=0?4:cp=='f'||cp=='k'?5:6;
        }return n;
    }
    private static List<String> wrap(String s,int max){
        List<String> rows=new ArrayList<>();
        for(String paragraph:s.split("\\R",-1)){
            StringBuilder line=new StringBuilder();
            for(String word:paragraph.split(" ")){
                if(line.length()>0&&width(line+" "+word)>max){rows.add(line.toString());line.setLength(0);}
                if(line.length()>0)line.append(' ');
                for(int cp:word.codePoints().toArray()){String ch=new String(Character.toChars(cp));if(line.length()>0&&width(line+ch)>max){rows.add(line.toString());line.setLength(0);}line.append(ch);}
            }rows.add(line.toString());
        }return rows;
    }
    private record Line(String text,NamedTextColor color,String action){}
    private static List<Line> lines(String heading,String text,List<Button> buttons,int max){
        List<Line> lines=new ArrayList<>();
        if(!heading.isBlank()){for(String row:wrap(heading,max))lines.add(new Line(row,NamedTextColor.GOLD,null));lines.add(new Line("",NamedTextColor.WHITE,null));}
        for(String row:wrap(text,max))lines.add(new Line(row,NamedTextColor.WHITE,null));
        lines.add(new Line("",NamedTextColor.WHITE,null));
        List<Button> choices=new ArrayList<>(buttons);choices.add(new Button("Rời đi","close"));
        for(Button choice:choices){
            boolean first=true;
            for(String row:wrap(choice.label(),max-14)){
                lines.add(new Line((first?"> ":"  ")+row,choice.action().equals("close")?NamedTextColor.GRAY:NamedTextColor.YELLOW,choice.action()));
                first=false;
            }
        }
        return lines;
    }
    private static Component content(Line line,String token){
        Component c=Component.text(line.text(),line.color()).font(TEXT_FONT).decoration(TextDecoration.ITALIC,false).decoration(TextDecoration.BOLD,false);
        if(line.action()!=null)c=c.clickEvent(ClickEvent.custom(Key.key("rpgquest","dialog/"+token+"/"+line.action().replace(':','/')),net.kyori.adventure.nbt.api.BinaryTagHolder.binaryTagHolder("{}"))).hoverEvent(HoverEvent.showText(Component.text("Bấm để chọn",NamedTextColor.YELLOW).font(TEXT_FONT)));
        return c;
    }
    private static final int COLS=20;
    private static Component frameRow(int row,int from,int to){
        Component c=Component.empty();for(int x=from;x<to;x++)c=c.append(glyph(String.valueOf((char)(0xE100+row*COLS+x))));return c;
    }
    private static void showBody(Player p,List<DialogBody> body){
        p.showDialog(Dialog.create(d->d.empty()
            .base(DialogBase.builder(Component.text(" ").font(TEXT_FONT)).body(body).canCloseWithEscape(true).pause(false).afterAction(DialogBase.DialogAfterAction.NONE).build())
            .type(DialogType.dialogList(RegistrySet.valueSet(RegistryKey.DIALOG,List.<Dialog>of()),null,1,100))));
    }
    public static void show(Player p,NPC npc,String heading,String text,String token,List<Button> buttons,YamlConfiguration layout,int[] ignored){
        boolean pack=layout.getBoolean("panel.enabled",false);
        List<DialogBody> body=new ArrayList<>();
        List<Line> rows=lines(heading,text,buttons,180);
        if(pack){
            body.add(DialogBody.plainMessage(frameRow(0,0,COLS),340));
            int count=Math.max(10,rows.size());
            for(int i=0;i<count;i++){
                int slice=1+Math.min(i,9);
                Component row=Component.empty().append(frameRow(slice,0,5));
                if(i<rows.size())row=row.append(Component.text(" ").font(TEXT_FONT)).append(content(rows.get(i),token));
                body.add(DialogBody.plainMessage(row,340));
            }
            body.add(DialogBody.plainMessage(frameRow(11,0,COLS),340));
        }else{
            for(Line row:rows)body.add(DialogBody.plainMessage(content(row,token),280));
        }
        showBody(p,body);
    }
}
