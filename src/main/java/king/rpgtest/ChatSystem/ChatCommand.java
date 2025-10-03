package king.rpgtest.ChatSystem;

import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerDataManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ChatCommand implements CommandExecutor {
    private final Map<UUID, Long> lastChatTimeMap = new HashMap<>();

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cChỉ người chơi mới có thể sử dụng lệnh này!");
            return true;
        }

        Player player = (Player) sender;

        if (args.length < 1) {
            player.sendMessage("§cVui lòng nhập một lệnh. Sử dụng /chat help để xem danh sách.");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "help":
                player.sendMessage("§6==== [ Chat Commands ] ====");
                player.sendMessage("§e/chat mute <player> <time(s) | perm> §7- Mute người chơi.");
                player.sendMessage("§e/chat unmute <player> §7- Bỏ mute.");
                player.sendMessage("§e/chat mutelist §7- Xem danh sách người bị mute.");
                player.sendMessage("§e/chat tg <message> §7- Gửi tin nhắn tổng.");
                break;

            case "mutelist":
                player.sendMessage("§6==== [ Danh sách người chơi bị mute ] ====");
                for (Map.Entry<UUID, Long> entry : ChatManager.getMutedPlayers().entrySet()) {
                    Player mutedPlayer = Bukkit.getPlayer(entry.getKey());
                    String name = (mutedPlayer != null) ? mutedPlayer.getName() : "Unknown";
                    String timeLeft = (entry.getValue() == -1) ? "Vĩnh viễn" : ((entry.getValue() - System.currentTimeMillis()) / 1000) + " giây";
                    player.sendMessage("§e" + name + " §7- " + timeLeft);
                }
                break;

            case "mute":
                if (!player.isOp()) {
                    player.sendMessage("§cBạn không có quyền sử dụng lệnh này!");
                    return true;
                }
                if (args.length < 3) {
                    player.sendMessage("§cCách dùng: /chat mute <player> <time(s) | perm>");
                    return true;
                }

                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) {
                    player.sendMessage("§cNgười chơi không tồn tại hoặc không online!");
                    return true;
                }

                if (args[2].equalsIgnoreCase("perm")) {
                    ChatManager.mutePlayer(target, -1, player.getName());
                    player.sendMessage("§aĐã mute vĩnh viễn " + target.getName());
                } else {
                    try {
                        long time = Long.parseLong(args[2]);
                        ChatManager.mutePlayer(target, time, player.getName());
                        player.sendMessage("§aĐã mute " + target.getName() + " trong " + time + " giây.");
                    } catch (NumberFormatException e) {
                        player.sendMessage("§cThời gian không hợp lệ!");
                    }
                }
                break;

            case "unmute":
                if (!player.isOp()) {
                    player.sendMessage("§cBạn không có quyền sử dụng lệnh này!");
                    return true;
                }
                if (args.length < 2) {
                    player.sendMessage("§cCách dùng: /chat unmute <player>");
                    return true;
                }

                Player unmuteTarget = Bukkit.getPlayer(args[1]);
                if (unmuteTarget == null) {
                    player.sendMessage("§cNgười chơi không tồn tại hoặc không online!");
                    return true;
                }

                ChatManager.unmutePlayer(unmuteTarget);
                player.sendMessage("§aĐã bỏ mute " + unmuteTarget.getName());
                break;

            case "tg":
                if (args.length < 2) {
                    player.sendMessage(PlayerDataManager.rpgprefix + "Vui lòng nhập nội dung tin nhắn.");
                    return true;
                }

                boolean isOp = player.isOp();

                if (!isOp) {
                    long currentTime = System.currentTimeMillis();
                    long lastChatTime = lastChatTimeMap.getOrDefault(player.getUniqueId(), 0L);
                    long timePassed = currentTime - lastChatTime;
                    if (timePassed < 60000) {
                        long remainingTime = (60000 - timePassed) / 1000;
                        player.sendMessage(PlayerDataManager.rpgprefix + "Bạn chỉ có thể sử dụng lệnh chat tổng mỗi 60 giây. Vui lòng đợi " + remainingTime + " giây nữa.");
                        return true;
                    }
                    lastChatTimeMap.put(player.getUniqueId(), currentTime);
                }

                CharacterData playerData = PlayerDataManager.getCharacterData(player);
                String playerClass = PlayerDataManager.displayClass(playerData.getCLASS());
                int playerLV = playerData.getLEVEL();
                String colorLevel = PlayerDataManager.ColorLevel(playerLV);
                ChatColor classChatColor = PlayerDataManager.displayClassColor(playerData.getCLASS());

                StringBuilder messageBuilder = new StringBuilder();
                for (int i = 1; i < args.length; i++) {
                    messageBuilder.append(args[i]).append(" ");
                }
                String message = messageBuilder.toString().trim();

                // Tạo prefix dạng String thay vì Component
                String classColorCode = ChatManager.getColorCode(classChatColor);
                String playerName = player.isOp() ? "§9" + player.getName() : "§7" + player.getName();
                String formattedPrefix = "§d[A§5L§5L§d] §7[" + colorLevel + "§7] [" + classColorCode +
                        playerClass + "§7] " + playerName + "§7: ";

                if (message.contains("[i]")) {
                    BaseComponent[] itemComponent = ChatManager.getItemComponent(player);
                    if (itemComponent == null) return true;

                    String[] parts = message.split("\\[i\\]", 2);

                    TextComponent finalMessage = new TextComponent();

                    // Sửa dòng này - chuyển từ mảng thành từng component
                    BaseComponent[] prefixComponents = TextComponent.fromLegacyText(formattedPrefix);
                    for (BaseComponent component : prefixComponents) {
                        finalMessage.addExtra(component);
                    }

                    finalMessage.addExtra(new TextComponent(parts[0]));
                    finalMessage.addExtra(itemComponent[0]); // Vì itemComponent chỉ có 1 phần tử
                    if (parts.length > 1) {
                        finalMessage.addExtra(new TextComponent(parts[1]));
                    }

                    for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                        onlinePlayer.spigot().sendMessage(finalMessage);
                    }
                } else {
                    BaseComponent[] finalMessage = TextComponent.fromLegacyText(formattedPrefix + message);
                    for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                        onlinePlayer.spigot().sendMessage(finalMessage);
                    }
                }

                return true;

            default:
                player.sendMessage("§cLệnh không hợp lệ! Dùng /chat help để xem danh sách lệnh.");
                break;
        }

        return true;
    }
}
