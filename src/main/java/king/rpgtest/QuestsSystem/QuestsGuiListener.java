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
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.*;

import java.util.HashMap;
import java.util.Map;

public class QuestsGuiListener implements Listener {
    private Map<Player, Integer> taskMap = new HashMap<>();

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        // Handle clicks in the GUI here
        if (event.getView().getTitle().contains("Your Quests")) {
            event.setCancelled(true); // Prevent taking items from the GUI
            if (event.getCurrentItem() != null && event.getCurrentItem().getType() != Material.AIR) {
                Player player = (Player) event.getWhoClicked();
                ItemStack clickedItem = event.getCurrentItem();
                ItemMeta meta = clickedItem.getItemMeta();
                if (meta != null && meta.getDisplayName() != null) {
                    String questName = meta.getDisplayName();
                    player.sendMessage("You clicked on the quest: " + questName);

                    // Left click to set scoreboard for the quest
                    if (event.isLeftClick()) {
                        Quest quest = getQuestByName(questName);
                        if (quest != null) {
                            setScoreboardForQuest(player, quest);
                        } else {
                            player.sendMessage(ChatColor.RED + "Quest not found!");
                        }
                        return;
                    }

                    // Shift + left click to remove scoreboard
                    if (event.isShiftClick() && event.isLeftClick()) {
                        Scoreboard scoreboard = player.getScoreboard();
                        scoreboard.clearSlot(DisplaySlot.SIDEBAR); // Clear the scoreboard
                        player.setScoreboard(scoreboard);
                        player.sendMessage(ChatColor.RED + "Scoreboard removed!");
                        return;
                    }

                    // Shift + right click to cancel quest and update GUI
                    if (event.isShiftClick() && event.isRightClick()) {
                        Quest quest = getQuestByName(questName);
                        if (quest != null) {
                            cancelQuest(player, quest);
                            player.closeInventory();
                            QuestsGui.openQuestGUI(player);
                        } else {
                            player.sendMessage(ChatColor.RED + "Quest not found!");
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

                        // Check if the score already exists
                        Score score = objective.getScore(ChatColor.WHITE + progress);
                        if (score.isScoreSet()) {
                            // Update existing score
                            score.setScore(3);
                        } else {
                            // Add new score
                            score.setScore(3);
                        }
                    } else {
                        Scoreboard scoreboard = player.getScoreboard();
                        scoreboard.clearSlot(DisplaySlot.SIDEBAR); // Clear the scoreboard
                        player.setScoreboard(scoreboard);
                        player.sendMessage(ChatColor.RED + "Scoreboard removed!");
                    }
                } else {
                    // Cancel the task if player account is not found (usually player logged out)
                    cancel();
                    taskMap.remove(player);
                }
            }
        };

        // Run the task every second (20 ticks)
        int taskId = task.runTaskTimer(QuestsPlugin.getPlugin(), 0L, 20L).getTaskId();
        taskMap.put(player, taskId); // Store task ID in map for cancellation later
    }


}