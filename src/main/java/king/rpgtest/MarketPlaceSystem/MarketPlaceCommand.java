package king.rpgtest.MarketPlaceSystem;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class MarketPlaceCommand implements CommandExecutor {

    private ShopManager shopManager;

    public MarketPlaceCommand(ShopManager shopManager){
        this.shopManager = shopManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Check if the sender is a player
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command!");
            return true;
        }

        Player player = (Player) sender;

        // Check the command and arguments
        if (args.length < 1) {
            return false;
        }

        // Command: /marketplace create <shopName>
        if (args[0].equalsIgnoreCase("create")) {
            StringBuilder shopNameBuilder = new StringBuilder();
            for (int i = 1; i < args.length; i++) {
                shopNameBuilder.append(args[i]).append(" ");
            }
            String shopName = shopNameBuilder.toString().trim(); // Trim to remove trailing space

            // Thêm màu vào tên shop
            shopName = ChatColor.translateAlternateColorCodes('&', shopName);

            // Call shop creation method from ShopManager
            boolean created = shopManager.createShop(player, shopName);

            if (created) {
                player.sendMessage(ChatColor.GREEN + "Created shop '" + shopName + "' successfully!");
            } else {
                player.sendMessage(ChatColor.RED + "Failed to create shop. Shop name might already exist or invalid format.");
            }
            return true;
        }



        // Command: /marketplace delete
        if (args[0].equalsIgnoreCase("delete")) {
            if (args.length != 1) {
                player.sendMessage(ChatColor.RED + "Usage: /marketplace delete");
                return true;
            }

            shopManager.deletePlayerShop(player);
            player.sendMessage(ChatColor.GREEN + "Deleted all shops successfully!");
            return true;
        }

        // Invalid command
        return false;
    }
}
