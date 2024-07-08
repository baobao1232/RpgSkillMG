package king.rpgtest.MarketPlaceSystem;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class MarketPlaceCommand implements CommandExecutor {

    private ShopManager shopManager;

    public MarketPlaceCommand(ShopManager shopManager){
        this.shopManager = shopManager;
    }
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command!");
            return true;
        }

        Player player = (Player) sender;

        if (args.length >= 2 && args[0].equalsIgnoreCase("create")) {
            Location location = player.getLocation();
            if (shopManager.getShop(location) != null) {
                player.sendMessage(ChatColor.RED + "There is already a shop at this location!");
                return true;
            }

            // Gia nhập tất cả các đối số ngoại trừ từ chỉ thị
            StringBuilder shopNameBuilder = new StringBuilder();
            for (int i = 1; i < args.length; i++) {
                shopNameBuilder.append(args[i]).append(" ");
            }
            String shopName = shopNameBuilder.toString().trim();

            // Tạo ArmorStand và đặt item lên đầu nó
            ArmorStand armorStand = (ArmorStand) location.getWorld().spawnEntity(location.add(0, 0, 0), EntityType.ARMOR_STAND);
            armorStand.setHelmet(new ItemStack(Material.CHEST));
            armorStand.setCustomName(ChatColor.GREEN + shopName);
            armorStand.setCustomNameVisible(true);
            armorStand.setGravity(false);
            //armorStand.setVisible(false);


            shopManager.createShop(player, location, armorStand);
            player.sendMessage(ChatColor.GREEN + "Shop created at your location!");
            return true;
        } else if (args.length == 1 && args[0].equalsIgnoreCase("remove")) {
            Location location = player.getLocation();
            Shop shop = shopManager.getShop(location);
            if (shop == null) {
                player.sendMessage(ChatColor.RED + "There is no shop at your location!");
                return true;
            }

            // Kiểm tra xem shop có chứa item hay không
            if (!shop.getItems().isEmpty()) {
                player.sendMessage(ChatColor.RED + "Remove all items from the shop before removing it!");
                return true;
            }

            // Xóa ArmorStand nếu có
            if (shop.getArmorStand() != null) {
                shop.getArmorStand().remove();
            }

            shopManager.removeShop(location);
            player.sendMessage(ChatColor.GREEN + "Shop removed!");
            return true;
        }

        return false;
    }

}
