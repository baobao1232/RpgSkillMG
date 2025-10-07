package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerDataListener;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import king.rpgtest.effect.CircleRun;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;

import static king.rpgtest.Class.PhapSuNguyenTo.PhapSuNguyenToListener.phapsu_Color;

public class HoaDiemBaoDan extends Skill {

    // small global lock to prevent multiple reflection spawns for the same reflector within short time
    private static final Set<UUID> RECENT_REFLECTORS = Collections.newSetFromMap(new ConcurrentHashMap<>());

    public HoaDiemBaoDan(String name, int levelreq, int damage, int cooldown, int mana,
                         String getClassPermission, int level, int maxlevel, int modelId,
                         String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast, prerequisites, sound);
    }

    private final String name = super.getName();
    private final int damage = super.getDamage();

    @Override
    public void use(Player caster) {
        long timecast = 5000;
        if (!canActiveSkill(caster)) {
            caster.sendMessage(ChatColor.RED + "Bạn không thể sử dụng kỹ năng lúc này.");
            return;
        }

        activateSkill(caster);

        new CastHandler(
                this,
                getCast(),
                caster,
                () -> castSkill(caster),
                () -> deactivateSkill(caster),
                timecast
        ).start();
    }

    // =========================================================
    // =============== THỰC HIỆN KỸ NĂNG =======================
    // =========================================================

    private void castSkill(Player caster) {
        World world = caster.getWorld();
        Location baseLoc = caster.getLocation().clone().add(0, 1, 0);

        LivingEntity target = SkillManager.LayTargetTrongTamNhin(caster, 10);
        if (target == null) {
            caster.sendMessage("§cKhông tìm thấy mục tiêu.");
            return;
        }

        CircleRun.drawFastCircle(caster.getLocation().clone().add(0, 0.1, 0), 1.0, 20, phapsu_Color);
        playSound(caster, baseLoc);

        Vector backDir = baseLoc.getDirection().normalize().multiply(-1);
        Location spawnLoc = baseLoc.clone().add(backDir.multiply(1.5));
        Vector facingDir = baseLoc.getDirection().normalize();

        Vector[] curveOffsets = createCurveOffsets(spawnLoc, facingDir);

        for (int i = 0; i < 3; i++) {
            final int index = i;
            new BukkitRunnable() {
                @Override
                public void run() {
                    spawnAndShootFireball(caster, target, spawnLoc.clone(), curveOffsets[index]);
                }
            }.runTaskLater(Main.getPlugin(), i * 3L);
        }
    }

    // =========================================================
    // =============== BẮN & XỬ LÝ ĐẠN =========================
    // =========================================================

    // 2) spawnAndShootFireball - dùng Location từ vector, có interpolation mượt
    private void spawnAndShootFireball(Player caster, LivingEntity target, Location from, Vector curveOffset) {
        World world = caster.getWorld();

        ItemDisplay fireball = (ItemDisplay) world.spawnEntity(from, EntityType.ITEM_DISPLAY);
        fireball.setItemStack(createFireballModel());
        fireball.setInterpolationDelay(0);
        fireball.setInterpolationDuration(15); // tăng để mượt hơn
        fireball.setTransformation(new Transformation(new Vector3f(), new Quaternionf(), new Vector3f(1, 1, 1), new Quaternionf()));

        Location mid = from.clone().add(curveOffset);
        final Location[] lastLoc = { from.clone() };

        new BukkitRunnable() {
            int tick = 0;
            final int totalTick = 20;

            @Override
            public void run() {
                if (tick > totalTick || fireball.isDead() || target.isDead()) {
                    fireball.remove();
                    cancel();
                    return;
                }

                double progress = tick / (double) totalTick;
                Location targetLoc = target.getEyeLocation().clone();

                Vector arc = getDoubleArcPosition(from, mid, targetLoc, progress);
                Location current = new Location(world, arc.getX(), arc.getY(), arc.getZ());
                fireball.teleport(current);

                Particle.DustOptions redDust = new Particle.DustOptions(Color.RED, 1.2f);
                world.spawnParticle(Particle.REDSTONE, current, 3, 0.05, 0.05, 0.05, 0, redDust);

                Vector motion = new Vector(
                        current.getX() - lastLoc[0].getX(),
                        current.getY() - lastLoc[0].getY(),
                        current.getZ() - lastLoc[0].getZ()
                );
                if (motion.length() != 0) motion = motion.normalize();

                if (motion.lengthSquared() > 0.001) {
                    fireball.setRotation((float) Math.toDegrees(Math.atan2(-motion.getX(), motion.getZ())), 0);
                }

                lastLoc[0] = current.clone();

                if (current.distanceSquared(targetLoc) < 1.4) {
                    handleCollision(caster, target, fireball, current);
                    cancel();
                }
                tick++;
            }
        }.runTaskTimer(Main.getPlugin(), 0, 1);
    }

    // =========================================================
    // =============== XỬ LÝ VA CHẠM ===========================
    // =========================================================

    private void handleCollision(Player caster, LivingEntity target, ItemDisplay fireball, Location hitLoc) {
        World world = hitLoc.getWorld();

        // Kiểm tra phản damage
        if (PlayerDataListener.phanDmg.contains(target.getUniqueId())) {
            reflectProjectile(caster, target, fireball, damage);
            world.playSound(hitLoc, Sound.ITEM_SHIELD_BLOCK, 1f, 1.2f);
            world.spawnParticle(Particle.CRIT_MAGIC, hitLoc, 20, 0.2, 0.2, 0.2, 0.05);
            return;
        }

        // Damage bình thường
        DamageSystem.dealDamage(caster, target, damage, true, false, 1.3);
        SkillManager.itemdisplaySkill(target, null, Material.PAPER, 2726, 2731, 1, 0, 0, 0, 0);
        world.playSound(hitLoc, Sound.ENTITY_BLAZE_HURT, 1f, 1.5f);
        fireball.remove();
    }

    // =========================================================
    // =============== PHẢN CHIÊU (BAY NGƯỢC) =================
    // =========================================================

    private void reflectProjectile(Player caster, LivingEntity reflector, ItemDisplay oldFireball, int damage) {
        oldFireball.remove();

        if (!(reflector instanceof Player playerReflector)) return;

        UUID rid = playerReflector.getUniqueId();
        // nếu đã phản trong thời gian cooldown => bỏ qua
        if (!RECENT_REFLECTORS.add(rid)) {
            return;
        }

        // Remove lock sau vài tick (tune value: 10L ticks = 0.5s)
        new BukkitRunnable() {
            @Override
            public void run() {
                RECENT_REFLECTORS.remove(rid);
            }
        }.runTaskLater(Main.getPlugin(), 10L);

        // Tạo spawnLoc giống castSkill: phía sau mắt người phản
        Location eye = playerReflector.getEyeLocation().clone();
        Vector facingDir = eye.getDirection().normalize();
        Vector backDir = facingDir.clone().multiply(-1);
        Location spawnLoc = eye.clone().add(backDir.multiply(1.5));

        // Dùng cùng logic để tạo offsets giống lúc bắn
        Vector[] curveOffsets = createCurveOffsets(spawnLoc, facingDir);

        // spawn 3 viên (stagger giống castSkill)
        for (int i = 0; i < 3; i++) {
            final int index = i;
            new BukkitRunnable() {
                @Override
                public void run() {
                    spawnAndShootFireball(playerReflector, caster, spawnLoc.clone(), curveOffsets[index]);
                }
            }.runTaskLater(Main.getPlugin(), i * 3L);
        }
    }

    // =========================================================
    // =============== HÀM HỖ TRỢ ==============================
    // =========================================================

    private ItemStack createFireballModel() {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        meta.setCustomModelData(123);
        meta.setDisplayName("§cHỏa Cầu");
        item.setItemMeta(meta);
        return item;
    }

    private Vector[] createCurveOffsets(Location spawnLoc, Vector facingDir) {
        Vector[] offsets = new Vector[3];
        for (int i = 0; i < 3; i++) {
            if (i == 1) {
                Vector mid = new Vector(spawnLoc.getX(), spawnLoc.getY() + 6.5, spawnLoc.getZ());
                offsets[i] = mid.clone().subtract(new Vector(spawnLoc.getX(), spawnLoc.getY(), spawnLoc.getZ()));
            } else {
                double angle = Math.toRadians((i - 1) * 45);
                Vector rotated = rotateVectorAroundY(facingDir.clone(), angle).normalize();
                Vector mid = new Vector(
                        spawnLoc.getX() + rotated.getX() * 8.0,
                        spawnLoc.getY() + 3.5,
                        spawnLoc.getZ() + rotated.getZ() * 8.0
                );
                offsets[i] = mid.clone().subtract(new Vector(spawnLoc.getX(), spawnLoc.getY(), spawnLoc.getZ()));
            }
        }
        return offsets;
    }

    // 1) getDoubleArcPosition - trả về VECTOR TỌA ĐỘ TUYỆT ĐỐI (không subtract p0)
    private Vector getDoubleArcPosition(Location from, Location mid, Location to, double t) {
        Vector p0 = new Vector(from.getX(), from.getY(), from.getZ());
        Vector p1 = new Vector(mid.getX(), mid.getY(), mid.getZ());
        Vector p2 = new Vector(to.getX(), to.getY(), to.getZ());

        Vector a = p0.clone().multiply(Math.pow(1 - t, 2));
        Vector b = p1.clone().multiply(2 * (1 - t) * t);
        Vector c = p2.clone().multiply(t * t);
        return a.add(b).add(c); // <-- trả về tọa độ tuyệt đối
    }

    private Vector rotateVectorAroundY(Vector vec, double radians) {
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        double x = vec.getX() * cos - vec.getZ() * sin;
        double z = vec.getX() * sin + vec.getZ() * cos;
        return new Vector(x, vec.getY(), z);
    }
}
