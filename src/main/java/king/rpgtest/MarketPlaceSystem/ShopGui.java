package king.rpgtest.MarketPlaceSystem;

import king.rpgtest.Main;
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
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class ShopGui {
    private static final File ADmarketplaceDir = new File(Main.getPlugin().getDataFolder(), "marketplace");

    public static void openAdminGui(Player player) {
        Inventory gui = Bukkit.createInventory(player, 54, "Admin Gui Shops");

        File[] shopFiles = ADmarketplaceDir.listFiles((dir, name) -> name.endsWith(".yml"));
        if (shopFiles != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
            Date currentDate = new Date();
            int slot = 0;

            for (File shopFile : shopFiles) {
                YamlConfiguration config = YamlConfiguration.loadConfiguration(shopFile);
                String createDateString = config.getString("shops.create_date");

                if (createDateString != null) {
                    try {
                        Date createDate = sdf.parse(createDateString);

                        // Kiểm tra nếu shop đã quá 7 ngày
                        long diffInMillies = currentDate.getTime() - createDate.getTime();
                        long diffInDays = diffInMillies / (1000 * 60 * 60 * 24);

                        ItemStack item = null;

                        // Tạo lore mặc định
                        List<String> lore = new ArrayList<>();
                        lore.add(ChatColor.YELLOW + "Chủ shop: " + ChatColor.GOLD + config.getString("shops.owmer_name", "Unknown Owner"));
                        lore.add(ChatColor.GRAY + "Ngày tạo: " + ChatColor.AQUA + createDateString);
                        lore.add(ChatColor.GREEN + "Số tiền trong shop: " + ChatColor.GOLD + config.getDouble("shops.bank", 0.0) + "$");
                        // Đếm số lượng items trong shop
                        int itemCount = 0;
                        if (config.contains("shops.items")) {
                            itemCount = config.getConfigurationSection("shops.items").getKeys(false).size();
                        }
                        lore.add(ChatColor.LIGHT_PURPLE + "Số lượng items: " + ChatColor.AQUA + itemCount);
                        lore.add("");
                        lore.add(ChatColor.RED + "Shift + Right Click: Xóa shop");
                        lore.add(ChatColor.BLUE + "Shift + Left Click: Dịch chuyển tới shop");
                        if (diffInDays > 7) {
                            // Nếu đã quá 7 ngày, sử dụng BARRIER
                            item = new ItemStack(Material.BARRIER);
                            lore.add(ChatColor.RED + "Shop này đã quá hạn 7 ngày!");
                        } else {
                            // Nếu chưa quá hạn, sử dụng PLAYER_HEAD
                            String shopName = config.getString("shops.name", "Unknown Shop");

                            // Tạo item head của chủ shop
                            item = new ItemStack(Material.PLAYER_HEAD);
                            SkullMeta skullMeta = (SkullMeta) item.getItemMeta();
                            if (skullMeta != null) {
                                skullMeta.setOwner(config.getString("shops.owmer_name", "Unknown Owner"));
                                skullMeta.setDisplayName(ChatColor.GREEN + config.getString("shops.name", "Unknown Shop"));
                                skullMeta.setLore(lore);

                                item.setItemMeta(skullMeta);
                            }
                        }

                        // Thêm item vào GUI nếu còn chỗ
                        if (slot < gui.getSize() && item != null) {
                            gui.setItem(slot, item);
                            slot++;
                        } else {
                            player.sendMessage(ChatColor.RED + "GUI is full, not all shops are displayed.");
                            break;
                        }

                    } catch (ParseException e) {
                        player.sendMessage(ChatColor.RED + "Error parsing create_date for shop: " + shopFile.getName());
                    }
                }
            }
        }

        player.openInventory(gui);
    }


    public static void openPlayerShop(Player player, File marketplaceDir, String ownerUUID) {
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

                    addStats(gui, 13, Material.SKELETON_SKULL, ChatColor.GREEN + "Chủ shop: " + ownerName, Arrays.asList(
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
        headMeta.setDisplayName(player.getName() + " §7(§fHướng dẫn sử dụng§7)");

        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.translateAlternateColorCodes('&', "&a/mk add <giá tiền> &fkhi cầm item để add item vào shop"));
        lore.add(ChatColor.translateAlternateColorCodes('&', "&a/mk delete &fđể xoá shop"));
        lore.add(ChatColor.translateAlternateColorCodes('&', "&aRight Click &fvào item để lấy item về"));
        lore.add("");
        lore.add(ChatColor.translateAlternateColorCodes('&', "&7- Chỉ có thể xoá shop khi lấy hết tiền, item ra"));
        lore.add(ChatColor.translateAlternateColorCodes('&', "&7- Mua sẽ mua nguyên stack, nên vui lòng tách item ra"));
        lore.add(ChatColor.translateAlternateColorCodes('&', "&7- Không đặt tên shop bậy bạ"));
        lore.add(ChatColor.translateAlternateColorCodes('&', "&7- Shop treo quá 1 ngày không bán gì Admin sẽ xoá"));
        lore.add(ChatColor.translateAlternateColorCodes('&', "&7- Mọi tổn thất Admin không chịu trách nhiệm khi bị xoá"));

        headMeta.setLore(lore);

        playerHead.setItemMeta(headMeta);

        gui.setItem(13, playerHead);

        displayPurchaseHistory(gui, 21, playerFile);


        // Display bank balance in slot 35
        double bankBalance = config.getDouble("shops.bank", 0.0);
        addStats(gui, 22, Material.PAPER, ChatColor.GOLD + "Bank Balance", Arrays.asList(
                ChatColor.GRAY + "Current balance: " + bankBalance
        ));

        // Display shop open/close status in slot 44
        boolean isOpen = config.getBoolean("shops.open", false);
        String status = isOpen ? ChatColor.GREEN + "Mở" : ChatColor.RED + "Đóng";
        addStats(gui, 23, Material.REDSTONE_TORCH, ChatColor.GREEN + "Shop Status", Arrays.asList(
                ChatColor.GRAY + "Trạng thái shop: " + status
        ));

        player.openInventory(gui);
    }

    public static void addStats(Inventory inventory, int slot, Material material, String displayName, List<String> lore) {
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

    public static void displayPurchaseHistory(Inventory gui, int slot, File shopFile) {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(shopFile);
        List<String> lore = new ArrayList<>();

        if (config.contains("shops.logs.entries")) {
            List<String> entries = config.getStringList("shops.logs.entries");
            for (String entry : entries) {
                lore.add(ChatColor.GRAY + entry);
            }
        } else {
            lore.add(ChatColor.GRAY + "Chưa có lịch sử mua bán.");
        }

        addStats(gui, slot, Material.DIAMOND, ChatColor.GREEN + "Lịch sử bán hàng", lore);
    }
}
