package king.rpgtest.ItemSystem;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerDataManager;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SetBonusManager {
    private static final Map<UUID, Map<String, Integer>> playerSets = new HashMap<>();
    private static final Map<String, Map<Integer, Map<String, Integer>>> setBonuses = new HashMap<>();

    public static void loadSetBonuses(FileConfiguration config) {
        setBonuses.clear();
        for (String setId : config.getKeys(false)) {
            Map<Integer, Map<String, Integer>> bonusesByPiece = new HashMap<>();
            ConfigurationSection bonusSec = config.getConfigurationSection(setId + ".bonuses");
            if (bonusSec == null) continue;
            for (String countStr : bonusSec.getKeys(false)) {
                int count;
                try { count = Integer.parseInt(countStr); } catch (NumberFormatException ex) { continue; }
                if (count <= 0) continue;
                ConfigurationSection statSec = bonusSec.getConfigurationSection(countStr + ".stats");
                if (statSec == null) continue;
                Map<String, Integer> stats = new HashMap<>();
                for (String stat : statSec.getKeys(false)) {
                    String normalized = stat.toUpperCase(Locale.ROOT);
                    if (ItemManager.isValidStat(normalized) && statSec.isInt(stat)) stats.put(normalized, statSec.getInt(stat));
                }
                bonusesByPiece.put(count, stats);
            }
            setBonuses.put(setId, bonusesByPiece);
        }
    }

    public static List<String> describe(String id) {
        List<String> lore = new ArrayList<>();
        var tiers = setBonuses.get(id);
        if (tiers != null) new TreeMap<>(tiers).forEach((count, stats) -> {
            StringJoiner text = new StringJoiner(", ");
            new TreeMap<>(stats).forEach((stat, value) -> text.add("+" + value + " " + stat));
            lore.add("§7[" + count + "]: " + text);
        });
        return lore;
    }

    public static void checkAndApplySetBonuses(Player player) {
        NativeEquipmentListener.queue(player);
    }

    public static void removeSetBonuses(Player player) {
        // The native equipment ledger owns applied set bonuses.
        // Reconciliation replaces the previous remove/reapply sequence.
    }

    public static Map<String, Integer> calculateBonuses(Collection<ItemStack> equipment) {
        Map<String, Integer> counts = new HashMap<>();
        Set<UUID> instances = new HashSet<>();
        for (ItemStack item : equipment) {
            if (item == null || item.getType().isAir() || !item.hasItemMeta()) continue;
            String id = item.getItemMeta().getPersistentDataContainer().get(
                    new NamespacedKey(Main.getPlugin(), "item_set"), PersistentDataType.STRING);
            UUID instance = ItemInstance.id(item);
            if (id != null && !id.isBlank() && (instance == null || instances.add(instance))) counts.merge(id, 1, Integer::sum);
        }
        Map<String, Integer> result = new HashMap<>();
        counts.forEach((id, count) -> {
            Map<Integer, Map<String, Integer>> tiers = setBonuses.get(id);
            if (tiers != null) tiers.forEach((required, bonuses) -> {
                if (count >= required) bonuses.forEach((stat, value) -> result.merge(stat, value, Integer::sum));
            });
        });
        return result;
    }

    private static void addItemSet(ItemStack item, Map<String, Integer> equippedSets) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) return;

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        NamespacedKey key = new NamespacedKey(Main.getPlugin(), "item_set");

        if (pdc.has(key, PersistentDataType.STRING)) {
            String setId = pdc.get(key, PersistentDataType.STRING);

            // DEBUG
            Bukkit.getLogger().info("DEBUG: Found item with set ID: " + setId + " | Item: " + item.getType());

            equippedSets.put(setId, equippedSets.getOrDefault(setId, 0) + 1);
        } else {
            Bukkit.getLogger().info("DEBUG: Item " + item.getType() + " does NOT have item_set tag.");
        }
    }


    public static void updateSetLoreColorForPlayer(Player player) {
        for (ItemStack item : player.getInventory().getArmorContents()) {
            updateSetLoreColor(player, item);
        }
        updateSetLoreColor(player, player.getInventory().getItemInMainHand());
        updateSetLoreColor(player, player.getInventory().getItemInOffHand());
    }

    public static void updateSetLoreColor(Player player, ItemStack item) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) return;

        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasLore()) return;

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        NamespacedKey key = new NamespacedKey(Main.getPlugin(), "item_set");
        if (!pdc.has(key, PersistentDataType.STRING)) return;

        String setId = pdc.get(key, PersistentDataType.STRING);
        if (setId == null) return;

        // ⚠️ Cộng thêm item hiện tại vào số lượng đang mặc
        int equippedCount = countEquippedItems(player, setId);

        List<String> updatedLore = new ArrayList<>();
        Pattern pattern = Pattern.compile("^(.*?)(§[a-f0-9])?\\[(\\d+)]:(.*)$");

        for (String line : meta.getLore()) {
            Matcher matcher = pattern.matcher(line);
            if (matcher.matches()) {
                String prefix = matcher.group(1);
                int requiredPieces = Integer.parseInt(matcher.group(3));
                String bonusText = matcher.group(4);
                ChatColor newColor = equippedCount >= requiredPieces ? ChatColor.GREEN : ChatColor.GRAY;
                line = prefix + newColor + "[" + requiredPieces + "]:" + bonusText;
            }
            updatedLore.add(line);
        }

        meta.setLore(updatedLore);
        item.setItemMeta(meta);
    }

    public static void resetSetLoreColor(ItemStack item) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) return;

        ItemMeta meta = item.getItemMeta();
        if (meta == null || !meta.hasLore()) return;

        List<String> updatedLore = new ArrayList<>();
        Pattern pattern = Pattern.compile("^(.*?)(§a|§7)?\\[(\\d+)]:(.*)$");

        for (String line : meta.getLore()) {
            Matcher matcher = pattern.matcher(line);
            if (matcher.matches()) {
                String prefix = matcher.group(1);
                int required = Integer.parseInt(matcher.group(3));
                String bonusText = matcher.group(4);
                line = prefix + ChatColor.GRAY + "[" + required + "]:" + bonusText;
            }
            updatedLore.add(line);
        }

        meta.setLore(updatedLore);
        item.setItemMeta(meta);
    }

    private static int countEquippedItems(Player player, String setId) {
        int count = 0;
        for (ItemStack item : player.getInventory().getArmorContents()) {
            if (isItemInSet(item, setId) && NativeEquipmentListener.canUse(player,item)) count++;
        }
        if (isItemInSet(player.getInventory().getItemInMainHand(), setId) && NativeEquipmentListener.canUse(player,player.getInventory().getItemInMainHand())) count++;
        if (isItemInSet(player.getInventory().getItemInOffHand(), setId) && NativeEquipmentListener.canUse(player,player.getInventory().getItemInOffHand())) count++;
        return count;
    }


    private static boolean isItemInSet(ItemStack item, String setId) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) return false;
        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        NamespacedKey key = new NamespacedKey(Main.getPlugin(), "item_set");
        return pdc.has(key, PersistentDataType.STRING) && setId.equals(pdc.get(key, PersistentDataType.STRING));
    }

}
