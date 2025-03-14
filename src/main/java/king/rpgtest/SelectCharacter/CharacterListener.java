package king.rpgtest.SelectCharacter;

import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerData.Stats;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

import java.util.*;

public class CharacterListener implements Listener {
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        UUID playerUUID = player.getUniqueId();
        if (!event.getView().getTitle().equals(CharacterManager.SELECT_GUI_TITLE)) return;
        event.setCancelled(true);

        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(playerUUID);
        if (playerData == null) return;

        int slot = event.getSlot();
        if (slot == 8) { // Tạo nhân vật mới
            if (playerData.getCharacters().size() >= 5) {
                player.sendMessage(ChatColor.RED + "You have reached the maximum number of characters.");
                return;
            }
            int newId = playerData.getCharacters().size() + 1;
            Stats defaultStats = new Stats(1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0); // Stats mặc định
            int defaultMAXHP = defaultStats.getHP() * 10;
            int defaultMAXMP = defaultStats.getMP() * 5;

            // Tạo một đối tượng Map để lưu trữ thông tin về kỹ năng
            Map<Integer, String> defaultSlotSkills = new HashMap<>();
            defaultSlotSkills.put(45, "");
            defaultSlotSkills.put(46, "");
            defaultSlotSkills.put(47, "");
            defaultSlotSkills.put(48, "");
            defaultSlotSkills.put(49, "");
            defaultSlotSkills.put(50, "");

            List<String> defaultFriendsList = new ArrayList<>();
            defaultFriendsList.add("KingCiC");
            List<String> defaultSubCLASS = new ArrayList<>();

            // Tạo CharacterData với stats mặc định
            CharacterData newCharacter = new CharacterData(
                    "DefaultCharacter", "NEWBIE", defaultSubCLASS, 1, 0, 100, defaultStats, defaultSlotSkills,
                    defaultMAXHP, defaultMAXMP, defaultMAXHP, defaultMAXMP, new HashMap<>(), new HashMap<>(), 0);

            playerData.getCharacters().put(newId, newCharacter);
            player.sendMessage(ChatColor.GREEN + "New character created!");
            CharacterManager.openCharacterGUI(player);
        } else if (slot < playerData.getCharacters().size()) { // Chọn nhân vật
            playerData.setLastCharacterSelect(slot + 1);
            CharacterData selectedCharacter = playerData.getCharacters().get(slot + 1);

            // Cập nhật level và thanh EXP
            player.setLevel(selectedCharacter.getLEVEL());
            player.setExp((float) selectedCharacter.getEXP() / selectedCharacter.getEXP_REQUIRED_FOR_NEXT_LEVEL());

            player.sendMessage(ChatColor.YELLOW + "You have selected " + selectedCharacter.getNAME());
            player.closeInventory();
        }
    }
}