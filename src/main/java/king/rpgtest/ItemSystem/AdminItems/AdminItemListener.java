package king.rpgtest.ItemSystem.AdminItems;

import king.rpgtest.Main;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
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

            if (title.equalsIgnoreCase("Items")) {
                event.setCancelled(true);
                File clickedFile = new File(itemsFolder, displayName + ".yml");
                if (clickedFile.exists() && clickedFile.isFile()) {
                    AdminItemsGUI.openFileGui(player, clickedFile);
                } else {
                    File clickedFolder = new File(itemsFolder, displayName);
                    if (clickedFolder.exists() && clickedFolder.isDirectory()) {
                        AdminItemsGUI.openSubfolderGui(player, clickedFolder);
                    }
                }
            } else if (title.startsWith("Items in")) {
                event.setCancelled(true);
                String relativePath = title.substring("Items in ".length()).replace(" > ", "/");
                File parentFolder = new File(itemsFolder, relativePath);

                File clickedFolder = new File(parentFolder, displayName);
                if (clickedFolder.exists() && clickedFolder.isDirectory()) {
                    AdminItemsGUI.openSubfolderGui(player, clickedFolder);
                }
            }
        }
    }
}