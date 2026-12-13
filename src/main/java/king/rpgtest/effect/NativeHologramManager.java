package king.rpgtest.effect;

import king.rpgtest.Main;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Display;
import org.bukkit.entity.TextDisplay;
import org.bukkit.scheduler.BukkitTask;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.*;
import java.util.function.Supplier;

/** One synchronous ticker owns every temporary RPG hologram. */
public final class NativeHologramManager {
    private NativeHologramManager() {}
    private static final String TAG = "rpgtest_native_hologram";
    private static int maxActive = 2048;
    public static void setMaxActive(int value){maxActive=Math.max(64,Math.min(8192,value));}
    public static boolean exists(String id){Entry e=ACTIVE.get(id);return e!=null&&e.display.isValid();}
    private static final Map<String, Entry> ACTIVE = new LinkedHashMap<>();
    private static BukkitTask task;
    private static final LegacyComponentSerializer COLORS = LegacyComponentSerializer.legacySection();

    private static final class Entry {
        final TextDisplay display;
        final Location origin;
        final int lifetime;
        final double rise;
        final Supplier<Location> follow;
        final boolean particles;
        int age;
        Entry(TextDisplay display, Location origin, int lifetime, double rise, Supplier<Location> follow, boolean particles) {
            this.display = display; this.origin = origin; this.lifetime = lifetime;
            this.rise = rise; this.follow = follow; this.particles = particles;
        }
    }

    public static void start() {
        if (task != null) return;
        for (org.bukkit.World world : Bukkit.getWorlds()) {
            for (TextDisplay display : world.getEntitiesByClass(TextDisplay.class)) {
                if (display.getScoreboardTags().contains(TAG)) display.remove();
            }
        }
        task = Bukkit.getScheduler().runTaskTimer(Main.getPlugin(), NativeHologramManager::tick, 1L, 1L);
    }

    public static void floating(Location location, String message, int lifetime, double rise) {
        spawn(UUID.randomUUID().toString(), location, message, lifetime, rise, null, false,1f,.75f,null);
    }

    public static void follow(String id, Location location, String message, int lifetime,
                              Supplier<Location> target, boolean particles) {
        spawn(id, location, message, lifetime, 0, target, particles,1f,.75f,null);
    }

    public static void combat(String id,Location location,String message,int lifetime,double rise,float scale,float viewRange,Set<UUID> viewers){
        spawn(id,location,message,lifetime,rise,null,false,scale,viewRange,viewers);
    }

    private static void spawn(String id, Location location, String message, int lifetime, double rise,
                              Supplier<Location> follow, boolean particles,float scale,float viewRange,Set<UUID> viewers) {
        if (location == null || location.getWorld() == null || message == null || !Main.getPlugin().isEnabled()) return;
        Location origin = location.clone();
        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getScheduler().runTask(Main.getPlugin(), () -> spawn(id, origin, message, lifetime, rise, follow, particles,scale,viewRange,viewers));
            return;
        }
        if (!origin.isWorldLoaded() || !origin.getWorld().isChunkLoaded(origin.getBlockX() >> 4, origin.getBlockZ() >> 4)) return;
        remove(id);
        if (ACTIVE.size() >= maxActive) return;
        try {
            TextDisplay display = origin.getWorld().spawn(origin, TextDisplay.class, entity -> {
                entity.addScoreboardTag(TAG);
                entity.setPersistent(false);
                entity.setGravity(false);
                entity.setBillboard(Display.Billboard.CENTER);
                entity.setShadowed(true);
                entity.setSeeThrough(false);
                entity.setDefaultBackground(false);
                entity.setBackgroundColor(Color.fromARGB(0, 0, 0, 0));
                entity.setTextOpacity((byte) 255);
                entity.setTeleportDuration(1);
                entity.setViewRange(viewRange);
                var transform=entity.getTransformation();
                transform.getScale().set(scale,scale,scale);
                entity.setTransformation(transform);
                if(viewers!=null)entity.setVisibleByDefault(false);
                entity.text(COLORS.deserialize(org.bukkit.ChatColor.translateAlternateColorCodes('&', message)));
            });
            if(viewers!=null)for(UUID uuid:viewers){var viewer=Bukkit.getPlayer(uuid);if(viewer!=null)viewer.showEntity(Main.getPlugin(),display);}
            ACTIVE.put(id, new Entry(display, origin, Math.max(1, lifetime), rise, follow, particles));
        } catch (RuntimeException ex) {
            Main.getPlugin().getLogger().warning("Cannot spawn native hologram: " + ex.getMessage());
        }
    }

    private static void tick() {
        Iterator<Map.Entry<String, Entry>> iterator = ACTIVE.entrySet().iterator();
        while (iterator.hasNext()) {
            Entry entry = iterator.next().getValue();
            try {
                if (++entry.age >= entry.lifetime || !entry.display.isValid()) {
                    entry.display.remove(); iterator.remove(); continue;
                }
                Location at = entry.follow == null
                        ? entry.origin.clone().add(0, entry.rise * entry.age / entry.lifetime, 0)
                        : entry.follow.get();
                if (at == null || at.getWorld() == null || !at.getWorld().equals(entry.display.getWorld())
                        || !at.getWorld().isChunkLoaded(at.getBlockX() >> 4, at.getBlockZ() >> 4)) {
                    entry.display.remove(); iterator.remove(); continue;
                }
                if (entry.rise != 0 || entry.follow != null) entry.display.teleport(at);
                if (entry.follow == null) {
                    int fadeTicks = Math.min(8, entry.lifetime);
                    int remaining = entry.lifetime - entry.age;
                    if (remaining <= fadeTicks)
                        entry.display.setTextOpacity((byte) Math.max(5, 255 * remaining / fadeTicks));
                }
                if (entry.particles && entry.age % 5 == 0) {
                    at.getWorld().spawnParticle(Particle.DUST, at, 10, 0.2, 0.2, 0.2,
                            new Particle.DustOptions(Color.RED, 1f));
                }
            } catch (RuntimeException ex) {
                entry.display.remove(); iterator.remove();
                Main.getPlugin().getLogger().warning("Native hologram update failed: " + ex.getMessage());
            }
        }
    }

    public static void updateText(String id, String message) {
        Entry entry = ACTIVE.get(id);
        if (entry != null && entry.display.isValid() && message != null) {
            entry.display.text(COLORS.deserialize(org.bukkit.ChatColor.translateAlternateColorCodes('&', message)));
        }
    }

    public static void remove(String id) {
        Entry entry = ACTIVE.remove(id);
        if (entry != null) entry.display.remove();
    }

    public static void shutdown() {
        if (task != null) { task.cancel(); task = null; }
        for (Entry entry : ACTIVE.values()) entry.display.remove();
        ACTIVE.clear();
    }
}
