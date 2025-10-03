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
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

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

    // Cache để giảm lag
    private final Set<Player> allowedKnockback = new HashSet<>();
    private final Map<Player, Long> lastActionBarTime = new HashMap<>();
    private final Map<Player, Long> lastVelocityCheck = new HashMap<>();
    private final Map<Player, Boolean> velocityCache = new HashMap<>();

    public MovementBlockerListener(JavaPlugin plugin) {
        super(plugin, ListenerPriority.NORMAL, BLOCKED_PACKET_TYPES); // Dùng NORMAL thay vì HIGHEST

        Bukkit.getPluginManager().registerEvents(this, plugin);
        ProtocolLibrary.getProtocolManager().addPacketListener(this);

        // Task để clear cache định kỳ
        Bukkit.getScheduler().runTaskTimer(plugin, this::clearOldCache, 200L, 200L); // Mỗi 10 giây

        plugin.getLogger().info("MovementBlockerListener đã được đăng ký thành công!");
    }

    // Method để cho phép knockback
    public void allowKnockback(Player player, int ticks) {
        allowedKnockback.add(player);
        Bukkit.getScheduler().runTaskLater(getPlugin(), () -> {
            allowedKnockback.remove(player);
        }, ticks);
    }

    private boolean isStunned(Player player) {
        if (player == null || !player.isOnline()) {
            return false;
        }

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

        if (isStunned(player)) {
            PacketType packetType = event.getPacketType();

            // Xử lý movement packets
            if (packetType == PacketType.Play.Client.POSITION ||
                    packetType == PacketType.Play.Client.POSITION_LOOK ||
                    packetType == PacketType.Play.Client.LOOK) {

                // Check cache trước
                if (allowedKnockback.contains(player)) {
                    return;
                }

                // Cache velocity check để giảm lag
                if (hasSignificantVelocityCached(player)) {
                    allowKnockback(player, 15);
                    return;
                }

                // Block movement
                event.setCancelled(true);

                // Giới hạn action bar spam
                sendActionBarLimited(player, "§c⚠ Bạn đang bị khống chế, không thể di chuyển!");

                // Chỉ teleport cho POSITION packets, không cần cho LOOK
                if (packetType != PacketType.Play.Client.LOOK) {
                    // Giảm tần suất teleport
                    Bukkit.getScheduler().runTask(getPlugin(), () -> {
                        if (player.isOnline() && isStunned(player) && !allowedKnockback.contains(player)) {
                            player.teleport(player.getLocation());
                        }
                    });
                }
            }
            // Block action packets
            else {
                event.setCancelled(true);
                sendActionBarLimited(player, "§c⚠ Bạn đang bị khống chế, không thể hành động!");
            }
        }
    }

    // Velocity check với cache để giảm lag
    private boolean hasSignificantVelocityCached(Player player) {
        long currentTime = System.currentTimeMillis();
        Long lastCheck = lastVelocityCheck.get(player);

        // Chỉ check velocity mỗi 50ms để giảm lag
        if (lastCheck != null && currentTime - lastCheck < 50) {
            return velocityCache.getOrDefault(player, false);
        }

        // Update cache
        lastVelocityCheck.put(player, currentTime);
        boolean hasVelocity = hasSignificantVelocity(player);
        velocityCache.put(player, hasVelocity);

        return hasVelocity;
    }

    // Kiểm tra player có velocity đáng kể không
    private boolean hasSignificantVelocity(Player player) {
        Vector velocity = player.getVelocity();
        // Dùng lengthSquared() thay vì length() để tránh sqrt()
        double speedSquared = velocity.getX() * velocity.getX() + velocity.getZ() * velocity.getZ();
        return speedSquared > 0.01; // 0.1^2 = 0.01
    }

    // Giới hạn action bar spam
    private void sendActionBarLimited(Player player, String message) {
        long currentTime = System.currentTimeMillis();
        Long lastTime = lastActionBarTime.get(player);

        // Chỉ gửi action bar mỗi 500ms
        if (lastTime == null || currentTime - lastTime > 500) {
            player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(message));
            lastActionBarTime.put(player, currentTime);
        }
    }

    // Clear cache cũ để tránh memory leak
    private void clearOldCache() {
        long currentTime = System.currentTimeMillis();

        lastActionBarTime.entrySet().removeIf(entry ->
                currentTime - entry.getValue() > 10000); // 10 giây

        lastVelocityCheck.entrySet().removeIf(entry ->
                currentTime - entry.getValue() > 5000); // 5 giây

        velocityCache.entrySet().removeIf(entry ->
                !entry.getKey().isOnline());
    }

    public void unregister() {
        try {
            ProtocolLibrary.getProtocolManager().removePacketListener(this);

            // Clear tất cả cache
            allowedKnockback.clear();
            lastActionBarTime.clear();
            lastVelocityCheck.clear();
            velocityCache.clear();

            getPlugin().getLogger().info("MovementBlockerListener unregistered successfully!");
        } catch (Exception e) {
            getPlugin().getLogger().warning("Error unregistering MovementBlockerListener: " + e.getMessage());
        }
    }
}