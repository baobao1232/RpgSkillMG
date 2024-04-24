package king.rpgtest.PartySystem;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public class PartyCommands implements CommandExecutor {
    private PartyManager partyManager;

    public PartyCommands(PartyManager partyManager) {
        this.partyManager = partyManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Lệnh này chỉ có thể được thực thi bởi người chơi.");
            return true;
        }

        Player player = (Player) sender;

        if (cmd.getName().equalsIgnoreCase("party")) {
            if (args.length == 0) {
                player.sendMessage("Sử dụng: /party create");
                player.sendMessage("Sử dụng: /party disband");
                player.sendMessage("Sử dụng: /party invite <player>");
                player.sendMessage("Sử dụng: /party accept");
                return true;
            }

            if (args[0].equalsIgnoreCase("create")) {
                if (partyManager.isPlayerInAnyParty(player)) {
                    player.sendMessage("Bạn đã ở trong một nhóm rồi!");
                    return true;
                }

                partyManager.createParty(player);
                player.sendMessage("Nhóm đã được tạo!");
                return true;
            }

            if (args[0].equalsIgnoreCase("disband")) {
                if (!partyManager.isPlayerInAnyParty(player)) {
                    player.sendMessage("Bạn không ở trong một nhóm!");
                    return true;
                }

                if (!partyManager.isPartyLeader(player)) {
                    player.sendMessage("Chỉ leader mới có thể giải tán nhóm!");
                    return true;
                }

                partyManager.disbandParty(player);
                return true;
            }

            if (args[0].equalsIgnoreCase("kick")) {
                if (!partyManager.isPlayerInAnyParty(player)) {
                    player.sendMessage("Bạn không ở trong một nhóm!");
                    return true;
                }

                if (!partyManager.isPartyLeader(player)) {
                    player.sendMessage("Chỉ leader mới có thể kick thành viên khỏi nhóm!");
                    return true;
                }

                if (args.length < 2) {
                    player.sendMessage("Sử dụng: /party kick <player>");
                    return true;
                }

                Player target = Bukkit.getPlayer(args[1]);
                if (target == null || !target.isOnline()) {
                    player.sendMessage("Người chơi " + args[1] + " không tồn tại hoặc không đang online.");
                    return true;
                }

                List<Player> partyMembers = partyManager.getPartyLeader(player);
                if (partyMembers == null || !partyMembers.contains(target)) {
                    player.sendMessage("Người chơi " + args[1] + " không ở trong nhóm của bạn!");
                    return true;
                }

                // Kick player from party

                partyManager.kickPlayerFromParty(player, target);
                return true;
            }



            if (args[0].equalsIgnoreCase("invite")) {
                if (!partyManager.isPlayerInAnyParty(player)) {
                    player.sendMessage("Bạn không ở trong một nhóm!");
                    return true;
                }

                if (!partyManager.isPartyLeader(player)) {
                    player.sendMessage("Chỉ leader mới có thể mời người vào nhóm!");
                    return true;
                }

                if (args.length < 2) {
                    player.sendMessage("Sử dụng: /party invite <player>");
                    return true;
                }

                Player target = player.getServer().getPlayer(args[1]);
                if (target == null || !target.isOnline()) {
                    player.sendMessage("Người chơi " + args[1] + " không tồn tại hoặc không đang online.");
                    return true;
                }

                if (partyManager.isPlayerInAnyParty(target)) {
                    player.sendMessage("Người chơi " + args[1] + " đã ở trong một nhóm rồi!");
                    return true;
                }

                // Mời người chơi vào nhóm
                partyManager.invitePlayer(player, target);
                player.sendMessage("Bạn đã mời " + target + " vào nhóm, vui lòng đợi họ đồng ý");
                return true;
            }

            if (args[0].equalsIgnoreCase("accept")) {
                partyManager.acceptPartyInvite(player);
                return true;
            }

            if (args[0].equalsIgnoreCase("info")) {
                if (!partyManager.isPlayerInAnyParty(player)) {
                    player.sendMessage("Bạn không ở trong một nhóm!");
                    return true;
                }

                UUID leaderUUID = partyManager.getLeaderUUIDByPlayer(player);
                if (leaderUUID != null) {
                    List<Player> partyMembers = partyManager.getPartyLeader(Bukkit.getPlayer(leaderUUID));
                    // Mở GUI party để hiển thị thông tin nhóm
                    PartyGui.openPartyGui(player, partyMembers);
                } else {
                    player.sendMessage("Không tìm thấy thông tin về nhóm của bạn.");
                }
                return true;
            }


            if(args[0].equalsIgnoreCase("chat")){
                if (args.length < 2) {
                    player.sendMessage("Sử dụng: /party chat <nội dung>");
                    return true;
                }

                if(!partyManager.isPlayerInAnyParty(player)){
                    player.sendMessage("Bạn không ở trong party");
                    return true;
                }

                if(sender instanceof Player){
                    StringBuilder messageBuilder  = new StringBuilder();
                    for(int i = 1; i < args.length; i++){
                        messageBuilder .append(args[i]).append(" ");
                    }

                    String message = messageBuilder.toString().trim();
                    partyManager.sendPartyChat(player, message);
                    return  true;
                }else{
                    sender.sendMessage("Bạn không thể sử dụng command ở đây");
                    return true;
                }
            }

        }

        return false;
    }
}
