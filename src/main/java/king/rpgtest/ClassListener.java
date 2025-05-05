package king.rpgtest;

import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class ClassListener implements Listener {
    private final ItemManager itemManager;

    public ClassListener(ItemManager itemManager){
        this.itemManager = itemManager;
    }

//    @EventHandler
//    public void onDamageByEntity(EntityDamageByEntityEvent event) {
//        // Kiểm tra nếu thực thể gây ra sát thương là Player
//        if (event.getDamager() instanceof Player) {
//            Player player = (Player) event.getDamager();
//
//            // Lấy lượng sát thương gốc
//            double baseDamage = event.getDamage();
//            double finalDamage = PlayerDataManager.getPlayerDamage(player, baseDamage);
//            // Tính toán sát thương thực tế bằng cách cộng thêm giá trị STR
//
//            // Cập nhật lượng sát thương cho sự kiện
//            event.setDamage(finalDamage);
//
//            // Gửi tin nhắn cho người chơi
//            player.sendMessage("Bạn đã gây ra " + finalDamage + " sát thương" );
//        }
//    }

    @EventHandler
    public void onUseWeap(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        // Chỉ kiểm tra khi click trái (đánh)
        if (event.getAction() != Action.LEFT_CLICK_AIR && event.getAction() != Action.LEFT_CLICK_BLOCK) {
            return;
        }

        if (itemInHand == null || itemInHand.getType() == Material.AIR) {
            return;
        }

        if (player.getGameMode() == GameMode.CREATIVE) {
            return;
        }

        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        if (playerData == null) return;

        String className = playerData.getCLASS();
        String requiredClass = PlayerDataManager.getRequiredClass(itemInHand);

        // Nếu item có yêu cầu class, nhưng không khớp với class người chơi → huỷ event
        if (requiredClass != null) {
            List<String> allowedClasses = Arrays.asList(requiredClass.split(","));
            boolean matched = allowedClasses.stream()
                    .map(String::trim)
                    .anyMatch(c -> c.equalsIgnoreCase(className));

            if (!matched) {
                player.sendMessage(Main.getPlugin().getMessage("message.items.member.class_not_allowed", null));
                event.setCancelled(true);
            }
        }

    }

}
