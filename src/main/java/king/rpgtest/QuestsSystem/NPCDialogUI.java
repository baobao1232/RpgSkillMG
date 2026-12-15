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
            row=row.append((pack?glyph("\uE020"):Component.text("█")).color(color));
        }return row;
    }
    private static Component packedPanel(int[] pixels,String heading,String text){
        List<String> lines=new ArrayList<>();lines.addAll(wrap(heading,226));lines.add("");lines.addAll(wrap(text,226));
        Component panel=Component.empty();
        int rows=Math.max(12,lines.size()+2);
        for(int i=0;i<rows;i++){
            int slice=i==0?0:i==rows-1?11:1+(i-1)%10;
            Component line=glyph(String.valueOf((char)(0xE000+slice))).append(space(-321));
            int cursor=0;
            if(i>=2&&i<10){line=line.append(space(14)).append(pixelRow(pixels,i-2,true));cursor=14+8*8;}
            if(i>=1&&i-1<lines.size()){
                String s=lines.get(i-1);line=line.append(space(94-cursor)).append(Component.text(s,i==1?NamedTextColor.GOLD:NamedTextColor.WHITE));cursor=94+width(s);
            }
            line=line.append(space(321-cursor));panel=panel.append(line);if(i+1<rows)panel=panel.append(Component.newline());
        }return panel;
    }
    private static Component plainPanel(int[] pixels,String heading,String text){
        List<String> lines=new ArrayList<>();lines.addAll(wrap(heading,200));lines.add("");lines.addAll(wrap(text,200));
        Component panel=Component.empty();int count=Math.max(8,lines.size());
        for(int i=0;i<count;i++){
            Component row=i<8?pixelRow(pixels,i,false):Component.text("        ");
            row=row.append(Component.text("   "));
            if(i<lines.size())row=row.append(Component.text(lines.get(i),i==0?NamedTextColor.GOLD:NamedTextColor.WHITE));
            panel=panel.append(row);if(i+1<count)panel=panel.append(Component.newline());
        }return panel;
    }
    public static void show(Player p,NPC npc,String heading,String text,String token,List<Button> buttons,YamlConfiguration layout,int[] pixels){
        boolean pack=layout.getBoolean("panel.enabled",false);
        Component panel=pack?packedPanel(pixels,heading,text):plainPanel(pixels,heading,text);
        List<DialogBody> body=List.of(DialogBody.plainMessage(panel,pack?340:320));
        List<ActionButton> actions=new ArrayList<>();
        List<Button> all=new ArrayList<>(buttons);all.add(new Button("Tạm biệt","close"));
        int columns=Math.min(all.size(),bound(layout,"buttons.columns",3,1,4));
        for(Button b:all){
            String label=b.label();String shortLabel=width(label)>105?label.substring(0,Math.min(label.length(),16))+"…":label;
            actions.add(ActionButton.builder(Component.text(shortLabel)).tooltip(Component.text(label)).width(bound(layout,"buttons.width",108,60,140)).action(DialogAction.staticAction(ClickEvent.runCommand("/rpg quest dialogue "+token+" "+b.action()))).build());
        }
        try{
            p.showDialog(Dialog.create(d->d.empty().base(DialogBase.builder(Component.text(" ")).body(body).canCloseWithEscape(true).afterAction(DialogBase.DialogAfterAction.NONE).build()).type(DialogType.multiAction(actions,null,columns))));
        }catch(RuntimeException|LinkageError ex){
            // Keep native dialogue available even when the V2 panel or action mode fails.
            king.rpgtest.Main.getPlugin().getLogger().warning("Quest dialog V2 failed, using native fallback: "+ex);
            ActionButton exit=ActionButton.builder(Component.text("Đóng")).width(104).build();
            p.showDialog(Dialog.create(d->d.empty().base(DialogBase.builder(Component.text(" ")).body(List.of(DialogBody.plainMessage(Component.text(heading+"\n\n"+text),220))).canCloseWithEscape(true).build()).type(DialogType.multiAction(actions,exit,columns))));
        }
    }
}
