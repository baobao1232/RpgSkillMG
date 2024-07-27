package king.rpgtest.ItemSystem.AdminItems;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.File;

public class AdminItemsGUI {
    private final File itemsFile;

    public AdminItemsGUI(File itemsFile) {
        this.itemsFile = itemsFile;
    }

    public static void openFileGui(Player player, File file) {
        Inventory gui = Bukkit.createInventory(null, 27, "File Details");

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        String itemType = config.getString("item.type", "STONE");
        int customModelData = config.getInt("item.model_data", -1);
        Material material = Material.matchMaterial(itemType);
        if (material != null) {
            ItemStack item = new ItemStack(material);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(file.getName());
                if (customModelData != -1) {
                    meta.setCustomModelData(customModelData);
                }
                item.setItemMeta(meta);
                gui.addItem(item);
            }
        }

        ItemStack backButton = new ItemStack(Material.BARRIER);
        ItemMeta backMeta = backButton.getItemMeta();
        if (backMeta != null) {
            backMeta.setDisplayName("Back to Items");
            backButton.setItemMeta(backMeta);
        }
        gui.setItem(26, backButton);

        player.openInventory(gui);
    }

    public static void openSubfolderGui(Player player, File folder) {
        String folderPath = folder.getPath().replace("\\", "/");
        String baseFolder = "items";
        String displayFolder = folderPath.substring(folderPath.indexOf(baseFolder) + baseFolder.length());

        Inventory gui = Bukkit.createInventory(null, 54, "Items in " + displayFolder);

        File[] files = folder.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isFile() && file.getName().endsWith(".yml")) {
                    try {
                        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
                        String itemType = config.getString("item.type", "STONE");
                        int customModelData = config.getInt("item.model_data", -1);
                        Material material = Material.matchMaterial(itemType);
                        if (material != null) {
                            ItemStack item = new ItemStack(material);
                            ItemMeta meta = item.getItemMeta();
                            if (meta != null) {
                                meta.setDisplayName(file.getName());
                                if (customModelData != -1) {
                                    meta.setCustomModelData(customModelData);
                                }
                                item.setItemMeta(meta);
                                gui.addItem(item);
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else if (file.isDirectory()) {
                    ItemStack item = new ItemStack(Material.BOOK);
                    ItemMeta meta = item.getItemMeta();
                    if (meta != null) {
                        meta.setDisplayName(file.getName());
                        item.setItemMeta(meta);
                        gui.addItem(item);
                    }
                }
            }
        }

        ItemStack backButton = new ItemStack(Material.BARRIER);
        ItemMeta backMeta = backButton.getItemMeta();
        if (backMeta != null) {
            backMeta.setDisplayName("Back to Items");
            backButton.setItemMeta(backMeta);
        }
        gui.setItem(53, backButton);

        player.openInventory(gui);
    }
}