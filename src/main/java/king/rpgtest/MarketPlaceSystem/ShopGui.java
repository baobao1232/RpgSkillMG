package king.rpgtest.MarketPlaceSystem;

import king.rpgtest.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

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
                        // ✅ FIX TYPO: "owmer_name" -> "owner_name"
                        lore.add(ChatColor.YELLOW + "Chủ shop: " + ChatColor.GOLD + config.getString("shops.owner_name", "Unknown Owner"));
                        lore.add(ChatColor.GRAY + "Ngày tạo: " + ChatColor.AQUA + createDateString);
                        lore.add(ChatColor.GREEN + "Số tiền trong shop: " + ChatColor.GOLD + config.getDouble("shops.bank", 0.0) + "$");

                        // Đếm số lượng items trong shop
                        int itemCount = 0;
                        if (config.contains("shops.items")) {
                            ConfigurationSection itemsSection = config.getConfigurationSection("shops.items");
                            if (itemsSection != null) {
                                itemCount = itemsSection.getKeys(false).size();
                            }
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
                                // ✅ FIX TYPO: "owmer_name" -> "owner_name"
                                skullMeta.setOwner(config.getString("shops.owner_name", "Unknown Owner"));
                                skullMeta.setDisplayName(ChatColor.GREEN + config.getString("shops.name", "Unknown Shop"));
                                skullMeta.setLore(lore);
                                item.setItemMeta(skullMeta);
                            }
                        }

                        // Thêm item vào GUI nếu còn chỗ
                        if (slot < gui.getSize() && item != null) {
                            gui.setItem(slot, item);
                            slot++;
                        } else if (slot >= gui.getSize()) {
                            player.sendMessage(ChatColor.RED + "GUI đã đầy, không hiển thị hết các shop.");
                            break;
                        }

                    } catch (ParseException e) {
                        player.sendMessage(ChatColor.RED + "Lỗi định dạng ngày tháng cho shop: " + shopFile.getName());
                    }
                }
            }
        }

        player.openInventory(gui);
    }

    public static void openPlayerShop(Player player, File marketplaceDir, UUID ownerUUID) {
        File ownerFile = new File(marketplaceDir, ownerUUID.toString() + ".yml");

        if (!ownerFile.exists()) {
            player.sendMessage(ChatColor.RED + "Shop không tồn tại.");
            return;
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(ownerFile);
        String ownerName = config.getString("shops.owner_name", "Unknown");

        Inventory gui = Bukkit.createInventory(player, 54, "Shop của " + ownerName);

        // Thêm owner info vào slot 13 trước
        addStats(gui, 13, Material.SKELETON_SKULL, ChatColor.GREEN + "Chủ shop: " + ownerName,
                Arrays.asList(ChatColor.GRAY + ownerUUID.toString()));

        // Load items từ config
        if (config.contains("shops.items")) {
            ConfigurationSection itemsSection = config.getConfigurationSection("shops.items");
            if (itemsSection != null) {
                for (String slotString : itemsSection.getKeys(false)) {
                    try {
                        int slot = Integer.parseInt(slotString);

                        // Kiểm tra slot hợp lệ (chỉ các slot item)
                        if (slot < 0 || slot >= 54 || slot == 13) {
                            continue;
                        }

                        ItemStack item = config.getItemStack("shops.items." + slot + ".item");
                        double price = config.getDouble("shops.items." + slot + ".price", 0.0);

                        if (item != null) {
                            ItemStack displayItem = item.clone();
                            ItemMeta meta = displayItem.getItemMeta();
                            if (meta == null) {
                                meta = Bukkit.getItemFactory().getItemMeta(displayItem.getType());
                            }

                            List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();

                            // ✅ FIX: Xóa các lore về giá cũ trước khi thêm mới
                            lore.removeIf(line -> line.contains("Giá:") || line.contains("Right click để mua item") || line.trim().isEmpty());

                            lore.add(" ");
                            lore.add(ChatColor.GRAY + "Giá: " + price + "$");
                            lore.add(ChatColor.YELLOW + "Right click để mua item");
                            meta.setLore(lore);
                            displayItem.setItemMeta(meta);

                            gui.setItem(slot, displayItem);
                        }
                    } catch (NumberFormatException e) {
                        continue;
                    }
                }
            }
        }

        player.openInventory(gui);
    }

    public static void openShopGui(Player player, File marketplaceDir) {
        Inventory gui = Bukkit.createInventory(player, 54, player.getName() + "'s Shop Editor");

        // Load item data from YAML file
        File playerFile = new File(marketplaceDir, player.getUniqueId().toString() + ".yml");
        YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);

        // Load items từ config
        if (config.contains("shops.items")) {
            ConfigurationSection itemsSection = config.getConfigurationSection("shops.items");
            if (itemsSection != null) {
                for (String slotString : itemsSection.getKeys(false)) {
                    try {
                        int slot = Integer.parseInt(slotString);
                        ItemStack item = config.getItemStack("shops.items." + slot + ".item");
                        double price = config.getDouble("shops.items." + slot + ".price", 0.0);

                        if (item != null) {
                            ItemStack displayItem = item.clone();
                            ItemMeta meta = displayItem.getItemMeta();
                            List<String> lore = meta != null && meta.hasLore() ?
                                    new ArrayList<>(meta.getLore()) : new ArrayList<>();

                            // ✅ FIX: Xóa các lore về giá cũ trước khi thêm mới
                            lore.removeIf(line -> line.contains("Price:") || line.trim().isEmpty());

                            lore.add(" ");
                            lore.add(ChatColor.GRAY + "Price: " + price);
                            if (meta != null) {
                                meta.setLore(lore);
                                displayItem.setItemMeta(meta);
                            }

                            gui.setItem(slot, displayItem);
                        }
                    } catch (NumberFormatException e) {
                        continue;
                    }
                }
            }
        }

        // Player head với hướng dẫn
        ItemStack playerHead = getPlayerHead(player);
        ItemMeta headMeta = playerHead.getItemMeta();
        if (headMeta != null) {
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
        }

        gui.setItem(13, playerHead);
        displayPurchaseHistory(gui, 21, playerFile);

        // Display bank balance
        double bankBalance = config.getDouble("shops.bank", 0.0);
        addStats(gui, 22, Material.PAPER, ChatColor.GOLD + "Bank Balance", Arrays.asList(
                ChatColor.GRAY + "Current balance: " + bankBalance
        ));

        // Display shop status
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
        if (meta != null) {
            meta.setDisplayName(displayName);
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        inventory.setItem(slot, item);
    }

    private static ItemStack getPlayerHead(Player player) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD, 1);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        if (meta != null) {
            meta.setOwningPlayer(player);
            head.setItemMeta(meta);
        }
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