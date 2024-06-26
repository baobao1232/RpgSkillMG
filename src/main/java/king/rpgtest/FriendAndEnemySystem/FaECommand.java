package king.rpgtest.FriendAndEnemySystem;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

public class FaECommand implements CommandExecutor {
    private final JavaPlugin plugin;

    public FaECommand(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return true; // Return true instead of false when command cannot be executed by console
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            player.sendMessage("Usage: /banbe help");
            return true; // Return true instead of false for command usage instructions
        }

        String subCommand = args[0].toLowerCase();

        // Handle GUI command
        if (subCommand.equals("gui")) {
            FaEGUI.openFriendsGui(player);
            return true;
        }

        // Ensure there are enough arguments for sub-commands
        if (args.length < 2) {
            player.sendMessage("Usage: /banbe <add|remove|dongy|tuchoi|gui> <ten>");
            return true;
        }

        String targetName = args[1];

        // Handle sub-commands with two arguments
        switch (subCommand) {
            case "add":
                FaEGUI.processFriendRequest(player, targetName);
                break;
            case "remove":
                FaEGUI.removeFriend(player, targetName);
                break;
            case "dongy":
                FaEGUI.acceptFriendRequest(player, targetName);
                break;
            case "tuchoi":
                FaEGUI.rejectFriendRequest(player, targetName);
                break;
            default:
                player.sendMessage("Invalid sub-command. Usage: /banbe <add|remove|dongy|tuchoi|gui> <ten>");
                break;
        }

        return true; // Return true for command execution success
    }


}
