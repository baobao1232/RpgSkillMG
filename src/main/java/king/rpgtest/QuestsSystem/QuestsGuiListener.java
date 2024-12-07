package king.rpgtest.QuestsSystem;

import fr.skytasul.quests.api.QuestsAPI;
import fr.skytasul.quests.api.QuestsPlugin;
import fr.skytasul.quests.api.options.description.DescriptionSource;
import fr.skytasul.quests.api.players.PlayerAccount;
import fr.skytasul.quests.api.players.PlayersManager;
import fr.skytasul.quests.api.quests.Quest;
import fr.skytasul.quests.api.quests.branches.QuestBranch;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.*;

import java.util.HashMap;
import java.util.Map;

public class QuestsGuiListener implements Listener {
    public static Map<Player, Integer> taskMap = new HashMap<>();

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();

        // Chỉ xử lý khi người chơi đang tương tác với inventory của họ
        if (event.getView().getOriginalTitle().contains("Your Quests")) {
            event.setCancelled(true); // Ngăn chặn việc lấy vật phẩm từ GUI

            if (event.getCurrentItem() != null && event.getCurrentItem().getType() != Material.AIR) {
                ItemStack clickedItem = event.getCurrentItem();
                ItemMeta meta = clickedItem.getItemMeta();
                if (meta != null && meta.getDisplayName() != null) {
                    String questName = meta.getDisplayName();
                    player.sendMessage("Bạn đã click vào nhiệm vụ: " + questName);

                    // Kiểm tra click loại nào
                    ClickType clickType = event.getClick();

                    // Left click để đặt scoreboard cho nhiệm vụ
                    if (clickType == ClickType.LEFT) {
                        Quest quest = getQuestByName(questName);
                        if (quest != null) {
                            setScoreboardForQuest(player, quest);
                        } else {
                            player.sendMessage(ChatColor.RED + "Không tìm thấy nhiệm vụ!");
                        }
                        return;
                    }

                    // Shift + left click để xóa scoreboard
                    if (clickType == ClickType.SHIFT_LEFT) {
                        player.sendMessage("Bạn đã shift click để xóa scoreboard");
                        removeScoreboard(player);
                        return;
                    }

                    // Shift + right click để hủy nhiệm vụ và cập nhật GUI
                    if (clickType == ClickType.SHIFT_RIGHT) {
                        Quest quest = getQuestByName(questName);
                        if (quest != null) {
                            cancelQuest(player, quest);
                            player.closeInventory();
                            QuestsGui.openQuestGUI(player);
                        } else {
                            player.sendMessage(ChatColor.RED + "Không tìm thấy nhiệm vụ!");
                        }
                        return;
                    }
                }
            }
        }
    }


    private Quest getQuestByName(String questName) {
        return QuestsAPI.getAPI().getQuestsManager().getQuests().stream()
                .filter(quest -> quest.getName().equalsIgnoreCase(questName))
                .findFirst().orElse(null);
    }

    private void cancelQuest(Player player, Quest quest) {
        PlayerAccount playerAccount = PlayersManager.getPlayerAccount(player);
        if (playerAccount == null) {
            player.sendMessage("Could not retrieve your player account.");
            return;
        }

        if (quest.hasStarted(playerAccount)) {
            quest.cancelPlayer(playerAccount); // Cancel the quest for the player
            player.sendMessage(ChatColor.RED + "Quest '" + quest.getName() + "' has been canceled.");
        } else {
            player.sendMessage(ChatColor.RED + "You have not started this quest.");
        }
    }

    // Method to set scoreboard for a specific quest
    private void setScoreboardForQuest(Player player, Quest quest) {
        PlayerAccount playerAccount = PlayersManager.getPlayerAccount(player);
        if (playerAccount == null) {
            player.sendMessage("Could not retrieve your player account.");
            return;
        }

        // Get the current branch and its description
        QuestBranch currentBranch = quest.getBranchesManager().getPlayerBranch(playerAccount);
        if (currentBranch == null) {
            player.sendMessage(ChatColor.RED + "No branch found for this quest!");
            return;
        }

        String currentBranchDescription = currentBranch.getDescriptionLine(playerAccount, DescriptionSource.SCOREBOARD);

        // Create and set the scoreboard
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        if (manager == null) {
            player.sendMessage(ChatColor.RED + "Could not retrieve scoreboard manager.");
            return;
        }

        Scoreboard scoreboard = manager.getNewScoreboard();
        Objective objective = scoreboard.registerNewObjective("quest", "dummy", ChatColor.GOLD + "" + ChatColor.BOLD + "Theo dõi nhiệm vụ");
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        // Set lines with quest details
        Score questNameScore = objective.getScore(ChatColor.GREEN + "Tên: " + ChatColor.WHITE + quest.getName());
        questNameScore.setScore(4);

        Score progressScore = objective.getScore(ChatColor.GREEN + "Tiến trình: " + ChatColor.WHITE); // Initialize with empty progress
        progressScore.setScore(3);

        Score branchDescriptionScore = objective.getScore(ChatColor.WHITE + currentBranchDescription);
        branchDescriptionScore.setScore(2);

        Score descriptionScore = objective.getScore(ChatColor.GREEN + "Mô tả: " + ChatColor.WHITE + quest.getDescription());
        descriptionScore.setScore(1);

        // Update scoreboard every second
        updateScoreboard(player, quest, objective);

        player.setScoreboard(scoreboard); // Set the new scoreboard to the player
    }

    private void updateScoreboard(Player player, Quest quest, Objective objective) {
        BukkitRunnable task = new BukkitRunnable() {
            @Override
            public void run() {
                PlayerAccount playerAccount = PlayersManager.getPlayerAccount(player);
                if (playerAccount != null) {
                    QuestBranch currentBranch = quest.getBranchesManager().getPlayerBranch(playerAccount);
                    if (currentBranch != null) {
                        String progress = currentBranch.getDescriptionLine(playerAccount, DescriptionSource.SCOREBOARD);

                        // Xóa toàn bộ scoreboard trước khi cập nhật
                        Scoreboard scoreboard = player.getScoreboard();
                        for (String entry : scoreboard.getEntries()) {
                            scoreboard.resetScores(entry);
                        }

                        // Tạo lại các điểm số
                        objective.getScore(ChatColor.GREEN + "Tên: " + ChatColor.WHITE + quest.getName()).setScore(4);
                        objective.getScore(ChatColor.GREEN + "Tiến trình: " + ChatColor.WHITE).setScore(3);
                        objective.getScore(ChatColor.WHITE + progress).setScore(2);
                        objective.getScore(ChatColor.GREEN + "Mô tả: " + ChatColor.WHITE + quest.getDescription()).setScore(1);

                        player.setScoreboard(scoreboard); // Đảm bảo rằng scoreboard mới được áp dụng
                    } else {
                        // Xóa scoreboard nếu currentBranch null
                        Scoreboard scoreboard = player.getScoreboard();
                        scoreboard.clearSlot(DisplaySlot.SIDEBAR);
                        player.setScoreboard(scoreboard);
                        //player.sendMessage(ChatColor.RED + "Scoreboard removed!");
                        cancel();
                    }
                } else {
                    // Hủy task nếu không tìm thấy tài khoản người chơi (thường là người chơi đã đăng xuất)
                    cancel();
                    taskMap.remove(player);
                }
            }
        };

        // Chạy task mỗi giây (20 ticks)
        int taskId = task.runTaskTimer(QuestsPlugin.getPlugin(), 0L, 20L).getTaskId();
        taskMap.put(player, taskId); // Lưu task ID vào map để hủy sau này
    }

    public static void removeScoreboard(Player player) {
        // Lấy scoreboard hiện tại của người chơi
        Scoreboard currentScoreboard = player.getScoreboard();

        // Tạo scoreboard mới để xóa sidebar nhưng giữ lại các phần khác
        Scoreboard newScoreboard = Bukkit.getScoreboardManager().getNewScoreboard();

        // Chuyển tất cả các objectives từ scoreboard hiện tại sang scoreboard mới, ngoại trừ sidebar
        for (Objective objective : currentScoreboard.getObjectives()) {
            if (objective.getDisplaySlot() != DisplaySlot.SIDEBAR) {
                // Tạo objective mới với cùng tên và loại
                Objective newObjective = newScoreboard.registerNewObjective(objective.getName(), objective.getCriteria(), objective.getDisplayName());
                newObjective.setDisplaySlot(objective.getDisplaySlot());
            }
        }

        // Đặt scoreboard mới cho người chơi
        player.setScoreboard(newScoreboard);

        // Hủy task nếu có
        Integer taskId = taskMap.get(player);
        if (taskId != null) {
            Bukkit.getScheduler().cancelTask(taskId);
            taskMap.remove(player);
        }

        player.sendMessage(ChatColor.RED + "Scoreboard đã bị xóa!");
    }

}