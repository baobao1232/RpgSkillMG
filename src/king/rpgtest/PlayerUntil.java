package king.rpgtest;

import org.bukkit.entity.Player;


public class PlayerUntil {

    public static void debugExp(Player player, int expReceived) {
        // Print debug information to console
        System.out.println("Received " + expReceived + " EXP");

        // Send a message to the player
        player.sendMessage("You received " + expReceived + " EXP");
    }


}
