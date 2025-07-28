package king.rpgtest.SkillSystem;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.destroystokyo.paper.event.player.PlayerJumpEvent;
import eu.decentsoftware.holograms.api.DHAPI;
import eu.decentsoftware.holograms.api.holograms.Hologram;
import king.rpgtest.Class.XaThu.Skills.PassiveSkills.KhiTheBungNo;
import king.rpgtest.Class.KiSi.Skills.PassiveSkills.CoThu;
import king.rpgtest.Class.KiemKhach.Skills.PassiveSkills.KiemVuTinhThong;
import king.rpgtest.Class.PhapSuNguyenTo.Skills.PassiveSkills.TinhHoaPhapThuat;
import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Cast.CastManager;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.*;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static king.rpgtest.SkillSystem.SkillGui.createSkillGui;

public class SkillListener implements Listener {

    private final SkillManager skillManager;
    private final Map<Player, Integer> previousHotbarSlots; // Lưu trữ slot hotbar trước đó của mỗi người chơi
    private final Map<UUID, Integer> tempSkillPointsMap;

    public SkillListener(SkillManager skillManager) {
        this.skillManager = skillManager;
        this.previousHotbarSlots = new HashMap<>();
        this.tempSkillPointsMap = new HashMap<>();
    }

    private static final List<String> PASSIVE_SKILLS = Arrays.asList(
        "Kiếm Vũ Tinh Thông", "Khí Thế Bùng Nổ", "Cố Thủ", "Tinh Hoa Pháp Thuật"

    );

    @EventHandler
    public void onSkillTreeClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getOriginalTitle();
        Inventory inventory = event.getClickedInventory();
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        PlayerData playerData2 = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        if (inventory != null && title.equalsIgnoreCase("Cây Kỹ Năng: " + playerData.getCLASS())) {
            event.setCancelled(true);
            ItemStack clickedItem = event.getCurrentItem();
            if (clickedItem != null && clickedItem.hasItemMeta()) {
                ItemMeta itemMeta = clickedItem.getItemMeta();
                String displayName = ChatColor.stripColor(SkillManager.extractName(itemMeta.getDisplayName()));
                if (itemMeta != null && itemMeta.hasDisplayName()) {
                    // Xử lý khi click vào nút "Đồng ý"
                    if ("Đồng ý".equals(displayName)) {
                        if (playerData != null) {
                            for (ItemStack item : inventory.getContents()) {
                                if (item != null && item.hasItemMeta()) {
                                    String itemName = ChatColor.stripColor(SkillManager.extractName(item.getItemMeta().getDisplayName()));
                                    ItemMeta meta = item.getItemMeta();
                                    List<String> lore = meta.getLore();
                                    if (lore != null) {
                                        for (int i = 0; i < lore.size(); i++) {
                                            String line = lore.get(i);

                                            if (line.contains("Level:")) {
                                                // Loại bỏ mã màu khỏi chuỗi
                                                String strippedLine = ChatColor.stripColor(line);
                                                Pattern levelPattern = Pattern.compile("Level:\\s*(\\d+|MAX)");
                                                Matcher levelMatcher = levelPattern.matcher(strippedLine);

                                                if (!levelMatcher.find()) {
                                                    continue; // Nếu không tìm thấy cấp độ, bỏ qua
                                                }

                                                String levelString = levelMatcher.group(1);

                                                try {
                                                    // Lấy giá trị level từ lore
                                                    int currentLevel = levelString.equals("MAX") ? Integer.MAX_VALUE : Integer.parseInt(levelString);

                                                    // Tìm số trong dấu ngoặc sau dấu cộng
                                                    Pattern incrementPattern = Pattern.compile("\\(\\+(\\d+)\\)");
                                                    Matcher incrementMatcher = incrementPattern.matcher(strippedLine);

                                                    if (incrementMatcher.find()) {
                                                        String incrementString = incrementMatcher.group(1); // Lấy số tăng cấp
                                                        int clickCount = Integer.parseInt(incrementString); // Chuyển đổi chuỗi thành số nguyên

                                                        // Logic cập nhật level của kỹ năng và kiểm tra max level
                                                        if (!playerData.getSKILLS().containsKey(itemName)) {
                                                            playerData.setSkillLevel(itemName, 0);
                                                        }

                                                        Integer skillLevel = playerData.getSkillLevel(itemName);
                                                        if (skillLevel == null) {
                                                            skillLevel = 0;
                                                            playerData.setSkillLevel(itemName, skillLevel);
                                                        }

                                                        int newLevel = currentLevel + clickCount;
                                                        Integer maxLevel = SkillManager.getMaxSkillLevel(itemName);

                                                        if (newLevel > maxLevel) {
                                                            player.sendMessage(Main.getPlugin().getMessage("message.items.admin.skill_max_level", null));
                                                            return;
                                                        }
                                                        playerData.setSkillLevel(itemName, newLevel);
                                                        playerData.getSTATS().setSkillPoints(playerData.getSTATS().getSkillPoints() - clickCount);
//                                                        player.sendMessage(ChatColor.GREEN + "Skill: " + itemName + ", Số lần click: " + clickCount);
                                                        applySkillPassive(player, itemName, newLevel); // Call passive skill
                                                        player.openInventory(SkillGui.createSkillGui(player, "Kỹ năng"));

                                                    } else {
//                                                        player.sendMessage(ChatColor.RED + "Không tìm thấy số lần click hợp lệ trong dòng lore!");
                                                    }
                                                } catch (NumberFormatException e) {
                                                    player.sendMessage(Main.getPlugin().getMessage("message.items.admin..skill_error4404", null));
                                                    e.printStackTrace();
                                                }
                                                break;
                                            }
                                        }

                                    }

                                }
                            }
                            // 🟢 Lấy ID nhân vật hiện tại trước khi lưu
                            int currentCharacterId = playerData2.getLastCharacterSelect();

                            PlayerDataManager.savePlayerData(playerData2, currentCharacterId);

                            player.sendMessage(ChatColor.GREEN + "Các skill của bạn đã được cập nhật thành công!");
                            player.openInventory(SkillGui.createSkillGui(player, "Kỹ năng"));
                        } else {
                            player.sendMessage(Main.getPlugin().getMessage("message.items.admin.playerdata_notfound", null));
                        }
                    }

                    int skillClicked = event.getRawSlot();
                    Set<Integer> validSlots = new HashSet<>(Arrays.asList(0,1,2,3,4,5,6,7,9,10,11,12,13,14,15,16,18,19,20,21,22,23,24,25,27,28,29,30,31,32,33,34,36,37,38,39,40,41,42,43));

                    if (itemMeta.getLore() != null && validSlots.contains(skillClicked)) {
                        Skill skill = SkillManager.getSkillFromItem(clickedItem);

                        if (skill != null) {

                            if (!playerData.getSKILLS().containsKey(skill.getName())) {
                                player.sendMessage(ChatColor.RED + "Bạn chưa học kỹ năng này, không thể tăng cấp!");
                                return;
                            }

                            if (playerData.getLEVEL() >= skill.getLevelRequired()) {

                                Map<String, Integer> prerequisites = skill.getPrerequisites();
                                boolean hasAllPrereqs = true;

                                if (prerequisites != null && !prerequisites.isEmpty()) {
                                    for (Map.Entry<String, Integer> entry : prerequisites.entrySet()) {
                                        String requiredSkill = entry.getKey();
                                        int requiredLevel = entry.getValue();

                                        Integer skillLevelObj = playerData.getSkillLevel(requiredSkill);
                                        int playerSkillLevel = skillLevelObj != null ? skillLevelObj : 0;

                                        if (playerSkillLevel < requiredLevel) {
                                            hasAllPrereqs = false;
                                            player.sendMessage(ChatColor.RED + "Bạn cần kỹ năng [" + requiredSkill + "] cấp " + requiredLevel + " trước.");
                                            break;
                                        }
                                    }
                                }

                                if (!hasAllPrereqs) return;

                                incrementSkillPoint(player);
                                updateSkillItemLore(clickedItem, player);
                            } else {
                                player.sendMessage(Main.getPlugin().getMessage("message.items.admin.skill_notenough_level", null));
                            }
                        } else {
                            player.sendMessage(Main.getPlugin().getMessage("message.items.admin.skill_error4404", null));
                        }
                    }
                }
            }

            // Xử lý khi click vào slot mở lại GUI
            int slotClicked = event.getRawSlot();
            if (slotClicked == 8) {
                player.openInventory(SkillGui.createSkillGui(player, "Kỹ năng"));
            }
        }
    }

    @EventHandler
    public void clickGuiSkills(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getOriginalTitle();
        CharacterData playerData = PlayerDataManager.getCharacterData(player);

        if (playerData == null) {
            player.sendMessage(ChatColor.RED + "Lỗi: Chưa có dữ liệu nhân vật. Vui lòng chọn nhân vật trước khi mở menu kỹ năng.");
            return;
        }

        if (title.equalsIgnoreCase("Kỹ năng" + " (" + playerData.getCLASS() + ")")) {
            int slotClicked = event.getRawSlot();

            if (event.isShiftClick()){
                event.setCancelled(true);
                return;
            }

            if(event.getClick() == ClickType.NUMBER_KEY){
                event.setCancelled(true);
                return;
            }
            // Kiểm tra nếu người chơi click vào slot không hợp lệ
            if (slotClicked == 7){
                event.setCancelled(true);
                return;
            }
            if (slotClicked >= 54) {
                event.setCancelled(true);
                return;
            }

            // Kiểm tra nếu có item trong slot đã click
            ItemStack clickedItem = event.getCurrentItem();
            if (clickedItem != null && clickedItem.hasItemMeta()) {
                String nameSkill = SkillManager.extractName(ChatColor.stripColor(clickedItem.getItemMeta().getDisplayName()));
                String itemName = ChatColor.stripColor(nameSkill);

                // Kiểm tra xem item có phải là kỹ năng thụ động không
                if (PASSIVE_SKILLS.contains(itemName)) {
                    event.setCancelled(true); // Không cho phép kéo hoặc thay đổi vị trí kỹ năng thụ động
                    player.sendMessage(Main.getPlugin().getMessage("message.items.admin.skill_passive_warning", null));
                    return; // Ngừng xử lý
                }
            }

            // Mở skill tree khi click vào slot 17
            if (slotClicked == 17) {
                player.openInventory(SkillGui.createSkillTree(player, skillManager.getSkillsList()));
                return;
            }
        }
    }

    @EventHandler
    public void onPlayerItemHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        int newHotbarSlot = event.getNewSlot();

        if (player.getGameMode() == GameMode.CREATIVE) {
            return;
        }

        previousHotbarSlots.put(player, event.getPreviousSlot());

        ItemStack item = player.getInventory().getItem(newHotbarSlot);

        // Kiểm tra xem slot hotbar mới không nằm trong khoảng từ 2 đến 8 và không có kỹ năng
        if (newHotbarSlot > 2 && newHotbarSlot < 9 && (item == null || !item.hasItemMeta())) {
            player.sendMessage(Main.getPlugin().getMessage("message.items.admin.skill_hotbar.empty",null));
            if (previousHotbarSlots.get(player) > 2 && previousHotbarSlots.get(player) < 9) {
                player.getInventory().setHeldItemSlot(0); // Slot 1 có index là 0
            } else {
                player.getInventory().setHeldItemSlot(previousHotbarSlots.get(player));
            }
            return;
        }

        if (item != null && item.hasItemMeta()) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null && meta.hasDisplayName()) {
                String skillName = SkillManager.extractName(meta.getDisplayName());
                // Loại bỏ màu sắc từ tên kỹ năng
                String strippedSkillName = ChatColor.stripColor(skillName);
                Skill skill = skillManager.getSkillByName(strippedSkillName);

                if (skill != null) {
                    ItemStack weapon = player.getInventory().getItemInMainHand();
                    if (!ItemManager.checkAndWarn(player, weapon)){
                        player.sendMessage(Main.getPlugin().getMessage("message.items.admin.skill_noweapon", null));
                        player.getInventory().setHeldItemSlot(previousHotbarSlots.get(player));
                        return;
                    }

                    int skillIndex = skillManager.getSkillsList().indexOf(skill); // Lấy index của kỹ năng trong danh sách
                    if (skillIndex != -1) { // Kiểm tra nếu index hợp lệ
                        if (skillManager.hasCooldown(player, skill.getName())) {
                            long cooldown = skillManager.getRemainingCooldown(player, skill.getName());
                            player.sendMessage(Main.getPlugin().getMessage("message.items.admin.skill_cooldown", cooldown + "giây"));
                            player.getInventory().setHeldItemSlot(previousHotbarSlots.get(player));
                        } else {
                            long cooldown = skillManager.useSkill(player, skillIndex, newHotbarSlot); // Sử dụng useSkill từ SkillManager
                            if (cooldown == -1) {
                                player.getInventory().setHeldItemSlot(previousHotbarSlots.get(player));
                                return;
                            }
                            if (cooldown > 0) {
                                player.getInventory().setHeldItemSlot(previousHotbarSlots.get(player));
                            }
                        }
                    } else {
                        player.sendMessage(Main.getPlugin().getMessage("message.items.admin.skill_error_notfound",null));
                    }
                }
            }
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event){
        Player player = event.getPlayer();
        skillManager.removeCooldown(player);
        //PlayerDataManager.savePlayerDataonCache(player);
    }

    @EventHandler
    public void onAcceptClick(InventoryClickEvent event) {
        String title = event.getView().getOriginalTitle();
        Player player = (Player) event.getWhoClicked();
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        PlayerData playerData2 = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        int CurrentID = playerData2.getLastCharacterSelect();
        if (title.startsWith("Kỹ năng")) {
            Inventory clickedInventory = event.getClickedInventory();
            int slotClicked = event.getRawSlot();

            // Kiểm tra xem người chơi có click vào item "đồng ý" ở slot 52 không
            if (slotClicked == 53) {
                // Kiểm tra xem PlayerData có tồn tại không
                if (playerData != null) {
                    Bukkit.getLogger().info("Debug: PlayerData found.");

                    // Duyệt qua các slot từ 45 đến 50 để kiểm tra xem có item không
                    for (int slot = 45; slot <= 50; slot++) {
                        ItemStack item = clickedInventory.getItem(slot);
                        if (item != null && item.getType() != Material.AIR) {
                            // Lưu tên của item vào cache của player
                            String itemName = SkillManager.extractName(ChatColor.stripColor(item.getItemMeta().getDisplayName()));
                            playerData.getSLOTSKILL().put(slot, itemName);
                        } else {
                            playerData.getSLOTSKILL().put(slot, "");
                        }
                    }

                    // Lưu PlayerData đã được cập nhật lại vào cache
                    PlayerDataManager.savePlayerData(playerData2, CurrentID);
                    player.closeInventory();
                    PlayerDataManager.displaySkills(player); // Load lại hotbar sau khi cập nhật kỹ năng
                } else {
                    Bukkit.getLogger().info("Debug: PlayerData not found.");
                    // Nếu không tìm thấy PlayerData, bạn có thể thông báo cho người chơi hoặc thực hiện các xử lý phù hợp khác
                    player.sendMessage(Main.getPlugin().getMessage("message.items.admin.playerdata_notfound", null) );
                }
            }
        }
    }

    @EventHandler
    public void onClearSkills(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();

        Inventory clickedInventory = event.getInventory(); // Thay đổi này
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedInventory != null && event.getView().getOriginalTitle().startsWith("Kỹ năng")) {
            if (clickedItem != null && clickedItem.getItemMeta() != null) {
                String displayName = SkillManager.extractName(clickedItem.getItemMeta().getDisplayName());
                if (displayName != null && displayName.startsWith("Clear Hotbar")) {
                    event.setCancelled(true);
                    // Clear hotbar từ slot 3 đến slot 8
                    for (int i = 3; i <= 8; i++) {
                        player.getInventory().setItem(i, null);
                    }
                    CharacterData playerData = PlayerDataManager.getCharacterData(player);
                    playerData.clearSkills();

                    // Tạo lại GUI kỹ năng với danh sách kỹ năng mới và mở nó cho người chơi
                    Inventory newSkillGui = SkillGui.createSkillGui(player, "Kỹ năng");
                    player.openInventory(newSkillGui);

                    // Hiển thị lại các kỹ năng trong hotbar sau khi đã clear
                    PlayerDataManager.displaySkills(player);
                }
            }
        }
    }

    // làm cái pcaket stun ở đây

//
//    @EventHandler
//    public void onjump(PlayerJumpEvent event) {
//        Player player = event.getPlayer();
//        if(CastManager.isCasting(player.getName())){
//            event.setCancelled(true);
//        }
//        if (Buff.hasBuff(player, "Choáng") || Buff.hasBuff(player, "Đóng Băng") || Buff.hasBuff(player, "Trói Chân")) {
//            event.setCancelled(true);
//        }
//    }
//
//    @EventHandler
//    public void onmove(PlayerMoveEvent event) {
//        Player player = event.getPlayer();
//
//
//        if (Buff.hasBuff(player, "Choáng") || Buff.hasBuff(player, "Đóng Băng") || Buff.hasBuff(player, "Trói Chân")) {
//            event.setCancelled(true);
//        }
//    }

    private static ItemStack createSkillItem(String name) {
        ItemStack item;
        if (!name.isEmpty()) {
            item = new ItemStack(Material.PAPER); // Sử dụng loại Material phù hợp nếu tên kỹ năng không rỗng
        } else {
            item = new ItemStack(Material.GLASS); // Sử dụng loại Material phù hợp nếu tên kỹ năng rỗng
        }
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName(name);
        item.setItemMeta(meta);
        return item;
    }

    public int convertCacheslot(int cacheSlot){
        switch (cacheSlot) {
            case 45:
                return 3;
            case 46:
                return 4;
            case 47:
                return 5;
            case 48:
                return 6;
            case 49:
                return 7;
            case 50:
                return 8;
            default:
                // Trả về giá trị ban đầu nếu không phải là các cacheSlot được chỉ định
                return cacheSlot;
        }
    }

    @EventHandler
    public void onClassItemClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        ItemStack clickedItem = event.getCurrentItem();
        Inventory clickedInventory = event.getClickedInventory();

        if (clickedItem == null || clickedInventory == null) return;

        if (event.getView().getOriginalTitle().equals("Chọn Class")) {
            event.setCancelled(true);

            String displayName = clickedItem.getItemMeta().getDisplayName();
            String className = ChatColor.stripColor(displayName);

            String CLASSNAME = className.toUpperCase();
            PlayerDataManager.setPlayerClass(player, CLASSNAME);
            player.sendMessage("Bạn đã chọn class thành công");
            player.closeInventory();
        }
    }

    public static int getPlayerLevel(Player player) {
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        return playerData.getLEVEL();
    }

    private String getPlayerClass(Player player) {
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        String playerClass = playerData.getCLASS();

        if (playerClass != null) {
            switch (playerClass) {
                case "NEWBIE":
                    return "NEWBIE";
                case "KIEMKHACH":
                    return "KIEMKHACH";
                case "PHAPSUNGUYENTO":
                    return "PHAPSUNGUYENTO";
                case "XATHU":
                    return "XATHU";
                case "MUCSU":
                    return "MUCSU";
                case "TRIEUHOISU":
                    return "TRIEUHOISU";
                case "KISI":
                    return "KISI";
                case "THUATSI":
                    return "THUATSI";
                case "NHACCONG":
                    return "NHACCONG";
                default:
                    return "NEWBIE";
            }
        } else {
            return "NEWBIE"; // Thêm câu lệnh return ở đây
        }
    }

    //Huỷ bỏ sự kiện click vào item ở slot 4 > 9 ở hotbar player khi mở inventory (E)
    @EventHandler
    public void onClickSlot49(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        Inventory clickedInventory = event.getClickedInventory();
        int clickedSlot = event.getRawSlot();
        Inventory inventory = player.getInventory();

        if (inventory.getType() == InventoryType.PLAYER) {
            if (clickedSlot >= 39 && clickedSlot <= 44) {
                if (player.getGameMode() != GameMode.CREATIVE) {
                    event.setCancelled(true);
//                    player.sendMessage(ChatColor.RED + "Bạn không thể click vào slot này trong inventory của mình!");
//                    player.sendMessage("Slot : " + clickedSlot);
                }
            }
        }

        if (clickedInventory != null && event.getView().getOriginalTitle().endsWith("Chest")) {
            player.sendMessage("slot: " + clickedSlot);
            if(clickedSlot >= 84 && clickedSlot <= 89){
                if (player.getGameMode() != GameMode.CREATIVE) {
                    event.setCancelled(true);
                }
            }
        }
    }

    private void incrementSkillPoint(Player player) {
        UUID playerUUID = player.getUniqueId();
        int currentSkillPoints = tempSkillPointsMap.getOrDefault(playerUUID, 0);
        tempSkillPointsMap.put(playerUUID, currentSkillPoints + 1);
    }

    private void updateSkillItemLore(ItemStack item, Player player) {
        ItemMeta meta = item.getItemMeta();
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        if (meta != null) {
            String itemName = ChatColor.stripColor(SkillManager.extractName(meta.getDisplayName()));
            List<String> lore = meta.getLore();
            int maxSkillLevel = SkillManager.getMaxSkillLevel(itemName); // Lấy cấp độ tối đa cho kỹ năng này

            if (lore != null) {
                for (int i = 0; i < lore.size(); i++) {
                    // Loại bỏ mã màu khỏi dòng văn bản
                    String line = ChatColor.stripColor(lore.get(i));

                    if (line.contains("Level:")) {
                        // Loại bỏ mã màu để lấy phần nội dung
                        String strippedLine = ChatColor.stripColor(line); // Loại bỏ mã màu
                        Pattern pattern = Pattern.compile("Level:\\s*(\\d+|MAX)");
                        Matcher matcher = pattern.matcher(strippedLine);

                        // Kiểm tra xem có tìm thấy cấp độ không
                        if (!matcher.find()) {
                            player.sendMessage(ChatColor.RED + "Lỗi: Không thể tìm thấy cấp độ.");
                            return;
                        }

                        String levelString = matcher.group(1); // Lấy cấp độ từ kết quả matcher

                        // Kiểm tra nếu phần level là "MAX"
                        if ("MAX".equals(levelString)) {
                            player.sendMessage(ChatColor.YELLOW + "Kỹ năng đã đạt cấp tối đa! 1");
                            return; // Không thực hiện cập nhật level nữa
                        }

                        try {
                            // Lấy số level hiện tại
                            int currentLevel = Integer.parseInt(levelString); // Chuyển đổi levelString thành int
//                            int currentLevel = playerData.getSkillLevel(itemName);
                            int newLevel = 1;

                            // Kiểm tra xem dòng hiện tại có "+newLevel" hay không
                            if (strippedLine.contains("(+")) {
                                // Lấy số tăng hiện tại từ chuỗi
                                String incrementString = strippedLine.substring(strippedLine.indexOf("(+") + 2, strippedLine.indexOf(")")); // Lấy số từ "(+x)"

                                // Chuyển đổi thành số nguyên
                                int incrementLevel;
                                try {
                                    incrementLevel = Integer.parseInt(incrementString);
                                } catch (NumberFormatException e) {
                                    player.sendMessage(ChatColor.RED + "Lỗi: Không thể phân tích cú pháp tăng cấp độ.");
                                    e.printStackTrace();
                                    return;
                                }

                                newLevel = incrementLevel + 1; // Cập nhật newLevel với số tăng
                            }

                            // Kiểm tra xem newLevel có vượt quá maxSkillLevel không
                            int calculateLevel = newLevel + currentLevel;
                            if (calculateLevel > maxSkillLevel) {
                                player.sendMessage("current " + currentLevel);
                                player.sendMessage("caclu " + calculateLevel);
                                player.sendMessage("max " + maxSkillLevel);
                                player.sendMessage(ChatColor.YELLOW + "Kỹ năng đã đạt cấp tối đa! 2");
                                return; // Không cho phép tăng level nữa
                            }

                            int totalSkillPoints = getTotalSkillPointsFromLore(player);

                            if (totalSkillPoints == 0) {
                                player.sendMessage(ChatColor.RED + "Bạn không đủ điểm kỹ năng để thực hiện tăng cấp!");
                                return;
                            }

                            // Cập nhật lore với level mới
                            lore.set(i, ChatColor.translateAlternateColorCodes('&', "  &c• &fLevel: &a" + currentLevel + " &8(&9+" + newLevel + "&8)"));

                            meta.setLore(lore);
                            item.setItemMeta(meta);

                            // Giảm điểm kỹ năng của người chơi
                            decreaseTotalSkillPointsLore(player, 1);

                        } catch (NumberFormatException e) {
                            player.sendMessage(ChatColor.RED + "Lỗi: Không thể chuyển đổi cấp độ kỹ năng. Kiểm tra dữ liệu.");
                            e.printStackTrace();
                        }
                    }

                }
            }
        }
    }

    private void decreaseTotalSkillPointsLore(Player player, int decreaseAmount) {
        Inventory inventory = player.getOpenInventory().getTopInventory();
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack item = inventory.getItem(slot);
            if (item != null && item.hasItemMeta()) {
                ItemMeta meta = item.getItemMeta();
                if (meta != null && meta.hasLore()) {
                    List<String> lore = new ArrayList<>(meta.getLore()); // Lấy một bản sao của lore để tránh thay đổi trực tiếp
                    boolean updated = false;
                    for (int i = 0; i < lore.size(); i++) {
                        String line = lore.get(i);
                        String strippedLine = ChatColor.stripColor(line); // Loại bỏ mã màu
                        if (strippedLine.contains("Skill Points:")) {
                            String[] parts = strippedLine.split(": ");
                            int currentPoints = Integer.parseInt(parts[1]); // Phân tích số điểm hiện tại

                            // Kiểm tra để đảm bảo không giảm điểm xuống dưới 0
                            if (currentPoints < decreaseAmount) {
                                player.sendMessage(ChatColor.RED + "Bạn không đủ điểm kỹ năng để giảm!");
                                return; // Không thực hiện giảm nếu không đủ điểm
                            }

                            int newPoints = currentPoints - decreaseAmount; // Giảm điểm kỹ năng
                            lore.set(i, ChatColor.translateAlternateColorCodes('&', "  &c• &fSkill Points: &a" + newPoints));
                            meta.setLore(lore);
                            item.setItemMeta(meta);
                            updated = true;
                            break; // Đảm bảo chỉ cập nhật một lần cho mỗi item
                        }
                    }
                    if (updated) {
                        // Cập nhật lại item trong GUI
                        inventory.setItem(slot, item);
                    }
                }
            }
        }
    }


    private int getTotalSkillPointsFromLore(Player player) {
        Inventory inventory = player.getOpenInventory().getTopInventory();
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack item = inventory.getItem(slot);
            if (item != null && item.hasItemMeta()) {
                ItemMeta meta = item.getItemMeta();
                if (meta != null && meta.hasLore()) {
                    List<String> lore = meta.getLore();
                    for (String line : lore) {
                        // Loại bỏ mã màu trước khi phân tích cú pháp
                        String strippedLine = ChatColor.stripColor(line);

                        if (strippedLine.contains("Skill Points:")) {
                            String[] parts = strippedLine.split(": ");
                            try {
                                return Integer.parseInt(parts[1]);
                            } catch (NumberFormatException e) {
                                player.sendMessage(ChatColor.RED + "Lỗi: Không thể lấy điểm kỹ năng từ lore.");
                                e.printStackTrace();
                            }
                        }
                    }
                }
            }
        }
        return 0; // Trả về 0 nếu không tìm thấy lore "Skill Points:"
    }


    private void applySkillPassive(Player player, String itemName, int newlevel){
        // Gọi phương thức applyPassiveKiemVuTinhThong
        if (itemName.equals("Kiếm Vũ Tinh Thông")) { // Thay đổi tên nếu cần
            KiemVuTinhThong skill = new KiemVuTinhThong("Kiếm Vũ Tinh Thông", 15, 0, 0, 0, "KIEMKHACH", newlevel, 5, 123, "", null);
            skill.applyPassiveKiemVuTinhThong(player);
        }

        if (itemName.equals("Khí Thế Bùng Nổ")){
            KhiTheBungNo skill = new KhiTheBungNo("Khí Thế Bùng Nổ", 20,0,0,0, "XATHU", newlevel, 5, 123, "", null);
            skill.applyPassiveKhiTheBungNo(player);
        }

        if (itemName.equals("Cố Thủ")){
            CoThu skill = new CoThu("Cố Thủ", 20, 0,0,0, "KISI", newlevel, 5, 123, "", null);
            skill.applyCoThu(player);
        }

        if (itemName.equals("Tinh Hoa Pháp Thuật")){
            TinhHoaPhapThuat skill = new TinhHoaPhapThuat("Tinh Hoa Pháp Thuật", 40, 0,0,0, "PHAPSUNGUYENTO", newlevel, 10, 123, "", null);
            skill.applyTinhHoaPhapThuat(player);

        }

    }

    //cast skill
    @EventHandler
    public void onCastSkill(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        String playerClass = PlayerDataManager.getPlayerClass(player);
        // Kiểm tra nếu player đang trong trạng thái casting
        if (!CastManager.isCasting(player.getName())) {
            return; // Nếu không trong trạng thái casting thì không xử lý
        }

        // Kiểm tra nếu action đến từ tay chính (main hand)
        if (event.getHand() == EquipmentSlot.HAND) {
            ItemStack item = player.getInventory().getItemInMainHand();
            String requiredClassList = PlayerDataManager.getRequiredClass(item);

            if (!ItemManager.isClassAllowed(playerClass, requiredClassList)) {
                player.sendMessage(Main.getPlugin().getMessage("message.skills.member.skill_wrong_weapon", null));
                event.setCancelled(true); // Hủy sự kiện nếu class không khớp
                return;
            }

            // Kiểm tra nếu người chơi click chuột trái
            if (event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK) {
                // Người chơi nhấn chuột trái - "L"
                CastManager.addCastEvent(player.getName(), "L");
//                displayHologramWithEffect(player, "L");
                event.setCancelled(true); // Hủy sự kiện nếu xử lý chuột trái
            }
            // Kiểm tra nếu người chơi click chuột phải
            else if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
                // Người chơi nhấn chuột phải - "R"
                CastManager.addCastEvent(player.getName(), "R");
//                displayHologramWithEffect(player, "R");
                event.setCancelled(true); // Hủy sự kiện nếu xử lý chuột phải
            }
        }
    }

//    public static void displayHologramWithEffect(Player player, String castType) {
//        // Lấy vị trí và hướng nhìn của player
//        Location playerLocation = player.getLocation();
//        Vector direction = playerLocation.getDirection().normalize(); // Hướng nhìn của player
//
//        // Tính toán vị trí ngay phía trước mặt player (1 block trước và 1.5 block cao)
//        Location hologramLocation = playerLocation.add(direction.multiply(1)).add(0, 1.2, 0); // Dịch lên trục Y và hướng về trước mặt
//
//        // Tạo hiệu ứng khói ngay vị trí
//        hologramLocation.getWorld().spawnParticle(Particle.SMOKE_NORMAL, hologramLocation, 20, 0.3, 0.3, 0.3, 0);
//
//        // Tạo message hologram (chữ "L" hoặc "R")
//        String hologramMessage = "§f" + castType;
//
//        // Tạo và di chuyển hologram theo player
//        String hologramName = "Holo_" + player.getUniqueId() + "_" + System.nanoTime(); // Đặt tên duy nhất
//        createMovingHologram(player, hologramLocation, hologramMessage, hologramName);
//    }

    private static void createMovingHologram(Player player, Location location, String message, String hologramName) {
        try {
            // Xóa hologram cũ nếu tồn tại
            deleteHologram(hologramName);

            // Tạo hologram mới
            Hologram hologram = DHAPI.createHologram(hologramName, location);
            DHAPI.addHologramLine(hologram, message);

            // Tạo một BukkitRunnable để cập nhật vị trí hologram
            BukkitRunnable moveTask = new BukkitRunnable() {
                @Override
                public void run() {
                    if (!player.isOnline() || PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
                        this.cancel(); // Dừng nếu player offline hoặc chết
                        return;
                    }

                    // Lấy vị trí và hướng nhìn của player
                    Location playerLocation = player.getLocation();
                    Vector direction = playerLocation.getDirection().normalize(); // Hướng nhìn của player

                    // Tính toán vị trí mới (1 block trước mặt, 1.5 block cao)
                    Location updatedLocation = playerLocation.add(direction.multiply(1)).add(0, 1.2, 0);

                    // Di chuyển hologram tới vị trí mới
                    DHAPI.moveHologram(hologram, updatedLocation);
                }
            };
            moveTask.runTaskTimer(Main.getPlugin(), 0L, 5L); // Chạy task mỗi 5 ticks

            // Tạo hiệu ứng tại vị trí hologram
            BukkitRunnable effectTask = new BukkitRunnable() {
                @Override
                public void run() {
                    if (hologram == null || PlayerDeathManager.isPlayerDead(player.getUniqueId())) {
                        this.cancel(); // Dừng nếu hologram null
                        return;
                    }

                    // Thêm hiệu ứng redstone màu đỏ tại vị trí hiện tại của hologram
                    Location effectLocation = hologram.getLocation().clone();
                    Particle.DustOptions redDust = new Particle.DustOptions(Color.RED, 1.0F); // Màu đỏ, kích thước hạt 1.0
                    effectLocation.getWorld().spawnParticle(Particle.REDSTONE, effectLocation, 10, 0.2, 0.2, 0.2, redDust);
                }
            };
            effectTask.runTaskTimer(Main.getPlugin(), 0L, 5L); // Chạy task mỗi 5 ticks


            // Xóa hologram và các task liên quan sau 1 giây
            Bukkit.getScheduler().runTaskLater(Main.getPlugin(), () -> {
                deleteHologram(hologramName);
                moveTask.cancel();
                effectTask.cancel();
            }, 20L); // 1 giây = 2 ticks

        } catch (Exception e) {
            Bukkit.getLogger().severe("Failed to create moving hologram: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void deleteHologram(String hologramName) {
        try {
            // Xóa hologram
            Hologram hologram = DHAPI.getHologram(hologramName);
            if (hologram != null) {
                hologram.delete();
            }
        } catch (Exception e) {
            Bukkit.getLogger().severe("Failed to delete hologram: " + hologramName);
            e.printStackTrace();
        }
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent event) {
        String msg = event.getMessage();
        String[] args = msg.split(" ");

        if (args.length == 0) return;

        String cmd = args[0].toLowerCase();
        if (!cmd.equals("/thor") && !cmd.equals("/smite")) return;

        event.setCancelled(true);
        Player sender = event.getPlayer();

        if (args.length < 2) {
            sender.sendMessage("§cCú pháp: " + cmd + " <player>");
            return;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage("§cKhông tìm thấy người chơi tên: §e" + args[1]);
            return;
        }

        // xử lý riêng từng command
        if (cmd.equals("/thor")) {
            // ✅ Hiển thị hiệu ứng riêng cho THOR
            SkillManager.itemdisplaySkill(target, null, Material.PAPER, 2686, 2694, 3, 0, 0, 0, 0);
            DamageSystem.dealDamage(sender, target, 3, true, false, 1.6);

            target.getWorld().playSound(target.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1f, 1.2f);
            sender.getWorld().playSound(sender.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 2f);

        } else if (cmd.equals("/smite")) {
            // ✅ Hiệu ứng riêng cho SMITE
            target.getWorld().strikeLightningEffect(target.getLocation());
            DamageSystem.dealDamage(sender, target, 5, true, false, 1.8);

            sender.sendMessage("§6⚡ Bạn đã giáng sét vào §e" + target.getName());
        }
    }


}