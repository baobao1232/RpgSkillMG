package king.rpgtest.MapSystem;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class MapCommands implements CommandExecutor {

    private final MapManager mapManager;

    public MapCommands(MapManager mapManager){
        this.mapManager = mapManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args){
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by a player.");
            return true;
        }

        Player player = (Player) sender;
        ItemStack offhandItem = player.getInventory().getItemInOffHand();

        if (offhandItem.getType() == Material.AIR) {
            mapManager.giveMap(player);
        } else if (offhandItem.getType() == Material.FILLED_MAP && mapManager.isCustomMap(offhandItem)) {
            mapManager.removeMap(player);
        } else {
            player.sendMessage("Vui lòng để tay trái trống khi sử dụng map.");
        }
        return true;
    }
}
