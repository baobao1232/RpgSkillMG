package king.rpgtest.CombatSystem.Statistics;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import java.util.*;
import static king.rpgtest.CombatSystem.Statistics.CombatStatistics.*;

public final class CombatDialog {
    private static final int PAGE_SIZE=9;
    private static final String[] METRICS={"damage","dps","peak","heal","hps","taken","crit","mana","threat"};
    private static void tile(DialogGrid g,String label,String value,NamedTextColor color,String key){
        g.cell(label,value,color,"Bấm để xem chi tiết "+label,"detail "+key);
    }
    private static void line(DialogGrid g,String label,String value,NamedTextColor color){
        g.header(Component.text(label+": ",NamedTextColor.GRAY).append(Component.text(value,color)));
    }
    private static List<Map.Entry<String,Totals>> skills(Session s){
        return s==null?List.of():s.skills.entrySet().stream().sorted(Comparator.<Map.Entry<String,Totals>>comparingDouble(e->e.getValue().damage).reversed().thenComparing(Map.Entry::getKey)).toList();
    }
    private static String compact(double n){return Math.abs(n)>=1000000?String.format(Locale.US,"%.2fM",n/1000000):Math.abs(n)>=1000?String.format(Locale.US,"%.1fk",n/1000):fmt(n);}
    private static String rate(long a,long b){return b==0?"0%":String.format(Locale.US,"%.1f%%",a*100.0/b);}
    private static void navigation(DialogGrid g){
        g.nav("Tổng quan","stats");g.nav("Kỹ năng","skills");g.nav("Tổ đội","party");
        g.nav("Lịch sử","history");g.nav("Báo cáo","report");g.nav("DPS bật/tắt","meter");
    }
    public static void open(Player p,String page){open(p,page,0,"");}
    public static void open(Player p,String page,int index,String detail){
        DialogGrid g=new DialogGrid();Session s=report(p);
        if(s!=null)g.header(Component.text(s.name+" • "+s.job+" • "+fmt(s.seconds())+"s",NamedTextColor.YELLOW));
        String title="THỐNG KÊ CHIẾN ĐẤU";
        if(page.equals("party")){
            title="TỔ ĐỘI";
            g.header(Component.text("Phiên gần nhất riêng từng thành viên.",NamedTextColor.GRAY));
            for(Player member:party(p)){Session r=report(member);if(r!=null)g.cell(r.name,compact(r.total.damage),NamedTextColor.GOLD,r.job+" | DMG "+fmt(r.total.damage)+" | Heal "+fmt(r.total.healing)+" | Taken "+fmt(r.total.taken),"party");}
        }else if(page.equals("history")){
            title="LỊCH SỬ";
            List<Session> rows=history(p);
            for(int i=0;i<rows.size();i++){Session r=rows.get(i);g.cell("#"+(i+1)+" "+fmt(r.seconds())+"s",compact(r.total.damage),NamedTextColor.GOLD,"DMG "+fmt(r.total.damage)+" | Heal "+fmt(r.total.healing),"session "+i);}
            if(rows.isEmpty())g.header(Component.text("Chưa có phiên đã kết thúc."));
        }else if(page.equals("session")){
            List<Session> rows=history(p);if(index>=0&&index<rows.size()){s=rows.get(index);title="PHIÊN #"+(index+1);summary(g,s);}else g.header(Component.text("Phiên không còn tồn tại."));
        }else if(s==null){
            g.header(Component.text("Chưa có dữ liệu. Hãy đánh hình nhân."));
        }else if(page.equals("skills")){
            title="THỐNG KÊ KỸ NĂNG";
            g.header(Component.text("Hit legacy chưa gắn tên được nhóm riêng.",NamedTextColor.GRAY));
            List<Map.Entry<String,Totals>> rows=skills(s);
            int max=Math.max(0,(rows.size()-1)/PAGE_SIZE),current=Math.max(0,Math.min(index,max));
            for(int i=current*PAGE_SIZE;i<Math.min(rows.size(),(current+1)*PAGE_SIZE);i++){
                var e=rows.get(i);Totals v=e.getValue();
                g.cell(e.getKey(),compact(v.damage),NamedTextColor.GOLD,"Hit "+v.hits+" | Cast "+v.casts+" | DMG "+fmt(v.damage),"skilldetail "+i);
            }
            if(rows.isEmpty())g.header(Component.text("Chưa có kỹ năng."));
            g.nav("Trang trước","skills "+Math.max(0,current-1));g.nav((current+1)+"/"+(max+1),"skills "+current);g.nav("Trang sau","skills "+Math.min(max,current+1));
        }else if(page.equals("skilldetail")){
            var rows=skills(s);title="CHI TIẾT KỸ NĂNG";
            if(index>=0&&index<rows.size()){
                var e=rows.get(index);Totals v=e.getValue();
                g.header(Component.text(e.getKey(),NamedTextColor.GOLD));
                line(g,"Sát thương",fmt(v.damage),NamedTextColor.GOLD);
                line(g,"Hit / Cast",v.hits+" / "+v.casts,NamedTextColor.YELLOW);
                line(g,"Trung bình / Cao nhất",fmt(v.damage/Math.max(1,v.hits))+" / "+fmt(v.peak),NamedTextColor.YELLOW);
                line(g,"Chí mạng / Trượt",v.crits+" / "+v.misses,NamedTextColor.YELLOW);
            }else g.header(Component.text("Kỹ năng không còn trong phiên."));
        }else if(page.equals("detail")){
            title="CHI TIẾT CHỈ SỐ";Totals t=s.total;
            switch(detail){
                case "damage","dps","peak" -> {line(g,"Sát thương",fmt(t.damage),NamedTextColor.GOLD);line(g,"DPS",fmt(t.damage/s.seconds()),NamedTextColor.GREEN);line(g,"Đòn cao nhất",fmt(t.peak),NamedTextColor.YELLOW);}
                case "heal","hps" -> {line(g,"Hồi máu",fmt(t.healing),NamedTextColor.GREEN);line(g,"HPS",fmt(t.healing/s.seconds()),NamedTextColor.GREEN);line(g,"Overheal",fmt(t.overheal),NamedTextColor.GRAY);}
                case "taken" -> line(g,"Sát thương nhận",fmt(t.taken),NamedTextColor.RED);
                case "crit" -> {line(g,"Chí mạng",rate(t.crits,t.hits),NamedTextColor.YELLOW);line(g,"Trượt",rate(t.misses,t.hits+t.misses),NamedTextColor.GRAY);line(g,"Hit / Cast",t.hits+" / "+t.casts,NamedTextColor.WHITE);}
                case "mana" -> {line(g,"Mana dùng",fmt(t.manaUsed),NamedTextColor.AQUA);line(g,"Mana hồi",fmt(t.manaRestored),NamedTextColor.AQUA);}
                case "threat" -> {line(g,"Threat",fmt(t.threat),NamedTextColor.LIGHT_PURPLE);line(g,"Pet damage",fmt(t.pet),NamedTextColor.GOLD);}
                default -> summary(g,s);
            }
        }else{
            Totals t=s.total;
            tile(g,"DMG",compact(t.damage),NamedTextColor.GOLD,"damage");
            tile(g,"DPS",compact(t.damage/s.seconds()),NamedTextColor.GREEN,"dps");
            tile(g,"Max hit",compact(t.peak),NamedTextColor.YELLOW,"peak");
            tile(g,"Heal",compact(t.healing),NamedTextColor.GREEN,"heal");
            tile(g,"HPS",compact(t.healing/s.seconds()),NamedTextColor.GREEN,"hps");
            tile(g,"Taken",compact(t.taken),NamedTextColor.RED,"taken");
            tile(g,"Crit",rate(t.crits,t.hits),NamedTextColor.YELLOW,"crit");
            tile(g,"Mana",compact(t.manaUsed),NamedTextColor.AQUA,"mana");
            tile(g,"Threat",compact(t.threat),NamedTextColor.LIGHT_PURPLE,"threat");
        }
        navigation(g);g.show(p,title);
    }
    private static void summary(DialogGrid g,Session s){
        Totals t=s.total;line(g,"Thời gian",fmt(s.seconds())+"s",NamedTextColor.WHITE);line(g,"DMG / DPS",fmt(t.damage)+" / "+fmt(t.damage/s.seconds()),NamedTextColor.GOLD);line(g,"Heal / HPS",fmt(t.healing)+" / "+fmt(t.healing/s.seconds()),NamedTextColor.GREEN);line(g,"Taken",fmt(t.taken),NamedTextColor.RED);line(g,"Mana dùng / hồi",fmt(t.manaUsed)+" / "+fmt(t.manaRestored),NamedTextColor.AQUA);line(g,"Threat / Pet",fmt(t.threat)+" / "+fmt(t.pet),NamedTextColor.LIGHT_PURPLE);line(g,"Hit / Crit / Miss / Cast",t.hits+" / "+t.crits+" / "+t.misses+" / "+t.casts,NamedTextColor.YELLOW);
    }
}
