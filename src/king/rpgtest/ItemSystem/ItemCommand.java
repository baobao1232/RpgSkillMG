package king.rpgtest.ItemSystem;

import king.rpgtest.Main;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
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

        if (args.length == 0) {
            player.sendMessage("Usage: /items give <player_name> <file_name>");
            player.sendMessage("Usage: /items load");
            player.sendMessage("Usage: /items reload");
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
            if (player.getInventory().getItemInMainHand().getType().isAir()) {
                player.sendMessage("You are not holding any item.");
                return false;
            }

            ItemStack item = player.getInventory().getItemInMainHand();
            // Kiểm tra xem item có metadata không
            if (item.hasItemMeta()) {
                ItemMeta meta = item.getItemMeta();
                // Kiểm tra metadata có chứa thông tin stats không
                PersistentDataContainer container = meta.getPersistentDataContainer();
                // Gửi tin nhắn cho player về các stats của item
                player.sendMessage("Stats of the item:");
                if (container.has(new NamespacedKey(plugin, "STR"), PersistentDataType.INTEGER)) {
                    int str = container.get(new NamespacedKey(plugin, "STR"), PersistentDataType.INTEGER);
                    player.sendMessage("STR: " + str);
                }
                if (container.has(new NamespacedKey(plugin, "HP"), PersistentDataType.INTEGER)) {
                    int hp = container.get(new NamespacedKey(plugin, "HP"), PersistentDataType.INTEGER);
                    player.sendMessage("HP: " + hp);
                }
                if (container.has(new NamespacedKey(plugin, "DEF"), PersistentDataType.INTEGER)) {
                    int def = container.get(new NamespacedKey(plugin, "DEF"), PersistentDataType.INTEGER);
                    player.sendMessage("DEF: " + def);
                }
                if (container.has(new NamespacedKey(plugin, "DEX"), PersistentDataType.INTEGER)) {
                    int dex = container.get(new NamespacedKey(plugin, "DEX"), PersistentDataType.INTEGER);
                    player.sendMessage("DEX: " + dex);
                }
                if (container.has(new NamespacedKey(plugin, "MP"), PersistentDataType.INTEGER)) {
                    int mp = container.get(new NamespacedKey(plugin, "MP"), PersistentDataType.INTEGER);
                    player.sendMessage("MP: " + mp);
                }
                if (container.has(new NamespacedKey(plugin, "SPD"), PersistentDataType.INTEGER)) {
                    int spd = container.get(new NamespacedKey(plugin, "SPD"), PersistentDataType.INTEGER);
                    player.sendMessage("SPD: " + spd);
                }
                if(container.has(new NamespacedKey(plugin, "uuid_item"), PersistentDataType.STRING)){
                    String uuid_item = container.get(new NamespacedKey(plugin, "uuid_item"), PersistentDataType.STRING);
                    player.sendMessage("UUID ITEM: " + uuid_item);
                }
            }else{
                player.sendMessage("This item doesn't have any stats.");
            }

            player.sendMessage("This item doesn't have any stats.");
            return false;
        }





        return false;
    }

    private boolean checkItemsFolder(File itemsFolder, Player player) {
        if (!itemsFolder.exists() || !itemsFolder.isDirectory()) {
            player.sendMessage("Item folder not found.");
            return false;
        }
        return true;
    }
}
