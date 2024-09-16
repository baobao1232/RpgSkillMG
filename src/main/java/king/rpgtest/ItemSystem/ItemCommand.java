package king.rpgtest.ItemSystem;

import king.rpgtest.ItemSystem.AdminItems.AdminItemsGUI;
import king.rpgtest.ItemSystem.ItemSeller.SellerGui;
import king.rpgtest.ItemSystem.RuneSystem.RuneGUI;
import king.rpgtest.Main;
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
import java.util.ArrayList;
import java.util.List;

public class ItemCommand implements CommandExecutor {
    private final Main plugin;
    private final ItemManager itemManager;

    public ItemCommand(Main plugin, ItemManager itemManager) {
        this.itemManager = itemManager;
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return false;
        }

        Player player = (Player) sender;

        if(!player.isOp()){
            player.sendMessage("???");
            return false;
        }

        if (args.length == 0) {
            player.sendMessage("Usage: /items give <player_name> <file_name>");
            player.sendMessage("Usage: /items load");
            player.sendMessage("Usage: /items reload");
            player.sendMessage("Usage: /items giamdinh");
            if(player.isOp()) {
                player.sendMessage("Usage: /items admingui");
            }
            return false;
        }

        if (args[0].equalsIgnoreCase("give")) {
            if (args.length < 3) {
                player.sendMessage("Usage: /items give <player_name> <file_name>");
                return false;
            }

            Player target = plugin.getServer().getPlayer(args[1]);
            if (target == null || !target.isOnline()) {
                player.sendMessage("Player not found or is offline.");
                return false;
            }

            String fileName = args[2];
            ItemStack itemStack = itemManager.loadItemFromFileWithName(fileName);
            if (itemStack == null) {
                player.sendMessage("Item not found.");
                return false;
            }

            target.getInventory().addItem(itemStack);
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
                player.sendMessage("No items found in the folder.");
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
                player.sendMessage("Items folder not found.");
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
                player.sendMessage("Bạn phải cầm một item trên tay.");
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
        return true;
    }

    private boolean checkItemsFolder(File itemsFolder, Player player) {
        if (!itemsFolder.exists() || !itemsFolder.isDirectory()) {
            player.sendMessage("Item folder not found.");
            return false;
        }
        return true;
    }
}
