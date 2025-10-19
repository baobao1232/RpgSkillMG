package king.rpgtest.MarketPlaceSystem.SkinMarket;

import king.rpgtest.ItemSystem.ItemSkinSystem.ItemSkinMetaData;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.logging.Logger;

/**
 * MarketSkinLibrary: đọc dữ liệu skin trong market từ file market_skins.yml
 * Dữ liệu gồm:
 * skins:
 *   skin_darkblade:
 *     name: Dark Blade
 *     material: WOODEN_HOE
 *     model: 1
 *     lore:
 *       - "&7A cursed blade forged in the shadows"
 *       - "&6Limited Edition"
 */
public class MarketSkinLibrary {

    private final Map<String, ItemSkinMetaData> marketSkins = new HashMap<>();
    private final JavaPlugin plugin;
    private final Logger logger;

    public MarketSkinLibrary(JavaPlugin plugin) {
        this.plugin = plugin;
        this.logger = plugin.getLogger();
        loadMarketSkins();
    }

    private void loadMarketSkins() {
        File configFile = new File(plugin.getDataFolder(), "market_skins.yml");

        // Tạo file mặc định nếu chưa có
        if (!configFile.exists()) {
            try {
                configFile.getParentFile().mkdirs();
                configFile.createNewFile();

                FileConfiguration config = YamlConfiguration.loadConfiguration(configFile);
                config.set("skins.skin_darkblade.name", "Dark Blade");
                config.set("skins.skin_darkblade.material", "WOODEN_HOE");
                config.set("skins.skin_darkblade.model", 1);
                config.set("skins.skin_darkblade.lore", List.of(
                        "&7A cursed blade forged in the shadows",
                        "&6Limited Edition"
                ));

                config.set("skins.skin_test2.name", "Riu Chien");
                config.set("skins.skin_test2.material", "IRON_SWORD");
                config.set("skins.skin_test2.model", 1);
                config.set("skins.skin_test2.lore", List.of("day la lore test"));

                config.set("skins.skin_test3.name", "Cung Chien");
                config.set("skins.skin_test3.material", "WOODEN_SHOVEL");
                config.set("skins.skin_test3.model", 1);
                config.set("skins.skin_test3.lore", List.of("day la lore test2"));

                config.save(configFile);
                logger.info("Created default market_skins.yml");
            } catch (IOException e) {
                logger.severe("Failed to create default market_skins.yml");
                e.printStackTrace();
            }
        }

        FileConfiguration config = YamlConfiguration.loadConfiguration(configFile);

        // Kiểm tra section "skins"
        if (!config.contains("skins")) {
            logger.warning("No 'skins' section found in market_skins.yml");
            return;
        }

        // Load dữ liệu từng skin
        for (String skinId : config.getConfigurationSection("skins").getKeys(false)) {
            ItemSkinMetaData skinMeta = new ItemSkinMetaData();
            skinMeta.id = skinId;
            skinMeta.name = config.getString("skins." + skinId + ".name", "Unnamed Skin");

            try {
                skinMeta.material = Material.valueOf(config.getString("skins." + skinId + ".material", "WOODEN_HOE"));
            } catch (IllegalArgumentException e) {
                logger.warning("Invalid material for market skin " + skinId + ": "
                        + config.getString("skins." + skinId + ".material"));
                skinMeta.material = Material.WOODEN_HOE;
            }

            skinMeta.model = config.getInt("skins." + skinId + ".model", 0);
            skinMeta.lore = config.getStringList("skins." + skinId + ".lore");

            marketSkins.put(skinId, skinMeta);
        }

        if (marketSkins.isEmpty()) {
            logger.warning("No market skins loaded from market_skins.yml");
        } else {
            logger.info("Loaded " + marketSkins.size() + " market skins from market_skins.yml");
        }
    }

    public ItemSkinMetaData get(String skinId) {
        return marketSkins.get(skinId);
    }

    public List<ItemSkinMetaData> getAllMarketSkins() {
        return new ArrayList<>(marketSkins.values());
    }

    public boolean hasSkin(String skinId) {
        return marketSkins.containsKey(skinId);
    }
}
