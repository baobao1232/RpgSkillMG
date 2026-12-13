package king.rpgtest;

import king.rpgtest.ChatSystem.*;
import king.rpgtest.Class.TrieuHoiSu.PetManager;
import king.rpgtest.Class.TrieuHoiSu.TrieuHoiSuListener;
import king.rpgtest.FriendAndEnemySystem.*;
import king.rpgtest.HorseSystem.*;
import king.rpgtest.ItemSystem.*;
import king.rpgtest.ItemSystem.AdminItems.*;
import king.rpgtest.ItemSystem.ItemSkinSystem.*;
import king.rpgtest.ItemSystem.ItemUpdate.*;
import king.rpgtest.ItemSystem.SetBonusManager;
import king.rpgtest.MarketPlaceSystem.*;
import king.rpgtest.MarketPlaceSystem.MarketSkinSystem.*;
import king.rpgtest.NPCSystem.NPCManager;
import king.rpgtest.NPCSystem.NPCSkillSystem;
import king.rpgtest.Papi.ManaPlaceholderExpansion;
import king.rpgtest.PartySystem.*;
import king.rpgtest.PlayerData.*;
import king.rpgtest.PlayerData.Camfires.CampfireManager;
import king.rpgtest.PlayerDeathSystem.*;
import king.rpgtest.PlayerGUI.PlayerGuiStatsListener;import king.rpgtest.SelectCharacter.*;
import king.rpgtest.SkillSystem.*;
import king.rpgtest.SkillSystem.Buff.BuffCommands;
import king.rpgtest.VanTieuSystem.VanTieuCommands;
import king.rpgtest.VanTieuSystem.VanTieuListener;
import net.milkbowl.vault.chat.Chat;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.permission.Permission;
import org.black_ixx.playerpoints.PlayerPoints;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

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
    private NPCManager npcManager;
    private PlayerDeathListener deathListener;
    private NPCSkillSystem npcSkillSystem;
    private PetManager petManager;
    private TrieuHoiSuListener trieuHoiSuListener;

    // --- Market Skin System ---
    private MarketSkinManager marketSkinManager;
    private king.rpgtest.MarketPlaceSystem.SkinMarket.MarketSkinLibrary marketSkinLibrary;
    private MarketSkinGui marketSkinGui;

    // Cache optimization
    private final Map<String, String> messageCache = new ConcurrentHashMap<>();
    private final Map<String, List<String>> messageListCache = new ConcurrentHashMap<>();
    private PluginContext pluginContext;

    @Override
    public void onEnable() {
        long startTime = System.currentTimeMillis();
        getLogger().info("🔄 Đang khởi động RPGTEST...");

        instance = this;
        ConfigManager.setup(this);
        loadMessage();

        if (!setupDependencies()) {
            getLogger().severe("❌ Missing dependencies! Disabling plugin...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        getLogger().info("Dependencies checked. Starting RPGTest...");

        saveDefaultConfig();
        validateConfig();

        // Initialize plugin context for dependency injection
        this.pluginContext = new PluginContext(this);

        if (!setupDataFiles()) {
            getLogger().severe("❌ Lỗi khi thiết lập file dữ liệu! Disabling plugin...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // Initialize all managers
        initializeManagers();

        // Register components
        initializeComponents();
        registerCommandsAndEvents();

        // Async player data loading
        updatePlayerData();
        getLogger().info("Native Paper equipment tracking enabled.");
        king.rpgtest.effect.NativeHologramManager.start();
        king.rpgtest.effect.CombatHolograms.start();
        king.rpgtest.CombatSystem.DamageEngine.reload();
        king.rpgtest.CombatSystem.Dummy.TrainingDummy.start();
        king.rpgtest.CombatSystem.Mobs.MobManager.start();
        king.rpgtest.QuestsSystem.QuestManager.start();
        king.rpgtest.SkillSystem.Buff.StatusLifecycle.start();
        king.rpgtest.CombatSystem.CombatTag.start();
        king.rpgtest.CombatSystem.Statistics.CombatStatistics.start();
        king.rpgtest.CombatSystem.AttackSwingGuard.start();

        // PlaceholderAPI
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new ManaPlaceholderExpansion().register();
            getLogger().info("✅ Đã đăng ký PlaceholderAPI");
        }

        ChatManager.setup();

        long endTime = System.currentTimeMillis();
        getLogger().info("✅ RPGTEST đã khởi động thành công trong " + (endTime - startTime) + "ms");
    }

    @Override
    public void onDisable() {
        getLogger().info("🔄 Đang tắt RPGTEST...");
        if(deathListener!=null)deathListener.shutdown();
        king.rpgtest.CombatSystem.Statistics.CombatStatistics.shutdown();
        king.rpgtest.CombatSystem.CombatTag.shutdown();
        king.rpgtest.CombatSystem.AttackSwingGuard.shutdown();
        king.rpgtest.SkillSystem.Buff.StatusLifecycle.shutdown();
        king.rpgtest.QuestsSystem.QuestManager.shutdown();
        king.rpgtest.CombatSystem.Mobs.MobManager.shutdown();
        king.rpgtest.CombatSystem.Dummy.TrainingDummy.shutdown();
        king.rpgtest.effect.CombatHolograms.shutdown();
        king.rpgtest.effect.NativeHologramManager.shutdown();
        long startTime = System.currentTimeMillis();

        // Cleanup players - CHUYỂN THÀNH ĐỒNG BỘ
        for (Player player : Bukkit.getOnlinePlayers()) {
            UUID playerId = player.getUniqueId();
            if (skillManager == null) break;
            ItemListener.removePlayerStats(playerId);
            ItemListener.clearhash(player);
            if (trieuHoiSuListener != null) trieuHoiSuListener.onPlayerQuit(player);
        }

        // Save data
        if (skillManager != null) PlayerDataManager.saveAllPlayerDataToJson();

        // Cleanup resources
        if (itemSkinManager != null) cleanupResources();

        if (movementBlocker != null) {
            movementBlocker.unregister();
        }

        if (npcSkillSystem != null) {
            npcSkillSystem.onDisable();
        }

        if (npcManager != null) npcManager.deleteAllNPCs();

        instance = null;

        long endTime = System.currentTimeMillis();
        getLogger().info("✅ RPGTEST đã tắt hoàn tất trong " + (endTime - startTime) + "ms");
    }

    public static Main getPlugin() { return instance; }
    public PluginContext getPluginContext() { return pluginContext; }

    // ========== Dependency Management ==========
    private boolean setupDependencies() {
        try {
            boolean economyOk = setupEconomy();
            boolean pointsOk = setupPlayerPoints();

            if (!economyOk) {
                getLogger().warning("⚠️ Vault hoặc Economy Provider chưa sẵn sàng; giao dịch tiền cần provider");
            }
            if (!pointsOk) {
                getLogger().warning("⚠️ PlayerPoints không tìm thấy, tính năng points sẽ bị vô hiệu hóa");
            }

            return true; // Continue even if some dependencies are missing
        } catch (Exception e) {
            getLogger().severe("❌ Lỗi khi thiết lập dependencies: " + e.getMessage());
            return false;
        }
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }

        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }

        econ = rsp.getProvider();
        return econ != null;
    }

    private boolean setupPlayerPoints() {
        if (getServer().getPluginManager().getPlugin("PlayerPoints") == null) {
            return false;
        }

        playerPoints = (PlayerPoints) getServer().getPluginManager().getPlugin("PlayerPoints");
        return playerPoints != null;
    }

    public static Economy getEconomy() {
        if (!Bukkit.getPluginManager().isPluginEnabled("Vault")) return null;
        RegisteredServiceProvider<Economy> provider = Bukkit.getServicesManager().getRegistration(Economy.class);
        return provider == null ? null : provider.getProvider();
    }
    public static Permission getPermissions() { return perms; }
    public static Chat getChat() { return chat; }
    public static PlayerPoints getPlayerPoints() {
        if (!Bukkit.getPluginManager().isPluginEnabled("PlayerPoints")) return null;
        return Bukkit.getPluginManager().getPlugin("PlayerPoints") instanceof PlayerPoints points ? points : null;
    }

    // ========== File Setup ==========
    private boolean setupDataFiles() {
        try {
            king.rpgtest.ItemSystem.ItemExampleExporter.exportMissing(this);
            king.rpgtest.ItemSystem.ItemCore.load();
            if (!new File(getDataFolder(), "item-core-sets.yml").exists()) saveResource("item-core-sets.yml", false);

            // Setup itemsets.yml
            File itemsetsFile = new File(getDataFolder(), "itemsets.yml");
            if (!itemsetsFile.exists()) {
                saveResource("itemsets.yml", false);
                getLogger().info("✅ Đã tạo itemsets.yml");
            }
            FileConfiguration itemsetsConfig = YamlConfiguration.loadConfiguration(itemsetsFile);
            FileConfiguration coreSets = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "item-core-sets.yml"));
            for (String id : coreSets.getKeys(false)) if (!itemsetsConfig.contains(id)) itemsetsConfig.set(id, coreSets.getConfigurationSection(id));
            SetBonusManager.loadSetBonuses(itemsetsConfig);

            // Load exp requirements
            FileConfiguration config = getConfig();
            PlayerData.loadExpRequirements(config);

            // Create items folder
            File itemsFolder = new File(getDataFolder(), "items");
            if (!itemsFolder.exists() && itemsFolder.mkdirs()) {
                getLogger().info("✅ Đã tạo thư mục items/");
            }

            // Create skin folder
            createSkinFolderIfMissing();

            return true;
        } catch (Exception e) {
            getLogger().severe("❌ Lỗi khi thiết lập file dữ liệu: " + e.getMessage());
            return false;
        }
    }

    // ========== Manager Initialization ==========
    private void initializeManagers() {
        // Initialize Skin system
        this.skinLibrary = new SkinLibrary(this);
        this.itemSkinManager = new ItemSkinManager(this, skinLibrary);
        this.playerWeaponCache = new ConcurrentHashMap<>(); // Thread-safe map
        this.itemSkinGui = new ItemSkinGui(this, itemSkinManager, skinLibrary, playerWeaponCache);

        // Initialize Shop system
        shopManager = new ShopManager(this);

        // Initialize MarketSkin system
        this.marketSkinLibrary = new king.rpgtest.MarketPlaceSystem.SkinMarket.MarketSkinLibrary(this);
        this.marketSkinManager = new MarketSkinManager(this, marketSkinLibrary);
        this.marketSkinGui = new MarketSkinGui(this, marketSkinManager, marketSkinLibrary);
        this.npcManager = NPCManager.getInstance();
        this.npcSkillSystem = new NPCSkillSystem();

        this.petManager = new PetManager();

        // Initialize Admin GUI
        adminItemsGUI = new AdminItemsGUI(new File(getDataFolder(), "items"));
    }

    // ========== Component Initialization ==========
    private void initializeComponents() {
        ItemManager itemManager = pluginContext.getItemManager();
        HorseManager horseManager = pluginContext.getHorseManager();
        skillManager = pluginContext.getSkillManager();

        // Start tasks with proper error handling
        startTasksSafely(itemManager, horseManager);
    }

    private void startTasksSafely(ItemManager itemManager, HorseManager horseManager) {
        try {
            PlayerDataListener.startMPRegenerationTask();
            PlayerDataListener.startHPRegenTask();
            PlayerDataListener.startInventoryCheckTask();
            PlayerDataListener.startAutoSaveTask();
            ActionBarManager.startGlobalActionBarTask();
            ItemListener.startcheckRingSlots(itemManager);
            HorseListener.startMountMonitorTask(this);

            new HorseTaskClear(this, horseManager).runTaskTimer(this, 0L, 20L * 60);

            getLogger().info("✅ Đã khởi động tất cả tasks");
        } catch (Exception e) {
            getLogger().severe("❌ Lỗi khi khởi động tasks: " + e.getMessage());
        }
    }

    // ========== Command and Event Registration ==========
    private void registerCommandsAndEvents() {
        PartyManager partyManager = pluginContext.getPartyManager();
        ItemManager itemManager = pluginContext.getItemManager();
        HorseManager horseManager = pluginContext.getHorseManager();

        // Register commands
        registerCommands(partyManager, itemManager, horseManager);

        // Register events
        registerEvents(partyManager, itemManager, horseManager);
    }

    private void registerCommands(PartyManager partyManager, ItemManager itemManager, HorseManager horseManager) {
        try {
            Map<String, Object> commands = new HashMap<>();
            commands.put("rpg", new Commands(skillManager));
            commands.put("chat", new ChatCommand());
            commands.put("party", new PartyCommands(partyManager));
            commands.put("items", new ItemCommand(this, itemManager, itemSkinManager, itemSkinGui, skinLibrary));
            commands.put("cuonghoa", new ItemUpdateCommand(this, itemManager));
            commands.put("banbe", new FaECommand(this));
            commands.put("skill", new SkillCommand(this, skillManager));
            commands.put("market", new MarketPlaceCommand(shopManager, marketSkinGui));
            commands.put("horse", new HorseCommand(horseManager));
            commands.put("buff", new BuffCommands());
            commands.put("character", new CharacterCommands());
            commands.put("death", new PlayerDeathCommands());
            commands.put("vantieu", new VanTieuCommands());
            commands.put("spawnnpc", npcSkillSystem); // Thêm command spawn NPC

            for (Map.Entry<String, Object> entry : commands.entrySet()) {
                if (getCommand(entry.getKey()) != null) {
                    getCommand(entry.getKey()).setExecutor((org.bukkit.command.CommandExecutor) entry.getValue());
                } else {
                    getLogger().warning("Missing command in plugin.yml: " + entry.getKey());
                }
            }

            getLogger().info("✅ Đã đăng ký " + commands.size() + " commands");
        } catch (Exception e) {
            throw new IllegalStateException("Failed to register RPG commands", e);
        }
    }

    private void registerEvents(PartyManager partyManager, ItemManager itemManager, HorseManager horseManager) {
        try {
            // ĐĂNG KÝ TẤT CẢ EVENTS CHỈ TRONG 1 LẦN GỌI - SIÊU TỐI ƯU
            getServer().getPluginManager().registerEvents(new PlayerDataListener(this, partyManager, itemManager), this);
            getServer().getPluginManager().registerEvents(new SkillListener(skillManager), this);

            // GOM 8 CLASS LISTENERS THÀNH 1 DÒNG - MƯỢT MÀ
            registerClassListeners();

            getServer().getPluginManager().registerEvents(new PartyListener(partyManager), this);
            getServer().getPluginManager().registerEvents(new ItemListener(itemManager), this);
            getServer().getPluginManager().registerEvents(new king.rpgtest.ItemSystem.NativeEquipmentListener(), this);
            getServer().getPluginManager().registerEvents(new ItemUpdateListener(itemManager), this);
            getServer().getPluginManager().registerEvents(new ShopListener(this, shopManager), this);
            getServer().getPluginManager().registerEvents(new AdminItemListener(new File(getDataFolder(), "items"), itemManager), this);
            getServer().getPluginManager().registerEvents(new HorseListener(horseManager, this), this);
            getServer().getPluginManager().registerEvents(new ItemSkinListener(this, itemSkinGui, playerWeaponCache, itemSkinManager, skinLibrary), this);
            getServer().getPluginManager().registerEvents(new MarketSkinListener(shopManager), this);
            getServer().getPluginManager().registerEvents(new VanTieuListener(), this);
            getServer().getPluginManager().registerEvents(new ChatListener(), this);
            movementBlocker = new MovementBlockerListener(this);
            getServer().getPluginManager().registerEvents(new CharacterListener(), this);
            deathListener = new PlayerDeathListener(npcManager);
            getServer().getPluginManager().registerEvents(deathListener,this);
            getServer().getPluginManager().registerEvents(new FaEListener(), this);
            getServer().getPluginManager().registerEvents(new PlayerGuiStatsListener(this, partyManager), this);

            getLogger().info("✅ Đã đăng ký tất cả events - Tối ưu mượt mà");
        } catch (Exception e) {
            throw new IllegalStateException("Failed to register RPG events", e);
        }
    }

    // PHƯƠNG THỨC TỐI ƯU - GOM 8 CLASS LISTENERS THÀNH 1
    private void registerClassListeners() {
        // Tạo instances 1 lần và đăng ký luôn - không cần class trung gian
        getServer().getPluginManager().registerEvents(new king.rpgtest.Class.XaThu.XaThuListener(), this);
        getServer().getPluginManager().registerEvents(new king.rpgtest.Class.KiSi.KiSiListener(), this);
        getServer().getPluginManager().registerEvents(new king.rpgtest.Class.KiemKhach.KiemKhachListener(), this);
        getServer().getPluginManager().registerEvents(new king.rpgtest.Class.MucSu.MucSuListener(), this);
        getServer().getPluginManager().registerEvents(new king.rpgtest.Class.Newbie.NewbieListener(), this);
        getServer().getPluginManager().registerEvents(new king.rpgtest.Class.PhapSuNguyenTo.PhapSuNguyenToListener(), this);
        getServer().getPluginManager().registerEvents(new king.rpgtest.Class.ThuatSi.ThuatSiListener(), this);
        getServer().getPluginManager().registerEvents(new king.rpgtest.Class.NhacCong.NhacCongListener(), this);
        king.rpgtest.CombatSystem.AttributedEffects.start();
        trieuHoiSuListener = new TrieuHoiSuListener(petManager);
        getServer().getPluginManager().registerEvents(trieuHoiSuListener, this);


        getLogger().info("✅ Đã đăng ký 8 class listeners - Tối ưu hiệu năng");
    }

    // ========== Async Player Data Loading ==========
    private void updatePlayerData() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!PlayerDataManager.getPlayerDataCache().containsKey(player.getUniqueId())) {
                PlayerDataManager.loadPlayerData(player);
            }
        }
    }

    // ========== Resource Management ==========
    private void cleanupResources() {
        try {
            // Save skin data async
            if (itemSkinManager != null) {
                itemSkinManager.saveAll();
            }

            if (marketSkinManager != null) marketSkinManager.saveAll();

            // Cleanup other resources
            PlayerDataManager.removeAllHolograms();
            CampfireManager.cleanupAll();
            ItemManager.cleanupAllDrops();

            // Clear caches
            messageCache.clear();
            messageListCache.clear();
            if (playerWeaponCache != null) {
                playerWeaponCache.clear();
            }
        } catch (Exception e) {
            getLogger().warning("⚠️ Lỗi khi cleanup resources: " + e.getMessage());
        }
    }

    // ========== Configuration Validation ==========
    private void validateConfig() {
        List<String> requiredSections = Arrays.asList(
                "levels", "gui", "item_lore", "item_horse"
        );

        List<String> missingSections = new ArrayList<>();
        FileConfiguration config = getConfig();
        if (!config.isSet("Main-World") || config.getString("Main-World", "").isBlank()) {
            config.set("Main-World", Bukkit.getWorlds().isEmpty() ? "world" : Bukkit.getWorlds().get(0).getName());
            saveConfig();
        }

        for (String section : requiredSections) {
            if (!config.contains(section)) {
                missingSections.add(section);
            }
        }

        if (!missingSections.isEmpty()) {
            getLogger().warning("⚠️ Thiết mục config: " + String.join(", ", missingSections));
        }
    }

    // ========== Optimized Message System ==========
    public void loadMessage() {
        messageFile = new File(getDataFolder(), "message.yml");
        if (!messageFile.exists()) {
            getDataFolder().mkdirs();
            try (InputStream in = getResource("message.yml")) {
                if (in != null) {
                    Files.copy(in, messageFile.toPath());
                    getLogger().info("✅ Đã tạo message.yml từ resource");
                } else {
                    getLogger().warning("⚠️ Không tìm thấy message.yml trong resources");
                }
            } catch (IOException e) {
                getLogger().severe("❌ Không thể tạo message.yml: " + e.getMessage());
            }
        }
        messageConfig = YamlConfiguration.loadConfiguration(messageFile);
        messageCache.clear(); // Clear cache on reload
        messageListCache.clear();
        getLogger().info("✅ Đã tải message.yml thành công!");
    }

    public String getMessage(String path, String replace) {
        String cacheKey = path + (replace != null ? ":" + replace : "");

        return messageCache.computeIfAbsent(cacheKey, k -> {
            if (messageConfig.contains(path)) {
                String message = messageConfig.getString(path, "§cMessage not found: " + path);
                if (replace != null && !replace.isEmpty()) {
                    message = message.replace("%c", replace);
                }
                return ChatColor.translateAlternateColorCodes('&', message);
            } else {
                return "§cMessage not found: " + path;
            }
        });
    }

    public String getMessage(String path) {
        return getMessage(path, null);
    }

    public List<String> getMessageList(String path) {
        return messageListCache.computeIfAbsent(path, k -> {
            if (messageConfig.contains(path)) {
                List<String> messages = messageConfig.getStringList(path);
                List<String> coloredMessages = new ArrayList<>();
                for (String message : messages) {
                    coloredMessages.add(ChatColor.translateAlternateColorCodes('&', message));
                }
                return coloredMessages;
            } else {
                return Collections.singletonList("§cMessage list not found: " + path);
            }
        });
    }

    // ========== Helper Methods ==========
    private void checkArmorEquipEventPlugin() {
        // Legacy compatibility stub; no external armor plugin required.
    }

    private void createSkinFolderIfMissing() {
        File skinFolder = new File(getDataFolder(), "skin");
        if (!skinFolder.exists()) {
            boolean created = skinFolder.mkdirs();
            if (created) {
                getLogger().info("✅ Đã tạo thư mục skin/ để lưu dữ liệu skin người chơi.");
            } else {
                getLogger().warning("⚠️ Không thể tạo thư mục skin/. Hãy kiểm tra quyền ghi.");
            }
        }
    }

    // ========== Plugin Context for Dependency Injection ==========
    public static class PluginContext {
        private final Main plugin;
        private ItemManager itemManager;
        private HorseManager horseManager;
        private SkillManager skillManager;
        private PartyManager partyManager;
        private NPCManager npcManager;

        public PluginContext(Main plugin) {
            this.plugin = plugin;
        }

        public Main getPlugin() { return plugin; }

        public ItemManager getItemManager() {
            if (itemManager == null) {
                itemManager = new ItemManager(plugin);
            }
            return itemManager;
        }

        public HorseManager getHorseManager() {
            if (horseManager == null) {
                horseManager = new HorseManager(plugin);
            }
            return horseManager;
        }

        public SkillManager getSkillManager() {
            if (skillManager == null) {
                skillManager = new SkillManager(plugin);
            }
            return skillManager;
        }

        public PartyManager getPartyManager() {
            if (partyManager == null) {
                partyManager = new PartyManager(plugin);
            }
            return partyManager;
        }

        public NPCManager getNPCManager() {
            if (npcManager == null) {
                npcManager = NPCManager.getInstance();
            }
            return npcManager;
        }
    }
}