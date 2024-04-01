package king.rpgtest;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;

public class Commands implements CommandExecutor {
    private final SkillManager skillManager;

    public Commands(SkillManager skillManager){
        this.skillManager = skillManager;
    }
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args){

        if(!(sender instanceof Player)){
            sender.sendMessage("Su dung cmd trong game di");
            return true;
        }
        Player player = (Player) sender;

        if(cmd.getName().equalsIgnoreCase("skills")){
            player.openInventory(SkillGui.createSkillGui(player, skillManager.getSkillsList(), "Kỹ năng"));
            return true;
        }

        if(cmd.getName().equalsIgnoreCase("class")) {
            player.openInventory(SkillGui.createClassSelectionGui());
            return true;
        }

        if(cmd.getName().equalsIgnoreCase("saveallplayerdata")) {
            PlayerDataManager.saveAllPlayerDataToJson();
            return true;
        }

        if(cmd.getName().equalsIgnoreCase("removeallcache")){
            PlayerDataManager.getPlayerDataCache().clear();
            player.sendMessage("Đã xoá all player cache đang online");
            return true;
        }

        return false;
    }

}
