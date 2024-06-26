package king.rpgtest.FriendAndEnemySystem;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import static king.rpgtest.FriendAndEnemySystem.FaEGUI.openFriendsGui;


public class FaEListener implements Listener {

    @EventHandler
    public void onClickGuiBanBe(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        Inventory clickedInventory = event.getClickedInventory();
        String title = event.getView().getTitle();

        if (clickedInventory != null && title.contains("Danh sách bạn bè")) {
            event.setCancelled(true); // Ngăn ngừa di chuyển item ra khỏi GUI

            if (event.getCurrentItem() != null && event.getCurrentItem().getType() != Material.AIR) {
                ItemStack clickedItem = event.getCurrentItem();
                ItemMeta meta = clickedItem.getItemMeta();
                if (meta != null && meta.hasDisplayName()) {
                    String friendName = meta.getDisplayName().substring(ChatColor.GREEN.toString().length()); // Lấy tên bạn bè từ display name

                    // Xử lý shift + right click để xoá kết bạn
                    if (event.isShiftClick() && event.isRightClick()) {
                        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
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
                player.closeInventory();
                FaEGUI.openLoiMoiKetBan(player);
            }

            if (event.getRawSlot() == 52){
                player.closeInventory();
                FaEGUI.openDaGuiKetBan(player);
            }
        }
    }

    @EventHandler
    public void onClickGuiLoiMoi(InventoryClickEvent event){
        Player player = (Player) event.getWhoClicked();


        if (event.getRawSlot() == 50){
            player.closeInventory();
            FaEGUI.openFriendsGui(player);
        }

        if (event.getRawSlot() == 52){
            player.closeInventory();
            FaEGUI.openDaGuiKetBan(player);
        }

    }

    @EventHandler
    public void onClickGuiDaGui(InventoryClickEvent event){
        Player player = (Player) event.getWhoClicked();


        if (event.getRawSlot() == 50){
            player.closeInventory();
            FaEGUI.openFriendsGui(player);
        }

        if (event.getRawSlot() == 51){
            player.closeInventory();
            FaEGUI.openLoiMoiKetBan(player);
        }
    }




}
