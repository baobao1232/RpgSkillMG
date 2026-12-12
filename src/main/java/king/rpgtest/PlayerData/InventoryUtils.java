package king.rpgtest.PlayerData;

import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;
import java.io.*;
import java.util.Base64;

public class InventoryUtils {
    public static String toBase64(PlayerInventory inventory) {
        return encode(inventory.getContents(), inventory.getArmorContents(), inventory.getItemInOffHand());
    }
    public static String emptyBase64(PlayerInventory inventory) {
        return encode(new ItemStack[inventory.getSize()], new ItemStack[4], null);
    }
    private static String encode(ItemStack[] contents, ItemStack[] armor, ItemStack offhand) {
        try {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            try (BukkitObjectOutputStream out = new BukkitObjectOutputStream(buffer)) {
                out.writeInt(contents.length);
                for (ItemStack item : contents) out.writeObject(item);
                for (ItemStack item : armor) out.writeObject(item);
                out.writeObject(offhand);
            }
            return Base64.getEncoder().encodeToString(buffer.toByteArray());
        } catch (IOException | RuntimeException e) {
            Bukkit.getLogger().warning("Inventory encode failed: " + e.getMessage());
            return null;
        }
    }
    public static void fromBase64(PlayerInventory inventory, String data) {
        tryRestore(inventory, data);
    }
    public static boolean tryRestore(PlayerInventory inventory, String data) {
        if (data == null || data.isBlank()) return false;
        try (BukkitObjectInputStream in = new BukkitObjectInputStream(new ByteArrayInputStream(Base64.getDecoder().decode(data)))) {
            int size = in.readInt();
            if (size != inventory.getSize() && size != 36) throw new IOException("Unsupported inventory size " + size);
            ItemStack[] contents = new ItemStack[inventory.getSize()];
            for (int i = 0; i < size; i++) contents[i] = (ItemStack) in.readObject();
            ItemStack[] armor = new ItemStack[4];
            for (int i = 0; i < 4; i++) armor[i] = (ItemStack) in.readObject();
            ItemStack offhand = (ItemStack) in.readObject();
            inventory.setContents(contents);
            inventory.setArmorContents(armor);
            inventory.setItemInOffHand(offhand);
            return true;
        } catch (IOException | ClassNotFoundException | RuntimeException e) {
            Bukkit.getLogger().warning("Inventory restore rejected; existing items retained: " + e.getClass().getSimpleName());
            return false;
        }
    }
}
