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
