package king.rpgtest.ItemSystem.ItemSkinSystem;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

public class ItemSkinManager {
    private final File weaponSkinFolder;
    private final Map<UUID, ItemSkinData> cache = new HashMap<>();
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final SkinLibrary skinLibrary;
    private final Logger logger;

    public ItemSkinManager(JavaPlugin plugin, SkinLibrary skinLibrary) {
        this.weaponSkinFolder = new File(plugin.getDataFolder(), "skin/weapon");
        this.skinLibrary = skinLibrary;
        this.logger = plugin.getLogger();
        if (!weaponSkinFolder.exists()) {
            weaponSkinFolder.mkdirs();
            logger.info("Created weapon skin folder: " + weaponSkinFolder.getPath());
        }
    }

    public ItemSkinData get(UUID uuid) {
        if (!cache.containsKey(uuid)) {
            load(uuid);
        }
        return cache.get(uuid);
    }

    public boolean addSkin(UUID uuid, String skinId) {
        // Kiểm tra xem skinId có tồn tại trong SkinLibrary
        if (skinLibrary.get(skinId) == null) {
            logger.warning("Attempted to add invalid skin ID: " + skinId + " for player UUID: " + uuid);
            return false;
        }

        ItemSkinData data = get(uuid);
        if (data.hasSkin(skinId)) {
            return false; // Skin đã tồn tại
        }

        data.addSkin(skinId);
        save(uuid); // Lưu ngay sau khi thêm
        return true;
    }

    public boolean removeSkin(UUID uuid, String skinId) {
        ItemSkinData data = get(uuid);
        if (!data.hasSkin(skinId)) return false;
        data.skins.remove(skinId);
        save(uuid);
        return true;
    }

    public boolean hasSkin(UUID uuid, String skinId) {
        return get(uuid).hasSkin(skinId);
    }

    public void load(UUID uuid) {
        File file = new File(weaponSkinFolder, uuid.toString() + ".json");
        if (!file.exists()) {
            cache.put(uuid, new ItemSkinData());
            return;
        }

        try (Reader reader = new FileReader(file)) {
            ItemSkinData data = gson.fromJson(reader, ItemSkinData.class);
            cache.put(uuid, data != null ? data : new ItemSkinData());
        } catch (IOException e) {
            logger.severe("Failed to load skin data for UUID: " + uuid);
            e.printStackTrace();
            cache.put(uuid, new ItemSkinData());
        }
    }

    public void save(UUID uuid) {
        ItemSkinData data = cache.get(uuid);
        if (data == null) {
            return;
        }

        File file = new File(weaponSkinFolder, uuid.toString() + ".json");
        try (Writer writer = new FileWriter(file)) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            logger.severe("Failed to save skin data for UUID: " + uuid);
            e.printStackTrace();
        }
    }

    public void saveAll() {
        for (UUID uuid : cache.keySet()) {
            save(uuid);
        }
    }

    public void unload(UUID uuid) {
        save(uuid); // Lưu trước khi xóa khỏi cache
        cache.remove(uuid);
    }
}