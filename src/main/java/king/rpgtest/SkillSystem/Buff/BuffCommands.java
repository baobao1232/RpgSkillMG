package king.rpgtest.SkillSystem.Buff;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.SkillLore;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class BuffCommands implements CommandExecutor {

    // Phương thức mở GUI
    public static void openBuffGUI(Player player) {
        Inventory buffGUI = Bukkit.createInventory(null, InventoryType.CHEST, "Buff của bạn");
        updateBuffGUI(player, buffGUI);

        player.openInventory(buffGUI);

        // Tự động cập nhật GUI mỗi giây
        new BukkitRunnable() {
            @Override
            public void run() {
                if (player.getOpenInventory().getTopInventory().equals(buffGUI)) {
                    updateBuffGUI(player, buffGUI);
                } else {
                    this.cancel(); // Dừng cập nhật nếu người chơi đã đóng GUI
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0, 20L); // 20L = 1 giây
    }

    private static void updateBuffGUI(Player player, Inventory buffGUI) {
        buffGUI.clear(); // Xóa GUI trước khi cập nhật
        Map<String, Buff> activeBuffs = Buff.getActiveBuffForPlayer(player);

        if (activeBuffs != null && !activeBuffs.isEmpty()) {
            Iterator<Map.Entry<String, Buff>> iterator = activeBuffs.entrySet().iterator();

            while (iterator.hasNext()) {
                Map.Entry<String, Buff> entry = iterator.next();
                String buffName = entry.getKey();
                Buff buff = entry.getValue();

                // Tính toán thời gian còn lại
                int duration = buff.getDuration(); // Thời gian tồn tại của buff
                long startTime = buff.getStartTime(); // Thời gian bắt đầu
                long currentTime = System.currentTimeMillis(); // Thời gian hiện tại
                int elapsedTime = (int) ((currentTime - startTime) / 1000); // Thời gian đã trôi qua
                int remainingTime = duration - elapsedTime; // Thời gian còn lại

                if (remainingTime <= 0) {
                    // Expiry is managed centrally; GUI never mutates active state.
                    continue;
                }

                // Tạo ItemStack cho từng buff hoặc debuff
                ItemStack buffItem = new ItemStack(buff.getBuffType() == Buff.BuffType.BUFF ? Material.POTION : Material.SPLASH_POTION);
                ItemMeta meta = buffItem.getItemMeta();
                meta.setDisplayName(buffName); // Đặt tên là tên buff

                // Thêm mô tả buff
                List<String> lore = new ArrayList<>();
                lore.add("Loại: " + (buff.getBuffType() == Buff.BuffType.BUFF ? "Buff" : "Debuff"));
                lore.add("Thời gian còn lại: " + remainingTime + " giây");
                lore.add("Chỉ số tăng/giảm: " + buff.getAmount());
                meta.setLore(lore);

                buffItem.setItemMeta(meta); // Cập nhật ItemStack với meta mới
                buffGUI.addItem(buffItem); // Thêm item vào GUI
            }
        } else {
            // Nếu không có buff nào, hiển thị item trống
            ItemStack noBuffsItem = new ItemStack(Material.BARRIER);
            ItemMeta meta = noBuffsItem.getItemMeta();
            meta.setDisplayName("Bạn không có buff nào");
            noBuffsItem.setItemMeta(meta);
            buffGUI.addItem(noBuffsItem);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Main.getPlugin().getMessage("message.onlyplayer", null));
            return true;
        }

        Player player = (Player) sender;

        // Mở GUI cho người chơi
        openBuffGUI(player);

        return true;
    }
}
