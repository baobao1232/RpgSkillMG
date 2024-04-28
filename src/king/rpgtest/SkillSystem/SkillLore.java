package king.rpgtest.SkillSystem;

import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SkillLore {
    private static final Map<String, String[]> skillInfoMap = new HashMap<>();

    static {
        // Thêm thông tin về các kỹ năng vào map
        skillInfoMap.put("Xiên Liên", new String[]{"Damage", "Cooldown", "Mana"});
        skillInfoMap.put("Đâm Liên Chớp", new String[]{"Damage", "Cooldown", "Mana"});
        // Thêm thông tin về các kỹ năng khác nếu cần
    }

    public static ItemStack addLore(ItemStack item, String skillName, int damage, int cooldown, int mana) {
        if (item != null && item.hasItemMeta()) {
            ItemMeta meta = item.getItemMeta();
            List<String> lore = new ArrayList<>();

            // Lấy thông tin về kỹ năng từ map
            String[] skillInfo = skillInfoMap.get(skillName);

            // Kiểm tra xem kỹ năng có tồn tại trong map không
            if (skillInfo != null) {
                // Thêm thông tin vào lore cho mỗi thuộc tính của kỹ năng
                for (int i = 0; i < skillInfo.length; i++) {
                    if (skillInfo[i].equals("Damage")) {
                        lore.add("Damage: " + damage);
                    } else if (skillInfo[i].equals("Cooldown")) {
                        lore.add("Cooldown: " + cooldown + " seconds");
                    } else if (skillInfo[i].equals("Mana")) {
                        lore.add("Mana: " + mana);
                    }
                }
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

