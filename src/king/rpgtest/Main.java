package king.rpgtest;

import org.bukkit.plugin.java.JavaPlugin;

public class Main extends JavaPlugin {
    @Override
    public void onEnable() {

        SkillManager skillManager = new SkillManager(this);

        getLogger().info("RPGTEST đã được kích hoạt");
        getCommand("skills").setExecutor(new Commands(skillManager));
        getServer().getPluginManager().registerEvents(new SkillListener(skillManager), this);
    }

    public void onDisable(){
        getLogger().info("RPGTEST đã được tắt");
    }
}
