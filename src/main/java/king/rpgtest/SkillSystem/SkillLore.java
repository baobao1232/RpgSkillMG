package king.rpgtest.SkillSystem;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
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
        skillInfoMap.put("Bạt Kích", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        //HIEPKHACH
        skillInfoMap.put("Xiên Liên", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Đâm Liên Chớp", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Ngân Quang Lạc Nhẫn", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        //PHAPSUNGUYENTO
        skillInfoMap.put("Vòng Quang Điện", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Băng Sương Tuyết Cầu", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Hoả Diễm Bạo Đạn", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Ám Dạ Phi Ảnh", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        //MUCSU
        skillInfoMap.put("Thuật Hồi Máu Mini", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Thuật Trị Liệu Mini", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Ánh Sáng Phước Lành", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Thánh Trừng", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Lời Nguyện Cầu", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Sóng Ánh Sáng", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Ngọn Lửa Thần Thánh", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Hồi Sinh", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        // Thêm thông tin về các kỹ năng khác nếu cần
    }

    public static ItemStack addLore(ItemStack item, String skillName, int damage, int cooldown, int mana, int levelRequired, int level, int maxlevel, Player player) {
        if (item != null && item.hasItemMeta()) {
            ItemMeta meta = item.getItemMeta();
            List<String> lore = new ArrayList<>();
            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
            String[] skillInfo = skillInfoMap.get(skillName);
            if (skillName.equals("Xiên Liên")) {
                lore.add("Đây là kỹ năng Xiên Liên!");
            }

            if (skillInfo != null) {
                for (int i = 0; i < skillInfo.length; i++) {
                    switch (skillInfo[i]) {
                        case "Damage":
                            lore.add("Sát thương: " + damage);
                            break;
                        case "Cooldown":
                            lore.add("Hồi chiêu: " + cooldown + " giây");
                            break;
                        case "Mana":
                            lore.add("Mana: " + mana);
                            break;
                        case "Level":
                            int playerLevel = 0;
                            if (playerData != null) {
                                Integer skillLevel = playerData.getSkillLevel(skillName);
                                if (skillLevel != null) {
                                    playerLevel = skillLevel;
                                }
                            }

                            // Kiểm tra nếu level là -1 hoặc <= 0 thì hiển thị 0
                            if (playerLevel <= 0) {
                                playerLevel = 0;
                            } else {
                                playerLevel = playerLevel;
                            }

                            if (playerLevel == maxlevel){
                                lore.add("Level: MAX");
                            }else {
                                lore.add("Level: " + playerLevel);
                            }
//                            Bukkit.getLogger().info("Skill Name: " + skillName);
//                            Bukkit.getLogger().info("Player Level: " + playerLevel);
                            break;
                        case "Maxlevel":
                            lore.add("MaxLevel: " + maxlevel);
                            break;
                    }
                }
            }

            // Thêm thông tin về level required vào lore
            lore.add("Level required: " + levelRequired);
            lore.add("Tong diem ky nang: " + playerData.getStats().getSkillPoints());
            lore.add("Right click de tang diem vao ky nang");

            meta.setLore(lore);
            item.setItemMeta(meta);
            //Bukkit.getLogger().info("Lore added to item: " + item.toString());
            return item;
        }
        // Trả về item không được thay đổi nếu không có ItemMeta
        return item;
    }

}

