package king.rpgtest.FriendAndEnemySystem;

import king.rpgtest.Main;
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
            return true;
        }

        if (args.length == 2) {
            String subCommand = args[0].toLowerCase();
            String targetName = args[1];

            if (subCommand.equals("add")) {
                //addFriend(player, targetName);
            } else if (subCommand.equals("remove")) {
                removeFriend(player, targetName);
            } else if (subCommand.equals("dongy")) {
                acceptRequest(player, targetName);
            } else if (subCommand.equals("tuchoi")) {
                denyRequest(player, targetName);
            } else {
                player.sendMessage("Invalid sub-command. Usage: /banbe <add|remove|dongy|tuchoi|gui> <ten>");
            }
        } else {
            player.sendMessage("Usage: /banbe <add|remove|dongy|tuchoi|gui> <ten>");
        }


        return false;
    }

//    private void addFriend(Player player, String targetName) {
//        UUID playerUUID = player.getUniqueId();
//
//        if(faEManager.getPlayerData(playerUUID).getSentRequests().contains(targetName)){
//            player.sendMessage("Bạn đã gửi lời mời kết bạn cho người này rồi");
//            return;
//        }
//
//        if(player.getName().equals(targetName)){
//            player.sendMessage("Khùng à ??");
//            return;
//        }
//
//        Player targetPlayer = Bukkit.getPlayer(targetName);
//        if(targetPlayer == null){
//            player.sendMessage("Không tìm thấy người chơi " + targetName);
//            return;
//        }
//
//        UUID targetUUID = targetPlayer.getUniqueId();
//        FaEData targetData = faEManager.getPlayerData(targetUUID);
//        targetData.getReceivedRequests().add(player.getName());
//        targetPlayer.sendMessage(player.getName() + " Đã gửi cho bạn 1 lời mời kết bạn");
//        player.sendMessage("Đã gởi lời mời kết bạn cho " + targetName + ".");
//    }

    private void removeFriend(Player player, String targetName) {
        // Thêm logic để loại bỏ bạn bè có tên targetName
    }

    private void acceptRequest(Player player, String targetName) {
        // Thêm logic để chấp nhận lời mời kết bạn từ targetName
    }

    private void denyRequest(Player player, String targetName) {
        // Thêm logic để từ chối lời mời kết bạn từ targetName
    }
}
