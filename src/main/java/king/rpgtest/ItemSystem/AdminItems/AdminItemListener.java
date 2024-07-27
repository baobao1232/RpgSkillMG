package king.rpgtest.ItemSystem.AdminItems;

import king.rpgtest.Main;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.io.File;

public class AdminItemListener implements Listener {
    private final File itemsFolder;

    public AdminItemListener(File itemsFolder) {
        this.itemsFolder = itemsFolder;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getTitle();
        ItemStack clickedItem = event.getCurrentItem();

        if (clickedItem != null && clickedItem.hasItemMeta()) {
            String displayName = clickedItem.getItemMeta().getDisplayName();
            File itemsFolder = new File(Main.getPlugin().getDataFolder(), "items");

            // Debugging output
            System.out.println("Title: " + title);
            System.out.println("Item Name: " + displayName);
            System.out.println("Click Type: " + event.getClick());

            // Xử lý nhấp vào nút "Back"
            if (clickedItem.getType() == Material.BARRIER && "Quay về".equals(displayName)) {
                event.setCancelled(true);
                String relativePath = title.substring("Items in ".length()).replace(" > ", "/");
                File currentFolder = new File(itemsFolder, relativePath);
                File parentFolder = currentFolder.getParentFile();

                if (parentFolder != null && parentFolder.exists() && parentFolder.isDirectory()) {
                    // Nếu thư mục cha là thư mục "items", không cần truyền thư mục cha
                    if (parentFolder.equals(itemsFolder)) {
                        AdminItemsGUI.openSubfolderGui(player, parentFolder, null);
                    } else {
                        AdminItemsGUI.openSubfolderGui(player, parentFolder, parentFolder.getParentFile());
                    }
                } else {
                    player.sendMessage("Parent folder not found.");
                }
                return;
            }

            // Xử lý nhấp chuột phải vào item
            if (event.getClick() == ClickType.RIGHT) {
                player.sendMessage("Dung roi");
            }

            // Xử lý các nhấp chuột khác
            if (title.equalsIgnoreCase("Items")) {
                event.setCancelled(true);
                File clickedFile = new File(itemsFolder, displayName + ".yml");
                if (clickedFile.exists() && clickedFile.isFile()) {
                    AdminItemsGUI.openFileGui(player, clickedFile);
                } else {
                    File clickedFolder = new File(itemsFolder, displayName);
                    if (clickedFolder.exists() && clickedFolder.isDirectory()) {
                        AdminItemsGUI.openSubfolderGui(player, clickedFolder, itemsFolder); // Truyền thư mục gốc
                    }
                }
            } else if (title.startsWith("Items in")) {
                event.setCancelled(true);
                String relativePath = title.substring("Items in ".length()).replace(" > ", "/");
                File parentFolder = new File(itemsFolder, relativePath);

                File clickedFolder = new File(parentFolder, displayName);
                if (clickedFolder.exists() && clickedFolder.isDirectory()) {
                    AdminItemsGUI.openSubfolderGui(player, clickedFolder, parentFolder); // Truyền thư mục cha
                }
            }
        }
    }


}
