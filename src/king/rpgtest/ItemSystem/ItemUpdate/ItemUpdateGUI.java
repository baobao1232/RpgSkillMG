package king.rpgtest.ItemSystem.ItemUpdate;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ItemUpdateGUI {

    public static void openGUICuongHoa(Player player, Player targetPlayer) {
        // Tạo GUI
        Inventory gui = Bukkit.createInventory(null, 27, ChatColor.translateAlternateColorCodes('&', "&bCường Hoá"));

        ItemStack itemInSlot16 = new ItemStack(Material.GLASS); // Ví dụ: một diamond sword
        ItemMeta itemMeta = itemInSlot16.getItemMeta();
        itemMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', "Cường hoá")); // Đặt tên cho item
        itemInSlot16.setItemMeta(itemMeta);
        gui.setItem(16, itemInSlot16);

        // Mở GUI cho người chơi
        player.openInventory(gui);
    }
}
