package king.rpgtest.SkillSystem;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class SkillListener implements Listener {

    private final SkillManager skillManager;
    private final Map<Player, Integer> previousHotbarSlots; // Lưu trữ slot hotbar trước đó của mỗi người chơi

    public SkillListener(SkillManager skillManager) {
        this.skillManager = skillManager;
        this.previousHotbarSlots = new HashMap<>();
    }

    @EventHandler
    public void clickGuiSkills(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getTitle();
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());

        if (title.equalsIgnoreCase("Kỹ năng" + " (" + playerData.getCLASS() + ")")) {
            int slotClicked = event.getRawSlot();
            if(slotClicked >= 54){
                event.setCancelled(true);
                return;
            }

            if (slotClicked == 17) {
                player.openInventory(SkillGui.createSkillTree(player, skillManager.getSkillsList()));
                return;
            }
        }
    }

    @EventHandler
    public void clickSkillTre(InventoryClickEvent event){
        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getTitle();
        PlayerData playerdata = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        if(title.contains("Cây Kỹ Năng: " + playerdata.getCLASS())){
            event.setCancelled(true);

            int clickedSlot = event.getRawSlot();

            // Nếu người chơi click vào slot 8 (vị trí danh sách kỹ năng), mở GUI kỹ năng
            if (clickedSlot == 8) {
                player.openInventory(SkillGui.createSkillGui(player, skillManager.getSkillsList(), "Kỹ năng"));

            }
        }
    }

    @EventHandler
    public void onPlayerItemHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        int newHotbarSlot = event.getNewSlot();

        if(player.getGameMode() == GameMode.CREATIVE){
            return;
        }

        previousHotbarSlots.put(player, event.getPreviousSlot());

        ItemStack item = player.getInventory().getItem(newHotbarSlot);

        boolean vukhiPhuHop = laVuKhiPhuHopChoClass(player, getPlayerClass(player));

        // Kiểm tra xem slot hotbar mới không nằm trong khoảng từ 2 đến 8 và không có kỹ năng
        if (newHotbarSlot > 2 && newHotbarSlot < 9 && (item == null || !item.hasItemMeta())) {
            player.sendMessage("Slot này không chứa kỹ năng.");
            if (previousHotbarSlots.get(player) > 2 && previousHotbarSlots.get(player) < 9) {
                // Nếu previousHotbarSlots nằm trong khoảng từ slot 3 đến slot 8, chuyển về slot 1
                player.getInventory().setHeldItemSlot(0); // Slot 1 có index là 0
            } else {
                player.getInventory().setHeldItemSlot(previousHotbarSlots.get(player));
            }
            return;
        }


        if (item != null && item.hasItemMeta()) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null && meta.hasDisplayName()) {
                String skillName = meta.getDisplayName();
                Skill skill = skillManager.getSkillByName(skillName);
                if (skill != null) {

                    if (!vukhiPhuHop) {
                        player.sendMessage("Bạn không đang cầm loại vũ khí phù hợp cho class của mình.");
                        player.getInventory().setHeldItemSlot(previousHotbarSlots.get(player));
                        return;
                    }

                    int skillIndex = skillManager.getSkillsList().indexOf(skill); // Lấy index của kỹ năng trong danh sách
                    if (skillIndex != -1) { // Kiểm tra nếu index hợp lệ
                        if (skillManager.hasCooldown(player, skill.getName())) {
                            long cooldown = skillManager.getRemainingCooldown(player, skill.getName());
                            player.sendMessage("Kỹ năng của bạn đang trong thời gian cooldown. Thời gian còn lại: " + cooldown + " giây");
                            player.getInventory().setHeldItemSlot(previousHotbarSlots.get(player));
                        } else {
                            long cooldown = skillManager.useSkill(player, skillIndex, newHotbarSlot); // Sử dụng useSkill từ SkillManager
                            if (cooldown == -1) {
                                // Nếu có lỗi khi sử dụng kỹ năng (ví dụ: index không hợp lệ), bạn có thể xử lý ở đây
                                player.sendMessage("Có lỗi xảy ra khi sử dụng kỹ năng.");
                                player.getInventory().setHeldItemSlot(previousHotbarSlots.get(player));
                                return;
                            }
                            if (cooldown > 0) {
                                //player.sendMessage("Bạn đã kích hoạt kỹ năng " + skillName);
                                player.getInventory().setHeldItemSlot(previousHotbarSlots.get(player));
                            }
                        }
                    } else {
                        player.sendMessage("Không tìm thấy kỹ năng trong danh sách.");
                    }
                }
            }
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event){
        Player player = event.getPlayer();
        skillManager.removeCooldown(player);
        PlayerDataManager.savePlayerDataonCache(player);
    }

    @EventHandler
    public void onAcceptClick(InventoryClickEvent event) {
        String title = event.getView().getTitle();
        Player player = (Player) event.getWhoClicked();
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());

        if (title.startsWith("Kỹ năng")) {
            Inventory clickedInventory = event.getClickedInventory();
            int slotClicked = event.getRawSlot();

            // Kiểm tra xem người chơi có click vào item "đồng ý" ở slot 52 không
            if (slotClicked == 52) {
                // Kiểm tra xem PlayerData có tồn tại không
                if (playerData != null) {
                    System.out.println("Debug: PlayerData found.");

                    // Duyệt qua các slot từ 45 đến 50 để kiểm tra xem có item không
                    for (int slot = 45; slot <= 50; slot++) {
                        ItemStack item = clickedInventory.getItem(slot);
                        if (item != null && item.getType() != Material.AIR) {
                            // Lưu tên của item vào cache của player
                            String itemName = item.getItemMeta().getDisplayName();
                            playerData.getSLOTSKILL().put(slot, itemName);
                        } else {
                            playerData.getSLOTSKILL().put(slot, "");
                        }
                    }

                    // Lưu PlayerData đã được cập nhật lại vào cache
                    PlayerDataManager.savePlayerData(playerData);
                    player.closeInventory();
                    PlayerDataManager.displaySkills(player); // Load lại hotbar sau khi cập nhật kỹ năng
                } else {
                    System.out.println("Debug: PlayerData not found.");
                    // Nếu không tìm thấy PlayerData, bạn có thể thông báo cho người chơi hoặc thực hiện các xử lý phù hợp khác
                    player.sendMessage("Không thể tìm thấy dữ liệu của bạn. Vui lòng thử lại sau.");
                }
            }
        }
    }


    @EventHandler
    public void onClearSkills(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();

        Inventory clickedInventory = event.getInventory(); // Thay đổi này
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedInventory != null && event.getView().getTitle().startsWith("Kỹ năng")) {
            if (clickedItem != null && clickedItem.getItemMeta() != null) {
                String displayName = clickedItem.getItemMeta().getDisplayName();
                if (displayName != null && displayName.startsWith("Clear Hotbar")) {
                    event.setCancelled(true);
                    // Clear hotbar từ slot 3 đến slot 8
                    for (int i = 3; i <= 8; i++) {
                        player.getInventory().setItem(i, null);
                    }
                    PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
                    playerData.clearSkills();

                    // Tạo lại GUI kỹ năng với danh sách kỹ năng mới và mở nó cho người chơi
                    Inventory newSkillGui = SkillGui.createSkillGui(player, SkillManager.getSkillsList(), "Kỹ năng");
                    player.openInventory(newSkillGui);

                    // Hiển thị lại các kỹ năng trong hotbar sau khi đã clear
                    PlayerDataManager.displaySkills(player);
                }
            }
        }
    }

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

        if (event.getView().getTitle().equals("Chọn Class")) {
            event.setCancelled(true);

            String className = clickedItem.getItemMeta().getDisplayName();
            String CLASSNAME = className.toUpperCase();
            setPlayerClass(player, CLASSNAME);
            player.sendMessage("Bạn đã chọn class thành công");
            player.closeInventory();
        }
    }

    private void setPlayerClass(Player player, String className) {
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());

        if(playerData != null){
            playerData.setCLASS(className);
            PlayerDataManager.getPlayerDataCache().put(player.getUniqueId(), playerData);
        }
    }

    private String getPlayerClass(Player player) {
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        String playerClass = playerData.getCLASS();

        if (playerClass != null) {
            switch (playerClass) {
                case "HIEPKHACH":
                    return "HIEPKHACH";
                case "PHAPSUNGUYENTO":
                    return "PHAPSUNGUYENTO";
                case "BACTHAYPHAOSUNG":
                    return "BACTHAYPHAOSUNG";
                default:
                    return "NEWBIE";
            }
        } else {
            return "NEWBIE"; // Thêm câu lệnh return ở đây
        }
    }


    private boolean laVuKhiPhuHopChoClass(Player player, String tenClass) {
        String playerClass = getPlayerClass(player); // Lấy class của người chơi

        if (playerClass != null) {
            if (tenClass.equalsIgnoreCase(playerClass)) {
                ItemStack heldItem = player.getInventory().getItemInMainHand();
                switch (playerClass) {
                    case "HIEPKHACH":
                        return heldItem != null && heldItem.getType() == Material.IRON_SWORD;
                    case "PHAPSUNGUYENTO":
                        return heldItem != null && heldItem.getType() == Material.WOODEN_SWORD;
                    case "BACTHAYPHAOSUNG":
                        return heldItem != null && heldItem.getType() == Material.BOW;
                }
            }
        }
        return false;
    }

    //Huỷ bỏ sự kiện click vào item ở slot 4 > 9 ở hotbar player khi mở inventory (E)
    @EventHandler
    public void onClickSlot49(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        Inventory clickedInventory = event.getClickedInventory();
        int clickedSlot = event.getRawSlot();

        if (clickedInventory != null && clickedInventory.equals(player.getInventory())) {
            if (clickedSlot >= 39) {
                if(player.getGameMode() != GameMode.CREATIVE){
                    event.setCancelled(true);
                    //player.sendMessage(ChatColor.RED + "Bạn không thể click vào slot này trong inventory của mình!");
                    //player.sendMessage("Slot : " + clickedSlot);
                }
            }
        }
    }

}