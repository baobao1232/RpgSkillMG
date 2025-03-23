package king.rpgtest.PlayerData;

import com.google.gson.annotations.SerializedName;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

public class SerializableLocation {
    @SerializedName("world")
    private String worldName;
    @SerializedName("x")
    private double x;
    @SerializedName("y")
    private double y;
    @SerializedName("z")
    private double z;
    @SerializedName("yaw")
    private float yaw;
    @SerializedName("pitch")
    private float pitch;

    // Constructor từ một Location
    public SerializableLocation(Location location) {
        this.worldName = location.getWorld().getName();
        this.x = location.getX();
        this.y = location.getY();
        this.z = location.getZ();
        this.yaw = location.getYaw();
        this.pitch = location.getPitch();
    }

    // Constructor mặc định để Gson có thể khởi tạo
    public SerializableLocation() {}

    // Chuyển SerializableLocation thành Location
    public Location toBukkitLocation() {
        World world = Bukkit.getWorld(this.worldName);
        if (world == null) {
            throw new IllegalStateException("World không tồn tại: " + worldName);
        }
        return new Location(world, x, y, z, yaw, pitch);
    }

    // Chuyển từ Location sang SerializableLocation
    public static SerializableLocation fromLocation(Location location) {
        return new SerializableLocation(location);
    }
}
