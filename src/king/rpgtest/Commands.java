package king.rpgtest;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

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

        return false;
    }
}
