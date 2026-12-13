package king.rpgtest.Class.TrieuHoiSu;

import king.rpgtest.Main;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Creature;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class TrieuHoiSuListener implements Listener {

    public static Color trieuhoisu_color = Color.fromRGB(184, 53, 44);
    //    public static net.md_5.bungee.api.ChatColor kiemkhach_Color_chat = net.md_5.bungee.api.ChatColor.of("#ff691f");
    public static net.md_5.bungee.api.ChatColor trieuhoisu_Color_chat = net.md_5.bungee.api.ChatColor.of("#b8352c");
    // Track last targets/attackers per player
    private final Map<UUID, LivingEntity> lastPlayerTarget = new HashMap<>();
    private final Map<UUID, LivingEntity> lastAttacker = new HashMap<>();

    // Bait per pet (keyed by pet UUID)
    private final Map<UUID, LivingEntity> followBait = new HashMap<>();

    // Idle wander cooldown per pet
    private final Map<UUID, Long> idleTimer = new HashMap<>();

    private final PetManager petManager;

    public TrieuHoiSuListener(PetManager petManager) {
        this.petManager = petManager;
        startPetAI();
    }

    /* -------------------- Damage handlers -------------------- */

    @EventHandler(ignoreCancelled=true)
    public void onPlayerAttack(EntityDamageByEntityEvent e) {
        if (!(e.getDamager() instanceof Player)) return;
        if (!(e.getEntity() instanceof LivingEntity)) return;

        Player player = (Player) e.getDamager();
        if (e.getCause() == org.bukkit.event.entity.EntityDamageEvent.DamageCause.ENTITY_ATTACK
                && king.rpgtest.SkillSystem.Cast.CastManager.isCasting(player.getName())) {
            e.setCancelled(true);
            return;
        }
        LivingEntity target = (LivingEntity) e.getEntity();

        // If target is one of player's pets => cancel (owner hitting their pet)
        if (petManager.getPets(player).contains(target)) {
            e.setCancelled(true);
            return;
        }

        lastPlayerTarget.put(player.getUniqueId(), target);
    }

    @EventHandler(ignoreCancelled=true)
    public void onAttackPlayer(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof Player)) return;
        if (!(e.getDamager() instanceof LivingEntity)) return;

        Player player = (Player) e.getEntity();
        LivingEntity attacker = (LivingEntity) e.getDamager();

        // If attacker is one of player's pets => cancel (pet attacking owner)
        if (petManager.getPets(player).contains(attacker)) {
            e.setCancelled(true);
            return;
        }

        lastAttacker.put(player.getUniqueId(), attacker);
    }

    /* -------------------- AI loop -------------------- */

    private void startPetAI() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    UUID pid = player.getUniqueId();

                    List<LivingEntity> pets = new ArrayList<>(petManager.getPets(player));
                    if (pets.isEmpty()) {
                        lastPlayerTarget.remove(pid);
                        lastAttacker.remove(pid);
                        continue;
                    }

                    int total = pets.size();
                    for (int i = 0; i < total; i++) {
                        LivingEntity pet = pets.get(i);
                        if (pet == null || pet.isDead() || !pet.isValid()) {
                            petManager.removePet(player, pet);
                            if (pet != null) {
                                followBait.remove(pet.getUniqueId());
                                idleTimer.remove(pet.getUniqueId());
                            }
                            continue;
                        }

                        // distance check
                        double dist;
                        try {
                            dist = pet.getLocation().distance(player.getLocation());
                        } catch (IllegalArgumentException ex) {
                            // world mismatch -> sync once
                            pet.teleport(player.getLocation());
                            continue;
                        }

                        if (dist > 40) { // pet quá xa → recall
                            pet.teleport(player.getLocation());

                            // clear target của chính pet
                            if (pet instanceof Creature creature) {
                                creature.setTarget(null);
                            }

                            // xoá target trong hệ thống của player luôn
                            lastPlayerTarget.remove(pid);
                            lastAttacker.remove(pid);

                            // xoá bait đang follow (để tránh bug pet chạy về bait cũ)
                            followBait.remove(pet.getUniqueId());

                            continue;
                        }

                        // priority: who attacked owner
                        LivingEntity attacker = lastAttacker.get(pid);
                        if (isValidTarget(attacker, player)) {
                            attackTarget(pet, attacker);
                            continue;
                        }

                        // next: target owner attacked
                        LivingEntity target = lastPlayerTarget.get(pid);
                        if (isValidTarget(target, player)) {
                            attackTarget(pet, target);
                            continue;
                        }

                        // follow formation
                        followPlayerWithFormation(pet, player, i, total);

                        // idle wander
                        idleWander(pet, player, dist);
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 10L); // every 10 ticks (~0.5s)
    }

    /* -------------------- Formation follow -------------------- */

    private void followPlayerWithFormation(LivingEntity pet, Player owner, int index, int total) {
        if (!(pet instanceof Creature creature)) return;

        try {
            // ensure pet doesn't target the owner directly
            if (creature.getTarget() instanceof Player) {
                creature.setTarget(null);
            }

            // if very close, clear target and stay
            double dist = pet.getLocation().distance(owner.getLocation());
            if (dist < 2.5) {
                creature.setTarget(null);
                return;
            }

            // ensure per-pet bait exists
            LivingEntity bait = followBait.get(pet.getUniqueId());
            if (bait == null || !bait.isValid() || bait.isDead()) {
                bait = spawnBaitAt(owner.getLocation());
                followBait.put(pet.getUniqueId(), bait);
            }

            // compute formation offset (local coords) then rotate by owner's yaw
            double[] offset = getFormationOffset(owner, index, total); // [x,z]
            Location ownerLoc = owner.getLocation();
            double yawRad = Math.toRadians(ownerLoc.getYaw());
            // rotate offset (local forward/back relative to yaw)
            double ox = offset[0];
            double oz = offset[1];
            double rx = ox * Math.cos(yawRad) - oz * Math.sin(yawRad);
            double rz = ox * Math.sin(yawRad) + oz * Math.cos(yawRad);

            Location targetPos = ownerLoc.clone().add(rx, 0, rz);
            // keep bait at owner Y (avoid falling)
            targetPos.setY(ownerLoc.getY());

            // teleport bait and make pet pathfind to bait
            bait.teleport(targetPos);
            creature.setTarget(bait);

        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Follow formation error: " + e.getMessage());
        }
    }

    // spawn an invisible invulnerable armorstand used as bait
    private LivingEntity spawnBaitAt(Location loc) {
        return loc.getWorld().spawn(loc, ArmorStand.class, stand -> {
            stand.setInvisible(true);
            stand.setMarker(true);
            stand.setSmall(true);
            stand.setGravity(false);
            stand.setInvulnerable(true);
            stand.setAI(false);
            stand.setSilent(true);
            stand.setCustomName("pet_bait");
        });
    }

    // returns local offset [x, z] relative to player facing where positive z = forward.
    private double[] getFormationOffset(Player owner, int index, int total) {
        // single pet: behind
        if (total == 1) {
            return new double[]{0.0, -1.8};
        }

        if (total == 2) {
            if (index == 0) return new double[]{1.2, -1.2};
            else return new double[]{-1.2, -1.2};
        }

        if (total == 3) {
            if (index == 0) return new double[]{1.6, 0.6};
            if (index == 1) return new double[]{-1.6, 0.6};
            return new double[]{0.0, -1.8};
        }

        if (total == 4) {
            if (index == 0) return new double[]{1.2, 1.0};
            if (index == 1) return new double[]{-1.2, 1.0};
            if (index == 2) return new double[]{1.2, -1.2};
            return new double[]{-1.2, -1.2};
        }

        // 5+ -> circle
        double angle = (2 * Math.PI / (double) total) * index;
        double radius = 2.2;
        double x = Math.cos(angle) * radius;
        double z = Math.sin(angle) * radius;
        return new double[]{x, z};
    }

    /* -------------------- Idle wander -------------------- */

    private void idleWander(LivingEntity pet, Player owner, double dist) {
        if (!(pet instanceof Creature creature)) return;

        UUID id = pet.getUniqueId();

        // if pet currently has a real combat/owner target, reset idle timer
        if (creature.getTarget() != null) {
            idleTimer.put(id, System.currentTimeMillis());
            return;
        }

        // if pet is far from owner, reset idle timer
        if (dist > 5) {
            idleTimer.put(id, System.currentTimeMillis());
            return;
        }

        long last = idleTimer.getOrDefault(id, 0L);
        if (System.currentTimeMillis() - last < 3000) return;

        idleTimer.put(id, System.currentTimeMillis());

        // random near-owner wander point
        Location wanderPoint = owner.getLocation().clone().add(
                (Math.random() - 0.5) * 3.0,
                0,
                (Math.random() - 0.5) * 3.0
        );

        try {
            LivingEntity wanderBait = spawnBaitAt(wanderPoint);
            creature.setTarget(wanderBait);

            // remove wander bait after short time
            new BukkitRunnable() {
                @Override
                public void run() {
                    if (wanderBait != null && wanderBait.isValid()) wanderBait.remove();
                }
            }.runTaskLater(Main.getPlugin(), 40L); // 2s
        } catch (Exception ignored) {
        }
    }

    /* -------------------- Targeting helpers -------------------- */

    private boolean isValidTarget(LivingEntity target, Player owner) {
        if (target == null || !target.isValid() || target.isDead()) return false;
        if (owner == null || !king.rpgtest.PlayerData.DamageSystem.canHit(owner,target)) return false;
        if (target.equals(owner)) return false;

        for (LivingEntity p : petManager.getPets(owner)) {
            if (p != null && p.equals(target)) return false;
        }
        return true;
    }

    private void attackTarget(LivingEntity pet, LivingEntity target) {
        if (!(pet instanceof Creature)) return;
        try {
            if (!isValidTarget(target, getPetOwner(pet))) {
                ((Creature) pet).setTarget(null);
                return;
            }
            ((Creature) pet).setTarget(target);
        } catch (Exception e) {
            Main.getPlugin().getLogger().warning("Error setting pet target: " + e.getMessage());
        }
    }

    private Player getPetOwner(LivingEntity pet) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (petManager.getPets(p).contains(pet)) return p;
        }
        return null;
    }

    /* -------------------- Player commands -------------------- */

    public void commandRecall(Player player) {
        for (LivingEntity pet : new ArrayList<>(petManager.getPets(player))) {
            if (pet == null || !pet.isValid()) continue;
            pet.teleport(player.getLocation());
            if (pet instanceof Creature) ((Creature) pet).setTarget(null);
        }
    }

    public void commandAttack(Player player, LivingEntity target) {
        for (LivingEntity pet : new ArrayList<>(petManager.getPets(player))) {
            attackTarget(pet, target);
        }
        lastPlayerTarget.put(player.getUniqueId(), target);
    }

    public void commandMoveTo(Player player, Location loc) {
        for (LivingEntity pet : new ArrayList<>(petManager.getPets(player))) {
            pet.teleport(loc);
            if (pet instanceof Creature) ((Creature) pet).setTarget(null);
        }
    }

    /* -------------------- Cleanup -------------------- */

    public void onPlayerQuit(Player player) {

        // cleanup bait & idle data
        for (LivingEntity pet : new ArrayList<>(petManager.getPets(player))) {
            if (pet == null) continue;

            followBait.remove(pet.getUniqueId());
            idleTimer.remove(pet.getUniqueId());
        }

        // cleanup target data
        lastPlayerTarget.remove(player.getUniqueId());
        lastAttacker.remove(player.getUniqueId());

        // ❗ XOÁ TOÀN BỘ PET CỦA NGƯỜI CHƠI
        petManager.removeAllPets(player);
    }


}
