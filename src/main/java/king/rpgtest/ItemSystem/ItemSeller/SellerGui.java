package king.rpgtest.ItemSystem.ItemSeller;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.inventory.Inventory;

public class SellerGui {
    public static Inventory SellerGui(){
        Inventory runeGUI = Bukkit.createInventory(null, 54, ChatColor.GREEN + "Seller");

        // Bạn có thể thêm các item hoặc các yếu tố khác vào GUI ở đây

        return runeGUI;
    }
}
