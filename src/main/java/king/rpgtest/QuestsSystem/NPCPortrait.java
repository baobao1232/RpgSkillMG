package king.rpgtest.QuestsSystem;
import net.citizensnpcs.api.npc.NPC;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

/** Copies the live profile, including custom texture properties, on each dialog render. */
public final class NPCPortrait {
    private NPCPortrait(){}
    public static ItemStack create(NPC npc){
        if(npc.getEntity() instanceof Player model){
            try{
                var profile=model.getPlayerProfile();
                if(profile!=null&&profile.hasProperty("textures")){
                    ItemStack head=new ItemStack(Material.PLAYER_HEAD);
                    SkullMeta meta=(SkullMeta)head.getItemMeta();
                    meta.setPlayerProfile(profile);
                    head.setItemMeta(meta);return head;
                }
            }catch(RuntimeException ignored){}
        }
        return new ItemStack(Material.PLAYER_HEAD);
    }
}
