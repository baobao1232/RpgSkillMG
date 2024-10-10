package king.rpgtest.SkillSystem.Buff;

import king.rpgtest.SkillSystem.SkillLore;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BuffCommands implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Chỉ người chơi mới có thể sử dụng lệnh này.");
            return true;
        }

        Player player = (Player) sender;

        // Tạo GUI để hiển thị buff
        Inventory buffGUI = Bukkit.createInventory(null, 27, "Danh sách Buff của bạn");

        // Kiểm tra xem người chơi có buff nào không
        Map<String, Buff> activeBuffs = Buff.getActiveBuffForPlayer(player);
        if (activeBuffs != null && !activeBuffs.isEmpty()) {
            for (Map.Entry<String, Buff> entry : activeBuffs.entrySet()) {
                String buffName = entry.getKey();
                Buff buff = entry.getValue();

                // Tạo ItemStack cho từng buff
                ItemStack buffItem = new ItemStack(Material.POTION); // Đại diện cho buff bằng item POTION

                // Đặt tên cho ItemStack
                ItemMeta meta = buffItem.getItemMeta();
                meta.setDisplayName(buffName); // Đặt tên là tên buff

                // Tính toán thời gian còn lại
                int duration = buff.getDuration(); // Thời gian tồn tại của buff
                long startTime = buff.getStartTime(); // Giả sử bạn có phương thức này trong Buff
                long currentTime = System.currentTimeMillis(); // Lấy thời gian hiện tại

                // Tính thời gian đã trôi qua
                int elapsedTime = (int)((currentTime - startTime) / 1000); // Chuyển đổi từ milliseconds sang giây
                int remainingTime = duration - elapsedTime; // Tính toán thời gian còn lại

                // Kiểm tra xem thời gian còn lại có hợp lệ không
                if (remainingTime > 0) {
                    String remainingTimeLore = "Thời gian còn lại: " + remainingTime + " giây"; // Định dạng thời gian

                    // Sử dụng SkillLore.addLore để thêm lore mô tả buff
                    // Chỉ truyền những thông số cần thiết như buffName và level của buff
                    buffItem = SkillLore.addLore(buffItem, buffName, 0, 0, 0, 0, 0, 0, player, "skill");

                    // Thêm thời gian còn lại vào lore
                    List<String> lore = meta.getLore();
                    if (lore == null) {
                        lore = new ArrayList<>();
                    }
                    lore.add(remainingTimeLore); // Thêm dòng mới vào lore
                    meta.setLore(lore); // Đặt lại lore cho ItemMeta
                    buffItem.setItemMeta(meta); // Cập nhật ItemStack với ItemMeta mới
                } else {
                    // Nếu thời gian còn lại không hợp lệ, không thêm dòng lore
                    String expiredLore = "Buff đã hết hạn";
                    List<String> lore = meta.getLore();
                    if (lore == null) {
                        lore = new ArrayList<>();
                    }
                    lore.add(expiredLore); // Thêm dòng hết hạn vào lore
                    meta.setLore(lore);
                    buffItem.setItemMeta(meta);
                }

                // Thêm item vào GUI
                buffGUI.addItem(buffItem);
            }
        } else {
            // Nếu người chơi không có buff nào, hiển thị item trống
            ItemStack noBuffsItem = new ItemStack(Material.BARRIER);
            ItemMeta meta = noBuffsItem.getItemMeta();
            meta.setDisplayName("Bạn không có buff nào");
            noBuffsItem.setItemMeta(meta);
            buffGUI.addItem(noBuffsItem);
        }

        // Mở GUI cho người chơi
        player.openInventory(buffGUI);

        return true;
    }

}
