package king.rpgtest;

import com.comphenix.protocol.ProtocolLibrary;
import king.rpgtest.ChatSystem.*;
import king.rpgtest.Class.XaThu.XaThuListener;
import king.rpgtest.Class.KiSi.KiSiListener;
import king.rpgtest.Class.KiemKhach.KiemKhachListener;
import king.rpgtest.Class.MucSu.MucSuListener;
import king.rpgtest.Class.Newbie.NewbieListener;
import king.rpgtest.Class.PhapSuNguyenTo.PhapSuNguyenToListener;
import king.rpgtest.Class.ThuatSi.ThuatSiListener;
import king.rpgtest.Class.TrieuHoiSu.TrieuHoiSuListener;
import king.rpgtest.FriendAndEnemySystem.*;
import king.rpgtest.HorseSystem.*;
import king.rpgtest.ItemSystem.*;
import king.rpgtest.ItemSystem.AdminItems.*;
import king.rpgtest.ItemSystem.ItemSkinSystem.*;
import king.rpgtest.ItemSystem.ItemUpdate.*;
import king.rpgtest.ItemSystem.SetBonusManager;
import king.rpgtest.License.LicenseManager;
import king.rpgtest.MarketPlaceSystem.*;
import king.rpgtest.MarketPlaceSystem.MarketSkinSystem.*;
import king.rpgtest.Papi.ManaPlaceholderExpansion;
import king.rpgtest.PartySystem.*;
import king.rpgtest.PlayerData.*;
import king.rpgtest.PlayerData.Camfires.CampfireManager;
import king.rpgtest.PlayerDeathSystem.*;
import king.rpgtest.PlayerDeathSystem.SoulSystem.SoulListener;
import king.rpgtest.PlayerGUI.PlayerGuiStatsListener;
import king.rpgtest.QuestsSystem.QuestsGuiListener;
import king.rpgtest.SelectCharacter.*;
import king.rpgtest.SkillSystem.*;
import king.rpgtest.SkillSystem.Buff.BuffCommands;
import net.milkbowl.vault.chat.Chat;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.permission.Permission;
import org.black_ixx.playerpoints.PlayerPoints;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.*;

public class Main extends JavaPlugin {
    private static Economy econ = null;
    private static Permission perms = null;
    private static Chat chat = null;
    private static PlayerPoints playerPoints;
    private static ShopManager shopManager;
    private static Main instance;

    private AdminItemsGUI adminItemsGUI;
    private File messageFile;
    private FileConfiguration messageConfig;
    private SkillManager skillManager;
    private ItemSkinManager itemSkinManager;
    private SkinLibrary skinLibrary;
    private Map<UUID, ItemStack> playerWeaponCache;
    private ItemSkinGui itemSkinGui;
    private MovementBlockerListener movementBlocker;

    // --- Market Skin System ---
    private MarketSkinManager marketSkinManager;
    private king.rpgtest.MarketPlaceSystem.SkinMarket.MarketSkinLibrary marketSkinLibrary;
    private MarketSkinGui marketSkinGui;

    @Override
    public void onEnable() {
        ConfigManager.setup(this);
        loadMessage();
        instance = this;

        if (!setupDependencies()) {
            getLogger().severe("Missing dependencies! Disabling plugin...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        getLogger().info("✅ License OK. Đang bật plugin...");

        saveDefaultConfig();

        File itemsetsFile = new File(getDataFolder(), "itemsets.yml");
        if (!itemsetsFile.exists()) {
            saveResource("itemsets.yml", false);
        }
        FileConfiguration itemsetsConfig = YamlConfiguration.loadConfiguration(itemsetsFile);
        SetBonusManager.loadSetBonuses(itemsetsConfig);

        FileConfiguration config = getConfig();
        PlayerData.loadExpRequirements(config);

        File itemsFolder = new File(getDataFolder(), "items");
        if (!itemsFolder.exists()) {
            itemsFolder.mkdirs();
        }

        // --- Khởi tạo hệ thống Skin thường ---
        createSkinFolderIfMissing();
        this.skinLibrary = new SkinLibrary(this);
        this.itemSkinManager = new ItemSkinManager(this, skinLibrary);
        this.playerWeaponCache = new HashMap<>();
        this.itemSkinGui = new ItemSkinGui(this, itemSkinManager, skinLibrary, playerWeaponCache);

        // --- Khởi tạo hệ thống Shop ---
        shopManager = new ShopManager(this);

        // Khởi tạo MarketSkin system
        this.marketSkinLibrary = new king.rpgtest.MarketPlaceSystem.SkinMarket.MarketSkinLibrary(this);
        this.marketSkinManager = new MarketSkinManager(this, marketSkinLibrary);
        this.marketSkinGui = new MarketSkinGui(this, marketSkinManager, marketSkinLibrary);

        // --- Đăng ký GUI Admin ---
        adminItemsGUI = new AdminItemsGUI(itemsFolder);

        // --- Đăng ký Commands & Events ---
        initializeComponents();
        registerCommandsAndEvents();
        updatePlayerData();
        checkArmorEquipEventPlugin();

        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new ManaPlaceholderExpansion().register();
        }

        ChatManager.setup();
    }

    @Override
    public void onDisable() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            ItemListener.removePlayerStats(player.getUniqueId());
            ItemListener.clearhash(player);
        }

        PlayerDataManager.saveAllPlayerDataToJson();
        PlayerDataManager.removeAllHolograms();
        CampfireManager.cleanupAll();
        ItemManager.cleanupAllDrops();

        if (itemSkinManager != null) itemSkinManager.saveAll();
        if (movementBlocker != null) movementBlocker.unregister();

        getLogger().info("RPGTEST đã được tắt");
        instance = null;
    }

    public static Main getPlugin() { return instance; }

    // ========== Dependencies ==========
    private boolean setupDependencies() {
        return setupEconomy() && setupPlayerPoints();
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) return false;
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) return false;
        econ = rsp.getProvider();
        return econ != null;
    }

    private boolean setupPlayerPoints() {
        if (getServer().getPluginManager().getPlugin("PlayerPoints") == null) return false;
        playerPoints = (PlayerPoints) getServer().getPluginManager().getPlugin("PlayerPoints");
        return playerPoints != null;
    }

    public static Economy getEconomy() { return econ; }
    public static Permission getPermissions() { return perms; }
    public static Chat getChat() { return chat; }
    public static PlayerPoints getPlayerPoints() { return playerPoints; }

    // ========== Init Components ==========
    private void initializeComponents() {
        ItemManager itemManager = new ItemManager(this);
        HorseManager horseManager = new HorseManager(this);
        skillManager = new SkillManager(this);

        getLogger().info("RPGTEST đã được kích hoạt");

        PlayerDataListener.startMPRegenerationTask();
        PlayerDataListener.startHPRegenTask();
        PlayerDataListener.startInventoryCheckTask();
        PlayerDataListener.startAutoSaveTask();
        ActionBarManager.startGlobalActionBarTask();
        ItemListener.startcheckRingSlots(itemManager);
        HorseListener.startMountMonitorTask(this);

        new HorseTaskClear(this, horseManager).runTaskTimer(this, 0L, 20L * 60);
    }

    private void registerCommandsAndEvents() {
        PartyManager partyManager = new PartyManager(this);
        ItemManager itemManager = new ItemManager(this);
        HorseManager horseManager = new HorseManager(this);

        // --- Commands ---
        getCommand("rpg").setExecutor(new Commands(skillManager));
        getCommand("chat").setExecutor(new ChatCommand());
        getCommand("party").setExecutor(new PartyCommands(partyManager));
        getCommand("items").setExecutor(new ItemCommand(this, itemManager, itemSkinManager, itemSkinGui, skinLibrary));
        getCommand("cuonghoa").setExecutor(new ItemUpdateCommand(this, itemManager));
        getCommand("banbe").setExecutor(new FaECommand(this));
        getCommand("skill").setExecutor(new SkillCommand(this, skillManager));
        getCommand("market").setExecutor(new MarketPlaceCommand(shopManager, marketSkinGui)); // ✅ Đăng ký Market GUI
        getCommand("horse").setExecutor(new HorseCommand(horseManager));
        getCommand("buff").setExecutor(new BuffCommands());
        getCommand("character").setExecutor(new CharacterCommands());
        getCommand("death").setExecutor(new PlayerDeathCommands());

        // --- Events ---
        getServer().getPluginManager().registerEvents(new PlayerDataListener(this, partyManager, itemManager), this);
        getServer().getPluginManager().registerEvents(new SkillListener(skillManager), this);
        getServer().getPluginManager().registerEvents(new PhapSuNguyenToListener(), this);
        getServer().getPluginManager().registerEvents(new MucSuListener(), this);
        getServer().getPluginManager().registerEvents(new XaThuListener(), this);
        getServer().getPluginManager().registerEvents(new PartyListener(partyManager), this);
        getServer().getPluginManager().registerEvents(new ItemListener(itemManager), this);
        getServer().getPluginManager().registerEvents(new ItemUpdateListener(itemManager), this);
        getServer().getPluginManager().registerEvents(new ShopListener(this, shopManager), this);
        getServer().getPluginManager().registerEvents(new AdminItemListener(new File(getDataFolder(), "items"), itemManager), this);
        getServer().getPluginManager().registerEvents(new HorseListener(horseManager), this);
        getServer().getPluginManager().registerEvents(new ItemSkinListener(this, itemSkinGui, playerWeaponCache, itemSkinManager, skinLibrary), this);
        getServer().getPluginManager().registerEvents(new MarketSkinListener(shopManager), this);
        movementBlocker = new MovementBlockerListener(this);
    }

    // ========== Helper ==========
    private void updatePlayerData() {
        Bukkit.getScheduler().runTask(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                UUID playerUUID = player.getUniqueId();
                if (!PlayerDataManager.getPlayerDataCache().containsKey(playerUUID)) {
                    PlayerDataManager.loadPlayerData(player);
                }
            }
        });
    }

    private void checkArmorEquipEventPlugin() {
        if (getServer().getPluginManager().getPlugin("ArmorEquipEvent") != null) {
            getLogger().info("Plugin ArmorEquipEvent đã được cài đặt");
        } else {
            getLogger().warning("Không tìm thấy plugin ArmorEquipEvent, vui lòng kiểm tra lại plugin");
        }
    }

    // ========== Messages ==========
    public void loadMessage() {
        messageFile = new File(getDataFolder(), "message.yml");
        if (!messageFile.exists()) {
            getDataFolder().mkdirs();
            saveResource("message.yml", false);
        }
        messageConfig = YamlConfiguration.loadConfiguration(messageFile);
        getLogger().info("Đã tải message.yml thành công!");
    }

    public String getMessage(String path, String replace) {
        if (messageConfig.contains(path)) {
            String message = messageConfig.getString(path, "§cMessage not found: " + path);
            if (replace != null && !replace.isEmpty()) {
                message = message.replace("%c", replace);
            }
            return org.bukkit.ChatColor.translateAlternateColorCodes('&', message);
        } else {
            return "§cMessage not found: " + path;
        }
    }

    public List<String> getMessageList(String path) {
        if (messageConfig.contains(path)) {
            return messageConfig.getStringList(path);
        } else {
            return Collections.singletonList("§cMessage list not found: " + path);
        }
    }

    private void createSkinFolderIfMissing() {
        File skinFolder = new File(getDataFolder(), "skin");
        if (!skinFolder.exists()) {
            boolean created = skinFolder.mkdirs();
            if (created) {
                getLogger().info("Đã tạo thư mục skin/ để lưu dữ liệu skin người chơi.");
            } else {
                getLogger().warning("Không thể tạo thư mục skin/. Hãy kiểm tra quyền ghi.");
            }
        }
    }
}