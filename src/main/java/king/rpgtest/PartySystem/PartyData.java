package king.rpgtest.PartySystem;

import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.entity.Player;

public class PartyData {

    private static CharacterData getPlayerData(Player player) {
        return PlayerDataManager.getCharacterData(player);
    }

    public static int getLevel(Player player) {
        CharacterData playerData = getPlayerData(player);
        return playerData.getLEVEL();
    }

    public static int getMaxHealth(Player player) {
        CharacterData playerData = getPlayerData(player);
        return playerData.getMAXHP();
    }

    public static int getCurrentMana(Player player) {
        CharacterData playerData = getPlayerData(player);
        return playerData.getCURRENTMP();
    }

    public static int getMaxMana(Player player) {
        CharacterData playerData = getPlayerData(player);
        return playerData.getMAXMP();
    }

}
