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
import java.text.DecimalFormat;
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

    private final Map<UUID,BukkitTask> pending=new HashMap<>();
    private void cancelPending(Player p){BukkitTask t=pending.remove(p.getUniqueId());if(t!=null)t.cancel();}
    @EventHandler
    public void GuiCuongHoa(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        Inventory inventoryClick = event.getClickedInventory();
        String title = event.getView().getOriginalTitle();

        if (inventoryClick != null && title.contains("Cường Hoá")) {
            event.setCancelled(true);
            int rawSlot = event.getRawSlot();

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

            if (pending.containsKey(player.getUniqueId())) {
                player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_update_waiting", null));
                event.setCancelled(true); // Hủy sự kiện để ngăn chặn thao tác click vào GUI
                return; // Kết thúc xử lý sự kiện
            }

            if (rawSlot == 24) { // Nếu người chơi click vào slot đồng ý cường hoá

                DongyCuongHoa(player, itemInSlot2, itemInSlot8, itemInSlot4, itemInSlot6, itemInSlot19);
                event.setCancelled(true);
            } else if (ClickSlotCuongHoa(rawSlot)) {
                if (clickedItem != null) {
                    itemManager.moveItemToPlayerInventory(player, clickedItem);
                    inventoryClick.setItem(rawSlot, null);
                }
            } else {
                if(inventoryClick!=player.getInventory())return;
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
            if(inventoryClick!=player.getInventory()||ClickSlotCuongHoa(rawSlot))return;
            // Kiểm tra xem slot 12 có trống không
            if (itemInSlot4 == null || itemInSlot4.getType() == Material.AIR) {
                // Nếu item vừa click không null và là item bảo hộ
                if (clickedItem != null && itemManager.isBaoHoItem(clickedItem)) {
                    // Đặt item vào slot 4 (index 13)
                    player.getOpenInventory().setItem(13, clickedItem);
                    event.setCurrentItem(null);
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
            cancelPending(player);
            itemManager.cancelCountdownTask(player);

            int[] slotsToCheck = {18, 20, 13, 31, 26};
            for (int slot : slotsToCheck) {
                ItemStack item = inventory.getItem(slot);
                if (item != null && item.getType() != Material.AIR) {
                    inventory.setItem(slot,null);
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
        Inventory gui=player.getOpenInventory().getTopInventory();
        if(gui.getItem(26)!=null&&!gui.getItem(26).getType().isAir())return;
        if(itemInSlot2.getAmount()!=1||!itemInSlot2.hasItemMeta()||!itemInSlot8.hasItemMeta()||itemManager.isItemUnidentified(itemInSlot2))return;
        String expected=itemManager.isArmor(itemInSlot2)?"armor":itemManager.isTrangSuc(itemInSlot2)?"trangsuc":"weapon";
        if(!expected.equalsIgnoreCase(itemManager.isDaCuongHa(itemInSlot8)))return;
        if(itemInSlot4!=null&&!itemManager.isBaoHoItem(itemInSlot4))return;
        if(itemInSlot6!=null&&!itemManager.isBuaTangChance(itemInSlot6))return;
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
        if(ItemManager.VALID_STATS.stream().noneMatch(stat->itemContainer.getOrDefault(new NamespacedKey(Main.getPlugin(),stat),PersistentDataType.INTEGER,0)>0)){player.sendMessage("§cTrang bị không có chỉ số hợp lệ để cường hóa.");return;}
        cancelPending(player);
        itemManager.cancelCountdownTask(player);

        BukkitTask countdownTask = new BukkitRunnable() {
            int count = 3;

            @Override
            public void run() {
                if(!player.isOnline()||player.getOpenInventory().getTopInventory()!=gui){pending.remove(player.getUniqueId());cancel();return;}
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
                    if (player.getOpenInventory().getTopInventory()==gui && Objects.equals(gui.getItem(18),itemInSlot2) && Objects.equals(gui.getItem(20),itemInSlot8) && Objects.equals(gui.getItem(13),itemInSlot4) && Objects.equals(gui.getItem(31),itemInSlot6) && (gui.getItem(26)==null||gui.getItem(26).getType().isAir())) {
                        continueCuongHoaProcess(player, itemInSlot2, itemInSlot8, itemInSlot4, itemInSlot6);
                    } else {
                        player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_update_cancel",null));
                    }
                    pending.remove(player.getUniqueId());
                    this.cancel(); // Dừng BukkitRunnable
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 20L); // 20 ticks = 1 giây
        pending.put(player.getUniqueId(),countdownTask);
    }

    // Phương thức kiểm tra xem cấp độ cường hoá của vật phẩm hợp lệ với đá cường hoá không
    private boolean isCuongHoaLevelValid(int itemLevel, int stoneLevel) {
        int[][] levelRanges = {
                {0, 3},  // stone level 1
                {3, 6},  // stone level 2
                {6, 9}   // stone level 3
        };

        if (stoneLevel >= 1 && stoneLevel <= 3) {
            int[] range = levelRanges[stoneLevel - 1];
            return itemLevel >= range[0] && itemLevel < range[1];
        }
        return false;
    }

    // Phương thức tiếp tfục quá trình cường hoá với đá cường hoá đã chọn
    private void continueCuongHoaProcess(Player player, ItemStack itemToUpgrade, ItemStack cuongHoaStone, ItemStack buaBaoHo, ItemStack itemInSlot6) {
        // Lấy danh sách các stats có trong item
        HashMap<String, Integer> itemStats = itemManager.getItemStats(itemToUpgrade);

        // Danh sách các stats đã thay đổi
        List<String> changedStats = new ArrayList<>();

        // Chạy random để chọn một dòng stats
        Random random = new Random();
        var pdc=itemToUpgrade.getItemMeta().getPersistentDataContainer();
        List<String> statNames = itemStats.keySet().stream().filter(stat->pdc.getOrDefault(new NamespacedKey(Main.getPlugin(),stat),PersistentDataType.INTEGER,0)>0).toList();
        if(statNames.isEmpty())return;
        String selectedStat = statNames.get(random.nextInt(statNames.size()));

        // Lấy giá trị hiện tại của dòng stats được chọn
        int currentValue = pdc.getOrDefault(new NamespacedKey(Main.getPlugin(), selectedStat), PersistentDataType.INTEGER, 0);
        int cuongHoaLevel = getCurrentCuongHoaLevel(itemToUpgrade);

        double chanceup = 0.0;
        if(itemInSlot6 != null){
            PersistentDataContainer item6Container = itemInSlot6.getItemMeta().getPersistentDataContainer();
            if (item6Container.has(new NamespacedKey(Main.getPlugin(), "chance_up"), PersistentDataType.DOUBLE)) {
                chanceup = item6Container.get(new NamespacedKey(Main.getPlugin(), "chance_up"), PersistentDataType.DOUBLE);
            }
        }
        double successRate = combinedChance(cuongHoaLevel, chanceup);

        if (random.nextDouble() < successRate) {
            double increaseRate = 0.0;

            if (cuongHoaLevel >= 0 && cuongHoaLevel < 3) {
                increaseRate = 0.2; // 20%
            } else if (cuongHoaLevel >= 3 && cuongHoaLevel < 6) {
                increaseRate = 0.3; // 30%
            } else if (cuongHoaLevel >= 6 && cuongHoaLevel < 9) {
                increaseRate = 0.4; // 40%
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

            }

            // Tăng lvcuonghoa lên 1
            increaseCuongHoaLevel(itemToUpgrade);
            consumeInputs(player);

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

            king.rpgtest.QuestsSystem.QuestManager.record(player,king.rpgtest.QuestsSystem.QuestManager.Goal.UPGRADE_ITEM,king.rpgtest.ItemSystem.ItemInstance.definition(itemToUpgrade),1);
            player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_update_success",null));
        } else {
            if(buaBaoHo==null)resetCuongHoa(itemToUpgrade);
            consumeInputs(player);
            player.getOpenInventory().setItem(26,itemToUpgrade);
            player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_update_fail",null));
        }
    }
    private void consumeInputs(Player p){
        Inventory gui=p.getOpenInventory().getTopInventory();
        gui.setItem(18,null);
        for(int slot:new int[]{20,13,31}){
            ItemStack item=gui.getItem(slot);
            if(item==null||item.getType().isAir())continue;
            if(item.getAmount()>1){item.setAmount(item.getAmount()-1);gui.setItem(slot,item);}else gui.setItem(slot,null);
        }
    }
    @EventHandler public void drag(org.bukkit.event.inventory.InventoryDragEvent e){
        if(e.getView().getOriginalTitle().contains("Cường Hoá"))e.setCancelled(true);
    }

    private String getItemName(ItemStack item) {
        if (item != null && item.hasItemMeta() && item.getItemMeta().hasDisplayName()) {
            return ChatColor.stripColor(item.getItemMeta().getDisplayName());
        }
        return ChatColor.stripColor(item.getType().name());
    }

    private void updateItemLore(Player player, ItemStack itemStack, String statName, int newValue) {
        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null) return;

        String newStatName = convertStatname(statName);
        PersistentDataContainer dataContainer = meta.getPersistentDataContainer();

        NamespacedKey upkey = new NamespacedKey(Main.getPlugin(), statName + "_UP");
        NamespacedKey key = new NamespacedKey(Main.getPlugin(), statName);

        int oldUpValue = dataContainer.getOrDefault(upkey, PersistentDataType.INTEGER, 0);
        int oldValue = dataContainer.getOrDefault(key, PersistentDataType.INTEGER, 0);

        Bukkit.getLogger().info("Updating stat: " + statName);
        Bukkit.getLogger().info("Old Value: " + oldValue);
        Bukkit.getLogger().info("Old Up Value: " + oldUpValue);

        List<String> lore = meta.getLore();
        if (lore == null) return;

        boolean startUpdating = false;

        for (int i = 0; i < lore.size(); i++) {
            String line = lore.get(i);
            Bukkit.getLogger().info("Checking lore line: " + ChatColor.stripColor(line));

            // Kiểm tra nếu đến phần "Thông tin"
            if (ChatColor.stripColor(line).contains("Thông tin")) {
                startUpdating = true;
                continue;
            }

            if (!startUpdating) continue;

            if (ChatColor.stripColor(line).contains(newStatName)) {
                Bukkit.getLogger().info("Found stat in lore: " + newStatName);

                // Giữ nguyên icon nếu có
                String prefix = line.substring(0, line.indexOf(newStatName)).trim();
                String updatedStat;

                if (statName.equals("DEX")) {
                    String formattedPercentValue = convertDexToPercentage(oldUpValue);
                    String formattedOldValue = convertDexToPercentage(oldValue);
                    updatedStat = "   " + prefix + "&3" + newStatName + " &f" + formattedOldValue + " &f(&a+" + formattedPercentValue + "&f)";
                } else {
                    updatedStat = "   " + prefix + "&3" + newStatName + " &f" + oldValue + " &f(&a+" + oldUpValue + "&f)";
                }

                lore.set(i, ChatColor.translateAlternateColorCodes('&', updatedStat));
            }
        }

        meta.setLore(lore);
        itemStack.setItemMeta(meta);
    }

    private void addOrUpdateItemStat(ItemStack itemStack, String statName, int newValue) {
        if (itemStack == null || itemStack.getItemMeta() == null) return;

        ItemMeta meta = itemStack.getItemMeta();
        PersistentDataContainer container = meta.getPersistentDataContainer();
        NamespacedKey statKey = new NamespacedKey(Main.getPlugin(), statName + "_UP");

        int oldValue = container.getOrDefault(statKey, PersistentDataType.INTEGER, 0);
        int allvalue = newValue + oldValue;

        container.set(statKey, PersistentDataType.INTEGER, allvalue);
        itemStack.setItemMeta(meta);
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
            List<String> lore = meta.getLore();
            if (lore != null) {
                int index = -1;
                for (int i = 0; i < lore.size(); i++) {
                    if (lore.get(i).contains("Tỉ lệ cường hoá:")) {
                        index = i;
                        break;
                    }
                }
                if (index != -1) {
                    // Format số với 1 chữ số thập phân
                    DecimalFormat df = new DecimalFormat("#.#");
                    String formattedChance = df.format(chance * 100);

                    lore.set(index, ChatColor.GRAY + "Tỉ lệ cường hoá: " + formattedChance + "%");
                    meta.setLore(lore);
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
            double totalchance = combinedChance(lvcuonghoa, buatangchance);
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



    private double combinedChance(int level, double bonus) {
        return Math.max(0, Math.min(1, getSuccessRate(level) + (Double.isFinite(bonus) ? Math.max(0, bonus) : 0)));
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

    private String convertStatname(String statName) {
        switch (statName) {
            case "STR": return "Sát thương vật lý";
            case "DEX": return "Chí mạng";
            case "AP": return "Sức mạnh phép thuật";
            case "ATKSPD": return "Tốc độ đánh";
            case "DEF": return "Giáp";
            case "MP": return "Năng lượng";
            case "HP": return "Sinh lực";
            case "SPD": return "Tốc độ di chuyển";
            case "XPBONUS": return "Kinh nghiệm cộng thêm";
            case "ID": return "Xuyên giáp";

            default: return "N/A";
        }
    }


    private String convertDexToPercentage(int oldUpValue) {
        double percentValue = oldUpValue * 0.30;
        return String.format("%.2f%%", percentValue);
    }

    private void resetCuongHoa(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return;

        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer container = meta.getPersistentDataContainer();

        NamespacedKey levelKey = new NamespacedKey(Main.getPlugin(), "lvcuonghoa");
        container.set(levelKey, PersistentDataType.INTEGER, 0);

        Set<NamespacedKey> keys = new HashSet<>(container.getKeys());
        for (NamespacedKey key : keys) {
            if (key.getNamespace().equals(new NamespacedKey(Main.getPlugin(),"lvcuonghoa").getNamespace()) && ItemManager.VALID_STATS.stream().anyMatch(stat -> key.getKey().equalsIgnoreCase(stat + "_up"))) {
                container.set(key, PersistentDataType.INTEGER, 0);
            }
        }

        List<String> lore = meta.getLore();
        if (lore != null) {
            List<String> newLore = new ArrayList<>();
            for (String line : lore) {
                // Loại bỏ phần (+số) nhưng vẫn giữ nguyên màu
                String cleaned = removePlusNumber(line);

                newLore.add(cleaned); // Thêm dòng đã sửa vào danh sách mới
            }
            meta.setLore(newLore); // Cập nhật lore mới vào item
        }

        String itemName = meta.getDisplayName();
        if (itemName != null) {
            String stripped = ChatColor.stripColor(itemName);
            if (stripped.matches(".*\\s\\+\\d+(\\.\\d+)?%?$")) {
                // Xóa phần " +5", " +5%", v.v. khỏi bản gốc có màu
                itemName = itemName.replaceAll("§.\\+\\d+(\\.\\d+)?%?", "") // xóa cụm như "§f+5"
                        .replaceAll("\\s+\\+\\d+(\\.\\d+)?%?", ""); // fallback nếu không có màu
                meta.setDisplayName(itemName);
            }
        }

        item.setItemMeta(meta); // Cập nhật ItemMeta vào item
    }

    private String removePlusNumber(String line) {
        // Xoá đoạn "(+1)", "(+1.5%)", kể cả có mã màu, nhưng giữ nguyên khoảng trắng đầu dòng
        return line.replaceAll("\\(§.?\\+[^\\)]*\\)$", "")
                .replaceAll("\\(\\+[^\\)]*\\)$", "");
    }

}
