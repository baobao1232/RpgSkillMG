package king.rpgtest.SkillSystem;

import king.rpgtest.Class.XaThu.XaThuListener;
import king.rpgtest.Class.KiSi.KiSiListener;
import king.rpgtest.Class.KiemKhach.KiemKhachListener;
import king.rpgtest.Class.MucSu.MucSuListener;
import king.rpgtest.Class.Newbie.NewbieListener;
import king.rpgtest.Class.PhapSuNguyenTo.PhapSuNguyenToListener;
import king.rpgtest.Class.ThuatSi.ThuatSiListener;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

import static king.rpgtest.SkillSystem.SkillManager.getSkillByName;

public class SkillGui {
    public static Inventory createSkillTree(Player player, List<Skill> skillList) {
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        String className = playerData.getCLASS();
        int playerLevel = playerData.getLEVEL();
        Inventory skillTree = Bukkit.createInventory(player, 54, "Cây Kỹ Năng: " + className);

        // Các vị trí mong muốn cho các skill
        int[] desiredSlots = {0, 2, 4, 6, 19, 21, 23, 36, 38, 41};

        // Biến đếm để duyệt qua danh sách skill
        int slot = 0;

        // Lấy danh sách kỹ năng đã học của người chơi, nếu null thì khởi tạo một HashMap mới
        Map<String, Integer> playerSkills = playerData.getSKILLS();
        if (playerSkills == null) {
            playerSkills = new HashMap<>();
            playerData.setSKILLS(playerSkills); // Cập nhật lại vào PlayerData
        }

        // Tạo một Set để lưu trữ các kỹ năng đã được thêm vào
        Set<String> addedSkills = new HashSet<>();

        // Duyệt qua danh sách skill và đặt chúng vào GUI
        for (Skill skill : skillList) {
            if (skill.getclassNAME().equals(className)) {
                // Kiểm tra nếu kỹ năng này đã được thêm vào GUI chưa
                if (!addedSkills.contains(skill.getName())) {
                    if (slot < desiredSlots.length) {
                        int targetSlot = desiredSlots[slot];
                        ItemStack skillItem = createSkillItem(skill.getName());
                        Map<String, Integer> prerequisites = skill.getPrerequisites();
                        StringBuilder prereqString = new StringBuilder();
                        if (prerequisites != null && !prerequisites.isEmpty()) {
                            for (Map.Entry<String, Integer> entry : prerequisites.entrySet()) {
                                prereqString.append(entry.getKey())
                                        .append(" cấp ")
                                        .append(entry.getValue())
                                        .append(", ");
                            }
                            // Xoá dấu phẩy cuối
                            prereqString.setLength(prereqString.length() - 2);
                        } else {
                            prereqString.append("Không có");
                        }

                        // Kiểm tra xem người chơi đã học kỹ năng này chưa
                        if (!playerSkills.containsKey(skill.getName())) {
                            // Nếu chưa học
                            int unlearnedModelId = 9999;
                            skillItem = SkillLore.addLore(skillItem, skill.getName(), skill.getDamage(), skill.getCooldown(),
                                    skill.getMana(), skill.getLevelRequired(), skill.getLevel(), skill.getmaxLevel(),
                                    unlearnedModelId, skill.getCast(), player, "skillTree", prereqString.toString());
                        } else {
                            // Nếu đã học
                            skillItem = SkillLore.addLore(skillItem, skill.getName(), skill.getDamage(), skill.getCooldown(),
                                    skill.getMana(), skill.getLevelRequired(), skill.getLevel(), skill.getmaxLevel(),
                                    skill.getmodelId(), skill.getCast(), player, "skillTree", prereqString.toString());
                        }

                        skillTree.setItem(targetSlot, skillItem);
                        slot++;

                        // Đánh dấu kỹ năng đã thêm vào GUI
                        addedSkills.add(skill.getName());
                    } else {
                        break; // Đã điền đầy các slot cần thiết
                    }
                }
            }
        }

        // Các item cố định
        skillTree.setItem(53, acceptSkillHotBar());
        skillTree.setItem(8, itemSet(Material.PAPER, "Danh sách kỹ năng"));
        skillTree.setItem(17, itemSet(Material.PAPER, "Cây kỹ năng"));

        return skillTree;
    }

    public static Inventory createSkillGui(Player player, String title) {
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        String className = playerData.getCLASS();
        int playerLevel = playerData.getLEVEL();
        Inventory gui = Bukkit.createInventory(player, 54, title + " (" + className + ")");

        int[] desiredSlots = {0, 2, 4, 6, 19, 21, 23, 36, 38, 41};

        // Lấy danh sách kỹ năng của người chơi
        Map<String, Integer> playerSkills = playerData.getSKILLS();

        int slotIndex = 0;

        // Duyệt qua danh sách kỹ năng của người chơi
        for (Map.Entry<String, Integer> entry : playerSkills.entrySet()) {
            if (slotIndex >= desiredSlots.length) {
                break; // Dừng lại nếu đã sử dụng hết các slot mong muốn
            }

            String skillName = SkillManager.extractName(entry.getKey());
            int skillLevel = entry.getValue();

            // Giả sử bạn có phương thức để lấy thông tin kỹ năng từ tên kỹ năng
            Skill skill = getSkillByName(SkillManager.extractName(skillName));

            // Kiểm tra nếu người chơi đạt yêu cầu về cấp độ cho kỹ năng
            if (skill != null && playerLevel >= skill.getLevelRequired()) {
                ItemStack skillItem = createSkillItem(skill.getName());
                Map<String, Integer> prerequisites = skill.getPrerequisites();
                StringBuilder prereqString = new StringBuilder();
                if (prerequisites != null && !prerequisites.isEmpty()) {
                    for (Map.Entry<String, Integer> enty : prerequisites.entrySet()) {
                        prereqString.append(entry.getKey())
                                .append(" cấp ")
                                .append(entry.getValue())
                                .append(", ");
                    }
                    // Xoá dấu phẩy cuối
                    prereqString.setLength(prereqString.length() - 2);
                } else {
                    prereqString.append("Không có");
                }

                // Thêm lore cho item
                skillItem = SkillLore.addLore(skillItem, skill.getName(), skill.getDamage(), skill.getCooldown(),
                        skill.getMana(), skill.getLevelRequired(), skillLevel, skill.getmaxLevel(), skill.getmodelId(),
                        skill.getCast(), player, "skill", prereqString.toString());

                // Đặt item vào slot mong muốn
                int desiredSlot = desiredSlots[slotIndex];
                gui.setItem(desiredSlot, skillItem);
                slotIndex++;
            } else {
                // Debug message if the skill is not found or player level is not sufficient
                if (skill == null) {
                    Bukkit.getLogger().info("Skill not found: " + skillName);
                } else if (playerLevel < skill.getLevelRequired()) {
                    Bukkit.getLogger().info("Player level too low for skill: " + skillName);
                }
            }
        }

        Map<Integer, String> slotSkills = playerData.getSLOTSKILL();

        for (Map.Entry<Integer, String> entry : slotSkills.entrySet()) {
            int cacheSlot = entry.getKey();
            String skillName = SkillManager.extractName(entry.getValue());

            if (!skillName.isEmpty() && cacheSlot >= 45 && cacheSlot <= 50) {
                // Lấy thông tin kỹ năng từ tên kỹ năng
                Skill skill = getSkillByName(skillName);
                if (skill != null && playerLevel >= skill.getLevelRequired()) {
                    ItemStack skillItem = createSkillItem(skillName);

                    // Tạo chuỗi prerequisites
                    Map<String, Integer> prerequisites = skill.getPrerequisites();
                    StringBuilder prereqString = new StringBuilder();
                    if (prerequisites != null && !prerequisites.isEmpty()) {
                        for (Map.Entry<String, Integer> enty : prerequisites.entrySet()) {
                            prereqString.append(enty.getKey())  // Lấy key
                                    .append(" cấp ")
                                    .append(enty.getValue()) // Lấy value
                                    .append(", ");
                        }
                        // Xoá dấu phẩy cuối
                        prereqString.setLength(prereqString.length() - 2);
                    } else {
                        prereqString.append("Không có");
                    }

                    // Thêm lore cho item và truyền prereqString vào
                    int skillLevel = playerSkills.getOrDefault(skill.getName(), 0);
                    skillItem = SkillLore.addLore(skillItem, skillName, skill.getDamage(), skill.getCooldown(), skill.getMana(),
                            skill.getLevelRequired(), skillLevel, skill.getmaxLevel(), skill.getmodelId(), skill.getCast(),
                            player, "skill", prereqString.toString()); // Truyền prereqString vào đây

                    gui.setItem(cacheSlot, skillItem);
                } else {
                    // Debug message if the skill is not found or player level is not sufficient
                    if (skill == null) {
                        Bukkit.getLogger().info("Skill not found in slotSkills: " + skillName);
                    } else if (playerLevel < skill.getLevelRequired()) {
                        Bukkit.getLogger().info("Player level too low for skill in slotSkills: " + skillName);
                    }
                }
            }
        }


        // Thêm một item vào slot cuối cùng
        ItemStack clearHotbarItem = createClearHotbarItem();
        gui.setItem(53, acceptSkillHotBar());
        gui.setItem(44, clearHotbarItem);
        gui.setItem(8, itemSet(Material.PAPER, "Danh sách kỹ năng"));
        gui.setItem(17, itemSet(Material.PAPER, "Cây kỹ năng"));

        return gui;
    }

//    public static Inventory createSkillGui(Player player, List<Skill> skillsList, String title) {
//        CharacterData playerData = PlayerDataManager.getCharacterData(player);
//        String className = playerData.getCLASS();
//        int playerLevel = playerData.getLEVEL();
//        Inventory gui = Bukkit.createInventory(player, 54, title + " (" + className + ")");
//
//        int slot = 0;
//        for (Skill skill : skillsList) {
//            // Kiểm tra xem kỹ năng có phù hợp với lớp của người chơi không và có đạt cấp độ yêu cầu không
//            if (player.hasPermission(skill.getclassNAME()) && skill.getclassNAME().equals(className) && playerLevel >= skill.getLevelRequired()) {
//                ItemStack skillItem = createSkillItem(skill.getName());
//                // Thêm lore cho item
//                skillItem = SkillLore.addLore(skillItem, skill.getName(), skill.getDamage(), skill.getCooldown(), skill.getMana(), skill.getLevelRequired(), skill.getLevel(), player);
//                gui.setItem(slot, skillItem);
//                slot++;
//            }
//        }
//        Map<Integer, String> slotSkills = playerData.getSLOTSKILL();
//
//        for(Map.Entry<Integer, String> entry : slotSkills.entrySet()){
//            int cacheSlot = entry.getKey();
//            String skillName = entry.getValue();
//
//            if(!skillName.isEmpty() && cacheSlot >= 45 && cacheSlot <= 50){
//                // Lấy thông tin kỹ năng từ danh sách kỹ năng
//                Skill skill = findSkillByName(skillName, skillsList);
//                if (skill != null && playerLevel >= skill.getLevelRequired()) {
//                    ItemStack skillItem = createSkillItem(skillName);
//                    // Thêm lore cho item
//                    skillItem = SkillLore.addLore(skillItem, skillName, skill.getDamage(), skill.getCooldown(), skill.getMana(), skill.getLevelRequired(), skill.getLevel(), player);
//                    gui.setItem(cacheSlot, skillItem);
//                }
//            }
//        }
//        // Thêm một item vào slot cuối cùng
//        ItemStack clearHotbarItem = createClearHotbarItem();
//        gui.setItem(53, acceptSkillHotBar());
//        gui.setItem(44, clearHotbarItem);
//        gui.setItem(8, itemSet(Material.PAPER, "Danh sách kỹ năng"));
//        gui.setItem(17, itemSet(Material.PAPER, "Cây kỹ năng"));
//
//        return gui;
//    }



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

    private static ItemStack itemSet(Material material, String name){
        ItemStack item = new ItemStack(material);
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

        String[] classNames = {"newbie", "kiemkhach", "phapsunguyento", "xathu", "mucsu", "trieuhoisu", "kisi", "thuatsi"};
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
        String name = getClassColor(className);  // Lấy màu sắc từ hàm getClassColor

        switch (className) {
            case "newbie":
                item = new ItemStack(Material.GOLDEN_SWORD);
                break;
            case "kiemkhach":
                item = new ItemStack(Material.WOODEN_SWORD);
                break;
            case "phapsunguyento":
                item = new ItemStack(Material.WOODEN_HOE);
                break;
            case "xathu":
                item = new ItemStack(Material.CROSSBOW);
                break;
            case "mucsu":
                item = new ItemStack(Material.IRON_HOE);
                break;
            case "trieuhoisu":
                item = new ItemStack(Material.WOODEN_HOE);
                break;
            case "kisi":
                item = new ItemStack(Material.IRON_SWORD);
                break;
            case "thuatsi":
                item = new ItemStack(Material.WOODEN_SHOVEL);
                break;
            default:
                item = new ItemStack(Material.STONE);
                break;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            // Áp dụng màu sắc vào tên item
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&',name));

            List<String> lore = new ArrayList<>();
            // Thêm thông tin về class vào đây nếu cần
            lore.add("Thông tin về " + className);
            meta.setLore(lore);

            item.setItemMeta(meta);
        }

        return item;
    }

    private static String getClassColor(String className) {
        // Hàm trả về màu sắc cho mỗi class
        switch (className) {
            case "kiemkhach":
                return KiemKhachListener.kiemkhach_Color_chat + className;
            case "mucsu":
                return MucSuListener.mucSu_Color_chat + className;
            case "phapsunguyento":
                return PhapSuNguyenToListener.phapsu_color_chat + className;
            case "kisi":
                return KiSiListener.kiSi_color_chat + className;
            case "thuatsi":
                return ThuatSiListener.thuatsi_color_chat + className;
            case "xathu":
                return XaThuListener.xathu_Color_chat + className;
            default:
                return NewbieListener.newbie_color_chat + className; // Mặc định không có màu
        }
    }


}