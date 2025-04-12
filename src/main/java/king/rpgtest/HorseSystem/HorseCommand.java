package king.rpgtest.HorseSystem;

import io.lumine.mythic.api.mobs.MythicMob;
import io.lumine.mythic.bukkit.MythicBukkit;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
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
        if (args.length == 0) {
            sender.sendMessage("Sử dụng: /horse give <type> <player> hoặc /horse gui");
            return true; // Trả về true để không gửi lại cú pháp lệnh
        }

        String action = args[0].toLowerCase();
        switch (action) {
            case "give":
                return giveCommand(sender, args);
            case "gui":
                return handleGuiCommand(sender);
            default:
                sender.sendMessage("Lệnh không hợp lệ! Sử dụng: /horse give <type> <player> hoặc /horse gui");
                return true; // Trả về true để không gửi lại cú pháp lệnh
        }
    }
    private boolean giveCommand(CommandSender sender, String[] args) {
        if (args.length != 3) {
            sender.sendMessage("Sử dụng: /horse give <type> <player>");
            return true; // Trả về true để không gửi lại cú pháp lệnh
        }

        String horseKey = args[1];
        Player targetPlayer = Bukkit.getPlayer(args[2]);
        if (targetPlayer == null) {
            sender.sendMessage("Không tìm thấy người chơi!");
            return true; // Trả về true để không gửi lại cú pháp lệnh
        }

        // Kiểm tra xem MythicMob với horseKey có hợp lệ không
        MythicMob mythicMob = MythicBukkit.inst().getMobManager().getMythicMob(horseKey).orElse(null);
        if (mythicMob == null) {
            sender.sendMessage("Loại ngựa không hợp lệ!");
            return true; // Trả về true để không gửi lại cú pháp lệnh
        }

        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(targetPlayer.getUniqueId());
        if (playerData != null) {
            if (playerData.getHorseInventory().contains(horseKey)) {
                sender.sendMessage("Người chơi này đã sở hữu loại ngựa '" + horseKey + "'!");
                return true; // Trả về true để không gửi lại cú pháp lệnh
            }

            playerData.getHorseInventory().add(horseKey);
            sender.sendMessage("Đã thêm ngựa '" + horseKey + "' vào kho ngựa của " + targetPlayer.getName());
            targetPlayer.sendMessage("Bạn đã nhận được ngựa mới: " + horseKey);
        } else {
            sender.sendMessage("Không tìm thấy dữ liệu nhân vật của người chơi!");
        }
        return true; // Trả về true để không gửi lại cú pháp lệnh
    }
    private boolean handleGuiCommand(CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Bạn cần phải là một người chơi để mở GUI!");
            return true; // Trả về true để không gửi lại cú pháp lệnh
        }

        Player player = (Player) sender;
        HorseGui.openHorseGUI(player);
        return true; // Trả về true để không gửi lại cú pháp lệnh
    }
}
