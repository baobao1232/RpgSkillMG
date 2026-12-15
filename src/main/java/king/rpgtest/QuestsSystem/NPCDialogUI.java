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
    private static final Key FONT=Key.key("rpgquest:panel");
    private static final Key TEXT_FONT=Key.key("minecraft:default");
    private static Component glyph(String s){return Component.text(s).font(FONT).color(NamedTextColor.WHITE).decoration(TextDecoration.ITALIC,false);}
    private static Component space(int amount){
        Component c=Component.empty();while(amount!=0){int n=Math.max(-512,Math.min(512,amount));c=c.append(glyph(String.valueOf((char)(0xE400+n+512))));amount-=n;}return c;
    }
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
    private static Component pixelRow(int[] pixels,int y,boolean pack){
        Component row=Component.empty();for(int x=0;x<8;x++){
            TextColor color=TextColor.color(pixels[y*8+x]&0xffffff);
            row=row.append((pack?glyph("\uE020"):Component.text("█").font(TEXT_FONT)).color(color));
            if(pack)row=row.append(space(-1));
        }return row;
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
        if(line.action()!=null)c=c.clickEvent(ClickEvent.runCommand("/rpg quest dialogue "+token+" "+line.action())).hoverEvent(HoverEvent.showText(Component.text("Bấm để chọn",NamedTextColor.YELLOW).font(TEXT_FONT)));
        return c;
    }
    private static Component packedPanel(int[] pixels,List<Line> lines,String token){
        Component panel=Component.empty();
        int rows=Math.max(12,lines.size()+2);
        for(int i=0;i<rows;i++){
            int slice=i==0?0:i==rows-1?11:1+(i-1)%10;
            Component line=Component.empty().append(glyph(String.valueOf((char)(0xE000+slice)))).append(space(-321));
            int cursor=0;
            if(i>=2&&i<10){line=line.append(space(14)).append(pixelRow(pixels,i-2,true));cursor=70;}
            if(i>=1&&i-1<lines.size()){
                Line row=lines.get(i-1);line=line.append(space(94-cursor)).append(content(row,token));cursor=94+width(row.text());
            }
            line=line.append(space(321-cursor));panel=panel.append(line);if(i+1<rows)panel=panel.append(Component.newline());
        }
        return panel;
    }
    private static Component plainPanel(int[] pixels,List<Line> lines,String token){
        Component panel=Component.empty();int count=Math.max(8,lines.size());
        for(int i=0;i<count;i++){
            Component row=i<8?pixelRow(pixels,i,false):Component.text("                ").font(TEXT_FONT);
            row=row.append(Component.text("   ").font(TEXT_FONT));
            if(i<lines.size())row=row.append(content(lines.get(i),token));
            panel=panel.append(row);if(i+1<count)panel=panel.append(Component.newline());
        }
        return panel;
    }
    private static void showBody(Player p,Component panel,int width){
        // Dialog list permits zero registered dialogs. All interactive choices live in the body.
        p.showDialog(Dialog.create(d->d.empty()
            .base(DialogBase.builder(Component.text(" ").font(TEXT_FONT)).body(List.of(DialogBody.plainMessage(panel,width))).canCloseWithEscape(true).pause(false).afterAction(DialogBase.DialogAfterAction.NONE).build())
            .type(DialogType.dialogList(RegistrySet.valueSet(RegistryKey.DIALOG,List.<Dialog>of()),null,1,100))));
    }
    public static void show(Player p,NPC npc,String heading,String text,String token,List<Button> buttons,YamlConfiguration layout,int[] pixels){
        boolean pack=layout.getBoolean("panel.enabled",false);
        try{
            List<Line> rows=lines(heading,text,buttons,pack?210:190);
            showBody(p,pack?packedPanel(pixels,rows,token):plainPanel(pixels,rows,token),pack?340:320);
        }catch(RuntimeException|LinkageError ex){
            if(!pack)throw ex;
            king.rpgtest.Main.getPlugin().getLogger().warning("Quest PNG dialog failed; trying text-only native dialog: "+ex);
            showBody(p,plainPanel(pixels,lines(heading,text,buttons,190),token),320);
        }
    }
}
