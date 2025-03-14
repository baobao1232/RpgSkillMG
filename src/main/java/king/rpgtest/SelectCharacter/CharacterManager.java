package king.rpgtest.SelectCharacter;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerData.CharacterData;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Map;

public class CharacterManager {
    public static final String SELECT_GUI_TITLE = ChatColor.GOLD + "Select Your Character";
    private static final int MAX_CHARACTERS = 5;

    public static void openCharacterGUI(Player player) {
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        if (playerData == null) return;

        Inventory gui = Bukkit.createInventory(null, 9, SELECT_GUI_TITLE);

        // Hiển thị danh sách nhân vật
        int slot = 0;
        for (Map.Entry<Integer, CharacterData> entry : playerData.getCharacters().entrySet()) {
            ItemStack characterItem = new ItemStack(Material.PLAYER_HEAD);
            ItemMeta meta = characterItem.getItemMeta();
            meta.setDisplayName(ChatColor.AQUA + entry.getValue().getNAME());
            meta.setLore(List.of(ChatColor.YELLOW + "Class: " + entry.getValue().getCLASS(),
                    ChatColor.GREEN + "Level: " + entry.getValue().getLEVEL()));
            characterItem.setItemMeta(meta);
            gui.setItem(slot++, characterItem);
        }

        // Nút tạo nhân vật mới nếu chưa đạt tối đa
        if (playerData.getCharacters().size() < MAX_CHARACTERS) {
            ItemStack createItem = new ItemStack(Material.NETHER_STAR);
            ItemMeta meta = createItem.getItemMeta();
            meta.setDisplayName(ChatColor.GREEN + "Create New Character");
            createItem.setItemMeta(meta);
            gui.setItem(8, createItem);
        }

        player.openInventory(gui);
    }
}
