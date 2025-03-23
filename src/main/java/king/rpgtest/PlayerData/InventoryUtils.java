package king.rpgtest.PlayerData;

import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.*;
import java.util.Base64;

public class InventoryUtils {
    public static String toBase64(PlayerInventory inventory) {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream);

            // ✅ Lưu số lượng slot
            dataOutput.writeInt(inventory.getSize());

            // ✅ Lưu tất cả item trong inventory
            for (ItemStack item : inventory.getContents()) {
                dataOutput.writeObject(item);
            }

            // ✅ Lưu 4 ô giáp
            for (ItemStack armorItem : inventory.getArmorContents()) {
                dataOutput.writeObject(armorItem);
            }

            // ✅ Lưu item tay trái (OffHand)
            dataOutput.writeObject(inventory.getItemInOffHand());

            dataOutput.close();
            return Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void fromBase64(PlayerInventory inventory, String data) {
        try {
            byte[] bytes = Base64.getDecoder().decode(data);
            ByteArrayInputStream inputStream = new ByteArrayInputStream(bytes);
            BukkitObjectInputStream dataInput = new BukkitObjectInputStream(inputStream);

            // ✅ Đọc số lượng slot trước khi load item
            int size = dataInput.readInt();
            if (size != inventory.getSize()) {
                Bukkit.getLogger().warning("⚠️ Warning: Inventory size mismatch! Expected: " + inventory.getSize() + ", Found: " + size);
            }

            // ✅ Đọc 36 ô hành trang chính
            ItemStack[] contents = new ItemStack[inventory.getSize()];
            for (int i = 0; i < contents.length; i++) {
                try {
                    contents[i] = (ItemStack) dataInput.readObject();
                } catch (OptionalDataException e) {
                    Bukkit.getLogger().severe("❌ Lỗi OptionalDataException khi đọc inventory slot " + i);
                    e.printStackTrace();
                    break; // Dừng lại nếu gặp lỗi
                }
            }
            inventory.setContents(contents);

            // ✅ Đọc 4 ô giáp
            ItemStack[] armorContents = new ItemStack[4];
            for (int i = 0; i < 4; i++) {
                try {
                    armorContents[i] = (ItemStack) dataInput.readObject();
                } catch (OptionalDataException e) {
                    Bukkit.getLogger().severe("❌ Lỗi OptionalDataException khi đọc armor slot " + i);
                    e.printStackTrace();
                    break;
                }
            }
            inventory.setArmorContents(armorContents);

            // ✅ Đọc item tay trái (OffHand)
            try {
                inventory.setItemInOffHand((ItemStack) dataInput.readObject());
            } catch (OptionalDataException e) {
                Bukkit.getLogger().severe("❌ Lỗi OptionalDataException khi đọc OffHand item!");
                e.printStackTrace();
            }

            dataInput.close();
        } catch (IOException | ClassNotFoundException e) {
            Bukkit.getLogger().severe("❌ Failed to decode inventory from Base64!");
            e.printStackTrace();
        }
    }

}