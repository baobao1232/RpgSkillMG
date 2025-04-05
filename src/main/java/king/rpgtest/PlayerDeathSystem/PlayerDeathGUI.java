package king.rpgtest.PlayerDeathSystem;

import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Map;

public class PlayerDeathGUI {

    public static void openDeathInventory(Player player) {
        Inventory deathInventory = Bukkit.createInventory(null, 9, "Kho bia mộ"); // Số slot theo ý muốn

        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        Map<Integer, String> deathItems = playerData.getDeathInventory();

        // Duyệt qua các item trong deathInventory và thêm vào GUI
        for (Map.Entry<Integer, String> entry : deathItems.entrySet()) {
            int slot = entry.getKey(); // Vị trí của item trong inventory
            String modelIdStr = entry.getValue(); // Model ID lưu dưới dạng String

            try {
                int modelId = Integer.parseInt(modelIdStr); // Chuyển modelId từ String sang int

                ItemStack item = new ItemStack(Material.PAPER); // Sử dụng PAPER làm item hiển thị
                ItemMeta itemMeta = item.getItemMeta();

                if (itemMeta != null) {
                    itemMeta.setDisplayName("Costume #" + modelId); // Đặt tên item
                    itemMeta.setCustomModelData(modelId); // Đặt model ID
                    item.setItemMeta(itemMeta);
                }

                // Đặt item vào vị trí chính xác
                if (slot >= 0 && slot < deathInventory.getSize()) {
                    deathInventory.setItem(slot, item);
                }
            } catch (NumberFormatException e) {
                player.sendMessage("Lỗi: ModelID không hợp lệ (" + modelIdStr + ")");
            }
        }

        player.openInventory(deathInventory); // Mở GUI
    }


}
