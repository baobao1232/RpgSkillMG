package king.rpgtest.ItemSystem;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.EnumWrappers;
import com.comphenix.protocol.wrappers.Pair;
import eu.decentsoftware.holograms.api.DHAPI;
import eu.decentsoftware.holograms.api.holograms.Hologram;
import king.rpgtest.ConfigManager;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerDataManager;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.*;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static io.lumine.mythic.core.utils.RandomUtil.random;
import static org.bukkit.Bukkit.getLogger;

public class ItemManager {
    private final JavaPlugin plugin;
    private static final Map<UUID, ItemDisplay> itemEffectMap = new HashMap<>();
    private static final Pattern GRADIENT_PATTERN = Pattern.compile("<gradient:((#?[A-Fa-f0-9]{6}:?)+)>(.*?)</gradient>");
    public static final List<String> VALID_STATS = Arrays.asList(
            "STR", "DEX", "AP", "DEF", "ID", "HP", "MP", "SPD", "EVA", "BA", "XPBONUS", "ATKSPD", "CDR",
            "HPREGEN", "MPREGEN"
    );

    public static final List<String> VALID_ELEMENTS = Arrays.asList(
            "FIRE", "POISON", "WILTED", "ICE"
    );

    public static boolean isValidStat(String stat) {
        return VALID_STATS.contains(stat.toUpperCase());
    }

    public static boolean isValidElements(String elements) {
        return VALID_ELEMENTS.contains(elements.toUpperCase());
    }

    public ItemManager(JavaPlugin plugin) {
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

        if (config.contains("item")) {
            ConfigurationSection itemSection = config.getConfigurationSection("item");
            if (itemSection == null) {
                plugin.getLogger().warning("Invalid 'item' section in file: " + file.getName());
                return new ItemStack(Material.PAPER);
            }

            Material material = Material.getMaterial(itemSection.getString("type"));
            if (material != null) {
                itemStack = new ItemStack(material);
                ItemMeta meta = itemStack.getItemMeta();
                if (meta != null) {
                    if (isWeapon(itemStack) || isArmor(itemStack) || itemStack.getType() == Material.FLINT_AND_STEEL) {
                        ConfigurationSection itemsSection = itemSection.getConfigurationSection("items");
                        if (itemsSection != null) {
                            List<ConfigurationSection> itemList = new ArrayList<>();
                            List<Integer> weights = new ArrayList<>();
                            int totalWeight = 0;

                            for (String key : itemsSection.getKeys(false)) {
                                ConfigurationSection subSection = itemsSection.getConfigurationSection(key);
                                if (subSection != null && subSection.contains("rate")) {
                                    int rate = subSection.getInt("rate");
                                    totalWeight += rate;
                                    weights.add(totalWeight);
                                    itemList.add(subSection);
                                }
                            }

                            if (itemList.isEmpty()) {
                                plugin.getLogger().warning("No valid items found in 'items' section in file: " + file.getName());
                                return new ItemStack(Material.PAPER);
                            }

                            int randomValue = random.nextInt(totalWeight);
                            ConfigurationSection selectedItemSection = null;

                            for (int i = 0; i < weights.size(); i++) {
                                if (randomValue < weights.get(i)) {
                                    selectedItemSection = itemList.get(i);
                                    break;
                                }
                            }

                            if (selectedItemSection != null) {
                                setSpecialItemMeta(selectedItemSection, meta, itemStack, file);
                            } else {
                                plugin.getLogger().warning("Failed to select item based on rate in file: " + file.getName());
                                return new ItemStack(Material.PAPER);
                            }

                        } else {
                            plugin.getLogger().warning("Missing 'items' section in file: " + file.getName());
                            return new ItemStack(Material.PAPER);
                        }

                    } else {
                        // Handle normal item without rate
                        setGeneralItemMeta(itemSection, meta, itemStack, file);
                    }

                    if (itemSection.contains("rarity")) {
                        String rarity = itemSection.getString("rarity");
                        if (rarity != null) {
                            NamespacedKey rarityKey = new NamespacedKey(plugin, "rarity");
                            meta.getPersistentDataContainer().set(rarityKey, PersistentDataType.STRING, rarity);
                            plugin.getLogger().info("[DEBUG] Đã set rarity: " + rarity + " cho item từ file " + file.getName());
                        }
                    }

                    itemStack.setItemMeta(meta);
                }
            } else {
                plugin.getLogger().warning("Invalid material type specified in file: " + file.getName());
                return new ItemStack(Material.AIR);
            }
        } else {
            plugin.getLogger().warning("Missing 'item' section in file: " + file.getName());
            return new ItemStack(Material.PAPER);
        }

        return itemStack;
    }

    private void setSpecialItemMeta(ConfigurationSection itemSection, ItemMeta meta, ItemStack itemStack, File file) {
        // Set item metadata based on itemSection
        String fileNameWithExtension = file.getName();
        String fileName = fileNameWithExtension.substring(0, fileNameWithExtension.lastIndexOf('.'));
        NamespacedKey file_key = new NamespacedKey(plugin, "filename");
        meta.getPersistentDataContainer().set(file_key, PersistentDataType.STRING, fileName);

        YamlConfiguration configIT = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection itemSec = configIT.getConfigurationSection("item");

        if (itemSec.contains("name")) {
            String baseName = itemSec.getString("name");
            String gradientName = parseGradient(baseName); // Xử lý gradient
            meta.setDisplayName(gradientName);
        }

        if (itemSec.contains("model_data")) {
            int modelData = itemSec.getInt("model_data");
            meta.setCustomModelData(modelData);
        }

        List<String> lore = itemSection.getStringList("lore");
        List<String> coloredLore = new ArrayList<>();
        for (String line : lore) {
            coloredLore.add(parseGradient(line)); // Xử lý gradient cho từng dòng lore
        }

        if (itemSection.contains("level_required")) {
            ConfigurationSection levelreq = itemSection.getConfigurationSection("level_required");
            if (levelreq != null) {
                int levelReq = itemSection.getInt("level_required");
                NamespacedKey levelreqKey = new NamespacedKey(plugin, "level_required");
                meta.getPersistentDataContainer().set(levelreqKey, PersistentDataType.INTEGER, levelReq);
            }
        }

        if (itemSection.contains("flags")) {
            ConfigurationSection flagsSection = itemSection.getConfigurationSection("flags");
            if (flagsSection != null) {
                for (String key : flagsSection.getKeys(false)) {
                    try {
                        boolean flagValue = flagsSection.getBoolean(key);
                        if (!flagValue) continue;

                        ItemFlag itemFlag = ItemFlag.valueOf(key);

                        if (itemFlag == ItemFlag.HIDE_ATTRIBUTES) {
                            // Bắt buộc phải add ít nhất 1 AttributeModifier
                            AttributeModifier dummyModifier = new AttributeModifier(
                                    UUID.randomUUID(),
                                    "dummy_hide",
                                    0.0,
                                    AttributeModifier.Operation.ADD_NUMBER,
                                    EquipmentSlot.HAND
                            );
                            meta.addAttributeModifier(Attribute.GENERIC_ATTACK_DAMAGE, dummyModifier);
                        }

                        meta.addItemFlags(itemFlag);
                    } catch (IllegalArgumentException e) {
                        plugin.getLogger().warning("Invalid ItemFlag '" + key + "' specified in file: " + file.getName());
                    }
                }
            }
        }

        // Enchantments
        if (itemSection.contains("enchants")) {
            ConfigurationSection enchantsSection = itemSection.getConfigurationSection("enchants");
            if (enchantsSection != null) {
                for (String key : enchantsSection.getKeys(false)) {
                    int level = enchantsSection.getInt(key);
                    meta.addEnchant(Enchantment.getByKey(NamespacedKey.minecraft(key)), level, true);
                }
            }
        }

        PersistentDataContainer container = meta.getPersistentDataContainer();
        if (isWeapon(itemStack) || isArmor(itemStack) || itemStack.getType() == Material.FLINT_AND_STEEL) {
            // Tạo đối tượng File trỏ đến file cấu hình
            File configFile = new File(plugin.getDataFolder(), "config.yml");

            // Nạp cấu hình từ file
            YamlConfiguration config = YamlConfiguration.loadConfiguration(configFile);

            NamespacedKey unidentifiedKey = new NamespacedKey(plugin, "unidentified");
            container.set(unidentifiedKey, PersistentDataType.BYTE, (byte) 1);
            coloredLore.clear(); // Clear lore for unidentified items

            NamespacedKey classRequiredKey = new NamespacedKey(plugin, "class_required");
            List<String> classRequiredList = config.getStringList("class_required");
            if (!classRequiredList.isEmpty()) {
                String classRequiredString = String.join(",", classRequiredList);
                meta.getPersistentDataContainer().set(classRequiredKey, PersistentDataType.STRING, classRequiredString);
                Bukkit.getLogger().info("✅ Saved to PDC: " + classRequiredString);
            }


            // Lấy danh sách các dòng lore từ cấu hình
            List<String> loreLines = config.getStringList("item_lore.lore");
            Bukkit.getLogger().info("A du load lore ne");
            // Xử lý từng dòng lore
            NamespacedKey classKey = new NamespacedKey(plugin, "class_required");

            for (String line : loreLines) {
                // Fix đúng placeholder YAML: %level_required%
                if (line.contains("%level_required%")) {
                    String levelRequired = itemSection.getString("level_required");
                    line = line.replace("%level_required%", levelRequired != null ? levelRequired : "0");
                }
                if (line.contains("%class_required%")) {
                    String classLore;
                    PersistentDataContainer pdc = meta.getPersistentDataContainer();

                    if (pdc.has(classKey, PersistentDataType.STRING)) {
                        String classData = pdc.get(classKey, PersistentDataType.STRING);

                        if (classData != null && !classData.isEmpty()) {
                            List<String> classList = Arrays.asList(classData.split(","));

                            String classDisplay = classList.stream()
                                    .map(s -> {
                                        String loreclass = ItemManager.convertTypeToLore(s);
                                        return loreclass;
                                    })
                                    .collect(Collectors.joining(", "));

                            classLore = "Class: " + classDisplay;
                        } else {
                            classLore = "Class: Không yêu cầu";
                        }
                    } else {
                        classLore = "Class: Không yêu cầu";
                    }

                    line = line.replace("%class_required%", classLore);
                }

                line = ChatColor.translateAlternateColorCodes('&', line);
                coloredLore.add(line);
            }


        } else {
            ConfigurationSection statsSection = itemSection.getConfigurationSection("stats");
            if (statsSection != null) {
                for (String key : statsSection.getKeys(false)) {
                    String value = statsSection.getString(key);
                    if (value == null) continue;

                    Pattern pattern = Pattern.compile("(-?\\d+)-(-?\\d+)");
                    Matcher matcher = pattern.matcher(value);

                    if (matcher.matches()) {
                        int min = Integer.parseInt(matcher.group(1));
                        int max = Integer.parseInt(matcher.group(2));
                        int randomValue = randomInRange(min, max);
                        container.set(new NamespacedKey(plugin, key), PersistentDataType.INTEGER, randomValue);
                    } else {
                        try {
                            int fixedValue = Integer.parseInt(value);
                            container.set(new NamespacedKey(plugin, key), PersistentDataType.INTEGER, fixedValue);
                        } catch (NumberFormatException e) {
                            plugin.getLogger().warning("Invalid stat format for '" + key + "' in file: " + file.getName() + ": " + value);
                        }
                    }

                }
            }
        }
        meta.setLore(coloredLore);

        if (isWeapon(itemStack) || isArmor(itemStack) || itemStack.getType() == Material.FLINT_AND_STEEL) {
            container.set(new NamespacedKey(plugin, "lvcuonghoa"), PersistentDataType.INTEGER, 0);

            for (String stat : VALID_STATS) {
                boolean applyToItem =
                        (isArmor(itemStack) && Arrays.asList("STR", "HP", "DEF", "DEX", "MP", "SPD", "BA", "HPREGEN", "MPREGEN").contains(stat)) ||
                                ((isWeapon(itemStack) || itemStack.getType() == Material.FLINT_AND_STEEL) && Arrays.asList("STR", "DEX", "AP", "ID", "BA").contains(stat));

                if (applyToItem) {
                    container.set(new NamespacedKey(plugin, stat + "_UP"), PersistentDataType.INTEGER, 0);
                }
            }
        }

        NamespacedKey rarityKey = new NamespacedKey(plugin, "rarity");
        String rarity = itemSection.getString("rarity", "normal");
        meta.getPersistentDataContainer().set(rarityKey, PersistentDataType.STRING, rarity);

        itemStack.setItemMeta(meta);
    }

    private void setGeneralItemMeta(ConfigurationSection itemSection, ItemMeta meta, ItemStack itemStack, File file) {
        if (itemSection.contains("name")) {
            String baseName = itemSection.getString("name");
            String gradientName = parseGradient(baseName); // Xử lý gradient
            meta.setDisplayName(gradientName);
        }

        if (itemSection.contains("model_data")) {
            int modelData = itemSection.getInt("model_data");
            meta.setCustomModelData(modelData);
        }

        if (itemSection.contains("update")) {
            NamespacedKey updateItemKey = new NamespacedKey(plugin, "update");
            meta.getPersistentDataContainer().set(updateItemKey, PersistentDataType.STRING, itemSection.getString("update"));
        }

        if (itemSection.contains("update_lv")) {
            int update_lv = itemSection.getInt("update_lv");
            NamespacedKey update_lvkey = new NamespacedKey(plugin, "update_lv");
            meta.getPersistentDataContainer().set(update_lvkey, PersistentDataType.INTEGER, update_lv);
        }

        if (itemSection.contains("chance_up")) {
            double chanceUP = itemSection.getDouble("chance_up", 0.0);
            NamespacedKey chanceUPKey = new NamespacedKey(plugin, "chance_up");
            meta.getPersistentDataContainer().set(chanceUPKey, PersistentDataType.DOUBLE, chanceUP);
        }

        if (itemSection.contains("type-item")) {
            NamespacedKey itemTypeKey = new NamespacedKey(plugin, "type-item");
            meta.getPersistentDataContainer().set(itemTypeKey, PersistentDataType.STRING, itemSection.getString("type-item"));
        }

        if (itemSection.contains("hp_regen")) {
            int hpRegen = itemSection.getInt("hp_regen");
            if (hpRegen > 0) {
                NamespacedKey hpRegenKey = new NamespacedKey(plugin, "hp_regen");
                meta.getPersistentDataContainer().set(hpRegenKey, PersistentDataType.INTEGER, hpRegen);
            }
        }

        if (itemSection.contains("mana_regen")) {
            int manaRegen = itemSection.getInt("mana_regen");
            if (manaRegen > 0) {
                NamespacedKey manaRegenKey = new NamespacedKey(plugin, "mana_regen");
                meta.getPersistentDataContainer().set(manaRegenKey, PersistentDataType.INTEGER, manaRegen);
            }
        }

        NamespacedKey rarityKey = new NamespacedKey(plugin, "rarity");
        String rarity = itemSection.getString("rarity", "normal"); // nếu không có thì mặc định là normal
        meta.getPersistentDataContainer().set(rarityKey, PersistentDataType.STRING, rarity);

        boolean isStack = itemSection.getBoolean("stack", false);
        if (!isStack) {
            UUID itemUUID = UUID.randomUUID();
            NamespacedKey uuidKey = new NamespacedKey(plugin, "uuid_item");
            meta.getPersistentDataContainer().set(uuidKey, PersistentDataType.STRING, itemUUID.toString());
        }

//        if (!itemSection.contains("hp_regen") && !itemSection.contains("mana_regen")) {
//            UUID itemUUID = UUID.randomUUID();
//            NamespacedKey uuidKey = new NamespacedKey(plugin, "uuid_item");
//            meta.getPersistentDataContainer().set(uuidKey, PersistentDataType.STRING, itemUUID.toString());
//        }

        List<String> lore = itemSection.getStringList("lore");
        List<String> coloredLore = new ArrayList<>();
        for (String line : lore) {
            coloredLore.add(parseGradient(line));
        }

        if (itemSection.contains("enchants")) {
            ConfigurationSection enchantsSection = itemSection.getConfigurationSection("enchants");
            if (enchantsSection != null) {
                for (String key : enchantsSection.getKeys(false)) {
                    int level = enchantsSection.getInt(key);
                    meta.addEnchant(Enchantment.getByKey(NamespacedKey.minecraft(key)), level, true);
                }
            }
        }

        // Item Flags
        if (itemSection.contains("flags")) {
            ConfigurationSection flagsSection = itemSection.getConfigurationSection("flags");
            if (flagsSection != null) {
                for (String key : flagsSection.getKeys(false)) {
                    try {
                        ItemFlag flag = ItemFlag.valueOf(key);

                        if (flag == ItemFlag.HIDE_ATTRIBUTES) {
                            AttributeModifier dummy = new AttributeModifier(
                                    UUID.randomUUID(),
                                    "dummy_hide",
                                    0.0,
                                    AttributeModifier.Operation.ADD_NUMBER,
                                    EquipmentSlot.HAND
                            );
                            meta.addAttributeModifier(Attribute.GENERIC_ATTACK_DAMAGE, dummy);
                        }

                        meta.addItemFlags(flag);

                    } catch (IllegalArgumentException e) {
                        plugin.getLogger().warning("Invalid ItemFlag '" + key + "' specified in file: " + file.getName());
                    }
                }
            }
        }

        if (itemSection.contains("rune")) {
            ConfigurationSection runeSection = itemSection.getConfigurationSection("rune");
            if (runeSection != null) {
                for (String key : runeSection.getKeys(false)) {
                    String value = runeSection.getString(key);
                    if (value != null && value.contains("-")) {
                        // Handle random value range like "5-10"
                        String[] parts = value.split("-");
                        if (parts.length == 2) {
                            try {
                                int min = Integer.parseInt(parts[0].trim());
                                int max = Integer.parseInt(parts[1].trim());
                                if (min < max) {
                                    Random random = new Random();
                                    int randomValue = random.nextInt(max - min + 1) + min;
                                    value = Integer.toString(randomValue);
                                }
                            } catch (NumberFormatException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                    NamespacedKey runeKey = new NamespacedKey(plugin, "rune_" + key);
                    meta.getPersistentDataContainer().set(runeKey, PersistentDataType.STRING, value + "_" + key);
                }
            }
        }

        if (itemSection.contains("Skill")) {
            String skillName = itemSection.getString("Skill");
            NamespacedKey skillKey = new NamespacedKey(plugin, "skill_name");
            meta.getPersistentDataContainer().set(skillKey, PersistentDataType.STRING, skillName);
        }

        if (itemSection.contains("class_required")) {
            List<String> classRequiredList = itemSection.getStringList("class_required");
            if (!classRequiredList.isEmpty()) {
                String joined = String.join(",", classRequiredList);
                NamespacedKey classRequiredKey = new NamespacedKey(plugin, "class_required");
                meta.getPersistentDataContainer().set(classRequiredKey, PersistentDataType.STRING, joined);
            }
        }


        replaceRunePlaceholders(coloredLore, meta);

        for (int i = 0; i < coloredLore.size(); i++) {
            String line = coloredLore.get(i);

            if (line.contains("%skill_name%")) {
                String skill = meta.getPersistentDataContainer().get(
                        new NamespacedKey(plugin, "skill_name"), PersistentDataType.STRING);
                line = line.replace("%skill_name%", skill != null ? skill : "N/A");
            }

            if (line.contains("%class_required%")) {
                String classes = meta.getPersistentDataContainer().get(
                        new NamespacedKey(plugin, "class_required"), PersistentDataType.STRING);

                String formatted = "Class: " + (classes != null && !classes.isEmpty()
                        ? Arrays.stream(classes.split(","))
                        .map(ItemManager::convertTypeToLore)
                        .collect(Collectors.joining(", "))
                        : "Không yêu cầu");

                line = line.replace("%class_required%", formatted);
            }

            coloredLore.set(i, ChatColor.translateAlternateColorCodes('&', line));
        }

        meta.setLore(coloredLore);
        itemStack.setItemMeta(meta);
    }

    public ItemStack loadLoreGiamDinh(File file) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        ItemStack itemStack = null;

        if (config.contains("item")) {
            ConfigurationSection itemSection = config.getConfigurationSection("item");
            if (itemSection == null) {
                plugin.getLogger().warning("Invalid 'item' section in file: " + file.getName());
                return new ItemStack(Material.PAPER);
            }

            Material material = Material.getMaterial(itemSection.getString("type"));
            if (material != null) {
                itemStack = new ItemStack(material);
                ItemMeta meta = itemStack.getItemMeta();
                if (meta != null) {
                    ConfigurationSection itemsSection = itemSection.getConfigurationSection("items");
                    if (itemsSection != null) {
                        List<ConfigurationSection> itemList = new ArrayList<>();
                        List<Integer> weights = new ArrayList<>();
                        int totalWeight = 0;

                        for (String key : itemsSection.getKeys(false)) {
                            ConfigurationSection subSection = itemsSection.getConfigurationSection(key);
                            if (subSection != null && subSection.contains("rate")) {
                                int rate = subSection.getInt("rate");
                                totalWeight += rate;
                                weights.add(totalWeight);
                                itemList.add(subSection);
                            }
                        }

                        if (itemList.isEmpty()) {
                            plugin.getLogger().warning("No valid items found in 'items' section in file: " + file.getName());
                            return new ItemStack(Material.PAPER);
                        }

                        int randomValue = random.nextInt(totalWeight);
                        ConfigurationSection selectedItemSection = null;

                        for (int i = 0; i < weights.size(); i++) {
                            if (randomValue < weights.get(i)) {
                                selectedItemSection = itemList.get(i);
                                break;
                            }
                        }

                        if (selectedItemSection != null) {
                            setItemMetaGiamDinh(selectedItemSection, meta, itemStack, file);
                        } else {
                            plugin.getLogger().warning("Failed to select item based on rate in file: " + file.getName());
                            return new ItemStack(Material.PAPER);
                        }

                    } else {
                        plugin.getLogger().warning("Missing 'items' section in file: " + file.getName());
                        return new ItemStack(Material.PAPER);
                    }

                    itemStack.setItemMeta(meta);
                }
            } else {
                plugin.getLogger().warning("Invalid material type specified in file: " + file.getName());
                return new ItemStack(Material.AIR);
            }
        } else {
            plugin.getLogger().warning("Missing 'item' section in file: " + file.getName());
            return new ItemStack(Material.PAPER);
        }

        return itemStack != null ? itemStack : new ItemStack(Material.PAPER);
    }

    private void setItemMetaGiamDinh(ConfigurationSection config, ItemMeta meta, ItemStack itemStack, File file) {
        List<String> lore = config.getStringList("lore");
        List<String> coloredLore = new ArrayList<>();
        for (String line : lore) {
            coloredLore.add(parseGradient(line));
        }

        PersistentDataContainer container = meta.getPersistentDataContainer();

        String displayName = config.getString("name");
        if (displayName != null) {
            String gradientName = parseGradient(displayName); // Xử lý gradient
            meta.setDisplayName(gradientName);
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

        if (isWeapon(itemStack)) {
            NamespacedKey classRequiredKey = new NamespacedKey(plugin, "class_required");
            NamespacedKey isWeaponKey = new NamespacedKey(plugin, "isweapon");

            // Đặt giá trị isweapon = true
            container.set(isWeaponKey, PersistentDataType.STRING, "true");

            // Lấy class_required từ file YAML
            List<String> classRequiredList = config.getStringList("class_required");
            if (!classRequiredList.isEmpty()) {
                String joined = String.join(",", classRequiredList);
                container.set(classRequiredKey, PersistentDataType.STRING, joined);
            }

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

        if (config.contains("item_set")) {
            String itemSetId = config.getString("item_set");
            NamespacedKey setKey = new NamespacedKey(plugin, "item_set");
            meta.getPersistentDataContainer().set(setKey, PersistentDataType.STRING, itemSetId);
        }

        NamespacedKey rarityKey = new NamespacedKey(plugin, "rarity");
        String rarity = config.getString("rarity", "normal"); // nếu không có thì mặc định là normal
        meta.getPersistentDataContainer().set(rarityKey, PersistentDataType.STRING, rarity);

        if (config.contains("durability")){
            String durabilityConfig = config.getString("durability");
            Bukkit.getLogger().info("Durability Config: " + durabilityConfig);
            if (durabilityConfig != null && durabilityConfig.contains("-")) {
                String[] parts = durabilityConfig.split("-");
                if (parts.length == 2) {
                    try {
                        int min = Integer.parseInt(parts[0].trim());
                        int max = Integer.parseInt(parts[1].trim());
                        Bukkit.getLogger().info("Min: " + min + ", Max: " + max);

                        if (min > max || min <= 0 || max <= 0) {
                            Bukkit.getLogger().warning("Invalid range values. Min: " + min + ", Max: " + max);
                            return;
                        }

                        Random random = new Random();
                        // Kiểm tra random trong phạm vi min-max hợp lệ
                        int randomDura = random.nextInt(max - min + 1) + min;
                        Bukkit.getLogger().info("Random durability: " + randomDura);

                        // Gán vào container
                        container.set(new NamespacedKey(plugin, "durability"), PersistentDataType.INTEGER, randomDura);
                        container.set(new NamespacedKey(plugin, "max_durability"), PersistentDataType.INTEGER, randomDura);

                    } catch (NumberFormatException e) {
                        Bukkit.getLogger().warning("Error parsing durability range: " + e.getMessage());
                    }
                } else {
                    Bukkit.getLogger().warning("Invalid durability range format. Expected format: 'min-max'");
                }
            }
        }

        if (config.contains("slot_rune")) {
            int slotRuneCount = config.getInt("slot_rune");

            // Kiểm tra số lượng slot rune có hợp lệ không
            if (slotRuneCount > 0) {
                // Thêm PDC để lưu số lượng slot rune với key là "runeslot"
                NamespacedKey runeLotKey = new NamespacedKey(plugin, "runeslot");
                meta.getPersistentDataContainer().set(runeLotKey, PersistentDataType.INTEGER, slotRuneCount); // Lưu số lượng slot rune

                // Thêm các slot rune vào PDC
                for (int i = 1; i <= slotRuneCount; i++) {
                    NamespacedKey runeKey = new NamespacedKey(plugin, "slot_rune_" + i);
                    meta.getPersistentDataContainer().set(runeKey, PersistentDataType.STRING, "NONE"); // Giá trị mặc định cho mỗi slot rune
                }
            } else {
                Bukkit.getLogger().warning("Số lượng slot rune không hợp lệ: " + slotRuneCount);
            }
        }


        UUID itemUUID = UUID.randomUUID();
        NamespacedKey uuidKey = new NamespacedKey(plugin, "uuid_item");
        container.set(uuidKey, PersistentDataType.STRING, itemUUID.toString());

        ConfigurationSection statsSection = config.getConfigurationSection("stats");
        if (statsSection != null) {
            for (String key : statsSection.getKeys(false)) {
                String value = statsSection.getString(key);
                if (value == null) continue;

                Pattern pattern = Pattern.compile("(-?\\d+)-(-?\\d+)");
                Matcher matcher = pattern.matcher(value);

                if (matcher.matches()) {
                    int min = Integer.parseInt(matcher.group(1));
                    int max = Integer.parseInt(matcher.group(2));
                    int randomValue = randomInRange(min, max);
                    plugin.getLogger().info("Randomly generated stat '" + key + "' with value: " + randomValue);
                    container.set(new NamespacedKey(plugin, key), PersistentDataType.INTEGER, randomValue);
                } else {
                    try {
                        int fixedValue = Integer.parseInt(value);
                        plugin.getLogger().info("Loaded stat '" + key + "' with fixed value: " + fixedValue);
                        container.set(new NamespacedKey(plugin, key), PersistentDataType.INTEGER, fixedValue);
                    } catch (NumberFormatException e) {
                        plugin.getLogger().warning("Invalid stat value for '" + key + "' in file: " + file.getName() + ": " + value);
                    }
                }
            }
        }

        ConfigurationSection elementsSection = config.getConfigurationSection("elements");
        if (elementsSection != null) {
            for (String key : elementsSection.getKeys(false)) {
                if (elementsSection.isInt(key)) {
                    int elementValue = elementsSection.getInt(key);
                    // Nếu giá trị là một con số nguyên, sử dụng giá trị từ file YAML
                    plugin.getLogger().info("Loaded element '" + key + "' with value: " + elementValue);
                    container.set(new NamespacedKey(plugin, key), PersistentDataType.INTEGER, elementValue);
                } else if (elementsSection.isString(key)) {
                    // Nếu giá trị là một chuỗi, giả sử đó là một phạm vi để random
                    String elementRange = elementsSection.getString(key);
                    String[] range = elementRange.split("-");
                    if (range.length == 2) {
                        try {
                            int min = Integer.parseInt(range[0]);
                            int max = Integer.parseInt(range[1]);
                            int randomValue = randomInRange(min, max);
                            plugin.getLogger().info("Randomly generated element '" + key + "' with value: " + randomValue);
                            container.set(new NamespacedKey(plugin, key), PersistentDataType.INTEGER, randomValue);
                        } catch (NumberFormatException e) {
                            plugin.getLogger().warning("Invalid element range format for '" + key + "' in file: " + file.getName());
                        }
                    } else {
                        plugin.getLogger().warning("Invalid element range format for '" + key + "' in file: " + file.getName());
                    }
                }
            }
        }

        ConfigurationSection requiredStatsSection = config.getConfigurationSection("required_stats");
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
        List<String> classRequiredList = config.getStringList("class_required");  // Lấy danh sách từ file cấu hình
        if (classRequiredList != null && !classRequiredList.isEmpty()) {
            // Chuyển danh sách thành một chuỗi các class cách nhau bằng dấu phẩy
            String classRequiredString = String.join(",", classRequiredList);
            // Lưu vào PersistentDataContainer
            container.set(new NamespacedKey(plugin, "class_required"), PersistentDataType.STRING, classRequiredString);
        }


        String levelRequiredConfig = config.getString("level_required");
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
                    }
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
        }

        String stats = config.getString("stats");
        if (stats != null) {
            for (int i = 0; i < lore.size(); i++) {
                String line = lore.get(i);

                line = replaceAllStatPlaceholders(line, container);

                for (String stat : VALID_STATS) {
                    String requiredPlaceholder = "%required_stats_" + stat.toLowerCase() + "%";
                    NamespacedKey requiredKey = new NamespacedKey(plugin, "required_" + stat);
                    if (line.contains(requiredPlaceholder)) {
                        int val = getAttributeValue(container, "required_" + stat);
                        line = line.replace(requiredPlaceholder, String.valueOf(val));
                    }
                }

                for (String element : VALID_ELEMENTS) {
                    String placeholder = "%element_" + element.toLowerCase() + "%";
                    if (line.contains(placeholder)) {
                        int val = getAttributeValue(container, element);
                        line = line.replace(placeholder, String.valueOf(val));
                    }
                }

                if (line.contains("%stats_dura%")) {
                    int val = getAttributeValue(container, "durability");
                    line = line.replace("%stats_dura%", String.valueOf(val));
                }

                if (line.contains("%level_required%")) {
                    int val = getAttributeValue(container, "level_required");
                    line = line.replace("%level_required%", String.valueOf(val));
                }

                if (line.contains("%class_required%")) {
                    String val = getStringAttribute(container, "class_required");
                    line = line.replace("%class_required%", val != null ? val : "N/A");
                }

                line = ChatColor.translateAlternateColorCodes('&', line);
                coloredLore.set(i, line);
            }
        }

        meta.setLore(coloredLore);

        // Thiết lập enchantments, flags và stats
        ConfigurationSection enchantsSection = config.getConfigurationSection("enchants");
        if (enchantsSection != null) {
            for (String key : enchantsSection.getKeys(false)) {
                int level = enchantsSection.getInt(key);

                // Chuyển đổi key thành Enchantment
                Enchantment enchantment = Enchantment.getByKey(NamespacedKey.minecraft(key));

                if (enchantment != null) {
                    meta.addEnchant(enchantment, level, true);
                } else {
                    Bukkit.getLogger().info("⚠ Lỗi: Không tìm thấy enchantment với key: " + key);
                }
            }
        }

        ConfigurationSection flagsSection = config.getConfigurationSection("flags");
        if (flagsSection != null) {
            for (String key : flagsSection.getKeys(false)) {
                try {
                    ItemFlag flag = ItemFlag.valueOf(key);

                    if (flag == ItemFlag.HIDE_ATTRIBUTES) {
                        // Bắt buộc add dummy AttributeModifier để có thể ẩn
                        AttributeModifier dummy = new AttributeModifier(
                                UUID.randomUUID(),
                                "dummy_hide",
                                0.0,
                                AttributeModifier.Operation.ADD_NUMBER,
                                EquipmentSlot.HAND
                        );
                        meta.addAttributeModifier(Attribute.GENERIC_ATTACK_DAMAGE, dummy);
                    }

                    meta.addItemFlags(flag);

                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("Invalid ItemFlag '" + key + "' specified in config. Skipping...");
                }
            }
        }

        if (isWeapon(itemStack) || isArmor(itemStack) || itemStack.getType() == Material.FLINT_AND_STEEL) {
            container.set(new NamespacedKey(plugin, "lvcuonghoa"), PersistentDataType.INTEGER, 0);

            for (String stat : VALID_STATS) {
                if (isArmor(itemStack)) {
                    if (!Arrays.asList("STR", "HP", "DEF", "DEX", "MP", "SPD", "BA", "HPREGEN", "MPREGEN").contains(stat)) continue;
                } else if (isWeapon(itemStack) || itemStack.getType() == Material.FLINT_AND_STEEL) {
                    if (!Arrays.asList("STR", "DEX", "AP", "ID", "BA").contains(stat)) continue;
                }
                container.set(new NamespacedKey(plugin, stat + "_UP"), PersistentDataType.INTEGER, 0);
            }
        }


        meta.setUnbreakable(true);
        meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);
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

    public static boolean isItemUnidentified(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }

        NamespacedKey unidentifiedKey = new NamespacedKey(Main.getPlugin(), "unidentified");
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
            player.sendMessage(Main.getPlugin().getMessage("message.items.member.full_inventory", null));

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
        plugin.getLogger().info("1: File not found: " + fileName);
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
        plugin.getLogger().info("2 File not found: " + fileName);
        return null;
    }

    public int getStatFromRings(ItemStack item, String statName) {
        if (item != null && isRing(item) || isNecklace(item) || isBracelet(item)) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                PersistentDataContainer container = meta.getPersistentDataContainer();
                NamespacedKey key = new NamespacedKey(plugin, statName);
                if (container.has(key, PersistentDataType.INTEGER)) {
                    return container.get(key, PersistentDataType.INTEGER);
                }
            }
        }
        return 0;
    }

    public static int getStatFromItem(ItemStack item, String statName) {
        if (item != null && isArmor(item)) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                PersistentDataContainer container = meta.getPersistentDataContainer();
                NamespacedKey key = new NamespacedKey(Main.getPlugin(), statName);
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

    public static boolean isArmor(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return false;

        Material type = item.getType();
        return type == Material.LEATHER_HELMET || type == Material.LEATHER_CHESTPLATE || type == Material.LEATHER_LEGGINGS ||
                type == Material.LEATHER_BOOTS || type == Material.IRON_HELMET || type == Material.IRON_CHESTPLATE ||
                type == Material.IRON_LEGGINGS || type == Material.IRON_BOOTS || type == Material.GOLDEN_HELMET ||
                type == Material.GOLDEN_CHESTPLATE || type == Material.GOLDEN_LEGGINGS || type == Material.GOLDEN_BOOTS ||
                type == Material.DIAMOND_HELMET || type == Material.DIAMOND_CHESTPLATE || type == Material.DIAMOND_LEGGINGS ||
                type == Material.DIAMOND_BOOTS || type == Material.NETHERITE_HELMET || type == Material.NETHERITE_CHESTPLATE ||
                type == Material.NETHERITE_LEGGINGS || type == Material.NETHERITE_BOOTS || type == Material.CHAINMAIL_HELMET ||
                type == Material.CHAINMAIL_CHESTPLATE || type == Material.CHAINMAIL_LEGGINGS || type == Material.CHAINMAIL_BOOTS ||
                type == Material.TURTLE_HELMET;
    }

    public static boolean isWeapon(ItemStack item) {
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
                itemType == Material.NETHERITE_AXE ||
                itemType == Material.WOODEN_SHOVEL ||
                itemType == Material.SHIELD ||
                itemType == Material.BOW ||
                itemType == Material.CROSSBOW ||
                itemType == Material.WOODEN_HOE ||
                itemType == Material.IRON_HOE ||
                itemType == Material.STONE_HOE ||
                itemType == Material.GOLDEN_SWORD;
    }

    public String isDaCuongHa(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return "none";
        }

        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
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
            if (item.getType() == Material.PAPER) {
                ItemMeta meta = item.getItemMeta();
                PersistentDataContainer container = meta.getPersistentDataContainer();
                NamespacedKey key = new NamespacedKey(plugin, "hp_regen");
                boolean hasKey = container.has(key, PersistentDataType.INTEGER);
                getLogger().info("isBinhThuocHP: " + hasKey);
                return hasKey;
            }
        }
        return false;
    }

    public boolean isBinhThuocMana(ItemStack item) {
        if (item != null && item.hasItemMeta()) {
            if (item.getType() == Material.PAPER) {
                ItemMeta meta = item.getItemMeta();
                PersistentDataContainer container = meta.getPersistentDataContainer();
                NamespacedKey keyMana = new NamespacedKey(plugin, "mana_regen");
                boolean hasKey = container.has(keyMana, PersistentDataType.INTEGER);
                getLogger().info("isBinhThuocMana: " + hasKey);
                return hasKey;
            }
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
        if (meta == null || !(isRing(item) || isBracelet(item) || isNecklace(item))) return new HashMap<>();

        PersistentDataContainer container = meta.getPersistentDataContainer();
        HashMap<String, Integer> itemStats = new HashMap<>();

        for (String stat : VALID_STATS) {
            NamespacedKey key = new NamespacedKey(plugin, stat);
            NamespacedKey upKey = new NamespacedKey(plugin, stat + "_UP");

            int value = 0;
            if (container.has(key, PersistentDataType.INTEGER)) {
                value += container.get(key, PersistentDataType.INTEGER);
            }
            if (container.has(upKey, PersistentDataType.INTEGER)) {
                value += container.get(upKey, PersistentDataType.INTEGER);
            }

            if (value != 0) {
                itemStats.put(stat, value);
            }
        }

        return itemStats;
    }


    public static HashMap<String, Integer> getWeaponStats(ItemStack item) {
        HashMap<String, Integer> itemStats = new HashMap<>();
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) return itemStats;

        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer container = meta.getPersistentDataContainer();

        // Tổng base stat
        for (String stat : VALID_STATS) {
            int total = getAttributeValue(container, stat);
            itemStats.put(stat, total);
        }

        // Tính thêm rune nếu có
        for (int i = 1; i <= 3; i++) {
            NamespacedKey runeKey = new NamespacedKey(Main.getPlugin(), "slot_rune_" + i);
            if (!container.has(runeKey, PersistentDataType.STRING)) continue;

            String runeData = container.get(runeKey, PersistentDataType.STRING);
            if (runeData == null || runeData.equalsIgnoreCase("NONE")) continue;

            String[] parts = runeData.split("_");
            if (parts.length < 2) continue;

            try {
                int runeValue = Integer.parseInt(parts[0]);
                String statName = parts[1].toUpperCase();
                if (VALID_STATS.contains(statName)) {
                    itemStats.put(statName, itemStats.getOrDefault(statName, 0) + runeValue);
                }
            } catch (NumberFormatException ignored) {}
        }

        return itemStats;
    }

    public static int getAttributeValue(PersistentDataContainer container, String stat) {
        NamespacedKey key = new NamespacedKey(Main.getPlugin(), stat);
        NamespacedKey upKey = new NamespacedKey(Main.getPlugin(), stat + "_UP");

        int value = 0;
        if (container.has(key, PersistentDataType.INTEGER)) {
            value = container.get(key, PersistentDataType.INTEGER);
        }
        if (container.has(upKey, PersistentDataType.INTEGER)) {
            value += container.get(upKey, PersistentDataType.INTEGER);
        }
        return value;
    }

    private String getStringAttribute(PersistentDataContainer container, String key) {
        NamespacedKey namespacedKey = new NamespacedKey(plugin, key);
        if (container.has(namespacedKey, PersistentDataType.STRING)) {
            return container.get(namespacedKey, PersistentDataType.STRING);
        }
        return null;
    }

    //Lấy toàn bộ stats từ item (gồm rune nếu có)
    public static HashMap<String, Integer> getItemStats(ItemStack item) {
        HashMap<String, Integer> itemStats = new HashMap<>();
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) return itemStats;

        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer container = meta.getPersistentDataContainer();

        for (String stat : VALID_STATS) {
            int value = getAttributeValue(container, stat);
            itemStats.put(stat, value);
        }

        for (int i = 1; i <= 3; i++) {
            NamespacedKey runeKey = new NamespacedKey(Main.getPlugin(), "slot_rune_" + i);
            if (!container.has(runeKey, PersistentDataType.STRING)) continue;

            String runeData = container.get(runeKey, PersistentDataType.STRING);
            if (runeData == null || runeData.equalsIgnoreCase("NONE")) continue;

            String[] parts = runeData.split("_");
            if (parts.length < 2) continue;

            try {
                int runeValue = Integer.parseInt(parts[0]);
                String statName = parts[1].toUpperCase();
                if (isValidStat(statName)) {
                    itemStats.put(statName, itemStats.getOrDefault(statName, 0) + runeValue);
                }
            } catch (NumberFormatException ignored) {}
        }

        return itemStats;
    }

    // ✅ Tạo placeholder lore động cho các stats
    public String replaceAllStatPlaceholders(String line, PersistentDataContainer container) {
        for (String stat : VALID_STATS) {
            String placeholder = "%stats_" + stat.toLowerCase() + "%";
            if (!line.contains(placeholder)) continue;

            int val = getAttributeValue(container, stat);
            String prefix = val >= 0 ? "+" : "";
            String color = ChatColor.WHITE.toString();

            if (val < 0) color = ChatColor.RED.toString();
            else if (val <= 30) color = ChatColor.WHITE.toString();
            else if (val <= 50) color = ChatColor.GREEN.toString();
            else if (val < 100) color = ChatColor.YELLOW.toString();
            else color = ChatColor.GOLD.toString();

            switch (stat) {
                case "DEX" -> {
                    double dexRatio = val * 0.30;
                    String formatted = color + prefix + String.format("%.2f", dexRatio);
                    line = line.replace(placeholder, formatted);
                }
                case "XPBONUS" -> {
                    double xpRatio = val * 0.10;
                    String formatted = color + prefix + String.format("%.2f", xpRatio);
                    line = line.replace(placeholder, formatted);
                }
                case "HP" -> {
                    String formatted = color + prefix + (val * 10);
                    line = line.replace(placeholder, formatted);
                }
                case "MP" -> {
                    String formatted = color + prefix + (val * 5);
                    line = line.replace(placeholder, formatted);
                }
                case "HPREGEN" -> {
                    double regenRatio = ((double) val) * 0.1;
                    String formatted = ChatColor.GREEN.toString() + prefix + String.format("%.1f", regenRatio) + "/s";
                    line = line.replace(placeholder, formatted);
                }
                case "MPREGEN" -> {
                    double regenRatio = ((double) val) * 0.1;
                    String formatted = ChatColor.AQUA.toString() + prefix + String.format("%.1f", regenRatio) + "/s";
                    line = line.replace(placeholder, formatted);
                }
                case "EVA" -> {
                    String formatted = ChatColor.AQUA.toString() + prefix + val + "%";
                    line = line.replace(placeholder, formatted);
                }
                default -> {
                    String formatted = color + prefix + val;
                    line = line.replace(placeholder, formatted);
                }
            }
        }
        return line;
    }


//    private String replacePlaceholder(String line, String placeholder, PersistentDataContainer container, NamespacedKey key, PersistentDataType<?, ?> dataType, String defaultValue, String warningMessage) {
//        if (line.contains(placeholder)) {
//            Object value = container.get(key, dataType);
//            if (value != null) {
//                String valueString = value.toString();
//
//                if (key.equals(new NamespacedKey(plugin, "DEX"))) {
//                    try {
//                        double dexValue = Double.parseDouble(valueString);
//                        double dexRatio = dexValue * 0.30;
//                        String dexPlaceholder = String.format("%.2f", dexRatio);
//                        line = line.replace("%stats_dex%", dexPlaceholder);
//                    } catch (NumberFormatException e) {
//                        plugin.getLogger().warning("Invalid DEX value: " + valueString);
//                    }
//
//                } else if (key.equals(new NamespacedKey(plugin, "XPBONUS"))) {
//                    try {
//                        double xpBonusPercentage = Double.parseDouble(valueString);
//                        double xpBons = xpBonusPercentage * 0.10;
//                        String xpPlaceholder = String.format("%.2f", xpBons);
//                        line = line.replace("%stats_xp%", xpPlaceholder);
//                    } catch (NumberFormatException e) {
//                        plugin.getLogger().warning("Invalid XPBONUS value: " + valueString);
//                    }
//
//                } else if (key.equals(new NamespacedKey(plugin, "HP"))) {
//                    try {
//                        int hpValue = Integer.parseInt(valueString);
//                        int hpRatio = hpValue * 10;
//                        String hpPlaceholder = Integer.toString(hpRatio);
//                        line = line.replace("%stats_hp%", hpPlaceholder);
//                    } catch (NumberFormatException e) {
//                        plugin.getLogger().warning("Invalid HP value: " + valueString);
//                    }
//
//                } else if (key.equals(new NamespacedKey(plugin, "MP"))) {
//                    try {
//                        int mpValue = Integer.parseInt(valueString);
//                        int mpRatio = mpValue * 5;
//                        String mpPlaceholder = Integer.toString(mpRatio);
//                        line = line.replace("%stats_mp%", mpPlaceholder);
//                    } catch (NumberFormatException e) {
//                        plugin.getLogger().warning("Invalid MP value: " + valueString);
//                    }
//
//                } else if (key.equals(new NamespacedKey(plugin, "CLASS_REQUIRED"))) {
//                    line = line.replace(placeholder, convertTypeToLore(valueString));
//
//                } else {
//                    // Format có màu và dấu + cho số int thường
//                    if (value instanceof Integer) {
//                        int intVal = (Integer) value;
//                        String prefix = intVal >= 0 ? "+" : "";
//
//                        String color;
//                        if (intVal < 0) color = ChatColor.RED.toString();
//                        else if (intVal <= 30) color = ChatColor.WHITE.toString();
//                        else if (intVal <= 50) color = ChatColor.GREEN.toString();
//                        else if (intVal < 100) color = ChatColor.YELLOW.toString();
//                        else color = ChatColor.GOLD.toString();
//
//                        valueString = color + prefix + intVal;
//                    }
//
//                    line = line.replace(placeholder, valueString);
//                }
//
//            } else {
//                line = line.replace(placeholder, defaultValue);
//                plugin.getLogger().warning(warningMessage);
//            }
//        }
//        return line;
//    }

    // ✅ Gán stats vào item từ config YAML
    public void applyStatsToItem(PersistentDataContainer container, Map<String, String> configStats) {
        for (String stat : VALID_STATS) {
            String valueStr = configStats.get(stat);
            if (valueStr == null) continue;

            try {
                int value;
                Matcher m = Pattern.compile("(-?\\d+)-(-?\\d+)").matcher(valueStr);
                if (m.matches()) {
                    int min = Integer.parseInt(m.group(1));
                    int max = Integer.parseInt(m.group(2));
                    value = new Random().nextInt(max - min + 1) + min;
                } else {
                    value = Integer.parseInt(valueStr);
                }

                NamespacedKey key = new NamespacedKey(Main.getPlugin(), stat);
                NamespacedKey upKey = new NamespacedKey(Main.getPlugin(), stat + "_UP");
                container.set(key, PersistentDataType.INTEGER, value);
                container.set(upKey, PersistentDataType.INTEGER, 0);
            } catch (Exception ignored) {}
        }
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

    public static void setDurabilityItem(Player player, ItemStack item) {
        if (isWeapon(item) || isArmor(item)) {
            ItemMeta meta = item.getItemMeta();
            if (meta == null) {
                player.sendMessage("Item của bạn bị lỗi rồi");
                return;
            }

            PersistentDataContainer container = meta.getPersistentDataContainer();
            NamespacedKey duraKey = new NamespacedKey(Main.getPlugin(), "durability");
            NamespacedKey maxDura = new NamespacedKey(Main.getPlugin(), "max_durability");

            Random rd = new Random();
            int randomDura = 2 + rd.nextInt(5);

            if (container.has(duraKey, PersistentDataType.INTEGER)) {
                int dura = container.get(duraKey, PersistentDataType.INTEGER);
                int currentDura = container.get(maxDura, PersistentDataType.INTEGER);
                int newDura = dura - randomDura;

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
                    player.sendMessage("DEBUG ITEMMANAGER: Your weapon's durability is now " + newDura + ".");
                }
            }

        }
    }

    public static void reduceArmorDurability(Player player) {
        ItemStack[] armorContents = player.getInventory().getArmorContents();
        Random random = new Random();

        // Giảm độ bền của từng món giáp
        for (int i = 0; i < armorContents.length; i++) {
            ItemStack armorItem = armorContents[i];
            if (armorItem != null && armorItem.getType() != Material.AIR) {
                // Kiểm tra xem item có phải là loại giáp không
                if (isArmor(armorItem)) {
                    player.sendMessage("DEBUG PLDATAMANAGER: " + armorItem.getType().name());

                    // Giảm độ bền của item giáp
                    setDurabilityItem(player, armorItem);

                    // Kiểm tra lại ItemMeta sau khi cập nhật độ bền
                    ItemMeta meta = armorItem.getItemMeta();
                    if (meta == null) {
                        player.sendMessage(Main.getPlugin().getMessage("mesage.items.admin.meta_null",null));
                        continue;
                    }

                    PersistentDataContainer container = meta.getPersistentDataContainer();
                    NamespacedKey duraKey = new NamespacedKey(Main.getPlugin(), "durability");

                    // Kiểm tra nếu giáp có độ bền tùy chỉnh
                    if (container.has(duraKey, PersistentDataType.INTEGER)) {
                        int dura = container.get(duraKey, PersistentDataType.INTEGER);

                        // Kiểm tra độ bền nhỏ hơn hoặc bằng 5
                        if (dura <= 5) {
                            ThaoGiap(player, armorItem);
                            armorContents[i] = new ItemStack(Material.AIR); // Tháo giáp khỏi slot
                            player.getInventory().addItem(armorItem); // Thêm giáp vào inventory player
                            player.sendMessage(ChatColor.RED + "DEBUG PLDATAMANAGER: Giáp " + armorItem.getType().name() + " đã bị tháo và thêm vào túi đồ.");
                        }
                    }

                    player.sendMessage("DEBUG PLDATAMANAGER: Cập nhật độ bền cho giáp: " + armorItem.getType().name());
                }
            }
        }

        // Cập nhật lại giáp của người chơi
        player.getInventory().setArmorContents(armorContents);
    }

    private static void updateLore(ItemMeta meta, int newDura, int maxDura) {
        if (!meta.hasLore()) return;

        List<String> lore = meta.getLore();
        if (lore == null) return;

        boolean updated = false;

        for (int i = 0; i < lore.size(); i++) {
            String line = lore.get(i);

            if (line.contains("Độ bền:")) {
                // Lấy phần sau dấu ":" và bỏ màu
                String oldDuraStr = ChatColor.stripColor(line.substring(line.indexOf("Độ bền:") + 8).trim());
                try {
                    Integer.parseInt(oldDuraStr);
                } catch (NumberFormatException e) {
                    oldDuraStr = "0";
                }

                // Tính % độ bền
                double percent = (maxDura == 0) ? 0 : ((double) newDura / maxDura) * 100;

                String color;
                if (percent >= 100) color = ChatColor.GOLD.toString();       // &6
                else if (percent >= 70) color = ChatColor.YELLOW.toString(); // &e
                else if (percent >= 50) color = ChatColor.GREEN.toString();  // &a
                else if (percent >= 30) color = ChatColor.WHITE.toString();  // &f
                else color = ChatColor.RED.toString();                       // &c

                String updatedLine = line.replace(oldDuraStr, color + newDura);
                lore.set(i, ChatColor.translateAlternateColorCodes('&', updatedLine));
                updated = true;
                break;
            }
        }

        if (updated) {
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

    public static final Map<String, Double> STAT_WEIGHTS = new HashMap<>();
    static {
        STAT_WEIGHTS.put("STR", 0.1);
        STAT_WEIGHTS.put("DEX", 0.4);
        STAT_WEIGHTS.put("AP", 0.2);
        STAT_WEIGHTS.put("HP", 0.1);
        STAT_WEIGHTS.put("DEF", 0.1);
        STAT_WEIGHTS.put("MP", 0.2);
        STAT_WEIGHTS.put("SPD", 0.3);
        STAT_WEIGHTS.put("ATKSPD", 0.4);
        STAT_WEIGHTS.put("ID", 0.3);
        STAT_WEIGHTS.put("BA", 0.2);
        STAT_WEIGHTS.put("CDR", 0.3);
        STAT_WEIGHTS.put("EVA", 0.3);
    }


    public double calculateItemValue(ItemStack itemStack, JavaPlugin plugin) {
        PersistentDataContainer container = itemStack.getItemMeta().getPersistentDataContainer();
        BigDecimal value = BigDecimal.ZERO;

        for (String stat : VALID_STATS) {
            double weight = STAT_WEIGHTS.getOrDefault(stat, 0.0);
            if (weight == 0.0) continue;

            int base = getOrDefault(container, new NamespacedKey(plugin, stat), 0);
            int up = getOrDefault(container, new NamespacedKey(plugin, stat + "_UP"), 0);
            int total = base + up;

            value = value.add(BigDecimal.valueOf(total).multiply(BigDecimal.valueOf(weight)));
        }

        return value.setScale(2, RoundingMode.HALF_UP).doubleValue();
    }



    // Hàm trợ giúp để lấy giá trị từ PersistentDataContainer
    private int getOrDefault(PersistentDataContainer container, NamespacedKey key, int defaultValue) {
        return container.has(key, PersistentDataType.INTEGER) ? container.get(key, PersistentDataType.INTEGER) : defaultValue;
    }

    private void replaceRunePlaceholders(List<String> lore, ItemMeta meta) {
        if (lore == null || meta == null) return;
        PersistentDataContainer container = meta.getPersistentDataContainer();

        for (int i = 0; i < lore.size(); i++) {
            String line = lore.get(i);

            for (String stat : VALID_STATS) {
                String placeholder = "%rune_" + stat.toLowerCase() + "%";
                NamespacedKey runeKey = new NamespacedKey(plugin, "rune_" + stat.toLowerCase());

                if (line.contains(placeholder)) {
                    String runeData = container.get(runeKey, PersistentDataType.STRING);
                    if (runeData != null && runeData.contains("_")) {
                        String value = runeData.split("_")[0]; // Lấy phần số
                        line = line.replace(placeholder, value);
                    } else {
                        line = line.replace(placeholder, "0");
                    }
                }
            }

            line = ChatColor.translateAlternateColorCodes('&', line);
            lore.set(i, line);
        }
    }

    private String replaceRunePlaceholder(String line, String placeholder, PersistentDataContainer container, NamespacedKey key, PersistentDataType<String, String> type, String defaultValue, String notFoundMessage) {
        if (line.contains(placeholder)) {
            String value = container.has(key, type) ? container.get(key, type) : defaultValue;

            // Nếu giá trị không phải là defaultValue, tách thành số và stringKey
            if (value != null && !value.equals(defaultValue)) {
                String[] parts = value.split("_");
                if (parts.length == 2) {
                    String numberPart = parts[0]; // Phần số
                    String stringKeyPart = parts[1]; // Phần stringKey

                    // Xử lý dựa trên stringKeyPart
                    if ("HP".equalsIgnoreCase(stringKeyPart)) {
                        try {
                            int number = Integer.parseInt(numberPart);
                            int hpValue = number * 10; // Ví dụ: nhân số với 10 cho HP
                            line = line.replace(placeholder, String.valueOf(hpValue));
                        } catch (NumberFormatException e) {
                            getLogger().warning("Invalid number format: " + numberPart);
                            line = line.replace(placeholder, defaultValue);
                        }
                    } else {
                        // Nếu không phải là HP, chỉ giữ phần số
                        line = line.replace(placeholder, numberPart);
                    }
                } else {
                    // Nếu định dạng không khớp, sử dụng defaultValue
                    line = line.replace(placeholder, defaultValue);
                }
            } else {
                // Nếu không có metadata, sử dụng defaultValue
                line = line.replace(placeholder, defaultValue);
            }

            // Cảnh báo nếu sử dụng defaultValue
            if (value.equals(defaultValue)) {
                getLogger().warning(notFoundMessage);
            }
        }
        return line;
    }

    public boolean hasRuneMetadata(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }

        PersistentDataContainer container = meta.getPersistentDataContainer();

        // Duyệt qua tất cả các key trong PersistentDataContainer
        for (NamespacedKey key : container.getKeys()) {
            // Kiểm tra nếu key bắt đầu bằng "rune_"
            if (key.getKey().startsWith("rune_")) {
                return true;
            }
        }

        return false;
    }

    public String getNoneSlotKey(ItemStack item) {
        // Định nghĩa các key metadata cho các slot rune
        NamespacedKey key1 = new NamespacedKey(plugin, "slot_rune_1");
        NamespacedKey key2 = new NamespacedKey(plugin, "slot_rune_2");
        NamespacedKey key3 = new NamespacedKey(plugin, "slot_rune_3");

        // Lấy PersistentDataContainer của item
        var container = item.getItemMeta().getPersistentDataContainer();

        // Kiểm tra giá trị của các slot và trả về key nếu giá trị là NONE
        if (container.has(key1, PersistentDataType.STRING) && "NONE".equals(container.get(key1, PersistentDataType.STRING))) {
            return key1.toString(); // Trả về key dưới dạng chuỗi
        }

        if (container.has(key2, PersistentDataType.STRING) && "NONE".equals(container.get(key2, PersistentDataType.STRING))) {
            return key2.toString(); // Trả về key dưới dạng chuỗi
        }

        if (container.has(key3, PersistentDataType.STRING) && "NONE".equals(container.get(key3, PersistentDataType.STRING))) {
            return key3.toString(); // Trả về key dưới dạng chuỗi
        }

        // Nếu không tìm thấy giá trị NONE trong các slot rune, trả về null
        return null;
    }

    public boolean hasNoneSlot(ItemStack item) {
        // Lấy ItemMeta từ ItemStack
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false; // Không có ItemMeta
        }

        // Lấy PersistentDataContainer của item
        var container = meta.getPersistentDataContainer();

        // Duyệt qua tất cả các key trong PersistentDataContainer
        for (NamespacedKey key : container.getKeys()) {
            // Kiểm tra nếu key bắt đầu với "slot_rune_"
            if (key.getKey().startsWith("slot_rune_")) {
                // Lấy giá trị của slot rune
                String value = container.get(key, PersistentDataType.STRING);
                // Nếu giá trị là NONE, trả về true
                if ("NONE".equals(value)) {
                    return true;
                }
            }
        }

        // Trả về false nếu không có slot nào có giá trị NONE
        return false;
    }

    public static String convertStatString(String input) {
        Bukkit.getLogger().info("du ma may1");
        // Tách phần số và phần loại bằng cách chia chuỗi tại dấu gạch dưới
        String[] parts = input.split("_");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Chuỗi đầu vào phải có định dạng 'số_LOẠI'.");
        }

        // Phần số và phần loại
        String numberPart = parts[0];
        String typePart = parts[1];
        Bukkit.getLogger().info("Type: " + typePart + " , number: " + numberPart );
        String numberConvert = convertRuneLore(typePart, numberPart);

        // Chuyển đổi phần loại thành từ tương ứng
        String typeTranslated = ConfigManager.getString("rune_lore.types." + typePart, typePart);


        // Kết hợp lại thành chuỗi kết quả
        return typeTranslated + numberConvert;
    }

    public static String convertTypeToLore(String typeString) {
        // Tách các class bằng dấu phẩy và loại bỏ khoảng trắng thừa
        String[] types = typeString.split(",");
        List<String> displayNames = new ArrayList<>();

        for (String type : types) {
            switch (type.trim().toUpperCase()) {
                case "NEWBIE":
                    displayNames.add("Newbie");
                    break;
                case "PHAPSUNGUYENTO":
                    displayNames.add("Pháp Sư Nguyên Tố");
                    break;
                case "KIEMKHACH":
                    displayNames.add("Kiếm Khách");
                    break;
                case "XATHU":
                    displayNames.add("Xạ Thủ");
                    break;
                case "MUCSU":
                    displayNames.add("Mục Sư");
                    break;
                case "KISI":
                    displayNames.add("Kị Sĩ");
                    break;
                case "THUATSI":
                    displayNames.add("Thuật Sĩ");
                    break;
                case "NHACCONG":
                    displayNames.add("Nhạc Công");
                    break;
                default:
                    displayNames.add("Khách");
                    break;
            }
        }

        // Gộp các tên class lại thành chuỗi
        return String.join(", ", displayNames);
    }

    public static Map<String, Integer> processRuneData(String runeData) {
        Map<String, Integer> statMap = new HashMap<>();
        for (String stat : VALID_STATS) statMap.put(stat, 0);

        if (runeData == null || runeData.isEmpty()) return statMap;

        String[] parts = runeData.split("_");
        if (parts.length != 2) return statMap;

        try {
            int value = Integer.parseInt(parts[0]);
            String statType = parts[1].toUpperCase();

            if (VALID_STATS.contains(statType)) {
                statMap.put(statType, value);
            }
        } catch (NumberFormatException ignored) {}

        return statMap;
    }


    public static String convertRuneLore(String type, String number) {
        try {
            // Chuyển đổi number từ String sang double
            double numericValue = Double.parseDouble(number);

            switch (type.toUpperCase()) {
                case "HP":
                    // Nhân số với 10 nếu type là "HP"
                    numericValue *= 10;
                    // Chuyển đổi giá trị thành số nguyên
                    return Integer.toString((int) numericValue);
                case "MP":
                    numericValue *= 5;
                    return Integer.toString((int) numericValue);
                case "DEX":
                    // Thêm 5 nếu type là "DEX"
                    numericValue += 5;
                    break;
                // Thêm các loại rune khác nếu cần
                default:
                    // Không thay đổi số nếu type không khớp
                    break;
            }

            // Trả về giá trị dưới dạng chuỗi với phần thập phân nếu có
            return String.valueOf(numericValue);
        } catch (NumberFormatException e) {
            // Xử lý trường hợp không thể chuyển đổi number thành double
            return "Invalid number format";
        }
    }

    public static void applyArmorStats(Player player, ItemStack armor, boolean apply) {
        UUID playerUUID = player.getUniqueId();
        Map<String, Number> finalStats = new HashMap<>();

        for (String stat : VALID_STATS) {
            double base = getStatFromItem(armor, stat);
            double up = getStatFromItem(armor, stat + "_UP");
            double total = base + up;

            if (total == 0) continue;

            finalStats.put(stat, total);
        }

        for (Map.Entry<String, Number> entry : finalStats.entrySet()) {
            String stat = entry.getKey();
            double val = entry.getValue().doubleValue();

            boolean increase = apply ? val >= 0 : val < 0;
            PlayerDataManager.modifyStat(playerUUID, stat, (int) Math.abs(val), increase);
        }

        SetBonusManager.checkAndApplySetBonuses(player);
    }

    public static void MacGiap(Player player, ItemStack armor) {
        applyArmorStats(player, armor, true);
    }

    public static void ThaoGiap(Player player, ItemStack armor) {
        applyArmorStats(player, armor, false);
    }


    public static boolean isDurabilityLow(Player player, ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return false; // Không kiểm tra nếu item là null hoặc là AIR
        }

        // Kiểm tra xem item có phải là giáp hoặc vũ khí không
        if (!isArmor(item) && !isWeapon(item)) {
            return false; // Chỉ kiểm tra độ bền cho giáp và vũ khí
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false; // Không kiểm tra nếu không có ItemMeta
        }

        PersistentDataContainer container = meta.getPersistentDataContainer();
        NamespacedKey duraKey = new NamespacedKey(Main.getPlugin(), "durability");

        // Kiểm tra nếu item có độ bền tùy chỉnh
        if (container.has(duraKey, PersistentDataType.INTEGER)) {
            int durability = container.get(duraKey, PersistentDataType.INTEGER);
//            Bukkit.getLogger().info("Current durability of item: " + durability); // Thêm log để kiểm tra

            // Kiểm tra nếu độ bền nhỏ hơn hoặc bằng 5
            if (durability <= 5) {
                player.sendMessage("Độ bền của item quá thấp không thể sử dụng");
                return true; // Độ bền quá thấp
            }
        }

        return false; // Nếu không có độ bền tùy chỉnh hoặc độ bền không thấp
    }


    public void repairItem(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return; // Không thực hiện nếu item không hợp lệ
        }

        // Lấy ItemMeta của item
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return; // Không thực hiện nếu không lấy được ItemMeta
        }

        // Lấy PersistentDataContainer từ ItemMeta
        PersistentDataContainer container = meta.getPersistentDataContainer();
        NamespacedKey duraKey = new NamespacedKey(plugin, "durability");
        NamespacedKey maxDuraKey = new NamespacedKey(plugin, "max_durability");

        // Kiểm tra xem item có độ bền tùy chỉnh không
        if (container.has(duraKey, PersistentDataType.INTEGER) && container.has(maxDuraKey, PersistentDataType.INTEGER)) {
            // Lấy giá trị độ bền hiện tại và tối đa
            int maxDura = container.get(maxDuraKey, PersistentDataType.INTEGER);

            // Thiết lập độ bền hiện tại bằng giá trị tối đa
            container.set(duraKey, PersistentDataType.INTEGER, maxDura);
            updateLore(meta, maxDura, maxDura);
            // Cập nhật ItemMeta của item
            item.setItemMeta(meta);
        }
    }

    public static boolean isWeaponItem(ItemStack itemStack) {
        if (itemStack == null || itemStack.getType() == Material.AIR) return false;

        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) return false;

        PersistentDataContainer container = meta.getPersistentDataContainer();
        NamespacedKey isWeaponKey = new NamespacedKey(Main.getPlugin(), "isweapon");

        if (container.has(isWeaponKey, PersistentDataType.STRING)) {
            String value = container.get(isWeaponKey, PersistentDataType.STRING);
            return "true".equalsIgnoreCase(value);
        }

        return false;
    }

    public static boolean isBookItem(ItemStack itemStack) {
        if (itemStack == null || itemStack.getType() == Material.AIR) return false;

        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) return false;

        PersistentDataContainer container = meta.getPersistentDataContainer();
        NamespacedKey typeItemKey = new NamespacedKey(Main.getPlugin(), "type-item");

        if (container.has(typeItemKey, PersistentDataType.STRING)) {
            String value = container.get(typeItemKey, PersistentDataType.STRING);
            return "skill_book".equalsIgnoreCase(value);
        }

        return false;
    }


    public static boolean isItemAllowedForPlayer(Player player, ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return true;

        // Kiểm tra nếu item là "unidentified"
        if (isItemUnidentified(item)) {
            return false;
        }

        String playerClass = PlayerDataManager.getPlayerClass(player);
        String requiredClass = PlayerDataManager.getRequiredClass(item); // VD: "THUATSI,KIEMKHACH,MUCSU"

        if (requiredClass == null) return true;

        // Tách danh sách class và kiểm tra
        List<String> allowedClasses = Arrays.asList(requiredClass.split(","));
        return allowedClasses.stream()
                .map(String::trim)
                .anyMatch(c -> c.equalsIgnoreCase(playerClass));
    }


    public static boolean checkAndWarn(Player player, ItemStack item) {

        if (item == null || item.getType() == Material.AIR) return false;

        if (!isWeaponItem(item)) return false;

        if (!ItemListener.onCheckStatsRequierdWeap(player, item)) return false;

        if (isDurabilityLow(player, item)) return false;

        if (isItemUnidentified(item)) {
            player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_unidentified_use", null));
            return false;
        }

//        if (!isItemAllowedForPlayer(player, item)) {
//            player.sendMessage(Main.getPlugin().getMessage("message.items.member.class_not_allowed", null));
//            return false;
//        }

        return true;
    }


    public static boolean isBaoHoItem(ItemStack itemStack) {
        if (itemStack == null || !itemStack.hasItemMeta()) return false;

        PersistentDataContainer container = itemStack.getItemMeta().getPersistentDataContainer();
        NamespacedKey key = new NamespacedKey(Main.getPlugin(), "type-item");

        return "baoho".equalsIgnoreCase(container.get(key, PersistentDataType.STRING));
    }

    public String parseGradient(String input) {
        Matcher matcher = GRADIENT_PATTERN.matcher(input);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String[] hexColors = matcher.group(1).split(":");
            String content = matcher.group(3);
            List<ChatColor> chatColors = new ArrayList<>();

            for (String hex : hexColors) {
                hex = hex.startsWith("#") ? hex : "#" + hex;
                if (isValidHexColor(hex.substring(1))) {
                    chatColors.add(ChatColor.of(hex));
                } else {
                    matcher.appendReplacement(result, Matcher.quoteReplacement(matcher.group(0)));
                    continue;
                }
            }

            String gradientApplied = createGradientName(content, chatColors);
            matcher.appendReplacement(result, Matcher.quoteReplacement(gradientApplied));
        }

        matcher.appendTail(result);
        return ChatColor.translateAlternateColorCodes('&', result.toString());
    }

    private boolean isValidHexColor(String hex) {
        return hex.matches("^[A-Fa-f0-9]{6}$");
    }

    private String createGradientName(String baseName, List<ChatColor> colors) {
        StringBuilder gradientName = new StringBuilder();
        int length = baseName.length();
        int colorCount = colors.size();
        for (int i = 0; i < length; i++) {
            // Tính toán tỷ lệ giữa các màu
            float ratio = (float) i / (length - 1);
            int colorIndex = (int) (ratio * (colorCount - 1));

            // Tính toán tỷ lệ giữa hai màu liền kề
            float localRatio = (ratio * (colorCount - 1)) - colorIndex;
            ChatColor color1 = colors.get(colorIndex);
            ChatColor color2 = colors.get(Math.min(colorIndex + 1, colorCount - 1));

            ChatColor blendedColor = blendColors(color1, color2, localRatio);
            gradientName.append(blendedColor).append(baseName.charAt(i));
        }
        return gradientName.toString();
    }
    private ChatColor blendColors(ChatColor color1, ChatColor color2, float ratio) {
        // Trộn màu sắc giữa hai màu
        int r1 = color1.getColor().getRed();
        int g1 = color1.getColor().getGreen();
        int b1 = color1.getColor().getBlue();
        int r2 = color2.getColor().getRed();
        int g2 = color2.getColor().getGreen();
        int b2 = color2.getColor().getBlue();
        int r = (int) (r1 + (r2 - r1) * ratio);
        int g = (int) (g1 + (g2 - g1) * ratio);
        int b = (int) (b1 + (b2 - b1) * ratio);
        // Tạo mã hex từ RGB
        String hexColor = String.format("#%02X%02X%02X", r, g, b);
        return ChatColor.of(hexColor); // Sử dụng mã hex để tạo màu
    }

    public static boolean isClassAllowed(String playerClass, String requiredClassList) {
        if (requiredClassList == null) return true;
        List<String> allowed = Arrays.asList(requiredClassList.split(","));
        return allowed.stream().map(String::trim).anyMatch(c -> c.equalsIgnoreCase(playerClass));
    }

    public String getItemSet(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;

        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer container = meta.getPersistentDataContainer();
        NamespacedKey setKey = new NamespacedKey(plugin, "item_set");

        if (container.has(setKey, PersistentDataType.STRING)) {
            return container.get(setKey, PersistentDataType.STRING);
        }
        return null;
    }

    public int countSetItems(Player player, String setId) {
        int count = 0;
        PlayerInventory inv = player.getInventory();

        for (ItemStack item : inv.getArmorContents()) {
            String itemSet = getItemSet(item);
            if (setId.equalsIgnoreCase(itemSet)) {
                count++;
            }
        }
//
//        // Nếu bạn muốn tính thêm main hand/offhand:
//        for (ItemStack item : new ItemStack[]{inv.getItemInMainHand(), inv.getItemInOffHand()}) {
//            String itemSet = getItemSet(item);
//            if (setId.equalsIgnoreCase(itemSet)) {
//                count++;
//            }
//        }

        return count;
    }

    public void hideArmor(Player player) {
        PlayerInventory inv = player.getInventory();

        List<Pair<EnumWrappers.ItemSlot, ItemStack>> emptyArmor = new ArrayList<>();
        emptyArmor.add(new Pair<>(EnumWrappers.ItemSlot.HEAD, new ItemStack(Material.AIR)));
        emptyArmor.add(new Pair<>(EnumWrappers.ItemSlot.CHEST, new ItemStack(Material.AIR)));
        emptyArmor.add(new Pair<>(EnumWrappers.ItemSlot.LEGS, new ItemStack(Material.AIR)));
        emptyArmor.add(new Pair<>(EnumWrappers.ItemSlot.FEET, new ItemStack(Material.AIR)));

        PacketContainer packet = new PacketContainer(PacketType.Play.Server.ENTITY_EQUIPMENT);
        packet.getIntegers().write(0, player.getEntityId());
        packet.getSlotStackPairLists().write(0, emptyArmor);

        try {
            for (Player viewer : Bukkit.getOnlinePlayers()) {
                ProtocolLibrary.getProtocolManager().sendServerPacket(viewer, packet);
            }
            // Gửi cho chính player nữa
            ProtocolLibrary.getProtocolManager().sendServerPacket(player, packet);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void showArmor(Player player) {
        PlayerInventory inv = player.getInventory();

        List<Pair<EnumWrappers.ItemSlot, ItemStack>> realArmor = new ArrayList<>();
        realArmor.add(new Pair<>(EnumWrappers.ItemSlot.HEAD, inv.getHelmet()));
        realArmor.add(new Pair<>(EnumWrappers.ItemSlot.CHEST, inv.getChestplate()));
        realArmor.add(new Pair<>(EnumWrappers.ItemSlot.LEGS, inv.getLeggings()));
        realArmor.add(new Pair<>(EnumWrappers.ItemSlot.FEET, inv.getBoots()));

        PacketContainer packet = new PacketContainer(PacketType.Play.Server.ENTITY_EQUIPMENT);
        packet.getIntegers().write(0, player.getEntityId());
        packet.getSlotStackPairLists().write(0, realArmor);

        try {
            for (Player viewer : Bukkit.getOnlinePlayers()) {
                ProtocolLibrary.getProtocolManager().sendServerPacket(viewer, packet);
            }
            ProtocolLibrary.getProtocolManager().sendServerPacket(player, packet);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void spawnItemWithEffectDrop(Location dropLocation, ItemStack item, int modelIdEffect, float heightOffset) {
        World world = dropLocation.getWorld();
        if (world == null) {
            Bukkit.getLogger().warning("[DEBUG] World null khi spawn item effect.");
            return;
        }

        ItemStack realItem = item.clone();
        org.bukkit.entity.Item droppedItem = world.dropItem(dropLocation, realItem);
        droppedItem.setPickupDelay(10);

        Vector velocity = new Vector(
                (Math.random() - 0.5) * 0.5,
                0.3 + Math.random() * 0.2,
                (Math.random() - 0.5) * 0.5
        );
        droppedItem.setVelocity(velocity);

        Bukkit.getLogger().info("[DEBUG] Spawned item: " + realItem.getType() +
                " | model: " + (realItem.hasItemMeta() && realItem.getItemMeta().hasCustomModelData() ? realItem.getItemMeta().getCustomModelData() : "none"));

        ItemStack effectItem = new ItemStack(Material.POTION);
        ItemMeta effectMeta = effectItem.getItemMeta();
        if (effectMeta != null) {
            effectMeta.setCustomModelData(modelIdEffect);
            effectItem.setItemMeta(effectMeta);
        }

        ItemDisplay display = (ItemDisplay) world.spawnEntity(dropLocation, EntityType.ITEM_DISPLAY);
        display.setItemStack(effectItem);
        display.setBillboard(Display.Billboard.FIXED);
        display.setShadowRadius(0f);
        display.setBrightness(new Display.Brightness(15, 15));
        display.setVelocity(velocity);

        Transformation transformation = display.getTransformation();
        Vector3f newTrans = new Vector3f(transformation.getTranslation());
        newTrans.y += heightOffset;
        Transformation newTransformation = new Transformation(
                newTrans,
                new Quaternionf(),
                new Vector3f(1f, 1f, 1f),
                transformation.getRightRotation()
        );
        display.setTransformation(newTransformation);

        ItemMeta meta = realItem.getItemMeta();
        String name = (meta != null && meta.hasDisplayName()) ? meta.getDisplayName() : realItem.getType().name();

        Bukkit.getScheduler().runTaskLater(Main.getPlugin(), () -> {
            if (!droppedItem.isValid()) return;

            Location startLoc = droppedItem.getLocation().clone().add(0, heightOffset + 1.0, 0);
            final Hologram holo = DHAPI.createHologram("holo_" + droppedItem.getUniqueId(), startLoc, Collections.singletonList(name));

            itemEffectMap.put(droppedItem.getUniqueId(), display);

            Bukkit.getScheduler().runTaskTimer(Main.getPlugin(), task -> {
                if (!droppedItem.isValid() || droppedItem.isDead()) {
                    display.remove();
                    DHAPI.removeHologram(holo.getName());
                    itemEffectMap.remove(droppedItem.getUniqueId());
                    task.cancel();
                    Bukkit.getLogger().info("[DEBUG] Item or effect removed early due to pickup or death.");
                } else {
                    Location itemLoc = droppedItem.getLocation();
                    DHAPI.moveHologram(holo.getName(), itemLoc.clone().add(0, heightOffset + 1.0, 0));
                    display.teleport(itemLoc.clone().add(0, heightOffset, 0));
                }
            }, 1L, 1L);

            Bukkit.getScheduler().runTaskLater(Main.getPlugin(), () -> {
                if (droppedItem.isValid()) {
                    droppedItem.remove();
                    Bukkit.getLogger().info("[DEBUG] Item auto removed after 30s.");
                }
                if (display.isValid()) {
                    display.remove();
                    Bukkit.getLogger().info("[DEBUG] Display auto removed after 30s.");
                }
                DHAPI.removeHologram(holo.getName());
                itemEffectMap.remove(droppedItem.getUniqueId());
            }, 20L * 30);

        }, 2L);
    }

    public ItemDisplay getEffectDisplay(UUID itemId) {
        return itemEffectMap.get(itemId);
    }

    public void removeEffectDisplay(UUID itemId) {
        itemEffectMap.remove(itemId);
    }

    public static void cleanupAllDrops() {
        for (UUID itemId : itemEffectMap.keySet()) {
            Display display = itemEffectMap.get(itemId);
            if (display != null && display.isValid()) {
                display.remove();
            }
        }
        itemEffectMap.clear();
    }

}