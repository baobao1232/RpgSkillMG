package king.rpgtest;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

public class Commands implements CommandExecutor {
    private final SkillManager skillManager;

    public Commands(SkillManager skillManager) {
        this.skillManager = skillManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Hãy sử dụng lệnh trong trò chơi.");
            return true;
        }

        Player player = (Player) sender;

        if (cmd.getName().equalsIgnoreCase("rpg")) {
            if (args.length == 0) {
                player.sendMessage("Vui lòng nhập một lệnh. Sử dụng /rpg help để xem danh sách các lệnh.");
                return true;
            }

            if (args[0].equalsIgnoreCase("skills")) {
                player.openInventory(SkillGui.createSkillGui(player, skillManager.getSkillsList(), "Kỹ năng"));
                return true;
            }

            if (args[0].equalsIgnoreCase("class")) {
                player.openInventory(SkillGui.createClassSelectionGui());
                return true;
            }

            if (args[0].equalsIgnoreCase("saveallplayerdata")) {
                PlayerDataManager.saveAllPlayerDataToJson();
                return true;
            }

            if (args[0].equalsIgnoreCase("removeallcache")) {
                PlayerDataManager.getPlayerDataCache().clear();
                player.sendMessage("Đã xoá all player cache đang online");
                return true;
            }
            if(args[0].equalsIgnoreCase("add")){
                if(args.length < 4){
                    player.sendMessage("Sử dụng: /rpg add <tên_người_chơi> <loại chỉ số> <giá_trị>");
                    return true;
                }
                String playerName = args[1];
                String statType = args[2];

                int valueToAdd;
                try {
                    valueToAdd = Integer.parseInt(args[3]); // Giá trị để thêm vào chỉ số
                } catch (NumberFormatException e) {
                    player.sendMessage("Giá trị chỉ số không hợp lệ.");
                    return true;
                }

                if (!statType.equals("str")) {
                    player.sendMessage("Loại chỉ số không hợp lệ. Chỉ hỗ trợ 'str' (sức mạnh) vào lúc này.");
                    return true;
                }

                PlayerDataManager.addSTR(playerName, valueToAdd);

                // Hiển thị tổng STR sau khi thêm vào
                PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
                int totalSTR = playerData.getStats().getSTR();
                player.sendMessage("Tổng STR của bạn hiện tại là: " + totalSTR);

                player.sendMessage("Đã thêm " + valueToAdd + " STR cho người chơi " + playerName);
                return true;
            }

            if (args[0].equalsIgnoreCase("updatecache")) {
                if (args.length < 2) {
                    player.sendMessage("Sử dụng: /rpg updatecache <tên_người_chơi>");
                    return true;
                }
                String cacheplayerName = args[1];
                Player cacheTargetPlayer = Bukkit.getPlayer(cacheplayerName);
                if (cacheTargetPlayer == null) {
                    player.sendMessage("Người chơi " + cacheplayerName + " không tồn tại hoặc không đang online.");
                    return true;
                }
                PlayerDataManager.savePlayerDatainCache(cacheTargetPlayer);
                player.sendMessage("Đã cập nhật dữ liệu của người chơi " + cacheplayerName + " lên cache.");
                return true;
            }
        }
        player.sendMessage("Lệnh không hợp lệ. Sử dụng /rpg help để xem danh sách các lệnh.");
        return true;
    }
}
