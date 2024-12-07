package king.rpgtest.ItemSystem.AdminItems;

import king.rpgtest.ItemSystem.ItemManager;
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
    private final ItemManager itemManager;

    public AdminItemListener(File itemsFolder, ItemManager itemManager) {
        this.itemsFolder = itemsFolder;
        this.itemManager = itemManager;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getOriginalTitle();
        ItemStack clickedItem = event.getCurrentItem();

        if (clickedItem != null && clickedItem.hasItemMeta()) {
            String displayName = clickedItem.getItemMeta().getDisplayName();
            File itemsFolder = new File(Main.getPlugin().getDataFolder(), "items");

//            Debugging output
//            Bukkit.getLogger().info("Title: " + title);
//            Bukkit.getLogger().info("Item Name: " + displayName);
//            Bukkit.getLogger().info("Click Type: " + event.getClick());

            // Xử lý các nhấp chuột trong "Items"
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
                // Xử lý nhấp vào nút "Back" trong "Items in"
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

                // Xử lý click chuột phải vào item .yml trong "Items in"
                if (event.getClick() == ClickType.RIGHT) {
                    event.setCancelled(true);
                    if (displayName.endsWith(".yml")) {
                        String fileNameWithoutExtension = displayName.substring(0, displayName.lastIndexOf(".yml"));
                        //player.sendMessage("This item is a YML file: " + displayName);
                        ItemStack itemStack = itemManager.loadItemFromFileWithName(fileNameWithoutExtension);
                        if (itemStack == null) {
                            player.sendMessage("Item not found.");
                            return;
                        }

                        player.getInventory().addItem(itemStack);
                        player.sendMessage("Given item " + fileNameWithoutExtension + " to " + player.getName() + ".");
                        return;
                    }
                }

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
