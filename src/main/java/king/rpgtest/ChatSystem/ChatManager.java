package king.rpgtest.ChatSystem;

import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Item;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ChatManager {
    private static File file;
    private static FileConfiguration muteData;
    private static HashMap<UUID, Long> mutedPlayers = new HashMap<>();

    // Khởi tạo file mute.yml
    public static void setup() {
        file = new File(Bukkit.getServer().getPluginManager().getPlugin("RPGTest").getDataFolder(), "mute.yml");

        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        muteData = YamlConfiguration.loadConfiguration(file);
        loadMutedPlayers();
    }

    // Lưu dữ liệu vào mute.yml
    public static void save() {
        try {
            muteData.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Load danh sách mute khi server khởi động
    private static void loadMutedPlayers() {
        if (muteData.getConfigurationSection("muted") == null) return;
        for (String key : muteData.getConfigurationSection("muted").getKeys(false)) {
            UUID playerUUID = UUID.fromString(key);
            long unmuteTime = muteData.getLong("muted." + key + ".unmuteTime");

            if (unmuteTime > System.currentTimeMillis() || unmuteTime == -1) {
                mutedPlayers.put(playerUUID, unmuteTime);
            } else {
                muteData.set("muted." + key, null); // Xóa nếu mute đã hết hạn
            }
        }
        save();
    }

    // Kiểm tra người chơi có bị mute không
    public static boolean isMuted(Player player) {
        return mutedPlayers.containsKey(player.getUniqueId()) && (mutedPlayers.get(player.getUniqueId()) > System.currentTimeMillis() || mutedPlayers.get(player.getUniqueId()) == -1);
    }

    // Mute người chơi
    public static void mutePlayer(Player player, long duration, String admin) {
        long unmuteTime = (duration > 0) ? System.currentTimeMillis() + (duration * 1000) : -1;
        mutedPlayers.put(player.getUniqueId(), unmuteTime);

        muteData.set("muted." + player.getUniqueId() + ".unmuteTime", unmuteTime);
        muteData.set("muted." + player.getUniqueId() + ".mutedBy", admin);
        save();
    }

    // Unmute người chơi
    public static void unmutePlayer(Player player) {
        mutedPlayers.remove(player.getUniqueId());
        muteData.set("muted." + player.getUniqueId(), null);
        save();
    }

    public static Map<UUID, Long> getMutedPlayers() {
        return mutedPlayers;
    }

    public static BaseComponent[] getItemComponent(Player player) {
        ItemStack itemInHand = player.getInventory().getItemInMainHand();

        if (itemInHand == null || itemInHand.getType() == Material.AIR) {
            player.sendMessage("§cBạn cần cầm item trong tay để sử dụng [i]");
            return null;
        }

        String itemDisplayName = getItemDisplayName(itemInHand);

        // ✅ FIX: Parse gradient cho item display name
        String gradientItemName = parseGradient(itemDisplayName);

        // Tạo component với đúng format màu
        TextComponent itemComponent = new TextComponent();

        TextComponent openBracket = new TextComponent("[");
        openBracket.setColor(net.md_5.bungee.api.ChatColor.AQUA);

        // ✅ FIX: Dùng TextComponent.fromLegacyText() để parse gradient colors
        BaseComponent[] itemNameComponents = TextComponent.fromLegacyText(gradientItemName);
        TextComponent itemName = new TextComponent(itemNameComponents);

        TextComponent closeBracket = new TextComponent("]");
        closeBracket.setColor(net.md_5.bungee.api.ChatColor.AQUA);

        // Thêm tất cả vào 1 component chính
        itemComponent.addExtra(openBracket);
        itemComponent.addExtra(itemName);
        itemComponent.addExtra(closeBracket);

        // Tạo hover event cho component chính
        itemComponent.setHoverEvent(createItemHoverEvent(itemInHand));

        return new BaseComponent[]{itemComponent};
    }

    public static String getItemDisplayName(ItemStack item) {
        if (item.hasItemMeta() && item.getItemMeta().hasDisplayName()) {
            String displayName = item.getItemMeta().getDisplayName();

            // ✅ FIX: Lọc bỏ các ký tự đặc biệt ở đầu (như  世 )
            return removeSpecialPrefixCharacters(displayName);
        }
        // Format tên material thành đẹp hơn: DIAMOND_SWORD -> Diamond Sword
        String materialName = item.getType().toString();
        return formatMaterialName(materialName);
    }

    // ✅ Method mới để xóa ký tự đặc biệt ở đầu
    public static String removeSpecialPrefixCharacters(String input) {
        if (input == null || input.isEmpty()) return input;

        // ✅ Tìm vị trí bắt đầu của Minecraft hex color format (§x§...)
        int hexColorStart = input.indexOf("§x§");
        if (hexColorStart > 0) {
            // ✅ Xóa tất cả ký tự từ đầu đến trước hex color
            return input.substring(hexColorStart);
        }

        // ✅ Nếu không tìm thấy hex color, xóa các ký tự đặc biệt
        String cleaned = input.replaceAll("^[^a-zA-Z0-9§]+", ""); // Xóa mọi thứ không phải chữ số và §
        return cleaned.isEmpty() ? input : cleaned;
    }

    public static String formatMaterialName(String materialName) {
        String[] words = materialName.toLowerCase().split("_");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (!word.isEmpty()) {
                result.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1))
                        .append(" ");
            }
        }
        return result.toString().trim();
    }

    public static HoverEvent createItemHoverEvent(ItemStack item) {
        try {
            // Tạo text hiển thị đầy đủ thông tin item
            StringBuilder hoverText = new StringBuilder();

            // Thêm tên item
            if (item.hasItemMeta() && item.getItemMeta().hasDisplayName()) {
                hoverText.append(item.getItemMeta().getDisplayName());
            } else {
                hoverText.append(formatMaterialName(item.getType().toString()));
            }

            // Thêm lore nếu có
            if (item.hasItemMeta() && item.getItemMeta().hasLore()) {
                hoverText.append("\n");
                for (String line : item.getItemMeta().getLore()) {
                    hoverText.append("\n").append(line);
                }
            }

            // Thêm enchantments nếu có
            if (item.hasItemMeta() && item.getItemMeta().hasEnchants()) {
                hoverText.append("\n");
                item.getEnchantments().forEach((enchant, level) -> {
                    hoverText.append("\n").append(enchant.getKey().getKey()).append(" ").append(level);
                });
            }

            TextComponent component = new TextComponent(hoverText.toString());
            component.setColor(net.md_5.bungee.api.ChatColor.YELLOW);

            return new HoverEvent(HoverEvent.Action.SHOW_TEXT, new BaseComponent[]{component});

        } catch (Exception e) {
            e.printStackTrace();
            TextComponent hoverText = new TextComponent("Item: " + item.getType());
            return new HoverEvent(HoverEvent.Action.SHOW_TEXT, new BaseComponent[]{hoverText});
        }
    }

//    public static String getItemNBT(ItemStack item) {
//        try {
//            // Sử dụng CraftItemStack để lấy NBT chính xác
//            org.bukkit.craftbukkit.v1_21_R1.inventory.CraftItemStack craftItem =
//                    (org.bukkit.craftbukkit.v1_21_R1.inventory.CraftItemStack) item;
//
//            net.minecraft.world.item.ItemStack nmsItem = craftItem.handle;
//            if (nmsItem == null) {
//                nmsItem = org.bukkit.craftbukkit.v1_21_R1.inventory.CraftItemStack.asNMSCopy(item);
//            }
//
//            net.minecraft.nbt.NBTTagCompound compound = nmsItem.u();
//            if (compound == null) {
//                compound = new net.minecraft.nbt.NBTTagCompound();
//                nmsItem.b(compound);
//            }
//
//            return compound.toString();
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            return "{}"; // Return empty NBT nếu có lỗi
//        }
//    }

    public static String getColorCode(ChatColor color) {
        return color.toString();
    }

    public static String parseGradient(String input) {
        if (input == null || input.isEmpty()) return input;

        // Copy gradient parsing logic từ ItemManager qua đây
        // Hoặc gọi trực tiếp từ ItemManager nếu có thể
        java.util.regex.Pattern GRADIENT_PATTERN = java.util.regex.Pattern.compile("<gradient:((#?[A-Fa-f0-9]{6}:?)+)>(.*?)</gradient>");

        java.util.regex.Matcher matcher = GRADIENT_PATTERN.matcher(input);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String[] hexColors = matcher.group(1).split(":");
            String content = matcher.group(3);
            java.util.List<ChatColor> chatColors = new java.util.ArrayList<>();

            for (String hex : hexColors) {
                hex = hex.startsWith("#") ? hex : "#" + hex;
                if (isValidHexColor(hex.substring(1))) {
                    chatColors.add(ChatColor.of(hex));
                } else {
                    matcher.appendReplacement(result, java.util.regex.Matcher.quoteReplacement(matcher.group(0)));
                    continue;
                }
            }

            String gradientApplied = createGradientName(content, chatColors);
            matcher.appendReplacement(result, java.util.regex.Matcher.quoteReplacement(gradientApplied));
        }

        matcher.appendTail(result);
        return ChatColor.translateAlternateColorCodes('&', result.toString());
    }

    public static boolean isValidHexColor(String hex) {
        return hex.matches("^[A-Fa-f0-9]{6}$");
    }

    public static String createGradientName(String baseName, java.util.List<ChatColor> colors) {
        int length = baseName.length();
        int colorCount = colors.size();
        StringBuilder gradientName = new StringBuilder();

        for (int i = 0; i < length; i++) {
            float ratio = (float) i / (length - 1);
            int colorIndex = (int) (ratio * (colorCount - 1));
            float localRatio = (ratio * (colorCount - 1)) - colorIndex;

            ChatColor color1 = colors.get(colorIndex);
            ChatColor color2 = colors.get(Math.min(colorIndex + 1, colorCount - 1));

            ChatColor blendedColor = blendColors(color1, color2, localRatio);
            gradientName.append(blendedColor).append(baseName.charAt(i));
        }
        return gradientName.toString();
    }

    public static ChatColor blendColors(ChatColor color1, ChatColor color2, float ratio) {
        java.awt.Color c1 = color1.getColor();
        java.awt.Color c2 = color2.getColor();

        int r = (int) (c1.getRed() + (c2.getRed() - c1.getRed()) * ratio);
        int g = (int) (c1.getGreen() + (c2.getGreen() - c1.getGreen()) * ratio);
        int b = (int) (c1.getBlue() + (c2.getBlue() - c1.getBlue()) * ratio);

        String hexColor = String.format("#%02X%02X%02X", r, g, b);
        return ChatColor.of(hexColor);
    }
}
