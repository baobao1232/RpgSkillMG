package king.rpgtest.ItemSystem.ItemSkinSystem;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ItemSkinManager {
    private final File skinFolder;
    private final Map<UUID, ItemSkinData> cache = new HashMap<>();
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public ItemSkinManager(JavaPlugin plugin) {
        this.skinFolder = new File(plugin.getDataFolder(), "skin");
        if (!skinFolder.exists()) skinFolder.mkdirs();
    }

    public ItemSkinData get(UUID uuid) {
        if (!cache.containsKey(uuid)) {
            load(uuid);
        }
        return cache.get(uuid);
    }

    public void addSkin(UUID uuid, String skinId) {
        ItemSkinData data = get(uuid);
        data.addSkin(skinId);
    }

    public boolean hasSkin(UUID uuid, String skinId) {
        return get(uuid).hasSkin(skinId);
    }

    public void load(UUID uuid) {
        File file = new File(skinFolder, uuid.toString() + ".json");
        if (!file.exists()) {
            cache.put(uuid, new ItemSkinData());
            return;
        }

        try (Reader reader = new FileReader(file)) {
            ItemSkinData data = gson.fromJson(reader, ItemSkinData.class);
            cache.put(uuid, data != null ? data : new ItemSkinData());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void save(UUID uuid) {
        ItemSkinData data = cache.get(uuid);
        if (data == null) return;

        File file = new File(skinFolder, uuid.toString() + ".json");
        try (Writer writer = new FileWriter(file)) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void saveAll() {
        for (UUID uuid : cache.keySet()) {
            save(uuid);
        }
    }

    public void unload(UUID uuid) {
        cache.remove(uuid);
    }

}
