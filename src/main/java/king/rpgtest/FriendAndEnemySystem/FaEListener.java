package king.rpgtest.FriendAndEnemySystem;

import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import static king.rpgtest.FriendAndEnemySystem.FaEGUI.*;


public class FaEListener implements Listener {

    @EventHandler
    public void onClickGuiBanBe(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        Inventory clickedInventory = event.getClickedInventory();
        String title = event.getView().getOriginalTitle();

        if (clickedInventory != null && title.contains("Danh sách bạn bè")) {
            event.setCancelled(true); // Ngăn ngừa di chuyển item ra khỏi GUI

            if (event.getCurrentItem() != null && event.getCurrentItem().getType() != Material.AIR) {
                ItemStack clickedItem = event.getCurrentItem();
                ItemMeta meta = clickedItem.getItemMeta();
                if (meta != null && meta.hasDisplayName()) {
                    String friendName = meta.getDisplayName().substring(ChatColor.GREEN.toString().length()); // Lấy tên bạn bè từ display name

                    // Xử lý shift + right click để xoá kết bạn
                    if (event.isShiftClick() && event.isRightClick()) {
                        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player);
                        if (playerData != null && playerData.getFriendsList().contains(friendName)) {
                            // Xoá kết bạn ở bên người chơi hiện tại
                            playerData.removeFriend(friendName);
                            player.sendMessage(ChatColor.RED + "Bạn đã xoá kết bạn với " + friendName);

                            // Xử lý xoá kết bạn ở bên đối phương
                            Player targetPlayer = Bukkit.getPlayer(friendName);
                            if (targetPlayer != null && targetPlayer.isOnline()) {
                                targetPlayer.sendMessage(ChatColor.RED + "Người chơi " + player.getName() + " đã xoá kết bạn với bạn.");
                                // Thực hiện xoá kết bạn ở bên đối phương
                                playerData.removeFriend(player.getName());
                            } else {
                                // Xử lý khi đối phương không online (lưu vào danh sách hoặc thông báo khi đối phương đăng nhập)
                                playerData.removeFriend(friendName);
                            }
                            openFriendsGui(player);
                        } else {
                            player.sendMessage(ChatColor.RED + "Không thể xoá kết bạn với " + friendName);
                        }
                    }
                }
            }

            if (event.getRawSlot() == 51){
                openLoiMoiKetBan(player);
            }

            if (event.getRawSlot() == 52){
                openDaGuiKetBan(player);
            }

            if (event.getRawSlot() == 53) {
                FaEGUI.openEnemyGui(player);
            }

        }
    }

    @EventHandler
    public void onClickGuiLoiMoi(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        Inventory clickedInventory = event.getClickedInventory();
        String title = event.getView().getOriginalTitle();

        if (clickedInventory != null && title.contains("Lời mời kết bạn")) {
            event.setCancelled(true); // Prevent moving items out of the GUI

            int clickedSlot = event.getRawSlot();

            // Check if the clicked slot is within the range of friend invites
            if (clickedSlot >= 0 && clickedSlot < 45) {
                ItemStack clickedItem = event.getCurrentItem();
                if (clickedItem != null && clickedItem.getType() != Material.AIR) {
                    ItemMeta meta = clickedItem.getItemMeta();
                    if (meta != null && meta.hasDisplayName()) {
                        String friendName = ChatColor.stripColor(meta.getDisplayName()); // Strip color to get friend name

                        // Retrieve player data
                        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());

                        // Perform actions based on left or right click
                        if (event.isLeftClick()) {
                            Player targetPlayer = Bukkit.getPlayerExact(friendName);

                            if (targetPlayer != null && targetPlayer.isOnline()) {
                                PlayerData targetData = PlayerDataManager.getPlayerDataCache().get(targetPlayer.getUniqueId());
                                //Xử lý ở bản thân trước
                                playerData.getFriendInvites().remove(friendName);
                                playerData.getFriendsList().add(friendName);
                                player.sendMessage("Bạn đã đồng ý lời mời kết bạn ra " + friendName);

                                // Xử lý ở dối phouwng
                                targetData.getPendingFriends().remove(player.getName());
                                targetData.getFriendsList().add(player.getName());
                                targetPlayer.sendMessage(player.getName() + " đã đồng ý kết bạn");

                                openLoiMoiKetBan(player);
                            } else {
                                player.sendMessage(ChatColor.RED + "Đối phương không online.");
                            }
                        }

                        if (event.isRightClick()) {
                            Player targetPlayer = Bukkit.getPlayerExact(friendName);

                            if (targetPlayer != null && targetPlayer.isOnline()) {
                                PlayerData targetData = PlayerDataManager.getPlayerDataCache().get(targetPlayer.getUniqueId());
                                // Xử lý ở bản thân
                                playerData.getFriendInvites().remove(friendName);
                                player.sendMessage("Bạn đã từ chối lời mời của " + friendName);

                                // Xử lý ở đối phương
                                targetData.getPendingFriends().remove(player.getName());
                                targetPlayer.sendMessage(player.getName() + " đã từ chối lời mời kết bạn");

                                // cập nhật lại gui
                                openLoiMoiKetBan(player);

                            } else {
                                player.sendMessage(ChatColor.RED + "Đối phương không online.");
                            }
                        }
                    }
                }
            } else if (clickedSlot == 50) {
                // Open Friends List GUI
                openFriendsGui(player);
            } else if (clickedSlot == 52) {
                // Open Sent Requests GUI
                openDaGuiKetBan(player);
            }
        }
    }


    @EventHandler
    public void onClickGuiDaGui(InventoryClickEvent event){
        Player player = (Player) event.getWhoClicked();
        Inventory clickedInventory = event.getClickedInventory();
        String title = event.getView().getOriginalTitle();

        if (clickedInventory != null && title.contains("Lời mời đã gửi")) {
            event.setCancelled(true); // Prevent moving items out of the GUI

            int clickedSlot = event.getRawSlot();

            // Check if the clicked slot is within the range of friend invites
            if (clickedSlot >= 0 && clickedSlot < 45) {
                ItemStack clickedItem = event.getCurrentItem();
                if (clickedItem != null && clickedItem.getType() != Material.AIR) {
                    ItemMeta meta = clickedItem.getItemMeta();
                    if (meta != null && meta.hasDisplayName()) {
                        String friendName = ChatColor.stripColor(meta.getDisplayName()); // Strip color to get friend name

                        // Retrieve player data
                        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());

                        if (event.isRightClick()) {
                            Player targetPlayer = Bukkit.getPlayerExact(friendName);
                            if (targetPlayer != null && targetPlayer.isOnline()) {
                                PlayerData targetData = PlayerDataManager.getPlayerDataCache().get(targetPlayer.getUniqueId());
                                // Xử lý ở bản thân
                                playerData.getPendingFriends().remove(friendName);
                                player.sendMessage("Bạn huỷ lời mời kết bạn tới " + friendName);

                                // Xử lý ở đối phương
                                targetData.getFriendInvites().remove(player.getName());
                                targetPlayer.sendMessage(player.getName() + " đã từ huỷ lời mời kết bạn");

                                // cập nhật lại gui
                                openDaGuiKetBan(player);

                            } else {
                                player.sendMessage(ChatColor.RED + "Đối phương không online.");
                            }
                        }
                    }
                }
            } else if (clickedSlot == 50) {
                // Open Friends List GUI
                openFriendsGui(player);
            } else if (clickedSlot == 51) {
                // Open Sent Requests GUI
                openLoiMoiKetBan(player);
            }
        }
    }

    @EventHandler
    public void onClickEnemyGui(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (!event.getView().getOriginalTitle().equals("Danh sách kẻ thù")) return;

        event.setCancelled(true);

        int slot = event.getRawSlot();
        if (slot == 50) FaEGUI.openFriendsGui(player);
        if (slot == 51) FaEGUI.openLoiMoiKetBan(player);
        if (slot == 52) FaEGUI.openDaGuiKetBan(player);
    }


    @EventHandler
    public void onNotiOnline(PlayerJoinEvent event){
        Player joinPlayer = event.getPlayer();
        String joinName = joinPlayer.getName();

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()){
            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(onlinePlayer.getUniqueId());
            if (playerData != null){
                if(playerData.getFriendsList().contains(joinName)){
                    onlinePlayer.sendMessage("Bạn của bạn" + joinName + " vừa online");
                }
            }
        }
    }
}