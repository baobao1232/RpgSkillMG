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
        Inventory deathInventory = Bukkit.createInventory(null, 9, "Kho bia mộ"); // Thay đổi số slot theo ý muốn

        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        Map<Integer, String> deathItems = playerData.getDeathInventory();

        // Duyệt qua các item trong deathInventory và thêm chúng vào GUI
        for (Map.Entry<Integer, String> entry : deathItems.entrySet()) {
            int modelDataId = entry.getKey(); // Model data ID
            String itemName = entry.getValue(); // Tên item

            ItemStack item = new ItemStack(Material.PAPER); // Sử dụng PAPER làm mặc định
            ItemMeta itemMeta = item.getItemMeta();

            if (itemMeta != null) {
                itemMeta.setDisplayName(itemName); // Thiết lập tên item
                itemMeta.setCustomModelData(modelDataId); // Thiết lập model data ID
                item.setItemMeta(itemMeta);
            }

            // Thêm item vào inventory (chỉ thêm vào slot hợp lệ)
            if (deathInventory.firstEmpty() != -1) {
                deathInventory.addItem(item);
            }
        }

        player.openInventory(deathInventory); // Mở GUI cho người chơi
    }

}
