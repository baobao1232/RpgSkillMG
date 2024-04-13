package king.rpgtest;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerGUI.PlayerGuiStats;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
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

            if (args[0].equalsIgnoreCase("help")) {
                player.sendMessage("Danh sách các lệnh:");
                player.sendMessage("/rpg skills: Mở GUI hiển thị kỹ năng.");
                player.sendMessage("/rpg class: Mở GUI để chọn lớp nhân vật.");
                player.sendMessage("/rpg saveallcache: Lưu toàn bộ dữ liệu người chơi vào tệp JSON.");
                player.sendMessage("/rpg removeallcache: Xoá toàn bộ cache người chơi đang online.");
                player.sendMessage("/rpg showstats: Hiển thị thống kê thông tin.");
                player.sendMessage("/rpg stats [tên_người_chơi]: Hiển thị thông tin chỉ số của người chơi. Nếu không có tên người chơi được chỉ định, sẽ hiển thị thông tin của chính bạn.");
                player.sendMessage("/rpg add <tên_người_chơi> <loại_chỉ_số> <giá_trị>: Thêm giá trị chỉ số cho người chơi.");
                player.sendMessage("/rpg updatecache <tên_người_chơi>: Cập nhật cache cho người chơi cụ thể.");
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

            if (args[0].equalsIgnoreCase("saveallcache")) {
                PlayerDataManager.saveAllPlayerDataToJson();
                return true;
            }

            if (args[0].equalsIgnoreCase("removeallcache")) {
                PlayerDataManager.getPlayerDataCache().clear();
                player.sendMessage("Đã xoá all player cache đang online");
                return true;
            }

            if(args[0].equalsIgnoreCase("showstats")){

                return true;
            }

            if (args[0].equalsIgnoreCase("stats")) {
                if (args.length == 1) {
                    // Nếu không có đối số thứ hai, mở GUI stats của chính người chơi gửi lệnh
                    PlayerGuiStats.openStatsGUI(player, player);
                    return true;
                } else if (args.length == 2) {
                    // Nếu có một đối số thứ hai, mở GUI stats của người chơi có tên được chỉ định
                    Player targetPlayer = Bukkit.getPlayer(args[1]);
                    if (targetPlayer != null) {
                        PlayerGuiStats.openStatsGUI(player, targetPlayer);
                    } else {
                        player.sendMessage("Người chơi không tồn tại hoặc không trực tuyến!");
                    }
                    return true;
                } else {
                    player.sendMessage("Sử dụng: /rpg stats [tên_người_chơi]");
                    return true;
                }
            }



            if(args[0].equalsIgnoreCase("add")) {
                if(args.length < 4) {
                    player.sendMessage("Sử dụng: /rpg add <tên_người_chơi> <loại chỉ số> <giá_trị>");
                    return true;
                }

                String playerName = args[1];
                OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(playerName);
                String statType = args[2];
                int valueToAdd;

                try {
                    valueToAdd = Integer.parseInt(args[3]); // Giá trị để thêm vào chỉ số
                } catch (NumberFormatException e) {
                    player.sendMessage("Giá trị chỉ số không hợp lệ.");
                    return true;
                }
                UUID playerUUID = offlinePlayer.getUniqueId();
                // Xác định loại chỉ số và thêm vào tương ứng
                PlayerDataManager.addStat(playerUUID, statType, valueToAdd);

                player.sendMessage("Đã thêm " + valueToAdd + " điểm " + statType.toUpperCase() + " cho người chơi " + playerName);
                return true;
            }




            if (args[0].equalsIgnoreCase("updatecache")) {
                if (args.length < 2) {
                    player.sendMessage("Sử dụng: /rpg updatecache <tên_người_chơi>");
                    return true;
                }
                String cachePlayerName = args[1];
                Player cacheTargetPlayer = Bukkit.getPlayer(cachePlayerName);
                if (cacheTargetPlayer == null) {
                    player.sendMessage("Người chơi " + cachePlayerName + " không tồn tại hoặc không đang online.");
                    return true;
                }
                PlayerDataManager.savePlayerDatainCache(cacheTargetPlayer);
                // Lấy dữ liệu cache của người chơi đã cập nhật
                PlayerData cachedPlayerData = PlayerDataManager.getPlayerDataCache().get(cacheTargetPlayer.getUniqueId());
                int exp = cachedPlayerData.getEXP();
                int expRequiredForNextLevel = cachedPlayerData.getEXPRequiredForNextLevel();
                float expPercent = (float) exp / expRequiredForNextLevel;
                cacheTargetPlayer.setLevel(cachedPlayerData.getLEVEL());
                cacheTargetPlayer.setExp(expPercent);

                cacheTargetPlayer.setHealth(cachedPlayerData.getCURRENTMP());
                cacheTargetPlayer.setMaxHealth(cachedPlayerData.getMAXHP());

                if (cachedPlayerData != null) {
                    // Gửi tin nhắn chứa dữ liệu cache của người chơi
                    player.sendMessage("Dữ liệu cache của người chơi " + cachePlayerName + ": " + cachedPlayerData.toString());
                } else {
                    player.sendMessage("Không thể lấy dữ liệu cache của người chơi " + cachePlayerName);
                }
                return true;
            }


        }
        player.sendMessage("Lệnh không hợp lệ. Sử dụng /rpg help để xem danh sách các lệnh.");
        return true;
    }
}
