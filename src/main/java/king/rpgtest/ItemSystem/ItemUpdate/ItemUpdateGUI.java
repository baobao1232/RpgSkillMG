package king.rpgtest.ItemSystem.ItemUpdate;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class ItemUpdateGUI {

    public static void openGUICuongHoa(Player player, Player targetPlayer) {
        // Tạo GUI
        Inventory gui = Bukkit.createInventory(null, 36, ChatColor.translateAlternateColorCodes('&', "&bCường Hoá"));

        ItemStack itemInSlot16 = new ItemStack(Material.GLASS); // Ví dụ: một diamond sword
        ItemMeta itemMeta = itemInSlot16.getItemMeta();
        itemMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', "Cường hoá")); // Đặt tên cho item

        List<String> lore = new ArrayList<>();
        lore.add("Tỉ lệ cường hoá: "); // Dòng lore mới
        itemMeta.setLore(lore); // Đặt lore cho itemMeta

        ItemStack closeButton = new ItemStack(Material.BARRIER);
        ItemMeta closeMeta = closeButton.getItemMeta();
        closeMeta.setDisplayName(ChatColor.RED + "Đóng GUI");
        closeButton.setItemMeta(closeMeta);

        // Tạo nút "Cường hóa"
        ItemStack enhanceButton = new ItemStack(Material.PAPER);
        ItemMeta enhanceMeta = enhanceButton.getItemMeta();
        enhanceMeta.setDisplayName(ChatColor.YELLOW + "Cường hóa");
        enhanceButton.setItemMeta(enhanceMeta);

        // Tạo nút "Giám định"
        ItemStack identifyButton = new ItemStack(Material.PAPER);
        ItemMeta identifyMeta = identifyButton.getItemMeta();
        identifyMeta.setDisplayName(ChatColor.GREEN + "Giám định");
        identifyButton.setItemMeta(identifyMeta);

        itemInSlot16.setItemMeta(itemMeta);
        gui.setItem(0, closeButton);
        gui.setItem(1,enhanceButton);
        gui.setItem(2,enhanceButton);
        gui.setItem(3,identifyButton);
        gui.setItem(4,identifyButton);
        gui.setItem(24, itemInSlot16);

        // Mở GUI cho người chơi
        player.openInventory(gui);
    }
}
