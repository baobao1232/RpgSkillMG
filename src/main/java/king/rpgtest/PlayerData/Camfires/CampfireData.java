package king.rpgtest.PlayerData.Camfires;

import king.rpgtest.Main;
import king.rpgtest.effect.NativeHologramManager;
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
    private final String hologramId = "campfire_" + UUID.randomUUID();

    public CampfireData(UUID owner, Entity campfireEntity, long durationMillis) {
        this.owner = owner;
        this.campfireEntity = campfireEntity;
        this.expireTime = System.currentTimeMillis() + durationMillis;
        startCountdown();
    }

    private void startCountdown() {
        // tạo hologram trên campfire
        Location holoLoc = campfireEntity.getLocation().clone().add(0, 2.0, 0);
        NativeHologramManager.follow(hologramId, holoLoc, label(), Integer.MAX_VALUE,
                () -> campfireEntity != null && campfireEntity.isValid() && !isExpired()
                        ? campfireEntity.getLocation().add(0, 2.0, 0) : null, false);

        task = new BukkitRunnable() {
            @Override
            public void run() {
                if (campfireEntity == null || !campfireEntity.isValid()) {
                    CampfireManager.removeCampfire(owner);
                    return;
                }

                long left = getRemainingSeconds();
                if (left <= 0) {
                    remove();
                    CampfireManager.removeCampfire(owner);
                    cancel();
                    return;
                }

                NativeHologramManager.updateText(hologramId, label());

                // spawn particles
                Location center = campfireEntity.getLocation().clone().add(0, 0.1, 0);

                spawnCircleParticles(center, 6.0, 20); // vòng tròn END_ROD
                spawnRandomGroundParticles(center, 6.0, 8); // random hạt dưới đất
            }
        };
        task.runTaskTimer(Main.getPlugin(), 20L, 20L);
    }

    private String label() {
        long left = getRemainingSeconds();
        String name = Bukkit.getOfflinePlayer(owner).getName();
        return "§6🔥 Lửa trại §7(" + left / 60 + "m" + left % 60 + "s)\n§eChủ: "
                + (name == null ? owner.toString() : name);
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

            center.getWorld().spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, dust);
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
        NativeHologramManager.remove(hologramId);
    }
}
