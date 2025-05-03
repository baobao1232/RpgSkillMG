package king.rpgtest.SelectCharacter;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.*;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;

import java.util.*;

public class CharacterListener implements Listener {

    @EventHandler
    public void onClickGuiCharacter(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        UUID playerUUID = player.getUniqueId();

        if (!event.getView().getTitle().equals(CharacterManager.SELECT_GUI_TITLE)) return;
        event.setCancelled(true);

        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(playerUUID);
        if (playerData == null) {
            player.sendMessage(ChatColor.RED + "Lỗi: Không tìm thấy dữ liệu nhân vật.");
            return;
        }

        int slot = event.getSlot();
        boolean isShiftClick = event.isShiftClick();
        boolean isRightClick = event.isRightClick();
        boolean isLeftClick = event.isLeftClick();

        // ✅ Nếu chọn ô thứ 8 -> Tạo nhân vật mới
        if (slot == 8) {
            createNewCharacter(player, playerData);
            return;
        }

        // ✅ Nếu chọn nhân vật -> Chọn hoặc Xóa nhân vật
        if (slot < playerData.getCharacters().size()) {
            int selectedCharacterId = slot + 1;

            // 🚫 Nếu chọn nhân vật hiện tại, không làm gì cả
            if (selectedCharacterId == playerData.getLastCharacterSelect()) {
                player.sendMessage(ChatColor.YELLOW + "❌ Bạn đã chọn nhân vật này rồi!");
                return;
            }

            // 🚫 Ngăn chặn xóa nhân vật đang sử dụng ngay khi Shift + Right Click
            if (isShiftClick && isRightClick) {
                if (selectedCharacterId == playerData.getLastCharacterSelect()) {
                    player.sendMessage(ChatColor.RED + "❌ Bạn không thể xóa nhân vật đang sử dụng!");
                    return;
                }
                openDeleteConfirmationGUI(player, selectedCharacterId);
            } else if (isLeftClick) {
                selectCharacter(player, selectedCharacterId);
            }
        }
    }

    private void createNewCharacter(Player player, PlayerData playerData) {
        if (playerData.getCharacters().size() >= 5) {
            player.sendMessage(ChatColor.RED + "Bạn đã đạt số lượng nhân vật tối đa.");
            return;
        }

        int newId = playerData.getCharacters().size() + 1;
        Stats defaultStats = new Stats(1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0);
        Location spawnLocation = Bukkit.getWorld("maprework").getSpawnLocation();
        String defaultInvBase64 = InventoryUtils.toBase64(player.getInventory());

        CharacterData newCharacter = new CharacterData(
                player.getName(), "NEWBIE", new ArrayList<>(), 1, 0, 100, defaultStats,
                new HashMap<>(), 10, 5, 10, 5, new HashMap<>(), new HashMap<>(), 0, 100, spawnLocation, defaultInvBase64
        );

        playerData.getCharacters().put(newId, newCharacter);
        player.sendMessage(ChatColor.GREEN + "Nhân vật mới đã được tạo!");
        CharacterManager.openCharacterGUI(player);
    }

    private void selectCharacter(Player player, int characterId) {
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        if (playerData == null) return;

        int currentCharacterId = playerData.getLastCharacterSelect();

        // ✅ Lưu trạng thái nhân vật hiện tại trước khi đổi
        if (playerData.getCharacters().containsKey(currentCharacterId)) {
            CharacterData currentCharacter = playerData.getCharacters().get(currentCharacterId);
            if (currentCharacter != null) {
                currentCharacter.setLocation(player.getLocation());
                currentCharacter.setInventoryBase64(InventoryUtils.toBase64(player.getInventory()));
                currentCharacter.setCURRENTHP((int) player.getHealth()); // ✅ Lưu HP hiện tại
                currentCharacter.setCURRENTMP(player.getFoodLevel());   // ✅ Lưu MP (có thể đổi cách lưu)
            }
        }

        // ✅ Chuyển sang nhân vật mới
        playerData.setLastCharacterSelect(characterId);
        PlayerDataManager.savePlayerData(playerData, currentCharacterId);
        PlayerDataManager.loadPlayerData(player);

        CharacterData characterData = playerData.getCharacters().get(characterId);
        if (characterData != null) {
            player.setLevel(characterData.getLEVEL());
            player.setExp((float) characterData.getEXP() / characterData.getEXP_REQUIRED_FOR_NEXT_LEVEL());

            // ✅ Đặt HP & MP từ nhân vật mới
            player.setHealth(Math.min(characterData.getCURRENTHP(), player.getMaxHealth()));
            player.setFoodLevel(characterData.getCURRENTMP());
        }

        player.sendMessage(ChatColor.YELLOW + "Bạn đã chọn nhân vật mới!");
        player.closeInventory();
    }

    private void openDeleteConfirmationGUI(Player player, int characterId) {
        Inventory confirmGUI = Bukkit.createInventory(null, 9, ChatColor.RED + "Xác nhận xóa?");

        ItemStack confirmItem = new ItemStack(Material.GREEN_WOOL);
        ItemMeta confirmMeta = confirmItem.getItemMeta();
        confirmMeta.setDisplayName(ChatColor.GREEN + "✔ Đồng ý");
        confirmItem.setItemMeta(confirmMeta);
        confirmGUI.setItem(3, confirmItem);

        ItemStack cancelItem = new ItemStack(Material.RED_WOOL);
        ItemMeta cancelMeta = cancelItem.getItemMeta();
        cancelMeta.setDisplayName(ChatColor.RED + "✖ Hủy");
        cancelItem.setItemMeta(cancelMeta);
        confirmGUI.setItem(5, cancelItem);

        player.openInventory(confirmGUI);
        player.setMetadata("delete_character", new FixedMetadataValue(Main.getPlugin(), characterId));
    }

    @EventHandler
    public void onConfirmDelete(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();

        if (!ChatColor.stripColor(event.getView().getTitle()).equals("Xác nhận xóa?")) return;
        event.setCancelled(true);

        int slot = event.getSlot();
        if (player.hasMetadata("delete_character")) {
            int characterId = player.getMetadata("delete_character").get(0).asInt();
            player.removeMetadata("delete_character", Main.getPlugin());

            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
            if (playerData == null || !playerData.getCharacters().containsKey(characterId)) {
                player.sendMessage(ChatColor.RED + "Lỗi: Không tìm thấy nhân vật.");
                return;
            }

            if (slot == 3) { // ✔ Đồng ý
                playerData.getCharacters().remove(characterId);
                player.sendMessage(ChatColor.GREEN + "Nhân vật đã bị xóa!");
                CharacterManager.openCharacterGUI(player);
            } else if (slot == 5) { // ✖ Hủy
                player.sendMessage(ChatColor.YELLOW + "Đã hủy xóa nhân vật.");
                CharacterManager.openCharacterGUI(player);
            }
        }
    }
}
