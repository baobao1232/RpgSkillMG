package king.rpgtest.ItemSystem.ItemUpdate;

import com.google.gson.Gson;
import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public class ItemUpdateListener implements Listener {
    private final ItemManager itemManager;

    public ItemUpdateListener(ItemManager itemManager){
        this.itemManager = itemManager;
    }
    //TODO:: lam tiep cuong hoa nha
    @EventHandler
    public void GuiCuongHoa(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        Inventory inventoryClick = event.getClickedInventory();
        String title = event.getView().getTitle();

        if (inventoryClick != null && title.contains("Cường Hoá")) {
            event.setCancelled(true);
            int rawSlot = event.getRawSlot();
            ItemStack clickedItem = event.getCurrentItem();
            ItemStack itemInSlot10 = event.getView().getItem(10);
            ItemStack itemInSlot14 = event.getView().getItem(14);

            if (rawSlot == 16) { // Nếu người chơi click vào slot 16
                DongyCuongHoa(player, clickedItem, itemInSlot10, itemInSlot14);
            } else if (ClickSlotCuongHoa(rawSlot)) {
                if (clickedItem != null) {
                    moveItemToPlayerInventory(player, clickedItem);
                    inventoryClick.setItem(rawSlot, null);
                }
            } else {
                if (clickedItem != null) { // Di chuyển dòng này lên trước các điều kiện
                    String daCuongHoa = itemManager.isDaCuongHa(clickedItem);
                    if (itemManager.isWeapon(clickedItem)) {
                        if (itemInSlot10 == null) {
                            player.getOpenInventory().setItem(10, clickedItem);
                            event.setCurrentItem(null);
                        }else{
                            moveItemToPlayerInventory(player, itemInSlot10);
                            player.getOpenInventory().setItem(10, clickedItem);
                            event.setCurrentItem(null);
                        }
                    } else if (itemManager.isArmor(clickedItem)) {
                        if (itemInSlot10 == null) {
                            player.getOpenInventory().setItem(10, clickedItem);
                            event.setCurrentItem(null);
                        }else{
                            moveItemToPlayerInventory(player, itemInSlot10);
                            player.getOpenInventory().setItem(10, clickedItem);
                            event.setCurrentItem(null);
                        }
                    } else if (daCuongHoa.equals("weapon") || daCuongHoa.equals("armor")) {
                        if (itemInSlot10 == null) {
                            player.sendMessage("Vui lòng bỏ item cần cường hoá vào trước");
                        } else {
                            String isDaCuongHoa = itemManager.isDaCuongHa(clickedItem);
                            if (itemManager.isWeapon(itemInSlot10)) {
                                if(isDaCuongHoa.equals("weapon")){
                                    if(itemInSlot14 == null){
                                        player.getOpenInventory().setItem(14, clickedItem);
                                        event.setCurrentItem(null);
                                    }else{
                                        moveItemToPlayerInventory(player, itemInSlot14);
                                        player.getOpenInventory().setItem(14, clickedItem);
                                        event.setCurrentItem(null);
                                    }
                                }else{
                                    player.sendMessage("Vui lòng sử dụng đúng loại đá cường hoá");
                                }
                            } else if (itemManager.isArmor(itemInSlot10)) {
                                if(isDaCuongHoa.equals("armor")){
                                    if(itemInSlot14 == null){
                                        player.getOpenInventory().setItem(14, clickedItem);
                                        event.setCurrentItem(null);
                                    }else{
                                        moveItemToPlayerInventory(player, itemInSlot14);
                                        player.getOpenInventory().setItem(14, clickedItem);
                                        event.setCurrentItem(null);
                                    }
                                }else{
                                    player.sendMessage("Vui lòng sử dụng đúng loại đá cường hoá");
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @EventHandler
    public void DongGuiCuongHoa(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        Inventory inventory = event.getInventory();
        String title = event.getView().getTitle();

        if (title.contains("Cường Hoá")) {
            // Lặp qua các slot cần kiểm tra và di chuyển item
            int[] slotsToCheck = {10, 12, 14};
            for (int slot : slotsToCheck) {
                ItemStack item = inventory.getItem(slot);
                if (item != null && item.getType() != Material.AIR) {
                    // Di chuyển item vào kho chứa của người chơi
                    moveItemToPlayerInventory(player, item);
                }
            }
        }
    }
    private void DongyCuongHoa(Player player, ItemStack clickedItem, ItemStack itemInSlot10, ItemStack itemInSlot14) {
        if (itemInSlot10 == null && itemInSlot14 == null) {
            player.sendMessage("Vui lòng bỏ vật phẩm muốn cường hoá và đá cường hoá vào.");
            return;
        }

        PersistentDataContainer itemContainer = itemInSlot10.getItemMeta().getPersistentDataContainer();
        if (!itemContainer.has(new NamespacedKey(Main.getPlugin(), "lvcuonghoa"), PersistentDataType.INTEGER)) {
            player.sendMessage("Không tìm thấy thông tin cường hoá trên vật phẩm.");
            return;
        }
        int itemCuongHoaLevel = itemContainer.get(new NamespacedKey(Main.getPlugin(), "lvcuonghoa"), PersistentDataType.INTEGER);

        // Lấy metadata của đá cường hoá từ update_lv
        PersistentDataContainer stoneContainer = itemInSlot14.getItemMeta().getPersistentDataContainer();
        if (!stoneContainer.has(new NamespacedKey(Main.getPlugin(), "update_lv"), PersistentDataType.INTEGER)) {
            player.sendMessage("Không tìm thấy thông tin cường hoá trên đá cường hoá.");
            return;
        }
        int stoneCuongHoaLevel = stoneContainer.get(new NamespacedKey(Main.getPlugin(), "update_lv"), PersistentDataType.INTEGER);

        // Kiểm tra xem cấp độ cường hoá của vật phẩm hợp lệ với đá cường hoá không
        if (!isCuongHoaLevelValid(itemCuongHoaLevel, stoneCuongHoaLevel)) {
            player.sendMessage("Cấp độ cường hoá của vật phẩm không phù hợp với đá cường hoá.");
            return;
        }

        // Tiếp tục quá trình cường hoá với đá cường hoá đã chọn
        //player.sendMessage("Cấp độ cường hoá của vật phẩm phù hợp với đá cường hoá.");
        continueCuongHoaProcess(player, itemInSlot10, itemInSlot14);
    }

    // Phương thức kiểm tra xem cấp độ cường hoá của vật phẩm hợp lệ với đá cường hoá không
    private boolean isCuongHoaLevelValid(int itemCuongHoaLevel, int stoneCuongHoaLevel) {
        // Đưa ra logic kiểm tra xem cấp độ cường hoá của vật phẩm có hợp lệ với đá cường hoá không
        if (stoneCuongHoaLevel == 1 && itemCuongHoaLevel < 3) {
            return true;
        } else if (stoneCuongHoaLevel == 2 && itemCuongHoaLevel >= 3 && itemCuongHoaLevel < 6) {
            return true;
        } else if (stoneCuongHoaLevel == 3 && itemCuongHoaLevel >= 6 && itemCuongHoaLevel < 9) {
            return true;
        }
        return false;
    }

    // Phương thức tiếp tục quá trình cường hoá với đá cường hoá đã chọn
    private void continueCuongHoaProcess(Player player, ItemStack itemToUpgrade, ItemStack cuongHoaStone) {
        // Lấy danh sách các stats có trong item
        HashMap<String, Integer> itemStats = itemManager.getItemStats(itemToUpgrade);

        // Danh sách các stats đã thay đổi
        List<String> changedStats = new ArrayList<>();

        // Chạy random để chọn một dòng stats
        Random random = new Random();
        List<String> statNames = new ArrayList<>(itemStats.keySet());
        String selectedStat = statNames.get(random.nextInt(statNames.size()));

        // Lấy giá trị hiện tại của dòng stats được chọn
        int currentValue = itemStats.get(selectedStat);

        // Tăng giá trị của dòng stats lên 20%
        double increasedValue = currentValue * 0.2;
        int newStatValue = currentValue + (int) increasedValue;

        // Kiểm tra xem dòng stats được chọn có giá trị ban đầu lớn hơn 0 và giá trị tăng phải lớn hơn 0
        if (currentValue > 0 && increasedValue > 0) {
            // Cộng vào chỉ số tương ứng của item
            addOrUpdateItemStat(itemToUpgrade, selectedStat, newStatValue);

            // Thêm dòng stats vào danh sách đã thay đổi
            changedStats.add(selectedStat);

            // Cập nhật lore của stats đã nâng cấp
            updateItemLore(player, itemToUpgrade, selectedStat, (int) increasedValue);
        }

        // Tăng lvcuonghoa lên 1
        increaseCuongHoaLevel(itemToUpgrade);
        // Xoá các item ở slot 10, 12, 14
        player.getOpenInventory().setItem(10, null); // Slot 10
        player.getOpenInventory().setItem(12, null); // Slot 12
        player.getOpenInventory().setItem(14, null); // Slot 14

        // Thêm item mới đã được cường hoá vào inventory của người chơi
        ItemStack newItem = itemToUpgrade.clone();
        ItemMeta meta = newItem.getItemMeta();
        if (meta != null) {
            int currentLevel = getCurrentCuongHoaLevel(itemToUpgrade);
            String oldName = meta.getDisplayName();
            String newName = updateItemName(oldName, currentLevel);
            meta.setDisplayName(newName);

            // Debug: In ra tên mới của item
            player.sendMessage("Tên mới của item: " + newName);

            // Debug: In ra thông tin về stats được tăng
            for (String stat : changedStats) {
                player.sendMessage("Stats '" + stat + "' được tăng thêm " + (int) increasedValue + " điểm.");
            }

            // Debug: In ra danh sách lore của item
            List<String> updatedLore = meta.getLore();
            if (updatedLore != null) {
                for (String loreLine : updatedLore) {
                    player.sendMessage("Lore mới của item: " + loreLine);
                }
            } else {
                player.sendMessage("Item không có lore sau khi cập nhật.");
            }

            newItem.setItemMeta(meta);
            player.getInventory().addItem(newItem);
        }

        player.sendMessage("Vật phẩm đã được cường hoá thành công!");
    }

    private void updateItemLore(Player player, ItemStack itemStack, String statName, int newValue) {
        ItemMeta meta = itemStack.getItemMeta();
        if (meta != null) {
            List<String> lore = meta.getLore();
            if (lore != null) {
                for (int i = 0; i < lore.size(); i++) {
                    String line = lore.get(i);
                    // Kiểm tra nếu dòng lore chứa tên stats đã nâng cấp
                    if (line.contains(statName)) {
                        // Tách phần giá trị cũ từ dòng lore
                        String[] parts = line.split(": ");
                        if (parts.length == 2) {
                            String oldValueString = parts[1].trim();
                            // Thêm giá trị mới vào dòng lore
                            lore.set(i, ChatColor.translateAlternateColorCodes('&', "&f  • " + statName + ": &e" + oldValueString + "(+ " + newValue + ")"));
                            break; // Thoát khỏi vòng lặp sau khi cập nhật dòng lore
                        }
                    }
                }
                // Cập nhật lại lore của item
                meta.setLore(lore);
                itemStack.setItemMeta(meta);
            }
        }
    }


    private void addOrUpdateItemStat(ItemStack itemStack, String statName, int newValue) {
        ItemMeta meta = itemStack.getItemMeta();
        if (meta != null) {
            PersistentDataContainer container = meta.getPersistentDataContainer();
            NamespacedKey statKey = new NamespacedKey(Main.getPlugin(), statName + "_UP");
            container.set(statKey, PersistentDataType.INTEGER, newValue);
            itemStack.setItemMeta(meta);
        }
    }

    private String updateItemName(String oldName, int level) {
        int indexOfPlus = oldName.lastIndexOf("+");
        if (indexOfPlus != -1) {
            // Tìm thấy dấu "+" trong tên item
            String newName = oldName.substring(0, indexOfPlus) + "+" + level;
            return newName;
        } else {
            // Không tìm thấy dấu "+", chỉ cần thêm số level vào cuối tên
            return oldName + " +" + level;
        }
    }

    private int getCurrentCuongHoaLevel(ItemStack itemStack) {
        ItemMeta meta = itemStack.getItemMeta();
        if (meta != null) {
            PersistentDataContainer container = meta.getPersistentDataContainer();
            NamespacedKey cuonghoaKey = new NamespacedKey(Main.getPlugin(), "lvcuonghoa");
            if (container.has(cuonghoaKey, PersistentDataType.INTEGER)) {
                return container.get(cuonghoaKey, PersistentDataType.INTEGER);
            }
        }
        return 0;
    }

    private void increaseCuongHoaLevel(ItemStack itemStack) {
        ItemMeta meta = itemStack.getItemMeta();
        if (meta != null) {
            PersistentDataContainer container = meta.getPersistentDataContainer();
            NamespacedKey cuonghoaKey = new NamespacedKey(Main.getPlugin(), "lvcuonghoa");
            if (container.has(cuonghoaKey, PersistentDataType.INTEGER)) {
                int currentLevel = container.get(cuonghoaKey, PersistentDataType.INTEGER);
                container.set(cuonghoaKey, PersistentDataType.INTEGER, currentLevel + 1);
                itemStack.setItemMeta(meta);
            }
        }
    }

    // Phương thức di chuyển item vào kho chứa của người chơi
    private void moveItemToPlayerInventory(Player player, ItemStack item) {
        HashMap<Integer, ItemStack> excessItems = player.getInventory().addItem(item);
        if (!excessItems.isEmpty()) {
            // Nếu không đủ chỗ trong kho chứa, thả item ra ngoài
            player.getWorld().dropItem(player.getLocation(), item);
            player.sendMessage("Kho chứa của bạn đã đầy, vật phẩm đã được thả ra ngoài.");
        } else {
            player.sendMessage("Vật phẩm đã được trả lại vào kho chứa.");
        }
    }

    private boolean ClickSlotCuongHoa(int rawSlot){
        return rawSlot == 10 || rawSlot == 12 || rawSlot == 14;
    }
}
