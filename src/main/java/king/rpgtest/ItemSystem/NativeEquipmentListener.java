package king.rpgtest.ItemSystem;

import io.papermc.paper.event.entity.EntityEquipmentChangedEvent;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerData.Stats;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

/** Paper-native equipment reconciliation. Never assumes event oldItem is an applied bonus. */
public final class NativeEquipmentListener implements Listener {
    private static final Set<UUID> QUEUED = new HashSet<>();
    private static final List<EquipmentSlot> ARMOR = List.of(
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
    private static final Set<String> SUPPORTED = Set.of("HP","MP","STR","DEX","AP","DEF","SPD","XPBONUS",
            "ATKSPD","ID","BA","EVA","CDR","HPREGEN","MPREGEN","FIRE","POISON","WILTED","ICE");

    @EventHandler
    public void onEquipmentChanged(EntityEquipmentChangedEvent event) {
        if (event.getEntity() instanceof Player player) queue(player);
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) { queue(event.getPlayer()); }

    public static void queue(Player player) {
        if (player == null || !Main.getPlugin().isEnabled()) return;
        UUID id = player.getUniqueId();
        if (!QUEUED.add(id)) return;
        Bukkit.getScheduler().runTask(Main.getPlugin(), () -> {
            QUEUED.remove(id);
            if (player.isOnline() && !player.isDead()) reconcile(player);
        });
    }

    private static boolean empty(ItemStack item) { return item == null || item.getType().isAir(); }

    private static String rejection(Player player, CharacterData data, ItemStack item, boolean armor) {
        if (empty(item) || !item.hasItemMeta()) return null;
        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        if (ItemManager.isItemUnidentified(item)) return "Vật phẩm chưa giám định.";
        if (ItemManager.isDurabilityLow(player, item)) return "Độ bền quá thấp.";
        String required = pdc.get(new NamespacedKey(Main.getPlugin(), "class_required"), PersistentDataType.STRING);
        if (required != null && !required.isBlank() && Arrays.stream(required.split(","))
                .map(String::trim).noneMatch(c -> c.equalsIgnoreCase(data.getCLASS())))
            return "Trang bị không phù hợp nghề nghiệp.";
        int level = pdc.getOrDefault(new NamespacedKey(Main.getPlugin(), "level_required"), PersistentDataType.INTEGER, 0);
        if (data.getLEVEL() < level) return "Không đủ cấp độ.";
        for (String key : List.of("STR","DEF","DEX","AP","MP")) {
            int need = pdc.getOrDefault(new NamespacedKey(Main.getPlugin(), "required_" + key.toLowerCase(Locale.ROOT)), PersistentDataType.INTEGER, 0);
            // Do not allow an item to qualify using its own currently applied bonus.
            int actual = (int) stat(data, key);
            if (armor) actual -= data.getNativeEquipmentBonus().getOrDefault(key, 0);
            if (need > 0 && actual < need) return "Không đủ chỉ số " + key + ".";
        }
        return null;
    }

    public static void returnItem(Player player, ItemStack item) {
        if (empty(item)) return;
        for (ItemStack overflow : player.getInventory().addItem(item.clone()).values()) {
            org.bukkit.entity.Item dropped = player.getWorld().dropItem(player.getLocation(), overflow);
            dropped.setOwner(player.getUniqueId());
        }
    }

    public static void reconcile(Player player) {
        CharacterData data = PlayerDataManager.getCharacterData(player);
        if (data == null || data.getSTATS() == null || data.getELEMENTS() == null) return;
        Map<String, Integer> previous = data.getNativeEquipmentBonus();
        Map<String, Integer> desired = new HashMap<>();
        List<ItemStack> eligible = new ArrayList<>();
        for (EquipmentSlot slot : ARMOR) {
            ItemStack item = player.getInventory().getItem(slot);
            if (empty(item)) continue;
            String reason = rejection(player, data, item, true);
            if (reason != null) {
                player.getInventory().setItem(slot, new ItemStack(Material.AIR));
                SetBonusManager.resetSetLoreColor(item);
                returnItem(player, item);
                player.sendMessage("§c" + reason);
                continue;
            }
            eligible.add(item);
            if (ItemManager.isArmor(item)) {
                for (String key : ItemManager.VALID_STATS) {
                    if (!SUPPORTED.contains(key)) continue;
                    int value = ItemManager.getStatFromItem(item, key) + ItemManager.getStatFromItem(item, key + "_UP");
                    if (value != 0) desired.merge(key, value, Integer::sum);
                }
            }
        }
        // Weapon base damage is still handled by DamageSystem, not added a second time.
        for (EquipmentSlot slot : List.of(EquipmentSlot.HAND, EquipmentSlot.OFF_HAND)) {
            ItemStack item = player.getInventory().getItem(slot);
            if (!empty(item) && rejection(player, data, item, false) == null) eligible.add(item);
        }
        SetBonusManager.calculateBonuses(eligible).forEach((key, val) -> {
            if (SUPPORTED.contains(key)) desired.merge(key, val, Integer::sum);
        });
        Set<String> keys = new HashSet<>(previous.keySet()); keys.addAll(desired.keySet());
        boolean changed = false;
        for (String key : keys) {
            if (!SUPPORTED.contains(key)) continue;
            int old = previous.getOrDefault(key, 0), delta = desired.getOrDefault(key, 0) - old;
            if (delta == 0) continue;
            double before = stat(data, key);
            PlayerDataManager.modifyStat(player.getUniqueId(), key, Math.abs(delta), delta > 0);
            int actual = (int)Math.round(stat(data, key) - before);
            int applied = old + actual;
            if (applied == 0) previous.remove(key); else previous.put(key, applied);
            changed |= actual != 0;
        }
        if (changed) SetBonusManager.updateSetLoreColorForPlayer(player);
    }

    private static double stat(CharacterData d, String key) {
        Stats s = d.getSTATS();
        return switch (key) {
            case "HP" -> s.getHP(); case "MP" -> s.getMP(); case "STR" -> s.getSTR();
            case "DEX" -> s.getDEX(); case "AP" -> s.getAP(); case "DEF" -> s.getDEF();
            case "SPD" -> s.getSPD(); case "XPBONUS" -> s.getXPBONUS(); case "ATKSPD" -> s.getATKSPD();
            case "ID" -> s.getID(); case "BA" -> s.getBA(); case "EVA" -> s.getEVA(); case "CDR" -> s.getCDR();
            case "HPREGEN" -> s.getHpRegen(); case "MPREGEN" -> s.getMpRegen();
            default -> d.getELEMENTS().getOrDefault(key, 0);
        };
    }
}
