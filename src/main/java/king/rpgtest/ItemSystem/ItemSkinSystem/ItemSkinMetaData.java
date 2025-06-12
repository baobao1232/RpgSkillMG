package king.rpgtest.ItemSystem.ItemSkinSystem;

import net.md_5.bungee.api.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.stream.Collectors;

public class ItemSkinMetaData {
    public String id;
    public String name;
    public Material material;
    public int model;
    public List<String> lore;

    public ItemStack toItemStack() {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName(ChatColor.GOLD + name);
        meta.setCustomModelData(model);

        if (lore != null && !lore.isEmpty()) {
            meta.setLore(
                    lore.stream()
                            .map(line -> ChatColor.translateAlternateColorCodes('&', line))
                            .collect(Collectors.toList())
            );
        }

        item.setItemMeta(meta);
        return item;
    }
}
