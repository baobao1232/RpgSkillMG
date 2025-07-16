package king.rpgtest.ItemSystem.ItemSkinSystem;

import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ItemSkinGui {

    private final ItemSkinManager skinManager;
    private final Map<String, ItemSkinMetaData> skinLibrary;
    private final Map<UUID, ItemStack> playerWeaponCache;

    public static final String GUI_TITLE = "Weapon Skins";

    public ItemSkinGui(ItemSkinManager skinManager,
                       Map<String, ItemSkinMetaData> skinLibrary,
                       Map<UUID, ItemStack> playerWeaponCache) {
        this.skinManager = skinManager;
        this.skinLibrary = skinLibrary;
        this.playerWeaponCache = playerWeaponCache;
    }

    // Helper method để ẩn tất cả flags của item
    public ItemStack hideItemFlags(ItemStack item) {
        // Clone item để tránh thay đổi item gốc
        ItemStack clonedItem = item.clone();
        ItemMeta meta = clonedItem.getItemMeta();

        if (meta != null) {
            // Thêm một attribute với giá trị là 0
            AttributeModifier zeroAttribute = new AttributeModifier("generic.maxHealth", 0.0, AttributeModifier.Operation.ADD_NUMBER);
            meta.addAttributeModifier(Attribute.GENERIC_MAX_HEALTH, zeroAttribute);

            // Ẩn tất cả các flags
            for (ItemFlag flag : ItemFlag.values()) {
                meta.addItemFlags(flag);
            }

            // Cập nhật lại ItemMeta
            clonedItem.setItemMeta(meta);
        }

        return clonedItem;
    }

    public void openWeaponSkinGui(Player player, ItemStack weapon) {
        Inventory skinInventory = Bukkit.createInventory(player, 27, GUI_TITLE);

        // Hiển thị weapon ở giữa hàng đầu tiên với flags ẩn
        skinInventory.setItem(4, hideItemFlags(weapon));

        UUID uuid = player.getUniqueId();
        ItemSkinData data = skinManager.get(uuid);
        List<String> ownedSkins = data.skins;

        // Hiển thị skin player sở hữu từ skinLibrary
        int index = 9; // Hàng thứ hai
        for (String skinId : ownedSkins) {
            ItemSkinMetaData skin = skinLibrary.get(skinId);
            if (skin != null && index != 4 && index < 27) {
                ItemStack skinItem = skin.toItemStack();
                skinInventory.setItem(index++, hideItemFlags(skinItem));
            }
        }

        // Lưu weapon tạm thời
        playerWeaponCache.put(uuid, weapon.clone());
        player.getInventory().removeItem(weapon);
        player.openInventory(skinInventory);
    }

    public void openOwnedSkinGui(Player player) {
        Inventory skinInventory = Bukkit.createInventory(player, 27, GUI_TITLE);

        UUID uuid = player.getUniqueId();
        ItemSkinData data = skinManager.get(uuid);
        List<String> ownedSkins = data.skins;

        // Hiển thị tất cả skin người chơi đã sở hữu
        int index = 0;
        for (String skinId : ownedSkins) {
            ItemSkinMetaData skinMeta = skinLibrary.get(skinId);
            if (skinMeta != null && index < 27) {
                // Thêm skin vào GUI với flags ẩn
                ItemStack skinItem = skinMeta.toItemStack();
                skinInventory.setItem(index++, hideItemFlags(skinItem));
            }
        }

        // Mở GUI cho người chơi
        player.openInventory(skinInventory);
    }
}