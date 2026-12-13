package king.rpgtest.MarketPlaceSystem;

import king.rpgtest.MarketPlaceSystem.MarketSkinSystem.MarketSkinGui;
import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;

public class MarketPlaceCommand implements CommandExecutor {

    private ShopManager shopManager;
    private MarketSkinGui MarketSkingui;
    public MarketPlaceCommand(ShopManager shopManager, MarketSkinGui marketSkingui) {
        this.shopManager = shopManager;
        this.MarketSkingui = marketSkingui;
    }


    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Check if the sender is a player
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command!");
            return true;
        }

        Player player = (Player) sender;
        if (king.rpgtest.CombatSystem.CombatTag.deny(player,"trade")) return true;

        if (args.length < 1) {
            player.sendMessage(ChatColor.YELLOW + "===== Marketplace Commands =====");
            player.sendMessage(ChatColor.GREEN + "/mk create <tên_shop> " + ChatColor.WHITE + "- Tạo shop mới");
            player.sendMessage(ChatColor.GREEN + "/mk delete " + ChatColor.WHITE + "- Xóa shop của bạn");
            player.sendMessage(ChatColor.GREEN + "/mk add <giá> " + ChatColor.WHITE + "- Thêm item vào shop");
            player.sendMessage(ChatColor.GREEN + "/mk admingui " + ChatColor.WHITE + "- Mở giao diện quản lý shop");
            return true;
        }

        // Command: /marketplace create <shopName>
        if (args[0].equalsIgnoreCase("create")) {
            StringBuilder shopNameBuilder = new StringBuilder();
            for (int i = 1; i < args.length; i++) {
                shopNameBuilder.append(args[i]).append(" ");
            }
            String shopName = shopNameBuilder.toString().trim(); // Trim to remove trailing space
            if (shopName.isEmpty()) {
                player.sendMessage("Vui lòng đặt tên cho shop của bạn");
                return true;
            }
            // Thêm màu vào tên shop
            shopName = ChatColor.translateAlternateColorCodes('&', shopName);

            // Call shop creation method from ShopManager
            boolean created = shopManager.createShop(player, shopName);

            if (created) {
                player.sendMessage(ChatColor.GREEN + "Tạo shop thành công: '" + shopName);
            } else {
                player.sendMessage(ChatColor.RED + "Khởi tạo shop thất bại, vui lòng kiểm tra lại.");
            }
            return true;
        }


        if (args[0].equalsIgnoreCase("admingui")){
            ShopGui.openAdminGui(player);

            return true;
        }

        if (args[0].equalsIgnoreCase("skin")) {
            MarketSkingui.openMarketSkinGui(player);
            return true;
        }


        // Command: /marketplace delete
        if (args[0].equalsIgnoreCase("delete")) {
            if (args.length != 1) {
                player.sendMessage(ChatColor.RED + "Usage: /marketplace delete");
                return true;
            }

            UUID playerUUID = player.getUniqueId();
            File playerFile = new File(shopManager.getMarketPlaceDir(), playerUUID.toString() + ".yml");
            YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);

            String pathToShop = "shops.location";

            if (!config.contains(pathToShop)) {
                player.sendMessage(ChatColor.RED + "Không tìm thấy vị trí shop.");
                return true;
            }

            String worldName = config.getString(pathToShop + ".world");
            double shopX = config.getDouble(pathToShop + ".x");
            double shopY = config.getDouble(pathToShop + ".y");
            double shopZ = config.getDouble(pathToShop + ".z");

            World world = Bukkit.getWorld(worldName);
            if (world == null) {
                player.sendMessage(ChatColor.RED + "Không tìm thấy thế giới của shop.");
                return true;
            }

            Location shopLocation = new Location(world, shopX, shopY, shopZ);
            if (player.getLocation().distance(shopLocation) > 5) {
                player.sendMessage(ChatColor.RED + "Bạn đang ở quá xa shop để xóa.");
                return true;
            }

            String pathToItems = "shops.items";

            if (config.contains(pathToItems)) {
                for (String key : config.getConfigurationSection(pathToItems).getKeys(false)) {
                    ItemStack item = config.getItemStack(pathToItems + "." + key + ".item");
                    if (item != null && item.getType() != Material.AIR) {
                        player.sendMessage(ChatColor.RED + "Shop của bạn vẫn còn items, không thể xóa.");
                        return true;
                    }
                }
            }

            double bank = config.getDouble("shops.bank", 00);
            if (bank > 0){
                player.sendMessage("Shop vẫn còn tiền trong bank, vui lòng rút ra hết mới xoá được");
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

            UUID playerUUID = player.getUniqueId();
            File playerFile = new File(shopManager.getMarketPlaceDir(), playerUUID.toString() + ".yml");
            YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);

            String pathToShop = "shops.location";

            if (!config.contains(pathToShop)) {
                player.sendMessage(ChatColor.RED + "Không tìm thấy vị trí shop.");
                return true;
            }

            String worldName = config.getString(pathToShop + ".world");
            double shopX = config.getDouble(pathToShop + ".x");
            double shopY = config.getDouble(pathToShop + ".y");
            double shopZ = config.getDouble(pathToShop + ".z");

            World world = Bukkit.getWorld(worldName);
            if (world == null) {
                player.sendMessage(ChatColor.RED + "Không tìm thấy thế giới của shop.");
                return true;
            }

            Location shopLocation = new Location(world, shopX, shopY, shopZ);
            if (player.getLocation().distance(shopLocation) > 5) {
                player.sendMessage(ChatColor.RED + "Bạn đang ở quá xa shop để thêm item.");
                return true;
            }

            ItemStack itemInHand = player.getInventory().getItemInMainHand();
            ItemMeta meta = itemInHand.getItemMeta();
            String itemName = meta.getDisplayName();

            if (itemName == null) {
                player.sendMessage("Bạn đã cầm item gì trên tay chưa?");
                return true;
            }

            if (itemInHand == null || itemInHand.getType() == Material.AIR) {
                player.sendMessage(ChatColor.RED + "Bạn phải cầm một item trên tay.");
                return true;
            }

            if (meta.hasLore()){
                List<String> lore = meta.getLore();
                if (lore != null && lore.contains("Không thể giao dịch")){
                    player.sendMessage("Item này không thể bày bán trên shop được");
                    return true;
                }
            }

            String namewithoutColor = shopManager.getDisplayNameWithoutColor(itemInHand);
            String pathToItems = "shops.items";

            boolean added = false;
            for (int slot = 27; slot <= 35; slot++) {
                if (!config.contains(pathToItems + "." + slot)) {
                    // Lưu item stack và giá tiền vào slot
                    config.set(pathToItems + "." + slot + ".display" , namewithoutColor);
                    config.set(pathToItems + "." + slot + ".item", itemInHand);
                    config.set(pathToItems + "." + slot + ".price", giaTien);
                    added = true;
                    break;
                }
            }
            if (!added) {
                for (int slot = 36; slot <= 44; slot++) {
                    if (!config.contains(pathToItems + "." + slot)) {
                        // Lưu item stack và giá tiền vào slot
                        config.set(pathToItems + "." + slot + ".display" , namewithoutColor);
                        config.set(pathToItems + "." + slot + ".item", itemInHand);
                        config.set(pathToItems + "." + slot + ".price", giaTien);
                        added = true;
                        break;
                    }
                }
            }

            if (!added) {
                for (int slot = 45; slot <= 53; slot++) {
                    if (!config.contains(pathToItems + "." + slot)) {
                        // Lưu item stack và giá tiền vào slot
                        config.set(pathToItems + "." + slot + ".display" , namewithoutColor);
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
