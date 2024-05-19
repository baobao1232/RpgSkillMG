package king.rpgtest.PartySystem;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.entity.Player;

public class PartyData {

    private static PlayerData getPlayerData(Player player) {
        return PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
    }

    public static int getLevel(Player player) {
        PlayerData playerData = getPlayerData(player);
        return playerData.getLEVEL();
    }

    public static int getCurrentHealth(Player player) {
        PlayerData playerData = getPlayerData(player);
        return playerData.getCURRENTHP();
    }

    public static int getMaxHealth(Player player) {
        PlayerData playerData = getPlayerData(player);
        return playerData.getMAXHP();
    }

    public static int getCurrentMana(Player player) {
        PlayerData playerData = getPlayerData(player);
        return playerData.getCURRENTMP();
    }

    public static int getMaxMana(Player player) {
        PlayerData playerData = getPlayerData(player);
        return playerData.getMAXMP();
    }

}
