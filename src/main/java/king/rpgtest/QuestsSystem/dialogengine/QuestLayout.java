package king.rpgtest.QuestsSystem.dialogengine;
import java.util.*;
import static king.rpgtest.QuestsSystem.dialogengine.DialogLayout.Kind.*;

/** Pure layout model, independent of Bukkit, fonts, packets and GameUI. */
public final class QuestLayout {
    public record Choice(String label,String action){}
    private QuestLayout(){}
    public static DialogLayout create(String npc,String heading,String message,List<Choice> choices,int width,int top){
        width=Math.max(240,Math.min(480,width));top=Math.max(0,Math.min(48,top));
        int x=92,right=width-x-12;
        int first=top+84,height=Math.max(top+120,first+choices.size()*18+12);
        List<DialogLayout.Element> e=new ArrayList<>();
        e.add(new DialogLayout.Element("background",BACKGROUND,0,0,width,height,0,"background.png",null));
        e.add(new DialogLayout.Element("portrait",PORTRAIT,12,top+12,68,68,1,"portrait.png",null));
        e.add(new DialogLayout.Element("npc",TEXT,12,top+82,68,24,2,npc,null));
        e.add(new DialogLayout.Element("heading",TEXT,x,top+8,right,14,2,heading,null));
        e.add(new DialogLayout.Element("message",TEXT,x,top+25,right,55,2,message,null));
        for(int i=0;i<choices.size();i++){
            Choice c=choices.get(i);
            e.add(new DialogLayout.Element("choice_"+i,CHOICE,x,first+i*18,right,16,3,c.label(),c.action()));
        }
        return new DialogLayout(width,height,e);
    }
}
