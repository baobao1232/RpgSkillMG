package king.rpgtest.ItemSystem.AdminItems;

import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;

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
                if (event.getClick() == ClickType.RIGHT || event.getClick() == ClickType.SHIFT_LEFT) {
                    event.setCancelled(true);

                    if (displayName.endsWith(".yml")) {
                        String fileNameWithoutExtension = displayName.substring(0, displayName.lastIndexOf(".yml"));
                        ItemStack itemStack;

                        if (event.getClick() == ClickType.SHIFT_LEFT) {
                            // SHIFT + RIGHT: lấy item đã giám định sẵn
                            itemStack = itemManager.loadItemFromFileWithNameForGiamDinh(fileNameWithoutExtension);
                            if (itemStack != null) {
                                ItemMeta meta = itemStack.getItemMeta();
                                if (meta != null) {
                                    PersistentDataContainer container = meta.getPersistentDataContainer();
                                    container.remove(new NamespacedKey(Main.getPlugin(), "unidentified")); // Xoá mark chưa giám định
                                    itemStack.setItemMeta(meta);
                                }
                                player.sendMessage(ChatColor.GREEN + "✔ Đã nhận item `" + fileNameWithoutExtension + "` (đã giám định).");
                            }
                        } else {
                            // RIGHT: lấy item chưa giám định
                            itemStack = itemManager.loadItemFromFileWithName(fileNameWithoutExtension);
                            player.sendMessage(ChatColor.YELLOW + "⚠ Đã nhận item `" + fileNameWithoutExtension + "` (chưa giám định).");
                        }

                        if (itemStack != null) {
                            itemManager.moveItemToPlayerInventory(player,itemStack);
                        } else {
                            player.sendMessage(ChatColor.RED + "❌ Không tìm thấy item.");
                        }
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
