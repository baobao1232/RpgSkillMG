package king.rpgtest.ItemSystem;

import com.codingforcookies.armorequip.ArmorEquipEvent;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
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

    public ItemListener(ItemManager itemManager){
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

    public static void clearDataOnPluginReload() {
        // Xóa stats của tất cả người chơi
        for (Player player : Bukkit.getOnlinePlayers()) {
            removePlayerStats(player.getUniqueId());
            player.sendMessage("Bạn dã được xoá");
        }

        playerWeapon.clear();
    }

    public static void clearhash(){
        playerWeapon.clear();
        previousPlayerStats.clear();
    }

    @EventHandler
    public void onArmorEquip(ArmorEquipEvent event) {
        Player player = event.getPlayer();
        ItemStack newArmorPiece = event.getNewArmorPiece();
        ItemStack oldArmorPiece = event.getOldArmorPiece();

        if (newArmorPiece != null && newArmorPiece.getType() != Material.AIR) {
            if (!checkAndEquipArmor(player, newArmorPiece)) {
                event.setCancelled(true); // Cancel sự kiện nếu không đủ level để mặc giáp mới
                return;
            }
        }

        if(oldArmorPiece != null && oldArmorPiece.getType() != Material.AIR){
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

        // Nếu đủ level, thực hiện việc mặc giáp bình thường
        MacGiap(player, armor);
        return true; // Trả về true nếu mặc giáp thành công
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


}