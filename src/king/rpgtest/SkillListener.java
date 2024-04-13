package king.rpgtest;

import king.rpgtest.PlayerData.PlayerDataListener;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;

public class SkillListener implements Listener {

    private final SkillManager skillManager;
    private final Map<Player, Integer> previousHotbarSlots; // Lưu trữ slot hotbar trước đó của mỗi người chơi

    public SkillListener(SkillManager skillManager) {
        this.skillManager = skillManager;
        this.previousHotbarSlots = new HashMap<>();
    }

    @EventHandler
    public void onDatSkill(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        Inventory clickedInventory = event.getClickedInventory();
        ItemStack clickedItem = event.getCurrentItem();

        //System.out.println("Clicked inventory: " + clickedInventory);
        //System.out.println("Event view title: " + event.getView().getTitle());
        //System.out.println("Slot: " + event.getSlot());
        //System.out.println("Clicked item: " + clickedItem);

        if (clickedInventory != null && event.getView().getTitle().equals("Kỹ năng")) {
            Inventory clickedInv = event.getClickedInventory();
            if (clickedInv != null && clickedInv.equals(event.getView().getBottomInventory())) {
                // Kiểm tra nếu clickedInventory là bottom inventory
                if(event.getSlot() > 2 && event.getSlot() < 9){
                    if(clickedItem != null && !SkillManager.isSkillItem(clickedItem)){
                        event.setCancelled(true);
                        return;
                    }
                }else{
                    event.setCancelled(true);
                    return;
                }
            }
        }else{
            Inventory clickedInv = event.getClickedInventory();
            if(clickedInv != null && clickedInv.equals(event.getView().getBottomInventory())){
                if(event.getSlot() > 2 && event.getSlot() < 9){
                    event.setCancelled(true);
                    return;
                }
            }
        }
    }

    @EventHandler
    public void onPlayerItemHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        int newHotbarSlot = event.getNewSlot();

        // Lưu trạng thái slot hotbar trước đó của người chơi
        previousHotbarSlots.put(player, event.getPreviousSlot());

        ItemStack item = player.getInventory().getItem(newHotbarSlot);

        boolean vukhiPhuHop = laVuKhiPhuHopChoClass(player, getPlayerClass(player));

        // Kiểm tra xem slot hotbar mới không nằm trong khoảng từ 2 đến 8 và không có kỹ năng
        if (newHotbarSlot > 2 && newHotbarSlot < 9 && (item == null || !item.hasItemMeta())) {
            player.sendMessage("Slot này không chứa kỹ năng.");
            player.getInventory().setHeldItemSlot(previousHotbarSlots.get(player));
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
                        // Thực hiện các hành động khác ở đây nếu cần thiết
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
    public void onClaerSkills(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        Inventory clickedInventory = event.getClickedInventory();
        ItemStack clickedItem = event.getCurrentItem();
        if(clickedInventory != null && event.getView().getTitle().equals("Kỹ năng")){
            if (clickedItem != null && clickedItem.getItemMeta() != null) {
                String displayName = clickedItem.getItemMeta().getDisplayName();
                if (displayName != null && displayName.equals("Clear Hotbar")) {
                    event.setCancelled(true);
                    // Clear hotbar từ slot 3 đến slot 8
                    for (int i = 3; i <= 8; i++) {
                        player.getInventory().setItem(i, null);
                    }

                    // Tạo lại GUI kỹ năng với danh sách kỹ năng mới và mở nó cho người chơi
                    Inventory newSkillGui = SkillGui.createSkillGui(player, SkillManager.getSkillsList(), "Kỹ năng");
                    player.openInventory(newSkillGui);
                }
            }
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
            if (className.equals("Hiepkhach") || className.equals("PhapSuNguyenTo")) {
                assignClassPermission(player, className);
                removePreviousClassPermissions(player);
                player.sendMessage("Bạn đã chọn class " + className + " thành công!");
                player.closeInventory();
            }
        }
    }

    private void assignClassPermission(Player player, String className) {
        String command = "lp user " + player.getName() + " permission set rpg.class." + className.toLowerCase() + " true";
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
    }

    private void removePreviousClassPermissions(Player player) {
        String command = "lp user " + player.getName() + " meta removeprefix 1 rpg.class.";
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
        command = "lp user " + player.getName() + " meta removesuffix 1 rpg.class.";
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
    }

    private String getPlayerClass(Player player) {
        if (player.hasPermission("rpg.class.hiepkhach")) {
            return "hiepkhach";
        } else if (player.hasPermission("rpg.class.phapsunguyento")) {
            return "phapsunguyento";
        }else if(player.hasPermission("rpg.class.bacthayphaosung")) {
            return "bacthayphaosung";
        }
        // Nếu không có class nào được tìm thấy, trả về null hoặc một giá trị mặc định khác
        return null;
    }

    private boolean laVuKhiPhuHopChoClass(Player player, String tenClass) {
        ItemStack heldItem = player.getInventory().getItemInMainHand();
        if (tenClass.equalsIgnoreCase("hiepkhach")) {
            return heldItem != null && heldItem.getType() == Material.IRON_SWORD;
        } else if (tenClass.equalsIgnoreCase("phapsunguyento")) {
            return heldItem != null && heldItem.getType() == Material.WOODEN_SWORD;
        } else if (tenClass.equalsIgnoreCase("bacthayphaosung")){
            return heldItem != null && heldItem.getType() == Material.BOW;
        }
        return false;
    }

}