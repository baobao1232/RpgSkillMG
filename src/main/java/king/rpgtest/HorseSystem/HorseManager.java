package king.rpgtest.HorseSystem;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class HorseManager {
    private JavaPlugin plugin;
    private FileConfiguration horseConfig;
    private final HashMap<UUID, UUID> playerHorseMap = new HashMap<>();

    public HorseManager(JavaPlugin plugin) {
        this.plugin = plugin;
        loadHorseConfig();
    }

    private void loadHorseConfig() {
        File horseConfigFile = new File(plugin.getDataFolder(), "horse/horse_config.yml");
        if (!horseConfigFile.exists()) {
            plugin.saveResource("horse/horse_config.yml", false);
        }
        horseConfig = YamlConfiguration.loadConfiguration(horseConfigFile);
    }

    public void summonHorse(Player player, ItemStack item, String horseKey) {

        if (hasSpawnedHorse(player)) {
            player.sendMessage("Bạn đã có một con ngựa, không thể spawn thêm!");
            return;
        }

        if (!horseConfig.contains("horses." + horseKey)) {
            player.sendMessage("Loại ngựa không hợp lệ!");
            return;
        }

        String horseType = horseConfig.getString("horses." + horseKey + ".type");
        String horseColor = horseConfig.getString("horses." + horseKey + ".color");
        String horseStyle = horseConfig.getString("horses." + horseKey + ".style");
        double speed = horseConfig.getDouble("horses." + horseKey + ".speed");
        double jumpStrength = horseConfig.getDouble("horses." + horseKey + ".jump_strength");
        double hp = horseConfig.getDouble("horses." + horseKey + ".hp");
        int level = horseConfig.getInt("horses." + horseKey + ".level");
        String horseName = horseConfig.getString("horses." + horseKey + ".name"); // Thêm tên ngựa nếu có

        if (horseType == null || horseColor == null || horseStyle == null) {
            player.sendMessage("Cấu hình ngựa không hợp lệ!");
            return;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.getPersistentDataContainer().has(new NamespacedKey(plugin, "horseUUID"), PersistentDataType.STRING)) {
            player.sendMessage("Item ngựa không hợp lệ!");
            return;
        }

        String horseUUIDString = meta.getPersistentDataContainer().get(new NamespacedKey(plugin, "horseUUID"), PersistentDataType.STRING);
        UUID horseUUID = UUID.fromString(horseUUIDString);

        Horse horse = (Horse) player.getWorld().spawnEntity(player.getLocation(), EntityType.valueOf(horseType));
        horse.setOwner(player);
        horse.setColor(Horse.Color.valueOf(horseColor));
        horse.setStyle(Horse.Style.valueOf(horseStyle));
        horse.getAttribute(Attribute.GENERIC_MOVEMENT_SPEED).setBaseValue(speed);
        horse.setJumpStrength(jumpStrength);
        horse.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(hp);
        horse.setHealth(hp);
        horse.getPersistentDataContainer().set(new NamespacedKey(plugin, "horseUUID"), PersistentDataType.STRING, horseUUID.toString());
        horse.getPersistentDataContainer().set(new NamespacedKey(plugin, "horseOwner"), PersistentDataType.STRING, player.getUniqueId().toString());
        horse.getPersistentDataContainer().set(new NamespacedKey(plugin, "horseLevel"), PersistentDataType.INTEGER, level);

        // Thiết lập tên cho ngựa nếu có
        if (horseName != null && !horseName.isEmpty()) {
            horse.setCustomName(horseName);
            horse.setCustomNameVisible(true);
        }
        horse.setTamed(true);
        horse.getInventory().setSaddle(new ItemStack(Material.SADDLE));
        // Gán yên ngựa lên ngựa
        registerHorse(player, horse);
        //player.sendMessage("Ngựa đã được triệu hồi và gắn yên!");
    }

    public ItemStack createHorseItem(String horseKey, UUID playerUUID) {
        // Kiểm tra nếu horseKey tồn tại trong cấu hình
        if (!horseConfig.contains("horses." + horseKey)) {
            return null;
        }

        // Tạo ItemStack loại SADDLE
        ItemStack saddle = new ItemStack(Material.SADDLE);
        ItemMeta meta = saddle.getItemMeta();

        if (meta == null) {
            return null; // Nếu không thể lấy ItemMeta, trả về null
        }

        // Lấy UUID mới cho con ngựa
        UUID horseUUID = UUID.randomUUID();

        // Thiết lập PersistentDataContainer cho ItemStack
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "horseUUID"), PersistentDataType.STRING, horseUUID.toString());
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "horseKey"), PersistentDataType.STRING, horseKey);
        meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "horseOwner"), PersistentDataType.STRING, playerUUID.toString());

        // Lấy tên của ngựa từ cấu hình
        String horseName = horseConfig.getString("horses." + horseKey + ".name");
        if (horseName != null) {
            meta.setDisplayName(horseName);
        }

        // Lấy lore từ cấu hình
        List<String> lore = horseConfig.getStringList("items.lore");
        if (lore != null) {
            meta.setLore(lore);
        }

        // Áp dụng meta cho item
        saddle.setItemMeta(meta);

        // Debug messages (có thể bỏ qua hoặc giữ lại để kiểm tra)
//        plugin.getLogger().info("Created horse item with horseKey: " + horseKey);
//        plugin.getLogger().info("Generated UUID: " + horseUUID);

        return saddle;
    }



    public void upgradeHorseLevel(Horse horse) {
        int currentLevel = horse.getPersistentDataContainer().getOrDefault(new NamespacedKey(plugin, "horseLevel"), PersistentDataType.INTEGER, 1);
        horse.getPersistentDataContainer().set(new NamespacedKey(plugin, "horseLevel"), PersistentDataType.INTEGER, currentLevel + 1);
        horse.setHealth(horse.getAttribute(Attribute.GENERIC_MAX_HEALTH).getBaseValue() + 2.0); // Increase health or any other property
    }

    public boolean hasSpawnedHorse(Player player) {
        UUID playerUUID = player.getUniqueId();
        return playerHorseMap.containsKey(playerUUID);
    }

    public void registerHorse(Player player, Horse horse) {
        playerHorseMap.put(player.getUniqueId(), horse.getUniqueId());
    }

    public void unregisterHorse(Player player) {
        playerHorseMap.remove(player.getUniqueId());
    }
}
