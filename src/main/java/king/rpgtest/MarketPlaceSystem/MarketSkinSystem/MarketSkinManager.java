package king.rpgtest.MarketPlaceSystem.MarketSkinSystem;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import king.rpgtest.ItemSystem.ItemSkinSystem.ItemSkinData;
import king.rpgtest.ItemSystem.ItemSkinSystem.ItemSkinMetaData;
import king.rpgtest.MarketPlaceSystem.SkinMarket.MarketSkinLibrary;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.*;
import java.util.*;
import java.util.logging.Logger;

/**
 * MarketSkinManager — quản lý dữ liệu skin trong Market của từng người chơi
 * Dữ liệu lưu trong: /plugins/RPGTest/skin/market/<uuid>.json
 */
public class MarketSkinManager {

    private final File marketSkinFolder;
    private final Map<UUID, ItemSkinData> cache = new HashMap<>();
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final MarketSkinLibrary marketSkinLibrary;
    private final Logger logger;

    public MarketSkinManager(JavaPlugin plugin, MarketSkinLibrary marketSkinLibrary) {
        this.marketSkinFolder = new File(plugin.getDataFolder(), "skin/market");
        this.marketSkinLibrary = marketSkinLibrary;
        this.logger = plugin.getLogger();

        if (!marketSkinFolder.exists()) {
            marketSkinFolder.mkdirs();
            logger.info("Created market skin folder: " + marketSkinFolder.getPath());
        }
    }

    /** Lấy dữ liệu skin market của 1 player */
    public ItemSkinData get(UUID uuid) {
        if (!cache.containsKey(uuid)) {
            load(uuid);
        }
        return cache.get(uuid);
    }

    /** Thêm skin vào market của player */
    public boolean addSkin(UUID uuid, String skinId) {
        if (marketSkinLibrary.get(skinId) == null) {
            logger.warning("Attempted to add invalid market skin ID: " + skinId + " for player " + uuid);
            return false;
        }

        ItemSkinData data = get(uuid);
        if (data.hasSkin(skinId)) return false;

        data.addSkin(skinId);
        save(uuid);
        return true;
    }

    /** Xóa skin khỏi market của player */
    public boolean removeSkin(UUID uuid, String skinId) {
        ItemSkinData data = get(uuid);
        if (!data.hasSkin(skinId)) return false;
        data.skins.remove(skinId);
        save(uuid);
        return true;
    }

    /** Kiểm tra player có skin đó trong market chưa */
    public boolean hasSkin(UUID uuid, String skinId) {
        return get(uuid).hasSkin(skinId);
    }

    /** Load dữ liệu skin market từ file */
    public void load(UUID uuid) {
        File file = new File(marketSkinFolder, uuid.toString() + ".json");
        if (!file.exists()) {
            cache.put(uuid, new ItemSkinData());
            return;
        }

        try (Reader reader = new FileReader(file)) {
            ItemSkinData data = gson.fromJson(reader, ItemSkinData.class);
            cache.put(uuid, data != null ? data : new ItemSkinData());
        } catch (IOException e) {
            logger.severe("Failed to load market skin data for UUID: " + uuid);
            e.printStackTrace();
            cache.put(uuid, new ItemSkinData());
        }
    }

    /** Lưu dữ liệu skin market của 1 player */
    public void save(UUID uuid) {
        ItemSkinData data = cache.get(uuid);
        if (data == null) return;

        File file = new File(marketSkinFolder, uuid.toString() + ".json");
        try (Writer writer = new FileWriter(file)) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            logger.severe("Failed to save market skin data for UUID: " + uuid);
            e.printStackTrace();
        }
    }

    /** Lưu toàn bộ cache xuống file */
    public void saveAll() {
        for (UUID uuid : cache.keySet()) {
            save(uuid);
        }
    }

    /** Dỡ dữ liệu player khỏi cache (sau khi out) */
    public void unload(UUID uuid) {
        save(uuid);
        cache.remove(uuid);
    }
}
