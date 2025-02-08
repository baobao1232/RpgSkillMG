package king.rpgtest.ItemSystem.ItemUpdate;

import com.google.gson.Gson;
import king.rpgtest.ItemSystem.ItemIdentifyGUI;
import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

public class ItemUpdateListener implements Listener {
    private final ItemManager itemManager;
    private final BukkitScheduler scheduler;
    private static final File configFile = new File(Main.getPlugin().getDataFolder(), "config.yml");
    private static final YamlConfiguration fileconfig = YamlConfiguration.loadConfiguration(configFile);
    private static final String guiName = fileconfig.getString("gui.update.name");

    public ItemUpdateListener(ItemManager itemManager){
        this.itemManager = itemManager;
        this.scheduler = Bukkit.getScheduler();
    }

    private BukkitTask cuongHoaTask;
    //TODO:: lam tiep cuong hoa nha
    @EventHandler
    public void GuiCuongHoa(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        Inventory inventoryClick = event.getClickedInventory();
        String title = event.getView().getOriginalTitle();

        if (inventoryClick != null && title.contains("Cường Hoá")) {
            event.setCancelled(true);
            int rawSlot = event.getRawSlot();
            player.sendMessage("slot: " + rawSlot);
            ItemStack clickedItem = event.getCurrentItem();
            ItemStack itemInSlot2 = event.getView().getItem(18); //item cường hoá 2
            ItemStack itemInSlot8 = event.getView().getItem(20); // đá cường hoá 8
            ItemStack itemInSlot4 = event.getView().getItem(13); // bùa bảo vệ item 4
            ItemStack itemInSlot6 = event.getView().getItem(31); //item tăng rate 6
            ItemStack itemInSlot19 = event.getView().getItem(24);  // đồng ý cường hoá 19

            if (rawSlot == 0){
                player.closeInventory();
                return;
            }
            if (rawSlot == 1 || rawSlot == 2){
                return;
            }
            if (rawSlot == 3 || rawSlot == 4){
                player.openInventory(ItemIdentifyGUI.createIdentifyGUI());
                return;
            }

            if (cuongHoaTask != null && !cuongHoaTask.isCancelled()) {
                // Hiển thị thông báo "Vui lòng đợi" ở subtitle
                player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_update_waiting", null));
                event.setCancelled(true); // Hủy sự kiện để ngăn chặn thao tác click vào GUI
                return; // Kết thúc xử lý sự kiện
            }

            if (rawSlot == 24) { // Nếu người chơi click vào slot đồng ý cường hoá
                if (cuongHoaTask != null) {
                    cuongHoaTask.cancel();
                }
                DongyCuongHoa(player, itemInSlot2, itemInSlot8, itemInSlot4, itemInSlot6, itemInSlot19);
                event.setCancelled(true);
            } else if (ClickSlotCuongHoa(rawSlot)) {
                if (clickedItem != null) {
                    itemManager.moveItemToPlayerInventory(player, clickedItem);
                    inventoryClick.setItem(rawSlot, null);
                }
            } else {
                if (clickedItem != null) {
                    String daCuongHoa = itemManager.isDaCuongHa(clickedItem);
                    if (itemManager.isWeapon(clickedItem) || itemManager.isArmor(clickedItem) || itemManager.isTrangSuc(clickedItem)) {

                        if(itemManager.isItemUnidentified(clickedItem)){
                            player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_unidentified", null));
                            return;
                        }
                        if (itemInSlot2 == null) {
                            player.getOpenInventory().setItem(18, clickedItem);
                            event.setCurrentItem(null);
                            double chance = getSuccessRate(getCurrentCuongHoaLevel(clickedItem));
                            weapconchance(chance,itemInSlot19);
                        } else {
                            itemManager.moveItemToPlayerInventory(player, itemInSlot2);
                            player.getOpenInventory().setItem(18, clickedItem);
                            event.setCurrentItem(null);
                            double chance = getSuccessRate(getCurrentCuongHoaLevel(clickedItem));
                            weapconchance(chance,itemInSlot19);
                        }
                    } else if (daCuongHoa.equals("weapon") || daCuongHoa.equals("armor") || daCuongHoa.equals("trangsuc")) {
                        if (itemInSlot2 == null) {
                            player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_update_noitem",null));
                        } else {
                            String isDaCuongHoa = itemManager.isDaCuongHa(clickedItem);
                            if (itemManager.isWeapon(itemInSlot2) || itemManager.isArmor(itemInSlot2) || itemManager.isTrangSuc(itemInSlot2)) {
                                if (isDaCuongHoa.equals("weapon") || isDaCuongHoa.equals("armor") || isDaCuongHoa.equals("trangsuc")) {
                                    if (itemInSlot8 == null) {
                                        player.getOpenInventory().setItem(20, clickedItem);
                                        event.setCurrentItem(null);
                                    } else {
                                        itemManager.moveItemToPlayerInventory(player, itemInSlot8);
                                        player.getOpenInventory().setItem(20, clickedItem);
                                        event.setCurrentItem(null);
                                    }
                                } else {
                                    player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_update_wrong",null));
                                }
                            }
                        }
                    }
                }
            }
            // Kiểm tra xem slot 12 có trống không
            if (itemInSlot4 == null || itemInSlot4.getType() == Material.AIR) {
                // Nếu slot 12 trống và item vừa click có tên là "Bùa abc"
                if (clickedItem != null && clickedItem.hasItemMeta()) {
                    ItemMeta clickedItemMeta = clickedItem.getItemMeta();
                    if (clickedItemMeta != null && clickedItemMeta.hasDisplayName() && clickedItemMeta.getDisplayName().contains("Guardian Angel Tear")) {
                        // Đặt item vào slot 4
                        player.getOpenInventory().setItem(13, clickedItem);
                        event.setCurrentItem(null);
                    }
                }
            }

            //slot 6
            if(itemManager.isBuaTangChance(clickedItem)){
                if (itemInSlot6 == null || itemInSlot6.getType() == Material.AIR) {
                    if(itemInSlot2 == null){
                        player.sendMessage(Main.getPlugin().getMessage("message.items.mể.item_update_noitem",null));
                    }else{
                        if (clickedItem != null && clickedItem.hasItemMeta()) {
                            ItemMeta clickedItemMeta = clickedItem.getItemMeta();
                            double chanceUP = itemManager.getBuaTangChance(clickedItemMeta);
                            if (chanceUP > 0.0) {
                                // Xử lý logic khi item có chanceUP
                                player.getOpenInventory().setItem(31, clickedItem);
                                event.setCurrentItem(null);
                                buaTangChance(itemInSlot2, chanceUP, itemInSlot19);
                            } else {
                                // Xử lý logic khi item không có chanceUP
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
        String title = event.getView().getOriginalTitle();

        if (title.contains("Cường Hoá")) {
            itemManager.cancelCountdownTask(player);

            int[] slotsToCheck = {18, 20, 13, 31, 26};
            for (int slot : slotsToCheck) {
                ItemStack item = inventory.getItem(slot);
                if (item != null && item.getType() != Material.AIR) {
                    itemManager.moveItemToPlayerInventory(player, item);
                }
            }
        }
    }
    private void DongyCuongHoa(Player player, ItemStack itemInSlot2, ItemStack itemInSlot8, ItemStack itemInSlot4, ItemStack itemInSlot6, ItemStack itemInSlot19) {
        if (itemInSlot2 == null) {
            player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_update_noitem",null));
            return;
        }

        if(itemInSlot8 == null){
            player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_update_nostone",null));
            return;
        }
        PersistentDataContainer itemContainer = itemInSlot2.getItemMeta().getPersistentDataContainer();
        if (!itemContainer.has(new NamespacedKey(Main.getPlugin(), "lvcuonghoa"), PersistentDataType.INTEGER)) {
            player.sendMessage(Main.getPlugin().getMessage("message.items.admin.item_notfound_level",null));
            return;
        }
        int itemCuongHoaLevel = itemContainer.get(new NamespacedKey(Main.getPlugin(), "lvcuonghoa"), PersistentDataType.INTEGER);

        // Lấy metadata của đá cường hoá từ update_lv
        PersistentDataContainer stoneContainer = itemInSlot8.getItemMeta().getPersistentDataContainer();
        if (!stoneContainer.has(new NamespacedKey(Main.getPlugin(), "update_lv"), PersistentDataType.INTEGER)) {
            player.sendMessage(Main.getPlugin().getMessage("message.items.admin.item_notfound_level",null));
            return;
        }
        int stoneCuongHoaLevel = stoneContainer.get(new NamespacedKey(Main.getPlugin(), "update_lv"), PersistentDataType.INTEGER);

        // Kiểm tra xem cấp độ cường hoá của vật phẩm hợp lệ với đá cường hoá không
        if (!isCuongHoaLevelValid(itemCuongHoaLevel, stoneCuongHoaLevel)) {
            player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_update_wrong",null));
            return;
        }
        itemManager.cancelCountdownTask(player);

        BukkitTask countdownTask = new BukkitRunnable() {
            int count = 3;

            @Override
            public void run() {
                if (count > 0) {
                    // Cập nhật số lượng item trong slot 19
                    ItemStack slot19 = player.getOpenInventory().getItem(24);
                    if (slot19 != null) {
                        slot19.setAmount(count);
                        player.getOpenInventory().setItem(24, slot19);
                    }
                    count--;
                } else {
                    // Kiểm tra lại lần nữa xem người chơi có còn trong giao diện giám định không
                    if (player.getOpenInventory().getTitle().contains("Cường Hoá")) {
                        continueCuongHoaProcess(player, itemInSlot2, itemInSlot8, itemInSlot4, itemInSlot6);
                    } else {
                        player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_update_cancel",null));
                    }
                    this.cancel(); // Dừng BukkitRunnable
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 20L); // 20 ticks = 1 giây
        player.setMetadata("countdownTask", new FixedMetadataValue(Main.getPlugin(), countdownTask));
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
    private void continueCuongHoaProcess(Player player, ItemStack itemToUpgrade, ItemStack cuongHoaStone, ItemStack buaBaoHo, ItemStack itemInSlot6) {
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
        int cuongHoaLevel = getCurrentCuongHoaLevel(itemToUpgrade);

        double chanceup = 0.0;
        if(itemInSlot6 != null){
            PersistentDataContainer item6Container = itemInSlot6.getItemMeta().getPersistentDataContainer();
            if (item6Container.has(new NamespacedKey(Main.getPlugin(), "chance_up"), PersistentDataType.DOUBLE)) {
                chanceup = item6Container.get(new NamespacedKey(Main.getPlugin(), "chance_up"), PersistentDataType.DOUBLE);
            }
        }
        double successRate = getSuccessRate(cuongHoaLevel) + chanceup;

        if (random.nextDouble() <= successRate) {
            double increaseRate = 0.0;

            if (cuongHoaLevel >= 0 && cuongHoaLevel <= 3) {
                increaseRate = 0.2; // 20%
            } else if (cuongHoaLevel > 3 && cuongHoaLevel <= 6) {
                increaseRate = 0.5; // 50%
            } else if (cuongHoaLevel > 6 && cuongHoaLevel <= 9) {
                increaseRate = 0.9; // 90%
            }

            double increasedValue = currentValue * increaseRate;
            int newStatValue;
            if (increasedValue < 1.0) {
                // Nếu giá trị tăng nhỏ hơn 1, làm tròn xuống thành 1
                newStatValue = 1;
            } else if (increasedValue % 1 >= 0.5) {
                // Nếu phần thập phân lớn hơn hoặc bằng 0.5, làm tròn lên
                newStatValue = (int) Math.ceil(increasedValue);
            } else {
                // Nếu phần thập phân nhỏ hơn 0.5, làm tròn xuống
                newStatValue = (int) Math.floor(increasedValue);
            }

            // Kiểm tra xem dòng stats được chọn có giá trị ban đầu lớn hơn 0 và giá trị tăng phải lớn hơn 0
            if (currentValue >= 0 && newStatValue > 0) {
                // Cộng vào chỉ số tương ứng của item
                addOrUpdateItemStat(itemToUpgrade, selectedStat, newStatValue);

                // Thêm dòng stats vào danh sách đã thay đổi
                changedStats.add(selectedStat);

                // Cập nhật lore của stats đã nâng cấp
                updateItemLore(player, itemToUpgrade, selectedStat, newStatValue);
                player.sendMessage("SelectStat la " + selectedStat);
                player.sendMessage("Stat convert la " + convertStatname(selectedStat));
            }

            // Tăng lvcuonghoa lên 1
            increaseCuongHoaLevel(itemToUpgrade);
            // Xoá các item ở slot 10, 12, 14
            player.getOpenInventory().setItem(18, null);
            player.getOpenInventory().setItem(20, null);
            player.getOpenInventory().setItem(13, null);
            player.getOpenInventory().setItem(31, null);

            // Thêm item mới đã được cường hoá vào inventory của người chơi
            ItemStack newItem = itemToUpgrade.clone();
            ItemMeta meta = newItem.getItemMeta();
            if (meta != null) {
                int currentLevel = getCurrentCuongHoaLevel(itemToUpgrade);
                String oldName = meta.getDisplayName();
                String newName = updateItemName(oldName, currentLevel);
                meta.setDisplayName(newName);

                // Debug: In ra tên mới của item
                //player.sendMessage("Tên mới của item: " + newName);

                // Debug: In ra thông tin về stats được tăng
                /*for (String stat : changedStats) {
                    player.sendMessage("Stats '" + stat + "' được tăng thêm " + (int) increasedValue + " điểm.");
                    player.sendMessage("Tỉ lệ gốc: " + getSuccessRate(cuongHoaLevel));
                    player.sendMessage("Tỉ lệ cộng thêm: " + chanceup);
                    player.sendMessage("Tổng tỉ lệ: " + successRate);
                }*/

                // Debug: In ra danh sách lore của item
                /*List<String> updatedLore = meta.getLore();
                if (updatedLore != null) {
                    for (String loreLine : updatedLore) {
                        player.sendMessage("Lore mới của item: " + loreLine);
                    }
                } else {
                    player.sendMessage("Item không có lore sau khi cập nhật.");
                }*/

                newItem.setItemMeta(meta);
                player.getOpenInventory().setItem(26, newItem);
            }

            player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_update_success",null));
        }else{
            if (getCurrentCuongHoaLevel(itemToUpgrade) >= 4) {
                if(buaBaoHo != null){
                    player.getOpenInventory().setItem(18, null);
                    player.getOpenInventory().setItem(20, null);
                    player.getOpenInventory().setItem(13, null);
                    player.getOpenInventory().setItem(31, null);
                    player.getOpenInventory().setItem(26, itemToUpgrade);
                    player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_update_fail_protect",null));
                }else{
                    // Nếu cường hóa ở cấp độ +4 trở lên, xóa mất vật phẩm được cường hóa
                    player.getOpenInventory().setItem(18, null);
                    player.getOpenInventory().setItem(20, null);
                    player.getOpenInventory().setItem(13, null);
                    player.getOpenInventory().setItem(31, null);
                    player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_update_fail",null));
                }
            } else {
                // Nếu cường hóa ở cấp độ dưới +4, thông báo cường hoá thất bại
                player.getOpenInventory().setItem(18, null);
                player.getOpenInventory().setItem(20, null);
                player.getOpenInventory().setItem(13, null);
                player.getOpenInventory().setItem(31, null);
                player.getOpenInventory().setItem(26, itemToUpgrade);
                player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_update_fail",null));
            }
        }
    }

    private void updateItemLore(Player player, ItemStack itemStack, String statName, int newValue) {
        ItemMeta meta = itemStack.getItemMeta();
        String newStatName = convertStatname(statName);
        if (meta != null) {
            PersistentDataContainer dataContainer = meta.getPersistentDataContainer();
            NamespacedKey upkey = new NamespacedKey(Main.getPlugin(), statName + "_UP");
            NamespacedKey key = new NamespacedKey(Main.getPlugin(), statName);
            int oldUpValue = dataContainer.get(upkey, PersistentDataType.INTEGER);
            int oldValue = dataContainer.get(key, PersistentDataType.INTEGER);
            List<String> lore = meta.getLore();
            if (lore != null) {
                for (int i = 0; i < lore.size(); i++) {
                    String line = lore.get(i);
                    // Kiểm tra nếu dòng lore chứa tên stats đã nâng cấp
                    if (line.contains(newStatName)) {
                        if (statName.equals("DEX")) {
                            String formattedPercentValue = convertDexToPercentage(oldUpValue);
                            String formattedOldValue = convertDexToPercentage(oldValue);
                            lore.set(i, ChatColor.translateAlternateColorCodes('&', "&a\uEA6E 뀁 \uEA72\uEA6F\uEA6E\uEA6C&fᎈ &3" + newStatName + " &f" + formattedOldValue + " &f(&a+" + formattedPercentValue + "&f)"));
                        } else {
                            // Đè lên dòng lore cũ với giá trị mới cho các stat khác
                            lore.set(i, ChatColor.translateAlternateColorCodes('&', "&a\uEA6E 뀁 \uEA72\uEA6F\uEA6E\uEA6C&fᎈ &3" + newStatName + " &f" + oldValue + " &f(&a+" + oldUpValue + "&f)"));
                        }
                        break; // Thoát khỏi vòng lặp sau khi cập nhật dòng lore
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
            int oldValue = container.get(statKey, PersistentDataType.INTEGER);
            int allvalue =  newValue + oldValue;
            container.set(statKey, PersistentDataType.INTEGER, allvalue);
            itemStack.setItemMeta(meta);
        }
    }

    private String updateItemName(String oldName, int level) {
        String colorCode = ""; // Mã màu mặc định

        // Chọn mã màu dựa trên cấp độ cường hoá
        if (level >= 1 && level <= 3) {
            colorCode = ChatColor.GREEN.toString(); // Màu xanh lá cây
        } else if (level >= 4 && level <= 6) {
            colorCode = ChatColor.GOLD.toString(); // Màu vàng
        } else if (level >= 7 && level <= 9) {
            colorCode = ChatColor.RED.toString(); // Màu đỏ
        }

        int indexOfPlus = oldName.lastIndexOf("+");
        if (indexOfPlus != -1) {
            // Tìm thấy dấu "+" trong tên item
            String newName = oldName.substring(0, indexOfPlus) + colorCode + "+" + level;
            return newName;
        } else {
            // Không tìm thấy dấu "+", chỉ cần thêm số level vào cuối tên
            String newName = oldName + colorCode + " +" + level;
            return newName;
        }
    }


    private int getCurrentCuongHoaLevel(ItemStack itemStack) {
        if(itemStack == null || !itemStack.hasItemMeta()){
            return 0;
        }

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

    private boolean ClickSlotCuongHoa(int rawSlot){
        return rawSlot == 18 || rawSlot == 20|| rawSlot == 13 || rawSlot == 31 || rawSlot == 26;
    }

    private void weapconchance(double chance, ItemStack itemInSlot19) {
        ItemMeta meta = itemInSlot19.getItemMeta();
        if (meta != null) {
            // Lấy danh sách lore hiện tại
            List<String> lore = meta.getLore();
            if (lore != null) {
                // Vị trí của dòng lore tỉ lệ cường hóa trong danh sách lore
                int index = -1;
                for (int i = 0; i < lore.size(); i++) {
                    String line = lore.get(i);
                    if (line.contains("Tỉ lệ cường hoá:")) {
                        index = i;
                        break;
                    }
                }
                // Nếu tìm thấy dòng lore tỉ lệ cường hóa, cập nhật giá trị
                if (index != -1) {
                    lore.set(index, ChatColor.GRAY + "Tỉ lệ cường hoá: " + (chance * 100) + "%");
                    // Cập nhật lại lore của item
                    meta.setLore(lore);
                    // Áp dụng thay đổi vào ItemStack
                    itemInSlot19.setItemMeta(meta);
                }
            }
        }
    }

    private void buaTangChance(ItemStack itemInSlot2, double buatangchance, ItemStack itemInSlot19){
        if(itemInSlot2 == null){
            Bukkit.getLogger().info("Khon co item o slot 2");
            return;
        }

        ItemMeta meta = itemInSlot19.getItemMeta();
        if (meta != null) {
            int lvcuonghoa = getCurrentCuongHoaLevel(itemInSlot2);
            double chance = getSuccessRate(lvcuonghoa);
            double totalchance = chance + buatangchance;
            // Lấy danh sách lore hiện tại
            List<String> lore = meta.getLore();
            if (lore != null) {
                // Vị trí của dòng lore tỉ lệ cường hóa trong danh sách lore
                int index = -1;
                for (int i = 0; i < lore.size(); i++) {
                    String line = lore.get(i);
                    if (line.contains("Tỉ lệ cường hoá:")) {
                        index = i;
                        break;
                    }
                }
                // Nếu tìm thấy dòng lore tỉ lệ cường hóa, cập nhật giá trị
                if (index != -1) {
                    lore.set(index, ChatColor.GRAY + "Tỉ lệ cường hoá: " + (totalchance * 100) + "%");
                    // Cập nhật lại lore của item
                    meta.setLore(lore);
                    // Áp dụng thay đổi vào ItemStack
                    itemInSlot19.setItemMeta(meta);
                }
            }
        }
    }



    private double getSuccessRate(int cuongHoaLevel) {
        // Định nghĩa các tỉ lệ thành công tương ứng với cấp độ cường hoá
        switch (cuongHoaLevel) {
            case 1:
                return 1.0; // 100%
            case 2:
                return 0.9; // 90%
            case 3:
                return 0.8; // 80%
            case 4:
                return 0.6; // 60%
            case 5:
                return 0.5; // 50%
            case 6:
                return 0.4; // 40%
            case 7:
                return 0.3; // 30%
            case 8:
                return 0.1; // 10%
            case 9:
                return 0.05; // 5%
            default:
                return 1.0; // Mặc định 100%
        }
    }

    private String convertStatname(String statName){
        switch (statName){
            case "STR":
                return "Sát thương";
            case "DEX":
                return "Chí mạng";
            default:
                return "N/A";
        }
    }

    private String convertDexToPercentage(int oldUpValue) {
        double percentValue = oldUpValue * 0.30;
        return String.format("%.2f%%", percentValue);
    }

}
