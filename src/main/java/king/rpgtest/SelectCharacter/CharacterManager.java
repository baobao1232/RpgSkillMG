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
import java.util.UUID;

public class CharacterManager {
    public static final String SELECT_GUI_TITLE = ChatColor.GOLD + "Select Your Character";
    private static final int MAX_CHARACTERS = 5;

    public static void openCharacterGUI(Player player) {
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());
        if (playerData == null) return;

        Inventory gui = Bukkit.createInventory(null, 9, SELECT_GUI_TITLE);
        int lastCharacterId = playerData.getLastCharacterSelect();

        int slot = 0;
        for (Map.Entry<Integer, CharacterData> entry : playerData.getCharacters().entrySet()) {
            boolean isSelected = entry.getKey() == lastCharacterId;
            CharacterData character = entry.getValue();
            ItemStack characterItem = getCharacterItem(player, character, isSelected);
            gui.setItem(slot++, characterItem);
        }

        if (playerData.getCharacters().size() < MAX_CHARACTERS) {
            ItemStack createItem = new ItemStack(Material.NETHER_STAR);
            ItemMeta meta = createItem.getItemMeta();
            meta.setDisplayName(ChatColor.GREEN + "Create New Character");
            createItem.setItemMeta(meta);
            gui.setItem(8, createItem);
        }

        player.openInventory(gui);
    }

    /**
     * Tạo item đại diện cho từng nhân vật trong GUI.
     */
    private static ItemStack getCharacterItem(Player player, CharacterData character, boolean isSelected) {
        ItemStack characterItem = isSelected ? new ItemStack(Material.BARRIER) : new ItemStack(Material.PLAYER_HEAD);
        ItemMeta meta = characterItem.getItemMeta();

        if (!isSelected && characterItem.getType() == Material.PLAYER_HEAD) {
            SkullMeta skullMeta = (SkullMeta) meta;
            skullMeta.setOwningPlayer(Bukkit.getOfflinePlayer(player.getUniqueId())); // 🟢 Sử dụng UUID của người chơi thay vì tên nhân vật
            characterItem.setItemMeta(skullMeta);
        }

        // 🛡️ Tạo thanh HP, MP, EXP
        String healthBar = getProgressBar(character.getCURRENTHP(), character.getMAXHP(), 10, "❤", ChatColor.RED);
        String manaBar = getProgressBar(character.getCURRENTMP(), character.getMAXMP(), 10, "✦", ChatColor.BLUE);
        String expBar = getProgressBar(character.getEXP(), character.getEXP_REQUIRED_FOR_NEXT_LEVEL(), 10, "★", ChatColor.YELLOW);

        // 📍 Vị trí của nhân vật
        String location = ChatColor.GRAY + "Location: " +
                ChatColor.WHITE + character.getLocation().getBlockX() + ", " +
                character.getLocation().getBlockY() + ", " +
                character.getLocation().getBlockZ();

        // 📌 Thêm hướng dẫn thao tác
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.YELLOW + "Class: " + character.getCLASS());
        lore.add(ChatColor.GREEN + "Level: " + character.getLEVEL());
        lore.add(healthBar);
        lore.add(manaBar);
        lore.add(expBar);
        lore.add(location);
        lore.add(ChatColor.GRAY + "---------------------");
        lore.add(ChatColor.YELLOW + "◽ Left Click: " + ChatColor.WHITE + "Chọn nhân vật");
        lore.add(ChatColor.RED + "◾ Shift + Right Click: " + ChatColor.DARK_RED + "Xóa nhân vật");

        meta.setDisplayName(ChatColor.AQUA + character.getNAME());
        meta.setLore(lore);

        if (isSelected) {
            meta.addEnchant(Enchantment.LUCK, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }

        characterItem.setItemMeta(meta);
        return characterItem;
    }

    /**
     * Tạo thanh trạng thái dạng progress bar
     */
    private static String getProgressBar(int current, int max, int totalBars, String symbol, ChatColor color) {
        if (max <= 0 || current < 0) {
            return ChatColor.GRAY + "N/A";
        }

        int filledBars = Math.max(0, Math.min(totalBars, (int) ((double) current / max * totalBars)));
        int emptyBars = totalBars - filledBars;

        return color + symbol.repeat(filledBars) + ChatColor.GRAY + symbol.repeat(emptyBars) +
                ChatColor.WHITE + " [" + current + "/" + max + "]";
    }

}
