package king.rpgtest.ItemSystem.ItemUpdate;

import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ItemUpdateCommand implements CommandExecutor {
    private final Main plugin;
    private final ItemManager itemManager;

    public ItemUpdateCommand(Main plugin, ItemManager itemManager) {
        this.itemManager = itemManager;
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Kiểm tra xem người gửi lệnh có phải là một người chơi không
        if (!(sender instanceof Player)) {
            sender.sendMessage(Main.getPlugin().getMessage("message.onlyplayer",null));
            return true;
        }

        Player player = (Player) sender;

        // Mở GUI cường hóa vũ khí cho người chơi
        ItemUpdateGUI.openGUICuongHoa(player, null); // Truyền null vào targetPlayer vì không cần dùng

        return true;
    }
}
