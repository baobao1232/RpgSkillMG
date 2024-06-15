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
            return false;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            player.sendMessage("Usage: /banbe help");
            return false;
        }

        if (args.length == 1 || args[1].equalsIgnoreCase("gui")) {
            FaEGUI.openFriendsGui(player);
            return false;
        }

        if (args.length == 2) {
            String subCommand = args[0].toLowerCase();
            String targetName = args[1];

            if (subCommand.equals("add")) {
                FaEGUI.processFriendRequest(player, targetName);
            } else if (subCommand.equals("remove")) {
                FaEGUI.removeFriend(player, targetName);
            } else if (subCommand.equals("dongy")) {
                FaEGUI.acceptFriendRequest(player, targetName);
            } else if (subCommand.equals("tuchoi")) {
                FaEGUI.rejectFriendRequest(player, targetName);
            } else {
                player.sendMessage("Invalid sub-command. Usage: /banbe <add|remove|dongy|tuchoi|gui> <ten>");
            }
        } else {
            player.sendMessage("Usage: /banbe <add|remove|dongy|tuchoi|gui> <ten>");
        }


        return false;
    }

}
