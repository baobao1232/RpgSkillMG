package king.rpgtest.CombatSystem.Stats;
import java.util.Map;
/** Immutable view. Legacy totals already contain applied armor/set/passive effects. */
public record StatSnapshot(Map<StatType, Double> legacy, Map<StatType, Double> equipment,
                           Map<StatType, Double> weapon) {
    public StatSnapshot {
        legacy = Map.copyOf(legacy);
        equipment = Map.copyOf(equipment);
        weapon = Map.copyOf(weapon);
    }
    public double stored(StatType type) { return legacy.getOrDefault(type, 0.0); }
    public double appliedEquipment(StatType type) { return equipment.getOrDefault(type, 0.0); }
    public double unclassified(StatType type) { return stored(type) - appliedEquipment(type); }
    public double weaponBonus(StatType type) { return weapon.getOrDefault(type, 0.0); }
    public double combat(StatType type) { return stored(type) + weaponBonus(type); }
}
