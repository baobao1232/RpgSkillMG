package king.rpgtest.PartySystem;

import king.rpgtest.ChatSystem.ChatListener;
import king.rpgtest.ChatSystem.ChatManager;
import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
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
                player.sendMessage(PartyManager.prefix + "Sử dụng: §b/party help §fđể xem command của party");
                return true;
            }

            if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
                player.sendMessage(PartyManager.prefix + "§bParty Commands:");
                player.sendMessage(PartyManager.prefix + "§b/party create §f- Tạo một nhóm mới.");
                player.sendMessage(PartyManager.prefix + "§b/party disband §f- Giải tán nhóm của bạn.");
                player.sendMessage(PartyManager.prefix + "§b/party invite <player> §f- Mời người chơi khác vào nhóm.");
                player.sendMessage(PartyManager.prefix + "§b/party accept §f- Chấp nhận lời mời vào nhóm.");
                player.sendMessage(PartyManager.prefix + "§b/party kick <player> §f- Kick một thành viên khỏi nhóm.");
                player.sendMessage(PartyManager.prefix + "§b/party info §f- Hiển thị thông tin về nhóm.");
                player.sendMessage(PartyManager.prefix + "§b/party chat <nội dung> §f- Gửi tin nhắn trong nhóm.");
                player.sendMessage(PartyManager.prefix + "§b/party find §f- Hiển thị danh sách các nhóm.");
                return true;
            }

            if (args[0].equalsIgnoreCase("create")) {
                if (partyManager.isPlayerInAnyParty(player)) {
                    player.sendMessage(PartyManager.prefix + "Bạn đã ở trong một nhóm rồi!");
                    return true;
                }

                partyManager.createParty(player);
                player.sendMessage(PartyManager.prefix +"Nhóm đã được tạo!");
                return true;
            }

            if (args[0].equalsIgnoreCase("disband")) {
                if (!partyManager.isPlayerInAnyParty(player)) {
                    player.sendMessage(PartyManager.prefix + "Bạn không ở trong party nào cả!");
                    return true;
                }

                if (!partyManager.isPartyLeader(player)) {
                    player.sendMessage(PartyManager.prefix + "Chỉ leader mới có thể giải tán nhóm!");
                    return true;
                }

                partyManager.disbandParty(player);
                return true;
            }

            if (args[0].equalsIgnoreCase("kick")) {
                if (!partyManager.isPlayerInAnyParty(player)) {
                    player.sendMessage(PartyManager.prefix + "Bạn không ở trong party nào cả!");
                    return true;
                }

                if (!partyManager.isPartyLeader(player)) {
                    player.sendMessage(PartyManager.prefix + "Chỉ leader mới có thể kick thành viên khỏi nhóm!");
                    return true;
                }

                if (args.length < 2) {
                    player.sendMessage(PartyManager.prefix + "Sử dụng: §b/party kick <player>");
                    return true;
                }

                Player target = Bukkit.getPlayer(args[1]);
                if(target==null)target=king.rpgtest.NPCSystem.CompanionAI.lookup(args[1]);
                if (target == null || (!target.isOnline()&&!king.rpgtest.NPCSystem.CompanionAI.isBot(target))) {
                    player.sendMessage(PartyManager.prefix + "Người chơi " + args[1] + " không tồn tại hoặc không đang online.");
                    return true;
                }

                List<Player> partyMembers = partyManager.getPartyLeader(player);
                if (partyMembers == null || !partyMembers.contains(target)) {
                    player.sendMessage(PartyManager.prefix + "Người chơi " + args[1] + " không ở trong nhóm của bạn!");
                    return true;
                }

                // Kick player from party

                partyManager.kickPlayerFromParty(player, target);
                for (Player member : partyMembers) {
                    if (!member.equals(target)) {
                        member.sendMessage(PartyManager.prefix + "Người chơi " + target.getName() + " đã bị kick khỏi nhóm.");
                    }
                }

                return true;
            }



            if (args[0].equalsIgnoreCase("invite")) {
                if (!partyManager.isPlayerInAnyParty(player)) {
                    player.sendMessage(PartyManager.prefix + "Bạn không ở trong party nào cả!");
                    return true;
                }

                if (!partyManager.isPartyLeader(player)) {
                    player.sendMessage(PartyManager.prefix + "Chỉ leader mới có thể mời người vào nhóm!");
                    return true;
                }

                if (args.length < 2) {
                    player.sendMessage(PartyManager.prefix + "Sử dụng: §b/party invite <player>");
                    return true;
                }

                Player target = player.getServer().getPlayer(args[1]);
                if(target==null)target=king.rpgtest.NPCSystem.CompanionAI.lookup(args[1]);
                if (target == null || (!target.isOnline()&&!king.rpgtest.NPCSystem.CompanionAI.isBot(target))) {
                    player.sendMessage(PartyManager.prefix + "Người chơi " + args[1] + " không tồn tại hoặc không đang online.");
                    return true;
                }

                if (partyManager.isPlayerInAnyParty(target)) {
                    player.sendMessage(PartyManager.prefix + "Người chơi " + args[1] + " đã ở trong một nhóm rồi!");
                    return true;
                }

                if(king.rpgtest.NPCSystem.CompanionAI.isBot(target)){
                    if(!king.rpgtest.NPCSystem.CompanionAI.mayInvite(player,target)){player.sendMessage("§cBot không thuộc quyền quản lý của bạn.");return true;}
                    if(PartyManager.getPartySize(player)>=EncounterRewards.maxMembers()){player.sendMessage("§cParty đầy.");return true;}
                    partyManager.addPlayerToParty(player,target);player.sendMessage("§a"+target.getName()+" đã tự động chấp nhận lời mời.");return true;
                }
                // Mời người chơi vào nhóm
                partyManager.invitePlayer(player, target);
                player.sendMessage(PartyManager.prefix + "Bạn đã mời §e" + target.getName() + "§f vào nhóm, vui lòng đợi họ đồng ý");
                return true;
            }

            if (args[0].equalsIgnoreCase("accept")) {
                partyManager.acceptPartyInvite(player);
                return true;
            }

            if (args[0].equalsIgnoreCase("info")) {
                if (!partyManager.isPlayerInAnyParty(player)) {
                    player.sendMessage(PartyManager.prefix + "Bạn không ở trong party nào cả!");
                    return true;
                }

                UUID leaderUUID = partyManager.getLeaderUUIDByPlayer(player);
                if (leaderUUID != null) {
                    List<Player> partyMembers = partyManager.getPartyLeader(Bukkit.getPlayer(leaderUUID));
                    // Mở GUI party để hiển thị thông tin nhóm
                    PartyGui.openPartyGui(player, partyMembers);
                } else {
                    player.sendMessage(PartyManager.prefix + "Không tìm thấy thông tin về nhóm của bạn.");
                }
                return true;
            }


            if(args[0].equalsIgnoreCase("chat")){
                if (args.length < 2) {
                    player.sendMessage(PartyManager.prefix + "Sử dụng: §b/party chat <nội dung>");
                    return true;
                }

                if(!partyManager.isPlayerInAnyParty(player)){
                    player.sendMessage(PartyManager.prefix + "Bạn không ở trong party nào cả");
                    return true;
                }
                UUID leaderUUID = partyManager.getLeaderUUIDByPlayer(player);
                List<Player> partyMembers = partyManager.getPartyLeader(Bukkit.getPlayer(leaderUUID));

                if(leaderUUID == null){
                    player.sendMessage(PartyManager.prefix + "Không tìm thấy thông tin về nhóm của bạn.");
                    return true;
                }

                StringBuilder messageBuilder  = new StringBuilder();
                for(int i = 1; i < args.length; i++){
                    messageBuilder.append(args[i]).append(" ");
                }

                String message = messageBuilder.toString().trim();

                // Xử lý chèn item nếu có [i]
                BaseComponent[] finalMessage;
                if (message.contains("[i]")) {
                    BaseComponent[] itemComponent = ChatManager.getItemComponent(player);
                    if (itemComponent == null) {
                        player.sendMessage(PartyManager.prefix + "Bạn cần cầm vật phẩm để chèn [i] vào tin nhắn.");
                        return true;
                    }

                    String[] parts = message.split("\\[i\\]", 2);

                    List<BaseComponent> components = new ArrayList<>();
                    components.addAll(Arrays.asList(TextComponent.fromLegacyText(parts[0])));
                    components.addAll(Arrays.asList(itemComponent));
                    if (parts.length > 1) {
                        components.addAll(Arrays.asList(TextComponent.fromLegacyText(parts[1])));
                    }

                    finalMessage = components.toArray(new BaseComponent[0]);
                } else {
                    finalMessage = TextComponent.fromLegacyText(message);
                }

                // Gửi message
                for (Player member : partyMembers) {
                    member.spigot().sendMessage(finalMessage);
                }

                // Gửi tin nhắn Component tới party
                partyManager.sendPartyChat(player, finalMessage);
                return true;
            }


            if(args[0].equalsIgnoreCase("find")){
                PartyGui.findPartyGui(player);

                return true;
            }

            if (args[0].equalsIgnoreCase("admin")) {
                if (!player.hasPermission("party.admin")) {
                    player.sendMessage(PartyManager.prefix + "Bạn không có quyền sử dụng lệnh này!");
                    return true;
                }

                if (args.length < 3) {
                    player.sendMessage(PartyManager.prefix + "Sử dụng: §b/pt admin invite <player>");
                    return true;
                }

                if (args[1].equalsIgnoreCase("invite")) {
                    Player target = Bukkit.getPlayer(args[2]);
                    if (target == null || (!target.isOnline()&&!king.rpgtest.NPCSystem.CompanionAI.isBot(target))) {
                        player.sendMessage(PartyManager.prefix + "Người chơi " + args[2] + " không tồn tại hoặc không đang online.");
                        return true;
                    }

                    if (!partyManager.isPlayerInAnyParty(player)) {
                        player.sendMessage(PartyManager.prefix + "Bạn không ở trong party nào!");
                        return true;
                    }

                    if (!partyManager.isPartyLeader(player)) {
                        player.sendMessage(PartyManager.prefix + "Chỉ leader mới có thể thêm người vào party!");
                        return true;
                    }

                    if (partyManager.isPlayerInAnyParty(target)) {
                        player.sendMessage(PartyManager.prefix + "Người chơi " + args[2] + " đã ở trong một nhóm rồi!");
                        return true;
                    }

                    // Ép target vào party của player mà không cần accept
                    partyManager.addPlayerToParty(player, target);
                    player.sendMessage(PartyManager.prefix + "Bạn đã ép §e" + target.getName() + "§f vào party của bạn!");
                    target.sendMessage(PartyManager.prefix + "§eBạn đã bị ép vào party của " + player.getName() + "§f!");

                    return true;
                }
            }

        }
        player.sendMessage(PartyManager.prefix + "Lệnh không hợp lệ. Sử dụng §b/party help §fđể xem danh sách các lệnh.");
        return false;
    }
}
