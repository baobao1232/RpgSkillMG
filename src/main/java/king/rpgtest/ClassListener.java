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

        if (event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK) {
            if (itemInHand != null) {
                if(player.getGameMode() == GameMode.CREATIVE){
                    return;
                }

                CharacterData playerData = PlayerDataManager.getCharacterData(player);
                String className = playerData.getCLASS();
                ItemStack itemType = itemInHand;
                Material itemweap = itemInHand.getType();

                if (className.equalsIgnoreCase("NEWBIE") && itemManager.isWeapon(itemType)){
                    if (itemweap != Material.GOLDEN_SWORD) {
                        player.sendMessage("Bạn chỉ có thể sử dụng vũ khí dành cho newbie");
                        event.setCancelled(true);
                    }
                }
                // Kiểm tra nếu đang cầm vũ khí và lớp nhân vật là Hiệp Khách
                if (className.equalsIgnoreCase("KIEMKHACH") && itemManager.isWeapon(itemType)) {
                    // Nếu là hiệp khách và đang cầm vũ khí khác iron sword
                    if (itemweap != Material.WOODEN_SWORD) {
                        player.sendMessage("Bạn chỉ có thể sử dụng vũ khí dành cho kiếm khách");
                        event.setCancelled(true);
                    }
                } else if (className.equalsIgnoreCase("BACTHAYPHAOSUNG") && itemManager.isWeapon(itemType)) {
                    // Kiểm tra nếu đang cầm vũ khí và lớp nhân vật là Bạch Thái Pháp Sư
                    if (itemweap != Material.CROSSBOW) {
                        player.sendMessage("Bạn chỉ có thể sử dụng vũ khí dành cho bậc thầy pháo súng");
                        event.setCancelled(true);
                    }
                } else if (className.equalsIgnoreCase("PHAPSUNGUYENTO") && itemManager.isWeapon(itemType)) {
                    // Kiểm tra nếu đang cầm vũ khí và lớp nhân vật là Pháp Sư Nguyên Tố
                    if (itemweap != Material.WOODEN_HOE) {
                        player.sendMessage("Bạn chỉ có thể sử dụng vũ khí dành cho pháp sư nguyên tố");
                        event.setCancelled(true);
                    }
                } else if (className.equalsIgnoreCase("THUATSI") && itemManager.isWeapon(itemType)) {
                    // Kiểm tra nếu đang cầm vũ khí và lớp nhân vật là Pháp Sư Nguyên Tố
                    if (itemweap != Material.WOODEN_SHOVEL) {
                        player.sendMessage("Bạn chỉ có thể sử dụng vũ khí dành cho thuật sĩ");
                        event.setCancelled(true);
                    }
                } else if (className.equalsIgnoreCase("MUCSU") && itemManager.isWeapon(itemType)) {
                    if (itemweap != Material.IRON_HOE) {
                        player.sendMessage("Bạn chỉ có thể sử dụng vũ khí dành cho mục sư");
                        event.setCancelled(true);
                    }
                } else if (className.equalsIgnoreCase("KISI") && itemManager.isWeapon(itemType)) {
                    if (itemweap != Material.IRON_SWORD && itemweap != Material.SHIELD) {
                        player.sendMessage("Bạn chỉ có thể sử dụng vũ khí dành cho kị sĩ");
                        event.setCancelled(true);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        if (playerData != null) {
            String playerName = player.getName();

            if(PlayerDeathManager.isPlayerDead(player.getUniqueId())){
                player.sendMessage("Bạn đang chết không thể chat");
                event.setCancelled(true);
                return;
            }
            String message = event.getMessage();

            Bukkit.getLogger().info(playerName + ": " + message);

            // Kiểm tra nếu người chơi là OP
            if (player.isOp()) {
                // Nếu là OP, gửi tin nhắn cho tất cả người chơi online
                playerName = "§9" + playerName; // Màu đỏ cho tên người chơi nếu có quyền OP
                int playerLV = playerData.getLEVEL();
                String colorLevel = PlayerDataManager.ColorLevel(playerLV);
                for (Player recipient : Bukkit.getOnlinePlayers()) {
                    recipient.sendMessage(PlayerDataManager.formatChat(playerName, colorLevel, PlayerDataManager.displayClass(playerData.getCLASS()), message));
                }
            } else {
                playerName = "§7" + playerName; // Màu trắng cho tên người chơi nếu không có quyền OP
                int playerLV = playerData.getLEVEL();
                String colorLevel = PlayerDataManager.ColorLevel(playerLV);
                String chatInfo = PlayerDataManager.formatChat(playerName, colorLevel, PlayerDataManager.displayClass(playerData.getCLASS()), message);
                String formattedMessage = chatInfo;
                double range = 30;
                for (Player recipient : Bukkit.getOnlinePlayers()) {
                    if (player.getLocation().distanceSquared(recipient.getLocation()) <= range * range) {
                        recipient.sendMessage(formattedMessage);
                    }
                }
            }

            event.setCancelled(true); // Hủy tin nhắn gốc
        }
    }

}
