package king.rpgtest;

import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class Test implements Listener {
    private static final MiniMessage miniMessage = MiniMessage.miniMessage();

    public static void openGUI(Player player) {
        // Lấy nội dung từ config
        String content = Main.getPlugin().getConfig().getString("test-gui", "Menu Chính");

        // Gắn nội dung từ config vào chuỗi MiniMessage
        String title = content;

        // Mở GUI với tiêu đề đã parse PlaceholderAPI
        Inventory gui = Bukkit.createInventory(null, InventoryType.CHEST, parseMiniMessage(player, title));

        ItemStack item = new ItemStack(Material.DIAMOND);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(parseMiniMessage(player,"<gradient:#FFA500:#FFFF00>\u2728 Item Đặc Biệt \u2728</gradient>"));
            item.setItemMeta(meta);
        }

        gui.setItem(13, item);
        player.openInventory(gui);
    }


    private static Component parseMiniMessage(Player player, String text) {
        // Parse PlaceholderAPI trước
        String parsedText = PlaceholderAPI.setPlaceholders(player, text);

        // Sau đó parse với MiniMessage
        return miniMessage.deserialize(parsedText, TagResolver.standard());
    }

    @EventHandler
    public static void onInventoryClick(InventoryClickEvent event) {
        if (event.getView().getTitle().equals("Menu Chính")) {
            event.setCancelled(true);
            if (event.getCurrentItem() != null && event.getCurrentItem().getType() == Material.DIAMOND) {
                Player player = (Player) event.getWhoClicked();
                player.sendMessage(parseMiniMessage(player,"<gradient:#00FF00:#008000>Bạn đã chọn Item Đặc Biệt!</gradient>"));
            }
        }
    }


}
