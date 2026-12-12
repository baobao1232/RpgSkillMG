package king.rpgtest.SelectCharacter;

import king.rpgtest.PlayerData.*;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CharacterManager {

    public static final String SELECT_GUI_TITLE = ChatColor.GOLD + "Select Your Character";

    public static void openCharacterGUI(Player player) {
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        if (playerData == null) return;

        Inventory gui = Bukkit.createInventory(null, 9, SELECT_GUI_TITLE);
        int maxSlots = gui.getSize(); // ✅ 9 slot

        int unlockedSlots = Math.min(playerData.getUnlockedSlots(), maxSlots);
        int lastCharacterId = playerData.getLastCharacterSelect();

        // ===== SLOT ĐÃ TẠO NHÂN VẬT =====
        for (Map.Entry<Integer, CharacterData> entry : playerData.getCharacters().entrySet()) {
            int slotIndex = entry.getKey() - 1;
            if (slotIndex < 0 || slotIndex >= maxSlots || entry.getValue() == null) continue;

            boolean isSelected = entry.getKey() == lastCharacterId;
            ItemStack characterItem = getCharacterItem(player, entry.getValue(), isSelected);
            gui.setItem(slotIndex, characterItem);
        }

        // ===== SLOT ĐÃ MỞ NHƯNG CHƯA TẠO =====
        for (int i = 1; i <= unlockedSlots; i++) {
            if (playerData.getCharacters().containsKey(i)) continue;
            if (i > maxSlots) break;

            ItemStack emptySlot = new ItemStack(Material.NETHER_STAR);
            ItemMeta meta = emptySlot.getItemMeta();

            meta.setDisplayName(ChatColor.GREEN + "➕ Create Character (Slot " + i + ")");
            meta.setLore(List.of(
                    ChatColor.GRAY + "Slot đã được mở",
                    ChatColor.YELLOW + "Click để tạo nhân vật"
            ));

            emptySlot.setItemMeta(meta);
            gui.setItem(i - 1, emptySlot);
        }

        // ===== SLOT CHƯA MỞ (LOCKED) =====
        for (int i = unlockedSlots + 1; i <= maxSlots; i++) {
            ItemStack lockedItem = new ItemStack(Material.PAPER);
            ItemMeta meta = lockedItem.getItemMeta();

            meta.setDisplayName(ChatColor.RED + "🔒 Slot " + i + " (Locked)");
            meta.setCustomModelData(123);

            int cost = getSlotPointCost(i);

            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.GRAY + "Slot nhân vật chưa được mở");
            lore.add("");
            lore.add(ChatColor.YELLOW + "💰 Giá mở slot:");
            lore.add(ChatColor.GOLD + "➤ " + cost + " Point");
            lore.add("");
            lore.add(ChatColor.GRAY + "Click để mở slot");

            meta.setLore(lore);
            lockedItem.setItemMeta(meta);

            gui.setItem(i - 1, lockedItem);
        }

        player.openInventory(gui);
    }

    // =================================================

    private static ItemStack getCharacterItem(Player player, CharacterData character, boolean isSelected) {
        ItemStack item = isSelected ? new ItemStack(Material.BARRIER) : new ItemStack(Material.PLAYER_HEAD);
        ItemMeta meta = item.getItemMeta();

        if (!isSelected && meta instanceof SkullMeta skullMeta) {
            skullMeta.setOwningPlayer(Bukkit.getOfflinePlayer(player.getUniqueId()));
            item.setItemMeta(skullMeta);
        }

        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.YELLOW + "Class: " + character.getCLASS());
        lore.add(ChatColor.GREEN + "Level: " + character.getLEVEL());
        lore.add(getProgressBar(character.getCURRENTHP(), character.getMAXHP(), 10, "❤", ChatColor.RED));
        lore.add(getProgressBar(character.getCURRENTMP(), character.getMAXMP(), 10, "✦", ChatColor.BLUE));
        lore.add(getProgressBar(character.getEXP(), character.getEXP_REQUIRED_FOR_NEXT_LEVEL(), 10, "★", ChatColor.YELLOW));
        lore.add(ChatColor.GRAY + "---------------------");
        lore.add(ChatColor.YELLOW + "◽ Left Click: Chọn");
        lore.add(ChatColor.RED + "◾ Shift + Right Click: Xóa");

        meta.setDisplayName(ChatColor.AQUA + character.getNAME());
        meta.setLore(lore);

        if (isSelected) {
            meta.addEnchant(Enchantment.LUCK_OF_THE_SEA, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }

        item.setItemMeta(meta);
        return item;
    }

    private static String getProgressBar(int current, int max, int totalBars, String symbol, ChatColor color) {
        if (max <= 0) return ChatColor.GRAY + "N/A";

        int filled = Math.max(0, Math.min(totalBars, (int) ((double) current / max * totalBars)));
        return color + symbol.repeat(filled)
                + ChatColor.GRAY + symbol.repeat(totalBars - filled)
                + ChatColor.WHITE + " [" + current + "/" + max + "]";
    }

    public static int getSlotPointCost(int slotIndex) {
        return slotIndex * 10;
    }
}
