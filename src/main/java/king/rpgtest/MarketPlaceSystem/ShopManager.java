package king.rpgtest.MarketPlaceSystem;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ShopManager {
    private JavaPlugin plugin;
    private FileConfiguration shopsConfig;
    private File shopsFile;

    public ShopManager(JavaPlugin plugin) {
        this.plugin = plugin;

        // Tạo thư mục marketplace nếu chưa tồn tại
        File marketplaceDir = new File(plugin.getDataFolder(), "marketplace");
        if (!marketplaceDir.exists()) {
            marketplaceDir.mkdirs();
        }

        // Đặt đường dẫn đến file shops.yml trong thư mục marketplace
        this.shopsFile = new File(marketplaceDir, "shops.yml");
        this.shopsConfig = YamlConfiguration.loadConfiguration(shopsFile);
    }


    public void createShop(Player player, Location location, ArmorStand armorStand) {
        String shopKey = getLocationKey(location);

        if (shopsConfig.contains("shops." + shopKey)) {
            player.sendMessage(ChatColor.RED + "There is already a shop at this location!");
            return;
        }

        shopsConfig.set("shops." + shopKey + ".owner", player.getUniqueId().toString());
        saveShops();
    }

    public void removeShop(Location location) {
        String shopKey = getLocationKey(location);

        if (!shopsConfig.contains("shops." + shopKey)) {
            return;
        }

        // Xóa ArmorStand nếu có
        Shop shop = getShop(location);
        if (shop != null && shop.getArmorStand() != null) {
            shop.getArmorStand().remove();
        }

        shopsConfig.set("shops." + shopKey, null);
        saveShops();
    }

    public boolean isShopOwner(Player player, Location location) {
        Shop shop = getShop(location);
        if (shop != null && shop.getOwner().equals(player.getUniqueId())) {
            return true;
        }
        return false;
    }


    public void updatePrice(Player player, ItemStack itemStack, boolean shiftClick, boolean rightClick) {
        // Lấy shop tại vị trí người chơi
        Shop shop = getShop(player.getLocation());

        if (shop == null) {
            player.sendMessage(ChatColor.RED + "You are not in a shop!");
            return;
        }

        double currentPrice = shop.getPrice();
        double newPrice = currentPrice;

        if (shiftClick) {
            newPrice += 10.0;
        } else if (rightClick) {
            newPrice += 0.5;
        } else {
            newPrice += 1.0;
        }

        shop.setPrice(newPrice);
        updateItemPriceInGUI(player, itemStack, newPrice);
        saveShops();
    }

    public void removeItem(Player player, ItemStack itemStack) {
        // Lấy shop tại vị trí người chơi
        Shop shop = getShop(player.getLocation());

        if (shop == null) {
            player.sendMessage(ChatColor.RED + "You are not in a shop!");
            return;
        }

        shop.removeItem(itemStack);
        saveShops();
    }

    public void saveShopItems(Player player, Inventory inventory) {
        // Lấy shop tại vị trí người chơi
        Shop shop = getShop(player.getLocation());

        if (shop == null) {
            return;
        }

        List<ItemStack> items = new ArrayList<>();
        for (ItemStack item : inventory.getContents()) {
            if (item != null && item.getType() != Material.AIR) {
                items.add(item);
            }
        }

        shop.setItems(items);
        saveShops();
    }

    public void loadShops() {
        if (!shopsFile.exists()) {
            plugin.saveResource("shops.yml", false);
        }
        try {
            shopsConfig.load(shopsFile);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void saveShops() {
        try {
            shopsConfig.save(shopsFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void updateItemPriceInGUI(Player player, ItemStack itemStack, double newPrice) {
        ItemMeta meta = itemStack.getItemMeta();
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Price: $" + newPrice);
        meta.setLore(lore);
        itemStack.setItemMeta(meta);
        player.sendMessage(ChatColor.GREEN + "Price updated to $" + newPrice);
    }

    private String getLocationKey(Location location) {
        return String.format("world_%d_%d_%d",
                location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }

    public Shop getShop(Location location) {
        String shopKey = getLocationKey(location);
        if (shopsConfig.contains("shops." + shopKey)) {
            ConfigurationSection shopSection = shopsConfig.getConfigurationSection("shops." + shopKey);
            if (shopSection != null) {
                return new Shop(location, shopSection);
            }
        }
        return null;
    }
}
