package king.rpgtest.PlayerGUI;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerData.Stats;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.text.DecimalFormat;
import java.util.*;
import java.util.stream.Collectors;

public class PlayerGuiStats {

    public static void openOtherPlayerGui(Player viewer, Player targetPlayer) {
        UUID targetUUID = targetPlayer.getUniqueId();
        if (PlayerDataManager.getPlayerDataCache().containsKey(targetUUID)) {
            CharacterData playerData = PlayerDataManager.getCharacterData(targetPlayer);

            String title = targetPlayer.getName() + " profile (Lv: " + playerData.getLEVEL() + ")";
            // Tạo GUI
            Inventory gui = Bukkit.createInventory(viewer, 27, title);
            addEquipItemsForTargetPlayer(gui, targetPlayer);

            // Thêm item vào slot 8
            ItemStack item1 = new ItemStack(Material.PAPER); // Thay bằng ItemStack mong muốn
            ItemMeta item1Meta = item1.getItemMeta();
            item1Meta.setDisplayName("Kết bạn");
            item1.setItemMeta(item1Meta);
            gui.setItem(8, item1);

            // Thêm item vào slot 17
            ItemStack item2 = new ItemStack(Material.PAPER); // Thay bằng ItemStack mong muốn
            ItemMeta item2Meta = item2.getItemMeta();
            item2Meta.setDisplayName("Mời vào nhóm");
            item2.setItemMeta(item2Meta);
            gui.setItem(17, item2);

            ItemStack headItem = getPlayerHead(targetPlayer);
            ItemMeta headMeta = headItem.getItemMeta();
            headMeta.setDisplayName(targetPlayer.getName());

            List<String> lore = customTargetLore(targetPlayer);
            headMeta.setLore(lore);

            headItem.setItemMeta(headMeta);
            gui.setItem(14, headItem);

            ItemStack walletItem = new ItemStack(Material.CHEST); // Thay bằng Material mong muốn
            ItemMeta walletMeta = walletItem.getItemMeta();
            String formattedBalance = PlayerDataManager.formatBalance(PlayerDataManager.getPlayerMoney(targetPlayer));
            walletMeta.setLore(Collections.singletonList("Số tiền: $" + formattedBalance)); // Hiển thị số dư
            walletItem.setItemMeta(walletMeta);
            gui.setItem(15, walletItem);

            viewer.openInventory(gui);
        }
    }

    public static void openStatsGUI(Player player, Player targetPlayer) {
        // Lấy dữ liệu của người chơi từ cache
        UUID targetUUID = targetPlayer.getUniqueId();
        if (PlayerDataManager.getPlayerDataCache().containsKey(targetUUID)) {
            CharacterData playerData = PlayerDataManager.getCharacterData(targetPlayer);
            Stats stats = playerData.getSTATS();

            // Tạo tiêu đề GUI với thông tin về tổng điểm
            String title = "Stats: " + targetPlayer.getName() + " (Lv: " + playerData.getLEVEL() + " " + playerData.getEXP() + "/" + playerData.getExpRequirementForLevel() + ")";

            // Tạo GUI
            Inventory gui = Bukkit.createInventory(player, 54, title);

            // --- THÊM ITEM TỔNG HỢP TẠI SLOT 0 ---
            List<String> statsLore = new ArrayList<>();
            statsLore.add(ChatColor.GRAY + "HP: " + ChatColor.RED + stats.getHP());
            statsLore.add(ChatColor.GRAY + "MP: " + ChatColor.BLUE + stats.getMP());

// DEX thành tỉ lệ crit
            double critChance = Math.min(stats.getDEX() * 0.005, 1.0);
            statsLore.add(ChatColor.GRAY + "Nhanh Nhẹn (DEX): " + ChatColor.GOLD + stats.getDEX() + " (" + String.format("%.2f%%", critChance * 100) + " Crit Chance)");

// SPD hiển thị tốc độ chạy hiện tại
            // Lấy điểm SPD và tốc độ chạy %
            int spdPoints = stats.getSPD();
            float walkSpeedPercent = targetPlayer.getWalkSpeed() * 100;

            statsLore.add(ChatColor.GRAY + "Tốc Độ (SPD): " + ChatColor.AQUA + spdPoints + " (" + String.format("%.0f%%", walkSpeedPercent) + ")");


            statsLore.add(ChatColor.GRAY + "Sức Mạnh (STR): " + ChatColor.DARK_RED + stats.getSTR());
            statsLore.add(ChatColor.GRAY + "Phép Thuật (AP): " + ChatColor.DARK_PURPLE + stats.getAP());
            statsLore.add(ChatColor.GRAY + "Phòng Thủ (DEF): " + ChatColor.BLUE + stats.getDEF());
            statsLore.add(ChatColor.GRAY + "Bonus XP (XP Bonus): " + ChatColor.GREEN + stats.getXPBONUS());
            statsLore.add(ChatColor.GRAY + "Tốc Độ Tấn Công (ATKSPD): " + ChatColor.YELLOW + stats.getATKSPD());
            statsLore.add(ChatColor.GRAY + "Xuyên Giáp (ID): " + ChatColor.WHITE + stats.getID());
            statsLore.add(ChatColor.GRAY + "Tăng Máu Buff (BA): " + ChatColor.WHITE + stats.getBA());
            statsLore.add(ChatColor.GRAY + "Cooldown Reduction (CDR): " + ChatColor.GREEN + String.format("%.2f%%", stats.getCDR() * 100));
            statsLore.add("");
            statsLore.add(ChatColor.GREEN + "Tổng điểm còn lại: " + ChatColor.WHITE + stats.gettotalPoints());
            statsLore.add(ChatColor.GREEN + "Skill points: " + ChatColor.WHITE + stats.getSkillPoints());

            ItemStack statsItem = new ItemStack(Material.PAPER);
            ItemMeta meta = statsItem.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(ChatColor.GOLD + "" + ChatColor.BOLD + "Thông Tin Stats Tổng Hợp");
                meta.setLore(statsLore);
                statsItem.setItemMeta(meta);
            }
            gui.setItem(0, statsItem);

            // Giữ nguyên phần thêm item stats riêng lẻ như ban đầu
            List<String> strengthLore = new ArrayList<>();
            strengthLore.add(" &8Tăng điểm &f sức mạnh &8 sẽ cho bạn");
            strengthLore.add(" &8thêm&f sức mạnh&8 với nhiều loại");
            strengthLore.add("&f vũ khí&8 khác nhau");
            addStatItem(gui, Material.PAPER, "Sức Mạnh", stats.getSTR(), stats.gettotalPoints(), 45, strengthLore, "&c");

            List<String> defenseLore = new ArrayList<>();
            defenseLore.add("Lore cho sức mạnh");
            addStatItem(gui, Material.PAPER, "Phòng Thủ", stats.getDEF(), stats.gettotalPoints(), 46, defenseLore, "&3");

            List<String> dexLore = new ArrayList<>();
            dexLore.add("Lore cho sức mạnh");
            addStatItem(gui, Material.PAPER, "Nhanh Nhẹn", stats.getDEX(), stats.gettotalPoints(), 47, dexLore, "&6");

            List<String> magicLore = new ArrayList<>();
            magicLore.add("Lore cho sức mạnh");
            addStatItem(gui, Material.PAPER, "Phép Thuật", stats.getAP(), stats.gettotalPoints(), 48, magicLore, "&d");

            List<String> hpLore = new ArrayList<>();
            hpLore.add("Lore cho sức mạnh");
            addStatItem(gui, Material.PAPER, "Máu", stats.getHP(), stats.gettotalPoints(), 49, hpLore, "&4");

            List<String> manaLore = new ArrayList<>();
            manaLore.add("Lore cho sức mạnh");
            addStatItem(gui, Material.PAPER, "Mana", stats.getMP(), stats.gettotalPoints(), 50, manaLore, "&9");

            List<String> speedLore = new ArrayList<>();
            speedLore.add("Lore cho sức mạnh");
            addStatItem(gui, Material.PAPER, "Tốc Độ", stats.getSPD(), stats.gettotalPoints(), 51, speedLore, "&b");

            //
            addEquippedItems(gui, targetPlayer);

            /// Thêm item "Chấp nhận" vào slot cuối cùng
            ItemStack acceptItem = new ItemStack(Material.EMERALD_BLOCK);
            ItemMeta acceptMeta = acceptItem.getItemMeta();
            if (acceptMeta != null) {
                acceptMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&aChấp Nhận"));
                acceptItem.setItemMeta(acceptMeta);
            }
            gui.setItem(53, acceptItem);

            // Mở GUI cho người chơi
            player.openInventory(gui);
        }
    }

    // Thêm một tham số slot vào phương thức addStatItem
    private static void addStatItem(Inventory gui, Material material, String name, int value, int totalPoints, int slot, List<String> customLore, String color) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', color + name));
            List<String> lore = new ArrayList<>();
            lore.add("&8ᴘᴏᴛᴇɴᴛɪᴀʟ");
            lore.add("");
            lore.addAll(customLore); // Thêm lore tùy chỉnh
            lore.add(" ");
            lore.add(color + " Thông tin:");
            if ("Tốc Độ".equals(name)) {
                float BASE_SPEED = 0.2f;
                float newSpeed = BASE_SPEED + (value * 0.001f); // Tính tốc độ

                // Giới hạn tốc độ từ [0.1, 1]
                newSpeed = Math.max(0.1f, Math.min(1f, newSpeed));

                // Thêm dòng điểm tốc độ
                lore.add(color + "  • " + name + ": &a" + value);
                // Xuống hàng và thêm dòng tốc độ thực tế
                lore.add("   &7→ Tốc độ thực: &e" + String.format("%.2f", newSpeed));
            } else {
                lore.add(color + "  • " + name + ": &a" + value);
            }

            lore.add("");
            lore.add(" &cYêu cầu:");
            lore.add("  &c• &fPotential Points: &c1");
            lore.add(" ");
            lore.add("&8[&f᎘&8] &fTăng 1 điểm");
            lore.add("&8[&f᎙&8] &fGiảm 1 điểm");
            lore.add("&8&o(( &7&oBạn đang có &f&o " + totalPoints + " &7&ođiểm tiềm năng &8&o))");

            // Dùng ChatColor.translateAlternateColorCodes để thay thế '&' thành '§'
            lore = lore.stream()
                    .map(line -> ChatColor.translateAlternateColorCodes('&', line))
                    .collect(Collectors.toList());

            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        // Thêm item vào GUI ở vị trí cụ thể
        gui.setItem(slot, item);
    }


    private static void addEquipItemsForTargetPlayer(Inventory gui, Player targetPlayer){
        PlayerInventory playerInventory = targetPlayer.getInventory();

        ItemStack helmet = playerInventory.getHelmet();
        gui.setItem(0, helmet != null ? helmet : new ItemStack(Material.AIR));

        ItemStack chestplate = playerInventory.getChestplate();
        gui.setItem(1, chestplate != null ? chestplate : new ItemStack(Material.AIR));

        ItemStack leggings = playerInventory.getLeggings();
        gui.setItem(2, leggings != null ? leggings : new ItemStack(Material.AIR));

        ItemStack boots = playerInventory.getBoots();
        gui.setItem(3, boots != null ? boots : new ItemStack(Material.AIR));

        ItemStack mainHand = playerInventory.getItemInMainHand();
        gui.setItem(18, mainHand != null ? mainHand : new ItemStack(Material.AIR));

        ItemStack offhand = playerInventory.getItemInOffHand();
        gui.setItem(19, offhand != null ? offhand : new ItemStack(Material.AIR));

        if(playerInventory.getType() == InventoryType.PLAYER){
            ItemStack Ring1 = playerInventory.getItem(9);
            gui.setItem(9, Ring1 != null ? Ring1 : new ItemStack(Material.AIR));

            ItemStack Ring2 = playerInventory.getItem(10);
            gui.setItem(10, Ring2 != null ? Ring2 : new ItemStack(Material.AIR));

            ItemStack DayChuyen = playerInventory.getItem(11);
            gui.setItem(11, DayChuyen != null ? DayChuyen : new ItemStack(Material.AIR));

            ItemStack VongTay = playerInventory.getItem(12);
            gui.setItem(12, VongTay != null ? VongTay : new ItemStack(Material.AIR));

            ItemStack slot2 = playerInventory.getItem(1);
            gui.setItem(20, slot2 != null ? slot2 : new ItemStack(Material.AIR));

            ItemStack slot3 = playerInventory.getItem(2);
            gui.setItem(21, slot3 != null ? slot3 : new ItemStack(Material.AIR));

        }

//        ItemStack slot1Item = playerInventory.getItem(0);
//        gui.setItem(18, slot1Item != null ? slot1Item : new ItemStack(Material.GLASS));
    }
    private static void addEquippedItems(Inventory gui, Player targetPlayer) {
        PlayerInventory playerInventory = targetPlayer.getInventory();

        ItemStack helmet = playerInventory.getHelmet();
        gui.setItem(3, helmet != null ? helmet : new ItemStack(Material.GLASS));

        ItemStack chestplate = playerInventory.getChestplate();
        gui.setItem(12, chestplate != null ? chestplate : new ItemStack(Material.GLASS));

        ItemStack leggings = playerInventory.getLeggings();
        gui.setItem(5, leggings != null ? leggings : new ItemStack(Material.GLASS));

        ItemStack boots = playerInventory.getBoots();
        gui.setItem(14, boots != null ? boots : new ItemStack(Material.GLASS));


        // Thêm offhand vào slot 9
        //ItemStack offhand = playerInventory.getItemInOffHand();
        //gui.setItem(9, offhand != null ? offhand : new ItemStack(Material.AIR));

        // Thêm hotbar item từ slot 1 vào slot 11
        //ItemStack hotbarItem = playerInventory.getItem(0);
        //gui.setItem(11, hotbarItem != null ? hotbarItem : new ItemStack(Material.AIR));
    }

    private static ItemStack getPlayerHead(Player player) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD, 1);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        meta.setOwningPlayer(player);
        head.setItemMeta(meta);
        return head;
    }

    // Hàm custom lore cho targetPlayer
    private static List<String> customTargetLore(Player targetPlayer) {
        // Thực hiện logic để tạo lore dựa trên thông tin của targetPlayer
        List<String> lore = new ArrayList<>();
        lore.add("Custom lore line 1");
        lore.add("Custom lore line 2");
        // Ví dụ: có thể thêm thêm thông tin từ playerData hoặc các thông tin khác của targetPlayer
        return lore;
    }

}