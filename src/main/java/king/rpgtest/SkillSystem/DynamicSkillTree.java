package king.rpgtest.SkillSystem;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * Character skill tree with the 9x5 scrolling viewport used by KongGuildSky.
 * Inventory items are projections only; the holder owns the pending edit session.
 */
public final class DynamicSkillTree {
    private DynamicSkillTree() {}
    private static final int WIDTH = 9, HEIGHT = 5, LIMIT = 512;
    private record Point(int x, int y) {}
    private record Edge(String from, String to) {}
    @FunctionalInterface
    public interface PassiveUpdater {
        void apply(Player player, String name, int level);
    }

    public static final class Holder implements InventoryHolder {
        final UUID owner;
        final CharacterData character;
        final int characterId;
        final String className;
        final Map<String, Skill> skills = new LinkedHashMap<>();
        final Map<String, Point> positions = new LinkedHashMap<>();
        final List<Edge> edges = new ArrayList<>();
        final Map<Integer, String> visible = new HashMap<>();
        final Map<String, Integer> pending = new LinkedHashMap<>();
        final Map<String, Integer> baseline = new HashMap<>();
        final YamlConfiguration config;
        Inventory inventory;
        int x, y, homeX, homeY, minX, maxX, minY, maxY;
        boolean closed;

        Holder(Player p, CharacterData data, int id, List<Skill> source) {
            owner = p.getUniqueId();
            character = data;
            characterId = id;
            className = data.getCLASS();
            source.stream().filter(s -> s.getName() != null && className.equalsIgnoreCase(s.getclassNAME()))
                    .sorted(Comparator.comparingInt(Skill::getLevelRequired).thenComparing(Skill::getName))
                    .forEach(s -> skills.putIfAbsent(s.getName(), s));
            config = loadLayout(className);
            readLayout(this);
        }

        @Override public Inventory getInventory() { return inventory; }
        int level(String name) {
            return character.getSKILLS() == null ? 0 : character.getSKILLS().getOrDefault(name, 0);
        }
        int cost() { return pending.values().stream().mapToInt(Integer::intValue).sum(); }
        int points() { return character.getSTATS().getSkillPoints(); }
    }

    public static Inventory create(Player p, List<Skill> skills) {
        CharacterData data = PlayerDataManager.getCharacterData(p);
        PlayerData account = PlayerDataManager.getPlayerDataCache().get(p.getUniqueId());
        if (data == null || account == null || data.getCLASS() == null || data.getSTATS() == null) {
            p.sendMessage("§cBạn chưa chọn nhân vật.");
            return Bukkit.createInventory(null, 54, "Cây kỹ năng không khả dụng");
        }
        Holder h = new Holder(p, data, account.getLastCharacterSelect(), skills);
        h.inventory = Bukkit.createInventory(h, 54, "Cây Kỹ Năng: " + h.className);
        render(p, h);
        return h.inventory;
    }

    private static YamlConfiguration loadLayout(String name) {
        String safe = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]", "");
        File folder = new File(Main.getPlugin().getDataFolder(), "skilltree");
        File file = new File(folder, safe + ".yml");
        String resource = "skilltree/" + safe + ".yml";
        if (!file.exists() && Main.getPlugin().getResource(resource) != null) {
            Main.getPlugin().saveResource(resource, false);
        }
        return YamlConfiguration.loadConfiguration(file);
    }

    private static int bound(int value) { return Math.max(-LIMIT, Math.min(LIMIT, value)); }
    private static int number(Object value, int fallback) {
        return value instanceof Number n ? n.intValue() : fallback;
    }

    private static void readLayout(Holder h) {
        Set<Point> used = new HashSet<>();
        for (Map<?, ?> node : h.config.getMapList("nodes")) {
            Object raw = node.get("skill");
            if (!(raw instanceof String name) || !h.skills.containsKey(name) || h.positions.containsKey(name)) continue;
            if (!(node.get("x") instanceof Number) || !(node.get("y") instanceof Number)) continue;
            Point pt = new Point(bound(number(node.get("x"), 0)), bound(number(node.get("y"), 0)));
            if (!used.add(pt)) {
                Main.getPlugin().getLogger().warning("Duplicate tree position in " + h.className + ": " + name);
                continue;
            }
            h.positions.put(name, pt);
        }
        // Deterministic fallback: every configured skill remains reachable, even with incomplete layouts.
        int i = 0;
        for (String name : h.skills.keySet()) {
            if (h.positions.containsKey(name)) continue;
            Point pt;
            do {
                pt = new Point((i % 3 - 1) * 3, (i / 3) * 3);
                i++;
            } while (used.contains(pt));
            used.add(pt);
            h.positions.put(name, pt);
        }
        Set<Edge> links = new LinkedHashSet<>();
        if (h.config.getBoolean("auto-connections", true)) {
            for (Skill s : h.skills.values()) {
                if (s.getPrerequisites() == null) continue;
                for (String from : s.getPrerequisites().keySet()) {
                    if (from != null && h.skills.containsKey(from) && !from.equals(s.getName()))
                        links.add(new Edge(from, s.getName()));
                }
            }
        }
        for (Map<?, ?> e : h.config.getMapList("connections")) {
            if (e.get("from") instanceof String from && e.get("to") instanceof String to
                    && h.skills.containsKey(from) && h.skills.containsKey(to) && !from.equals(to))
                links.add(new Edge(from, to));
        }
        h.edges.addAll(links);
        h.homeX = bound(h.config.getInt("camera.x", 0));
        h.homeY = bound(h.config.getInt("camera.y", 0));
        h.minX = h.maxX = h.homeX;
        h.minY = h.maxY = h.homeY;
        for (Point p : h.positions.values()) {
            h.minX = Math.min(h.minX, p.x()); h.maxX = Math.max(h.maxX, p.x());
            h.minY = Math.min(h.minY, p.y()); h.maxY = Math.max(h.maxY, p.y());
        }
        h.x = h.homeX; h.y = h.homeY;
        // Export the effective node positions for admins without replacing any existing layout.
        if (!h.positions.isEmpty() && h.config.getMapList("nodes").isEmpty()) {
            List<Map<String, Object>> nodes = new ArrayList<>();
            h.positions.forEach((name, p) -> {
                Map<String, Object> node = new LinkedHashMap<>();
                node.put("skill", name); node.put("x", p.x()); node.put("y", p.y()); nodes.add(node);
            });
            h.config.set("nodes", nodes);
            File file = new File(Main.getPlugin().getDataFolder(), "skilltree/" + h.className.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]", "") + ".yml");
            try { h.config.save(file); }
            catch (IOException e) { Main.getPlugin().getLogger().warning("Could not export layout: " + e.getMessage()); }
        }
    }

    private static int slot(Holder h, int x, int y) {
        int col = x - h.x + 4, row = y - h.y + 2;
        return col < 0 || col >= WIDTH || row < 0 || row >= HEIGHT ? -1 : row * WIDTH + col;
    }

    private static Material material(String name, Material fallback) {
        Material m = Material.matchMaterial(name == null ? "" : name);
        return m != null && m.isItem() && !m.isAir() ? m : fallback;
    }

    private static ItemStack item(Material m, String name, int model, String... lore) {
        ItemStack item = new ItemStack(m);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            if (model > 0) meta.setCustomModelData(model);
            meta.setLore(Arrays.asList(lore));
            item.setItemMeta(meta);
        }
        return item;
    }

    private static void lane(Holder h, int x, int y, boolean horizontal, boolean active) {
        int slot = slot(h, x, y);
        if (slot < 0 || h.inventory.getItem(slot) != null) return;
        String path = "lane." + (horizontal ? "horizontal" : "vertical");
        int defaultModel = horizontal ? (active ? 10003 : 10001) : (active ? 10004 : 10002);
        int model = h.config.getInt(path + (active ? ".model-2" : ".model-1"), defaultModel);
        Material fallback = active ? Material.LIME_STAINED_GLASS_PANE : Material.GRAY_STAINED_GLASS_PANE;
        Material m = h.config.getBoolean("lane.use-models", true)
                ? material(h.config.getString(path + ".material", "PAPER"), Material.PAPER) : fallback;
        h.inventory.setItem(slot, item(m, "§7 ", h.config.getBoolean("lane.use-models", true) ? model : 0));
    }

    private static void drawEdge(Holder h, Edge e) {
        Point a = h.positions.get(e.from()), b = h.positions.get(e.to());
        if (a == null || b == null) return;
        boolean active = h.level(e.from()) > 0;
        // Same dominant-axis-first orthogonal routing as the original Guild Skill Tree.
        int x = a.x(), y = a.y();
        boolean horizontalFirst = Math.abs(b.x()-x) >= Math.abs(b.y()-y);
        for (int leg = 0; leg < 2; leg++) {
            boolean horizontal = leg == 0 ? horizontalFirst : !horizontalFirst;
            while (horizontal ? x != b.x() : y != b.y()) {
                if (horizontal) x += Integer.compare(b.x(), x);
                else y += Integer.compare(b.y(), y);
                if (x != b.x() || y != b.y()) lane(h, x, y, horizontal, active);
            }
        }
    }

    private static String requirement(Holder h, Skill s) {
        // Existing game requires learning via its original mechanism before upgrading.
        if (h.character.getSKILLS() == null || !h.character.getSKILLS().containsKey(s.getName()))
            return "Chưa học kỹ năng";
        if (h.character.getLEVEL() < s.getLevelRequired())
            return "Cần cấp nhân vật " + s.getLevelRequired();
        if (s.getPrerequisites() != null) {
            for (Map.Entry<String,Integer> e : s.getPrerequisites().entrySet()) {
                if (e.getKey() == null || e.getValue() == null || h.level(e.getKey()) < e.getValue())
                    return "Cần " + e.getKey() + " cấp " + e.getValue();
            }
        }
        return null;
    }

    private static ItemStack node(Player p, Holder h, Skill s) {
        String name = s.getName();
        int level = h.level(name), delta = h.pending.getOrDefault(name, 0);
        String blocked = requirement(h, s);
        String state = blocked != null ? "§c" + blocked : level + delta >= s.getmaxLevel()
                ? "§6Đã đạt cấp tối đa" : "§aCó thể nâng cấp";
        String prereq = s.getPrerequisites() == null || s.getPrerequisites().isEmpty() ? "Không có"
                : s.getPrerequisites().toString();
        ItemStack item = item(Material.PAPER, name, s.getmodelId());
        if (h.character.getSKILLS() != null && h.character.getSKILLS().containsKey(name))
            item = SkillLore.addLore(item, name, s.getDamage(), s.getCooldown(), s.getMana(),
                    s.getLevelRequired(), level, s.getmaxLevel(), s.getmodelId(), s.getCast(), p, "skillTree", prereq);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
            lore.add(""); lore.add("§7Cấp: §f" + level + "/" + s.getmaxLevel() + (delta > 0 ? " §b(+" + delta + ")" : ""));
            lore.add("§7Cấp nhân vật yêu cầu: " + s.getLevelRequired());
            lore.add(state);
            lore.add("§eTrái: +1 §7| §ePhải: -1 dự kiến");
            meta.setLore(lore); item.setItemMeta(meta);
        }
        return item;
    }

    private static void render(Player p, Holder h) {
        h.inventory.clear(); h.visible.clear();
        for (Edge e : h.edges) drawEdge(h, e);
        h.positions.forEach((name, pos) -> {
            int slot = slot(h, pos.x(), pos.y());
            if (slot >= 0) {
                h.inventory.setItem(slot, node(p, h, h.skills.get(name)));
                h.visible.put(slot, name);
            }
        });
        h.inventory.setItem(45, item(Material.NETHER_STAR, "§dĐiểm kỹ năng", 0,
                "§7Hiện có: " + h.points(), "§7Dự kiến dùng: " + h.cost(), "§aCòn lại: " + Math.max(0, h.points()-h.cost())));
        h.inventory.setItem(46, item(Material.RED_WOOL, "§cHủy thay đổi", 0));
        h.inventory.setItem(47, item(Material.ARROW, "§e← Trái", 0));
        h.inventory.setItem(48, item(Material.ARROW, "§e↑ Lên", 0));
        h.inventory.setItem(49, item(Material.COMPASS, "§bCamera: " + h.x + ", " + h.y, 0, "§7Click để về trung tâm"));
        h.inventory.setItem(50, item(Material.ARROW, "§e↓ Xuống", 0));
        h.inventory.setItem(51, item(Material.ARROW, "§e→ Phải", 0));
        h.inventory.setItem(52, item(Material.LIME_WOOL, "§aĐồng ý", 0, "§7Xác nhận " + h.cost() + " điểm"));
        h.inventory.setItem(53, item(Material.BARRIER, "§cQuay lại danh sách kỹ năng", 0, "§7Bỏ thay đổi chưa lưu"));
        if (h.skills.isEmpty()) h.inventory.setItem(22, item(Material.BARRIER, "§cChưa có kỹ năng được cấu hình", 0));
    }

    private static boolean valid(Player p, Holder h) {
        PlayerData account = PlayerDataManager.getPlayerDataCache().get(p.getUniqueId());
        return !h.closed && h.owner.equals(p.getUniqueId()) && account != null
                && account.getLastCharacterSelect() == h.characterId
                && PlayerDataManager.getCharacterData(p) == h.character
                && h.className.equals(h.character.getCLASS());
    }

    private static void leave(Player p, Holder h) {
        h.closed = true; h.pending.clear(); h.baseline.clear();
        Bukkit.getScheduler().runTask(Main.getPlugin(), () -> {
            if (!p.isOnline() || p.getOpenInventory().getTopInventory() != h.inventory) return;
            CharacterData d = PlayerDataManager.getCharacterData(p);
            if (d != null && d.getSKILLS() != null && d.getSLOTSKILL() != null)
                p.openInventory(SkillGui.createSkillGui(p, "Kỹ năng"));
            else p.closeInventory();
        });
    }

    public static void click(InventoryClickEvent event, PassiveUpdater passive) {
        if (!(event.getView().getTopInventory().getHolder() instanceof Holder h)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player p)) return;
        if (!valid(p, h)) { leave(p, h); return; }
        int slot = event.getRawSlot();
        if (slot < 0 || slot >= 54 || (event.getClick() != ClickType.LEFT && event.getClick() != ClickType.RIGHT)) return;
        if (slot >= 45 && event.getClick() != ClickType.LEFT) return;
        switch (slot) {
            case 46 -> { h.pending.clear(); h.baseline.clear(); }
            case 47 -> h.x = Math.max(h.minX, h.x-1);
            case 48 -> h.y = Math.max(h.minY, h.y-1);
            case 49 -> { h.x = h.homeX; h.y = h.homeY; }
            case 50 -> h.y = Math.min(h.maxY, h.y+1);
            case 51 -> h.x = Math.min(h.maxX, h.x+1);
            case 52 -> { if (confirm(p, h, passive)) { leave(p, h); return; } }
            case 53 -> { leave(p, h); return; }
            default -> {
                String name = h.visible.get(slot);
                if (name == null) return;
                int delta = h.pending.getOrDefault(name, 0);
                if (event.getClick() == ClickType.RIGHT) {
                    if (delta <= 1) { h.pending.remove(name); h.baseline.remove(name); }
                    else h.pending.put(name, delta-1);
                } else {
                    Skill s = h.skills.get(name);
                    String reason = requirement(h, s);
                    if (reason != null) { p.sendMessage("§c" + reason); return; }
                    if (h.cost() >= h.points()) { p.sendMessage("§cKhông đủ điểm kỹ năng."); return; }
                    if ((long)h.level(name) + delta >= s.getmaxLevel()) { p.sendMessage("§eKỹ năng đã đạt cấp tối đa."); return; }
                    h.baseline.putIfAbsent(name, h.level(name));
                    h.pending.put(name, delta+1);
                }
            }
        }
        render(p, h);
    }

    private static boolean confirm(Player p, Holder h, PassiveUpdater passive) {
        if (h.pending.isEmpty()) { p.sendMessage("§eChưa có thay đổi."); return false; }
        if (!valid(p, h) || h.cost() > h.points()) { p.sendMessage("§cDữ liệu hoặc điểm kỹ năng đã thay đổi."); return false; }
        // Validate the complete batch against current server data before any mutation.
        for (Map.Entry<String,Integer> e : h.pending.entrySet()) {
            String name = e.getKey(); Skill s = h.skills.get(name);
            if (s == null || !SkillManager.getSkillsList().contains(s) || e.getValue() <= 0
                    || h.level(name) != h.baseline.getOrDefault(name, -1)
                    || requirement(h, s) != null || (long)h.level(name)+e.getValue() > s.getmaxLevel()) {
                p.sendMessage("§cKỹ năng đã thay đổi hoặc không đủ điều kiện. Hãy hủy và thử lại.");
                return false;
            }
        }
        int cost = h.cost();
        for (Map.Entry<String,Integer> e : h.pending.entrySet())
            h.character.setSkillLevel(e.getKey(), h.level(e.getKey())+e.getValue());
        h.character.getSTATS().setSkillPoints(h.points()-cost);
        for (String name : h.pending.keySet()) {
            try { passive.apply(p, name, h.level(name)); }
            catch (RuntimeException ex) {
                Main.getPlugin().getLogger().log(java.util.logging.Level.SEVERE, "Passive update failed: " + name, ex);
                p.sendMessage("§cLỗi cập nhật nội tại, hãy liên hệ quản trị viên.");
            }
        }
        PlayerData account = PlayerDataManager.getPlayerDataCache().get(p.getUniqueId());
        PlayerDataManager.savePlayerData(account, h.characterId);
        h.pending.clear(); h.baseline.clear();
        p.sendMessage("§aĐã nâng cấp kỹ năng, sử dụng " + cost + " điểm.");
        return true;
    }
}
