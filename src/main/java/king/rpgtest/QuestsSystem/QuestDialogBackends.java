package king.rpgtest.QuestsSystem;

import king.rpgtest.Main;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import net.citizensnpcs.api.npc.NPC;
import java.util.List;

public final class QuestDialogBackends {
    private static QuestDialogBackend backend;
    private static boolean strict;
    private QuestDialogBackends(){}
    public static void start(YamlConfiguration config){
        String mode=config.getString("backend","auto");
        strict="gameui".equalsIgnoreCase(mode);
        if("native".equalsIgnoreCase(mode))return;
        var plugin=Bukkit.getPluginManager().getPlugin("GameUI");
        if(plugin==null||!plugin.isEnabled()){
            if(strict)Main.getPlugin().getLogger().warning("GameUI backend requested, but GameUI is not enabled.");
            return;
        }
        if(!Bukkit.getMinecraftVersion().equals("1.21.11")){
            Main.getPlugin().getLogger().warning("GameUI integration 0.0.36 is gated to Paper 1.21.11; not verified for "+Bukkit.getMinecraftVersion());
            return;
        }
        if(!plugin.getDescription().getVersion().equals("0.0.36")){
            Main.getPlugin().getLogger().warning("GameUI integration expects 0.0.36; found "+plugin.getDescription().getVersion());return;
        }
        try{
            backend=(QuestDialogBackend)Class.forName("king.rpgtest.QuestsSystem.gameui.GameUIQuestBackend").getConstructor().newInstance();
            backend.start(config);
            Main.getPlugin().getLogger().info("Optional GameUI quest backend initialized.");
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ex){
            if(backend!=null)try{backend.shutdown();}catch(RuntimeException|LinkageError ignored){}
            backend=null;Main.getPlugin().getLogger().log(java.util.logging.Level.WARNING,"GameUI adapter unavailable; build with -Pgameui",ex);
        }
    }
    public static boolean show(Player p,NPC npc,String heading,String text,String token,List<NPCDialogUI.Button> choices){
        if(backend!=null)try{if(backend.show(p,npc,heading,text,token,choices))return true;}
        catch(RuntimeException|LinkageError ex){
            Main.getPlugin().getLogger().log(java.util.logging.Level.WARNING,"GameUI quest display failed",ex);
            close(p);
        }
        if(strict){p.sendMessage("§cGameUI chưa sẵn sàng. Báo admin kiểm tra console.");return true;}
        return false;
    }
    public static void close(Player p){if(backend!=null)try{backend.close(p);}catch(RuntimeException|LinkageError ex){Main.getPlugin().getLogger().warning("GameUI close failed: "+ex);}}
    public static void shutdown(){if(backend!=null)try{backend.shutdown();}finally{backend=null;}}
}
