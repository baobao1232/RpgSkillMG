package king.rpgtest;

import org.bukkit.plugin.java.JavaPlugin;

public class Main extends JavaPlugin {
    @Override
    public void onEnable() {

        SkillManager skillManager = new SkillManager(this);

        getLogger().info("RPGTEST đã được kích hoạt");
        getCommand("skills").setExecutor(new Commands(skillManager));
        getCommand("class").setExecutor(new Commands(skillManager));
        getServer().getPluginManager().registerEvents(new SkillListener(skillManager), this);
        getServer().getPluginManager().registerEvents(new MageListener(), this);
        getServer().getPluginManager().registerEvents(new ClassListener(), this);
    }

    public void onDisable(){
        getLogger().info("RPGTEST đã được tắt");
    }

    public static Main getPlugin(){
        return JavaPlugin.getPlugin(Main.class);
    }
}
