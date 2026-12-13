package king.rpgtest.ItemSystem;

import king.rpgtest.ItemSystem.AdminItems.AdminItemsGUI;
import king.rpgtest.ItemSystem.ItemSeller.SellerGui;
import king.rpgtest.ItemSystem.ItemSkinSystem.ItemSkinGui;
import king.rpgtest.ItemSystem.ItemSkinSystem.ItemSkinManager;
import king.rpgtest.ItemSystem.ItemSkinSystem.ItemSkinMetaData;
import king.rpgtest.ItemSystem.ItemSkinSystem.SkinLibrary;
import king.rpgtest.ItemSystem.RuneSystem.RuneGUI;
import king.rpgtest.Main;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.io.File;
import java.util.*;

public class ItemCommand implements CommandExecutor {
    private final Main plugin;
    private final ItemManager itemManager;
    private final ItemSkinManager itemSkinManager;
    private final ItemSkinGui itemSkinGui;
    private final SkinLibrary skinLibrary; // Thay Map<String, ItemSkinMetaData>
    private static final Map<UUID, Boolean> armorHiddenMap = new HashMap<>();

    public ItemCommand(Main plugin, ItemManager itemManager, ItemSkinManager itemSkinManager, ItemSkinGui itemSkinGui, SkinLibrary skinLibrary) {
        this.plugin = plugin;
        this.itemManager = itemManager;
        this.itemSkinManager = itemSkinManager;
        this.itemSkinGui = itemSkinGui;
        this.skinLibrary = skinLibrary;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return false;
        }

        Player player = (Player) sender;

        String action=args.length==0?"help":args[0].toLowerCase(java.util.Locale.ROOT);
        boolean member=java.util.Set.of("giamdinh","seller","price","rune","skin","hidden","salvage").contains(action)&&!(action.equals("skin")&&args.length>1);
        if(!member&&!player.isOp()&&!player.hasPermission("rpg.it.admin")){player.sendMessage("§cBạn không có quyền sử dụng lệnh này.");return true;}
        if(action.equals("salvage"))return ItemCore.salvage(player,itemManager,args.length==2?args[1]:"");
        List<String> helpMessages = Main.getPlugin().getMessageList("message.items.admin.help");
        if (args.length == 0) {

            if (!helpMessages.isEmpty()) {
                for (String line : helpMessages) {
                    player.sendMessage(ChatColor.translateAlternateColorCodes('&', line));
                }
            } else {
                player.sendMessage(Main.getPlugin().getMessage("message.commands_null", null));
            }

            return false;
        }

        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            if (!player.hasPermission("rpg.it.admin")) {
                player.sendMessage(ChatColor.RED + "Bạn không có quyền sử dụng lệnh này.");
                return true;
            }

            if (helpMessages.isEmpty()) {
                player.sendMessage(ChatColor.RED + "Không tìm thấy hướng dẫn trong message.yml.");
                return true;
            }

            player.sendMessage(ChatColor.GOLD + "====== [ IT COMMANDS - ADMIN ] ======");
            for (String line : helpMessages) {
                player.sendMessage(ChatColor.YELLOW + ChatColor.translateAlternateColorCodes('&', line));
            }

            return true;
        }


        if (args[0].equalsIgnoreCase("skillbooks")) {
            int count = SkillBookExporter.exportMissing();
            player.sendMessage("§aĐã xuất " + count + " sách kỹ năng mới. Xem /it admingui → skillbooks.");
            return true;
        }

        if (args[0].equalsIgnoreCase("give")) {
            if (args.length < 3) {
                for (String line : helpMessages) {
                    player.sendMessage(Main.getPlugin().getMessage(line, null));
                }
                return false;
            }

            Player target = plugin.getServer().getPlayer(args[1]);
            if (target == null || !target.isOnline()) {
                player.sendMessage(Main.getPlugin().getMessage("message.items.admin.player_notfound", null));
                return false;
            }

            String fileName = args[2];
            ItemStack itemStack;

            if (args.length >= 4 && args[3].equals("0")) {
                itemStack = itemManager.loadItemFromFileWithNameForGiamDinh(fileName);
            } else {
                itemStack = itemManager.loadItemFromFileWithName(fileName);
            }

            if (itemStack == null) {
                player.sendMessage(Main.getPlugin().getMessage("message.items.admin.item_notfound", null));
                return false;
            }

            itemManager.moveItemToPlayerInventory(target,itemStack);
            player.sendMessage("Given item " + fileName + " to " + target.getName() + ".");
            return true;
        }


        if (args[0].equalsIgnoreCase("load")) {
            File itemsFolder = new File(plugin.getDataFolder(), "items");

            if (!checkItemsFolder(itemsFolder, player)) {
                return false;
            }

            List<String> fileNames = itemManager.loadItemsFromFolder(itemsFolder);
            if (fileNames.isEmpty()) {
                player.sendMessage(Main.getPlugin().getMessage("message.items.admin.item_notfound",null));
            } else {
                player.sendMessage("List of items:");
                for (String fileName : fileNames) {
                    player.sendMessage(fileName);
                }
            }
            return true;
        }

        if (args[0].equalsIgnoreCase("show")) {
            // Kiểm tra xem người chơi có cầm item không
            ItemStack item = player.getInventory().getItemInMainHand();
            if (item.getType().isAir()) {
                player.sendMessage("You are not holding any item.");
                return true;
            }

            // Gửi thông tin của ItemStack ra
            player.sendMessage("ItemStack in your hand: " + item.toString());
            return true;
        }

        if(args[0].equalsIgnoreCase("giamdinh")){
            player.openInventory(ItemIdentifyGUI.createIdentifyGUI());
            return true;
        }

        if (args[0].equalsIgnoreCase("admingui")) {
            File itemsFolder = new File(plugin.getDataFolder(), "items");
            if (!itemsFolder.exists() || !itemsFolder.isDirectory()) {
                player.sendMessage(Main.getPlugin().getMessage("message.items.admin.item_notfound",null));
                return true;
            }

            // Mở GUI chính với danh sách các tệp và thư mục
            AdminItemsGUI.openSubfolderGui(player, itemsFolder, null); // Truyền null cho parentFolder
            return true;
        }

        if (args[0].equalsIgnoreCase("seller")){
            Inventory gui = SellerGui.SellerGui();
            player.openInventory(gui);
            return true;
        }

        if (args[0].equalsIgnoreCase("price")){
            ItemStack itemInHand = player.getInventory().getItemInMainHand();
            if (itemInHand == null || itemInHand.getType() == Material.AIR) {
                player.sendMessage(Main.getPlugin().getMessage("message.items.admin.item_not_inhand",null));
                return true;
            }

            double price = itemManager.calculateItemValue(itemInHand, plugin);
            player.sendMessage("Giá trị của item này là: " + price);

            return true;
        }

        if (args[0].equalsIgnoreCase("rune")){
            Inventory gui = RuneGUI.createRuneGUI();
            player.openInventory(gui);
            return true;
        }

        // /item skin give <player> <id-skin>
        if (args[0].equalsIgnoreCase("skin")) {
            // Kiểm tra quyền và xử lý "give"
            if (args.length >= 2 && args[1].equalsIgnoreCase("give")) {
                if (!player.hasPermission("rpgtest.admin.item")) {
                    // Nếu không có quyền, yêu cầu người chơi chỉ sử dụng "skin"
                    player.sendMessage(ChatColor.RED + "Bạn không có quyền sử dụng lệnh này. Hãy dùng /item skin để xem các skin của bạn.");
                    return true;
                }

                if (args.length < 4) {
                    player.sendMessage(ChatColor.RED + "Cách dùng: /item skin give <player> <id-skin>");
                    return true;
                }

                Player target = plugin.getServer().getPlayer(args[2]);
                if (target == null || !target.isOnline()) {
                    player.sendMessage(ChatColor.RED + "Người chơi không online hoặc không tồn tại.");
                    return true;
                }

                String skinId = args[3];

                // ✅ Dùng biến local thay vì plugin.getSkinLibrary()
                ItemSkinMetaData skinMeta = skinLibrary.get(skinId);
                if (skinMeta == null) {
                    player.sendMessage(ChatColor.RED + "Không tìm thấy skin có ID: " + skinId);
                    return true;
                }

                // Cấp skin cho người chơi
                itemSkinManager.addSkin(target.getUniqueId(), skinId);
                itemSkinManager.save(target.getUniqueId());

                player.sendMessage(ChatColor.GREEN + "Đã thêm skin " + skinId + " cho " + target.getName());
                target.sendMessage(ChatColor.GOLD + "Bạn đã nhận được skin mới: " + ChatColor.YELLOW + skinMeta.name);

                return true;
            }

            // Nếu không có "give", mở GUI hiển thị các skin người chơi đã sở hữu
            itemSkinGui.openOwnedSkinGui(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("hidden")) {
            UUID uuid = player.getUniqueId();
            boolean isHidden = armorHiddenMap.getOrDefault(uuid, false);

            if (!isHidden) {
                itemManager.hideArmor(player);
                armorHiddenMap.put(uuid, true);
                player.sendMessage("§a[✓] Bạn đã ẩn giáp!");
            } else {
                itemManager.showArmor(player);
                armorHiddenMap.put(uuid, false);
                player.sendMessage("§c[✗] Bạn đã hiện lại giáp!");
            }

            return true;
        }

        if (args.length >= 5 && args[0].equalsIgnoreCase("test")) {
            try {
                Material mat = Material.valueOf(args[1].toUpperCase());
                int modelItem = Integer.parseInt(args[2]);
                int modelEffect = Integer.parseInt(args[3]);
                float giatri = Float.parseFloat(args[4]);

                // Tạo item
                ItemStack item = new ItemStack(mat);
                ItemMeta meta = item.getItemMeta();
                if (meta != null) {
                    meta.setCustomModelData(modelItem);
                    item.setItemMeta(meta);
                }

                // Gọi hàm spawn
                itemManager.spawnItemWithEffectDrop(player.getLocation(), item, modelEffect, giatri);

                player.sendMessage(ChatColor.GREEN + "✔ Dropped " + mat + " | Model: " + modelItem + " | Effect: " + modelEffect);
            } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
                player.sendMessage(ChatColor.RED + "❌ Sai cú pháp hoặc giá trị. Dùng: /command test <material> <modelIdItem> <modelIdEffect> <offset>");
            }

            return true;
        }

        return true;
    }

    private boolean checkItemsFolder(File itemsFolder, Player player) {
        if (!itemsFolder.exists() || !itemsFolder.isDirectory()) {
            player.sendMessage(Main.getPlugin().getMessage("message.items.admin.item_notfound",null));
            return false;
        }
        return true;
    }
}
