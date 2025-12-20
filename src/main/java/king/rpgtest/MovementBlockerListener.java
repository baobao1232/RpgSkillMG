package king.rpgtest;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import king.rpgtest.SkillSystem.Buff.Buff;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.*;

public class MovementBlockerListener extends PacketAdapter implements Listener {

    private static final Set<PacketType> BLOCKED_PACKET_TYPES = new HashSet<>(Arrays.asList(
            PacketType.Play.Client.POSITION,
            PacketType.Play.Client.POSITION_LOOK,
            PacketType.Play.Client.LOOK,
            PacketType.Play.Client.USE_ENTITY,
            PacketType.Play.Client.BLOCK_DIG,
            PacketType.Play.Client.BLOCK_PLACE,
            PacketType.Play.Client.ARM_ANIMATION,
            PacketType.Play.Client.USE_ITEM,
            PacketType.Play.Client.ENTITY_ACTION,
            PacketType.Play.Client.HELD_ITEM_SLOT
    ));

    private static final String MOVE_MSG = "§c⚠ Bạn đang bị khống chế, không thể di chuyển!";
    private static final String ACTION_MSG = "§c⚠ Bạn đang bị khống chế, không thể hành động!";

    // Cache
    private final Set<Player> allowedKnockback = Collections.newSetFromMap(new WeakHashMap<>());
    private final Map<Player, Long> lastActionBarTime = new WeakHashMap<>();
    private final Map<Player, Long> lastVelocityCheck = new WeakHashMap<>();
    private final Map<Player, Boolean> velocityCache = new WeakHashMap<>();

    public MovementBlockerListener(JavaPlugin plugin) {
        super(plugin, ListenerPriority.NORMAL, BLOCKED_PACKET_TYPES);

        Bukkit.getPluginManager().registerEvents(this, plugin);
        ProtocolLibrary.getProtocolManager().addPacketListener(this);

        Bukkit.getScheduler().runTaskTimer(plugin, this::clearOldCache, 200L, 200L);

        plugin.getLogger().info("MovementBlockerListener đã đăng ký!");
    }

    public void allowKnockback(Player player, int ticks) {
        allowedKnockback.add(player);
        Bukkit.getScheduler().runTaskLater(getPlugin(), () -> allowedKnockback.remove(player), ticks);
    }

    private boolean isStunned(Player player) {
        return Buff.hasBuff(player, "Choáng") ||
                Buff.hasBuff(player, "Đóng Băng") ||
                Buff.hasBuff(player, "Trói Chân") ||
                Buff.hasBuff(player, "Ngủ");
    }

    @Override
    public void onPacketReceiving(PacketEvent event) {
        if (event.isCancelled()) return;

        Player player = event.getPlayer();
        if (player == null || !player.isOnline()) return;

        if (!isStunned(player)) return;

        PacketType type = event.getPacketType();

        boolean isMovePacket =
                type == PacketType.Play.Client.POSITION ||
                        type == PacketType.Play.Client.POSITION_LOOK ||
                        type == PacketType.Play.Client.LOOK;

        if (isMovePacket) {
            if (allowedKnockback.contains(player)) return;

            if (hasSignificantVelocityCached(player)) {
                allowKnockback(player, 15);
                return;
            }

            event.setCancelled(true);
            sendActionBarLimited(player, MOVE_MSG);

            if (type != PacketType.Play.Client.LOOK) {
                Bukkit.getScheduler().runTask(getPlugin(), () -> {
                    if (player.isOnline() && isStunned(player) && !allowedKnockback.contains(player)) {
                        player.teleport(player.getLocation());
                    }
                });
            }
        } else {
            event.setCancelled(true);
            sendActionBarLimited(player, ACTION_MSG);
        }
    }

    private boolean hasSignificantVelocityCached(Player player) {
        long now = System.currentTimeMillis();
        long last = lastVelocityCheck.getOrDefault(player, 0L);

        if (now - last < 50)
            return velocityCache.getOrDefault(player, false);

        lastVelocityCheck.put(player, now);
        boolean result = hasSignificantVelocity(player);
        velocityCache.put(player, result);
        return result;
    }

    private boolean hasSignificantVelocity(Player player) {
        Vector v = player.getVelocity();
        double x = v.getX();
        double z = v.getZ();
        return (x * x + z * z) > 0.01;
    }

    private void sendActionBarLimited(Player player, String msg) {
        long now = System.currentTimeMillis();
        long last = lastActionBarTime.getOrDefault(player, 0L);

        if (now - last > 500) {
            player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(msg));
            lastActionBarTime.put(player, now);
        }
    }

    private void clearOldCache() {
        long now = System.currentTimeMillis();

        lastActionBarTime.entrySet().removeIf(e -> now - e.getValue() > 10000);
        lastVelocityCheck.entrySet().removeIf(e -> now - e.getValue() > 5000);
        velocityCache.entrySet().removeIf(e -> !e.getKey().isOnline());
    }

    public void unregister() {
        try {
            ProtocolLibrary.getProtocolManager().removePacketListener(this);
            allowedKnockback.clear();
            lastActionBarTime.clear();
            lastVelocityCheck.clear();
            velocityCache.clear();
        } catch (Exception ignored) {}
    }
}
