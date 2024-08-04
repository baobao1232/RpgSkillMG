package king.rpgtest.ItemSystem.RuneSystem;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.inventory.Inventory;

public class RuneGUI {

    public static Inventory createRuneGUI() {
        // Tạo một Inventory với tên "Khảm Rune" và 54 slot
        Inventory runeGUI = Bukkit.createInventory(null, 54, ChatColor.GREEN + "Khảm Rune");

        // Bạn có thể thêm các item hoặc các yếu tố khác vào GUI ở đây

        return runeGUI;
    }
}
