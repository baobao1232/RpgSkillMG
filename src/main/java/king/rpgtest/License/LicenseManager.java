package king.rpgtest.License;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

public class LicenseManager {
    private final File file;
    private final YamlConfiguration config;
    private final JavaPlugin plugin; // đổi tên class chính

    private final String scriptURL = "https://script.google.com/macros/s/AKfycbzkpTinjkMoBKgEKz9tUiQqmQYzgPBTZWCYNxa3JHZQOq2qNkRrYgghuGZoztiK7_hh/exec";

    public LicenseManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "license.yml");

        if (!file.exists()) {
            plugin.getLogger().info("🔐 Chưa có license.yml, tạo mới...");
            try {
                file.createNewFile();
                YamlConfiguration temp = YamlConfiguration.loadConfiguration(file);
                temp.set("license", "");
                temp.save(file);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        this.config = YamlConfiguration.loadConfiguration(file);
    }

    public void checkLicenseAsync(Consumer<Boolean> callback) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            String key = config.getString("license");
            if (key == null || key.trim().isEmpty()) {
                plugin.getLogger().warning("❌ License trống. Hãyđiền key vào license.yml");
                callback.accept(false);
                return;
            }

            try {
                // Đảm bảo gọi bên trong thread async
                String ip = new BufferedReader(new InputStreamReader(
                        new URL("https://api.ipify.org").openStream(), StandardCharsets.UTF_8)).readLine();


                String pluginName = plugin.getDescription().getName();
                Bukkit.getLogger().info("IP: " + ip);
                Bukkit.getLogger().info("Name: " + pluginName);

                String urlStr = scriptURL
                        + "?key=" + URLEncoder.encode(key, "UTF-8")
                        + "&ip=" + URLEncoder.encode(ip, "UTF-8")
                        + "&plugin=" + URLEncoder.encode(pluginName, "UTF-8");
                Bukkit.getLogger().info(urlStr);


                HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000); // timeout ngăn treo server
                conn.setReadTimeout(5000);

                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                String response = in.readLine();
                in.close();

                boolean isValid = false;

                switch (response) {
                    case "VALID":
                    case "VALID_FIRST_TIME":
                        plugin.getLogger().info("✅ License hợp lệ.");
                        isValid = true;
                        break;
                    case "INVALID":
                        plugin.getLogger().warning("❌ License không hợp lệ.");
                        break;
                    case "INVALID_USED_BY_OTHER":
                        plugin.getLogger().warning("❌ License đã bị dùng ở IP khác.");
                        break;
                    default:
                        if (response.startsWith("DISABLED:")) {
                            String reason = response.split(":", 2)[1];
                            plugin.getLogger().warning("❌ License đã bị vô hiệu hóa (trạng thái: " + reason + ").");
                        } else {
                            plugin.getLogger().warning("⚠️ Không xác định phản hồi từ server: " + response);
                        }
                        break;
                }

                boolean finalValid = isValid;
                Bukkit.getScheduler().runTask(plugin, () -> callback.accept(finalValid));

            } catch (IOException e) {
                plugin.getLogger().warning("⚠️ Không thể kết nối đến server license.");
                e.printStackTrace();
                Bukkit.getScheduler().runTask(plugin, () -> callback.accept(false));
            }
        });
    }

}