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
        for (String setId : config.getKeys(false)) {
            Map<Integer, Map<String, Integer>> bonusesByPiece = new HashMap<>();
            ConfigurationSection bonusSec = config.getConfigurationSection(setId + ".bonuses");
            for (String countStr : bonusSec.getKeys(false)) {
                int count = Integer.parseInt(countStr);
                ConfigurationSection statSec = bonusSec.getConfigurationSection(countStr + ".stats");
                Map<String, Integer> stats = new HashMap<>();
                for (String stat : statSec.getKeys(false)) {
                    stats.put(stat.toUpperCase(), statSec.getInt(stat));
                }
                bonusesByPiece.put(count, stats);
            }
            setBonuses.put(setId, bonusesByPiece);
        }
    }

    public static void checkAndApplySetBonuses(Player player) {
        UUID uuid = player.getUniqueId();
        Map<String, Integer> equippedSets = new HashMap<>();

        for (ItemStack item : player.getInventory().getArmorContents()) {
            addItemSet(item, equippedSets);
        }

        addItemSet(player.getInventory().getItemInMainHand(), equippedSets);
        addItemSet(player.getInventory().getItemInOffHand(), equippedSets);

        removeSetBonuses(player); // Xóa bonus cũ nếu có

        for (Map.Entry<String, Integer> entry : equippedSets.entrySet()) {
            String setId = entry.getKey();
            int count = entry.getValue();

            Bukkit.getLogger().info("DEBUG: Processing set ID: " + setId + ", Count: " + count);

            Map<Integer, Map<String, Integer>> bonusLevels = setBonuses.get(setId);
            if (bonusLevels != null) {
                for (Map.Entry<Integer, Map<String, Integer>> level : bonusLevels.entrySet()) {
                    int requiredCount = level.getKey();
                    if (count >= requiredCount) {
                        Bukkit.getLogger().info("DEBUG: ✅ Applying bonus for set '" + setId + "' (pieces >= " + requiredCount + ")");

                        for (Map.Entry<String, Integer> statBonus : level.getValue().entrySet()) {
                            String stat = statBonus.getKey();
                            int value = statBonus.getValue();
                            Bukkit.getLogger().info("DEBUG:  -> Gained +" + value + " " + stat);
                            PlayerDataManager.modifyStat(uuid, stat, value, true);
                        }
                    }
                }
            } else {
                Bukkit.getLogger().info("DEBUG: ⚠️ No bonus config found for set: " + setId);
            }
        }


        playerSets.put(uuid, equippedSets);
    }

    public static void removeSetBonuses(Player player) {
        UUID uuid = player.getUniqueId();
        Map<String, Integer> lastSets = playerSets.get(uuid);
        if (lastSets == null) return;

        for (Map.Entry<String, Integer> entry : lastSets.entrySet()) {
            String setId = entry.getKey();
            int count = entry.getValue();

            Map<Integer, Map<String, Integer>> bonusLevels = setBonuses.get(setId);
            if (bonusLevels != null) {
                for (Map.Entry<Integer, Map<String, Integer>> level : bonusLevels.entrySet()) {
                    if (count >= level.getKey()) {
                        for (Map.Entry<String, Integer> statBonus : level.getValue().entrySet()) {
                            PlayerDataManager.modifyStat(uuid, statBonus.getKey(), -statBonus.getValue(), true);
                        }
                    }
                }
            }
        }

        playerSets.remove(uuid);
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
            if (isItemInSet(item, setId)) count++;
        }
        if (isItemInSet(player.getInventory().getItemInMainHand(), setId)) count++;
        if (isItemInSet(player.getInventory().getItemInOffHand(), setId)) count++;
        return count;
    }


    private static boolean isItemInSet(ItemStack item, String setId) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) return false;
        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        NamespacedKey key = new NamespacedKey(Main.getPlugin(), "item_set");
        return pdc.has(key, PersistentDataType.STRING) && setId.equals(pdc.get(key, PersistentDataType.STRING));
    }

}
