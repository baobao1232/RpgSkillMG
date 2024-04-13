package king.rpgtest.PartySystem;

import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PartyTitle {
    private Player player;
    private String partyName;
    private static Map<UUID, String> playerParties = new HashMap<>();
    private static Map<String, ArmorStand> partyMedals = new HashMap<>();

    public PartyTitle(Player player, String partyName) {
        this.player = player;
        this.partyName = partyName;
        createMedal(player, partyName);
        playerParties.put(player.getUniqueId(), partyName);
    }

    public void createMedal(Player player, String partyName) {
        ArmorStand armorStand = (ArmorStand) player.getWorld().spawnEntity(player.getLocation(), EntityType.ARMOR_STAND);
        armorStand.setCustomName(ChatColor.BOLD + partyName);
        armorStand.setCustomNameVisible(true);
        armorStand.setGravity(false);
        armorStand.setVisible(false);
        armorStand.setSmall(true);
        player.setPassenger(armorStand);
        partyMedals.put(partyName, armorStand);
    }

    public static void removeMedal(Player player) {
        UUID playerUUID = player.getUniqueId();
        String partyName = playerParties.get(playerUUID);
        if (partyName != null) {
            ArmorStand armorStand = partyMedals.get(partyName);
            if (armorStand != null) {
                armorStand.remove();
                partyMedals.remove(partyName);
                playerParties.remove(playerUUID);
            }
        }
    }
}
