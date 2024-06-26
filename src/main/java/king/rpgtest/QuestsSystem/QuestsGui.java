package king.rpgtest.QuestsSystem;

import fr.skytasul.quests.api.QuestsAPI;
import fr.skytasul.quests.api.options.description.DescriptionSource;
import fr.skytasul.quests.api.players.PlayerAccount;
import fr.skytasul.quests.api.players.PlayersManager;
import fr.skytasul.quests.api.quests.Quest;
import fr.skytasul.quests.api.quests.branches.QuestBranch;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class QuestsGui {
    public static void openQuestGUI(Player player) {
        PlayerAccount playerAccount = PlayersManager.getPlayerAccount(player);
        if (playerAccount == null) {
            player.sendMessage("Could not retrieve your player account.");
            return;
        }

        // Get the list of quests started by the player
        List<Quest> quests = QuestsAPI.getAPI().getQuestsManager().getQuestsStarted(playerAccount);

        // Create a GUI inventory with a size of 27 slots and a custom title
        Inventory gui = Bukkit.createInventory(null, 27, "Your Quests");

        // Loop through each quest and add an item to the GUI
        for (Quest quest : quests) {
            ItemStack questItem = new ItemStack(Material.PAPER); // Choose an appropriate item
            ItemMeta meta = questItem.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(quest.getName());

                // Check if the quest is in progress
                if (quest.hasStarted(playerAccount)) {
                    QuestBranch currentBranch = quest.getBranchesManager().getPlayerBranch(playerAccount);
                    if (currentBranch != null) {
                        String currentBranchDescription = currentBranch.getDescriptionLine(playerAccount, DescriptionSource.MENU);
                        String questDescription = quest.getDescription();
                        // Prepare lore
                        List<String> lore = new ArrayList<>();
                        lore.add(questDescription);
                        lore.add("");
                        lore.add("Left click to bind quest");
                        lore.add("Shift + left click to unbind");
                        lore.add("Shift + right click to delete quest");

                        meta.setLore(lore);
                    } else {
                        // Handle case where currentBranch is null (optional)
                        meta.setLore(List.of("Status: In Progress", "", "No description available"));
                    }
                } else {
                    // Quest is not in progress
                    meta.setLore(List.of("Status: Not Started"));
                }

                questItem.setItemMeta(meta);
            }
            gui.addItem(questItem);
        }

        // Open the GUI for the player
        player.openInventory(gui);
    }

}
