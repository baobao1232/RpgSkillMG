package king.rpgtest.CombatSystem.Stats;
import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
/** Compatibility facade; no second writable stat store, no reapplication of existing bonuses. */
public final class StatEngine {
    private StatEngine() {}
    public static StatSnapshot snapshot(Player player) {
        CharacterData data = PlayerDataManager.getCharacterData(player);
        return snapshot(data, weaponBonuses(player));
    }
    public static StatSnapshot snapshot(CharacterData data, Map<StatType, Double> weapon) {
        Map<StatType, Double> legacy = new EnumMap<>(StatType.class);
        Map<StatType, Double> equipment = new EnumMap<>(StatType.class);
        if (data != null) {
            for (StatType type : StatType.values()) {
                legacy.put(type, type.read(data));
                equipment.put(type, (double) data.getNativeEquipmentBonus().getOrDefault(type.name(), 0));
            }
        }
        return new StatSnapshot(legacy, equipment, weapon);
    }
    public static Map<StatType, Double> weaponBonuses(Player player) {
        Map<StatType, Double> result = new EnumMap<>(StatType.class);
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item == null || !ItemManager.isWeaponItem(item) || ItemManager.isItemUnidentified(item)) return result;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return result;
        Map<String, Integer> stats = ItemManager.getWeaponStats(item);
        for (StatType type : List.of(StatType.AP, StatType.STR, StatType.DEX, StatType.DEF, StatType.ID, StatType.EVA)) {
            int upgrade = meta.getPersistentDataContainer().getOrDefault(
                new NamespacedKey(Main.getPlugin(), type.name() + "_up"), PersistentDataType.INTEGER, 0);
            result.put(type, (double) stats.getOrDefault(type.name(), 0) + upgrade);
        }
        return result;
    }
}
