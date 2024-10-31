package king.rpgtest;

import king.rpgtest.Class.BacThayPhaoSung.BacThayPhaoSungListener;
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
import king.rpgtest.ItemSystem.ItemUpdate.ItemUpdateCommand;
import king.rpgtest.ItemSystem.ItemUpdate.ItemUpdateListener;
import king.rpgtest.MarketPlaceSystem.MarketPlaceCommand;
import king.rpgtest.MarketPlaceSystem.ShopListener;
import king.rpgtest.MarketPlaceSystem.ShopManager;
import king.rpgtest.PartySystem.PartyCommands;
import king.rpgtest.PartySystem.PartyListener;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataListener;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathListener;
import king.rpgtest.PlayerGUI.PlayerGuiStatsListener;
import king.rpgtest.QuestsSystem.QuestsGuiListener;
import king.rpgtest.SkillSystem.Buff.BuffCommands;
import king.rpgtest.SkillSystem.SkillCommand;
import king.rpgtest.SkillSystem.SkillListener;
import king.rpgtest.SkillSystem.SkillManager;
import net.milkbowl.vault.chat.Chat;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.permission.Permission;
import org.black_ixx.playerpoints.PlayerPoints;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.UUID;

public class Main extends JavaPlugin {
    private static Economy econ = null;
    private static Permission perms = null;
    private static Chat chat = null;
    private static PlayerPoints playerPoints;
    private static ShopManager shopManager;
    private AdminItemsGUI adminItemsGUI;

    @Override
    public void onEnable() {
        if (!setupDependencies()) {
            return;
        }
        //ParticleSFX.setPlugin(this);
        saveDefaultConfig(); // Đảm bảo rằng file config đã tồn tại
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
    }

    @Override
    public void onDisable() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            ItemListener.clearhash(player);
        }

        PlayerDataManager.saveAllPlayerDataToJson();
        getLogger().info("RPGTEST đã được tắt");
        getLogger().info(String.format("[%s] Disabled Version %s", getDescription().getName(), getDescription().getVersion()));
    }

    public static Main getPlugin() {
        return JavaPlugin.getPlugin(Main.class);
    }

    private boolean setupDependencies() {
        return setupEconomy() && setupPermissions() && setupChat() && setupPlayerPoints();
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

    private boolean setupChat() {
        RegisteredServiceProvider<Chat> rsp = getServer().getServicesManager().getRegistration(Chat.class);
        chat = rsp.getProvider();
        return chat != null;
    }

    private boolean setupPermissions() {
        RegisteredServiceProvider<Permission> rsp = getServer().getServicesManager().getRegistration(Permission.class);
        perms = rsp.getProvider();
        return perms != null;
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
        SkillManager skillManager = new SkillManager(this);
        PartyManager partyManager = new PartyManager(this);
        ItemManager itemManager = new ItemManager(this);
        shopManager = new ShopManager(this);
        HorseManager horseManager = new HorseManager(this);

        getLogger().info("RPGTEST đã được kích hoạt");

        PlayerDataListener.startAutoSaveTask();
        PlayerDataListener.startActionBarUpdateTask();
        PlayerDataListener.startMPRegenerationTask();
        PlayerDataListener.startInventoryCheckTask();
        ItemListener.startCheckVuKhi(itemManager);
        ItemListener.startcheckRingSlots(itemManager);
        new HorseTaskClear(this, horseManager).runTaskTimer(this, 0L, 20L * 60);
    }

    private void registerCommandsAndEvents() {
        SkillManager skillManager = new SkillManager(this);
        PartyManager partyManager = new PartyManager(this);
        ItemManager itemManager = new ItemManager(this);
        HorseManager horseManager = new HorseManager(this);

        registerCommands(skillManager, partyManager, itemManager, shopManager, horseManager);
        registerEvents(skillManager, partyManager, itemManager, shopManager, horseManager);
    }

    private void registerCommands(SkillManager skillManager, PartyManager partyManager, ItemManager itemManager, ShopManager shopManager, HorseManager horseManager) {
        getCommand("rpg").setExecutor(new Commands(skillManager));
        getCommand("chat").setExecutor(new Commands(skillManager));
        getCommand("party").setExecutor(new PartyCommands(partyManager));
        getCommand("items").setExecutor(new ItemCommand(this, itemManager));
        getCommand("cuonghoa").setExecutor(new ItemUpdateCommand(this, itemManager));
        getCommand("banbe").setExecutor(new FaECommand(this));
        getCommand("skill").setExecutor(new SkillCommand(this, skillManager));
        getCommand("market").setExecutor(new MarketPlaceCommand(shopManager));
        getCommand("horse").setExecutor(new HorseCommand(horseManager));
        getCommand("buff").setExecutor(new BuffCommands());
    }

    private void registerEvents(SkillManager skillManager, PartyManager partyManager, ItemManager itemManager, ShopManager shopManager, HorseManager horseManager) {
        getServer().getPluginManager().registerEvents(new PlayerDataListener(this, partyManager, itemManager), this);
        getServer().getPluginManager().registerEvents(new SkillListener(skillManager), this);
        getServer().getPluginManager().registerEvents(new PhapSuNguyenToListener(), this);
        getServer().getPluginManager().registerEvents(new MucSuListener(), this);
        getServer().getPluginManager().registerEvents(new ClassListener(itemManager), this);
        getServer().getPluginManager().registerEvents(new BacThayPhaoSungListener(), this);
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
    }

    private void updatePlayerData() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            UUID playerUUID = player.getUniqueId();
            if (!PlayerDataManager.getPlayerDataCache().containsKey(playerUUID)) {
                PlayerDataManager.loadPlayerData(player);
            }
        }
    }

    private void checkArmorEquipEventPlugin() {
        if (getServer().getPluginManager().getPlugin("ArmorEquipEvent") != null) {
            getLogger().info("Plugin ArmorEquipEvent đã được cài đặt");
        } else {
            getLogger().warning("Không tìm thấy plugin ArmorEquipEvent, vui lòng kiểm tra lại plugin");
        }
    }
}
