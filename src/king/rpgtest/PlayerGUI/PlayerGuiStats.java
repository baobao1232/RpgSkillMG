package king.rpgtest.PlayerGUI;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PlayerGuiStats {

    public static void openStatsGUI(Player player, Player targetPlayer) {
        // Lấy dữ liệu của người chơi từ cache
        UUID targetUUID = targetPlayer.getUniqueId();
        if (PlayerDataManager.getPlayerDataCache().containsKey(targetUUID)) {
            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(targetUUID);

            // Tạo tiêu đề GUI với thông tin về tổng điểm
            String title = "Stats: " + targetPlayer.getName();

            // Tạo GUI
            Inventory gui = Bukkit.createInventory(player, 54, title);

            // Thêm item cho GUI
            addStatItem(gui, Material.PAPER, "Sức Mạnh", playerData.getStats().getSTR(), playerData.getStats().gettotalPoints(), 1);
            addStatItem(gui, Material.PAPER, "Phòng Thủ", playerData.getStats().getDEF(), playerData.getStats().gettotalPoints(), 10);
            addStatItem(gui, Material.PAPER, "Nhanh Nhẹn", playerData.getStats().getDEX(), playerData.getStats().gettotalPoints(), 19);
            addStatItem(gui, Material.PAPER, "Phép Thuật", playerData.getStats().getAP(), playerData.getStats().gettotalPoints(), 28);
            addStatItem(gui, Material.PAPER, "Máu", playerData.getStats().getHP(), playerData.getStats().gettotalPoints(), 37);
            addStatItem(gui, Material.PAPER, "Mana", playerData.getStats().getMP(), playerData.getStats().gettotalPoints(), 46);
            addStatItem(gui, Material.PAPER, "Tốc Độ", playerData.getStats().getSPD(), playerData.getStats().gettotalPoints(), 47);

            /// Thêm item "Chấp nhận" vào slot cuối cùng
            ItemStack acceptItem = new ItemStack(Material.EMERALD_BLOCK);
            ItemMeta acceptMeta = acceptItem.getItemMeta();
            if (acceptMeta != null) {
                acceptMeta.setDisplayName("Chấp nhận");
                List<String> acceptLore = new ArrayList<>();
                acceptLore.add("Click để chấp nhận");
                acceptMeta.setLore(acceptLore);
                acceptItem.setItemMeta(acceptMeta);
            }
            gui.setItem(53, acceptItem);

            // Mở GUI cho người chơi
            player.openInventory(gui);
        }
    }

    private static void addStatItem(Inventory gui, Material material, String name, int value, int totalPoints, int slot) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            List<String> lore = new ArrayList<>();
            lore.add(name + ": " + value);
            lore.add("Chuột trái để +1");
            lore.add("Chuột phải để -1");
            lore.add("Total Points: " + totalPoints); // Thêm dòng này để hiển thị totalPoints
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        // Thêm item vào GUI ở vị trí cụ thể
        gui.setItem(slot, item);
    }


}
