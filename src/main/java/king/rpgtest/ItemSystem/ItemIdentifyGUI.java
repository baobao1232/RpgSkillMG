package king.rpgtest.ItemSystem;

import king.rpgtest.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.BrewerInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ItemIdentifyGUI {
    private static final File configFile = new File(Main.getPlugin().getDataFolder(), "config.yml");
    private static final YamlConfiguration fileconfig = YamlConfiguration.loadConfiguration(configFile);
    private static final String guiName = fileconfig.getString("gui.identify.name");
    private static final int guiSize = fileconfig.getInt("gui.identify.size");
    public static Inventory createIdentifyGUI() {
        Inventory gui = Bukkit.createInventory(null, guiSize, ChatColor.translateAlternateColorCodes('&', guiName));

        // Tạo nút "Đồng ý"
        ItemStack acceptButton = new ItemStack(Material.GREEN_WOOL);
        ItemMeta acceptMeta = acceptButton.getItemMeta();
        acceptMeta.setDisplayName(ChatColor.GREEN + "Đồng ý");

        List<String> acceptlore = acceptMeta.getLore();
        if (acceptlore == null) {
            acceptlore = new ArrayList<>();
        }
        acceptlore.add(" ");
        acceptlore.add("Price: 1$");
        acceptMeta.setLore(acceptlore);
        acceptButton.setItemMeta(acceptMeta);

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

        // Đặt nút vào các slot được chỉ định
        gui.setItem(0, closeButton);         // Slot 0 là nút "Đóng GUI"
        gui.setItem(1, enhanceButton);       // Slot 1 là nút "Cường hóa"
        gui.setItem(2, enhanceButton);       // Slot 2 là nút "Cường hóa"
        gui.setItem(3, identifyButton);      // Slot 3 là nút "Giám định"
        gui.setItem(4, identifyButton);      // Slot 4 là nút "Giám định"
        gui.setItem(22, acceptButton);     // Slot 14 là nút "Giám định"

        return gui;
    }

}
