package king.rpgtest.ItemSystem.ItemSkinSystem;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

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

    public void openWeaponSkinGui(Player player, ItemStack weapon) {
        Inventory skinInventory = Bukkit.createInventory(player, 27, GUI_TITLE);

        // Hiển thị weapon ở giữa hàng đầu tiên
        skinInventory.setItem(4, weapon.clone());

        UUID uuid = player.getUniqueId();
        ItemSkinData data = skinManager.get(uuid);
        List<String> ownedSkins = data.skins;

        // Hiển thị skin player sở hữu từ skinLibrary
        int index = 9; // Hàng thứ hai
        for (String skinId : ownedSkins) {
            ItemSkinMetaData skin = skinLibrary.get(skinId);
            if (skin != null && index != 4 && index < 27) {
                skinInventory.setItem(index++, skin.toItemStack());
            }
        }

        // Lưu weapon tạm thời
        playerWeaponCache.put(uuid, weapon.clone());
        player.getInventory().removeItem(weapon);
        player.openInventory(skinInventory);
    }
}
