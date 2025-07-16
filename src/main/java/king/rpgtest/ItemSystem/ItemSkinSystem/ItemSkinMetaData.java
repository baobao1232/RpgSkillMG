package king.rpgtest.ItemSystem.ItemSkinSystem;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemFlag;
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

        if (meta != null) {
            // Set display name và custom model data
            meta.setDisplayName(ChatColor.GOLD + name);
            meta.setCustomModelData(model);

            // Set lore nếu có
            if (lore != null && !lore.isEmpty()) {
                meta.setLore(
                        lore.stream()
                                .map(line -> ChatColor.translateAlternateColorCodes('&', line))
                                .collect(Collectors.toList())
                );
            }

            // Cách 1: Ẩn tất cả flags
            for (ItemFlag flag : ItemFlag.values()) {
                meta.addItemFlags(flag);
            }

            // Cách 2: Nếu vẫn không được, thử xóa attributes thủ công
            meta.removeAttributeModifier(Attribute.GENERIC_ATTACK_DAMAGE);
            meta.removeAttributeModifier(Attribute.GENERIC_ATTACK_SPEED);

            // Cách 3: Thêm attribute modifier với value 0 (tùy chọn)
            // meta.addAttributeModifier(Attribute.GENERIC_ATTACK_DAMAGE,
            //     new AttributeModifier("generic.attack_damage", 0, AttributeModifier.Operation.ADD_NUMBER, EquipmentSlot.HAND));

            // Cập nhật lại meta cho item
            item.setItemMeta(meta);
        }

        return item;
    }
}