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

//    public static void openGUI(Player player) {
//        // Lấy nội dung từ config
//        String content = Main.getPlugin().getConfig().getString("test-gui", "Menu Chính");
//
//        // Parse PlaceholderAPI trước
//        String parsedTitle = PlaceholderAPI.setPlaceholders(player, content);
//
//        // Parse sang Component bằng MiniMessage
//        Component title = parseMiniMessage(player, parsedTitle);
//
//        // Paper API hỗ trợ Component làm title
//        Inventory gui = Bukkit.createInventory(null, InventoryType.CHEST, title);
//
//        // Item đặc biệt
//        ItemStack item = new ItemStack(Material.DIAMOND);
//        ItemMeta meta = item.getItemMeta();
//        if (meta != null) {
//            Component name = parseMiniMessage(player, "<gradient:#FFA500:#FFFF00>✨ Item Đặc Biệt ✨</gradient>");
//            meta.displayName(name); // Paper API hỗ trợ Component
//            item.setItemMeta(meta);
//        }
//
//        gui.setItem(13, item);
//        player.openInventory(gui);
//    }
//
//    private static Component parseMiniMessage(Player player, String text) {
//        // Parse PlaceholderAPI
//        String parsedText = PlaceholderAPI.setPlaceholders(player, text);
//        // Parse với MiniMessage
//        return miniMessage.deserialize(parsedText, TagResolver.standard());
//    }
//
//    @EventHandler
//    public void onInventoryClick(InventoryClickEvent event) {
//        Component title = event.getView().title(); // Component API mới
//
//        // So sánh plain text của title
//        String plainTitle = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(title);
//
//        if (plainTitle.equalsIgnoreCase("Menu Chính")) {
//            event.setCancelled(true);
//
//            if (event.getCurrentItem() != null && event.getCurrentItem().getType() == Material.DIAMOND) {
//                Player player = (Player) event.getWhoClicked();
//                player.sendMessage(parseMiniMessage(player,
//                        "<gradient:#00FF00:#008000>Bạn đã chọn Item Đặc Biệt!</gradient>"));
//            }
//        }
//    }
}
