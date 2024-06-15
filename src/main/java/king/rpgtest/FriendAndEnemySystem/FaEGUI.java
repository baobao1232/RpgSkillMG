package king.rpgtest.FriendAndEnemySystem;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.Arrays;
import java.util.List;

public class FaEGUI {

    public static void openFriendsGui(Player player){
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        List<String> friendslist = playerData.getFriendsList();
        Inventory friendListGUI = Bukkit.createInventory(player, 54, "Danh sách bạn bè");
        int slot = 0;
        for (String friend : friendslist){
            ItemStack friendItem = createFriendItem(friend);
            friendListGUI.setItem(slot, friendItem);
            slot++;
        }
        friendListGUI.setItem(50, createMenuItem("Danh sách bạn bè"));
        friendListGUI.setItem(51, createMenuItem("Lời mời kết bạn"));
        friendListGUI.setItem(52, createMenuItem("Đã gửi kết bạn"));
        friendListGUI.setItem(53, createMenuItem("Danh sách kẻ thù"));

        friendListGUI.setItem(46, createMenuItem("Trang cũ"));
        friendListGUI.setItem(48, createMenuItem("Trang tiếp"));
        player.openInventory(friendListGUI);
    }

    public static void processFriendRequest(Player requester, String recipient) {
        Player recipientPlayer = Bukkit.getServer().getPlayer(recipient);
        PlayerData requesterData = PlayerDataManager.getPlayerDataCache().get(requester.getUniqueId());
        PlayerData recipientData = PlayerDataManager.getPlayerDataCache().get(recipientPlayer.getUniqueId());

        if(requester.getName() == recipientPlayer.getName()){
            requester.sendMessage("Bạn bị khùng à ?");
            return;
        }

        // Kiểm tra xem recipient đã có trong danh sách bạn bè hay chưa
        if (requesterData.getFriendsList().contains(recipientPlayer.getName())) {
            requester.sendMessage(ChatColor.RED + "Người này đã là bạn của bạn.");
            return;
        }

        // Kiểm tra xem recipient đã có lời mời từ requester hay chưa
        if (recipientData.getPendingFriends().contains(requester.getName())) {
            requester.sendMessage(ChatColor.RED + "Bạn đã gửi lời mời kết bạn cho người này rồi.");
            return;
        }

        // Thêm recipient vào danh sách lời mời chờ đợi của requester
        requesterData.getPendingFriends().add(recipientPlayer.getName());
        requester.sendMessage(ChatColor.GREEN + "Đã gửi lời mời kết bạn đến " + recipientPlayer.getName());
        recipientPlayer.sendMessage(ChatColor.GREEN + "Bạn đã nhận được một lời mời kết bạn từ " + requester.getName());
    }

    public static void acceptFriendRequest(Player accepter, String requesterName) {
        Player reuqestPlayer = Bukkit.getServer().getPlayer(requesterName);
        PlayerData accepterData = PlayerDataManager.getPlayerDataCache().get(accepter.getUniqueId());
        PlayerData requesterData = PlayerDataManager.getPlayerDataCache().get(reuqestPlayer.getUniqueId());

        // Di chuyển requester từ danh sách lời mời chờ đợi sang danh sách bạn bè của accepter
        accepterData.getFriendsList().add(requesterName);
        accepterData.getPendingFriends().remove(requesterData);

        //Di chuyen accept tu danh sách pending qua danh sách bạn bè
        String accepterName = accepter.getName();
        requesterData.getFriendsList().add(accepterName);
        requesterData.getPendingFriends().remove(accepterName);


        accepter.sendMessage(ChatColor.GREEN + "Bạn đã đồng ý kết bạn với " + requesterName);
        Player requester = Bukkit.getPlayer(requesterName);
        if (requester != null) {
            requester.sendMessage(ChatColor.GREEN + accepter.getName() + " đã đồng ý lời mời kết bạn của bạn.");
        }
    }

    public static void rejectFriendRequest(Player rejecter, String requesterName) {
        PlayerData rejecterData = PlayerDataManager.getPlayerDataCache().get(rejecter.getUniqueId());
        rejecterData.getPendingFriends().remove(requesterName);
        rejecter.sendMessage(ChatColor.RED + "Bạn đã từ chối lời mời kết bạn từ " + requesterName);
    }

    public static void removeFriend(Player remover, String friendName) {
        PlayerData removerData = PlayerDataManager.getPlayerDataCache().get(remover.getUniqueId());
        removerData.getFriendsList().remove(friendName);
        remover.sendMessage(ChatColor.RED + "Bạn đã xoá " + friendName + " khỏi danh sách bạn bè.");
    }


    private static ItemStack createFriendItem(String friendName) {
        // Tạo ItemStack từ loại vật phẩm là PLAYER_HEAD
        ItemStack headItem = new ItemStack(Material.PLAYER_HEAD);

        // Lấy ra metadata của ItemStack để đặt tên và lore cho đầu của người chơi
        SkullMeta skullMeta = (SkullMeta) headItem.getItemMeta();
        String displayName = ChatColor.GREEN + friendName; // Đặt tên cho ItemStack
        skullMeta.setDisplayName(displayName);

        // Kiểm tra xem người chơi có đang trực tuyến hay không
        Player player = Bukkit.getPlayer(friendName);
        ChatColor loreColor = ChatColor.GRAY; // Màu mặc định cho lore
        if (player != null && player.isOnline()) {
            loreColor = ChatColor.GREEN; // Nếu đang trực tuyến, đặt màu lore là xanh
        }

        // Tạo lore với màu tương ứng và thêm vào SkullMeta
        List<String> lore = Arrays.asList(loreColor + (player != null && player.isOnline() ? "Đang online" : "Đang offline"));
        skullMeta.setLore(lore);

        // Áp dụng các cài đặt mới cho ItemStack
        headItem.setItemMeta(skullMeta);

        return headItem;
    }

    private static ItemStack createMenuItem(String itemName) {
        ItemStack item = new ItemStack(Material.BOOK);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(itemName);
        item.setItemMeta(meta);
        return item;
    }

}
