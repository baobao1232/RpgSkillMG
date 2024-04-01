package king.rpgtest;

import king.rpgtest.BacThayPhaoSung.BacThayPhaoSungListener;
import king.rpgtest.PhapSuNguyenTo.PhapSuNguyenToListener;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataListener;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class Main extends JavaPlugin {
    @Override
    public void onEnable() {
        SkillManager skillManager = new SkillManager(this);

        getLogger().info("RPGTEST đã được kích hoạt");
        registerCommands(skillManager);
        registerEvents(skillManager);

        PlayerDataListener.startAutoSaveTask();
    }

    public void onDisable(){
        PlayerDataManager.saveAllPlayerDataToJson();
        getLogger().info("RPGTEST đã được tắt");
    }

    public static Main getPlugin(){
        return JavaPlugin.getPlugin(Main.class);
    }

    private void registerCommands(SkillManager skillManager) {
        getCommand("skills").setExecutor(new Commands(skillManager));
        getCommand("class").setExecutor(new Commands(skillManager));
        getCommand("saveallplayerdata").setExecutor(new Commands(skillManager));
        getCommand("removeallcache").setExecutor(new Commands(skillManager));
    }

    private void registerEvents(SkillManager skillManager) {
        getServer().getPluginManager().registerEvents(new PlayerDataListener(this), this);
        getServer().getPluginManager().registerEvents(new SkillListener(skillManager), this);
        getServer().getPluginManager().registerEvents(new PhapSuNguyenToListener(), this);
        getServer().getPluginManager().registerEvents(new ClassListener(), this);
        getServer().getPluginManager().registerEvents(new BacThayPhaoSungListener(), this);
    }
}
