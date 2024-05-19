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
        // BACTHAYPHAOSUNG
        skillInfoMap.put("Bạt Kích", new String[]{"Damage", "Cooldown", "Mana"});
        //HIEPKHACH
        skillInfoMap.put("Xiên Liên", new String[]{"Damage", "Cooldown", "Mana"});
        skillInfoMap.put("Đâm Liên Chớp", new String[]{"Damage", "Cooldown", "Mana"});
        skillInfoMap.put("Ngân Quang Lạc Nhẫn", new String[]{"Damage", "Cooldown", "Mana"});
        //PHAPSUNGUYENTO
        skillInfoMap.put("Vòng Quang Điện", new String[]{"Damage", "Cooldown", "Mana"});
        skillInfoMap.put("Băng Sương Tuyết Cầu", new String[]{"Damage", "Cooldown", "Mana"});
        skillInfoMap.put("Hoả Diễm Bạo Đạn", new String[]{"Damage", "Cooldown", "Mana"});
        skillInfoMap.put("Ám Dạ Phi Ảnh", new String[]{"Damage", "Cooldown", "Mana"});
        // Thêm thông tin về các kỹ năng khác nếu cần
    }

    public static ItemStack addLore(ItemStack item, String skillName, int damage, int cooldown, int mana, int levelRequired) {
        if (item != null && item.hasItemMeta()) {
            ItemMeta meta = item.getItemMeta();
            List<String> lore = new ArrayList<>();

            String[] skillInfo = skillInfoMap.get(skillName);
            if (skillName.equals("Xiên Liên")) {
                lore.add("Đây là kỹ năng Xiên Liên!");
            }

            if (skillInfo != null) {
                for (int i = 0; i < skillInfo.length; i++) {
                    if (skillInfo[i].equals("Damage")) {
                        lore.add("Sát thương: " + damage);
                    } else if (skillInfo[i].equals("Cooldown")) {
                        lore.add("Hồi chiêu: " + cooldown + " seconds");
                    } else if (skillInfo[i].equals("Mana")) {
                        lore.add("Mana: " + mana);
                    }
                }
            }

            // Thêm thông tin về level required vào lore
            lore.add("Level required: " + levelRequired);

            meta.setLore(lore);
            item.setItemMeta(meta);
            //Bukkit.getLogger().info("Lore added to item: " + item.toString());
            return item;
        }
        // Trả về item không được thay đổi nếu không có ItemMeta
        return item;
    }

}

