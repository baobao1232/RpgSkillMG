package king.rpgtest.HorseSystem;

import io.lumine.mythic.api.exceptions.InvalidMobTypeException;
import io.lumine.mythic.api.mobs.MythicMob;
import io.lumine.mythic.bukkit.MythicBukkit;
import king.rpgtest.Main;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.*;

public class HorseManager {
    private JavaPlugin plugin;
    private static final File configFile = new File(Main.getPlugin().getDataFolder(), "config.yml");
    private static final YamlConfiguration hrconfig = YamlConfiguration.loadConfiguration(configFile);
    private final HashMap<UUID, UUID> playerHorseMap = new HashMap<>();

    public HorseManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void summonHorse(Player player, ItemStack item, String horseKey) {
        // Kiểm tra xem MythicMob với key có tồn tại không
        MythicMob mythicMob = MythicBukkit.inst().getMobManager().getMythicMob(horseKey).orElse(null);
        if (mythicMob == null) {
            player.sendMessage("Con ngựa với key " + horseKey + " không tồn tại.");
            return;
        }

        if (hasSpawnedHorse(player)) {
            player.sendMessage("Bạn đã có một con ngựa, không thể spawn thêm!");
            return;
        }

        // Lấy vị trí của người chơi
        Location spawnLocation = player.getLocation();

        // Spawn MythicMob và lưu trữ đối tượng Entity trả về
        Entity spawnedEntity = null;
        try {
            spawnedEntity = MythicBukkit.inst().getAPIHelper().spawnMythicMob(mythicMob.getInternalName(), spawnLocation);
        } catch (InvalidMobTypeException e) {
            player.sendMessage("Lỗi: Không thể spawn con ngựa với key " + horseKey + ". " + e.getMessage());
            return;
        }

        if (spawnedEntity instanceof Horse) {
            Horse horse = (Horse) spawnedEntity;

            ItemMeta meta = item.getItemMeta();
            if (meta == null || !meta.getPersistentDataContainer().has(new NamespacedKey(plugin, "horseUUID"), PersistentDataType.STRING)) {
                player.sendMessage("Item ngựa không hợp lệ!");
                return;
            }
            String horseUUIDString = meta.getPersistentDataContainer().get(new NamespacedKey(plugin, "horseUUID"), PersistentDataType.STRING);
            UUID horseUUID = UUID.fromString(horseUUIDString);

            horse.setOwner(player);
            horse.getPersistentDataContainer().set(new NamespacedKey(plugin, "horseUUID"), PersistentDataType.STRING, horseUUID.toString());
            horse.getPersistentDataContainer().set(new NamespacedKey(plugin, "horseOwner"), PersistentDataType.STRING, player.getUniqueId().toString());
            horse.setTamed(true);
            // Tạo item stack cho yên ngựa
            ItemStack saddle = new ItemStack(org.bukkit.Material.SADDLE);

            // Thêm yên ngựa cho con ngựa
            horse.getInventory().setSaddle(saddle);
            registerHorse(player, horse);
            // Tùy chọn: gửi thông báo cho người chơi
            player.sendMessage("Con ngựa đã được summon và đã được trang bị yên ngựa.");
        } else {
            player.sendMessage("Không thể thêm yên ngựa vì đối tượng không phải là con ngựa.");
        }
    }

//    public ItemStack createHorseItem(String horseKey, UUID playerUUID) {
//        // Lấy MythicMob với horseKey
//
//        MythicMob mythicMob = MythicBukkit.inst().getMobManager().getMythicMob(horseKey).orElse(null);
//
//        if (mythicMob == null) {
//            return null; // Nếu không tìm thấy MythicMob, trả về null
//        }
//
//        // Tạo ItemStack loại SADDLE
//        ItemStack saddle = new ItemStack(Material.SADDLE);
//        ItemMeta meta = saddle.getItemMeta();
//
//        if (meta == null) {
//            return null; // Nếu không thể lấy ItemMeta, trả về null
//        }
//
//        // Lấy UUID mới cho con ngựa
//        UUID horseUUID = UUID.randomUUID();
//
//        // Thiết lập PersistentDataContainer cho ItemStack
//        PersistentDataContainer container = meta.getPersistentDataContainer();
//        container.set(new NamespacedKey(plugin, "horseUUID"), PersistentDataType.STRING, horseUUID.toString());
//        container.set(new NamespacedKey(plugin, "horseKey"), PersistentDataType.STRING, horseKey);
//        container.set(new NamespacedKey(plugin, "horseOwner"), PersistentDataType.STRING, playerUUID.toString());
//
//        // Lấy tên của ngựa từ MythicMob
//        String horseName = mythicMob.getDisplayName().toString();
//        if (horseName != null) {
//            meta.setDisplayName(horseName);
//        }
//
//        // Lấy lore từ MythicMob (cần cấu hình thêm trong MythicMobs)
//        // Ví dụ này chỉ đơn giản là sử dụng một lore mặc định
//        List<String> lore = new ArrayList<>();
//        lore.add("§7Đây là ngựa huyền thoại!");
//
//        meta.setLore(lore);
//
//        // Áp dụng meta cho item
//        saddle.setItemMeta(meta);
//
//        // Debug messages (có thể bỏ qua hoặc giữ lại để kiểm tra)
//        // plugin.getLogger().info("Created horse item with horseKey: " + horseKey);
//        // plugin.getLogger().info("Generated UUID: " + horseUUID);
//
//        return saddle;
//    }

    public ItemStack createHorseItem(String horseKey, UUID playerUUID) {
        // Lấy MythicMob với horseKey
        MythicMob mythicMob = MythicBukkit.inst().getMobManager().getMythicMob(horseKey).orElse(null);

        if (mythicMob == null) {
            return null; // Nếu không tìm thấy MythicMob, trả về null
        }

        // Đọc thông tin từ file horse.yml
        File horseFile = new File(MythicBukkit.inst().getDataFolder(), "Mobs/horse.yml");
        YamlConfiguration horseConfig = YamlConfiguration.loadConfiguration(horseFile);

        double speed = 0.0; // Giá trị mặc định
        double jumpStrength = 0.0; // Giá trị mặc định
        double maxHealth = 0.0; // Giá trị mặc định

        // Kiểm tra nếu cấu hình chứa khóa horseKey
        if (horseConfig.contains(horseKey)) {
            // Lấy cấu hình Options
            List<Map<?, ?>> options = horseConfig.getConfigurationSection(horseKey).getMapList("Options");

            // Duyệt qua danh sách Options để tìm các thuộc tính
            for (Map<?, ?> option : options) {
                if (option.containsKey("Speed")) {
                    Object speedValue = option.get("Speed");
                    if (speedValue instanceof Number) {
                        speed = ((Number) speedValue).doubleValue();
                    }
                }
                if (option.containsKey("JumpStrength")) {
                    Object jumpStrengthValue = option.get("JumpStrength");
                    if (jumpStrengthValue instanceof Number) {
                        jumpStrength = ((Number) jumpStrengthValue).doubleValue();
                    }
                }
                if (option.containsKey("MaxHealth")) {
                    Object maxHealthValue = option.get("MaxHealth");
                    if (maxHealthValue instanceof Number) {
                        maxHealth = ((Number) maxHealthValue).doubleValue();
                    }
                }
            }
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
        PersistentDataContainer container = meta.getPersistentDataContainer();
        container.set(new NamespacedKey(plugin, "horseUUID"), PersistentDataType.STRING, horseUUID.toString());
        container.set(new NamespacedKey(plugin, "horseKey"), PersistentDataType.STRING, horseKey);
        container.set(new NamespacedKey(plugin, "horseOwner"), PersistentDataType.STRING, playerUUID.toString());

        // Lấy tên của ngựa từ MythicMob
        String horseName = mythicMob.getDisplayName().toString();
        if (horseName != null) {
            meta.setDisplayName(horseName);
        }
        Player player = Bukkit.getPlayer(playerUUID);
        // Thêm thông tin tốc độ, JumpStrength, và MaxHealth vào lore
        List<String> configLore = hrconfig.getStringList("item_horse.lore");

        List<String> lore = new ArrayList<>();
        for (String line : configLore) {
            line = line.replace("%hr_speed%", String.valueOf(speed));
            line = line.replace("%hr_jump%", String.valueOf(jumpStrength));
            line = line.replace("%hr_health%", String.valueOf(maxHealth));
            line = line.replace("%hr_owner%", player.getName());
            lore.add(line);
        }

        meta.setLore(lore);

        // Áp dụng meta cho item
        saddle.setItemMeta(meta);

        // Debug messages (có thể bỏ qua hoặc giữ lại để kiểm tra)
        // plugin.getLogger().info("Created horse item with horseKey: " + horseKey);
        // plugin.getLogger().info("Generated UUID: " + horseUUID);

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
