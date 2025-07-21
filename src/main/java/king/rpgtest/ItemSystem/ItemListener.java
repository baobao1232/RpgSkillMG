package king.rpgtest.ItemSystem;

import com.codingforcookies.armorequip.ArmorEquipEvent;
import com.codingforcookies.armorequip.ArmorType;
import io.lumine.mythic.bukkit.events.MythicMobDeathEvent;
import io.lumine.mythic.bukkit.events.MythicMobLootDropEvent;
import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.ItemSystem.ItemUpdate.ItemUpdateGUI;
import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.LastDamagerTracker;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.effect.HealParticles;
import king.rpgtest.effect.HieuUngTest;
import king.rpgtest.effect.MagicEffect;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.*;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerAttemptPickupItemEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ItemListener implements Listener {
    private final ItemManager itemManager;
    private static final HashMap<UUID, UUID> playerWeapon = new HashMap<>();
    private static final HashMap<UUID, UUID> playerRings = new HashMap<>();
    private static final HashMap<UUID, UUID> playerRings2 = new HashMap<>();
    private static final HashMap<UUID, UUID> playernecklace = new HashMap<>();
    private static final HashMap<UUID, UUID> playerbracelet = new HashMap<>();
    private static final HashMap<UUID, HashMap<String, Integer>> previousPlayerRing = new HashMap<>();
    private static final HashMap<UUID, HashMap<String, Integer>> previousPlayerRing2 = new HashMap<>();
    private static final HashMap<UUID, HashMap<String, Integer>> previousPlayernecklace = new HashMap<>();
    private static final HashMap<UUID, HashMap<String, Integer>> previousPlayerbracelet = new HashMap<>();
    private static final HashMap<UUID, HashMap<String, Integer>> previousPlayerStats = new HashMap<>();
    private final HashMap<UUID, BukkitRunnable> activePotionTasks = new HashMap<>();
    private static final File configFile = new File(Main.getPlugin().getDataFolder(), "config.yml");
    private static final YamlConfiguration config = YamlConfiguration.loadConfiguration(configFile);
    private final String giamdinhName = ChatColor.stripColor(ChatColor.translateAlternateColorCodes('&', config.getString("gui.identify.name"))).trim();
    private final Map<UUID, UUID> recentKillers = new HashMap<>();       // entityId -> killerId
    private final Map<UUID, UUID> dropOwnershipMap = new HashMap<>();    // itemId -> playerId

    // Nạp cấu hình từ file
    private static final YamlConfiguration fileconfig = YamlConfiguration.loadConfiguration(configFile);

    public ItemListener(ItemManager itemManager) {
        this.itemManager = itemManager;
    }

//    public static void startCheckVuKhi(ItemManager itemManager) {
//        new BukkitRunnable() {
//            @Override
//            public void run() {
//                for (Player player : Bukkit.getOnlinePlayers()) {
//                    UUID playerUUID = player.getUniqueId();
//                    ItemStack mainHandItem = player.getInventory().getItemInMainHand();
//                    String itemRequiredClass = PlayerDataManager.getRequiredClass(mainHandItem);
//                    String playerClass = PlayerDataManager.getPlayerClass(player);
//
//                    boolean isValidItem = mainHandItem != null &&
//                            itemRequiredClass != null &&
//                            ItemManager.isWeaponItem(mainHandItem) &&
//                            ItemManager.isClassAllowed(playerClass, itemRequiredClass) &&
//                            onCheckStatsRequierdWeap(player, mainHandItem) &&
//                            !itemManager.isItemUnidentified(mainHandItem);
//
//                    if (!isValidItem) {
//                        if (playerWeapon.containsKey(playerUUID)) {
//                            playerWeapon.remove(playerUUID);
//                            if (previousPlayerStats.containsKey(playerUUID)) {
//                                removePlayerStats(playerUUID);
//                            }
//                        }
//                        continue;
//                    }
//
//                    ItemMeta meta = mainHandItem.getItemMeta();
//                    if (meta == null) continue;
//
//                    PersistentDataContainer container = meta.getPersistentDataContainer();
//                    NamespacedKey uuidKey = new NamespacedKey(Main.getPlugin(), "uuid_item");
//
//                    if (!container.has(uuidKey, PersistentDataType.STRING)) continue;
//
//                    String itemUUIDString = container.get(uuidKey, PersistentDataType.STRING);
//                    UUID itemUUID = UUID.fromString(itemUUIDString);
//                    UUID oldUUID = playerWeapon.get(playerUUID);
//
//                    if (oldUUID == null) {
//                        // Lần đầu cầm vũ khí hợp lệ
//                        HashMap<String, Integer> currentItemStats = itemManager.getWeaponStats(mainHandItem);
//                        previousPlayerStats.put(playerUUID, currentItemStats);
//                        playerWeapon.put(playerUUID, itemUUID);
//                        CamVuKhi(player, mainHandItem, itemManager);
//                        continue;
//                    }
//
//                    if (!oldUUID.equals(itemUUID)) {
//                        // Đổi sang vũ khí khác
//                        playerWeapon.remove(playerUUID);
//                        if (previousPlayerStats.containsKey(playerUUID)) {
//                            removePlayerStats(playerUUID);
//                        }
//
//                        HashMap<String, Integer> currentItemStats = itemManager.getWeaponStats(mainHandItem);
//                        previousPlayerStats.put(playerUUID, currentItemStats);
//                        playerWeapon.put(playerUUID, itemUUID);
//                        CamVuKhi(player, mainHandItem, itemManager);
//                    }
//                }
//            }
//        }.runTaskTimer(Main.getPlugin(), 60, 60);
//    }


    public static void clearhash(Player player) {
        UUID playerUUID = player.getUniqueId();

        removePlayerStats(playerUUID);
        removePlayerRingsStats(playerUUID, 9);
        removePlayerRingsStats(playerUUID, 10);
        removePlayerRingsStats(playerUUID, 11);
        removePlayerRingsStats(playerUUID, 12);

        previousPlayerStats.remove(playerUUID);
        previousPlayerRing.remove(playerUUID);
        previousPlayerRing2.remove(playerUUID);
        previousPlayerbracelet.remove(playerUUID);
        previousPlayernecklace.remove(playerUUID);
    }


    @EventHandler
    public void onArmorEquip(ArmorEquipEvent event) {
        Player player = event.getPlayer();
        ItemStack newArmorPiece = event.getNewArmorPiece();
        ItemStack oldArmorPiece = event.getOldArmorPiece();

        // ✅ Bước 1: XÓA bonus cũ ngay lập tức (trước khi đồ bị thay đổi hoàn toàn)
        SetBonusManager.removeSetBonuses(player);

        // ✅ Bước 2: Xử lý mặc giáp mới
        if (newArmorPiece != null && newArmorPiece.getType() != Material.AIR) {
            if (!checkStatsRequiredArmor(player, newArmorPiece)
                    || !checkAndEquipArmor(player, newArmorPiece)
                    || itemManager.isItemUnidentified(newArmorPiece)
                    || itemManager.isDurabilityLow(player, newArmorPiece)) {
                event.setCancelled(true);
                return;
            }

            itemManager.MacGiap(player, newArmorPiece);
            SetBonusManager.resetSetLoreColor(newArmorPiece); // reset lore khi mặc
        }

        // ✅ Bước 3: Xử lý tháo giáp cũ
        if (oldArmorPiece != null && oldArmorPiece.getType() != Material.AIR) {
            itemManager.ThaoGiap(player, oldArmorPiece);
            SetBonusManager.resetSetLoreColor(oldArmorPiece);
        }

        // ✅ Bước 4: Đợi 1 tick rồi cộng lại bonus đúng theo đồ hiện tại
        Bukkit.getScheduler().runTaskLater(Main.getPlugin(), () -> {
            SetBonusManager.updateSetLoreColorForPlayer(player);
            SetBonusManager.checkAndApplySetBonuses(player); // cộng lại bonus mới
        }, 1L);
    }

    private boolean checkAndEquipArmor(Player player, ItemStack armor) {

        // Lấy level của người chơi
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        int playerLevel = playerData.getLEVEL();

        // Lấy level yêu cầu từ item giáp
        int requiredLevel = itemManager.getRequiredLevelFromItem(armor);

        // Kiểm tra xem level của người chơi có đủ để mặc giáp không
        if (playerLevel < requiredLevel) {
            player.sendMessage(Main.getPlugin().getMessage("message.items.member.level_to_low",null));
            return false; // Trả về false nếu không đủ level để mặc giáp
        }

        return true; // Trả về true nếu mặc giáp thành công
    }

    private boolean checkStatsRequiredArmor(Player player, ItemStack armorPiece) {
        PersistentDataContainer container = armorPiece.getItemMeta().getPersistentDataContainer();
        CharacterData playerData = PlayerDataManager.getCharacterData(player);

        int requiredSTR = container.getOrDefault(new NamespacedKey(Main.getPlugin(), "required_str"), PersistentDataType.INTEGER, 0);
        int requiredDEF = container.getOrDefault(new NamespacedKey(Main.getPlugin(), "required_def"), PersistentDataType.INTEGER, 0);
        int requiredDEX = container.getOrDefault(new NamespacedKey(Main.getPlugin(), "required_dex"), PersistentDataType.INTEGER, 0);
        int requiredAP = container.getOrDefault(new NamespacedKey(Main.getPlugin(), "required_ap"), PersistentDataType.INTEGER, 0);
        int requiredMP = container.getOrDefault(new NamespacedKey(Main.getPlugin(), "required_mp"), PersistentDataType.INTEGER, 0);

        int playerSTR = playerData.getSTATS().getSTR();
        int playerDEF = playerData.getSTATS().getDEF();
        int playerDEX = playerData.getSTATS().getDEX();
        int playerAP = playerData.getSTATS().getAP();
        int playerMP = playerData.getSTATS().getMP();

        if (playerSTR < requiredSTR) {
            player.sendMessage(Main.getPlugin().getMessage("message.items.member.not_enough_stats", "STR"));
            return false;
        }
        if (playerDEF < requiredDEF) {
            player.sendMessage(Main.getPlugin().getMessage("message.items.member.not_enough_stats", "DEF"));
            return false;
        }
        if (playerDEX < requiredDEX) {
            player.sendMessage(Main.getPlugin().getMessage("message.items.member.not_enough_stats", "DEX"));
            return false;
        }
        if (playerAP < requiredAP) {
            player.sendMessage(Main.getPlugin().getMessage("message.items.member.not_enough_stats", "AP"));
            return false;
        }
        if (playerMP < requiredMP) {
            player.sendMessage(Main.getPlugin().getMessage("message.items.member.not_enough_stats", "MP"));
            return false;
        }

        return true;
    }

    public static boolean onCheckStatsRequierdWeap(Player player, ItemStack weap){

        PersistentDataContainer container = weap.getItemMeta().getPersistentDataContainer();
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        if(playerData == null){
            player.sendMessage(Main.getPlugin().getMessage("message.player_data_notfound", null));
            return false;
        }
        String requiredClass = container.getOrDefault(new NamespacedKey(Main.getPlugin(), "class_required"), PersistentDataType.STRING, null);
        int requiredlv = container.getOrDefault(new NamespacedKey(Main.getPlugin(), "level_required"), PersistentDataType.INTEGER, 0);
        int requiredSTR = container.getOrDefault(new NamespacedKey(Main.getPlugin(), "required_str"), PersistentDataType.INTEGER, 0);
        int requiredDEF = container.getOrDefault(new NamespacedKey(Main.getPlugin(), "required_def"), PersistentDataType.INTEGER, 0);
        int requiredDEX = container.getOrDefault(new NamespacedKey(Main.getPlugin(), "required_dex"), PersistentDataType.INTEGER, 0);
        int requiredAP = container.getOrDefault(new NamespacedKey(Main.getPlugin(), "required_ap"), PersistentDataType.INTEGER, 0);
        int requiredMP = container.getOrDefault(new NamespacedKey(Main.getPlugin(), "required_mp"), PersistentDataType.INTEGER, 0);

        int playerLV = playerData.getLEVEL();
        int playerSTR = playerData.getSTATS().getSTR();
        int playerDEF = playerData.getSTATS().getDEF();
        int playerDEX = playerData.getSTATS().getDEX();
        int playerAP = playerData.getSTATS().getAP();
        int playerMP = playerData.getSTATS().getMP();
        String playerClass = playerData.getCLASS();

        if (requiredClass != null) {
            List<String> requiredClasses = Arrays.asList(requiredClass.split(","));
            boolean isClassMatched = requiredClasses.stream()
                    .map(String::trim)
                    .anyMatch(c -> c.equalsIgnoreCase(playerClass));

            if (!isClassMatched) {
                return false;
            }
        }

        if(playerLV < requiredlv){
            return false;
        }

        if((playerSTR < requiredSTR) || (playerDEF < requiredDEF) || (playerDEX < requiredDEX)
        || (playerAP < requiredAP) || (playerMP < requiredMP)){
            return false;
        }

        return true;
    }

    private static void DeoThoiTrang(Player player, ItemStack item, ItemManager itemManager){
        UUID playerUUID = player.getUniqueId();

        // Lấy các chỉ số từ món đồ
        int str = itemManager.getStatFromRings(item, "STR");
        int xp = itemManager.getStatFromRings(item, "XPBONUS");
        int def = itemManager.getStatFromRings(item, "DEF"); // Chỉ số Defense
        int dex = itemManager.getStatFromRings(item, "DEX"); // Chỉ số Dexterity
        int ap = itemManager.getStatFromRings(item, "AP"); // Chỉ số Attack Power
        int hp = itemManager.getStatFromRings(item, "HP"); // Chỉ số Health Points
        int mp = itemManager.getStatFromRings(item, "MP"); // Chỉ số Mana Points
        int spd = itemManager.getStatFromRings(item, "SPD"); // Chỉ số Speed
        int atkSpd = itemManager.getStatFromRings(item, "ATKSPD"); // Chỉ số Attack Speed
        int id = itemManager.getStatFromRings(item, "ID"); // Chỉ số ID (nếu cần thiết)
        int ba = itemManager.getStatFromRings(item, "BA"); // Chỉ số Battle Ability (nếu cần thiết)
        double cdr = itemManager.getStatFromRings(item, "CDR");

        // Cập nhật các chỉ số cho người chơi
        PlayerDataManager.modifyStat(playerUUID, "STR", str, true);
        PlayerDataManager.modifyStat(playerUUID, "XPBONUS", xp, true);
        PlayerDataManager.modifyStat(playerUUID, "DEF", def, true);
        PlayerDataManager.modifyStat(playerUUID, "DEX", dex, true); // Cập nhật Dexterity
        PlayerDataManager.modifyStat(playerUUID, "AP", ap, true); // Cập nhật Attack Power
        PlayerDataManager.modifyStat(playerUUID, "HP", hp, true); // Cập nhật Health Points
        PlayerDataManager.modifyStat(playerUUID, "MP", mp, true); // Cập nhật Mana Points
        PlayerDataManager.modifyStat(playerUUID, "SPD", spd, true); // Cập nhật Speed
        PlayerDataManager.modifyStat(playerUUID, "ATKSPD", atkSpd, true); // Cập nhật Attack Speed
        PlayerDataManager.modifyStat(playerUUID, "ID", id, true); // Cập nhật ID
        PlayerDataManager.modifyStat(playerUUID, "BA", ba, true); // Cập nhật Battle Ability
        PlayerDataManager.modifyStat(playerUUID, "CDR", cdr, true);
    }

//    private static void CamVuKhi(Player player, ItemStack weapon, ItemManager itemManager) {
//        UUID playerUUID = player.getUniqueId();
//
//        int fire = itemManager.getStatsFromWeap(weapon, "FIRE");
//        int poison = itemManager.getStatsFromWeap(weapon, "POISON");
//        int wilted = itemManager.getStatsFromWeap(weapon, "WILTED");
//        int ice = itemManager.getStatsFromWeap(weapon, "ICE");
//
//        int str = itemManager.getStatsFromWeap(weapon, "STR");
//        int def = itemManager.getStatsFromWeap(weapon, "DEF");
//        int dex = itemManager.getStatsFromWeap(weapon, "DEX");
//        int ap = itemManager.getStatsFromWeap(weapon, "AP");
//        int mp = itemManager.getStatsFromWeap(weapon, "MP");
//        int hp = itemManager.getStatsFromWeap(weapon, "HP");
//        int ba = itemManager.getStatsFromWeap(weapon, "BA");
//        double cdr = itemManager.getStatsFromWeap(weapon, "CDR");
//
//        // Lấy stats UP từ item
//        int strUp = itemManager.getStatsFromWeap(weapon, "STR_UP");
//        int defUp = itemManager.getStatsFromWeap(weapon, "DEF_UP");
//        int dexUp = itemManager.getStatsFromWeap(weapon, "DEX_UP");
//        int apUp = itemManager.getStatsFromWeap(weapon, "AP_UP");
//        int mpUp = itemManager.getStatsFromWeap(weapon, "MP_UP");
//        int hpUp = itemManager.getStatsFromWeap(weapon, "HP_UP");
//        int baUp = itemManager.getStatsFromWeap(weapon, "BA_UP");
//        int cdrUp = itemManager.getStatsFromWeap(weapon, "CDR_UP");
//
//        // Cộng các stats UP vào stats chính
//        str += strUp;
//        def += defUp;
//        dex += dexUp;
//        ap += apUp;
//        mp += mpUp;
//        hp += hpUp;
//        ba += baUp;
//        cdr += cdrUp;
//
//        // Xử lý metadata rune
//        ItemMeta meta = weapon.getItemMeta();
//        if (meta != null) {
//            PersistentDataContainer container = meta.getPersistentDataContainer();
//            // Lấy số lượng slot rune từ PDC
//            NamespacedKey slotRuneKey = new NamespacedKey(Main.getPlugin(), "runeslot");
//            int slotRuneCount = 0;
//            if (container.has(slotRuneKey, PersistentDataType.INTEGER)) {
//                slotRuneCount = container.get(slotRuneKey, PersistentDataType.INTEGER);
//            }
//            int totalStrRune = 0;
//            int totalDefRune = 0;
//            int totalDexRune = 0;
//            int totalApRune = 0;
//            int totalMprune = 0;
//            int totalHpRune = 0;
//            double totalCdrRune = 0;
//
//            // Lặp qua số lượng slot rune đã được chỉ định
//            for (int i = 1; i <= slotRuneCount; i++) {
//                NamespacedKey key = new NamespacedKey(Main.getPlugin(), "slot_rune_" + i);
//                if (container.has(key, PersistentDataType.STRING)) {
//                    String runeData = container.get(key, PersistentDataType.STRING);
//                    // Cộng giá trị rune vào các tổng tương ứng
//                    int[] runeValues = itemManager.processRuneData(runeData);
//                    totalStrRune += runeValues[0];
//                    totalDexRune += runeValues[1];
//                    totalApRune += runeValues[2];
//                    totalHpRune += runeValues[3];
//                    totalMprune += runeValues[4];
//                    totalDefRune += runeValues[5];
//                    totalCdrRune += runeValues[6];
//                }
//            }
//            // Cộng các stats từ rune vào stats chính
//            str += totalStrRune;
//            def += totalDefRune;
//            dex += totalDexRune;
//            ap += totalApRune;
//            mp += totalMprune;
//            hp += totalHpRune;
//            cdr += totalCdrRune;
//        }
//
//        // Cập nhật các stats từ item giáp vào stats của người chơi
//        PlayerDataManager.modifyStat(playerUUID, "STR", str, true);
//        PlayerDataManager.modifyStat(playerUUID, "DEF", def, true);
//        PlayerDataManager.modifyStat(playerUUID, "DEX", dex, true);
//        PlayerDataManager.modifyStat(playerUUID, "AP", ap, true);
//        PlayerDataManager.modifyStat(playerUUID, "MP", mp, true);
//        PlayerDataManager.modifyStat(playerUUID, "HP", hp, true);
//        PlayerDataManager.modifyStat(playerUUID, "BA", ba, true);
//        PlayerDataManager.modifyStat(playerUUID, "CDR", cdr, true);
//        PlayerDataManager.modifyStat(playerUUID, "FIRE", fire, true);
//        PlayerDataManager.modifyStat(playerUUID, "POISON", poison, true);
//        PlayerDataManager.modifyStat(playerUUID, "WILTED", wilted, true);
//        PlayerDataManager.modifyStat(playerUUID, "ICE", ice, true);
//
//        HieuUngTest.StopHieuUng();
//    }

    private static void TruStats(Player player, HashMap<String, Integer> previousItemStats) {
        UUID playerUUID = player.getUniqueId();

        // Trừ các thuộc tính từ item trước đó
        int str = previousItemStats.getOrDefault("STR", 0);
        int def = previousItemStats.getOrDefault("DEF", 0);
        int dex = previousItemStats.getOrDefault("DEX", 0);
        int ap = previousItemStats.getOrDefault("AP", 0);
        int mp = previousItemStats.getOrDefault("MP", 0);
        int hp = previousItemStats.getOrDefault("HP", 0);
        int ba = previousItemStats.getOrDefault("BA", 0);
        double cdr = previousItemStats.getOrDefault("CDR", 0);
        int fire = previousItemStats.getOrDefault("FIRE", 0);
        int poison = previousItemStats.getOrDefault("POISON", 0);
        int wilted = previousItemStats.getOrDefault("WILTED", 0);
        int ice = previousItemStats.getOrDefault("ICE", 0);

        PlayerDataManager.modifyStat(playerUUID, "STR", str, false);
        PlayerDataManager.modifyStat(playerUUID, "DEF", def, false);
        PlayerDataManager.modifyStat(playerUUID, "DEX", dex, false);
        PlayerDataManager.modifyStat(playerUUID, "AP", ap, false);
        PlayerDataManager.modifyStat(playerUUID, "MP", mp, false);
        PlayerDataManager.modifyStat(playerUUID, "HP", hp, false);
        PlayerDataManager.modifyStat(playerUUID, "BA", ba,false);
        PlayerDataManager.modifyStat(playerUUID, "CDR", cdr, false);
        PlayerDataManager.modifyStat(playerUUID, "FIRE", fire, false);
        PlayerDataManager.modifyStat(playerUUID, "POISON", poison, false);
        PlayerDataManager.modifyStat(playerUUID, "WILTED", wilted, false);
        PlayerDataManager.modifyStat(playerUUID, "ICE", ice, false);


    }

    public static void removePlayerStats(UUID playerUUID) {
        if (previousPlayerStats.containsKey(playerUUID)) {
            HashMap<String, Integer> previousItemStats = previousPlayerStats.get(playerUUID);
            Player player = Bukkit.getPlayer(playerUUID);
            player.sendMessage("da remove stats m roi ne");
            if (player != null) {
                TruStats(player, previousItemStats);
                previousPlayerStats.remove(playerUUID);
            }
        }
    }

    //Binh thuoc
    @EventHandler
    public void onSuDungBinhThuoc(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        Action action = event.getAction();

        if ((action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) && item != null) {
            UUID playerUUID = player.getUniqueId();

            if (activePotionTasks.containsKey(playerUUID)) {
                activePotionTasks.get(playerUUID).cancel();
                activePotionTasks.remove(playerUUID);
                player.sendMessage("Đã hủy việc sử dụng bình thuốc.");
                return;
            }

            if (itemManager.isBinhThuocHP(item)) {
                double current = player.getHealth();
                double max = player.getMaxHealth();
                if (current >= max) {
                    player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_potion_full", "Máu"));
                    return;
                }

                int value = getHealthFromBinhThuoc(item);
                consumePotion(player, item, "Máu", (int) current, (int) max, value, newVal -> {
                    player.setHealth(newVal);
//                    PlayerDataManager.getCharacterData(player).setCURRENTHP(newVal);
                });

            } else if (itemManager.isBinhThuocMana(item)) {
                CharacterData data = PlayerDataManager.getCharacterData(player);
                int current = data.getCURRENTMP();
                int max = data.getMAXMP();
                if (current >= max) {
                    player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_potion_full", "Mana"));
                    return;
                }

                int value = getManaFromBinhThuoc(item);
                consumePotion(player, item, "Mana", current, max, value, newVal -> {
                    data.setCURRENTMP(newVal);
                });
            }
        }
    }

    private void consumePotion(Player player, ItemStack item, String type, int current, int max, int value, Consumer<Integer> setValueFunc) {
        UUID playerUUID = player.getUniqueId();
        player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_potion_waiting", null));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 60, 3, false, false, true));

        BukkitRunnable task = new BukkitRunnable() {
            int countdown = 3;

            @Override
            public void run() {
                if (countdown > 0) {
                    player.playSound(player.getLocation(), Sound.ENTITY_GENERIC_DRINK, 1.0f, 1.0f);
                    countdown--;
                } else {
                    int newVal = current + value;
                    if (newVal > max) newVal = max;

                    if (current < max) {
                        setValueFunc.accept(newVal);
                        HealParticles.createHealParticles(player);
                        PlayerDataManager.showHologram(player, "buff", value);

                        item.setAmount(item.getAmount() - 1);
                        if (item.getAmount() == 0) {
                            player.getInventory().setItem(player.getInventory().getHeldItemSlot(), null);
                        }
                    } else {
                        player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_potion_full", type));
                    }

                    activePotionTasks.remove(playerUUID);
                    cancel();
                }
            }
        };

        activePotionTasks.put(playerUUID, task);
        task.runTaskTimer(Main.getPlugin(), 0L, 20L);
    }

    @EventHandler
    public void onPlayerItemHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        UUID playerUUID = player.getUniqueId();

        // Kiểm tra nếu người chơi có task đang chạy
        if (activePotionTasks.containsKey(playerUUID)) {
            // Hủy task đang chạy
            activePotionTasks.get(playerUUID).cancel();
            activePotionTasks.remove(playerUUID);
            player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_potion_cancel", null));
        }
    }

    private int getHealthFromBinhThuoc(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            PersistentDataContainer container = meta.getPersistentDataContainer();
            NamespacedKey healthKey = new NamespacedKey(Main.getPlugin(), "hp_regen");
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
            NamespacedKey manaKey = new NamespacedKey(Main.getPlugin(), "mana_regen");
            if(container.has(manaKey, PersistentDataType.INTEGER)){
                return container.get(manaKey, PersistentDataType.INTEGER);
            }
        }
        return 0;
    }

    //mythicmobs event drop
    @EventHandler
    public void onMythicMobDeath(MythicMobDeathEvent event){
        String mobName = event.getMobType().getInternalName();

        Entity entity = event.getEntity();
        if (!(entity instanceof LivingEntity mob)) return;

        Player player = LastDamagerTracker.getLastDamager(mob);

        Bukkit.getLogger().info("[DEBUG] Mob chết: " + mobName + " | Killer: " + (player != null ? player.getName() : "null"));

        List<String> dropsConfig = readMobDropsConfig(mobName);
        for (String dropConfig : dropsConfig) {
            String[] parts = dropConfig.split("\\s+");
            if (parts.length >= 3) {
                String fileName = parts[0];
                Bukkit.getLogger().info("[DEBUG] Đang xử lý item file: " + fileName);

                ItemStack itemStack = itemManager.loadItemFromFileWithName(fileName);
                if (itemStack == null) {
                    Bukkit.getLogger().warning("[DEBUG] Không load được item từ file: " + fileName);
                    continue;
                }

                double chance = Double.parseDouble(parts[2]);
                if (Math.random() < chance) {
                    int minAmount = 1, maxAmount = 1;
                    String[] amountParts = parts[1].split("-");
                    if (amountParts.length > 1) {
                        minAmount = Integer.parseInt(amountParts[0]);
                        maxAmount = Integer.parseInt(amountParts[1]);
                    } else {
                        minAmount = maxAmount = Integer.parseInt(parts[1]);
                    }

                    int amount = minAmount + (int) (Math.random() * (maxAmount - minAmount + 1));

                    for (int i = 0; i < amount; i++) {
                        ItemStack singleItem = itemStack.clone();
                        singleItem.setAmount(1);

                        String rarity = "normal";
                        ItemMeta meta = singleItem.getItemMeta();
                        if (meta != null && meta.getPersistentDataContainer().has(new NamespacedKey(Main.getPlugin(), "rarity"), PersistentDataType.STRING)) {
                            rarity = meta.getPersistentDataContainer().get(new NamespacedKey(Main.getPlugin(), "rarity"), PersistentDataType.STRING);
                        }

                        Bukkit.getLogger().info("[DEBUG] Item: " + fileName + " | rarity: " + rarity);

                        if (rarity.equalsIgnoreCase("normal")) {
                            Item dropped = event.getEntity().getWorld().dropItem(event.getEntity().getLocation(), singleItem);
                            Bukkit.getScheduler().runTaskLater(Main.getPlugin(), () -> {
                                if (dropped.isValid()) dropped.remove();
                            }, 20L * 30);
                            Bukkit.getLogger().info("[DEBUG] Rarity normal -> không spawn hiệu ứng.");
                        } else {
                            int modelEffect = switch (rarity.toLowerCase()) {
                                case "epic" -> 113;
                                case "rare"   -> 113;
                                case "legend"   -> 12104;
                                default       -> -1;
                            };

                            Location dropLoc = event.getEntity().getLocation();
                            Bukkit.getLogger().info("[DEBUG] modelEffect: " + modelEffect);

                            if (modelEffect != -1) {
                                itemManager.spawnItemWithEffectDrop(dropLoc, singleItem, modelEffect, 0.55f);
                                Bukkit.getLogger().info("[DEBUG] Đã gọi spawnItemWithEffectDrop() với modelId=" + modelEffect);
                            } else {
                                Item dropped = event.getEntity().getWorld().dropItem(dropLoc, singleItem);
                                Bukkit.getLogger().info("[DEBUG] Không có model effect hợp lệ, drop bình thường.");
                                Bukkit.getScheduler().runTaskLater(Main.getPlugin(), () -> {
                                    if (dropped.isValid()) dropped.remove();
                                }, 20L * 30);
                            }
                        }
                    }
                } else {
                    Bukkit.getLogger().info("[DEBUG] Không rơi do không đủ % tỉ lệ.");
                }
            }
        }

        LastDamagerTracker.clear(mob);
    }



    @EventHandler
    public void onMythicMobLootDrop(MythicMobLootDropEvent event) {
//        Bukkit.getLogger().info("2");
        Entity entity = event.getEntity();
        if (!(entity instanceof LivingEntity mob)) return;
//        Bukkit.getLogger().info("3");

        Player killer = LastDamagerTracker.getLastDamager(mob); // <-- Lấy từ tracker

        if (killer == null) return;
//        Bukkit.getLogger().info("4");

        int exp = event.getExp();
        event.setExp(0); // Chặn exp orb rơi

        killer.sendMessage("§e[DEBUG] Giết mob: " + mob.getName() + " | Exp: " + exp);

        PlayerExpChangeEvent expEvent = new PlayerExpChangeEvent(killer, exp);
        Bukkit.getPluginManager().callEvent(expEvent);

        if (expEvent.getAmount() > 0) {
            killer.giveExp(expEvent.getAmount());
        }

        // Gán người giết để xử lý quyền nhặt đồ
        UUID entityId = mob.getUniqueId();
        recentKillers.put(entityId, killer.getUniqueId());

        // Xóa sau 5 giây
        Bukkit.getScheduler().runTaskLater(Main.getPlugin(), () ->
                recentKillers.remove(entityId), 100L);
            LastDamagerTracker.clear(mob);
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

    @EventHandler
    public void onItemSpawn(ItemSpawnEvent event) {
        org.bukkit.entity.Item item = event.getEntity();

        item.getNearbyEntities(2, 2, 2).stream()
                .filter(e -> recentKillers.containsKey(e.getUniqueId()))
                .findFirst()
                .ifPresent(e -> {
                    UUID killerId = recentKillers.get(e.getUniqueId());
                    dropOwnershipMap.put(item.getUniqueId(), killerId);

                    Bukkit.getScheduler().runTaskLater(Main.getPlugin(), () ->
                            dropOwnershipMap.remove(item.getUniqueId()), 20L * 60);
                });
    }

    @EventHandler
    public void onItemPickup(PlayerAttemptPickupItemEvent event) {
        Player player = event.getPlayer();
        Item item = event.getItem();
        UUID killerId = dropOwnershipMap.get(item.getUniqueId());

        if (killerId != null && !killerId.equals(player.getUniqueId())) {
            Player killer = Bukkit.getPlayer(killerId);
            if (killer == null || !PartyManager.getPartyMembers(killer).contains(player)) {
                event.setCancelled(true);
                return;
            }
        }

        // Xóa hiệu ứng nếu có
        ItemDisplay display = itemManager.getEffectDisplay(item.getUniqueId());
        if (display != null && display.isValid()) {
            display.remove();
            itemManager.removeEffectDisplay(item.getUniqueId());
        }
    }


    //Giam dinh
    @EventHandler
    public void onGiamDinh(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        Inventory inventoryClick = event.getClickedInventory();
        String title = ChatColor.stripColor(event.getView().getOriginalTitle()).trim();

        if (inventoryClick != null && title.equalsIgnoreCase(giamdinhName)) {

            event.setCancelled(true);
            int rawSlot = event.getRawSlot();
            ItemStack clickedItem = event.getCurrentItem();
            ItemStack itemInSlot19 = event.getView().getItem(19);
            ItemStack itemInSlot25 = event.getView().getItem(25); // Lấy item ở slot 25

            // Debug messages to track the flow
            //player.sendMessage("Slot clicked: " + rawSlot);
            if (!itemManager.isItemUnidentified(clickedItem) && rawSlot != 19 && rawSlot != 22 && rawSlot != 25 && rawSlot != 0 && rawSlot != 1 && rawSlot != 2 && rawSlot != 3 && rawSlot != 4) {
                return;
            }

            if (rawSlot == 0){
                player.closeInventory();
                return;
            }

            if (rawSlot == 1 || rawSlot == 2){
                ItemUpdateGUI.openGUICuongHoa(player, null);
                return;
            }

            if (rawSlot == 3 || rawSlot == 4){
                return;
            }

            if (rawSlot == 22) { // Nếu người chơi click vào slot đồng ý giám định
                //player.sendMessage("Slot đồng ý giám định được click.");
                event.setCancelled(true);

                if (itemInSlot19 == null){
                   player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_identified_noitem", null));
                   return;
                }
                double price = fileconfig.getDouble("gia_giam_dinh");
                double playerBalance = PlayerDataManager.getPlayerMoney(player);
                if (playerBalance < price){
                    player.sendMessage(Main.getPlugin().getMessage("message.not_enough_money", "Giám định vật phẩm này"));
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                    return;
                }
                PlayerDataManager.takePlayerMoney(player, price);
                itemManager.cancelCountdownTask(player);

                // Đếm ngược từ 3 đến 0
                BukkitTask countdownTask = new BukkitRunnable() {
                    int count = 2;

                    @Override
                    public void run() {
                        if (count > 0) {
                            // Cập nhật số lượng item trong slot 22
                            ItemStack slot22Item = player.getOpenInventory().getItem(22);
                            if (slot22Item != null) {
                                slot22Item.setAmount(count);
                                player.getOpenInventory().setItem(22, slot22Item);
                            }
                            count--;
                        } else {
                            // Kiểm tra lại lần nữa xem người chơi có còn trong giao diện giám định không
                            if (title.equalsIgnoreCase(giamdinhName)) {
                                DongyGiamDinh(player, itemInSlot19);
                            } else {
                                player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_identified_cancel", null));
                            }
                            this.cancel(); // Dừng BukkitRunnable
                        }
                    }
                }.runTaskTimer(Main.getPlugin(), 0L, 20L); // 20 ticks = 1 giây
                player.setMetadata("countdownTask", new FixedMetadataValue(Main.getPlugin(), countdownTask));
                return;
            }

            player.sendMessage("Slot khác được click. " + rawSlot);
            if (clickedItem != null) {
                // nếu 2 slot điều trống
                if (itemInSlot19 == null && itemInSlot25 == null) {
                    player.getOpenInventory().getTopInventory().setItem(19, clickedItem);
                    event.setCurrentItem(null);
                    return;
                }

                // Nếu slot 19 trống và slot 25 có item
                if (itemInSlot19 == null && itemInSlot25 != null) {
                    if (rawSlot == 25){
                        player.sendMessage("Click 25");
                        itemManager.moveItemToPlayerInventory(player, itemInSlot25);
                        player.getOpenInventory().getTopInventory().setItem(25, null);
                        return;
                    }
                    player.sendMessage("Click 19");
                    player.getOpenInventory().getTopInventory().setItem(19, clickedItem);
                    itemManager.moveItemToPlayerInventory(player, itemInSlot25);
                    player.getOpenInventory().getTopInventory().setItem(25, null);
                    event.setCurrentItem(null);
                    return;
                }

                // Nếu có item ở slot 19
                if (itemInSlot19 != null && itemInSlot25 == null) {
                    itemManager.moveItemToPlayerInventory(player, itemInSlot19);
                    player.getOpenInventory().getTopInventory().setItem(19, clickedItem);
                    event.setCurrentItem(null);
                    return;
                }
            }

        }
    }

    private void DongyGiamDinh(Player player, ItemStack itemInSlot19) {
        if (itemInSlot19 == null) {
            player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_identified_noitem", null));
            return;
        }

        if (!itemManager.isItemUnidentified(itemInSlot19)) {
            player.sendMessage(Main.getPlugin().getMessage("message.items.member.item_identified_noitem", null));
            return;
        }

        // Lấy metadata từ itemInSlot19
        ItemMeta meta = itemInSlot19.getItemMeta();
        if (meta == null) {
            player.sendMessage(Main.getPlugin().getMessage("message.item_error", null));
            return;
        }

        // Lấy tên file từ metadata
        NamespacedKey fileKey = new NamespacedKey(Main.getPlugin(), "fileName");
        PersistentDataContainer container = meta.getPersistentDataContainer();
        if (!container.has(fileKey, PersistentDataType.STRING)) {
            player.sendMessage(Main.getPlugin().getMessage("message.items.admin.item_notfound", null));
            return;
        }

        String fileName = container.get(fileKey, PersistentDataType.STRING);

        // Sử dụng hàm loadItemFromFileWithName để tải item từ tên file
        ItemStack itemFromFile = itemManager.loadItemFromFileWithNameForGiamDinh(fileName);
        if (itemFromFile == null) {
            player.sendMessage(Main.getPlugin().getMessage("message.items.admin.item_notfound", null));
            return;
        }
        player.getOpenInventory().setItem(19, null);
        player.getOpenInventory().setItem(25, itemFromFile);

        player.sendMessage(Main.getPlugin().getMessage("message.items.admin.item_identified_success", null));
    }

    @EventHandler
    public void DongGuiGiamDinh(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        Inventory inventory = event.getInventory();
        String title = ChatColor.stripColor(event.getView().getOriginalTitle().trim());
        if (title.equalsIgnoreCase(giamdinhName)) {
            itemManager.cancelCountdownTask(player);

            // Danh sách các slot cần kiểm tra khi đóng GUI
            int[] slotsToCheck = {19, 25};

            for (int slot : slotsToCheck) {
                ItemStack item = inventory.getItem(slot);
                if (item != null && item.getType() != Material.AIR) {
                    itemManager.moveItemToPlayerInventory(player, item);
                }
            }
        }
    }

    private boolean ClickSlotGiamDinh(int rawSlot){
        return rawSlot == 19 || rawSlot == 12;
    }
    //Ring
    public static void startcheckRingSlots(ItemManager itemManager) {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    Inventory inventory = player.getInventory();
                    if (inventory.getType() == InventoryType.PLAYER) {
                        for (int slot = 9; slot <= 12; slot++) {
                            checkAndSaveRingItem(player, inventory, slot, itemManager);
                        }
                    }
                }
            }
            private void checkAndSaveRingItem(Player player, Inventory inventory, int slot, ItemManager itemManager) {
                // Kiểm tra xem slot có phải là slot 9 không
                ItemStack item = inventory.getItem(slot);
                if(itemManager.isItemUnidentified(item)){
                    return;
                }

                switch (slot){
                    case 9:
                        if (item != null && item.getType() != Material.AIR && itemManager.isSpecificType(item, "ring")) {
                            ItemMeta meta = item.getItemMeta();
                            if (meta != null) {
                                PersistentDataContainer container = meta.getPersistentDataContainer();
                                NamespacedKey uuidKey = new NamespacedKey(Main.getPlugin(), "uuid_item");

                                // Lấy UUID của player
                                UUID playerUUID = player.getUniqueId();

                                // Kiểm tra xem UUID của player đã có trong previousPlayerRing chưa
                                if (container.has(uuidKey, PersistentDataType.STRING)) {
                                    // Nếu chưa có, tạo một hashmap mới cho player này
                                    // Lấy UUID của item từ metadata
                                    UUID itemUUID = UUID.fromString(container.get(uuidKey, PersistentDataType.STRING));
                                    if (playerRings.containsKey(playerUUID) && playerRings.get(playerUUID).equals(itemUUID)) {
                                        //player.sendMessage("UUID của ring đang cầm đã có lưu.");
                                        //player.sendMessage("UUID: " + itemUUID);
                                        return;
                                    } else {
                                        playerRings.remove(playerUUID);
                                        if (previousPlayerRing.containsKey(playerUUID)) {
                                            removePlayerRingsStats(playerUUID, slot);
                                            player.sendMessage("Đã xoá previousPlayerRingsStats thành công");

                                        }
                                        HashMap<String, Integer> itemStats = itemManager.getRingStats(item);
                                        // Lưu stats của item vào hashmap của player
                                        playerRings.put(playerUUID, itemUUID);
                                        previousPlayerRing.put(playerUUID, itemStats);
                                        //Bukkit.getLogger().info("Previous Player Ring: " + previousPlayerRing);

                                        // Lưu UUID của item vào playerRings
                                        playerRings.put(playerUUID, itemUUID);

                                        // Gửi thông báo cho player
                                        player.sendMessage("Current Item Stats: " + itemStats);

                                        // Gọi hàm thực hiện việc đeo thời trang (nếu có)
                                        DeoThoiTrang(player, item, itemManager);
                                    }

                                }
                            }
                        }else{
                            // Nếu item không phải là vũ khí, xoá entry khỏi playerWeapon và gọi hàm removePlayerStats
                            //player.sendMessage("Con cac ne ban");
                            UUID playerUUID = player.getUniqueId();
                            if (playerRings.containsKey(playerUUID)) {
                                //player.sendMessage("Con cac ne ban 1");
                                playerRings.remove(playerUUID);
                                if (previousPlayerRing.containsKey(playerUUID)) {
                                    //player.sendMessage("Con cac ne ban 2");
                                    removePlayerRingsStats(playerUUID, slot);
                                    //player.sendMessage("Đã xoá previousPlayerStats thành công");
                                }
                            }
                        }
                        break;
                    case 10:
                        if (item != null && item.getType() != Material.AIR && itemManager.isSpecificType(item, "ring")) {
                            ItemMeta meta = item.getItemMeta();
                            if (meta != null) {
                                PersistentDataContainer container = meta.getPersistentDataContainer();
                                NamespacedKey uuidKey = new NamespacedKey(Main.getPlugin(), "uuid_item");

                                // Lấy UUID của player
                                UUID playerUUID = player.getUniqueId();

                                // Kiểm tra xem UUID của player đã có trong previousPlayerRing chưa
                                if (container.has(uuidKey, PersistentDataType.STRING)) {
                                    // Nếu chưa có, tạo một hashmap mới cho player này
                                    // Lấy UUID của item từ metadata
                                    UUID itemUUID = UUID.fromString(container.get(uuidKey, PersistentDataType.STRING));
                                    if (playerRings2.containsKey(playerUUID) && playerRings2.get(playerUUID).equals(itemUUID)) {
                                        //player.sendMessage("UUID của ring đang cầm đã có lưu.");
                                        //player.sendMessage("UUID: " + itemUUID);
                                        return;
                                    } else {

                                        playerRings2.remove(playerUUID);
                                        if (previousPlayerRing2.containsKey(playerUUID)) {
                                            removePlayerRingsStats(playerUUID, slot);
                                            player.sendMessage("Đã xoá previousPlayerRingsStats thành công");

                                        }
                                        HashMap<String, Integer> itemStats = itemManager.getRingStats(item);
                                        // Lưu stats của item vào hashmap của player
                                        playerRings2.put(playerUUID, itemUUID);
                                        previousPlayerRing2.put(playerUUID, itemStats);
                                        //Bukkit.getLogger().info("Previous Player Ring: " + previousPlayerRing);

                                        // Lưu UUID của item vào playerRings
                                        playerRings2.put(playerUUID, itemUUID);

                                        // Gửi thông báo cho player
                                        player.sendMessage("Current Item Stats: " + itemStats);

                                        // Gọi hàm thực hiện việc đeo thời trang (nếu có)
                                        DeoThoiTrang(player, item, itemManager);
                                    }

                                }
                            }
                        }else{
                            // Nếu item không phải là vũ khí, xoá entry khỏi playerWeapon và gọi hàm removePlayerStats
                            //player.sendMessage("Con cac ne ban");
                            UUID playerUUID = player.getUniqueId();
                            if (playerRings2.containsKey(playerUUID)) {
                                //player.sendMessage("Con cac ne ban 1");
                                playerRings2.remove(playerUUID);
                                if (previousPlayerRing2.containsKey(playerUUID)) {
                                    //player.sendMessage("Con cac ne ban 2");
                                    removePlayerRingsStats(playerUUID, slot);
                                    //player.sendMessage("Đã xoá previousPlayerStats thành công");
                                }
                            }
                        }
                        break;
                    case 11:
                        if (item != null && item.getType() != Material.AIR && itemManager.isSpecificType(item, "necklace")) {
                            ItemMeta meta = item.getItemMeta();
                            if (meta != null) {
                                PersistentDataContainer container = meta.getPersistentDataContainer();
                                NamespacedKey uuidKey = new NamespacedKey(Main.getPlugin(), "uuid_item");

                                // Lấy UUID của player
                                UUID playerUUID = player.getUniqueId();

                                // Kiểm tra xem UUID của player đã có trong previousPlayerRing chưa
                                if (container.has(uuidKey, PersistentDataType.STRING)) {
                                    // Nếu chưa có, tạo một hashmap mới cho player này
                                    // Lấy UUID của item từ metadata
                                    UUID itemUUID = UUID.fromString(container.get(uuidKey, PersistentDataType.STRING));
                                    if (playernecklace.containsKey(playerUUID) && playernecklace.get(playerUUID).equals(itemUUID)) {
                                        //player.sendMessage("UUID của ring đang cầm đã có lưu.");
                                        //player.sendMessage("UUID: " + itemUUID);
                                        return;
                                    } else {

                                        playernecklace.remove(playerUUID);
                                        if (previousPlayernecklace.containsKey(playerUUID)) {
                                            removePlayerRingsStats(playerUUID, slot);
                                            player.sendMessage("Đã xoá previousPlayerRingsStats thành công");

                                        }
                                        HashMap<String, Integer> itemStats = itemManager.getRingStats(item);
                                        // Lưu stats của item vào hashmap của player
                                        playernecklace.put(playerUUID, itemUUID);
                                        previousPlayernecklace.put(playerUUID, itemStats);
                                        //Bukkit.getLogger().info("Previous Player Ring: " + previousPlayerRing);

                                        // Lưu UUID của item vào playerRings
                                        playernecklace.put(playerUUID, itemUUID);

                                        // Gửi thông báo cho player
                                        player.sendMessage("Current Item Stats: " + itemStats);

                                        // Gọi hàm thực hiện việc đeo thời trang (nếu có)
                                        DeoThoiTrang(player, item, itemManager);
                                    }

                                }
                            }
                        }else{
                            // Nếu item không phải là vũ khí, xoá entry khỏi playerWeapon và gọi hàm removePlayerStats
                            //player.sendMessage("Con cac ne ban");
                            UUID playerUUID = player.getUniqueId();
                            if (playernecklace.containsKey(playerUUID)) {
                                //player.sendMessage("Con cac ne ban 1");
                                playernecklace.remove(playerUUID);
                                if (previousPlayernecklace.containsKey(playerUUID)) {
                                    //player.sendMessage("Con cac ne ban 2");
                                    removePlayerRingsStats(playerUUID, slot);
                                    //player.sendMessage("Đã xoá previousPlayerStats thành công");
                                }
                            }
                        }
                        break;
                    case 12:
                        if (item != null && item.getType() != Material.AIR && itemManager.isSpecificType(item, "bracelet")) {
                            ItemMeta meta = item.getItemMeta();
                            if (meta != null) {
                                PersistentDataContainer container = meta.getPersistentDataContainer();
                                NamespacedKey uuidKey = new NamespacedKey(Main.getPlugin(), "uuid_item");

                                // Lấy UUID của player
                                UUID playerUUID = player.getUniqueId();

                                // Kiểm tra xem UUID của player đã có trong previousPlayerRing chưa
                                if (container.has(uuidKey, PersistentDataType.STRING)) {
                                    // Nếu chưa có, tạo một hashmap mới cho player này
                                    // Lấy UUID của item từ metadata
                                    UUID itemUUID = UUID.fromString(container.get(uuidKey, PersistentDataType.STRING));
                                    if (playerbracelet.containsKey(playerUUID) && playerbracelet.get(playerUUID).equals(itemUUID)) {
                                        //player.sendMessage("UUID của ring đang cầm đã có lưu.");
                                        //player.sendMessage("UUID: " + itemUUID);
                                        return;
                                    } else {

                                        playerbracelet.remove(playerUUID);
                                        if (previousPlayerbracelet.containsKey(playerUUID)) {
                                            removePlayerRingsStats(playerUUID, slot);
                                            player.sendMessage("Đã xoá previousPlayerRingsStats thành công");

                                        }
                                        HashMap<String, Integer> itemStats = itemManager.getRingStats(item);
                                        // Lưu stats của item vào hashmap của player
                                        playerbracelet.put(playerUUID, itemUUID);
                                        previousPlayerbracelet.put(playerUUID, itemStats);
                                        //Bukkit.getLogger().info("Previous Player Ring: " + previousPlayerRing);

                                        // Lưu UUID của item vào playerRings
                                        playerbracelet.put(playerUUID, itemUUID);

                                        // Gửi thông báo cho player
                                        player.sendMessage("Current Item Stats: " + itemStats);

                                        // Gọi hàm thực hiện việc đeo thời trang (nếu có)
                                        DeoThoiTrang(player, item, itemManager);
                                    }

                                }
                            }
                        }else{
                            // Nếu item không phải là vũ khí, xoá entry khỏi playerWeapon và gọi hàm removePlayerStats
                            //player.sendMessage("Con cac ne ban");
                            UUID playerUUID = player.getUniqueId();
                            if (playerbracelet.containsKey(playerUUID)) {
                                //player.sendMessage("Con cac ne ban 1");
                                playerbracelet.remove(playerUUID);
                                if (previousPlayerbracelet.containsKey(playerUUID)) {
                                    //player.sendMessage("Con cac ne ban 2");
                                    removePlayerRingsStats(playerUUID, slot);
                                    //player.sendMessage("Đã xoá previousPlayerStats thành công");
                                }
                            }
                        }
                        break;
                    default:
                        player.sendMessage("?????? Error 404 vui long bao admin");
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0, 20); // Chạy mỗi giây (20 ticks)
    }

    public static void removePlayerRingsStats(UUID playerUUID, Integer slot) {
        switch (slot){
            case 9:
                if (previousPlayerRing.containsKey(playerUUID)) {
                    HashMap<String, Integer> previousItemStats = previousPlayerRing.get(playerUUID);
                    Player player = Bukkit.getPlayer(playerUUID);

                    // Kiểm tra null cho player
                    if (player != null) {
                        // In ra thông báo để kiểm tra xem phương thức đã được gọi hay không
                        player.sendMessage("Đã tìm thấy player và sẵn sàng trừ stats!");
                        // Kiểm tra null cho previousItemStats
                        if (previousItemStats != null) {
                            // Trừ stats nếu previousItemStats không null
                            TruStats(player, previousItemStats);
                            // Xóa previousItemStats khỏi hashmap nếu đã trừ stats thành công
                            previousPlayerRing.remove(playerUUID);
                            // In ra thông báo để kiểm tra xem previousItemStats đã được xóa hay không
                            player.sendMessage("Đã xóa previousItemStats thành công!");
                        } else {
                            // In ra thông báo nếu previousItemStats là null
                            player.sendMessage("previousItemStats là null, không thể trừ stats!");
                        }
                    } else {
                        // In ra thông báo nếu player là null
                        Bukkit.getLogger().info("Không thể tìm thấy player với UUID: " + playerUUID);
                    }
                } else {
                    // In ra thông báo nếu playerUUID không tồn tại trong previousPlayerRing
                    Bukkit.getLogger().info("Không tìm thấy playerUUID trong previousPlayerRing: " + playerUUID);
                }
                break;
            case 10:
                if (previousPlayerRing2.containsKey(playerUUID)) {
                    HashMap<String, Integer> previousItemStats = previousPlayerRing2.get(playerUUID);
                    Player player = Bukkit.getPlayer(playerUUID);

                    // Kiểm tra null cho player
                    if (player != null) {
                        // In ra thông báo để kiểm tra xem phương thức đã được gọi hay không
                        player.sendMessage("Đã tìm thấy player và sẵn sàng trừ stats!");
                        // Kiểm tra null cho previousItemStats
                        if (previousItemStats != null) {
                            // Trừ stats nếu previousItemStats không null
                            TruStats(player, previousItemStats);
                            // Xóa previousItemStats khỏi hashmap nếu đã trừ stats thành công
                            previousPlayerRing2.remove(playerUUID);
                            // In ra thông báo để kiểm tra xem previousItemStats đã được xóa hay không
                            player.sendMessage("Đã xóa previousItemStats thành công!");
                        } else {
                            // In ra thông báo nếu previousItemStats là null
                            player.sendMessage("previousItemStats là null, không thể trừ stats!");
                        }
                    } else {
                        // In ra thông báo nếu player là null
                        Bukkit.getLogger().info("Không thể tìm thấy player với UUID: " + playerUUID);
                    }
                } else {
                    // In ra thông báo nếu playerUUID không tồn tại trong previousPlayerRing
                    Bukkit.getLogger().info("Không tìm thấy playerUUID trong previousPlayerRing: " + playerUUID);
                }
                break;
            case 11:
                if (previousPlayernecklace.containsKey(playerUUID)) {
                    HashMap<String, Integer> previousItemStats = previousPlayernecklace.get(playerUUID);
                    Player player = Bukkit.getPlayer(playerUUID);

                    // Kiểm tra null cho player
                    if (player != null) {
                        // In ra thông báo để kiểm tra xem phương thức đã được gọi hay không
                        player.sendMessage("Đã tìm thấy player và sẵn sàng trừ stats!");
                        // Kiểm tra null cho previousItemStats
                        if (previousItemStats != null) {
                            // Trừ stats nếu previousItemStats không null
                            TruStats(player, previousItemStats);
                            // Xóa previousItemStats khỏi hashmap nếu đã trừ stats thành công
                            previousPlayernecklace.remove(playerUUID);
                            // In ra thông báo để kiểm tra xem previousItemStats đã được xóa hay không
                            player.sendMessage("Đã xóa previousItemStats thành công!");
                        } else {
                            // In ra thông báo nếu previousItemStats là null
                            player.sendMessage("previousItemStats là null, không thể trừ stats!");
                        }
                    } else {
                        // In ra thông báo nếu player là null
                        Bukkit.getLogger().info("Không thể tìm thấy player với UUID: " + playerUUID);
                    }
                } else {
                    // In ra thông báo nếu playerUUID không tồn tại trong previousPlayerRing
                    Bukkit.getLogger().info("Không tìm thấy playerUUID trong previousPlayerRing: " + playerUUID);
                }
                break;
            case 12:
                if (previousPlayerbracelet.containsKey(playerUUID)) {
                    HashMap<String, Integer> previousItemStats = previousPlayerbracelet.get(playerUUID);
                    Player player = Bukkit.getPlayer(playerUUID);

                    // Kiểm tra null cho player
                    if (player != null) {
                        // In ra thông báo để kiểm tra xem phương thức đã được gọi hay không
                        player.sendMessage("Đã tìm thấy player và sẵn sàng trừ stats!");
                        // Kiểm tra null cho previousItemStats
                        if (previousItemStats != null) {
                            // Trừ stats nếu previousItemStats không null
                            TruStats(player, previousItemStats);
                            // Xóa previousItemStats khỏi hashmap nếu đã trừ stats thành công
                            previousPlayerbracelet.remove(playerUUID);
                            // In ra thông báo để kiểm tra xem previousItemStats đã được xóa hay không
                            player.sendMessage("Đã xóa previousItemStats thành công!");
                        } else {
                            // In ra thông báo nếu previousItemStats là null
                            player.sendMessage("previousItemStats là null, không thể trừ stats!");
                        }
                    } else {
                        // In ra thông báo nếu player là null
                        Bukkit.getLogger().info("Không thể tìm thấy player với UUID: " + playerUUID);
                    }
                } else {
                    // In ra thông báo nếu playerUUID không tồn tại trong previousPlayerRing
                    Bukkit.getLogger().info("Không tìm thấy playerUUID trong previousPlayerRing: " + playerUUID);
                }
                break;
            default:
                Bukkit.getLogger().info("Không tìm thấy gì để xoá cho player, vui long check lại code");
        }

    }

    //rune
    @EventHandler
    public void ClickGuiRune(InventoryClickEvent e) {
        // Kiểm tra nếu event là từ Player
        if (!(e.getWhoClicked() instanceof Player)) {
            return;
        }

        Player player = (Player) e.getWhoClicked();
        Inventory inventoryClick = e.getClickedInventory();
        String title = e.getView().getOriginalTitle();

        // Kiểm tra tiêu đề để chắc chắn là GUI Khảm Rune
        if (inventoryClick != null && title.contains("Khảm Rune")) {
            e.setCancelled(true);
            int slot = e.getRawSlot();
            player.sendMessage("slot: " + slot);

            // Lấy item từ slot
            ItemStack clickedItem = e.getCurrentItem();
            ItemStack itemInSlot19 = e.getView().getItem(19);
            ItemStack itemRune = e.getView().getItem(21);
            ItemStack itemInSlot25 = e.getView().getItem(25);

            if (slot == 0) {
                player.closeInventory();
                return;
            }

            if (slot == 23) {
                if (itemInSlot19 == null || itemRune == null) {
                    player.sendMessage(Main.getPlugin().getMessage("message.items.admin.item_rune_notem", null));
                    return;
                }

                player.sendMessage("Tiep tuc kham ne");
                ItemStack newItem = transferRuneMetadata(itemRune, itemInSlot19);
                player.getOpenInventory().setItem(25, newItem);
                player.getOpenInventory().setItem(19, null); // Xóa item cũ ở slot 19
                player.getOpenInventory().setItem(21, null);
                return;
            }

            if (slot == 19) {
                // Di chuyển item từ slot 19 vào inventory của người chơi
                if (itemInSlot19 != null) {
                    itemManager.moveItemToPlayerInventory(player, itemInSlot19);
                    player.getOpenInventory().setItem(19, null); // Xóa item ở slot 19
                    e.setCurrentItem(null); // Xóa item đã nhấp
                    return;
                }
            }

            if (slot == 21) {
                // Di chuyển item từ slot 21 vào inventory của người chơi
                if (itemRune != null) {
                    itemManager.moveItemToPlayerInventory(player, itemRune);
                    player.getOpenInventory().setItem(21, null); // Xóa item ở slot 21
                    e.setCurrentItem(null); // Xóa item đã nhấp
                    return;
                }
            }

            if (slot == 25) {
                // Di chuyển item từ slot 25 vào inventory của người chơi
                if (itemInSlot25 != null) {
                    itemManager.moveItemToPlayerInventory(player, itemInSlot25);
                    player.getOpenInventory().setItem(25, null); // Xóa item ở slot 25
                    e.setCurrentItem(null); // Xóa item đã nhấp
                    return;
                }
            }

            if (itemInSlot19 == null) {
                if (clickedItem != null && (itemManager.isWeapon(clickedItem) || itemManager.isArmor(clickedItem))) {
                    if (itemManager.hasNoneSlot(clickedItem)) {
                        player.getOpenInventory().setItem(19, clickedItem);
                        e.setCurrentItem(null);
                        return;
                    } else {
                        player.sendMessage("Item đã đầy đủ slot rune.");
                        return;
                    }
                }
            }

            if (itemRune == null) {
                if (clickedItem != null && itemManager.hasRuneMetadata(clickedItem)) {
                    player.getOpenInventory().setItem(21, clickedItem);
                    e.setCurrentItem(null);
                    return;
                }
            }

            if (clickedItem != null) {
                // Nếu item rune không tồn tại, di chuyển item từ slot 25 về inventory của người chơi
                if (itemRune != null) {
                    itemManager.moveItemToPlayerInventory(player, itemRune);
                    e.setCurrentItem(null);
                    return;
                }

                // Di chuyển item ở slot 25 về inventory của người chơi
                if (itemInSlot25 != null) {
                    itemManager.moveItemToPlayerInventory(player, itemInSlot25);
                    e.setCurrentItem(null);
                    return;
                }

                // Di chuyển item ở slot 19 về inventory của người chơi và đặt item mới vào slot 19
                if (itemInSlot19 != null && slot != 25) {
                    if (clickedItem != null && (itemManager.isWeapon(clickedItem) || itemManager.isArmor(clickedItem))) {
                        itemManager.moveItemToPlayerInventory(player, itemInSlot19);
                        player.getOpenInventory().setItem(19, clickedItem);
                        e.setCurrentItem(null);
                        return;
                    }
                }
            }
        }
    }

    @EventHandler
    public void dongGuiRune(InventoryCloseEvent e) {
        // Lấy đối tượng inventory từ sự kiện
        Player player = (Player) e.getPlayer();
        Inventory inventory = e.getInventory();
        String title = e.getView().getOriginalTitle();

        // Kiểm tra tiêu đề của GUI
        if (title.contains("Khảm Rune")) {
            // Lấy các item từ các slot 19 và 25
            ItemStack itemAtSlot19 = inventory.getItem(19);
            ItemStack itemAtSlot21 = inventory.getItem(21);
            ItemStack itemAtSlot25 = inventory.getItem(25);

            // Kiểm tra nếu slot có item
            if (itemAtSlot19 != null && !itemAtSlot19.getType().equals(Material.AIR)) {
                // Di chuyển item từ slot 19 đến kho đồ của người chơi
                itemManager.moveItemToPlayerInventory(player, itemAtSlot19);
                inventory.setItem(19, null); // Xóa item khỏi slot 19
            }

            if (itemAtSlot21 != null && !itemAtSlot21.getType().equals(Material.AIR)){
                itemManager.moveItemToPlayerInventory(player, itemAtSlot21);
                inventory.setItem(21, null); // Xóa item khỏi slot 19
            }

            if (itemAtSlot25 != null && !itemAtSlot25.getType().equals(Material.AIR)) {
                // Di chuyển item từ slot 25 đến kho đồ của người chơi
                itemManager.moveItemToPlayerInventory(player, itemAtSlot25);
                inventory.setItem(25, null); // Xóa item khỏi slot 25
            }
        }
    }

    public ItemStack transferRuneMetadata(ItemStack itemRune, ItemStack itemInSlot19) {
        // Lấy PDC từ itemRune
        PersistentDataContainer container = itemInSlot19.getItemMeta().getPersistentDataContainer();
        // Lấy số lượng slot rune từ PDC
        Integer numberOfSlots = container.get(new NamespacedKey(Main.getPlugin(), "runeslot"), PersistentDataType.INTEGER);
        Bukkit.getLogger().info("So slot la: " + numberOfSlots);
        // Kiểm tra xem số lượng slot có hợp lệ không
        if (numberOfSlots == null || numberOfSlots <= 0) {
            return itemInSlot19; // Nếu không có slot nào, trả về itemInSlot19 không thay đổi
        }

        // Lấy PersistentDataContainer của itemRune
        ItemMeta metaRune = itemRune.getItemMeta();
        if (metaRune == null) {
            return itemInSlot19; // Không có ItemMeta, trả về itemInSlot19 không thay đổi
        }
        var containerRune = metaRune.getPersistentDataContainer();

        // Lấy giá trị từ metadata của itemRune
        String runeType = null;
        for (NamespacedKey key : containerRune.getKeys()) {
            if (key.getKey().startsWith("rune_")) {
                runeType = containerRune.get(key, PersistentDataType.STRING);
                break;
            }
        }
        if (runeType == null) {
            return itemInSlot19; // Không tìm thấy metadata rune nào trong itemRune, trả về itemInSlot19 không thay đổi
        }
        //Bukkit.getLogger().info("5");
        ItemMeta metaSlot19 = itemInSlot19.getItemMeta();
        if (metaSlot19 == null) {
            return itemInSlot19; // Không có ItemMeta, trả về itemInSlot19 không thay đổi
        }
        var containerSlot19 = metaSlot19.getPersistentDataContainer();

        // Định nghĩa các key metadata cho các slot rune
        NamespacedKey[] keys = new NamespacedKey[numberOfSlots];
        for (int i = 0; i < numberOfSlots; i++) {
            keys[i] = new NamespacedKey(Main.getPlugin(), "slot_rune_" + (i + 1));
        }
        // Tìm slot trống đầu tiên từ 1 đến numberOfSlots và thêm metadata rune vào slot đó
        for (NamespacedKey key : keys) {
            if (!containerSlot19.has(key, PersistentDataType.STRING) || "NONE".equals(containerSlot19.get(key, PersistentDataType.STRING))) {
                // Thêm metadata rune vào slot trống
                containerSlot19.set(key, PersistentDataType.STRING, runeType); // Lưu giá trị metadata nguyên bản
                break; // Đã thêm metadata vào slot trống đầu tiên, không cần kiểm tra tiếp
            }
        }
        // Cập nhật itemInSlot19 với metadata mới
        itemInSlot19.setItemMeta(metaSlot19); // Cập nhật ItemMeta cho ItemStack
        updateLore(itemInSlot19, runeType); // Cập nhật lore nếu cần
        return itemInSlot19; // Trả về itemInSlot19 với metadata đã được cập nhật
    }

    public void updateLore(ItemStack item, String runeType) {
        // Lấy ItemMeta từ ItemStack
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return;
        }

        List<String> lore = meta.getLore();
        if (lore == null) {
            lore = new ArrayList<>();
        }

        boolean updated = false;

        for (int i = 0; i < lore.size(); i++) {
            String line = lore.get(i);

            // Kiểm tra xem dòng có chứa "Ô trống" không
            if (line.contains("Ô trống")) {
                Bukkit.getLogger().info("Thay thế dòng: " + line);

                // Thay thế "Ô trống" bằng runeType
                String newLore = itemManager.convertStatString(runeType);
                String updatedLore = line.replace("Ô trống", newLore);
                Bukkit.getLogger().info("new lore la: " + newLore);

                // Cập nhật lại lore
                lore.set(i, ChatColor.translateAlternateColorCodes('&', updatedLore));
                updated = true;
                break; // ❗ Dừng ngay sau khi thay thế dòng đầu tiên
            }
        }

        // Cập nhật lore nếu có thay đổi
        if (updated) {
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
    }

    //seller gui
    @EventHandler
    public void onSeller(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) {
            return;
        }

        Player player = (Player) e.getWhoClicked();
        Inventory clickedInventory = e.getInventory();
        InventoryView view = e.getView();
        String title = view.getOriginalTitle();

        if (clickedInventory != null && title.contains("Seller")) {
            int clickedSlot = e.getSlot();
            e.setCancelled(true);
            ItemStack clickedItem = e.getCurrentItem();
            int[] SLOT_ORDER = {10,11,12,13,14,15,16,19,20,21,22,23,24,25,28,29,30,31,32,33,34,37,38,39,40,41,42,43};

            if (clickedItem != null && clickedItem.getType() != Material.AIR) {
                if (itemManager.isWeapon(clickedItem) || itemManager.isArmor(clickedItem) || itemManager.isTrangSuc(clickedItem)) {

                    // Nếu nhấn vào slot trong SLOT_ORDER và slot đó đã có item -> Trả lại item cũ trước
                    if (Arrays.stream(SLOT_ORDER).anyMatch(slot -> slot == clickedSlot)) {
                        ItemStack currentItemInSlot = clickedInventory.getItem(clickedSlot);
                        if (currentItemInSlot != null && currentItemInSlot.getType() != Material.AIR) {
                            itemManager.moveItemToPlayerInventory(player, currentItemInSlot);
                            e.setCurrentItem(null);

                            // Cập nhật tiêu đề GUI
                            updateGUITitle(player, clickedInventory, SLOT_ORDER, Main.getPlugin());
                            return;
                        }
                    }

                    // Tìm slot trống để đặt item
                    for (int slot : SLOT_ORDER) {
                        if (clickedInventory.getItem(slot) == null || clickedInventory.getItem(slot).getType() == Material.AIR) {
                            clickedInventory.setItem(slot, clickedItem);
                            e.setCurrentItem(null);
                            player.getInventory().removeItem(clickedItem);

                            // Cập nhật tiêu đề GUI
                            updateGUITitle(player, clickedInventory, SLOT_ORDER, Main.getPlugin());
                            return;
                        }
                    }

                    player.sendMessage("Không có slot trống để đặt item.");
                } else {
                    player.sendMessage("Item is not a valid weapon/armor/jewelry");
                }
            }

            if (clickedSlot == 49) {
                player.closeInventory();
            }
        }
    }

    private double calculateTotalValue(Inventory inventory, int[] SLOT_ORDER, JavaPlugin plugin) {
        double totalValue = 0;
        for (int slot : SLOT_ORDER) {
            ItemStack item = inventory.getItem(slot);
            if (item != null && item.getType() != Material.AIR) {
                totalValue += itemManager.calculateItemValue(item, plugin);
            }
        }
        return totalValue; // Không ép kiểu int nữa
    }

    private void updateGUITitle(Player player, Inventory inventory, int[] SLOT_ORDER, JavaPlugin plugin) {
        double totalValue = calculateTotalValue(inventory, SLOT_ORDER, plugin);
        String newTitle = String.format("Seller - Tổng giá: %.2f Coins", totalValue); // Giữ 2 số thập phân

        Inventory newInventory = Bukkit.createInventory(player, inventory.getSize(), newTitle);
        newInventory.setContents(inventory.getContents());

        player.openInventory(newInventory);
    }

    @EventHandler
    public void closeGuiSeller(InventoryCloseEvent e){
        Player player = (Player) e.getPlayer();
        Inventory inventory = e.getInventory();
        String title = e.getView().getOriginalTitle();
        int[] SLOT_ORDER = {10,11,12,13,14,15,16,19,20,21,22,23,24,25,28,29,30,31,32,33,34,37,38,39,40,41,42,43};

        // Kiểm tra tiêu đề của GUI
        if (title.contains("Seller")) {
            BigDecimal totalValue = BigDecimal.ZERO;

            // Duyệt qua các slot đã chỉ định
            for (int slot : SLOT_ORDER) {
                ItemStack item = inventory.getItem(slot);

                if (item != null && !item.getType().isAir()) {
                    // Tính giá của item và cộng vào tổng giá
                    double itemValue = itemManager.calculateItemValue(item, Main.getPlugin());
                    totalValue = totalValue.add(BigDecimal.valueOf(itemValue));
                }
            }

            // Làm tròn giá tổng
            BigDecimal roundedTotalValue = totalValue.setScale(2, RoundingMode.HALF_UP);
            Main.getEconomy().depositPlayer(player, roundedTotalValue.doubleValue());
            // Gửi thông báo cho người chơi
            player.sendMessage("Tổng giá của tất cả các item trong GUI là: " + roundedTotalValue.doubleValue() + " vàng");
        }
    }

    @EventHandler
    public void onKeoThaRepair(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player) {
            Player player = (Player) event.getWhoClicked();
            ItemStack cursorItem = event.getCursor(); // Item đang kéo
            ItemStack clickedItem = event.getCurrentItem(); // Item đang được kéo thả vào
            // Kiểm tra nếu item đang kéo có metadata là "repair"
            if (cursorItem != null && cursorItem.getType() != Material.AIR &&
                    cursorItem.hasItemMeta() && cursorItem.getItemMeta().getPersistentDataContainer().has(new NamespacedKey(Main.getPlugin(), "type-item"), PersistentDataType.STRING) &&
                    cursorItem.getItemMeta().getPersistentDataContainer().get(new NamespacedKey(Main.getPlugin(), "type-item"), PersistentDataType.STRING).equals("repair")) {
                // Kiểm tra nếu item đang được kéo thả vào là loại giáp hoặc vũ khí
                if (clickedItem != null && clickedItem.getType() != Material.AIR &&
                        (itemManager.isArmor(clickedItem) || itemManager.isWeapon(clickedItem))) {
                    // Lấy độ bền tối đa và độ bền hiện tại từ metadata
                    PersistentDataContainer data = clickedItem.getItemMeta().getPersistentDataContainer();
                    if (data.has(new NamespacedKey(Main.getPlugin(), "max_durability"), PersistentDataType.INTEGER) &&
                            data.has(new NamespacedKey(Main.getPlugin(), "durability"), PersistentDataType.INTEGER)) {
                        int maxDurability = data.get(new NamespacedKey(Main.getPlugin(), "max_durability"), PersistentDataType.INTEGER);
                        int currentDurability = data.get(new NamespacedKey(Main.getPlugin(), "durability"), PersistentDataType.INTEGER);

                        // Kiểm tra nếu item đã đạt độ bền tối đa
                        if (currentDurability >= maxDurability) {
                            //player.sendMessage("current: " + currentDurability + ", max : " + maxDurability);
                            player.sendMessage("Vật phẩm không cần sữa chữa!");
                            return;
                        }
                    }

                    // Sửa chữa item được kéo thả vào
                    itemManager.repairItem(clickedItem);

                    // Kiểm tra và xử lý trường hợp giảm số lượng của cursorItem
                    if (cursorItem.getAmount() > 1) {
                        cursorItem.setAmount(cursorItem.getAmount() - 1);
                        player.getInventory().setItem(event.getHotbarButton(), cursorItem);
                    } else {
                        player.setItemOnCursor(null);
                    }

                    // Gửi thông báo sửa chữa thành công
                    player.sendMessage(Main.getPlugin().getMessage("message.items.admin.item_repair_success", null));
                }
            }
        }
    }

    //huy su kien tools cua item weap
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();

        // Kiểm tra nếu item rỗng hoặc là AIR
        if (item == null || item.getType() == Material.AIR) {
            return; // Không làm gì nếu người chơi không cầm item hợp lệ
        }

        // Kiểm tra nếu item là vũ khí
        if (ItemManager.isWeaponItem(item)) {
            // Nếu item là vũ khí, hủy hành động đào block
            event.setCancelled(true);
            //Bukkit.getLogger().info(player.getName() + " tried to break a block with a weapon. Event cancelled.");
        }
    }

    @EventHandler
    public void onScollResetSkillPoints(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (item != null && item.getType() == Material.PAPER) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                NamespacedKey key = new NamespacedKey(Main.getPlugin(), "type-item");
                if (meta.getPersistentDataContainer().has(key, PersistentDataType.STRING)) {
                    String type = meta.getPersistentDataContainer().get(key, PersistentDataType.STRING);

                    switch (type.toLowerCase()) {
                        case "resetskill" -> {
                            PlayerDataManager.resetPlayerSkills(player.getName());
                            MagicEffect.startMagicEffect(player);
                            removeUsedItem(item, player);
                        }
                        case "resetpoints" -> {
                            PlayerDataManager.resetPlayerPoints(player.getName());
                            MagicEffect.startMagicEffect(player);
                            removeUsedItem(item, player);
                        }
                        // 🚫 Các loại khác thì bỏ qua
                        default -> {
                            // Có thể log hoặc làm gì đó ở đây nếu muốn debug
                        }
                    }
                }
            }
        }
    }

    private void removeUsedItem(ItemStack item, Player player) {
        item.setAmount(item.getAmount() - 1);
        if (item.getAmount() == 0) {
            player.getInventory().setItem(player.getInventory().getHeldItemSlot(), null);
        }
    }


    @EventHandler
    public void onPlayerHoeInteract(PlayerInteractEvent event) {
        if (event.getItem() != null && ItemManager.isWeaponItem(event.getItem())) {
            if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
                // Kiểm tra nếu block mà người chơi đang tương tác là đất
                Block block = event.getClickedBlock();
                if (block != null && (block.getType() == Material.DIRT || block.getType() == Material.GRASS_BLOCK)) {
                    event.setCancelled(true); // Hủy sự kiện nếu người chơi sử dụng hoe trên đất
                    Bukkit.getLogger().info("Player tried to hoe the ground with a weapon tool.");
                }
            }
        }
    }

    @EventHandler
    public void onUseSkillBook(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (!ItemManager.isBookItem(item)) return;

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        PersistentDataContainer container = meta.getPersistentDataContainer();
        NamespacedKey skillKey = new NamespacedKey(Main.getPlugin(), "skill_name");

        if (!container.has(skillKey, PersistentDataType.STRING)) {
            player.sendMessage(ChatColor.RED + "Sách kỹ năng bị lỗi (thiếu tên kỹ năng).");
            return;
        }

        String skillName = container.get(skillKey, PersistentDataType.STRING);
        CharacterData playerData = PlayerDataManager.getCharacterData(player);

        if (playerData.getSKILLS().containsKey(skillName)) {
            player.sendMessage(ChatColor.YELLOW + "Bạn đã học kỹ năng " + skillName + " rồi.");
            return;
        }

        // ✅ Chưa có → học skill mới
        playerData.getSKILLS().put(skillName, 0); // level 0
        player.sendMessage(ChatColor.GREEN + "Bạn đã học kỹ năng mới: " + ChatColor.AQUA + skillName);
        player.getWorld().spawnParticle(Particle.ENCHANTMENT_TABLE, player.getLocation().add(0, 1, 0), 30, 0.5, 0.5, 0.5, 0.05);
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.2f);

        // Xoá sách
        item.setAmount(item.getAmount() - 1);
        if (item.getAmount() <= 0) {
            player.getInventory().setItem(player.getInventory().getHeldItemSlot(), null);
        }
    }

}