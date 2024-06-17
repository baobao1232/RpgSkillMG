package king.rpgtest.ItemSystem;

import king.rpgtest.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import javax.naming.Name;
import java.io.File;
import java.util.*;

import static io.lumine.mythic.core.utils.RandomUtil.random;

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

    public ItemStack loadItemFromFile(File file) {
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

                String fileNameWithExtension = file.getName(); // Tên tệp với phần mở rộng .yml
                String fileName = fileNameWithExtension.substring(0, fileNameWithExtension.lastIndexOf('.')); // Loại bỏ phần mở rộng
                NamespacedKey file_key = new NamespacedKey(plugin, "filename");
                meta.getPersistentDataContainer().set(file_key, PersistentDataType.STRING, fileName);


                // Thiết lập tên và lore
                String displayName = config.getString("item.name");
                displayName = ChatColor.translateAlternateColorCodes('&', displayName);
                meta.setDisplayName(displayName);

                if (config.contains("item.model_data")) {
                    int modelData = config.getInt("item.model_data");
                    meta.setCustomModelData(modelData);
                }

                String update_item = config.getString("item.update");
                if(update_item != null){
                    NamespacedKey update_itemkey = new NamespacedKey(plugin, "update");
                    meta.getPersistentDataContainer().set(update_itemkey, PersistentDataType.STRING, update_item);
                }

                double chanceUP = config.getDouble("item.chance_up", 0.0);
                if (chanceUP != 0.0) {
                    NamespacedKey chanceUPKey = new NamespacedKey(plugin, "chance_up");
                    meta.getPersistentDataContainer().set(chanceUPKey, PersistentDataType.DOUBLE, chanceUP);
                }

                String item_type = config.getString("item.type-item");
                if(item_type != null){
                    NamespacedKey itemTypeKey = new NamespacedKey(plugin, "type-item");
                    meta.getPersistentDataContainer().set(itemTypeKey, PersistentDataType.STRING, item_type);
                }

                Integer hp_regen = config.getInt("item.hp_regen");
                if (hp_regen != null && hp_regen > 0) {
                    NamespacedKey hpregen_key = new NamespacedKey(plugin, "hp_regen");
                    meta.getPersistentDataContainer().set(hpregen_key, PersistentDataType.INTEGER, hp_regen);
                }

                Integer mana_regen = config.getInt("item.mana_regen");
                if (mana_regen != null && mana_regen > 0) {
                    NamespacedKey manaregen_key = new NamespacedKey(plugin, "mana_regen");
                    meta.getPersistentDataContainer().set(manaregen_key, PersistentDataType.INTEGER, mana_regen);
                }

                if ((hp_regen == null || hp_regen <= 0) && (mana_regen == null || mana_regen <= 0)) {
                    UUID itemUUID = UUID.randomUUID();
                    NamespacedKey uuidKey = new NamespacedKey(plugin, "uuid_item");
                    PersistentDataType<String, String> dataType = PersistentDataType.STRING;
                    meta.getPersistentDataContainer().set(uuidKey, dataType, itemUUID.toString());
                }

                if(isArmor(itemStack) || isWeapon(itemStack) || itemStack.getType() == Material.FLINT_AND_STEEL){
                    Integer update_lv = config.getInt("item.update_lv");
                    if(update_lv != null){
                        NamespacedKey update_lvkey = new NamespacedKey(plugin, "update_lv");
                        meta.getPersistentDataContainer().set(update_lvkey, PersistentDataType.INTEGER, update_lv);
                    }

                    Integer durability = config.getInt("item.durability");
                    if(durability != null){
                        NamespacedKey durability_key = new NamespacedKey(plugin, "durability");
                        meta.getPersistentDataContainer().set(durability_key, PersistentDataType.INTEGER, durability);
                    }

                }

                List<String> lore = config.getStringList("item.lore");
                List<String> coloredLore = new ArrayList<>();

                for (String line : lore) {
                    coloredLore.add(ChatColor.translateAlternateColorCodes('&', line));
                }

                PersistentDataContainer container = meta.getPersistentDataContainer();
//                ConfigurationSection statsSection = config.getConfigurationSection("item.stats");
//                if (statsSection != null) {
//                    for (String key : statsSection.getKeys(false)) {
//                        if (statsSection.isInt(key)) {
//                            int statValue = statsSection.getInt(key);
//                            // Nếu giá trị là một con số nguyên, sử dụng giá trị từ file YAML
//                            plugin.getLogger().info("Loaded stat '" + key + "' with value: " + statValue);
//                            container.set(new NamespacedKey(plugin, key), PersistentDataType.INTEGER, statValue);
//                        } else if (statsSection.isString(key)) {
//                            // Nếu giá trị là một chuỗi, giả sử đó là một phạm vi để random
//                            String statRange = statsSection.getString(key);
//                            String[] range = statRange.split("-");
//                            if (range.length == 2) {
//                                try {
//                                    int min = Integer.parseInt(range[0]);
//                                    int max = Integer.parseInt(range[1]);
//                                    int randomValue = randomInRange(min, max);
//                                    plugin.getLogger().info("Randomly generated stat '" + key + "' with value: " + randomValue);
//                                    container.set(new NamespacedKey(plugin, key), PersistentDataType.INTEGER, randomValue);
//                                } catch (NumberFormatException e) {
//                                    plugin.getLogger().warning("Invalid stat range format for '" + key + "' in file: " + file.getName());
//                                }
//                            } else {
//                                plugin.getLogger().warning("Invalid stat range format for '" + key + "' in file: " + file.getName());
//                            }
//                        }
//                    }
//                }
//
//                ConfigurationSection requiredStatsSection = config.getConfigurationSection("item.required_stats");
//                if (requiredStatsSection != null) {
//                    for (String key : requiredStatsSection.getKeys(false)) {
//                        if (requiredStatsSection.isInt(key)) {
//                            int statValue = requiredStatsSection.getInt(key);
//                            // Nếu giá trị là một con số nguyên, sử dụng giá trị từ file YAML
//                            plugin.getLogger().info("Loaded required stat '" + key + "' with value: " + statValue);
//                            container.set(new NamespacedKey(plugin, "required_" + key), PersistentDataType.INTEGER, statValue);
//                        } else if (requiredStatsSection.isString(key)) {
//                            // Nếu giá trị là một chuỗi, giả sử đó là một phạm vi để random
//                            String statRange = requiredStatsSection.getString(key);
//                            String[] range = statRange.split("-");
//                            if (range.length == 2) {
//                                try {
//                                    int min = Integer.parseInt(range[0]);
//                                    int max = Integer.parseInt(range[1]);
//                                    int randomValue = randomInRange(min, max);
//                                    plugin.getLogger().info("Randomly generated required stat '" + key + "' with value: " + randomValue);
//                                    container.set(new NamespacedKey(plugin, "required_" + key), PersistentDataType.INTEGER, randomValue);
//                                } catch (NumberFormatException e) {
//                                    plugin.getLogger().warning("Invalid required stat range format for '" + key + "' in file: " + file.getName());
//                                }
//                            } else {
//                                plugin.getLogger().warning("Invalid required stat range format for '" + key + "' in file: " + file.getName());
//                            }
//                        }
//                    }
//                }

                // Thiết lập level required
                Integer level_required = config.getInt("item.level_required");
                if(level_required != null){
                    int levelRequired = config.getInt("item.level_required");
                    container.set(new NamespacedKey(plugin, "level_required"), PersistentDataType.INTEGER, levelRequired);
                }

                if (isWeapon(itemStack) || isArmor(itemStack) || itemStack.getType() == Material.FLINT_AND_STEEL) {
                    NamespacedKey unidentifiedKey = new NamespacedKey(plugin, "unidentified");
                    meta.getPersistentDataContainer().set(unidentifiedKey, PersistentDataType.BYTE, (byte) 1);
                    coloredLore.clear(); // Xóa tất cả lore hiện có
                    String  levelundefind = config.getString("item.level_required");

                    coloredLore.add(ChatColor.translateAlternateColorCodes('&', "&a\uEA6E 뀁 \uEA72\uEA6F\uEA6E\uEA6C"));
                    coloredLore.add(ChatColor.translateAlternateColorCodes('&', "&a\uEA6E 뀁 \uEA72\uEA6F\uEA6E\uEA6C       &7Level: &c"+ levelundefind));
                    coloredLore.add(ChatColor.translateAlternateColorCodes('&', "&a\uEA6E 뀁 \uEA72\uEA6F\uEA6E\uEA6C       &7Chưa giám định"));
                    coloredLore.add(ChatColor.translateAlternateColorCodes('&', "&a\uEA6E 뀁 \uEA72\uEA6F\uEA6E\uEA6C"));
                    coloredLore.add(ChatColor.translateAlternateColorCodes('&', "&a\uEA6E 뀎 &f\uEA72\uEA6F\uEA6E\uEA6C"));
                }else{
                    String stats = config.getString("item.stats");
                    if(stats != null){
                        for (int i = 0; i < lore.size(); i++) {
                            String line = lore.get(i);

                            // Xử lý placeholder cho stats trong lore
                            line = replacePlaceholder(line, "%stats_str%", container, new NamespacedKey(plugin, "STR"), PersistentDataType.INTEGER, "N/A", "STR value not found in item metadata.");
                            line = replacePlaceholder(line, "%stats_hp%", container, new NamespacedKey(plugin, "HP"), PersistentDataType.INTEGER, "N/A", "HP value not found in item metadata.");
                            line = replacePlaceholder(line, "%stats_def%", container, new NamespacedKey(plugin, "DEF"), PersistentDataType.INTEGER, "N/A", "DEF value not found in item metadata.");
                            line = replacePlaceholder(line, "%stats_dex%", container, new NamespacedKey(plugin, "DEX"), PersistentDataType.INTEGER, "N/A", "DEX value not found in item metadata.");
                            line = replacePlaceholder(line, "%stats_mp%", container, new NamespacedKey(plugin, "MP"), PersistentDataType.INTEGER, "N/A", "MP value not found in item metadata.");
                            line = replacePlaceholder(line, "%stats_ap%", container, new NamespacedKey(plugin, "AP"), PersistentDataType.INTEGER, "N/A", "AP value not found in item metadata.");
                            line = replacePlaceholder(line, "%stats_spd%", container, new NamespacedKey(plugin, "SPD"), PersistentDataType.INTEGER, "N/A", "SPD value not found in item metadata.");
                            line = replacePlaceholder(line, "%stats_dura%", container, new NamespacedKey(plugin, "durability"), PersistentDataType.INTEGER, "N/A", "Durability value not found in item metadata.");
                            line = replacePlaceholder(line, "%level_required%", container, new NamespacedKey(plugin, "level_required"), PersistentDataType.INTEGER, "N/A", "Required level value not found in item metadata.");

                            line = replacePlaceholder(line, "%required_stats_str%", container, new NamespacedKey(plugin, "required_STR"), PersistentDataType.INTEGER, "N/A", "Required STR value not found in item metadata.");
                            line = replacePlaceholder(line, "%required_stats_def%", container, new NamespacedKey(plugin, "required_DEF"), PersistentDataType.INTEGER, "N/A", "Required DEF value not found in item metadata.");
                            line = replacePlaceholder(line, "%required_stats_dex%", container, new NamespacedKey(plugin, "required_DEX"), PersistentDataType.INTEGER, "N/A", "Required DEX value not found in item metadata.");
                            line = replacePlaceholder(line, "%required_stats_mp%", container, new NamespacedKey(plugin, "required_MP"), PersistentDataType.INTEGER, "N/A", "Required MP value not found in item metadata.");
                            line = replacePlaceholder(line, "%required_stats_ap%", container, new NamespacedKey(plugin, "required_AP"), PersistentDataType.INTEGER, "N/A", "Required AP value not found in item metadata.");

                            line = ChatColor.translateAlternateColorCodes('&', line);
                            coloredLore.set(i, line);
                        }
                    }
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

                if (isWeapon(itemStack) || isArmor(itemStack) || itemStack.getType() == Material.FLINT_AND_STEEL) {
                    // Thiết lập dữ liệu metadata cho vũ khí
                    if (isWeapon(itemStack)) {
                        container.set(new NamespacedKey(plugin, "lvcuonghoa"), PersistentDataType.INTEGER, 0);
                        container.set(new NamespacedKey(plugin, "STR_UP"), PersistentDataType.INTEGER, 0);
                        container.set(new NamespacedKey(plugin, "DEX_UP"), PersistentDataType.INTEGER, 0);
                        container.set(new NamespacedKey(plugin, "AP_UP"), PersistentDataType.INTEGER, 0);
                    }
                    // Thiết lập dữ liệu metadata cho giáp
                    else if (isArmor(itemStack)) {
                        container.set(new NamespacedKey(plugin, "lvcuonghoa"), PersistentDataType.INTEGER, 0);
                        container.set(new NamespacedKey(plugin, "STR_UP"), PersistentDataType.INTEGER, 0);
                        container.set(new NamespacedKey(plugin, "HP_UP"), PersistentDataType.INTEGER, 0);
                        container.set(new NamespacedKey(plugin, "DEF_UP"), PersistentDataType.INTEGER, 0);
                        container.set(new NamespacedKey(plugin, "DEX_UP"), PersistentDataType.INTEGER, 0);
                        container.set(new NamespacedKey(plugin, "MP_UP"), PersistentDataType.INTEGER, 0);
                        container.set(new NamespacedKey(plugin, "SPD_UP"), PersistentDataType.INTEGER, 0);
                    }
                    else if(itemStack.getType() == Material.FLINT_AND_STEEL){
                        container.set(new NamespacedKey(plugin, "lvcuonghoa"), PersistentDataType.INTEGER, 0);
                        container.set(new NamespacedKey(plugin, "STR_UP"), PersistentDataType.INTEGER, 0);
                        container.set(new NamespacedKey(plugin, "DEX_UP"), PersistentDataType.INTEGER, 0);
                        container.set(new NamespacedKey(plugin, "AP_UP"), PersistentDataType.INTEGER, 0);
                    }
                }

                itemStack.setItemMeta(meta);
            }
        }

        return itemStack;
    }

    public ItemStack loadLoreGiamDinh(File file) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        ItemStack itemStack = null;

        if (config.contains("item")) {
            ConfigurationSection itemsSection = config.getConfigurationSection("item");
            List<ItemEntry> itemEntries = new ArrayList<>();

            for (String key : itemsSection.getKeys(false)) {
                ConfigurationSection itemSection = itemsSection.getConfigurationSection(key);
                if (itemSection != null) {
                    int rate = itemSection.getInt("rate", 0);
                    itemEntries.add(new ItemEntry(key, rate));
                }
            }

            if (!itemEntries.isEmpty()) {
                String selectedItemKey = selectItemBasedOnRate(itemEntries);
                ConfigurationSection selectedItemSection = itemsSection.getConfigurationSection(selectedItemKey);

                if (selectedItemSection != null) {
                    Material material = Material.getMaterial(selectedItemSection.getString("type"));
                    if (material != null) {
                        itemStack = new ItemStack(material);
                        ItemMeta meta = itemStack.getItemMeta();
                        if (meta != null) {
                            setItemMeta(selectedItemSection, meta, itemStack);
                        }
                    } else {
                        System.out.println("Invalid material type specified in file: " + file.getName());
                        return new ItemStack(Material.AIR);
                    }
                }
            } else {
                System.out.println("No items found in 'item' section in file: " + file.getName());
                return new ItemStack(Material.PAPER);
            }
        } else {
            System.out.println("Missing 'item' section in file: " + file.getName());
            return new ItemStack(Material.PAPER);
        }

        return itemStack;
    }

    private void setItemMeta(ConfigurationSection config, ItemMeta meta, ItemStack itemStack) {
        List<String> lore = config.getStringList("lore");
        List<String> coloredLore = new ArrayList<>();

        for (String line : lore) {
            coloredLore.add(ChatColor.translateAlternateColorCodes('&', line));
        }

        PersistentDataContainer container = meta.getPersistentDataContainer();

        String displayName = config.getString("name");
        if (displayName != null) {
            displayName = ChatColor.translateAlternateColorCodes('&', displayName);
            meta.setDisplayName(displayName);
        }

        if (config.contains("model_data")) {
            int modelData = config.getInt("model_data");
            meta.setCustomModelData(modelData);
        }

        if (config.contains("chance_up")) {
            double chanceUP = config.getDouble("chance_up", 0.0);
            NamespacedKey chanceUPKey = new NamespacedKey(plugin, "chance_up");
            container.set(chanceUPKey, PersistentDataType.DOUBLE, chanceUP);
        }

        if (config.contains("update")) {
            String update_item = config.getString("update");
            NamespacedKey update_itemkey = new NamespacedKey(plugin, "update");
            container.set(update_itemkey, PersistentDataType.STRING, update_item);
        }

        if (config.contains("update_lv")) {
            int update_lv = config.getInt("update_lv");
            NamespacedKey update_lvkey = new NamespacedKey(plugin, "update_lv");
            container.set(update_lvkey, PersistentDataType.INTEGER, update_lv);
        }

        if (config.contains("type-item")) {
            String item_type = config.getString("type-item");
            NamespacedKey itemTypeKey = new NamespacedKey(plugin, "type-item");
            container.set(itemTypeKey, PersistentDataType.STRING, item_type);
        }

        if (config.contains("durability")) {
            int durability = config.getInt("durability");
            NamespacedKey durability_key = new NamespacedKey(plugin, "durability");
            container.set(durability_key, PersistentDataType.INTEGER, durability);
        }

        UUID itemUUID = UUID.randomUUID();
        NamespacedKey uuidKey = new NamespacedKey(plugin, "uuid_item");
        container.set(uuidKey, PersistentDataType.STRING, itemUUID.toString());

        ConfigurationSection statsSection = config.getConfigurationSection("item.stats");
        if (statsSection != null) {
            for (String key : statsSection.getKeys(false)) {
                if (statsSection.isInt(key)) {
                    int statValue = statsSection.getInt(key);
                    // Nếu giá trị là một con số nguyên, sử dụng giá trị từ file YAML
                    plugin.getLogger().info("Loaded stat '" + key + "' with value: " + statValue);
                    container.set(new NamespacedKey(plugin, key), PersistentDataType.INTEGER, statValue);
                } else if (statsSection.isString(key)) {
                    // Nếu giá trị là một chuỗi, giả sử đó là một phạm vi để random
                    String statRange = statsSection.getString(key);
                    String[] range = statRange.split("-");
                    if (range.length == 2) {
                        try {
                            int min = Integer.parseInt(range[0]);
                            int max = Integer.parseInt(range[1]);
                            int randomValue = randomInRange(min, max);
                            plugin.getLogger().info("Randomly generated stat '" + key + "' with value: " + randomValue);
                            container.set(new NamespacedKey(plugin, key), PersistentDataType.INTEGER, randomValue);
                        } catch (NumberFormatException e) {
                            plugin.getLogger().warning("Invalid stat range format for '" + key + "' in file: " + file.getName());
                        }
                    } else {
                        plugin.getLogger().warning("Invalid stat range format for '" + key + "' in file: " + file.getName());
                    }
                }
            }
        }

        ConfigurationSection requiredStatsSection = config.getConfigurationSection("item.required_stats");
        if (requiredStatsSection != null) {
            for (String key : requiredStatsSection.getKeys(false)) {
                if (requiredStatsSection.isInt(key)) {
                    int statValue = requiredStatsSection.getInt(key);
                    // Nếu giá trị là một con số nguyên, sử dụng giá trị từ file YAML
                    plugin.getLogger().info("Loaded required stat '" + key + "' with value: " + statValue);
                    container.set(new NamespacedKey(plugin, "required_" + key), PersistentDataType.INTEGER, statValue);
                } else if (requiredStatsSection.isString(key)) {
                    // Nếu giá trị là một chuỗi, giả sử đó là một phạm vi để random
                    String statRange = requiredStatsSection.getString(key);
                    String[] range = statRange.split("-");
                    if (range.length == 2) {
                        try {
                            int min = Integer.parseInt(range[0]);
                            int max = Integer.parseInt(range[1]);
                            int randomValue = randomInRange(min, max);
                            plugin.getLogger().info("Randomly generated required stat '" + key + "' with value: " + randomValue);
                            container.set(new NamespacedKey(plugin, "required_" + key), PersistentDataType.INTEGER, randomValue);
                        } catch (NumberFormatException e) {
                            plugin.getLogger().warning("Invalid required stat range format for '" + key + "' in file: " + file.getName());
                        }
                    } else {
                        plugin.getLogger().warning("Invalid required stat range format for '" + key + "' in file: " + file.getName());
                    }
                }
            }
        }

        String levelRequiredConfig = config.getString("item.level_required");
        if (levelRequiredConfig != null && levelRequiredConfig.contains("-")) {
            String[] parts = levelRequiredConfig.split("-");
            if (parts.length == 2) {
                try {
                    int min = Integer.parseInt(parts[0].trim());
                    int max = Integer.parseInt(parts[1].trim());

                    // Kiểm tra xem min và max có hợp lệ không (ví dụ min <= max)
                    if (min <= max) {
                        // Sinh ra giá trị ngẫu nhiên từ min đến max
                        Random random = new Random();
                        int randomLevel = random.nextInt(max - min + 1) + min;

                        // Gán giá trị ngẫu nhiên vào thuộc tính "level_required" của container
                        container.set(new NamespacedKey(plugin, "level_required"), PersistentDataType.INTEGER, randomLevel);
                    } else {
                        // Xử lý trường hợp min > max (trường hợp không hợp lệ)
                        // Thực hiện xử lý phù hợp với logic của bạn
                    }
                } catch (NumberFormatException e) {
                    // Xử lý nếu không thể chuyển đổi thành số nguyên
                    e.printStackTrace();
                }
            }
        }

        String stats = config.getString("item.stats");
        if(stats != null){
            for (int i = 0; i < lore.size(); i++) {
                String line = lore.get(i);

                // Xử lý placeholder cho stats trong lore
                line = replacePlaceholder(line, "%stats_str%", container, new NamespacedKey(plugin, "STR"), PersistentDataType.INTEGER, "N/A", "STR value not found in item metadata.");
                line = replacePlaceholder(line, "%stats_hp%", container, new NamespacedKey(plugin, "HP"), PersistentDataType.INTEGER, "N/A", "HP value not found in item metadata.");
                line = replacePlaceholder(line, "%stats_def%", container, new NamespacedKey(plugin, "DEF"), PersistentDataType.INTEGER, "N/A", "DEF value not found in item metadata.");
                line = replacePlaceholder(line, "%stats_dex%", container, new NamespacedKey(plugin, "DEX"), PersistentDataType.INTEGER, "N/A", "DEX value not found in item metadata.");
                line = replacePlaceholder(line, "%stats_mp%", container, new NamespacedKey(plugin, "MP"), PersistentDataType.INTEGER, "N/A", "MP value not found in item metadata.");
                line = replacePlaceholder(line, "%stats_ap%", container, new NamespacedKey(plugin, "AP"), PersistentDataType.INTEGER, "N/A", "AP value not found in item metadata.");
                line = replacePlaceholder(line, "%stats_spd%", container, new NamespacedKey(plugin, "SPD"), PersistentDataType.INTEGER, "N/A", "SPD value not found in item metadata.");
                line = replacePlaceholder(line, "%stats_dura%", container, new NamespacedKey(plugin, "durability"), PersistentDataType.INTEGER, "N/A", "Durability value not found in item metadata.");
                line = replacePlaceholder(line, "%level_required%", container, new NamespacedKey(plugin, "level_required"), PersistentDataType.INTEGER, "N/A", "Required level value not found in item metadata.");

                line = replacePlaceholder(line, "%required_stats_str%", container, new NamespacedKey(plugin, "required_STR"), PersistentDataType.INTEGER, "N/A", "Required STR value not found in item metadata.");
                line = replacePlaceholder(line, "%required_stats_def%", container, new NamespacedKey(plugin, "required_DEF"), PersistentDataType.INTEGER, "N/A", "Required DEF value not found in item metadata.");
                line = replacePlaceholder(line, "%required_stats_dex%", container, new NamespacedKey(plugin, "required_DEX"), PersistentDataType.INTEGER, "N/A", "Required DEX value not found in item metadata.");
                line = replacePlaceholder(line, "%required_stats_mp%", container, new NamespacedKey(plugin, "required_MP"), PersistentDataType.INTEGER, "N/A", "Required MP value not found in item metadata.");
                line = replacePlaceholder(line, "%required_stats_ap%", container, new NamespacedKey(plugin, "required_AP"), PersistentDataType.INTEGER, "N/A", "Required AP value not found in item metadata.");

                line = ChatColor.translateAlternateColorCodes('&', line);
                coloredLore.set(i, line);
            }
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

        if (isWeapon(itemStack) || isArmor(itemStack) || itemStack.getType() == Material.FLINT_AND_STEEL) {
            // Thiết lập dữ liệu metadata cho vũ khí
            if (isWeapon(itemStack)) {
                container.set(new NamespacedKey(plugin, "lvcuonghoa"), PersistentDataType.INTEGER, 0);
                container.set(new NamespacedKey(plugin, "STR_UP"), PersistentDataType.INTEGER, 0);
                container.set(new NamespacedKey(plugin, "DEX_UP"), PersistentDataType.INTEGER, 0);
                container.set(new NamespacedKey(plugin, "AP_UP"), PersistentDataType.INTEGER, 0);
            }
            // Thiết lập dữ liệu metadata cho giáp
            else if (isArmor(itemStack)) {
                container.set(new NamespacedKey(plugin, "lvcuonghoa"), PersistentDataType.INTEGER, 0);
                container.set(new NamespacedKey(plugin, "STR_UP"), PersistentDataType.INTEGER, 0);
                container.set(new NamespacedKey(plugin, "HP_UP"), PersistentDataType.INTEGER, 0);
                container.set(new NamespacedKey(plugin, "DEF_UP"), PersistentDataType.INTEGER, 0);
                container.set(new NamespacedKey(plugin, "DEX_UP"), PersistentDataType.INTEGER, 0);
                container.set(new NamespacedKey(plugin, "MP_UP"), PersistentDataType.INTEGER, 0);
                container.set(new NamespacedKey(plugin, "SPD_UP"), PersistentDataType.INTEGER, 0);
            }
            else if (itemStack.getType() == Material.FLINT_AND_STEEL){
                container.set(new NamespacedKey(plugin, "lvcuonghoa"), PersistentDataType.INTEGER, 0);
                container.set(new NamespacedKey(plugin, "STR_UP"), PersistentDataType.INTEGER, 0);
                container.set(new NamespacedKey(plugin, "DEX_UP"), PersistentDataType.INTEGER, 0);
                container.set(new NamespacedKey(plugin, "AP_UP"), PersistentDataType.INTEGER, 0);
            }
        }

        itemStack.setItemMeta(meta);
    }

    private String selectItemBasedOnRate(List<ItemEntry> itemEntries) {
        int totalRate = 0;
        for (ItemEntry entry : itemEntries) {
            totalRate += entry.getRate();
        }

        int randomValue = random.nextInt(totalRate);
        int cumulativeRate = 0;
        for (ItemEntry entry : itemEntries) {
            cumulativeRate += entry.getRate();
            if (randomValue < cumulativeRate) {
                return entry.getKey();
            }
        }

        // Fallback, should never reach here if rates are set up correctly
        return itemEntries.get(0).getKey();
    }

    private static class ItemEntry {
        private final String key;
        private final int rate;

        public ItemEntry(String key, int rate) {
            this.key = key;
            this.rate = rate;
        }

        public String getKey() {
            return key;
        }

        public int getRate() {
            return rate;
        }
    }

    public boolean isItemUnidentified(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }

        NamespacedKey unidentifiedKey = new NamespacedKey(plugin, "unidentified");
        PersistentDataContainer container = meta.getPersistentDataContainer();

        // Kiểm tra giá trị của cờ "unidentified"
        if (container.has(unidentifiedKey, PersistentDataType.BYTE)) {
            Byte value = container.get(unidentifiedKey, PersistentDataType.BYTE);
            return value != null && value == 1;
        }

        return false;
    }

    public void moveItemToPlayerInventory(Player player, ItemStack item) {
        HashMap<Integer, ItemStack> excessItems = player.getInventory().addItem(item);
        if (!excessItems.isEmpty()) {
            // Nếu không đủ chỗ trong kho chứa, thả item ra ngoài
            player.getWorld().dropItem(player.getLocation(), item);
            player.sendMessage("Kho chứa của bạn đã đầy, vật phẩm đã được thả ra ngoài.");
        } else {
            //player.sendMessage("Vật phẩm đã được trả lại vào kho chứa.");
        }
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

        return loadItemFromFileRecursive(itemsFolder, fileName);
    }

    public ItemStack loadItemFromFileWithNameForGiamDinh(String fileName) {
        File itemsFolder = new File(plugin.getDataFolder(), "items");
        if (!itemsFolder.exists() || !itemsFolder.isDirectory()) {
            plugin.getLogger().warning("Item folder not found.");
            return null;
        }

        return loadItemFromFileRecursiveForGiamDinh(itemsFolder, fileName);
    }

    private ItemStack loadItemFromFileRecursive(File folder, String fileName) {
        File[] files = folder.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    // Nếu là thư mục, tiếp tục đệ quy vào thư mục con
                    ItemStack itemStack = loadItemFromFileRecursive(file, fileName);
                    if (itemStack != null) {
                        return itemStack;
                    }
                } else if (file.getName().equalsIgnoreCase(fileName + ".yml")) {
                    // Nếu là tệp YAML có tên khớp, load item từ tệp này và trả về
                    plugin.getLogger().info("Found file: " + file.getAbsolutePath());
                    return loadItemFromFile(file);
                }
            }
        }

        // Trả về null nếu không tìm thấy tệp YAML phù hợp
        plugin.getLogger().info("File not found: " + fileName);
        return null;
    }

    private ItemStack loadItemFromFileRecursiveForGiamDinh(File folder, String fileName) {
        File[] files = folder.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    // Nếu là thư mục, tiếp tục đệ quy vào thư mục con
                    ItemStack itemStack = loadItemFromFileRecursiveForGiamDinh(file, fileName);
                    if (itemStack != null) {
                        return itemStack;
                    }
                } else if (file.getName().equalsIgnoreCase(fileName + ".yml")) {
                    // Nếu là tệp YAML có tên khớp, load item từ tệp này và trả về
                    plugin.getLogger().info("Found file: " + file.getAbsolutePath());
                    return loadLoreGiamDinh(file);
                }
            }
        }

        // Trả về null nếu không tìm thấy tệp YAML phù hợp
        plugin.getLogger().info("File not found: " + fileName);
        return null;
    }

    public int getStatFromRings(ItemStack item, String statName){
        if(item != null && isRing(item) || isNecklace(item) || isBracelet(item)){
            ItemMeta meta = item.getItemMeta();
            if(meta != null){
                PersistentDataContainer container = meta.getPersistentDataContainer();
                NamespacedKey key = new NamespacedKey(plugin, statName);
                if(container.has(key, PersistentDataType.INTEGER)){
                    return container.get(key, PersistentDataType.INTEGER);
                }
            }
        }
        return 0;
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

    public int getStatsFromWeap(ItemStack item, String statName) {
        if (item != null && isWeapon(item)) {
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

    public boolean isWeapon(ItemStack item) {
        Material itemType = item.getType();
        return itemType == Material.WOODEN_SWORD ||
                itemType == Material.STONE_SWORD ||
                itemType == Material.IRON_SWORD ||
                itemType == Material.DIAMOND_SWORD ||
                itemType == Material.NETHERITE_SWORD ||
                itemType == Material.WOODEN_AXE ||
                itemType == Material.STONE_AXE ||
                itemType == Material.IRON_AXE ||
                itemType == Material.DIAMOND_AXE ||
                itemType == Material.NETHERITE_AXE;
    }

    public String isDaCuongHa(ItemStack item){
        if(item == null || item.getType() == Material.AIR){
            return "none";
        }

        ItemMeta meta = item.getItemMeta();
        if(meta != null){
            PersistentDataContainer container = meta.getPersistentDataContainer();
            NamespacedKey cuonghoaKey = new NamespacedKey(plugin, "update");
            String cuonghoaValue = container.get(cuonghoaKey, PersistentDataType.STRING);
            // Kiểm tra nếu giá trị của metadata là "weapon" hoặc "armor"
            if (cuonghoaValue != null && (cuonghoaValue.equals("weapon") || cuonghoaValue.equals("armor") || cuonghoaValue.equals("trangsuc"))) {
                return cuonghoaValue;
            }
        }
        return "none";
    }

    public boolean isBinhThuocHP(ItemStack item) {
        if (item != null && item.hasItemMeta()) {
            ItemMeta meta = item.getItemMeta();
            PersistentDataContainer container = meta.getPersistentDataContainer();
            NamespacedKey key = new NamespacedKey(plugin, "hp_regen");
            boolean hasKey = container.has(key, PersistentDataType.INTEGER);
            Bukkit.getLogger().info("isBinhThuocHP: " + hasKey);
            return hasKey;
        }
        return false;
    }

    public boolean isBinhThuocMana(ItemStack item){
        if (item != null && item.hasItemMeta()) {
            ItemMeta meta = item.getItemMeta();
            PersistentDataContainer container = meta.getPersistentDataContainer();
            NamespacedKey keyMana = new NamespacedKey(plugin, "mana_regen");
            boolean hasKey = container.has(keyMana, PersistentDataType.INTEGER);
            Bukkit.getLogger().info("isBinhThuocMana: " + hasKey);
            return hasKey;
        }
        return false;
    }

    public double getBuaTangChance(ItemMeta itemMeta) {
        // Kiểm tra xem item có tồn tại không và có meta không
        if (itemMeta != null) {
            // Định nghĩa NamespacedKey cho chanceUP
            NamespacedKey chanceUPKey = new NamespacedKey(plugin, "chance_up");
            // Kiểm tra xem item có metadata chanceUP không
            if (itemMeta.getPersistentDataContainer().has(chanceUPKey, PersistentDataType.DOUBLE)) {
                // Trả về giá trị chanceUP nếu có metadata chanceUP
                return itemMeta.getPersistentDataContainer().get(chanceUPKey, PersistentDataType.DOUBLE);
            }
        }
        // Trả về 0 nếu không có metadata chanceUP hoặc item không tồn tại
        return 0.0;
    }

    private int randomInRange(int min, int max) {
        return (int) (Math.random() * (max - min + 1)) + min;
    }

    public int getRequiredLevelFromItem(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return 0; // Trả về 0 nếu ItemStack là null hoặc là AIR
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return 0; // Trả về 0 nếu không có meta
        }

        PersistentDataContainer container = meta.getPersistentDataContainer();
        NamespacedKey requiredLevelKey = new NamespacedKey(plugin, "level_required");

        if (container.has(requiredLevelKey, PersistentDataType.INTEGER)) {
            return container.get(requiredLevelKey, PersistentDataType.INTEGER);
        } else {
            return 0; // Trả về 0 nếu không tìm thấy thông tin về level yêu cầu
        }
    }

    public ItemStack getItemFromUUID(UUID itemUUID) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            // Lấy item mà người chơi đang cầm
            ItemStack[] playerItems = player.getInventory().getContents();
            for (ItemStack item : playerItems) {
                if (item != null) {
                    // Kiểm tra xem item có UUID từ metadata khớp với itemUUID không
                    ItemMeta meta = item.getItemMeta();
                    if (meta != null) {
                        PersistentDataContainer container = meta.getPersistentDataContainer();
                        NamespacedKey uuidKey = new NamespacedKey(Main.getPlugin(), "uuid_item");
                        if (container.has(uuidKey, PersistentDataType.STRING)) {
                            String storedUUIDString = container.get(uuidKey, PersistentDataType.STRING);
                            UUID storedUUID = UUID.fromString(storedUUIDString);
                            if (storedUUID.equals(itemUUID)) {
                                return item;
                            }
                        }
                    }
                }
            }
        }
        return null; // Trả về null nếu không tìm thấy item nào có UUID tương ứng
    }

    public HashMap<String, Integer> getRingStats(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            if (isRing(item) || isBracelet(item) || isNecklace(item)) { // Giả sử bạn đã có một phương thức isRing để kiểm tra xem item có phải là một vật phẩm loại "ring" không
                PersistentDataContainer container = meta.getPersistentDataContainer();
                NamespacedKey strKey = new NamespacedKey(Main.getPlugin(), "STR");
                NamespacedKey dexKey = new NamespacedKey(Main.getPlugin(), "DEX");
                NamespacedKey apKey = new NamespacedKey(Main.getPlugin(), "AP");

                NamespacedKey strKey_up = new NamespacedKey(Main.getPlugin(), "STR_UP");
                NamespacedKey dexKey_up = new NamespacedKey(Main.getPlugin(), "DEX_UP");
                NamespacedKey apKey_up = new NamespacedKey(Main.getPlugin(), "AP_UP");

                HashMap<String, Integer> itemStats = new HashMap<>();
                if (container.has(strKey, PersistentDataType.INTEGER)) {
                    int str = container.get(strKey, PersistentDataType.INTEGER);
                    if (container.has(strKey_up, PersistentDataType.INTEGER)) {
                        int str_up = container.get(strKey_up, PersistentDataType.INTEGER);
                        str += str_up; // Cộng giá trị thuộc tính tăng cường vào giá trị chính
                    }
                    itemStats.put("STR", str);
                }
                if (container.has(dexKey, PersistentDataType.INTEGER)) {
                    int dex = container.get(dexKey, PersistentDataType.INTEGER);
                    if (container.has(dexKey_up, PersistentDataType.INTEGER)) {
                        int dex_up = container.get(dexKey_up, PersistentDataType.INTEGER);
                        dex += dex_up; // Cộng giá trị thuộc tính tăng cường vào giá trị chính
                    }
                    itemStats.put("DEX", dex);
                }
                if (container.has(apKey, PersistentDataType.INTEGER)) {
                    int ap = container.get(apKey, PersistentDataType.INTEGER);
                    if (container.has(apKey_up, PersistentDataType.INTEGER)) {
                        int ap_up = container.get(apKey_up, PersistentDataType.INTEGER);
                        ap += ap_up; // Cộng giá trị thuộc tính tăng cường vào giá trị chính
                    }
                    itemStats.put("AP", ap);
                }
                return itemStats;
            }
        }
        return new HashMap<>(); // Trả về một hash map trống nếu không có thông tin về thuộc tính
    }

    public HashMap<String, Integer> getWeaponStats(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            if (isWeapon(item)) {
                PersistentDataContainer container = meta.getPersistentDataContainer();
                NamespacedKey strKey = new NamespacedKey(Main.getPlugin(), "STR");
                NamespacedKey dexKey = new NamespacedKey(Main.getPlugin(), "DEX");
                NamespacedKey apKey = new NamespacedKey(Main.getPlugin(), "AP");

                NamespacedKey strKey_up = new NamespacedKey(Main.getPlugin(), "STR_UP");
                NamespacedKey dexKey_up = new NamespacedKey(Main.getPlugin(), "DEX_UP");
                NamespacedKey apKey_up = new NamespacedKey(Main.getPlugin(), "AP_UP");

                HashMap<String, Integer> itemStats = new HashMap<>();
                if (container.has(strKey, PersistentDataType.INTEGER)) {
                    int str = container.get(strKey, PersistentDataType.INTEGER);
                    if (container.has(strKey_up, PersistentDataType.INTEGER)) {
                        int str_up = container.get(strKey_up, PersistentDataType.INTEGER);
                        str += str_up; // Cộng giá trị thuộc tính tăng cường vào giá trị chính
                    }
                    itemStats.put("STR", str);
                }
                if (container.has(dexKey, PersistentDataType.INTEGER)) {
                    int dex = container.get(dexKey, PersistentDataType.INTEGER);
                    if (container.has(dexKey_up, PersistentDataType.INTEGER)) {
                        int dex_up = container.get(dexKey_up, PersistentDataType.INTEGER);
                        dex += dex_up; // Cộng giá trị thuộc tính tăng cường vào giá trị chính
                    }
                    itemStats.put("DEX", dex);
                }
                if (container.has(apKey, PersistentDataType.INTEGER)) {
                    int ap = container.get(apKey, PersistentDataType.INTEGER);
                    if (container.has(apKey_up, PersistentDataType.INTEGER)) {
                        int ap_up = container.get(apKey_up, PersistentDataType.INTEGER);
                        ap += ap_up; // Cộng giá trị thuộc tính tăng cường vào giá trị chính
                    }
                    itemStats.put("AP", ap);
                }
                return itemStats;
            }
        }
        return new HashMap<>(); // Trả về một hash map trống nếu không có thông tin về thuộc tính
    }

    public HashMap<String, Integer> getItemStats(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            if(isWeapon(item)){
                PersistentDataContainer container = meta.getPersistentDataContainer();
                NamespacedKey strKey = new NamespacedKey(Main.getPlugin(), "STR");
                NamespacedKey dexKey = new NamespacedKey(Main.getPlugin(), "DEX");
                NamespacedKey apKey = new NamespacedKey(Main.getPlugin(), "AP");

                HashMap<String, Integer> itemStats = new HashMap<>();
                if (container.has(strKey, PersistentDataType.INTEGER)) {
                    int str = container.get(strKey, PersistentDataType.INTEGER);
                    itemStats.put("STR", str);
                }
                if (container.has(dexKey, PersistentDataType.INTEGER)) {
                    int dex = container.get(dexKey, PersistentDataType.INTEGER);
                    itemStats.put("DEX", dex);
                }
                if (container.has(apKey, PersistentDataType.INTEGER)) {
                    int ap = container.get(apKey, PersistentDataType.INTEGER);
                    itemStats.put("AP", ap);
                }
                return itemStats;
            }else if(isArmor(item)){
                PersistentDataContainer container = meta.getPersistentDataContainer();
                NamespacedKey strKey = new NamespacedKey(Main.getPlugin(), "STR");
                NamespacedKey dexKey = new NamespacedKey(Main.getPlugin(), "DEX");
                NamespacedKey apKey = new NamespacedKey(Main.getPlugin(), "AP");
                NamespacedKey defKey = new NamespacedKey(Main.getPlugin(), "DEF");
                NamespacedKey mpKey = new NamespacedKey(Main.getPlugin(), "MP");
                NamespacedKey hpKey = new NamespacedKey(Main.getPlugin(), "HP");
                NamespacedKey spdKey = new NamespacedKey(Main.getPlugin(), "SPD");
                // Tương tự với các keys của các thuộc tính khác...

                HashMap<String, Integer> itemStats = new HashMap<>();
                if (container.has(strKey, PersistentDataType.INTEGER)) {
                    int str = container.get(strKey, PersistentDataType.INTEGER);
                    itemStats.put("STR", str);
                }
                if (container.has(dexKey, PersistentDataType.INTEGER)) {
                    int dex = container.get(dexKey, PersistentDataType.INTEGER);
                    itemStats.put("DEX", dex);
                }
                if (container.has(apKey, PersistentDataType.INTEGER)) {
                    int ap = container.get(apKey, PersistentDataType.INTEGER);
                    itemStats.put("AP", ap);
                }
                if (container.has(defKey, PersistentDataType.INTEGER)) {
                    int def = container.get(defKey, PersistentDataType.INTEGER);
                    itemStats.put("DEF", def);
                }
                if (container.has(mpKey, PersistentDataType.INTEGER)) {
                    int mp = container.get(mpKey, PersistentDataType.INTEGER);
                    itemStats.put("MP", mp);
                }
                if (container.has(hpKey, PersistentDataType.INTEGER)) {
                    int hp = container.get(hpKey, PersistentDataType.INTEGER);
                    itemStats.put("HP", hp);
                }
                if (container.has(spdKey, PersistentDataType.INTEGER)) {
                    int spd = container.get(spdKey, PersistentDataType.INTEGER);
                    itemStats.put("SPD", spd);
                }
                // Thêm các thuộc tính khác vào itemStats
                return itemStats;
            }else if(isTrangSuc(item)){
                PersistentDataContainer container = meta.getPersistentDataContainer();
                NamespacedKey strKey = new NamespacedKey(Main.getPlugin(), "STR");
                NamespacedKey dexKey = new NamespacedKey(Main.getPlugin(), "DEX");
                NamespacedKey apKey = new NamespacedKey(Main.getPlugin(), "AP");

                HashMap<String, Integer> itemStats = new HashMap<>();
                if (container.has(strKey, PersistentDataType.INTEGER)) {
                    int str = container.get(strKey, PersistentDataType.INTEGER);
                    itemStats.put("STR", str);
                }
                if (container.has(dexKey, PersistentDataType.INTEGER)) {
                    int dex = container.get(dexKey, PersistentDataType.INTEGER);
                    itemStats.put("DEX", dex);
                }
                if (container.has(apKey, PersistentDataType.INTEGER)) {
                    int ap = container.get(apKey, PersistentDataType.INTEGER);
                    itemStats.put("AP", ap);
                }
                return itemStats;
            }
        }
        return new HashMap<>(); // Trả về một hash map trống nếu không có thông tin về thuộc tính
    }

    private String replacePlaceholder(String line, String placeholder, PersistentDataContainer container, NamespacedKey key, PersistentDataType<?, ?> dataType, String defaultValue, String warningMessage) {
        if (line.contains(placeholder)) {
            Object value = container.get(key, dataType);
            if (value != null) {
                if (key.equals(new NamespacedKey(plugin, "DEX"))) { // Kiểm tra xem key có phải là DEX không
                    double dexValue = Double.parseDouble(String.valueOf(value)); // Chuyển đổi giá trị thành số thực
                    double dexRatio = dexValue * 0.30; // Tính toán tỉ lệ phần trăm
                    String dexPlaceholder = String.format("%.2f", dexRatio);
                    line = line.replace("%stats_dex%", dexPlaceholder);
                } else {
                    line = line.replace(placeholder, String.valueOf(value)); // Thay thế bình thường nếu không phải là stats là dex
                }
            } else {
                line = line.replace(placeholder, defaultValue);
                plugin.getLogger().warning(warningMessage);
            }
        }
        return line;
    }

    public boolean isBuaTangChance(ItemStack item) {
        // Kiểm tra xem item có tồn tại không và có meta không
        if (item != null && item.hasItemMeta()) {
            // Lấy meta của item
            ItemMeta meta = item.getItemMeta();
            // Định nghĩa NamespacedKey cho chanceUP
            NamespacedKey chanceUPKey = new NamespacedKey(plugin, "chance_up");
            // Kiểm tra xem item có metadata chanceUP không
            if (meta.getPersistentDataContainer().has(chanceUPKey, PersistentDataType.DOUBLE)) {
                // Trả về true nếu có metadata chanceUP
                return true;
            }
        }
        // Trả về false nếu không có metadata chanceUP hoặc item không tồn tại
        return false;
    }

    public void setDurabilityItem(Player player, ItemStack item){
        if(isWeapon(item)){
            ItemMeta meta = item.getItemMeta();
            if(meta == null){
                player.sendMessage("Item của bạn bị lỗi rồi");
                return;
            }

            PersistentDataContainer container = meta.getPersistentDataContainer();
            NamespacedKey duraKey = new NamespacedKey(plugin, "durability");
            Random rd = new Random();
            int randomDura = 2 + rd.nextInt(5);

            if (container.has(duraKey, PersistentDataType.INTEGER)) {
                int currentDura = container.get(duraKey, PersistentDataType.INTEGER);
                int newDura = currentDura - randomDura;

                if (newDura <= 0) {
                    // Item breaks
                    //player.getInventory().remove(item);
                    player.sendMessage("Your weapon has broken!");
                } else {
                    // Update the item's durability
                    container.set(duraKey, PersistentDataType.INTEGER, newDura);
                    // Update the lore
                    updateLore(meta, newDura, currentDura);
                    item.setItemMeta(meta);
                    player.sendMessage("Your weapon's durability is now " + newDura + ".");
                }
            }

        }
    }

    private void updateLore(ItemMeta meta, int newDura, int OldDura) {
        if (meta.hasLore()) {
            // Get current lore
            java.util.List<String> lore = meta.getLore();
            // Iterate through lore to find and update the durability line
            for (int i = 0; i < lore.size(); i++) {
                String line = lore.get(i);
                if (line.contains("Độ bền:")) {
                    lore.set(i, ChatColor.GRAY + "Độ bền: " + ChatColor.WHITE + newDura + "/" + OldDura);
                    break; // Stop iterating once the line is updated
                }
            }
            // Set the updated lore
            meta.setLore(lore);
        }
    }

    private int getLevelUpdateFromItem(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            PersistentDataContainer container = meta.getPersistentDataContainer();
            NamespacedKey levelUpdateKey = new NamespacedKey(Main.getPlugin(), "lvcuonghoa");

            if (container.has(levelUpdateKey, PersistentDataType.INTEGER)) {
                return container.get(levelUpdateKey, PersistentDataType.INTEGER);
            }
        }
        return 0; // Trả về 0 nếu không tìm thấy giá trị cập nhật cấp độ
    }

    public boolean isRing(ItemStack item) {
        if (item == null || !item.hasItemMeta() || !item.getItemMeta().getPersistentDataContainer().has(new NamespacedKey(plugin, "type-item"), PersistentDataType.STRING)) {
            return false;
        }

        String itemType = item.getItemMeta().getPersistentDataContainer().get(new NamespacedKey(plugin, "type-item"), PersistentDataType.STRING);

        if (itemType == null) {
            return false;
        }

        return itemType.equalsIgnoreCase("ring");
    }

    public boolean isNecklace(ItemStack item) {
        if (item == null || !item.hasItemMeta() || !item.getItemMeta().getPersistentDataContainer().has(new NamespacedKey(plugin, "type-item"), PersistentDataType.STRING)) {
            return false;
        }

        String itemType = item.getItemMeta().getPersistentDataContainer().get(new NamespacedKey(plugin, "type-item"), PersistentDataType.STRING);

        if (itemType == null) {
            return false;
        }

        return itemType.equalsIgnoreCase("necklace");
    }

    public boolean isBracelet(ItemStack item) {
        if (item == null || !item.hasItemMeta() || !item.getItemMeta().getPersistentDataContainer().has(new NamespacedKey(plugin, "type-item"), PersistentDataType.STRING)) {
            return false;
        }

        String itemType = item.getItemMeta().getPersistentDataContainer().get(new NamespacedKey(plugin, "type-item"), PersistentDataType.STRING);

        if (itemType == null) {
            return false;
        }

        return itemType.equalsIgnoreCase("bracelet");
    }

    public boolean isSpecificType(ItemStack item, String itemType) {
        switch (itemType) {
            case "ring":
                return isRing(item);
            case "necklace":
                return isNecklace(item);
            case "bracelet":
                return isBracelet(item);
            default:
                return false;
        }
    }

    public boolean isTrangSuc(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            PersistentDataContainer container = meta.getPersistentDataContainer();
            NamespacedKey itemTypeKey = new NamespacedKey(Main.getPlugin(), "type-item");

            if (container.has(itemTypeKey, PersistentDataType.STRING)) {
                String itemType = container.get(itemTypeKey, PersistentDataType.STRING);
                if ("ring".equalsIgnoreCase(itemType) ||
                        "necklace".equalsIgnoreCase(itemType) ||
                        "bracelet".equalsIgnoreCase(itemType)) {
                    return true;
                }
            }
        }

        return false;
    }

    public void cancelCountdownTask(Player player) {
        if (player.hasMetadata("countdownTask")) {
            List<MetadataValue> values = player.getMetadata("countdownTask");
            for (MetadataValue value : values) {
                BukkitTask task = (BukkitTask) value.value();
                task.cancel();
            }
            player.removeMetadata("countdownTask", Main.getPlugin());
        }
    }

}
