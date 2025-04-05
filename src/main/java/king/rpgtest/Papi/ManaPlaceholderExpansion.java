package king.rpgtest.Papi;

import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.text.DecimalFormat;

public class ManaPlaceholderExpansion extends PlaceholderExpansion {
    @Override
    public @NotNull String getIdentifier() {
        return "rpgtest";  // Tiền tố placeholder: %rpgmana_current% hoặc %rpgmana_max%
    }

    @Override
    public @NotNull String getAuthor() {
        return "KingCIC";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0";
    }

    @Override
    public boolean persist() {
        return true; // Cho phép hoạt động mà không cần đăng ký trong config của PlaceholderAPI
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String identifier) {
        if (player == null || !player.isOnline()) return null;

        Player onlinePlayer = player.getPlayer();
        if (onlinePlayer == null) return null; // Người chơi không online

        CharacterData data = PlayerDataManager.getCharacterData(onlinePlayer);
        if (data == null) return null;

        switch (identifier) {
            case "currenthp":
                double health = onlinePlayer.getHealth();
                DecimalFormat df = new DecimalFormat("#");
                String healthString = df.format(health);
                return healthString;
            case "maxhp":
                return String.valueOf(data.getMAXHP());
            case "currentmana":
                return String.valueOf(data.getCURRENTMP());
            case "maxmana":
                return String.valueOf(data.getMAXMP());
            case "str":
                return String.valueOf(data.getSTATS().getSTR());
            case "def":
                return String.valueOf(data.getSTATS().getDEF());
            case "dex":
                return String.valueOf(data.getSTATS().getDEX());
            case "ap":
                return String.valueOf(data.getSTATS().getAP());
            case "hp":
                return String.valueOf(data.getSTATS().getHP());
            case "mp":
                return String.valueOf(data.getSTATS().getMP());
            case "spd":
                return String.valueOf(data.getSTATS().getSPD());
            case "level":
                return String.valueOf(data.getLEVEL());
            case "current_exp":
                return String.valueOf(data.getEXP());
            case "exp_next_level":
                return String.valueOf(data.getExpRequirementForLevel());
            case "soul":
                return String.valueOf(data.getSOUL());
            case "class":
                return String.valueOf(data.getCLASS());
            default:
                return null;
        }
    }
}
