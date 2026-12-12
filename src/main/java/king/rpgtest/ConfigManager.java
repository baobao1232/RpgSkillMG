package king.rpgtest;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class ConfigManager {
    private static FileConfiguration messageConfig;
    private static JavaPlugin plugin;
    private static FileConfiguration config;
    private static final Map<String, FileConfiguration> skillConfigs = new HashMap<>();

    public static void setup(JavaPlugin main) {
        plugin = main;
        loadConfig();
        loadMessageConfig();
    }

    public static JavaPlugin getPlugin() {
        return plugin;
    }


    private static void loadConfig() {
        File file = new File(plugin.getDataFolder(), "config.yml"); // hoặc "stat-types.yml" nếu là file riêng
        if (!file.exists()) {
            plugin.saveResource("config.yml", false); // hoặc đổi tên file nếu cần
        }
        config = YamlConfiguration.loadConfiguration(file);
    }

    public static void reload() {
        loadConfig();
    }

    public static String getString(String path, String def) {
        return config.getString(path, def);
    }

    public static String getString(String path) {
        return config.getString(path);
    }

    public static FileConfiguration getCustomConfig(String fileName) {
        String resource = "skills/" + fileName + ".yml";
        File file = new File(plugin.getDataFolder(), resource);
        if (!file.exists()) {
            try (java.io.InputStream bundled = plugin.getResource(resource)) {
                if (bundled == null) {
                    plugin.getLogger().warning("Missing skill configuration: " + resource);
                    return new YamlConfiguration();
                }
                plugin.saveResource(resource, false);
                plugin.getLogger().info("Exported default skill configuration: " + resource);
            } catch (java.io.IOException | IllegalArgumentException e) {
                plugin.getLogger().warning("Unable to export " + resource + ": " + e.getMessage());
                return new YamlConfiguration();
            }
        }
        YamlConfiguration loaded = new YamlConfiguration();
        try {
            loaded.load(file);
        } catch (java.io.IOException | org.bukkit.configuration.InvalidConfigurationException e) {
            plugin.getLogger().severe("Invalid skill configuration " + resource + ": " + e.getMessage());
            return new YamlConfiguration();
        }
        // Preserve every existing file, including intentional disabled skills.
        skillConfigs.put(fileName, loaded);
        plugin.getLogger().info("Loaded " + loaded.getKeys(false).size() + " skill entries from " + resource);
        return loaded;
    }

    public static void loadMessageConfig() {
        File file = new File(plugin.getDataFolder(), "message.yml");
        if (!file.exists()) {
            plugin.saveResource("message.yml", false);
        }
        messageConfig = YamlConfiguration.loadConfiguration(file);
    }

    public static FileConfiguration getMessageConfig() {
        return messageConfig;
    }

    public static void loadSkillConfigs() {
        skillConfigs.clear();
        File folder = new File(plugin.getDataFolder(), "skills");
        if (!folder.exists()) folder.mkdirs();

        File[] files = folder.listFiles();
        if (files == null) return;
        for (File file : files) {
            if (file.getName().endsWith(".yml")) {
                String key = file.getName().replace(".yml", "");
                skillConfigs.put(key, YamlConfiguration.loadConfiguration(file)); // Ghi đè chắc chắn
            }
        }
    }

    public static FileConfiguration getSkillConfig(String skillFileName) {
        return skillConfigs.get(skillFileName);
    }
}
