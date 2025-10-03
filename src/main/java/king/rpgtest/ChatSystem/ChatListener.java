package king.rpgtest.ChatSystem;

import king.kongguilds.Main;
import king.kongguilds.Manager.GuildManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.hover.content.Item;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import static net.md_5.bungee.api.ChatColor.*;

public class ChatListener implements Listener {

    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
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
            } else {
                Bukkit.getLogger().warning("GuildManager is null!");
            }
        } else {
            Bukkit.getLogger().warning("KongGuilds plugin not found or invalid!");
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
        if (playerData == null) return;

        String playerName = player.isOp() ? "§9" + player.getName() : "§7" + player.getName();
        String message = event.getMessage();
        int playerLV = playerData.getLEVEL();
        String colorLevel = PlayerDataManager.ColorLevel(playerLV);
        ChatColor classChatColor = PlayerDataManager.displayClassColor(playerData.getCLASS());
        String classColorHex = classChatColor.getName().startsWith("#") ? classChatColor.getName() : "#ffffff";

        // Tạo formattedPrefix dạng String thay vì Component
        String classColorCode = ChatManager.getColorCode(classChatColor);
        String formattedPrefix = "§7[" + colorLevel + "§7] [" + classColorCode +
                PlayerDataManager.displayClass(playerData.getCLASS()) + "§7] " +
                playerName + "§7: ";

        double range = 30;

        if (message.contains("[i]")) {
            BaseComponent[] itemComponent = ChatManager.getItemComponent(player);
            if (itemComponent == null) return;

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

            for (Player recipient : Bukkit.getOnlinePlayers()) {
                if (player.isOp() || player.getLocation().distanceSquared(recipient.getLocation()) <= range * range) {
                    recipient.spigot().sendMessage(finalMessage);
                }
            }
        } else {
            BaseComponent[] finalMessage = TextComponent.fromLegacyText(formattedPrefix + message);

            for (Player recipient : Bukkit.getOnlinePlayers()) {
                if (player.isOp() || player.getLocation().distanceSquared(recipient.getLocation()) <= range * range) {
                    recipient.spigot().sendMessage(finalMessage);
                }
            }
        }

        Bukkit.getLogger().info(player.getName() + ": " + event.getMessage());
        event.setCancelled(true);
    }


}