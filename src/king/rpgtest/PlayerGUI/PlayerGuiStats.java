package king.rpgtest.PlayerGUI;

import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PlayerGuiStats {

    public static void openStatsGUI(Player player, Player targetPlayer) {
        // Lấy dữ liệu của người chơi từ cache
        UUID targetUUID = targetPlayer.getUniqueId();
        if (PlayerDataManager.getPlayerDataCache().containsKey(targetUUID)) {
            PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(targetUUID);

            // Tạo tiêu đề GUI với thông tin về tổng điểm
            String title = "Stats: " + targetPlayer.getName() + "(Lv: " + playerData.getLEVEL() + ")";

            // Tạo GUI
            Inventory gui = Bukkit.createInventory(player, 54, title);

            // Thêm item cho GUI
            List<String> strengthLore = new ArrayList<>();
            strengthLore.add("Lore cho sức mạnh");
            addStatItem(gui, Material.PAPER, "Sức Mạnh", playerData.getStats().getSTR(), playerData.getStats().gettotalPoints(), 13, strengthLore);

            List<String> defenseLore = new ArrayList<>();
            defenseLore.add("Lore cho sức mạnh");
            addStatItem(gui, Material.PAPER, "Phòng Thủ", playerData.getStats().getDEF(), playerData.getStats().gettotalPoints(), 22, defenseLore);

            List<String> dexLore = new ArrayList<>();
            dexLore.add("Lore cho sức mạnh");
            addStatItem(gui, Material.PAPER, "Nhanh Nhẹn", playerData.getStats().getDEX(), playerData.getStats().gettotalPoints(), 15, dexLore);

            List<String> magicLore = new ArrayList<>();
            magicLore.add("Lore cho sức mạnh");
            addStatItem(gui, Material.PAPER, "Phép Thuật", playerData.getStats().getAP(), playerData.getStats().gettotalPoints(), 14, magicLore);

            List<String> hpLore = new ArrayList<>();
            hpLore.add("Lore cho sức mạnh");
            addStatItem(gui, Material.PAPER, "Máu", playerData.getStats().getHP(), playerData.getStats().gettotalPoints(), 23, hpLore);

            List<String> manaLore = new ArrayList<>();
            manaLore.add("Lore cho sức mạnh");
            addStatItem(gui, Material.PAPER, "Mana", playerData.getStats().getMP(), playerData.getStats().gettotalPoints(), 24, manaLore);

            List<String> speedLore = new ArrayList<>();
            speedLore.add("Lore cho sức mạnh");
            addStatItem(gui, Material.PAPER, "Tốc Độ", playerData.getStats().getSPD(), playerData.getStats().gettotalPoints(), 32, speedLore);

            //
            addEquippedItems(gui, targetPlayer);

            /// Thêm item "Chấp nhận" vào slot cuối cùng
            ItemStack acceptItem = new ItemStack(Material.EMERALD_BLOCK);
            ItemMeta acceptMeta = acceptItem.getItemMeta();
            if (acceptMeta != null) {
                acceptMeta.setDisplayName("Chấp nhận");
                List<String> acceptLore = new ArrayList<>();
                acceptLore.add("Click để chấp nhận");
                acceptMeta.setLore(acceptLore);
                acceptItem.setItemMeta(acceptMeta);
            }
            gui.setItem(53, acceptItem);

            // Mở GUI cho người chơi
            player.openInventory(gui);
        }
    }

    // Thêm một tham số slot vào phương thức addStatItem
    private static void addStatItem(Inventory gui, Material material, String name, int value, int totalPoints, int slot, List<String> customLore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            List<String> lore = new ArrayList<>();
            lore.add(" ");
            lore.add(name + ": " + value);
            lore.addAll(customLore); // Thêm lore tùy chỉnh
            lore.add("Chuột trái để +1");
            lore.add("Chuột phải để -1");
            lore.add("Total Points: " + totalPoints); // Thêm dòng này để hiển thị totalPoints
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        // Thêm item vào GUI ở vị trí cụ thể
        gui.setItem(slot, item);
    }


    private static void addEquippedItems(Inventory gui, Player targetPlayer) {
        PlayerInventory playerInventory = targetPlayer.getInventory();

        ItemStack helmet = playerInventory.getHelmet();
        gui.setItem(1, helmet != null ? helmet : new ItemStack(Material.GLASS));

        ItemStack chestplate = playerInventory.getChestplate();
        gui.setItem(10, chestplate != null ? chestplate : new ItemStack(Material.GLASS));

        ItemStack leggings = playerInventory.getLeggings();
        gui.setItem(19, leggings != null ? leggings : new ItemStack(Material.GLASS));

        ItemStack boots = playerInventory.getBoots();
        gui.setItem(28, boots != null ? boots : new ItemStack(Material.GLASS));

        // Thêm offhand vào slot 9
        ItemStack offhand = playerInventory.getItemInOffHand();
        gui.setItem(9, offhand != null ? offhand : new ItemStack(Material.AIR));

        // Thêm hotbar item từ slot 1 vào slot 11
        ItemStack hotbarItem = playerInventory.getItem(0);
        gui.setItem(11, hotbarItem != null ? hotbarItem : new ItemStack(Material.AIR));
    }



}