package king.rpgtest.Papi;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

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

        PlayerData data = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        if (data == null) return null;

        switch (identifier) {
            case "currentmana":
                return String.valueOf(data.getCURRENTMP());
            case "maxmana":
                return String.valueOf(data.getMAXMP());
            case "str":
                return String.valueOf(data.getStats().getSTR());
            case "def":
                return String.valueOf(data.getStats().getDEF());
            case "dex":
                return String.valueOf(data.getStats().getDEX());
            case "ap":
                return String.valueOf(data.getStats().getAP());
            case "hp":
                return String.valueOf(data.getStats().getHP());
            case "mp":
                return String.valueOf(data.getStats().getMP());
            case "spd":
                return String.valueOf(data.getStats().getSPD());
            default:
                return null;
        }
    }
}
