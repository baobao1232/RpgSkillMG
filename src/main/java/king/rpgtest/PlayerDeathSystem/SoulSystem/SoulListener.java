package king.rpgtest.PlayerDeathSystem.SoulSystem;

import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.Main;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.UUID;

public class SoulListener implements Listener {
    private static final HashMap<UUID, Long> onlineTimeMap = new HashMap<>();
    private static final int CHECK_INTERVAL = 20; // Mỗi giây (20 tick)
    private static final int SOUL_REWARD_INTERVAL = 300; // 5 phút (300 giây)
    private static final int SOUL_REWARD_AMOUNT = 3; // Cộng 3 Soul mỗi 5 phút

    public SoulListener() {
        startOnlineCheck();
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        onlineTimeMap.put(player.getUniqueId(), System.currentTimeMillis());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        onlineTimeMap.remove(event.getPlayer().getUniqueId());
    }

    private void startOnlineCheck() {
        new BukkitRunnable() {
            @Override
            public void run() {
                long currentTime = System.currentTimeMillis();
                for (Player player : Bukkit.getOnlinePlayers()) {
                    UUID uuid = player.getUniqueId();

                    // Kiểm tra nếu uuid không có trong onlineTimeMap
                    Long lastOnlineTime = onlineTimeMap.get(uuid);
                    if (lastOnlineTime == null) continue;
                    long elapsedSeconds = (currentTime - lastOnlineTime) / 1000;
                    if (elapsedSeconds >= SOUL_REWARD_INTERVAL) {
                        CharacterData characterData = PlayerDataManager.getCharacterData(player);
                        if (characterData != null) {
                            int currentSoul = characterData.getSOUL();
                            if (currentSoul < 100) {
                                int newSoul = Math.min(currentSoul + SOUL_REWARD_AMOUNT, 100); // Không vượt quá 100
                                characterData.setSOUL(newSoul);
                                int addedSoul = newSoul - currentSoul;
                                if (addedSoul > 0) {
                                    player.sendMessage("§aBạn đã nhận " + addedSoul + " Soul vì online 5 phút!");
                                }
                            }
                        }
                        onlineTimeMap.put(uuid, currentTime); // Reset lại thời gian
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), CHECK_INTERVAL, CHECK_INTERVAL);
    }
}
