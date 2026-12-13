package king.rpgtest.ChatSystem;

import king.kongguilds.Main;
import king.kongguilds.Manager.GuildManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.Plugin;

public class ChatListener implements Listener {

    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        if(king.rpgtest.QuestsSystem.QuestEditor.capture(event))return;
        Player player = event.getPlayer();

        Plugin plugin = Bukkit.getPluginManager().getPlugin("KongGuilds");
        if (plugin != null && plugin instanceof Main) {
            Main kongGuilds = (Main) plugin;
            GuildManager gm = kongGuilds.getGuildManager();

            if (gm != null) {
                if (gm.isInGuildChat(player.getUniqueId())) {
                    event.setCancelled(true);
                    return;
                }
            }
        }

        if (ChatManager.isMuted(player)) {
            player.sendMessage("§cBạn đã bị mute và không thể chat.");
            event.setCancelled(true);
            return;
        }

        if (PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
            player.sendMessage("§cBạn đang chết không thể chat.");
            event.setCancelled(true);
            return;
        }

        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        if (playerData == null) {
            return;
        }

        String playerName = player.isOp() ? "§9" + player.getName() : "§7" + player.getName();
        String message = event.getMessage();
        int playerLV = playerData.getLEVEL();
        String colorLevel = PlayerDataManager.ColorLevel(playerLV);
        ChatColor classChatColor = PlayerDataManager.displayClassColor(playerData.getCLASS());
        String classColorCode = classChatColor.toString();

        String formattedPrefix = "§7[" + colorLevel + "§7] [" + classColorCode +
                PlayerDataManager.displayClass(playerData.getCLASS()) + "§7] " +
                playerName + "§7: ";

        double range = 30;

        // ✅ CANCEL EVENT CHO TẤT CẢ - xử lý manual hoàn toàn
        event.setCancelled(true);

        try {
            if (message.contains("[i]")) {
                BaseComponent[] itemComponent = ChatManager.getItemComponent(player);
                if (itemComponent == null) {
                    return;
                }

                String[] parts = message.split("\\[i\\]", 2);
                TextComponent finalMessage = new TextComponent();

                // Parse gradient cho prefix
                String gradientPrefix = ChatManager.parseGradient(formattedPrefix);
                BaseComponent[] prefixComponents = TextComponent.fromLegacyText(gradientPrefix);
                for (BaseComponent component : prefixComponents) {
                    finalMessage.addExtra(component);
                }

                // Parse gradient cho các phần text
                if (parts[0] != null && !parts[0].isEmpty()) {
                    String gradientPart0 = ChatManager.parseGradient(parts[0]);
                    BaseComponent[] part0Components = TextComponent.fromLegacyText(gradientPart0);
                    for (BaseComponent component : part0Components) {
                        finalMessage.addExtra(component);
                    }
                }

                finalMessage.addExtra(itemComponent[0]);

                if (parts.length > 1 && parts[1] != null && !parts[1].isEmpty()) {
                    String gradientPart1 = ChatManager.parseGradient(parts[1]);
                    BaseComponent[] part1Components = TextComponent.fromLegacyText(gradientPart1);
                    for (BaseComponent component : part1Components) {
                        finalMessage.addExtra(component);
                    }
                }

                // ✅ Gửi manual message cho players trong range + bypassers
                for (Player recipient : Bukkit.getOnlinePlayers()) {
                    boolean canBypassDistance = recipient.isOp() ||
                            recipient.hasPermission("rpgtest.chat.bypass");

                    if (canBypassDistance || player.getLocation().distanceSquared(recipient.getLocation()) <= range * range) {
                        recipient.spigot().sendMessage(finalMessage);
                    }
                }

                // ✅ Gửi console message (đơn giản, không format)
                String consoleMessage = "[" + player.getName() + ": " + message + "]";
                Bukkit.getConsoleSender().sendMessage(consoleMessage);

            } else {
                // Parse gradient cho message thường
                String gradientMessage = ChatManager.parseGradient(formattedPrefix + message);
                BaseComponent[] finalMessage = TextComponent.fromLegacyText(gradientMessage);

                // ✅ Gửi manual message cho players trong range + bypassers
                for (Player recipient : Bukkit.getOnlinePlayers()) {
                    boolean canBypassDistance = recipient.isOp() ||
                            recipient.hasPermission("rpgtest.chat.bypass");

                    if (canBypassDistance || player.getLocation().distanceSquared(recipient.getLocation()) <= range * range) {
                        recipient.spigot().sendMessage(finalMessage);
                    }
                }

                // ✅ Gửi console message (đơn giản, không format)
                String consoleMessage = "[" + player.getName() + ": " + message + "]";
                Bukkit.getConsoleSender().sendMessage(consoleMessage);
            }

        } catch (Exception e) {
            e.printStackTrace();
            // Fallback: gửi message bình thường
            String fallbackMessage = formattedPrefix + message;
            player.sendMessage(fallbackMessage);

            // ✅ Console fallback
            //String consoleMessage = "[" + player.getName() + ": " + message + "]";
            String consoleMessage = player.getName() + ": " + message;
            Bukkit.getConsoleSender().sendMessage(consoleMessage);
        }
    }
}