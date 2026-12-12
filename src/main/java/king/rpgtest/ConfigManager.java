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
        File file = new File(plugin.getDataFolder() + "/skills", fileName + ".yml");
        if (!file.exists()) {
            String resource = "skills/" + fileName + ".yml";
            try (java.io.InputStream bundled = plugin.getResource(resource)) {
            if (bundled != null) {
                plugin.saveResource(resource, false);
            } else {
                plugin.getLogger().warning("Missing skill configuration: " + resource
                        + ". Existing skills are not modified; this class has no configured skills.");
                return new YamlConfiguration();
            }
            } catch (java.io.IOException e) {
                plugin.getLogger().warning("Unable to read skill resource " + resource + ": " + e.getMessage());
                return new YamlConfiguration();
            }
        }
        return YamlConfiguration.loadConfiguration(file);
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
