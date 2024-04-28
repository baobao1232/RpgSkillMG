package king.rpgtest;

import king.rpgtest.Class.BacThayPhaoSung.BacThayPhaoSungListener;
import king.rpgtest.PartySystem.PartyCommands;
import king.rpgtest.PartySystem.PartyListener;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.Class.PhapSuNguyenTo.PhapSuNguyenToListener;
import king.rpgtest.PlayerData.PlayerDataListener;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerGUI.PlayerGuiStatsListener;
import king.rpgtest.SkillSystem.SkillListener;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.UUID;

public class Main extends JavaPlugin  {
    @Override
    public void onEnable() {
        SkillManager skillManager = new SkillManager(this);
        PartyManager partyManager = new PartyManager(this);

        getLogger().info("RPGTEST đã được kích hoạt");
        registerCommands(skillManager, partyManager);
        registerEvents(skillManager, partyManager);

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
    }

    public void onDisable(){
        PlayerDataManager.saveAllPlayerDataToJson();
        getLogger().info("RPGTEST đã được tắt");
    }

    public static Main getPlugin(){
        return JavaPlugin.getPlugin(Main.class);
    }

    private void registerCommands(SkillManager skillManager, PartyManager partyManager) {
        getCommand("rpg").setExecutor(new Commands(skillManager));
        getCommand("party").setExecutor(new PartyCommands(partyManager));
        getCommand("chat").setExecutor(new Commands(skillManager));
    }



    private void registerEvents(SkillManager skillManager, PartyManager partyManager) {
        getServer().getPluginManager().registerEvents(new PlayerDataListener(this, partyManager), this);
        getServer().getPluginManager().registerEvents(new SkillListener(skillManager), this);
        getServer().getPluginManager().registerEvents(new PhapSuNguyenToListener(), this);
        getServer().getPluginManager().registerEvents(new ClassListener(), this);
        getServer().getPluginManager().registerEvents(new BacThayPhaoSungListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerGuiStatsListener(this), this);
        getServer().getPluginManager().registerEvents(new PartyListener(partyManager), this);

    }


}
