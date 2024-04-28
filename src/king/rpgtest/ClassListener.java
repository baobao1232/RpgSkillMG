package king.rpgtest;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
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
            if (itemInHand != null) {
                PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
                String className = playerData.getCLASS();
                Material itemType = itemInHand.getType();

                // Kiểm tra nếu đang cầm vũ khí và lớp nhân vật là Hiệp Khách
                if (className.equalsIgnoreCase("HIEPKHACH") && isWeapon(itemType)) {
                    // Nếu là hiệp khách và đang cầm vũ khí khác iron sword
                    if (itemType != Material.IRON_SWORD) {
                        player.sendMessage("Bạn chỉ có thể sử dụng vũ khí iron sword");
                        event.setCancelled(true);
                    }
                } else if (className.equalsIgnoreCase("BACTHAYPHAOSUNG") && isWeapon(itemType)) {
                    // Kiểm tra nếu đang cầm vũ khí và lớp nhân vật là Bạch Thái Pháp Sư
                    if (itemType != Material.BOW) {
                        player.sendMessage("Bạn chỉ có thể sử dụng vũ khí bow");
                        event.setCancelled(true);
                    }
                } else if (className.equalsIgnoreCase("PHAPSUNGUYENTO") && isWeapon(itemType)) {
                    // Kiểm tra nếu đang cầm vũ khí và lớp nhân vật là Pháp Sư Nguyên Tố
                    if (itemType != Material.WOODEN_SWORD) {
                        player.sendMessage("Bạn chỉ có thể sử dụng vũ khí wooden sword");
                        event.setCancelled(true);
                    }
                }
            }
        }
    }

    private boolean isWeapon(Material material) {
        return material == Material.WOODEN_SWORD ||
                material == Material.IRON_SWORD ||
                material == Material.BOW;
    }

    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        String playerName = player.getName();
        double range = 30; // Phạm vi 30m

        // Lấy nội dung thực sự của tin nhắn
        String message = event.getMessage();

        // Tạo chuỗi thông tin để hiển thị trong chat

        // Nếu người chơi có quyền OP, áp dụng màu sắc khác cho tên
        if (player.isOp()) {
            playerName = "§9" + playerName; // Màu đỏ cho tên người chơi nếu có quyền OP
        } else {
            playerName = "§7" + playerName; // Màu trắng cho tên người chơi nếu không có quyền OP
        }
        String chatInfo = PlayerDataManager.formatChat(playerName, playerData.getLEVEL(), PlayerDataManager.displayClass(playerData.getCLASS()), message);

        // Tạo chuỗi hoàn chỉnh cho tin nhắn
        String formattedMessage = chatInfo;

        for (Player recipient : Bukkit.getOnlinePlayers()) {
            if (player.getLocation().distanceSquared(recipient.getLocation()) <= range * range) {
                // Tìm thấy người chơi trong phạm vi, gửi tin nhắn cho họ
                recipient.sendMessage(formattedMessage);
            }
        }

        // Hủy tin nhắn gốc
        event.setCancelled(true);
    }




}
