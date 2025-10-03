package king.rpgtest.PlayerData.Camfires;

import eu.decentsoftware.holograms.api.DHAPI;
import eu.decentsoftware.holograms.api.holograms.Hologram;
import king.rpgtest.Main;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.UUID;

public class CampfireData {
    private final UUID owner;
    private Entity campfireEntity;  // bỏ final để có thể gán null khi remove
    private final long expireTime;
    private BukkitRunnable task;
    private Hologram hologram;      // thêm hologram

    public CampfireData(UUID owner, Entity campfireEntity, long durationMillis) {
        this.owner = owner;
        this.campfireEntity = campfireEntity;
        this.expireTime = System.currentTimeMillis() + durationMillis;
        startCountdown();
    }

    private void startCountdown() {
        // tạo hologram trên campfire
        Location holoLoc = campfireEntity.getLocation().clone().add(0, 2.0, 0);
        String holoName = "campfire_" + owner.toString();
        hologram = DHAPI.createHologram(holoName, holoLoc);
        DHAPI.addHologramLine(hologram, "§6🔥 Lửa trại");
        DHAPI.addHologramLine(hologram, "§eChủ: ...");

        task = new BukkitRunnable() {
            @Override
            public void run() {
                if (campfireEntity == null || !campfireEntity.isValid()) {
                    remove();
                    CampfireManager.removeCampfire(owner);
                    cancel();
                    return;
                }

                long left = getRemainingSeconds();
                if (left <= 0) {
                    remove();
                    CampfireManager.removeCampfire(owner);
                    cancel();
                    return;
                }

                long minutes = left / 60;
                long seconds = left % 60;
                String ownerName = Bukkit.getOfflinePlayer(owner).getName();

                // update hologram text
                DHAPI.setHologramLine(hologram, 0,
                        "§6🔥 Lửa trại §7(" + minutes + "m" + seconds + "s)");
                DHAPI.setHologramLine(hologram, 1, "§eChủ: " + ownerName);

                // spawn particles
                Location center = campfireEntity.getLocation().clone().add(0, 0.1, 0);

                spawnCircleParticles(center, 6.0, 20); // vòng tròn END_ROD
                spawnRandomGroundParticles(center, 6.0, 8); // random hạt dưới đất
            }
        };
        task.runTaskTimer(Main.getPlugin(), 20L, 20L);
    }

    private void spawnCircleParticles(Location center, double radius, int points) {
        for (int i = 0; i < points; i++) {
            double angle = 2 * Math.PI * i / points;
            double x = Math.cos(angle) * radius;
            double z = Math.sin(angle) * radius;
            Location particleLoc = center.clone().add(x, 0, z);
            center.getWorld().spawnParticle(Particle.END_ROD, particleLoc, 1, 0, 0, 0, 0);
        }
    }

    private void spawnRandomGroundParticles(Location center, double radius, int amount) {
        for (int i = 0; i < amount; i++) {
            double x = (Math.random() * 2 - 1) * radius;
            double z = (Math.random() * 2 - 1) * radius;

            Location loc = center.clone().add(x, -0.1, z);

            // random màu
            int r = (int) (Math.random() * 256);
            int g = (int) (Math.random() * 256);
            int b = (int) (Math.random() * 256);

            Particle.DustOptions dust = new Particle.DustOptions(
                    org.bukkit.Color.fromRGB(r, g, b), 1.5F
            );

            center.getWorld().spawnParticle(Particle.REDSTONE, loc, 1, 0, 0, 0, 0, dust);
        }
    }

    public UUID getOwner() {
        return owner;
    }

    public Entity getCampfireEntity() {
        return campfireEntity;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > expireTime;
    }

    public long getRemainingSeconds() {
        long left = (expireTime - System.currentTimeMillis()) / 1000;
        return Math.max(0, left);
    }

    public void remove() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        if (campfireEntity != null && campfireEntity.isValid()) {
            campfireEntity.remove();
            campfireEntity = null;
        }
        if (hologram != null) {
            hologram.delete();
            hologram = null;
        }
    }
}
