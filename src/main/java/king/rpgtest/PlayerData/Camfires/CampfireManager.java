package king.rpgtest.PlayerData.Camfires;

import king.rpgtest.Main;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class CampfireManager {
    private static final Map<UUID, CampfireData> activeCampfires = new HashMap<>();

    public static void addCampfire(UUID owner, CampfireData data) {
        // Nếu player đã có campfire thì xoá cái cũ
        if (activeCampfires.containsKey(owner)) {
            activeCampfires.get(owner).remove();
        }
        activeCampfires.put(owner, data);
    }

    public static CampfireData getCampfire(UUID owner) {
        return activeCampfires.get(owner);
    }

    public static boolean hasCampfire(UUID owner) {
        return activeCampfires.containsKey(owner);
    }

    public static void removeCampfire(UUID owner) {
        CampfireData data = activeCampfires.remove(owner);
        if (data != null) {
            data.remove();
        }
    }

    public static void cleanupExpired() {
        Iterator<Map.Entry<UUID, CampfireData>> it = activeCampfires.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, CampfireData> entry = it.next();
            if (entry.getValue().isExpired()) {
                entry.getValue().remove();
                it.remove();
            }
        }
    }

    public static void cleanupAll() {
        for (CampfireData data : activeCampfires.values()) {
            data.remove();
        }
        activeCampfires.clear();
    }

    public static void createCampfire(Player owner, long durationMillis) {
        if (king.rpgtest.CombatSystem.CombatTag.deny(owner,"campfire")) return;
        ArmorStand campfire = owner.getWorld().spawn(owner.getLocation(), ArmorStand.class, stand -> {
            stand.setInvisible(true);
            stand.setInvulnerable(true);
            stand.setMarker(true);
            stand.setGravity(false);
            stand.getEquipment().setHelmet(new ItemStack(Material.CAMPFIRE));
            stand.setCustomNameVisible(false);
            stand.setCustomName(null);
        });

        CampfireData data = new CampfireData(owner.getUniqueId(), campfire, durationMillis);
        addCampfire(owner.getUniqueId(), data);

        owner.sendMessage("§6🔥 Bạn đã tạo lửa trại, tồn tại trong " + (durationMillis / 60000) + " phút.");
    }


    public static boolean isInCampfireRadius(Player player, double radius) {
        for (CampfireData data : activeCampfires.values()) {
            Entity campfireEntity = data.getCampfireEntity();
            if (campfireEntity != null && campfireEntity.isValid()) {
                if (campfireEntity.getLocation().distance(player.getLocation()) <= radius) {
                    return true;
                }
            }
        }
        return false;
    }

    // Hoặc trả về campfire gần nhất
    public static CampfireData getNearestCampfire(Player player, double radius) {
        CampfireData nearest = null;
        double nearestDist = Double.MAX_VALUE;

        for (CampfireData data : activeCampfires.values()) {
            Entity campfireEntity = data.getCampfireEntity();
            if (campfireEntity != null && campfireEntity.isValid()) {
                double dist = campfireEntity.getLocation().distance(player.getLocation());
                if (dist <= radius && dist < nearestDist) {
                    nearest = data;
                    nearestDist = dist;
                }
            }
        }
        return nearest;
    }

}
