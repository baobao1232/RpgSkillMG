package king.rpgtest.SkillSystem;

import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class SkillLore {
    public static ItemStack addLore(ItemStack item, String skillName) {
        if (item != null && item.hasItemMeta()) {
            ItemMeta meta = item.getItemMeta();
            List<String> lore = new ArrayList<>();

            // Kiểm tra tên kỹ năng và thiết lập lore tương ứng
            if (skillName.equals("Xiên Liên")) {
                lore.add("Lore 1 for Xiên Liên");
                lore.add("Lore 2 for Xiên Liên");
            } else if (skillName.equals("Đâm Liên Chớp")) {
                lore.add("Lore 1 for đâm");
                lore.add("Lore 2 for đâm");
            }
            // Thiết lập lore cho item
            meta.setLore(lore);
            item.setItemMeta(meta);
            // Ghi log để kiểm tra
            Bukkit.getLogger().info("Lore added to item: " + item.toString());
            // Trả về ItemStack đã được thiết lập lore
            return item;
        }
        // Trả về item không được thay đổi nếu không có ItemMeta
        return item;
    }
}

