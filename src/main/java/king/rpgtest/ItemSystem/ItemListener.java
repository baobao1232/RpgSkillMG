package king.rpgtest.ItemSystem;

import com.codingforcookies.armorequip.ArmorEquipEvent;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.UUID;

public class ItemListener implements Listener {
    private final ItemManager itemManager;
    private static final HashMap<UUID, UUID> playerWeapon = new HashMap<>();
    private static final HashMap<UUID, HashMap<String, Integer>> previousPlayerStats = new HashMap<>();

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
            if (itemManager.isBinhThuoc(item)) {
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
                    player.playSound(player.getLocation(), Sound.ENTITY_GENERIC_DRINK, 1.0f, 1.0f); // Thêm âm thanh khi uống bình thuốc
                    player.getInventory().setItem(player.getInventory().getHeldItemSlot(), null);
                } else {
                    player.sendMessage("Ủa đang đầy bình máu mà ?");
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
        }

        // Kiểm tra giáp cũ được tháo ra
        if (oldArmorPiece != null && oldArmorPiece.getType() != Material.AIR) {
            ThaoGiap(player, oldArmorPiece);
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
        player.sendMessage("Dit me may");
        ItemMeta meta = armorPiece.getItemMeta();
        PersistentDataContainer container = meta.getPersistentDataContainer();

        // Kiểm tra xem giáp có yêu cầu stats không
        if (container.has(new NamespacedKey(Main.getPlugin(), "required_str"), PersistentDataType.INTEGER)) {

            // Lấy stats yêu cầu từ item
            int requiredSTR = container.get(new NamespacedKey(Main.getPlugin(), "required_str"), PersistentDataType.INTEGER);
            /*int requiredDEF = container.get(new NamespacedKey(Main.getPlugin(), "required_def"), PersistentDataType.INTEGER);
            int requiredDEX = container.get(new NamespacedKey(Main.getPlugin(), "required_dex"), PersistentDataType.INTEGER);
            int requiredAP = container.get(new NamespacedKey(Main.getPlugin(), "required_ap"), PersistentDataType.INTEGER);
            int requiredMP = container.get(new NamespacedKey(Main.getPlugin(), "required_mp"), PersistentDataType.INTEGER);*/

            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());

            // Lấy stats của người chơi
            int playerSTR = playerData.getStats().getSTR();
            /*int playerDEF = playerData.getStats().getDEF();
            int playerDEX = playerData.getStats().getDEX();
            int playerAP = playerData.getStats().getAP();
            int playerMP = playerData.getStats().getMP();*/

            // So sánh với stats yêu cầu
            if(playerSTR < requiredSTR){
                player.sendMessage(ChatColor.RED + "Bạn không đủ stats để đeo mặc " + meta.getDisplayName());
                return false; // Trả về false nếu stats không đủ
            }
            /*if ((playerSTR >= requiredSTR) && (playerDEF >= requiredDEF) && (playerDEX >= requiredDEX) && (playerAP >= requiredAP) && (playerMP >= requiredMP)) {
                player.sendMessage(ChatColor.RED + "Bạn không đủ stats để đeo mặc " + meta.getDisplayName());
                return false; // Trả về false nếu stats không đủ
            }*/

        }

        // Nếu không có yêu cầu stats, hoặc nếu người chơi đủ stats yêu cầu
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
    //mythicmobs event
    /*@EventHandler
    public void onMythicMobDeath(MythicMobDeathEvent event) {
        // Lấy danh sách các mục rơi ra của mob với tỉ lệ và số lượng
        List<ItemStack> drops = event.getDrops();

        // In danh sách các mục rơi ra vào cửa sổ console
        System.out.println("Danh sách các mục rơi ra của mob " + event.getMob().getType().getInternalName() + ":");
        for (ItemStack drop : drops) {
           System.out.println("- " + drop.getType().toString() + " - Số lượng: " + drop.getAmount());
        }
    }*/

}