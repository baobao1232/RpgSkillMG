package king.rpgtest.PlayerGUI;

import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerData.PlayerTopEntry;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PlayerTopGui {

    private static final long CACHE_DURATION = 5 * 60 * 1000; // 5 phút
    private static List<PlayerTopEntry> cachedTop10 = new ArrayList<>();
    private static long lastUpdateTime = 0;

    public static void openTopGui(Player viewer) {
        long now = System.currentTimeMillis();
        if (now - lastUpdateTime > CACHE_DURATION) {
            // Cập nhật cache async
            Bukkit.getScheduler().runTaskAsynchronously(Main.getPlugin(), () -> {
                List<PlayerTopEntry> entries = new ArrayList<>();
                for (PlayerData pd : PlayerDataManager.getAllPlayerData()) {
                    int id = pd.getLastCharacterSelect();
                    CharacterData cd = pd.getCharacters().get(id);
                    if (cd != null) {
                        String className = cd.getCLASS(); // giả sử có method này
                        String classConvert = ItemManager.convertTypeToLore(className);
                        entries.add(new PlayerTopEntry(pd.getName(), cd.getLEVEL(), pd.getUUID(), classConvert));
                    }
                }
                Collections.sort(entries);
                cachedTop10 = entries.subList(0, Math.min(10, entries.size()));
                lastUpdateTime = now;

                openGuiSync(viewer);
            });
        } else {
            openGuiSync(viewer);
        }
    }

    private static void openGuiSync(Player viewer) {
        Bukkit.getScheduler().runTask(Main.getPlugin(), () -> {
            Inventory inv = Bukkit.createInventory(null, 27, "Top 10 Players");
            for (int i = 0; i < cachedTop10.size(); i++) {
                PlayerTopEntry entry = cachedTop10.get(i);
                ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
                SkullMeta meta = (SkullMeta) skull.getItemMeta();

                // Lấy thêm className từ entry (cần bổ sung className trong PlayerTopEntry)
                String className = entry.getClassName(); // phải thêm field này trong PlayerTopEntry

                meta.setDisplayName("§e#" + (i + 1) + ". " + entry.getName());
                meta.setLore(List.of(
                        "§7Class: " + className,
                        "§7Level: " + entry.getLevel()
                ));
                meta.setOwningPlayer(Bukkit.getOfflinePlayer(entry.getUuid()));
                skull.setItemMeta(meta);
                inv.setItem(i, skull);
            }
            viewer.openInventory(inv);
        });
    }

}
