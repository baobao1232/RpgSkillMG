package king.rpgtest;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class SkillGui {

    public static Inventory createSkillGui(Player player, List<Skill> skillsList, String title) {
        Inventory gui = Bukkit.createInventory(player, 54, title);

        int slot = 0;
        for (Skill skill : skillsList) {
            ItemStack skillItem = createSkillItem(skill.getName());
            gui.setItem(slot, skillItem);
            slot++;
        }

        // Thêm một item vào slot cuối cùng
        ItemStack clearHotbarItem = createClearHotbarItem();
        gui.setItem(53, clearHotbarItem);

        return gui;
    }

    private static ItemStack createSkillItem(String name) {
        ItemStack item = new ItemStack(Material.PAPER); // Sử dụng loại Material phù hợp
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName(name);
        item.setItemMeta(meta);
        return item;
    }

    private static ItemStack createClearHotbarItem() {
        ItemStack item = new ItemStack(Material.REDSTONE_BLOCK); // Sử dụng loại Material phù hợp
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("Clear Hotbar");
        item.setItemMeta(meta);
        return item;
    }

    public static void updateSkillGui(Player player, List<Skill> skillsList, String title) {
        Inventory gui = createSkillGui(player, skillsList, title);
        player.openInventory(gui);
    }
}
