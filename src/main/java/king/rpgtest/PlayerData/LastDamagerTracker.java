package king.rpgtest.PlayerData;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class LastDamagerTracker {

    private static final Map<UUID, UUID> lastDamagerMap = new ConcurrentHashMap<>();

    public static void setLastDamager(LivingEntity victim, Player damager) {
        lastDamagerMap.put(victim.getUniqueId(), damager.getUniqueId());
    }

    public static Player getLastDamager(LivingEntity victim) {
        UUID damagerId = lastDamagerMap.get(victim.getUniqueId());
        if (damagerId != null) {
            return victim.getServer().getPlayer(damagerId);
        }
        return null;
    }

    public static void clear(LivingEntity victim) {
        lastDamagerMap.remove(victim.getUniqueId());
    }
}