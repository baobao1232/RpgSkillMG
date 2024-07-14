package king.rpgtest.MarketPlaceSystem;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class ShopListener implements Listener {
    private JavaPlugin plugin;
    private ShopManager shopManager;

    public ShopListener(JavaPlugin plugin, ShopManager shopManager) {
        this.plugin = plugin;
        this.shopManager = shopManager;
    }

    @EventHandler
    public void buscarArmorStand(PlayerInteractAtEntityEvent e) {
        Player player = e.getPlayer();
        if (e.getRightClicked() instanceof ArmorStand) {
            ArmorStand armorStand = (ArmorStand) e.getRightClicked();

            // Debug: In ra UUID của ArmorStand để kiểm tra
            Bukkit.getLogger().info("ArmorStand UUID: " + armorStand.getUniqueId());

            if (shopManager.isOwner(player, armorStand)) {
                player.sendMessage(ChatColor.GREEN + "You are the owner of this shop!");
            } else {
                player.sendMessage(ChatColor.RED + "You are not the owner of this shop!");
            }
        }
    }


//    @EventHandler
//    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
//
//        if (event.getLeftClicked() != null && event.getLeftClicked().getType() == EntityType.ARMOR_STAND) {
//            ArmorStand armorStand = (ArmorStand) event.getLeftClicked();
//            Player player = event.getPlayer();
//
//            // Kiểm tra xem người chơi có phải là owner của shop không
//            if (shopManager.isOwner(player, armorStand)) {
//                player.sendMessage(ChatColor.GREEN + "You are the owner of this shop!");
//            } else {
//                player.sendMessage(ChatColor.RED + "You are not the owner of this shop!");
//            }
//        }
//    }


}
