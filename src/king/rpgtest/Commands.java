package king.rpgtest;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerGUI.PlayerGuiStats;
import king.rpgtest.SkillSystem.SkillGui;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

public class Commands implements CommandExecutor {
    private final SkillManager skillManager;

    public Commands(SkillManager skillManager) {
        this.skillManager = skillManager;
    }

    String titleMessage = "§6RPG > §r";

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Hãy sử dụng lệnh trong trò chơi.");
            return true;
        }

        Player player = (Player) sender;

        if (cmd.getName().equalsIgnoreCase("rpg")) {
            if (args.length == 0) {
                player.sendMessage(titleMessage + "Vui lòng nhập một lệnh. Sử dụng /rpg help để xem danh sách các lệnh.");
                return true;
            }

            if (args[0].equalsIgnoreCase("help")) {
                player.sendMessage("§b===== §6[RPG Plugin] §b=====");
                player.sendMessage("§7Danh sách các lệnh:");
                player.sendMessage("§b/rpg skills: §7Mở GUI hiển thị kỹ năng.");
                player.sendMessage("§b/rpg class: §7Mở GUI để chọn lớp nhân vật.");
                player.sendMessage("§b/rpg saveallcache: §7Lưu toàn bộ dữ liệu người chơi vào tệp JSON.");
                player.sendMessage("§b/rpg removeallcache: §7Xoá toàn bộ cache người chơi đang online.");
                player.sendMessage("§b/rpg showstats: §7Hiển thị thống kê thông tin.");
                player.sendMessage("§b/rpg stats [tên_người_chơi]: §7Hiển thị thông tin chỉ số của người chơi. Nếu không có tên người chơi được chỉ định, sẽ hiển thị thông tin của chính bạn.");
                player.sendMessage("§b/rpg add <tên_người_chơi> <loại_chỉ_số> <giá_trị>: §7Thêm giá trị chỉ số cho người chơi.");
                player.sendMessage("§b/rpg reset <tên_người_chơi>: §7Reset stats của player về mặc định.");
                player.sendMessage("§b/rpg updatecache <tên_người_chơi>: §7Cập nhật cache cho người chơi cụ thể.");
                player.sendMessage("§b==========================");
                return true;
            }


            if (args[0].equalsIgnoreCase("skills")) {
                PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
                if (playerData == null) {
                    player.sendMessage("Không có dữ liệu kỹ năng cho bạn. Hãy kiểm tra lại sau.");
                    return true;
                } else {
                    player.openInventory(SkillGui.createSkillGui(player, skillManager.getSkillsList(), "Kỹ năng"));
                    return true;
                }
            }
            if (args[0].equalsIgnoreCase("level")) {
                if (args.length < 3) {
                    player.sendMessage("Vui lòng sử dụng đúng lệnh /rpg level <tên player> <level>");
                    return true;
                }

                String playerName = args[1];
                int level;
                try {
                    level = Integer.parseInt(args[2]);
                } catch (NumberFormatException e) {
                    player.sendMessage("Vui lòng nhập một số nguyên cho cấp độ.");
                    return true;
                }

                OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(playerName);
                if (offlinePlayer != null && offlinePlayer.hasPlayedBefore() && offlinePlayer.isOnline()) {
                    if (level >= 0) {
                        offlinePlayer.getPlayer().setLevel(level);
                        player.sendMessage("Đã cập nhật cấp độ cho " + playerName + " thành " + level);
                    } else {
                        player.sendMessage("Cấp độ phải lớn hơn hoặc bằng 0.");
                    }
                } else {
                    player.sendMessage("Không tìm thấy người chơi có tên là " + playerName + " hoặc họ không đang trực tuyến.");
                }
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
                player.sendMessage(titleMessage + "Đã xoá all player cache đang online");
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
                        player.sendMessage(titleMessage + "Người chơi không tồn tại hoặc không trực tuyến!");
                    }
                    return true;
                } else {
                    player.sendMessage(titleMessage + "Sử dụng: /rpg stats [tên_người_chơi]");
                    return true;
                }
            }



            if(args[0].equalsIgnoreCase("add")) {
                if(args.length < 4) {
                    player.sendMessage(titleMessage + "Sử dụng: /rpg add <tên_người_chơi> <loại chỉ số> <giá_trị>");
                    return true;
                }

                String playerName = args[1];
                OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(playerName);
                String statType = args[2];
                int valueToAdd;

                try {
                    valueToAdd = Integer.parseInt(args[3]); // Giá trị để thêm vào chỉ số
                } catch (NumberFormatException e) {
                    player.sendMessage(titleMessage + "Giá trị chỉ số không hợp lệ.");
                    return true;
                }
                UUID playerUUID = offlinePlayer.getUniqueId();
                // Xác định loại chỉ số và thêm vào tương ứng
                PlayerDataManager.addStat(playerUUID, statType, valueToAdd);
                player.setTotalExperience(0);

                player.sendMessage(titleMessage+ "Đã thêm " + valueToAdd + " điểm " + statType.toUpperCase() + " cho người chơi " + playerName);
                return true;
            }

            if (args[0].equalsIgnoreCase("reset")) {
                if (args.length < 2) {
                    player.sendMessage(titleMessage + "Sử dụng: /rpg reset <tên_người_chơi>");
                    return true;
                }
                String resetPlayerName = args[1];
                OfflinePlayer resetOfflinePlayer = Bukkit.getOfflinePlayer(resetPlayerName);
                UUID resetPlayerUUID = resetOfflinePlayer.getUniqueId();

                // Reset stats của người chơi
                PlayerDataManager.resetPlayerStats(resetPlayerUUID, player);
                Player playerLvE = Bukkit.getPlayer(resetPlayerUUID);
                playerLvE.setLevel(1);
                playerLvE.setExp(0);
                playerLvE.setHealth(10);
                playerLvE.setMaxHealth(10);
                playerLvE.setWalkSpeed(0.2f);
                player.sendMessage(titleMessage + "Đã reset stats của người chơi " + resetPlayerName + " về mặc định.");
                return true;
            }

            if (args[0].equalsIgnoreCase("load")) {
                if (args.length < 2) {
                    player.sendMessage(titleMessage + "Sử dụng: /rpg load <tên_người_chơi>");
                    return true;
                }
                String playerName = args[1];
                Player targetPlayer = Bukkit.getPlayer(playerName); // Lấy Player từ tên người chơi
                if (targetPlayer == null) {
                    player.sendMessage(titleMessage + "Người chơi " + playerName + " không tồn tại hoặc không đang trực tuyến.");
                    return true;
                }
                PlayerDataManager.loadPlayerData(targetPlayer); // Load dữ liệu người chơi vào cache
                player.sendMessage(titleMessage + "Đã load dữ liệu của người chơi " + playerName + " vào cache.");
                return true;
            }


            if (args[0].equalsIgnoreCase("updatecache")) {
                if (args.length < 2) {
                    player.sendMessage(titleMessage + "Sử dụng: /rpg updatecache <tên_người_chơi>");
                    return true;
                }
                String cachePlayerName = args[1];
                Player cacheTargetPlayer = Bukkit.getPlayer(cachePlayerName);
                if (cacheTargetPlayer == null) {
                    player.sendMessage(titleMessage + "Người chơi " + cachePlayerName + " không tồn tại hoặc không đang online.");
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
                    player.sendMessage(titleMessage + "Dữ liệu cache của người chơi " + cachePlayerName + ": " + cachedPlayerData.toString());
                } else {
                    player.sendMessage(titleMessage+ "Không thể lấy dữ liệu cache của người chơi " + cachePlayerName);
                }
                return true;
            }


        }
        player.sendMessage(titleMessage + "Lệnh không hợp lệ. Sử dụng /rpg help để xem danh sách các lệnh.");
        return true;
    }

}
