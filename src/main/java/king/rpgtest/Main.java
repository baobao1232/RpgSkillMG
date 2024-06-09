package king.rpgtest;

import king.rpgtest.Class.BacThayPhaoSung.BacThayPhaoSungListener;
import king.rpgtest.Class.PhapSuNguyenTo.PhapSuNguyenToListener;
import king.rpgtest.FriendAndEnemySystem.FaECommand;
import king.rpgtest.ItemSystem.ItemCommand;
import king.rpgtest.ItemSystem.ItemListener;
import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.ItemSystem.ItemUpdate.ItemUpdateCommand;
import king.rpgtest.ItemSystem.ItemUpdate.ItemUpdateListener;
import king.rpgtest.PartySystem.PartyCommands;
import king.rpgtest.PartySystem.PartyListener;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerDataListener;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerGUI.PlayerGuiStatsListener;
import king.rpgtest.SkillSystem.SkillListener;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

public class Main extends JavaPlugin  {

    @Override
    public void onEnable() {

        //ArmorEquipEvent.registerListener(this);
        SkillManager skillManager = new SkillManager(this);
        PartyManager partyManager = new PartyManager(this);
        ItemManager itemManager = new ItemManager(this);
        getLogger().info("RPGTEST đã được kích hoạt");

        registerCommands(skillManager, partyManager, itemManager);
        registerEvents(skillManager, partyManager, itemManager);

        for (Player player : Bukkit.getOnlinePlayers()) {
            UUID playerUUID = player.getUniqueId();
            if (!PlayerDataManager.getPlayerDataCache().containsKey(playerUUID)) {
                // Nếu không có trong cache, tạo cache cho người chơi
                PlayerDataManager.loadPlayerData(player);
            }
        }

        PlayerDataListener.startAutoSaveTask();
        PlayerDataListener.startActionBarUpdateTask();
        PlayerDataListener.startMPRegenerationTask();
        ItemListener.startCheckVuKhi(itemManager);
        ItemListener.startcheckRingSlots(itemManager);
        //ItemListener.startInventoryCheckTask();
        if(getServer().getPluginManager().getPlugin("ArmorEquipEvent") != null){
            getLogger().info("Plugin ArmorEquipEvent đã được cài đặt");
        }else{
            getLogger().warning("Không tìm thấy plugin ArmorEquipEvent, vui lòng kiểm tra lại plugin");
        }

    }

    @Override
    public void onDisable(){
        PlayerDataManager.saveAllPlayerDataToJson();
        getLogger().info("RPGTEST đã được tắt");
    }

    public static Main getPlugin(){
        return JavaPlugin.getPlugin(Main.class);
    }

    private void registerCommands(SkillManager skillManager, PartyManager partyManager, ItemManager itemManager) {
        getCommand("rpg").setExecutor(new Commands(skillManager));
        getCommand("chat").setExecutor(new Commands(skillManager));
        getCommand("party").setExecutor(new PartyCommands(partyManager));
        getCommand("items").setExecutor(new ItemCommand(this, itemManager));
        getCommand("cuonghoa").setExecutor(new ItemUpdateCommand(this, itemManager));
        getCommand("banbe").setExecutor(new FaECommand(this));
    }

    private void registerEvents(SkillManager skillManager, PartyManager partyManager, ItemManager itemManager) {
        getServer().getPluginManager().registerEvents(new PlayerDataListener(this, partyManager), this);
        getServer().getPluginManager().registerEvents(new SkillListener(skillManager), this);
        getServer().getPluginManager().registerEvents(new PhapSuNguyenToListener(), this);
        getServer().getPluginManager().registerEvents(new ClassListener(itemManager), this);
        getServer().getPluginManager().registerEvents(new BacThayPhaoSungListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerGuiStatsListener(this), this);
        getServer().getPluginManager().registerEvents(new PartyListener(partyManager), this);
        getServer().getPluginManager().registerEvents(new ItemListener(itemManager), this);
        getServer().getPluginManager().registerEvents(new ItemUpdateListener(itemManager), this);
        //getServer().getPluginManager().registerEvents(new FaEListener(), this);

    }
}
