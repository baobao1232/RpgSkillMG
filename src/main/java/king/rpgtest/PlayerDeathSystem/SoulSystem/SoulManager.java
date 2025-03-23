package king.rpgtest.PlayerDeathSystem.SoulSystem;

import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.entity.Player;

import java.util.Random;

public class SoulManager {
    private static final Random random = new Random();

    public static int deductRandomSoulPoints(int currentSoul) {
        int deduction = random.nextInt(13) + 3; // Random từ 3 đến 15
        int newSoul = Math.max(currentSoul - deduction, 0); // Không cho xuống dưới 0
        return newSoul;
    }

    public static int currentSoul(Player player){
        CharacterData characterData = PlayerDataManager.getCharacterData(player);
        int currentSoul = characterData.getSOUL();

        return currentSoul;
    }

    public static void setSoul(Player player, int amount) {
        if (amount < 0) amount = 0; // Đảm bảo không âm
        CharacterData characterData = PlayerDataManager.getCharacterData(player);
        characterData.setSOUL(amount);
    }
}
