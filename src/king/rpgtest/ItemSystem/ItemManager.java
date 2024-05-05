package king.rpgtest.ItemSystem;

import king.rpgtest.Main;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ItemManager {
    private final JavaPlugin plugin;

    public ItemManager(JavaPlugin plugin){
        this.plugin = plugin;
    }

    public List<String> loadItemsFromFolder(File folder) {
        List<String> fileNames = new ArrayList<>();
        loadItemsRecursive(folder, fileNames);
        return fileNames;
    }

    private ItemStack loadItemFromFile(File file) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        ItemStack itemStack = null;

        // Kiểm tra có khóa "item.type" trong file YAML không
        if (config.contains("item.type")) {
            Material material = Material.getMaterial(config.getString("item.type"));
            if (material != null) {
                itemStack = new ItemStack(material);
            } else {
                // Nếu không tìm thấy loại vật phẩm phù hợp, thông báo lỗi và trả về ItemStack trống
                plugin.getLogger().warning("Invalid material type specified in file: " + file.getName());
                return new ItemStack(Material.AIR);
            }
        } else {
            // Nếu không có khóa "item.type", thông báo lỗi và trả về ItemStack trống
            plugin.getLogger().warning("Missing 'type' key in file: " + file.getName());
            return new ItemStack(Material.PAPER);
        }

        if (itemStack != null && config.contains("item")) {
            ItemMeta meta = itemStack.getItemMeta();
            if (meta != null) {
                // Thiết lập tên và lore
                String displayName = config.getString("item.name");
                displayName = ChatColor.translateAlternateColorCodes('&', displayName);
                meta.setDisplayName(displayName);

                List<String> lore = config.getStringList("item.lore");
                List<String> coloredLore = new ArrayList<>();

                for (String line : lore) {
                    coloredLore.add(ChatColor.translateAlternateColorCodes('&', line));
                }

                PersistentDataContainer container = meta.getPersistentDataContainer();

                ConfigurationSection statsSection = config.getConfigurationSection("item.stats");
                if (statsSection != null) {
                    for (String key : statsSection.getKeys(false)) {
                        int statValue = statsSection.getInt(key);
                        // Ghi thông tin debug vào logs
                        plugin.getLogger().info("Loaded stat '" + key + "' with value: " + statValue);
                        container.set(new NamespacedKey(plugin, key), PersistentDataType.INTEGER, statValue);
                    }
                }

                for (int i = 0; i < lore.size(); i++) {
                    String line = lore.get(i);

                    if (line.contains("%stats_str%")) {
                        Integer hpValue = container.get(new NamespacedKey(plugin, "STR"), PersistentDataType.INTEGER);
                        if (hpValue != null) {
                            line = line.replace("%stats_str%", String.valueOf(hpValue));
                        } else {
                            // Nếu không tìm thấy giá trị HP, bạn có thể thực hiện một xử lý phù hợp ở đây, ví dụ:
                            line = line.replace("%stats_str%", "N/A");
                            plugin.getLogger().warning("STR value not found in item metadata.");
                        }
                    }

                    if (line.contains("%stats_hp%")) {
                        Integer hpValue = container.get(new NamespacedKey(plugin, "HP"), PersistentDataType.INTEGER);
                        if (hpValue != null) {
                            line = line.replace("%stats_hp%", String.valueOf(hpValue));
                        } else {
                            // Nếu không tìm thấy giá trị HP, bạn có thể thực hiện một xử lý phù hợp ở đây, ví dụ:
                            line = line.replace("%stats_hp%", "N/A");
                            plugin.getLogger().warning("HP value not found in item metadata.");
                        }
                    }

                    if (line.contains("%stats_def%") && container.has(new NamespacedKey(plugin, "DEF"), PersistentDataType.INTEGER)) {
                        Integer defValue = container.get(new NamespacedKey(plugin, "DEF"), PersistentDataType.INTEGER);
                        if (defValue != null) {
                            line = line.replace("%stats_def%", String.valueOf(defValue));
                        } else {
                            // Nếu không tìm thấy giá trị DEF, bạn có thể thực hiện một xử lý phù hợp ở đây, ví dụ:
                            line = line.replace("%stats_def%", "N/A");
                            plugin.getLogger().warning("DEF value not found in item metadata.");
                        }
                    }

                    if (line.contains("%stats_dex%") && container.has(new NamespacedKey(plugin, "DEX"), PersistentDataType.INTEGER)) {
                        Integer defValue = container.get(new NamespacedKey(plugin, "DEX"), PersistentDataType.INTEGER);
                        if (defValue != null) {
                            line = line.replace("%stats_dex%", String.valueOf(defValue));
                        } else {
                            // Nếu không tìm thấy giá trị DEF, bạn có thể thực hiện một xử lý phù hợp ở đây, ví dụ:
                            line = line.replace("%stats_dex%", "N/A");
                            plugin.getLogger().warning("DEX value not found in item metadata.");
                        }
                    }

                    if (line.contains("%stats_mp%") && container.has(new NamespacedKey(plugin, "MP"), PersistentDataType.INTEGER)) {
                        Integer defValue = container.get(new NamespacedKey(plugin, "MP"), PersistentDataType.INTEGER);
                        if (defValue != null) {
                            line = line.replace("%stats_mp%", String.valueOf(defValue));
                        } else {
                            // Nếu không tìm thấy giá trị DEF, bạn có thể thực hiện một xử lý phù hợp ở đây, ví dụ:
                            line = line.replace("%stats_mp%", "N/A");
                            plugin.getLogger().warning("MP value not found in item metadata.");
                        }
                    }

                    if (line.contains("%stats_spd%") && container.has(new NamespacedKey(plugin, "SPD"), PersistentDataType.INTEGER)) {
                        Integer defValue = container.get(new NamespacedKey(plugin, "SPD"), PersistentDataType.INTEGER);
                        if (defValue != null) {
                            line = line.replace("%stats_spd%", String.valueOf(defValue));
                        } else {
                            // Nếu không tìm thấy giá trị DEF, bạn có thể thực hiện một xử lý phù hợp ở đây, ví dụ:
                            line = line.replace("%stats_spd%", "N/A");
                            plugin.getLogger().warning("SPD value not found in item metadata.");
                        }
                    }
                    line = ChatColor.translateAlternateColorCodes('&', line); // Thêm dòng này để chuyển đổi màu cho dòng lore
                    coloredLore.set(i, line);
                }

                meta.setLore(coloredLore);

                // Thiết lập enchantments, flags và stats
                ConfigurationSection enchantsSection = config.getConfigurationSection("item.enchants");
                if (enchantsSection != null) {
                    for (String key : enchantsSection.getKeys(false)) {
                        int level = enchantsSection.getInt(key);
                        meta.addEnchant(Enchantment.getByKey(NamespacedKey.minecraft(key)), level, true);
                    }
                }

                ConfigurationSection flagsSection = config.getConfigurationSection("item.flags");
                if (flagsSection != null) {
                    for (String key : flagsSection.getKeys(false)) {
                        meta.addItemFlags(ItemFlag.valueOf(key));
                    }
                }

                itemStack.setItemMeta(meta);
            }
        }

        return itemStack;
    }

    public void loadItemsRecursive(File folder, List<String> fileNames) {
        File[] files = folder.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    // If it's a directory, recursively load items from it
                    loadItemsRecursive(file, fileNames);
                } else if (file.isFile() && file.getName().endsWith(".yml")) {
                    // If it's a file with .yml extension, add its name to the list
                    fileNames.add(file.getName().replace(".yml", ""));
                }
            }
        }
    }
    public ItemStack loadItemFromFileWithName(String fileName) {
        File itemsFolder = new File(plugin.getDataFolder(), "items");
        if (!itemsFolder.exists() || !itemsFolder.isDirectory()) {
            plugin.getLogger().warning("Item folder not found.");
            return null;
        }

        File[] subFolders = itemsFolder.listFiles(File::isDirectory);
        if (subFolders != null) {
            for (File subFolder : subFolders) {
                File file = new File(subFolder, fileName + ".yml");
                if (file.exists()) {
                    plugin.getLogger().info("Found file: " + file.getAbsolutePath());
                    return loadItemFromFile(file); // Chỉ cần gọi loadItemFromFile và trả về ItemStack
                }
            }
        }
        plugin.getLogger().info("File not found: " + fileName);
        return null;
    }

    public int getStatFromItem(ItemStack item, String statName) {
        if (item != null && isArmor(item)) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                PersistentDataContainer container = meta.getPersistentDataContainer();
                NamespacedKey key = new NamespacedKey(plugin, statName);
                if (container.has(key, PersistentDataType.INTEGER)) {
                    return container.get(key, PersistentDataType.INTEGER);
                }
            }
        }
        return 0; // Trả về 0 nếu không tìm thấy chỉ số trong ItemStack
    }

    public boolean isArmor(ItemStack item) {
        Material type = item.getType();
        return type == Material.LEATHER_HELMET || type == Material.LEATHER_CHESTPLATE || type == Material.LEATHER_LEGGINGS ||
                type == Material.LEATHER_BOOTS || type == Material.IRON_HELMET || type == Material.IRON_CHESTPLATE ||
                type == Material.IRON_LEGGINGS || type == Material.IRON_BOOTS || type == Material.GOLDEN_HELMET ||
                type == Material.GOLDEN_CHESTPLATE || type == Material.GOLDEN_LEGGINGS || type == Material.GOLDEN_BOOTS ||
                type == Material.DIAMOND_HELMET || type == Material.DIAMOND_CHESTPLATE || type == Material.DIAMOND_LEGGINGS ||
                type == Material.DIAMOND_BOOTS || type == Material.NETHERITE_HELMET || type == Material.NETHERITE_CHESTPLATE ||
                type == Material.NETHERITE_LEGGINGS || type == Material.NETHERITE_BOOTS;
    }

}
