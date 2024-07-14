package king.rpgtest.MarketPlaceSystem;

import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class Shop {
    private Location location;
    private String owner;
    private double price;
    private List<ItemStack> items;
    private ArmorStand armorStand;

    public Shop(Location location, String owner, double price, List<ItemStack> items, ArmorStand armorStand) {
        this.location = location;
        this.owner = owner;
        this.price = price;
        this.items = items;
        this.armorStand = armorStand;
    }

    public Shop(Location location, ConfigurationSection config) {
        this.location = location;
        this.owner = config.getString("owner");
        this.price = config.getDouble("price", 0.0);

        this.items = new ArrayList<>();
        ConfigurationSection itemsSection = config.getConfigurationSection("items");
        if (itemsSection != null) {
            for (String key : itemsSection.getKeys(false)) {
                ItemStack item = itemsSection.getItemStack(key);
                if (item != null) {
                    items.add(item);
                }
            }
        }
    }

    // Constructor mới nhận Location và ConfigurationSection
    public Shop(Location location, ConfigurationSection config, ArmorStand armorStand) {
        this.location = location;
        this.owner = config.getString("owner");
        this.price = config.getDouble("price", 0.0);

        this.items = new ArrayList<>();
        ConfigurationSection itemsSection = config.getConfigurationSection("items");
        if (itemsSection != null) {
            for (String key : itemsSection.getKeys(false)) {
                ItemStack item = itemsSection.getItemStack(key);
                if (item != null) {
                    items.add(item);
                }
            }
        }

        this.armorStand = armorStand;
    }

    public Location getLocation() {
        return location;
    }

    public String getOwner() {
        return owner;
    }

    public double getPrice() {
        return price;
    }

    public List<ItemStack> getItems() {
        return items;
    }

    public ArmorStand getArmorStand() {
        return armorStand;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setItems(List<ItemStack> items) {
        this.items = items;
    }

    public void removeItem(ItemStack item) {
        items.remove(item);
    }
}
