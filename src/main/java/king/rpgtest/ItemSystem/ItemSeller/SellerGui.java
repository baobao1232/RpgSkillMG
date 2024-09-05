package king.rpgtest.ItemSystem.ItemSeller;

import king.rpgtest.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.Inventory;

import java.io.File;

public class SellerGui {
    private static final File configFile = new File(Main.getPlugin().getDataFolder(), "config.yml");
    private static final YamlConfiguration fileconfig = YamlConfiguration.loadConfiguration(configFile);
    private static final String guiName = fileconfig.getString("gui.seller.name");
    private static final int guiSize = fileconfig.getInt("gui.seller.size");

    public static Inventory SellerGui(){
        Inventory runeGUI = Bukkit.createInventory(null, guiSize, ChatColor.translateAlternateColorCodes('&', guiName));

        // Bạn có thể thêm các item hoặc các yếu tố khác vào GUI ở đây

        return runeGUI;
    }
}
