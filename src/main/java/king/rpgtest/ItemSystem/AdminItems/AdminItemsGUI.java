package king.rpgtest.ItemSystem.AdminItems;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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
                applyDummyAttributeHide(meta);
                meta.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_UNBREAKABLE);

                List<String> lore = new ArrayList<>();
                lore.add("Right click để lấy items");
                meta.setLore(lore);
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

    public static void openSubfolderGui(Player player, File folder, File parentFolder) {
        String folderPath = folder.getPath().replace("\\", "/");
        String baseFolder = "items";
        String displayFolder = folderPath.substring(folderPath.indexOf(baseFolder) + baseFolder.length());

        Inventory gui = Bukkit.createInventory(null, 54, "Items in " + displayFolder);

        File[] files = folder.listFiles();
        if (files != null) {
            // Thêm các item đại diện cho thư mục vào trước
            for (File file : files) {
                if (file.isDirectory()) {
                    ItemStack item = new ItemStack(Material.BOOK);
                    ItemMeta meta = item.getItemMeta();
                    if (meta != null) {
                        meta.setDisplayName(file.getName());
                        applyDummyAttributeHide(meta);
                        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_UNBREAKABLE);
                        item.setItemMeta(meta);
                        gui.addItem(item);
                    }
                }
            }

            // Thêm các item .yml sau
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
                                applyDummyAttributeHide(meta);
                                meta.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_UNBREAKABLE);

                                List<String> lore = new ArrayList<>();
                                lore.add("Right click để lấy items");
                                meta.setLore(lore);
                                item.setItemMeta(meta);
                                gui.addItem(item);
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }

        // Thêm nút quay lại thư mục cha (nếu có)
        if (parentFolder != null && parentFolder.exists()) {
            ItemStack backButton = new ItemStack(Material.BARRIER);
            ItemMeta backMeta = backButton.getItemMeta();
            if (backMeta != null) {
                backMeta.setDisplayName("Quay về");
                backMeta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
                backButton.setItemMeta(backMeta);
            }
            gui.setItem(53, backButton);
        }

        player.openInventory(gui);
    }

    private static void applyDummyAttributeHide(ItemMeta meta) {
        AttributeModifier dummy = new AttributeModifier(
                UUID.randomUUID(), "dummy_hide", 0.0, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlot.HAND
        );
        meta.addAttributeModifier(Attribute.GENERIC_ATTACK_DAMAGE, dummy);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
    }

}
