package king.rpgtest.ItemSystem.ItemUpdate;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class ItemUpdateGUI {

    public static void openGUICuongHoa(Player player, Player targetPlayer) {
        // Tạo GUI
        Inventory gui = Bukkit.createInventory(null, 27, ChatColor.translateAlternateColorCodes('&', "&bCường Hoá"));

        // Thêm các item vào GUI

        // Mở GUI cho người chơi
        player.openInventory(gui);
    }
}
