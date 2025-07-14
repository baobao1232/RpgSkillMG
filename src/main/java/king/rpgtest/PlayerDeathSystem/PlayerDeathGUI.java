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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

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

    public static Inventory DeathRecoveryGUI(UUID playerId) {
        Inventory gui = Bukkit.createInventory(null, 9, "Chuộc lại EXP");

        int lostExp = PlayerDeathListener.deathExpMap.getOrDefault(playerId, 0);
        int halfExp = lostExp / 2;

        // --- Option 1: Trả tiền chuộc 50% ---
        ItemStack moneyOption = new ItemStack(Material.GOLD_INGOT);
        ItemMeta mMeta = moneyOption.getItemMeta();
        mMeta.setDisplayName("§6Trả tiền để chuộc 50% EXP");

        List<String> moneyLore = new ArrayList<>();
        moneyLore.add("§7Bạn sẽ nhận lại: §e" + halfExp + " EXP");
        moneyLore.add("§7Chi phí dự kiến: §6200 tiền");
        mMeta.setLore(moneyLore);
        moneyOption.setItemMeta(mMeta);

        // --- Option 2: Trả điểm chuộc 100% ---
        ItemStack pointOption = new ItemStack(Material.EXPERIENCE_BOTTLE);
        ItemMeta pMeta = pointOption.getItemMeta();
        pMeta.setDisplayName("§aTrả điểm để chuộc 100% EXP");

        List<String> pointLore = new ArrayList<>();
        pointLore.add("§7Bạn sẽ nhận lại: §a" + lostExp + " EXP");
        pointLore.add("§7Chi phí dự kiến: §b" + (lostExp / 10) + " điểm");
        pMeta.setLore(pointLore);
        pointOption.setItemMeta(pMeta);

        gui.setItem(3, moneyOption);
        gui.setItem(5, pointOption);
        return gui;
    }

}
