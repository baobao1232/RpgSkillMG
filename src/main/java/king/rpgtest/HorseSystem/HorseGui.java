package king.rpgtest.HorseSystem;

import io.lumine.mythic.api.mobs.MythicMob;
import io.lumine.mythic.bukkit.MythicBukkit;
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
import java.util.Optional;

public class HorseGui {

    public static void openHorseGUI(Player player) {
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        if (playerData == null) {
            player.sendMessage("Không tìm thấy dữ liệu nhân vật!");
            return;
        }

        List<String> horseList = playerData.getHorseInventory();
        Inventory gui = Bukkit.createInventory(null, 27, "HorseInventory");

        for (String horseKey : horseList) {
            Optional<MythicMob> optionalMob = MythicBukkit.inst().getMobManager().getMythicMob(horseKey);
            if (optionalMob.isEmpty()) continue;

            MythicMob mythicMob = optionalMob.get();

            // Lấy display name nếu có
            String displayName = mythicMob.getDisplayName() != null
                    ? mythicMob.getDisplayName().toString()
                    : horseKey;

            // Tạo item (dùng SADDLE làm icon ngựa, có thể tùy chỉnh sau)
            ItemStack item = new ItemStack(Material.SADDLE);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setDisplayName("§a🐎 " + displayName);
                List<String> lore = new ArrayList<>();
                lore.add("§7ID: " + horseKey);
                lore.add("§eNhấn để triệu hồi!");
                meta.setLore(lore);
                item.setItemMeta(meta);
            }

            gui.addItem(item);
        }

        player.openInventory(gui);
    }

}
