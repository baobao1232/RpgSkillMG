package king.rpgtest.HorseSystem;

import io.lumine.mythic.api.mobs.MythicMob;
import io.lumine.mythic.bukkit.MythicBukkit;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class HorseCommand implements CommandExecutor {
    private HorseManager horseManager;

    public HorseCommand(HorseManager horseManager) {
        this.horseManager = horseManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            String horseKey = args[1];
            Player targetPlayer = Bukkit.getPlayer(args[2]);

            if (targetPlayer != null) {
                // Kiểm tra xem MythicMob với horseKey có hợp lệ không
                MythicMob mythicMob = MythicBukkit.inst().getMobManager().getMythicMob(horseKey).orElse(null);
                if (mythicMob != null) {
                    // Tạo item ngựa dựa trên horseKey
                    ItemStack horseItem = horseManager.createHorseItem(horseKey, targetPlayer.getUniqueId());

                    if (horseItem != null) {
                        // Thêm item ngựa vào kho đồ của người chơi
                        targetPlayer.getInventory().addItem(horseItem);
                        sender.sendMessage("Đã cấp item ngựa cho " + targetPlayer.getName() + "!");
                        return true;
                    } else {
                        sender.sendMessage("Không thể tạo item ngựa từ loại ngựa: " + horseKey);
                    }
                } else {
                    sender.sendMessage("Loại ngựa không hợp lệ!");
                }
            } else {
                sender.sendMessage("Không tìm thấy người chơi!");
            }
        } else {
            sender.sendMessage("Sử dụng: /horse give <type> <player>");
        }
        return false;
    }
}
