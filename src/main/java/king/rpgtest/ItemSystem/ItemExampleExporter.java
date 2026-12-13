package king.rpgtest.ItemSystem;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** Export examples once; existing customized item files are never replaced. */
public final class ItemExampleExporter {
    private ItemExampleExporter() {}
    private static final String[] RESOURCES = {
        "items/examples/weapons/example_sword.yml",
        "items/examples/weapons/example_tank_sword.yml",
        "items/examples/weapons/example_shield.yml",
        "items/examples/weapons/example_staff.yml",
        "items/examples/weapons/example_healer_staff.yml",
        "items/examples/weapons/example_curse_staff.yml",
        "items/examples/weapons/example_bow.yml",
        "items/examples/weapons/example_crossbow.yml",
        "items/examples/weapons/example_axe.yml",
        "items/examples/weapons/example_newbie_sword.yml",
        "items/examples/armor/example_helmet.yml",
        "items/examples/armor/example_chestplate.yml",
        "items/examples/armor/example_leggings.yml",
        "items/examples/armor/example_boots.yml",
        "items/examples/accessories/example_ring.yml",
        "items/examples/accessories/example_necklace.yml",
        "items/examples/accessories/example_bracelet.yml",
        "items/examples/sets/example_guardian_helmet.yml",
        "items/examples/sets/example_guardian_chestplate.yml",
        "items/examples/sets/example_guardian_leggings.yml",
        "items/examples/sets/example_guardian_boots.yml",
        "items/examples/utility/example_hp_potion.yml",
        "items/examples/utility/example_mana_potion.yml",
        "items/examples/utility/example_repair.yml",
        "items/examples/utility/example_protection.yml",
        "items/examples/utility/example_upgrade_chance.yml",
        "items/examples/utility/example_reset_skill.yml",
        "items/examples/utility/example_reset_points.yml",
        "items/examples/utility/example_rune.yml",
        "items/examples/utility/example_material.yml",
        "items/examples/utility/example_skill_book.yml",
        "drops/mobsDrop.yml"
    };
    public static void exportMissing(JavaPlugin plugin) {
        int count = 0;
        for (String resource : RESOURCES) {
            if (!new File(plugin.getDataFolder(), resource).exists()) {
                try { plugin.saveResource(resource, false); count++; }
                catch (IllegalArgumentException e) { plugin.getLogger().warning("Missing sample: " + resource); }
            }
        }
        File sets = new File(plugin.getDataFolder(), "itemsets.yml");
        if (sets.exists()) {
            try {
                YamlConfiguration current = new YamlConfiguration();
                current.load(sets);
                if (!current.contains("sample_guardian")) {
                    // Append a separate top-level set without rewriting existing comments or values.
                    String existing = java.nio.file.Files.readString(sets.toPath(), StandardCharsets.UTF_8);
                    if (existing.trim().equals("{}") || current.getKeys(false).isEmpty()) {
                        plugin.saveResource("itemsets.yml", true);
                    } else {
                        current.set("sample_guardian.bonuses.2.stats.DEF", 3);
                        current.set("sample_guardian.bonuses.4.stats.HP", 2);
                        current.save(sets);
                    }
                }
            } catch (IOException | org.bukkit.configuration.InvalidConfigurationException e) {
                plugin.getLogger().warning("Cannot add sample set: " + e.getMessage());
            }
        }
        plugin.getLogger().info("Item examples: " + count + " new sample files.");
    }
}
