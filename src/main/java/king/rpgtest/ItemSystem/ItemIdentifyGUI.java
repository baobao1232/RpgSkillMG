package king.rpgtest.ItemSystem;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ItemIdentifyGUI {
    public static Inventory createIdentifyGUI() {
        Inventory gui = Bukkit.createInventory(null, 27, "Identify Items");

        // Tạo nút "Đồng ý"
        ItemStack acceptButton = new ItemStack(Material.GREEN_WOOL);
        ItemMeta acceptMeta = acceptButton.getItemMeta();
        acceptMeta.setDisplayName(ChatColor.GREEN + "Identify Items");
        acceptButton.setItemMeta(acceptMeta);

        // Đặt nút "Đồng ý" vào ô cuối cùng của GUI
        gui.setItem(26, acceptButton);

        return gui;
    }
}
