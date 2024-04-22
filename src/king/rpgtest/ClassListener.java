package king.rpgtest;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ClassListener implements Listener {

    @EventHandler
    public void onUseWeap(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        if (event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK) {
            if (itemInHand != null && itemInHand.hasItemMeta()) {
                ItemMeta itemMeta = itemInHand.getItemMeta();
                if (itemMeta != null && itemMeta.hasDisplayName()) {
                    String weaponName = itemMeta.getDisplayName();
                    PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
                    String className = playerData.getCLASS();

                    if (className.equalsIgnoreCase("HIEPKHACH") && !weaponName.equalsIgnoreCase("IRON_SWORD")) {
                        // Nếu là hiệp khách mà không sử dụng IRON_SWORD, hủy bỏ sự kiện
                        player.sendMessage("Bạn không thể sử dụng vũ khí này với lớp của mình!");
                        event.setCancelled(true);
                    } else if (className.equalsIgnoreCase("BACTHAYPHAOSUNG") && !weaponName.equalsIgnoreCase("BOW")) {
                        // Nếu là bạch thái pháp sư mà không sử dụng BOW, hủy bỏ sự kiện
                        player.sendMessage("Bạn không thể sử dụng vũ khí này với lớp của mình!");
                        event.setCancelled(true);
                    } else if (className.equalsIgnoreCase("PHAPSUNGUYENTO") && !weaponName.equalsIgnoreCase("STICK")) {
                        // Nếu là pháp sư nguyên tố mà không sử dụng STICK, hủy bỏ sự kiện
                        player.sendMessage("Bạn không thể sử dụng vũ khí này với lớp của mình!");
                        event.setCancelled(true);
                    }
                }
            }
        }
    }


}
