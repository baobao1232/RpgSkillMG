package king.rpgtest.HorseSystem;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;

public class HorseTaskClear extends BukkitRunnable {

    private final JavaPlugin plugin;
    private HorseManager horseManager;
    public HorseTaskClear(JavaPlugin plugin, HorseManager horseManager){
        this.horseManager = horseManager;
        this.plugin = plugin;
    }

    @Override
    public void run() {
        // Chỉ kiểm tra một phần của các ngựa mỗi lần
        List<Horse> horsesToRemove = new ArrayList<>();
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntitiesByClass(Horse.class)) {
                Horse horse = (Horse) entity;
                if (horse.getPersistentDataContainer().has(new NamespacedKey(plugin, "horseUUID"), PersistentDataType.STRING)) {
                    if (horse.getPassenger() == null) {
                        horsesToRemove.add(horse);
                    }
                }
            }
        }

        // Xóa ngựa từng phần
        for (Horse horse : horsesToRemove) {
            Player owner = (Player) horse.getOwner();
            horse.remove();
            horseManager.unregisterHorse(owner);
            Bukkit.broadcastMessage("Đang dọn ngựa hoang...");
        }
    }

}
