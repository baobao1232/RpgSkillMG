package king.rpgtest.SkillSystem.Cast;

import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.entity.Player;
import java.util.*;

/** Merge duplicate Bukkit events emitted by the same physical click.
 * Only cross-source events within a server tick are suppressed, not consecutive clicks from the same source.
 */
public final class CastInput {
    private record Last(String type,String source,int tick){}
    private static final Map<String,Last> last=new HashMap<>();
    public static void reset(String name){last.remove(name);}
    public static void accept(Player p,String type,String source){
        String name=p.getName();
        if(!CastManager.isCasting(name))return;
        String required=CastManager.getRequiredCast(name);
        if(required.isEmpty()||CastManager.getCast(name).equals(required))return;
        String playerClass=PlayerDataManager.getPlayerClass(p);
        if(playerClass==null||!ItemManager.isClassAllowed(playerClass,PlayerDataManager.getRequiredClass(p.getInventory().getItemInMainHand())))return;
        int tick=org.bukkit.Bukkit.getCurrentTick();
        Last previous=last.get(name);
        if(previous!=null&&previous.tick()==tick&&previous.type().equals(type)&&!previous.source().equals(source))return;
        last.put(name,new Last(type,source,tick));
        CastManager.addCastEvent(name,type);
    }
}
