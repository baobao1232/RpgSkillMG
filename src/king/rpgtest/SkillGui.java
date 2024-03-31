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

import java.util.ArrayList;
import java.util.List;

public class SkillGui {

    public static Inventory createSkillGui(Player player, List<Skill> skillsList, String title) {
        Inventory gui = Bukkit.createInventory(player, 54, title);

        int slot = 0;

        for (Skill skill : skillsList) {
            //player.sendMessage("Class cua ban la " + skill.getClassPermission());
            if(player.hasPermission(skill.getClassPermission())){
                ItemStack skillItem = createSkillItem(skill.getName());
                gui.setItem(slot, skillItem);
                slot++;
            }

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

    public static Inventory createClassSelectionGui() {
        Inventory gui = Bukkit.createInventory(null, 9, "Chọn Class");

        ItemStack hiepkhachItem = createClassItem("Hiệp Khách");
        ItemStack PhapsunguyentoItem = createClassItem("Pháp Sư Nguyên Tố");

        gui.setItem(3, hiepkhachItem);
        gui.setItem(5, PhapsunguyentoItem);

        return gui;
    }

    private static ItemStack createClassItem(String className) {
        ItemStack item;
        if (className.equals("Hiệp Khách")) {
            item = new ItemStack(Material.DIAMOND_SWORD);
        } else if (className.equals("Pháp Sư Nguyên Tố")) {
            item = new ItemStack(Material.BLAZE_ROD);
        } else {
            item = new ItemStack(Material.STONE);
        }

        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(className);
        List<String> lore = new ArrayList<>();
        // Thêm thông tin về class vào đây nếu cần
        lore.add("Thông tin về " + className);
        meta.setLore(lore);

        item.setItemMeta(meta);
        return item;
    }
}
