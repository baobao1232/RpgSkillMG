package king.rpgtest.PlayerDeathSystem;

import net.md_5.bungee.api.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

public class PlayerDeathCommands implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player)) return false;

        if (args.length == 0) {
            player.sendMessage("§cSai cú pháp. Dùng: /death nhanexp");
            return true;
        }

        if (args[0].equalsIgnoreCase("nhanexp")) {
            UUID uuid = player.getUniqueId();
            if (!PlayerDeathListener.deathExpMap.containsKey(uuid)) {
                player.sendMessage(ChatColor.RED + "Bạn không có exp bị mất để chuộc lại.");
                return true;
            }

            player.openInventory(PlayerDeathGUI.DeathRecoveryGUI(uuid));
            return true;
        }

        return true;
    }

}
