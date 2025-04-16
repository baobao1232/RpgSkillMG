package king.rpgtest.Class.MucSu;

import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastManager;
import king.rpgtest.effect.SlashEffect;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.UUID;


public class MucSuListener implements Listener {
    private final HashMap<UUID, Long> attackTimestamps = new HashMap<>();
    private final double baseCooldown = 3.0; // Thời gian cooldown
    public static Color mucSu_Color = Color.fromRGB(218, 253, 96);
    public static net.md_5.bungee.api.ChatColor mucSu_Color_chat = net.md_5.bungee.api.ChatColor.of("#dafd60");

//    @EventHandler
//    public void onAttackMucSu(PlayerInteractEvent event){
//        Player player = event.getPlayer();
//        ItemStack item = player.getInventory().getItemInMainHand();
//        UUID playerUUID = player.getUniqueId();
//        CharacterData playerData = PlayerDataManager.getCharacterData(player);
//
//        if (item.getType() == Material.IRON_HOE && event.getAction().name().contains("LEFT_CLICK")) {
//            if (playerData != null && playerData.getCLASS().equalsIgnoreCase("MUCSU")) {
//                if (CastManager.isCasting(player.getName())) {
//                    event.setCancelled(true);
//                    return;
//                }
//
//                long currentTime = System.currentTimeMillis();
//                double atkCooldown = PlayerDataManager.getAttackCooldown(player,baseCooldown);
//
//                if(attackTimestamps.containsKey(playerUUID)){
//                    long lastATK = attackTimestamps.get(playerUUID);
//                    if (currentTime - lastATK < atkCooldown * 1000){
//                        event.setCancelled(true);
//                        return;
//                    }
//                }
//
//            }
//        }
//    }

    @EventHandler
    public void onMucSuAttack(EntityDamageByEntityEvent event) {
        if(event.getDamager() instanceof Player){

            Player player = (Player) event.getDamager();
            UUID playerUUID = player.getUniqueId();

            String playerCLASS = PlayerDataManager.getPlayerClass(player);
            ItemStack item = player.getInventory().getItemInMainHand();

            if(playerCLASS.equals("MUCSU")){

                if (!ItemManager.checkAndWarn(player, item)) return;

                long currentTime = System.currentTimeMillis();
                double atkCooldown = PlayerDataManager.getAttackCooldown(player,baseCooldown);

                if(attackTimestamps.containsKey(playerUUID)){
                    long lastATK = attackTimestamps.get(playerUUID);
                    if (currentTime - lastATK < atkCooldown * 1000){
                        event.setCancelled(true);
                        //player.sendMessage("Vui lòng đợi");
                        return;
                    }
                }

                attackTimestamps.put(playerUUID, currentTime);
                //player.sendMessage("Bạn đã tấn công");
            }
        }
    }

}
