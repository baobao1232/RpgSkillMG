package king.rpgtest.ChatSystem;

//import king.kongguilds.GuildManager;
//import king.kongguilds.Main;
import king.kongguilds.Main;
import king.kongguilds.Manager.GuildManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public class ChatListener implements Listener {

    @EventHandler
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        
        Plugin plugin = Bukkit.getPluginManager().getPlugin("KongGuilds");

        if (plugin != null && plugin instanceof Main){
            Main kongGuilds = (Main) plugin;
            GuildManager gm = kongGuilds.getGuildManager();

            if (gm != null){
                if (gm.isInGuildChat(player.getUniqueId())) {
                    event.setCancelled(true);
                    return;
                }
            }else{
                Bukkit.getLogger().warning("GuildManager is null!");
            }
        }else{
            Bukkit.getLogger().warning("KongGuilds plugin not found or invalid!");
        }

//        Plugin plugin = Bukkit.getPluginManager().getPlugin("KongGuilds");
//        if (plugin == null || !(plugin instanceof Main)) {
//            player.sendMessage("§cKhông thể truy cập plugin KongGuilds.");
//            return;
//        }
//        Main kongMain = (Main) plugin;
//        GuildManager guildManager = kongMain.getGuildManager();
//
//        if (guildManager.isInGuildChat(player.getUniqueId())) {
//            // Đang trong chế độ chat Guild, đừng xử lý chat global
//            return;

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
        TextColor classColor = TextColor.fromHexString(classColorHex);

        Component formattedPrefix = Component.text()
                .append(Component.text("[").color(NamedTextColor.GRAY))
                .append(Component.text(colorLevel).color(NamedTextColor.WHITE))
                .append(Component.text("] [").color(NamedTextColor.GRAY))
                .append(Component.text(PlayerDataManager.displayClass(playerData.getCLASS())).color(classColor))
                .append(Component.text("] ").color(NamedTextColor.GRAY))
                .append(Component.text(playerName).color(NamedTextColor.GRAY))
                .append(Component.text(": "))
                .build();

        double range = 30;
        Component finalMessage;

        if (message.contains("[i]")) {
            Component itemComponent = getItemComponent(player);
            if (itemComponent == null) return;

            String[] parts = message.split("\\[i\\]", 2);
            finalMessage = Component.text()
                    .append(formattedPrefix)
                    .append(Component.text(parts[0]))
                    .append(itemComponent)
                    .append(parts.length > 1 ? Component.text(parts[1]) : Component.empty())
                    .build();
        } else {
            finalMessage = Component.text()
                    .append(formattedPrefix)
                    .append(Component.text(message))
                    .build();
        }

        for (Player recipient : Bukkit.getOnlinePlayers()) {
            if (player.isOp() || player.getLocation().distanceSquared(recipient.getLocation()) <= range * range) {
                recipient.sendMessage(finalMessage);
            }
        }
        Bukkit.getLogger().info(player.getName() + ": " + event.getMessage());

        event.setCancelled(true);
    }

    public static Component getItemComponent(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType().isAir()) {
            player.sendMessage("§cBạn không có item trong tay!");
            return null;
        }

        ItemMeta meta = item.getItemMeta();
        String rawName = PlainTextComponentSerializer.plainText().serialize(
                meta != null && meta.hasDisplayName()
                        ? meta.displayName()
                        : Component.translatable(item.getType().translationKey())
        );

        String filtered = rawName.replaceAll("[^a-zA-Z0-9+\\s]", "");
        Component itemName = Component.text(filtered);

        return Component.text()
                .append(Component.text("[").color(NamedTextColor.YELLOW))
                .append(itemName.color(NamedTextColor.GOLD))
                .append(Component.text("]").color(NamedTextColor.YELLOW))
                .hoverEvent(item.asHoverEvent())
                .build();
    }
}
