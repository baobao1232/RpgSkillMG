package king.rpgtest.MarketPlaceSystem;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.UUID;
import java.util.logging.Level;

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


        if (args[0].equalsIgnoreCase("test")){
            ShopGui.guiTest(player);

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


        if (args[0].equalsIgnoreCase("add")) {
            if (args.length != 2) {
                player.sendMessage(ChatColor.RED + "Usage: /mk add <gia tien>");
                return true;
            }

            double giaTien;
            try {
                giaTien = Double.parseDouble(args[1]);
            } catch (NumberFormatException e) {
                player.sendMessage(ChatColor.RED + "Giá tiền phải là một số.");
                return true;
            }

            ItemStack itemInHand = player.getInventory().getItemInMainHand();

            if (itemInHand == null || itemInHand.getType() == Material.AIR) {
                player.sendMessage(ChatColor.RED + "Bạn phải cầm một item trên tay.");
                return true;
            }

            UUID playerUUID = player.getUniqueId();
            File playerFile = new File(shopManager.getMarketPlaceDir(), playerUUID.toString() + ".yml");
            YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);

            String pathToItems = "shops.items";

            boolean added = false;
            for (int slot = 10; slot <= 15; slot++) {
                if (!config.contains(pathToItems + "." + slot)) {
                    // Lưu item stack và giá tiền vào slot
                    config.set(pathToItems + "." + slot + ".item", itemInHand);
                    config.set(pathToItems + "." + slot + ".price", giaTien);
                    added = true;
                    break;
                }
            }
            if (!added) {
                for (int slot = 19; slot <= 24; slot++) {
                    if (!config.contains(pathToItems + "." + slot)) {
                        // Lưu item stack và giá tiền vào slot
                        config.set(pathToItems + "." + slot + ".item", itemInHand);
                        config.set(pathToItems + "." + slot + ".price", giaTien);
                        added = true;
                        break;
                    }
                }
            }

            if (added) {
                try {
                    config.save(playerFile);
                    player.sendMessage(ChatColor.GREEN + "Item đã được thêm vào shop với giá: " + giaTien);
                    player.getInventory().setItemInMainHand(null); // Xóa item trên tay
                } catch (IOException e) {
                    player.sendMessage(ChatColor.RED + "Không thể lưu shop.");
                    Bukkit.getLogger().log(Level.SEVERE, "Không thể lưu shop cho người chơi: " + player.getName(), e);
                }
            } else {
                player.sendMessage(ChatColor.RED + "Shop đã đầy, không thể thêm item.");
            }

            return true;
        }

        return false;
    }

}
