package king.rpgtest.ItemSystem.ItemSkinSystem;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class SkinLibrary {
    private final Map<String, ItemSkinMetaData> skins = new HashMap<>();
    private final JavaPlugin plugin;
    private final Logger logger;

    public SkinLibrary(JavaPlugin plugin) {
        this.plugin = plugin;
        this.logger = plugin.getLogger();
        loadSkins();
    }

    private void loadSkins() {
        File configFile = new File(plugin.getDataFolder(), "weapon_skins.yml");
        // Kiểm tra và tạo file skins.yml mặc định nếu không tồn tại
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
                config.save(configFile);
                logger.info("Created default weapon_skins.yml");
            } catch (IOException e) {
                logger.severe("Failed to create default weapon_skins.yml");
                e.printStackTrace();
            }
        }

        FileConfiguration config = YamlConfiguration.loadConfiguration(configFile);
        // Kiểm tra section "skins"
        if (!config.contains("skins")) {
            logger.warning("No 'skins' section found in weapon_skins.yml");
            return;
        }

        // Lấy các key trong section "skins"
        for (String skinId : config.getConfigurationSection("skins").getKeys(false)) {
            ItemSkinMetaData skinMeta = new ItemSkinMetaData();
            skinMeta.id = skinId;
            skinMeta.name = config.getString("skins." + skinId + ".name", "Unnamed Skin");
            try {
                skinMeta.material = Material.valueOf(config.getString("skins." + skinId + ".material", "WOODEN_HOE"));
            } catch (IllegalArgumentException e) {
                logger.warning("Invalid material for skin " + skinId + ": " + config.getString("skins." + skinId + ".material"));
                skinMeta.material = Material.WOODEN_HOE;
            }
            skinMeta.model = config.getInt("skins." + skinId + ".model", 0);
            skinMeta.lore = config.getStringList("skins." + skinId + ".lore");
            skins.put(skinId, skinMeta);
        }
        if (skins.isEmpty()) {
            logger.warning("No skins loaded from weapon_skins.yml");
        } else {
            logger.info("Loaded " + skins.size() + " skins from weapon_skins.yml");
        }
    }

    public ItemSkinMetaData get(String skinId) {
        return skins.get(skinId);
    }

    public List<ItemSkinMetaData> getAllSkins() {
        return new ArrayList<>(skins.values());
    }
}