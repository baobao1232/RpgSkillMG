package king.rpgtest.ItemSystem;

import com.codingforcookies.armorequip.ArmorEquipEvent;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerData.Stats;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ItemListener implements Listener {
    private final ItemManager itemManager;

    public ItemListener(ItemManager itemManager){
        this.itemManager = itemManager;

    }

    @EventHandler
    public void onArmorEquip(ArmorEquipEvent event) {
        Player player = event.getPlayer();
        ItemStack newArmorPiece = event.getNewArmorPiece();
        ItemStack oldArmorPiece = event.getOldArmorPiece();

        if (newArmorPiece != null && newArmorPiece.getType() != Material.AIR) {
            MacGiap(player, newArmorPiece);
        }

        if(oldArmorPiece != null && oldArmorPiece.getType() != Material.AIR){
            ThaoGiap(player, oldArmorPiece);
        }

    }

    private void ThaoGiap(Player player, ItemStack armor) {
        UUID playerUUID = player.getUniqueId();

        int str = itemManager.getStatFromItem(armor, "STR");
        int hp = itemManager.getStatFromItem(armor, "HP");
        int def = itemManager.getStatFromItem(armor, "DEF");
        int dex = itemManager.getStatFromItem(armor, "DEX");
        int mp = itemManager.getStatFromItem(armor, "MP");
        int spd = itemManager.getStatFromItem(armor, "SPD");

        PlayerDataManager.modifyStat(playerUUID, "STR", str, false);
        PlayerDataManager.modifyStat(playerUUID, "HP", hp, false);
        //player.sendMessage("HP con lai la: " + hp);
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

        // Cập nhật các stats từ item giáp vào stats của người chơi
        PlayerDataManager.modifyStat(playerUUID, "STR", str, true);

        PlayerDataManager.modifyStat(playerUUID, "HP", hp, true);
        /*PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        Stats stats = playerData.getStats();
        int tongHP = stats.getHP() + hp;
        stats.setHP(tongHP);
        player.sendMessage("Tong HP cua ban la: " + tongHP );*/

        PlayerDataManager.modifyStat(playerUUID, "DEF", def, true);
        PlayerDataManager.modifyStat(playerUUID, "DEX", dex, true);
        PlayerDataManager.modifyStat(playerUUID, "MP", mp, true);
        PlayerDataManager.modifyStat(playerUUID, "SPD", spd, true);
    }




}