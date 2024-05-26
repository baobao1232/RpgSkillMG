package king.rpgtest.ItemSystem;

import com.codingforcookies.armorequip.ArmorEquipEvent;
import com.codingforcookies.armorequip.ArmorType;
import io.lumine.mythic.bukkit.events.MythicMobDeathEvent;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.effect.HieuUngTest;
import org.bukkit.*;
import org.bukkit.advancement.Advancement;
import org.bukkit.advancement.AdvancementProgress;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.util.*;

public class ItemListener implements Listener {
    private final ItemManager itemManager;
    private static final HashMap<UUID, UUID> playerWeapon = new HashMap<>();
    private static final HashMap<UUID, HashMap<String, Integer>> previousPlayerStats = new HashMap<>();
    private HashMap<Integer, ItemStack> itemsRing = new HashMap<>();


    public ItemListener(ItemManager itemManager) {
        this.itemManager = itemManager;
    }

    public static void startCheckVuKhi(ItemManager itemManager) {
        new BukkitRunnable() {
            @Override
            public void run() {

                for (Player player : Bukkit.getOnlinePlayers()) {
                    ItemStack mainHandItem = player.getInventory().getItemInMainHand();
                    if (mainHandItem != null) {
                        if (itemManager.isWeapon(mainHandItem)) {
                            ItemMeta meta = mainHandItem.getItemMeta();
                            if (meta != null) {
                                PersistentDataContainer container = meta.getPersistentDataContainer();
                                NamespacedKey uuidKey = new NamespacedKey(Main.getPlugin(), "uuid_item");

                                if(!onCheckStatsRequierdWeap(player, mainHandItem)){
                                    return;
                                }
                                if (container.has(uuidKey, PersistentDataType.STRING)) {
                                    String itemUUIDString = container.get(uuidKey, PersistentDataType.STRING);
                                    UUID itemUUID = UUID.fromString(itemUUIDString);
                                    UUID playerUUID = player.getUniqueId();

                                    if (playerWeapon.containsKey(playerUUID) && playerWeapon.get(playerUUID).equals(itemUUID)) {
                                        //player.sendMessage("UUID của vũ khí đang cầm đã có lưu.");
                                        //player.sendMessage("UUID: " + itemUUIDString);
                                        return;
                                    } else {
                                        playerWeapon.remove(playerUUID);
                                        if (previousPlayerStats.containsKey(playerUUID)) {
                                            removePlayerStats(playerUUID);
                                            //player.sendMessage("Đã xoá previousPlayerStats thành công");
                                        }
                                        HashMap<String, Integer> currentItemStats = itemManager.getWeaponStats(mainHandItem);
                                        previousPlayerStats.put(player.getUniqueId(), currentItemStats);
                                        player.sendMessage("Current Item Stats: " + currentItemStats);
                                        playerWeapon.put(playerUUID, itemUUID);
                                        CamVuKhi(player, mainHandItem, itemManager);
                                        //player.sendMessage("Dang cam vu khi");
                                        //player.sendMessage("Thành công cập nhật item mới");
                                    }
                                }
                            }
                        } else {
                            // Nếu item không phải là vũ khí, xoá entry khỏi playerWeapon và gọi hàm removePlayerStats
                            UUID playerUUID = player.getUniqueId();
                            if (playerWeapon.containsKey(playerUUID)) {
                                playerWeapon.remove(playerUUID);
                                if (previousPlayerStats.containsKey(playerUUID)) {
                                    removePlayerStats(playerUUID);
                                    //player.sendMessage("Đã xoá previousPlayerStats thành công");
                                }
                            }
                        }
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 60, 60); // Chạy mỗi tick (mỗi giây)
    }

    @EventHandler
    public void onSuDungBinhThuoc(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        Action action = event.getAction();

        if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
            if (itemManager.isBinhThuocHP(item)) {
                player.sendMessage("Đã phát hiện bình thuốc HP.");
                int healthValue = getHealthFromBinhThuoc(item);
                PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
                int currentHP = (int) player.getHealth();
                int maxHP = playerData.getMAXHP();
                int newHP = currentHP + healthValue;

                if (currentHP < maxHP) {
                    if (newHP > maxHP) {
                        newHP = maxHP;
                    }

                    player.setHealth(newHP);
                    playerData.setCURRENTMP(newHP);
                    player.playSound(player.getLocation(), Sound.ENTITY_GENERIC_DRINK, 1.0f, 1.0f); // Thêm âm thanh khi uống bình thuốc máu
                    player.getInventory().setItem(player.getInventory().getHeldItemSlot(), null);
                } else {
                    player.sendMessage("Ủa đang đầy bình máu mà?");
                }
            } else if (itemManager.isBinhThuocMana(item)) {
                player.sendMessage("Đã phát hiện bình thuốc Mana.");
                int manaValue = getManaFromBinhThuoc(item);
                PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
                int currentMP = playerData.getCURRENTMP();
                int maxMP = playerData.getMAXMP();
                int newMP = currentMP + manaValue;

                if (currentMP < maxMP) {
                    if (newMP > maxMP) {
                        newMP = maxMP;
                    }

                    playerData.setCURRENTMP(newMP);
                    player.playSound(player.getLocation(), Sound.ENTITY_GENERIC_DRINK, 1.0f, 1.0f); // Thêm âm thanh khi uống bình thuốc mana
                    player.getInventory().setItem(player.getInventory().getHeldItemSlot(), null);
                } else {
                    player.sendMessage("Bạn không thể uống bình thuốc mana khi đã đầy năng lượng.");
                }
            }
        }
    }


    public static void clearhash() {
        playerWeapon.clear();
        previousPlayerStats.clear();
    }

    @EventHandler
    public void onArmorEquip(ArmorEquipEvent event) {
        Player player = event.getPlayer();
        ItemStack newArmorPiece = event.getNewArmorPiece();
        ItemStack oldArmorPiece = event.getOldArmorPiece();

        // Kiểm tra giáp mới được đeo
        if (newArmorPiece != null && newArmorPiece.getType() != Material.AIR) {
            if (!checkStatsRequiredArmor(player, newArmorPiece)) {
                event.setCancelled(true); // Hủy sự kiện nếu không đủ stats để mặc giáp mới
                return;
            }

            if(!checkAndEquipArmor(player, newArmorPiece)){
                event.setCancelled(true);
                return;
            }

            // Nếu đủ stats yêu cầu, thực hiện việc đeo giáp
            MacGiap(player, newArmorPiece);
            ArmorType armorType = ArmorType.matchType(newArmorPiece);
            // Kiểm tra nếu giáp mới là chestplate
            if (armorType == ArmorType.CHESTPLATE) {
                // Thực hiện logic khi mặc chestplate
                player.sendMessage("Bạn đã mặc chestplate!");
                // Bắt đầu hiệu ứng particles nếu là chestplate
                HieuUngTest.HieuUng(player, 999999, 1); // Thay thế với giá trị Time và Level phù hợp
            }
        }

        // Kiểm tra giáp cũ được tháo ra
        if (oldArmorPiece != null && oldArmorPiece.getType() != Material.AIR) {
            ThaoGiap(player, oldArmorPiece);
            ArmorType armorType = ArmorType.matchType(oldArmorPiece);
            if (armorType == ArmorType.CHESTPLATE) {
                // Thực hiện hành động khi người chơi tháo chestplate
                player.sendMessage("Bạn đã tháo một chestplate!");
                // Ví dụ: hủy bỏ hiệu ứng particles
                HieuUngTest.StopHieuUng();
            }
        }
    }


    private boolean checkAndEquipArmor(Player player, ItemStack armor) {

        // Lấy level của người chơi
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        int playerLevel = playerData.getLEVEL();

        // Lấy level yêu cầu từ item giáp
        int requiredLevel = itemManager.getRequiredLevelFromItem(armor);

        // Kiểm tra xem level của người chơi có đủ để mặc giáp không
        if (playerLevel < requiredLevel) {
            player.sendMessage("Bạn không đủ cấp độ để mặc vật phẩm này!");
            return false; // Trả về false nếu không đủ level để mặc giáp
        }

        return true; // Trả về true nếu mặc giáp thành công
    }

    private boolean checkStatsRequiredArmor(Player player, ItemStack armorPiece) {
        PersistentDataContainer container = armorPiece.getItemMeta().getPersistentDataContainer();
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());

        int requiredSTR = container.getOrDefault(new NamespacedKey(Main.getPlugin(), "required_str"), PersistentDataType.INTEGER, 0);
        int requiredDEF = container.getOrDefault(new NamespacedKey(Main.getPlugin(), "required_def"), PersistentDataType.INTEGER, 0);
        int requiredDEX = container.getOrDefault(new NamespacedKey(Main.getPlugin(), "required_dex"), PersistentDataType.INTEGER, 0);
        int requiredAP = container.getOrDefault(new NamespacedKey(Main.getPlugin(), "required_ap"), PersistentDataType.INTEGER, 0);
        int requiredMP = container.getOrDefault(new NamespacedKey(Main.getPlugin(), "required_mp"), PersistentDataType.INTEGER, 0);

        int playerSTR = playerData.getStats().getSTR();
        int playerDEF = playerData.getStats().getDEF();
        int playerDEX = playerData.getStats().getDEX();
        int playerAP = playerData.getStats().getAP();
        int playerMP = playerData.getStats().getMP();

        if (playerSTR < requiredSTR) {
            player.sendMessage(ChatColor.RED + "Bạn không đủ STR để sử dụng " + armorPiece.getItemMeta().getDisplayName());
            return false;
        }
        if (playerDEF < requiredDEF) {
            player.sendMessage(ChatColor.RED + "Bạn không đủ DEF để sử dụng " + armorPiece.getItemMeta().getDisplayName());
            return false;
        }
        if (playerDEX < requiredDEX) {
            player.sendMessage(ChatColor.RED + "Bạn không đủ DEX để sử dụng " + armorPiece.getItemMeta().getDisplayName());
            return false;
        }
        if (playerAP < requiredAP) {
            player.sendMessage(ChatColor.RED + "Bạn không đủ AP để sử dụng " + armorPiece.getItemMeta().getDisplayName());
            return false;
        }
        if (playerMP < requiredMP) {
            player.sendMessage(ChatColor.RED + "Bạn không đủ MP để sử dụng " + armorPiece.getItemMeta().getDisplayName());
            return false;
        }

        return true;
    }

    private static boolean onCheckStatsRequierdWeap(Player player, ItemStack weap){
        PersistentDataContainer container = weap.getItemMeta().getPersistentDataContainer();
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        int requiredlv = container.getOrDefault(new NamespacedKey(Main.getPlugin(), "level_required"), PersistentDataType.INTEGER, 0);
        int requiredSTR = container.getOrDefault(new NamespacedKey(Main.getPlugin(), "required_str"), PersistentDataType.INTEGER, 0);
        int requiredDEF = container.getOrDefault(new NamespacedKey(Main.getPlugin(), "required_def"), PersistentDataType.INTEGER, 0);
        int requiredDEX = container.getOrDefault(new NamespacedKey(Main.getPlugin(), "required_dex"), PersistentDataType.INTEGER, 0);
        int requiredAP = container.getOrDefault(new NamespacedKey(Main.getPlugin(), "required_ap"), PersistentDataType.INTEGER, 0);
        int requiredMP = container.getOrDefault(new NamespacedKey(Main.getPlugin(), "required_mp"), PersistentDataType.INTEGER, 0);

        int playerLV = playerData.getLEVEL();
        int playerSTR = playerData.getStats().getSTR();
        int playerDEF = playerData.getStats().getDEF();
        int playerDEX = playerData.getStats().getDEX();
        int playerAP = playerData.getStats().getAP();
        int playerMP = playerData.getStats().getMP();

        if(playerLV < requiredlv){
            return false;
        }

        if((playerSTR < requiredSTR) || (playerDEF < requiredDEF) || (playerDEX < requiredDEX)
        || (playerAP < requiredAP) || (playerMP < requiredMP)){
            return false;
        }

        return true;
    }

    private void ThaoGiap(Player player, ItemStack armor) {
        UUID playerUUID = player.getUniqueId();

        int str = itemManager.getStatFromItem(armor, "STR");
        int hp = itemManager.getStatFromItem(armor, "HP");
        int def = itemManager.getStatFromItem(armor, "DEF");
        int dex = itemManager.getStatFromItem(armor, "DEX");
        int mp = itemManager.getStatFromItem(armor, "MP");
        int spd = itemManager.getStatFromItem(armor, "SPD");

        int str_up = itemManager.getStatFromItem(armor, "STR_UP");
        int hp_up = itemManager.getStatFromItem(armor, "HP_UP");
        int def_up = itemManager.getStatFromItem(armor, "DEF_UP");
        int dex_up = itemManager.getStatFromItem(armor, "DEX_UP");
        int mp_up = itemManager.getStatFromItem(armor, "MP_UP");
        int spd_up = itemManager.getStatFromItem(armor, "SPD_UP");

        str += str_up;
        hp += hp_up;
        def += def_up;
        dex += dex_up;
        mp += mp_up;
        spd += spd_up;

        PlayerDataManager.modifyStat(playerUUID, "STR", str, false);
        PlayerDataManager.modifyStat(playerUUID, "HP", hp, false);
        PlayerDataManager.modifyStat(playerUUID, "DEF", def, false);
        PlayerDataManager.modifyStat(playerUUID, "DEX", dex, false);
        PlayerDataManager.modifyStat(playerUUID, "MP", mp, false);
        PlayerDataManager.modifyStat(playerUUID, "SPD", spd, false);
    }

    private void MacGiap(Player player, ItemStack armor) {
        UUID playerUUID = player.getUniqueId();

        // Lấy stats từ item giáp
        int str = itemManager.getStatFromItem(armor, "STR");
        int hp = itemManager.getStatFromItem(armor, "HP");
        int def = itemManager.getStatFromItem(armor, "DEF");
        int dex = itemManager.getStatFromItem(armor, "DEX");
        int mp = itemManager.getStatFromItem(armor, "MP");
        int spd = itemManager.getStatFromItem(armor, "SPD");

        int str_up = itemManager.getStatFromItem(armor, "STR_UP");
        int hp_up = itemManager.getStatFromItem(armor, "HP_UP");
        int def_up = itemManager.getStatFromItem(armor, "DEF_UP");
        int dex_up = itemManager.getStatFromItem(armor, "DEX_UP");
        int mp_up = itemManager.getStatFromItem(armor, "MP_UP");
        int spd_up = itemManager.getStatFromItem(armor, "SPD_UP");

        str += str_up;
        hp += hp_up;
        def += def_up;
        dex += dex_up;
        mp += mp_up;
        spd += spd_up;

        // Cập nhật các stats từ item giáp vào stats của người chơi
        PlayerDataManager.modifyStat(playerUUID, "STR", str, true);
        PlayerDataManager.modifyStat(playerUUID, "HP", hp, true);
        PlayerDataManager.modifyStat(playerUUID, "DEF", def, true);
        PlayerDataManager.modifyStat(playerUUID, "DEX", dex, true);
        PlayerDataManager.modifyStat(playerUUID, "MP", mp, true);
        PlayerDataManager.modifyStat(playerUUID, "SPD", spd, true);

    }

    private static void CamVuKhi(Player player, ItemStack weapon, ItemManager itemManager) {
        UUID playerUUID = player.getUniqueId();

        // Lấy stats từ item giáp
        int str = itemManager.getStatsFromWeap(weapon, "STR");
        int dex = itemManager.getStatsFromWeap(weapon, "DEX");
        int ap = itemManager.getStatsFromWeap(weapon, "AP");

        // Lấy stats UP từ item giáp
        int strUp = itemManager.getStatsFromWeap(weapon, "STR_UP");
        int dexUp = itemManager.getStatsFromWeap(weapon, "DEX_UP");
        int apUp = itemManager.getStatsFromWeap(weapon, "AP_UP");

        // Cộng các stats UP vào stats chính
        str += strUp;
        dex += dexUp;
        ap += apUp;

        // Cập nhật các stats từ item giáp vào stats của người chơi
        PlayerDataManager.modifyStat(playerUUID, "STR", str, true);
        PlayerDataManager.modifyStat(playerUUID, "DEX", dex, true);
        PlayerDataManager.modifyStat(playerUUID, "AP", ap, true);

        HieuUngTest.StopHieuUng();
    }


    private static void TruStats(Player player, HashMap<String, Integer> previousItemStats) {
        UUID playerUUID = player.getUniqueId();

        // Trừ các thuộc tính từ item trước đó
        int str = previousItemStats.get("STR");
        int dex = previousItemStats.get("DEX");
        int ap = previousItemStats.get("AP");

        PlayerDataManager.modifyStat(playerUUID, "STR", str, false);
        PlayerDataManager.modifyStat(playerUUID, "DEX", dex, false);
        PlayerDataManager.modifyStat(playerUUID, "AP", ap, false);
    }


    public static void removePlayerStats(UUID playerUUID) {
        if (previousPlayerStats.containsKey(playerUUID)) {
            HashMap<String, Integer> previousItemStats = previousPlayerStats.get(playerUUID);
            Player player = Bukkit.getPlayer(playerUUID);
            if (player != null) {
                TruStats(player, previousItemStats);
                previousPlayerStats.remove(playerUUID);
            }
        }
    }

    private int getHealthFromBinhThuoc(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            PersistentDataContainer container = meta.getPersistentDataContainer();
            NamespacedKey healthKey = new NamespacedKey(Main.getPlugin(), "health");
            if (container.has(healthKey, PersistentDataType.INTEGER)) {
                return container.get(healthKey, PersistentDataType.INTEGER);
            }
        }
        return 0; // Trả về 0 nếu không tìm thấy giá trị health
    }

    private int getManaFromBinhThuoc(ItemStack item){
        ItemMeta meta = item.getItemMeta();
        if(meta != null){
            PersistentDataContainer container = meta.getPersistentDataContainer();
            NamespacedKey manaKey = new NamespacedKey(Main.getPlugin(), "healthmana");
            if(container.has(manaKey, PersistentDataType.INTEGER)){
                return container.get(manaKey, PersistentDataType.INTEGER);
            }
        }
        return 0;
    }

    //mythicmobs event
    @EventHandler
    public void onMythicMobDeath(MythicMobDeathEvent event){
        String mobName = event.getMobType().getInternalName();
        LivingEntity entity = event.getKiller();

        if(entity instanceof Player){
            Player player = (Player) entity;
            player.sendMessage("Bạn đã giết " + mobName);
        }


        List<String> dropsConfig = readMobDropsConfig(mobName);
        for (String dropConfig : dropsConfig) {
            String[] parts = dropConfig.split("\\s+");
            if (parts.length >= 3) {
                String fileName = parts[0];
                ItemStack itemStack = itemManager.loadItemFromFileWithName(fileName);
                double chance = Double.parseDouble(parts[2]);

                // Kiểm tra xác suất rơi
                if (Math.random() < chance) {
                    // Lấy giá trị minAmount và maxAmount từ cấu hình
                    int minAmount = 1;
                    int maxAmount = 1;
                    String[] amountParts = parts[1].split("-");
                    if (amountParts.length > 1) {
                        minAmount = Integer.parseInt(amountParts[0]);
                        maxAmount = Integer.parseInt(amountParts[1]);
                    } else {
                        minAmount = maxAmount = Integer.parseInt(parts[1]);
                    }

                    // Tạo số lượng ngẫu nhiên trong khoảng minAmount đến maxAmount
                    int amount = minAmount + (int) (Math.random() * (maxAmount - minAmount + 1));

                    // Thả từng item riêng lẻ
                    for (int i = 0; i < amount; i++) {
                        ItemStack singleItem = itemStack.clone();
                        singleItem.setAmount(1);
                        event.getEntity().getWorld().dropItem(event.getEntity().getLocation(), singleItem);
                    }
                }
            }
        }
    }


    public List<String> readMobDropsConfig(String mobName) {
        List<String> dropsConfig = new ArrayList<>();
        File configFile = new File(Main.getPlugin().getDataFolder(), "drops/mobsDrop.yml");
        FileConfiguration config = YamlConfiguration.loadConfiguration(configFile);

        if (config.contains("mobs." + mobName)) {
            dropsConfig = config.getStringList("mobs." + mobName + ".drops");
        }

        return dropsConfig;
    }

    //Ring
    @EventHandler
    public void onClick(InventoryClickEvent event) {
        // Kiểm tra xem sự kiện có phải là người chơi click vào inventory không
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();

        // Lấy top inventory từ sự kiện
        Inventory topInventory = event.getView().getTopInventory();

        // Kiểm tra xem inventory mà người chơi đang mở có phải là top inventory không
        if (event.getClickedInventory() != null && event.getClickedInventory().equals(topInventory)) {
            int slotClicked = event.getRawSlot();
            // Kiểm tra xem slot được click có nằm trong khoảng từ 1 đến 4 không
            if (slotClicked >= 1 && slotClicked <= 4) {
                ItemStack item = event.getCurrentItem();
                itemsRing.put(slotClicked, item); // Thêm item vào itemsRing
                player.sendMessage("Bạn đã đặt item vào slot 1 - 4 trong top inventory!");
            }
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        Inventory inventory = event.getInventory();
        // Kiểm tra xem inventory đã đóng có phải là top inventory của một người chơi không
        if (event.getPlayer() instanceof Player && inventory.equals(event.getView().getTopInventory())) {
            // Xóa các slot tương ứng từ inventory
            for (int i = 1; i <= 4; i++) {
                inventory.setItem(i, null);
            }
        }
    }

    @EventHandler
    public void onOpen(InventoryOpenEvent event) {

    }

    /*public static void startInventoryCheckTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                // Lặp qua tất cả người chơi trực tuyến
                for (Player player : Bukkit.getOnlinePlayers()) {
                    // Lấy top inventory mà người chơi đang mở
                    Inventory openInventory = player.getOpenInventory().getTopInventory();
                    // Kiểm tra xem top inventory có tồn tại hay không
                    if (openInventory != null) {
                        // Gửi tin nhắn debug với số slot
                        player.sendMessage("Inventory mở, đang kiểm tra top inventory...");
                        // Lặp qua các slot từ 1 đến 4
                        for (int i = 1; i <= 4; i++) {
                            // Kiểm tra xem có item trong slot không
                            ItemStack item = openInventory.getItem(i);
                            if (item != null) {
                                // Gửi tin nhắn debug với số slot và item
                                player.sendMessage("Slot " + i + ": " + item.getType());
                            } else {
                                // Gửi tin nhắn debug nếu không có item trong slot
                                player.sendMessage("Slot " + i + " trống");
                            }
                        }
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 20L, 20L); // Chạy task mỗi giây
    }*/

    public ItemStack getItemFromSlot(int slot) {
        return itemsRing.get(slot);
    }


    /*@EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        Inventory clickedInventory = event.getClickedInventory();
        Inventory topInventory = player.getOpenInventory().getTopInventory();

        // Kiểm tra xem inventory được click có phải là inventory của người chơi không
        if (clickedInventory != null && clickedInventory.equals(player.getInventory())) {
            ItemStack clickedItem = event.getCurrentItem();

            // Kiểm tra xem item được click có phải là nhẫn không
            if (itemManager.isRing(clickedItem)) {
                // Tìm slot trống trong top inventory để đặt nhẫn vào (slot 0 hoặc slot 1)
                int emptySlot = -1;
                for (int i = 1; i <= 2; i++) {
                    if (topInventory.getItem(i) == null) {
                        emptySlot = i;
                        break;
                    }
                }

                // Nếu tìm thấy slot trống, đặt nhẫn vào và cập nhật top inventory
                if (emptySlot != -1) {
                    itemsRing.put(emptySlot, clickedItem);
                    topInventory.setItem(emptySlot, clickedItem);
                    event.setCurrentItem(null);
                    player.sendMessage("Đã đặt nhẫn vào inventory!");
                } else {
                    player.sendMessage("Không có slot trống để đặt nhẫn!");
                }
            }
        }
    }*/

    //TODO:: code tiep item ríngs
    @EventHandler
    public void onInventoryOpen(InventoryOpenEvent event) {
        Player player = (Player) event.getPlayer();
        Inventory openedInventory = event.getInventory();

        // Kiểm tra xem inventory mở có phải là inventory của người chơi không
        if (openedInventory.equals(player.getOpenInventory())) {
            // Gửi tin nhắn debug khi inventory của người chơi được mở
            player.sendMessage("Inventory của bạn đã được mở!");
        }
    }




}