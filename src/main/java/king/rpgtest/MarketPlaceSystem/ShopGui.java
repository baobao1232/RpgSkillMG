package king.rpgtest.MarketPlaceSystem;

import net.md_5.bungee.chat.ComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataAdapterContext;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.yaml.snakeyaml.Yaml;

import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.List;

public class ShopGui {
    public static void guiTest(Player player){
        Inventory gui = Bukkit.createInventory(player, 54, "tét");
        player.openInventory(gui);
    }

    public static void openPlayerShop(Player player, File marketplaceDir, UUID ownerUUID) {
        File ownerFile = new File(marketplaceDir, ownerUUID.toString() + ".yml");
        YamlConfiguration config = YamlConfiguration.loadConfiguration(ownerFile);

        if(config.contains("shops.items")){
            String ownerName = config.getString("shops.owmer_name");
            Inventory gui = Bukkit.createInventory(player, 54, "Shop của " + ownerName);

            for(String slotString : config.getConfigurationSection("shops.items").getKeys(false)){
                int slot = Integer.parseInt(slotString);
                ItemStack item = config.getItemStack("shops.items." + slot + ".item");
                double price = config.getDouble("shops.items." + slot + ".price", 0.0);

                if (item != null){
                    ItemStack displayItem = item.clone();
                    ItemMeta meta = displayItem.getItemMeta();
                    List<String> lore = meta.getLore();
                    if (lore == null){
                        lore = new ArrayList<>();
                    }

                    lore.add(" ");
                    lore.add(ChatColor.GRAY + "Price: " + price); // Thêm giá tiền vào lore
                    lore.add(ChatColor.RED + "Right click để mua item");
                    meta.setLore(lore);
                    displayItem.setItemMeta(meta);

                    gui.setItem(slot, displayItem);

                    // item khac

                    addStats(gui, 17, Material.SKELETON_SKULL, ChatColor.GREEN + "Chủ shop: " + ownerName, Arrays.asList(
                            ChatColor.GRAY + ownerUUID.toString()
                    ));

                    player.openInventory(gui);
                } else {
                    player.sendMessage(ChatColor.RED + "Item in slot " + slot + " is null.");
                }
            }
        } else {
            player.sendMessage(ChatColor.RED + "No items found in your shop.");
        }


    }

    public static void openShopGui(Player player, File marketplaceDir) {
        Inventory gui = Bukkit.createInventory(player, 54, player.getName() + "'s Shop Editor");

        // Load item data from YAML file
        File playerFile = new File(marketplaceDir, player.getUniqueId().toString() + ".yml");
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);

        // Assuming items are stored under "shops.items" section in YAML
        if (config.contains("shops.items")) {
            for (String slotString : config.getConfigurationSection("shops.items").getKeys(false)) {
                int slot = Integer.parseInt(slotString);
                ItemStack item = config.getItemStack("shops.items." + slot + ".item");
                double price = config.getDouble("shops.items." + slot + ".price", 0.0); // Lấy giá tiền từ config

                if (item != null) {
                    // Tạo bản sao của item để thêm giá tiền vào lore của nó
                    ItemStack displayItem = item.clone();
                    ItemMeta meta = displayItem.getItemMeta();
                    List<String> lore = meta.getLore();
                    if (lore == null) {
                        lore = new ArrayList<>();
                    }
                    lore.add(" ");
                    lore.add(ChatColor.GRAY + "Price: " + price); // Thêm giá tiền vào lore
                    meta.setLore(lore);
                    displayItem.setItemMeta(meta);

                    gui.setItem(slot, displayItem);
                } else {
                    player.sendMessage(ChatColor.RED + "Item in slot " + slot + " is null.");
                }
            }
        } else {
            player.sendMessage(ChatColor.RED + "No items found in your shop.");
        }

        ItemStack playerHead = getPlayerHead(player);
        ItemMeta headMeta = playerHead.getItemMeta();
        headMeta.setDisplayName(player.getName());

        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + "Hello, this is " + player.getName() + "'s head.");
        lore.add(ChatColor.GRAY + "This is a player head.");

        headMeta.setLore(lore);

        playerHead.setItemMeta(headMeta);

        gui.setItem(17, playerHead);

        addStats(gui, 26, Material.DIAMOND, ChatColor.GREEN + "New Item", Arrays.asList(
                ChatColor.GRAY + "This is a new item in your shop.",
                ChatColor.GRAY + "You can customize its lore here."
        ));

        // Display bank balance in slot 35
        double bankBalance = config.getDouble("shops.bank", 0.0);
        addStats(gui, 35, Material.PAPER, ChatColor.GOLD + "Bank Balance", Arrays.asList(
                ChatColor.GRAY + "Current balance: " + bankBalance
        ));

        // Display shop open/close status in slot 44
        boolean isOpen = config.getBoolean("shops.open", false);
        String status = isOpen ? ChatColor.GREEN + "Mở" : ChatColor.RED + "Đóng";
        addStats(gui, 44, Material.REDSTONE_TORCH, ChatColor.GREEN + "Shop Status", Arrays.asList(
                ChatColor.GRAY + "Trạng thái shop: " + status
        ));

        player.openInventory(gui);
    }

    private static void addStats(Inventory inventory, int slot, Material material, String displayName, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(displayName);
        meta.setLore(lore);
        item.setItemMeta(meta);
        inventory.setItem(slot, item);
    }

    private static ItemStack getPlayerHead(Player player) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD, 1);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        meta.setOwningPlayer(player);
        head.setItemMeta(meta);
        return head;
    }

}
