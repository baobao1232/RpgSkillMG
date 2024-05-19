package king.rpgtest.SkillSystem;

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
import java.util.Map;

import static king.rpgtest.SkillSystem.SkillManager.getSkillByName;

public class SkillGui {

    public static Inventory createSkillGui(Player player, List<Skill> skillsList, String title) {
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        String className = playerData.getCLASS();
        int playerLevel = playerData.getLEVEL();
        Inventory gui = Bukkit.createInventory(player, 54, title + " (" + className + ")");

        int slot = 0;
        for (Skill skill : skillsList) {
            // Kiểm tra xem kỹ năng có phù hợp với lớp của người chơi không và có đạt cấp độ yêu cầu không
            if (player.hasPermission(skill.getclassNAME()) && skill.getclassNAME().equals(className) && playerLevel >= skill.getLevelRequired()) {
                ItemStack skillItem = createSkillItem(skill.getName());
                // Thêm lore cho item
                skillItem = SkillLore.addLore(skillItem, skill.getName(), skill.getDamage(), skill.getCooldown(), skill.getMana(), skill.getLevelRequired());
                gui.setItem(slot, skillItem);
                slot++;
            }
        }
        Map<Integer, String> slotSkills = playerData.getSLOTSKILL();

        for(Map.Entry<Integer, String> entry : slotSkills.entrySet()){
            int cacheSlot = entry.getKey();
            String skillName = entry.getValue();

            if(!skillName.isEmpty() && cacheSlot >= 45 && cacheSlot <= 50){
                // Lấy thông tin kỹ năng từ danh sách kỹ năng
                Skill skill = findSkillByName(skillName, skillsList);
                if (skill != null && playerLevel >= skill.getLevelRequired()) {
                    ItemStack skillItem = createSkillItem(skillName);
                    // Thêm lore cho item
                    skillItem = SkillLore.addLore(skillItem, skillName, skill.getDamage(), skill.getCooldown(), skill.getMana(), skill.getLevelRequired());
                    gui.setItem(cacheSlot, skillItem);
                }
            }
        }
        // Thêm một item vào slot cuối cùng
        ItemStack clearHotbarItem = createClearHotbarItem();
        gui.setItem(52, acceptSkillHotBar());
        gui.setItem(53, clearHotbarItem);

        return gui;
    }



    // Tìm kỹ năng trong danh sách theo tên
    private static Skill findSkillByName(String name, List<Skill> skillsList) {
        for (Skill skill : skillsList) {
            if (skill.getName().equals(name)) {
                return skill;
            }
        }
        return null;
    }




    private static ItemStack createSkillItem(String name) {
        ItemStack item = new ItemStack(Material.PAPER); // Sử dụng loại Material phù hợp
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName(name);
        item.setItemMeta(meta);
        return item;
    }

    private static ItemStack acceptSkillHotBar(){
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName("Đồng ý");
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

        String[] classNames = {"hiepkhach", "phapsunguyento", "bacthayphaosung"};
        ItemStack[] classItems = new ItemStack[classNames.length];

        // Reset nextAvailableSlot về 0 khi tạo GUI mới
        nextAvailableSlot = 0;

        for (int i = 0; i < classNames.length; i++) {
            classItems[i] = createClassItem(classNames[i]);
        }

        for (ItemStack classItem : classItems) {
            addClassItem(gui, classItem);
        }

        return gui;
    }


    private static int nextAvailableSlot = 0;

    private static void addClassItem(Inventory gui, ItemStack classItem) {
        gui.setItem(nextAvailableSlot, classItem);
        nextAvailableSlot++;
    }

    private static ItemStack createClassItem(String className) {
        ItemStack item;
        switch (className) {
            case "hiepkhach":
                item = new ItemStack(Material.DIAMOND_SWORD);
                break;
            case "phapsunguyento":
                item = new ItemStack(Material.BLAZE_ROD);
                break;
            case "bacthayphaosung":
                item = new ItemStack(Material.BOW);
                break;
            default:
                item = new ItemStack(Material.STONE);
                break;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(className);
            List<String> lore = new ArrayList<>();
            // Thêm thông tin về class vào đây nếu cần
            lore.add("Thông tin về " + className);
            meta.setLore(lore);
            item.setItemMeta(meta);
        }

        return item;
    }

}