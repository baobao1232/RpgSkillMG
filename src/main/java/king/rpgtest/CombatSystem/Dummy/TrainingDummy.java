package king.rpgtest.CombatSystem.Dummy;

import king.rpgtest.Main;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.world.EntitiesUnloadEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import java.util.*;

/** Temporary practice targets. All state and displays are owned by the main thread. */
public final class TrainingDummy implements Listener {
    private static final String TAG = "rpg_training_dummy";
    private static final String DISPLAY_TAG = "rpg_training_dummy_display";
    private static final Map<UUID, Session> ACTIVE = new HashMap<>();
    private static BukkitTask task;
    private static final long IDLE_MS = 10000;
    private static final int MAX_DUMMIES = 64;

    private static final class Session {
        final Zombie target;
        final TextDisplay display;
        final Location anchor;
        long start, last;
        double total, peak, latest;
        int hits, skills, misses;
        String attacker = "-";
        Session(Zombie target, TextDisplay display, Location anchor) {
            this.target = target; this.display = display; this.anchor = anchor;
        }
        void reset() {
            start = last = 0; total = peak = latest = 0;
            hits = skills = misses = 0; attacker = "-";
        }
        double duration() { return start == 0 ? 0 : Math.max(1.0, (last - start) / 1000.0); }
    }
    public static void start() {
        if (task != null) return;
        for (World world : Bukkit.getWorlds())
            for (Entity e : world.getEntities())
                if (e.getScoreboardTags().contains(TAG) || e.getScoreboardTags().contains(DISPLAY_TAG)) e.remove();
        Bukkit.getPluginManager().registerEvents(new TrainingDummy(), Main.getPlugin());
        task = Bukkit.getScheduler().runTaskTimer(Main.getPlugin(), TrainingDummy::tick, 5L, 5L);
    }
    public static boolean isDummy(Entity entity) {
        return entity != null && ACTIVE.containsKey(entity.getUniqueId());
    }
    public static boolean record(Player player, LivingEntity target, double damage, boolean skill) {
        Session s = ACTIVE.get(target.getUniqueId());
        if (s == null) return false;
        if (!Double.isFinite(damage) || damage < 0) return true;
        long now = System.currentTimeMillis();
        if (s.last != 0 && now - s.last >= IDLE_MS) s.reset();
        if (s.start == 0) s.start = now;
        s.last = now; s.attacker = player.getName();
        if (damage == 0) s.misses++;
        else {
            s.total += damage; s.latest = damage; s.peak = Math.max(s.peak, damage);
            s.hits++; if (skill) s.skills++;
            target.playHurtAnimation(1);
        }
        render(s);
        return true;
    }
    private static void render(Session s) {
        double dps = s.start == 0 ? 0 : s.total / s.duration();
        String message = "§6§lTRAINING DUMMY\n§aHP: ∞ §8| §7DEF: 0"
                + "\n§fTổng damage: §e" + fmt(s.total)
                + "\n§fDPS: §b" + fmt(dps) + " §8| §7" + fmt(s.duration()) + "s"
                + "\n§fĐòn cuối: §e" + fmt(s.latest) + " §8| §fMax: §c" + fmt(s.peak)
                + "\n§fHit: §a" + s.hits + " §8| §fSkill: §d" + s.skills + " §8| §fMiss: §7" + s.misses
                + "\n§7Người đánh cuối: §f" + s.attacker;
        s.display.text(LegacyComponentSerializer.legacySection().deserialize(message));
    }
    private static String fmt(double n) { return String.format(Locale.US, "%,.1f", n); }
    private static void tick() {
        Iterator<Session> iterator = ACTIVE.values().iterator();
        while (iterator.hasNext()) {
            Session s = iterator.next();
            if (!s.target.isValid() || !s.display.isValid() || s.target.isDead()) {
                s.target.remove(); s.display.remove(); iterator.remove(); continue;
            }
            if (s.target.getLocation().distanceSquared(s.anchor) > 0.0004) s.target.teleport(s.anchor);
            s.target.setVelocity(new Vector());
            Location above = s.anchor.clone().add(0, 2.65, 0);
            if (s.display.getLocation().distanceSquared(above) > 0.0004) s.display.teleport(above);
        }
    }
    private static void spawn(Player player) {
        if (ACTIVE.size() >= MAX_DUMMIES) { player.sendMessage("§cĐã đạt giới hạn 64 dummy."); return; }
        Location at = player.getLocation().clone().add(player.getLocation().getDirection().setY(0).normalize().multiply(2));
        at.setPitch(0);
        if (!at.getBlock().isPassable() || !at.clone().add(0,1,0).getBlock().isPassable()) {
            player.sendMessage("§cKhông đủ chỗ để tạo dummy."); return;
        }
        Zombie z = at.getWorld().spawn(at, Zombie.class, mob -> {
            mob.addScoreboardTag(TAG); mob.setPersistent(false); mob.setRemoveWhenFarAway(false);
            mob.setAI(false); mob.setSilent(true); mob.setGravity(false); mob.setBaby(false);
            mob.setCanPickupItems(false); mob.setCollidable(false); mob.setShouldBurnInDay(false);
            mob.setCustomNameVisible(false);
            if (mob.getEquipment() != null) {
                mob.getEquipment().clear();
                mob.getEquipment().setHelmet(new ItemStack(Material.CARVED_PUMPKIN));
                mob.getEquipment().setChestplate(new ItemStack(Material.LEATHER_CHESTPLATE));
            }
            // Do not mark invulnerable: vanilla hit events must still reach RPG class listeners.
        });
        try {
            TextDisplay d = at.getWorld().spawn(at.clone().add(0,2.65,0), TextDisplay.class, e -> {
                e.addScoreboardTag(DISPLAY_TAG); e.setPersistent(false); e.setGravity(false);
                e.setBillboard(Display.Billboard.CENTER); e.setShadowed(true); e.setSeeThrough(false);
                e.setDefaultBackground(false); e.setBackgroundColor(Color.fromARGB(100, 0, 0, 0));
                e.setLineWidth(260); e.setViewRange(1.0f);
            });
            Session s = new Session(z, d, at.clone());
            ACTIVE.put(z.getUniqueId(), s); render(s);
            player.sendMessage("§aĐã tạo Training Dummy. Đánh thử để xem DPS.");
        } catch (RuntimeException ex) { z.remove(); throw ex; }
    }
    private static Session nearest(Player p) {
        Session best = null; double distance = 100;
        for (Session s : ACTIVE.values()) {
            if (!s.target.getWorld().equals(p.getWorld())) continue;
            double n = s.anchor.distanceSquared(p.getLocation());
            if (n <= distance) { best = s; distance = n; }
        }
        return best;
    }
    public static void command(Player player, String[] args) {
        if (!player.hasPermission("rpgtest.rpg.admin")) { player.sendMessage("§cKhông có quyền."); return; }
        String sub = args.length < 2 ? "help" : args[1].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "spawn" -> spawn(player);
            case "reset", "remove" -> {
                Session s = nearest(player);
                if (s == null) { player.sendMessage("§cKhông tìm thấy dummy trong 10 block."); return; }
                if (sub.equals("reset")) { s.reset(); render(s); player.sendMessage("§aĐã reset thống kê."); }
                else { remove(s); player.sendMessage("§aĐã xóa dummy."); }
            }
            case "removeall" -> {
                for (Session s : new ArrayList<>(ACTIVE.values())) remove(s);
                player.sendMessage("§aĐã xóa toàn bộ dummy.");
            }
            default -> player.sendMessage("§e/rpg dummy <spawn|reset|remove|removeall>");
        }
    }
    private static void remove(Session s) {
        ACTIVE.remove(s.target.getUniqueId()); s.target.remove(); s.display.remove();
    }
    // RPG damage is recorded at its own application boundary, never from synthetic events.
    @EventHandler(priority = EventPriority.HIGHEST)
    public void protect(EntityDamageEvent event) {
        if (isDummy(event.getEntity())) event.setCancelled(true);
    }
    @EventHandler(priority = EventPriority.LOWEST)
    public void noLoot(EntityDeathEvent event) {
        if (isDummy(event.getEntity())) {
            event.getDrops().clear(); event.setDroppedExp(0);
            remove(ACTIVE.get(event.getEntity().getUniqueId()));
        }
    }
    @EventHandler
    public void unload(EntitiesUnloadEvent event) {
        for (Entity e : event.getEntities()) {
            Session s = ACTIVE.get(e.getUniqueId());
            if (s != null) remove(s);
        }
    }
    public static void shutdown() {
        if (task != null) { task.cancel(); task = null; }
        for (Session s : new ArrayList<>(ACTIVE.values())) remove(s);
    }
}
