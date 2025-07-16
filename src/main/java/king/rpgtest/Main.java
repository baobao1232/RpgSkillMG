package king.rpgtest;

import king.rpgtest.ChatSystem.ChatCommand;
import king.rpgtest.ChatSystem.ChatListener;
import king.rpgtest.ChatSystem.ChatManager;
import king.rpgtest.Class.XaThu.XaThuListener;
import king.rpgtest.Class.KiSi.KiSiListener;
import king.rpgtest.Class.KiemKhach.KiemKhachListener;
import king.rpgtest.Class.MucSu.MucSuListener;
import king.rpgtest.Class.Newbie.NewbieListener;
import king.rpgtest.Class.PhapSuNguyenTo.PhapSuNguyenToListener;
import king.rpgtest.Class.ThuatSi.ThuatSiListener;
import king.rpgtest.Class.TrieuHoiSu.TrieuHoiSuListener;
import king.rpgtest.FriendAndEnemySystem.FaECommand;
import king.rpgtest.FriendAndEnemySystem.FaEListener;
import king.rpgtest.HorseSystem.HorseCommand;
import king.rpgtest.HorseSystem.HorseListener;
import king.rpgtest.HorseSystem.HorseManager;
import king.rpgtest.HorseSystem.HorseTaskClear;
import king.rpgtest.ItemSystem.AdminItems.AdminItemListener;
import king.rpgtest.ItemSystem.AdminItems.AdminItemsGUI;
import king.rpgtest.ItemSystem.ItemCommand;
import king.rpgtest.ItemSystem.ItemListener;
import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.ItemSystem.ItemSkinSystem.ItemSkinGui;
import king.rpgtest.ItemSystem.ItemSkinSystem.ItemSkinListener;
import king.rpgtest.ItemSystem.ItemSkinSystem.ItemSkinManager;
import king.rpgtest.ItemSystem.ItemSkinSystem.ItemSkinMetaData;
import king.rpgtest.ItemSystem.ItemUpdate.ItemUpdateCommand;
import king.rpgtest.ItemSystem.ItemUpdate.ItemUpdateListener;
import king.rpgtest.ItemSystem.SetBonusManager;
import king.rpgtest.License.LicenseManager;
import king.rpgtest.MarketPlaceSystem.MarketPlaceCommand;
import king.rpgtest.MarketPlaceSystem.ShopListener;
import king.rpgtest.MarketPlaceSystem.ShopManager;
import king.rpgtest.Papi.ManaPlaceholderExpansion;
import king.rpgtest.PartySystem.PartyCommands;
import king.rpgtest.PartySystem.PartyListener;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.ActionBarManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataListener;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathCommands;
import king.rpgtest.PlayerDeathSystem.PlayerDeathListener;
import king.rpgtest.PlayerDeathSystem.SoulSystem.SoulListener;
import king.rpgtest.PlayerGUI.PlayerGuiStatsListener;
import king.rpgtest.QuestsSystem.QuestsGuiListener;
import king.rpgtest.SelectCharacter.CharacterCommands;
import king.rpgtest.SelectCharacter.CharacterListener;
import king.rpgtest.SkillSystem.Buff.BuffCommands;
import king.rpgtest.SkillSystem.SkillCommand;
import king.rpgtest.SkillSystem.SkillListener;
import king.rpgtest.SkillSystem.SkillManager;
import net.milkbowl.vault.chat.Chat;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.permission.Permission;
import org.black_ixx.playerpoints.PlayerPoints;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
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
    private Map<String, ItemSkinMetaData> skinLibrary;
    private Map<UUID, ItemStack> playerWeaponCache;
    private ItemSkinGui itemSkinGui;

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

        saveDefaultConfig(); // Đảm bảo rằng file config đã tồn tại

        File itemsetsFile = new File(getDataFolder(), "itemsets.yml");
        if (!itemsetsFile.exists()) {
            saveResource("itemsets.yml", false); // Copy lần đầu nếu chưa có
        }
        FileConfiguration itemsetsConfig = YamlConfiguration.loadConfiguration(itemsetsFile);
        SetBonusManager.loadSetBonuses(itemsetsConfig); // Load các bonus từ file

        FileConfiguration config = getConfig();
        PlayerData.loadExpRequirements(config);

        File itemsFolder = new File(getDataFolder(), "items");
        if (!itemsFolder.exists()) {
            itemsFolder.mkdirs();
        }

        adminItemsGUI = new AdminItemsGUI(itemsFolder);
        initializeComponents();
        registerCommandsAndEvents();
        updatePlayerData();
        checkArmorEquipEventPlugin();

        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new ManaPlaceholderExpansion().register();
        }

        ChatManager.setup();
//
//        LicenseManager licenseManager = new LicenseManager(this);
//        licenseManager.checkLicenseAsync(isValid -> {
//            if (!isValid) {
//                getLogger().warning("Plugin sẽ bị tắt vì license không hợp lệ.");
//                getServer().getPluginManager().disablePlugin(this);
//                return;
//            }
//
//            // ✅ Chỉ chạy khi license hợp lệ
//
//        });
    }


    @Override
    public void onDisable() {
        // Xóa stats trước khi lưu
        for (Player player : Bukkit.getOnlinePlayers()) {
            ItemListener.removePlayerStats(player.getUniqueId());
            ItemListener.clearhash(player);
        }

        // Lưu tất cả dữ liệu người chơi
        PlayerDataManager.saveAllPlayerDataToJson();

        // Xóa holograms
        PlayerDataManager.removeAllHolograms();

        getLogger().info("RPGTEST đã được tắt");
        instance = null;
        getLogger().info(String.format("[%s] Disabled Version %s", getDescription().getName(), getDescription().getVersion()));
    }


    public static Main getPlugin() {
        return instance;
    }

    private boolean setupDependencies() {
        return setupEconomy() && setupPlayerPoints();
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            getLogger().severe(String.format("[%s] - Vault plugin not found!", getDescription().getName()));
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
            getLogger().severe("PlayerPoints plugin not found!");
            return false;
        }
        playerPoints = (PlayerPoints) getServer().getPluginManager().getPlugin("PlayerPoints");
        return playerPoints != null;
    }

    public static Economy getEconomy() {
        return econ;
    }

    public static Permission getPermissions() {
        return perms;
    }

    public static Chat getChat() {
        return chat;
    }

    public static PlayerPoints getPlayerPoints() {
        return playerPoints;
    }

    private void initializeComponents() {
        ItemManager itemManager = new ItemManager(this);
        shopManager = new ShopManager(this);
        HorseManager horseManager = new HorseManager(this);


        getLogger().info("RPGTEST đã được kích hoạt");

        PlayerDataListener.startMPRegenerationTask();
        PlayerDataListener.startInventoryCheckTask();
        PlayerDataListener.startAutoSaveTask();
        ActionBarManager.startGlobalActionBarTask();
        //ItemListener.startCheckVuKhi(itemManager);
        ItemListener.startcheckRingSlots(itemManager);
        HorseListener.startMountMonitorTask(this);

        new HorseTaskClear(this, horseManager).runTaskTimer(this, 0L, 20L * 60);
    }


    private void registerCommandsAndEvents() {
        SkillManager skillManager = new SkillManager(this);
        PartyManager partyManager = new PartyManager(this);
        ItemManager itemManager = new ItemManager(this);
        HorseManager horseManager = new HorseManager(this);

        // Khởi tạo ItemSkinManager, skinLibrary và playerWeaponCache chỉ một lần
        ItemSkinManager itemSkinManager = new ItemSkinManager(this);
        Map<String, ItemSkinMetaData> skinLibrary = loadSkinYML(); // Hoặc phương thức khác để load skinLibrary
        Map<UUID, ItemStack> playerWeaponCache = new HashMap<>(); // Khởi tạo map playerWeaponCache

        // Khởi tạo ItemSkinGui với đầy đủ tham số
        ItemSkinGui itemSkinGui = new ItemSkinGui(itemSkinManager, skinLibrary, playerWeaponCache);

        // Đăng ký các lệnh và sự kiện
        registerCommands(skillManager, partyManager, itemManager, shopManager, horseManager, itemSkinGui);
        registerEvents(skillManager, partyManager, itemManager, shopManager, horseManager);
    }

    private void registerCommands(SkillManager skillManager, PartyManager partyManager, ItemManager itemManager, ShopManager shopManager, HorseManager horseManager, ItemSkinGui itemSkinGui) {
        // Đăng ký các lệnh với các Executor
        getCommand("rpg").setExecutor(new Commands(skillManager));
        getCommand("chat").setExecutor(new Commands(skillManager));
        getCommand("party").setExecutor(new PartyCommands(partyManager));

        // Đảm bảo itemSkinGui đã được khởi tạo và truyền vào, không cần khởi tạo lại itemSkinManager và skinLibrary
        getCommand("items").setExecutor(new ItemCommand(this, itemManager, itemSkinManager, itemSkinGui, skinLibrary));

        getCommand("cuonghoa").setExecutor(new ItemUpdateCommand(this, itemManager));
        getCommand("banbe").setExecutor(new FaECommand(this));
        getCommand("skill").setExecutor(new SkillCommand(this, skillManager));
        getCommand("market").setExecutor(new MarketPlaceCommand(shopManager));
        getCommand("horse").setExecutor(new HorseCommand(horseManager));
        getCommand("buff").setExecutor(new BuffCommands());
        getCommand("character").setExecutor(new CharacterCommands());
        getCommand("chat").setExecutor(new ChatCommand());
        getCommand("death").setExecutor(new PlayerDeathCommands());
    }


    private void registerEvents(SkillManager skillManager, PartyManager partyManager, ItemManager itemManager, ShopManager shopManager, HorseManager horseManager) {
        getServer().getPluginManager().registerEvents(new PlayerDataListener(this, partyManager, itemManager), this);
        getServer().getPluginManager().registerEvents(new SkillListener(skillManager), this);
        getServer().getPluginManager().registerEvents(new PhapSuNguyenToListener(), this);
        getServer().getPluginManager().registerEvents(new MucSuListener(), this);
        getServer().getPluginManager().registerEvents(new ClassListener(itemManager), this);
        getServer().getPluginManager().registerEvents(new XaThuListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerGuiStatsListener(this, partyManager), this);
        getServer().getPluginManager().registerEvents(new PartyListener(partyManager), this);
        getServer().getPluginManager().registerEvents(new ItemListener(itemManager), this);
        getServer().getPluginManager().registerEvents(new ItemUpdateListener(itemManager), this);
        getServer().getPluginManager().registerEvents(new FaEListener(), this);
        getServer().getPluginManager().registerEvents(new QuestsGuiListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerDeathListener(), this);
        getServer().getPluginManager().registerEvents(new ShopListener(this, shopManager), this);
        getServer().getPluginManager().registerEvents(new AdminItemListener(new File(getDataFolder(), "items"), itemManager), this);
        getServer().getPluginManager().registerEvents(new HorseListener(horseManager), this);
        getServer().getPluginManager().registerEvents(new KiemKhachListener(), this);
        getServer().getPluginManager().registerEvents(new TrieuHoiSuListener(), this);
        getServer().getPluginManager().registerEvents(new KiSiListener(), this);
        getServer().getPluginManager().registerEvents(new NewbieListener(), this);
        getServer().getPluginManager().registerEvents(new ThuatSiListener(), this);
        getServer().getPluginManager().registerEvents(new Test(), this);
        getServer().getPluginManager().registerEvents(new CharacterListener(), this);
        getServer().getPluginManager().registerEvents(new ChatListener(), this);
        getServer().getPluginManager().registerEvents(new SoulListener(), this);
        // Hệ thống Skin Item
        createSkinFolderIfMissing();
        this.itemSkinManager = new ItemSkinManager(this);
        this.skinLibrary = loadSkinYML();
        this.playerWeaponCache = new HashMap<>();
        this.itemSkinGui = new ItemSkinGui(itemSkinManager, skinLibrary, playerWeaponCache);

        getServer().getPluginManager().registerEvents(new ItemSkinListener(itemSkinGui, playerWeaponCache, itemSkinManager), this);
    }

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

    public void loadMessage() {
        messageFile = new File(getDataFolder(), "message.yml");

        // Kiểm tra xem file message.yml có tồn tại không, nếu không thì tạo mới
        if (!messageFile.exists()) {
            getDataFolder().mkdirs();
            try {
                // Tạo file và sao chép nội dung từ file trong resources
                saveResource("message.yml", false);  // Đây là cách dùng đúng
                getLogger().info("message.yml đã được tạo.");
            } catch (Exception e) {
                getLogger().severe("Không thể tạo file message.yml: " + e.getMessage());
            }
        }

        // Sau khi tạo hoặc file tồn tại, tải cấu hình từ file
        messageConfig = YamlConfiguration.loadConfiguration(messageFile);
        getLogger().info("Đã tải message.yml thành công!");
    }

    public String getMessage(String path, String replace) {
        // Kiểm tra xem messageConfig có chứa path không
        if (messageConfig.contains(path)) {
            // Lấy thông điệp từ file config
            String message = messageConfig.getString(path, "§cMessage not found: " + path);

            // Nếu có giá trị replace, thay thế placeholder %c
            if (replace != null && !replace.isEmpty()) {
                message = message.replace("%c", replace);
            }

            // Chuyển mã màu từ '&' thành màu sắc Minecraft
            return ChatColor.translateAlternateColorCodes('&', message);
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

    private Map<String, ItemSkinMetaData> loadSkinYML() {
        Map<String, ItemSkinMetaData> map = new HashMap<>();

        File folder = getDataFolder();
        if (!folder.exists()) folder.mkdirs(); // tạo thư mục plugin nếu chưa có

        File file = new File(folder, "skin.yml");
        if (!file.exists()) {
            saveResource("skin.yml", false); // copy từ src/main/resources nếu có
            getLogger().info("Đã tạo file skin.yml mặc định.");
        }

        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = config.getConfigurationSection("skins");
        if (section == null) {
            getLogger().warning("Không tìm thấy mục 'skins' trong skin.yml.");
            return map;
        }

        for (String key : section.getKeys(false)) {
            try {
                ItemSkinMetaData meta = new ItemSkinMetaData();
                meta.id = key;
                meta.name = config.getString("skins." + key + ".name", key);
                meta.material = Material.valueOf(config.getString("skins." + key + ".material", "STONE"));
                meta.model = config.getInt("skins." + key + ".model", 0);
                meta.lore = config.getStringList("skins." + key + ".lore");

                map.put(key, meta);
            } catch (Exception e) {
                getLogger().warning("Lỗi khi load skin '" + key + "': " + e.getMessage());
            }
        }

        return map;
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
