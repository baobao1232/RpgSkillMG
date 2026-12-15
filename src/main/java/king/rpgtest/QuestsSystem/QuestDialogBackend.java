package king.rpgtest.QuestsSystem;

import net.citizensnpcs.api.npc.NPC;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import java.util.List;

/** Optional UI engine. Quest permissions, rewards and session validation stay in RPGTest. */
public interface QuestDialogBackend {
    void start(YamlConfiguration config);
    boolean show(Player player,NPC npc,String heading,String text,String token,List<NPCDialogUI.Button> choices);
    void close(Player player);
    void shutdown();
}
