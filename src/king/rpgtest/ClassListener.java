package king.rpgtest;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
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

    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        int level = playerData.getLEVEL();
        String className = playerData.getCLASS();
        String playerName = player.getName();

        // Tạo chuỗi thông tin để hiển thị trong chat
        String chatInfo = "§7[" + level + "]§7 [" + displayClass(className) + "§7] ";

        // Nếu người chơi có quyền OP, áp dụng màu sắc khác cho tên
        if (player.isOp()) {
            playerName = "§9" + playerName; // Màu đỏ cho tên người chơi nếu có quyền OP
        } else {
            playerName = "§7" + playerName; // Màu trắng cho tên người chơi nếu không có quyền OP
        }

        // Thêm tên người chơi vào chuỗi thông tin
        chatInfo += "[" + playerName + "§7]";

        // Lấy nội dung thực sự của tin nhắn
        String message = event.getMessage();

        // Tạo chuỗi hoàn chỉnh cho tin nhắn
        String formattedMessage = chatInfo + " > §f" + message;

        // Đặt định dạng tin nhắn để hiển thị thông tin và nội dung
        event.setFormat(formattedMessage);
    }

    public String displayClass(String className) {
        switch (className) {
            case "PHAPSUNGUYENTO":
                return "§cPS";
            case "HIEPKHACH":
                return "§eHK";
            default:
                return "§7DefaultClass"; // Màu xám cho lớp mặc định
        }
    }




}
