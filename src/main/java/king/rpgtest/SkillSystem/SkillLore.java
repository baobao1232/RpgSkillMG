package king.rpgtest.SkillSystem;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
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
        skillInfoMap.put("Hào Quang Hộ Mệnh", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Thánh Quang Trị Liệu", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Ánh Sáng Phước Lành", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Thánh Trừng", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Lời Nguyện Cầu", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Sóng Ánh Sáng", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Ngọn Lửa Thần Thánh", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Linh Hồn Bất Diệt", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Ám Chú Thánh Giá", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        skillInfoMap.put("Ánh Sáng Thánh Giới", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel"});
        // Thêm thông tin về các kỹ năng khác nếu cần
    }

    public static ItemStack addLore(ItemStack item, String skillName, int damage, int cooldown, int mana, int levelRequired, int level, int maxlevel, Player player) {
        if (item != null && item.hasItemMeta()) {
            ItemMeta meta = item.getItemMeta();
            List<String> lore = new ArrayList<>();
            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
            String[] skillInfo = skillInfoMap.get(skillName);

            // Thêm mô tả kỹ năng với mã màu
            switch (skillName) {
                case "Xiên Liên":
                    lore.add("&aĐây là test Xiên Liên");
                    break;

                // Kỹ năng Mục Sư
                case "Linh Hồn Bất Diệt":
                    lore.add("&fĐược ban phước bởi những linh hồn cổ xưa,");
                    lore.add("&fBạn sẽ hồi sinh từ cái chết với sức mạnh huyền bí.");
                    lore.add("&fĐược bảo vệ bởi lớp màng ma thuật, bạn phục hồi");
                    lore.add("&fmột phần lớn sinh lực");
                    break;
            }

            // Thêm thông tin về các thuộc tính kỹ năng với mã màu
            if (skillInfo != null) {
                for (String info : skillInfo) {
                    switch (info) {
                        case "Damage":
                            lore.add("&cSát thương: " + damage);
                            break;
                        case "Cooldown":
                            lore.add("&eHồi chiêu: " + cooldown + " giây");
                            break;
                        case "Mana":
                            lore.add("&9Mana: " + mana);
                            break;
                        case "Level":
                            int playerLevel = 0;
                            if (playerData != null) {
                                Integer skillLevel = playerData.getSkillLevel(skillName);
                                if (skillLevel != null) {
                                    playerLevel = skillLevel;
                                }
                            }
                            if (playerLevel <= 0) {
                                playerLevel = 0;
                            }
                            if (playerLevel == maxlevel) {
                                lore.add("&aLevel: MAX");
                            } else {
                                lore.add("&aLevel: " + playerLevel);
                            }
                            break;
                        case "Maxlevel":
                            lore.add("&bMaxLevel: " + maxlevel);
                            break;
                    }
                }
            }

            // Thêm thông tin về level required và các điểm kỹ năng với mã màu
            lore.add("&7Level required: " + levelRequired);
            lore.add("&2Tong diem ky nang: " + playerData.getStats().getSkillPoints());
            lore.add("&5Right click de tang diem vao ky nang");

            // Áp dụng màu sắc cho lore
            List<String> coloredLore = new ArrayList<>();
            for (String line : lore) {
                coloredLore.add(ChatColor.translateAlternateColorCodes('&', line));
            }
            meta.setLore(coloredLore);
            item.setItemMeta(meta);
            return item;
        }
        return item;
    }

}

