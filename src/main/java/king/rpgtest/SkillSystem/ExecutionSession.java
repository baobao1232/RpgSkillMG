package king.rpgtest.SkillSystem;
import king.rpgtest.PlayerData.*;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import org.bukkit.World;
import org.bukkit.entity.Player;
import java.util.*;
/** Token captures character and world; invalidated on lifecycle transitions. */
public final class ExecutionSession {
    private static final Map<UUID,Object> tokens=new HashMap<>();
    private final Player player;
    private final CharacterData character;
    private final World world;
    private final Object token;
    private ExecutionSession(Player p){player=p;character=PlayerDataManager.getCharacterData(p);world=p.getWorld();token=tokens.computeIfAbsent(p.getUniqueId(),k->new Object());}
    public static ExecutionSession capture(Player p){return new ExecutionSession(p);}
    public static void invalidate(Player p){tokens.remove(p.getUniqueId());}
    public boolean valid(){return (player.isOnline()||player.hasMetadata("NPC"))&&!player.isDead()&&!PlayerDeathManager.isPlayerDead(player.getUniqueId())&&character!=null&&character==PlayerDataManager.getCharacterData(player)&&world.equals(player.getWorld())&&tokens.get(player.getUniqueId())==token;}
}
