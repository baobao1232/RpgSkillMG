package king.rpgtest.ItemSystem.ItemSkinSystem;

import king.rpgtest.Main;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ItemSkinGui {
    private final JavaPlugin plugin;
    private final ItemSkinManager skinManager;
    private final SkinLibrary skinLibrary;
    private final Map<UUID, ItemStack> playerWeaponCache;
    public static final String WEAPON_SKIN_GUI_TITLE = "Weapon Skins";
    public static final String OWNED_SKIN_GUI_TITLE = "Owned Skins";
    private static final NamespacedKey SKIN_ID_KEY = new NamespacedKey("rpgtest", "skin_id");

    public ItemSkinGui(JavaPlugin plugin, ItemSkinManager skinManager, SkinLibrary skinLibrary, Map<UUID, ItemStack> playerWeaponCache) {
        this.plugin = plugin;
        this.skinManager = skinManager;
        this.skinLibrary = skinLibrary;
        this.playerWeaponCache = playerWeaponCache;
    }

    public ItemStack hideItemFlags(ItemStack item) {
        ItemStack clonedItem = item.clone();
        ItemMeta meta = clonedItem.getItemMeta();
        if (meta != null) {
            AttributeModifier zeroAttribute = new AttributeModifier("generic.maxHealth", 0.0, AttributeModifier.Operation.ADD_NUMBER);
            meta.addAttributeModifier(Attribute.MAX_HEALTH, zeroAttribute);
            for (ItemFlag flag : ItemFlag.values()) {
                meta.addItemFlags(flag);
            }
            clonedItem.setItemMeta(meta);
        }
        return clonedItem;
    }

    public void openWeaponSkinGui(Player player, ItemStack weapon, int sourceSlot) {
        if (weapon == null || weapon.getAmount() != 1 || !weapon.equals(player.getInventory().getItem(sourceSlot))) return;
        Inventory skinInventory = Bukkit.createInventory(player, 27, WEAPON_SKIN_GUI_TITLE);

        skinInventory.setItem(4, weapon.clone());

        UUID uuid = player.getUniqueId();
        ItemSkinData data = skinManager.get(uuid);
        if (data == null || data.skins == null) return;
        List<String> ownedSkins = data.skins;

        int index = 9;
        for (String skinId : ownedSkins) {
            ItemSkinMetaData skin = skinLibrary.get(skinId);
            if (skin != null && index != 4 && index < 27) {
                ItemStack skinItem = skin.toItemStack();
                ItemMeta meta = skinItem.getItemMeta();
                if (meta != null) {
                    meta.getPersistentDataContainer().set(SKIN_ID_KEY, PersistentDataType.STRING, skinId);
                    skinItem.setItemMeta(meta);
                }
                skinInventory.setItem(index++, hideItemFlags(skinItem));
            }
        }

        player.getInventory().setItem(sourceSlot, null);
        player.openInventory(skinInventory);
    }

    public void openOwnedSkinGui(Player player) {
        Inventory skinInventory = Bukkit.createInventory(player, 27, OWNED_SKIN_GUI_TITLE);

        UUID uuid = player.getUniqueId();
        ItemSkinData data = skinManager.get(uuid);
        if (data == null || data.skins == null || data.skins.isEmpty()) {
            player.sendMessage("§cBạn chưa sở hữu skin nào!");
            return;
        }

        int index = 0;
        for (String skinId : data.skins) {
            ItemSkinMetaData skinMeta = skinLibrary.get(skinId);
            if (skinMeta != null && index < 27) {
                ItemStack skinItem = skinMeta.toItemStack();
                ItemMeta meta = skinItem.getItemMeta();
                if (meta != null) {
                    meta.getPersistentDataContainer().set(SKIN_ID_KEY, PersistentDataType.STRING, skinId);
                    skinItem.setItemMeta(meta);
                }
                skinInventory.setItem(index++, hideItemFlags(skinItem));
            }
        }

        if (data.skins.size() > 27) {
            player.sendMessage("§eBạn có quá nhiều skin! Chỉ hiển thị 27 skin đầu tiên.");
        }

        Bukkit.getScheduler().runTask(plugin, () -> player.openInventory(skinInventory));
    }
}