package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.DamageSystem;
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

import static king.rpgtest.Class.PhapSuNguyenTo.PhapSuNguyenToListener.phapsu_Color;

public class HoaDiemBaoDan extends Skill {

    public HoaDiemBaoDan(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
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
                () -> ThucHienSkill(caster),
                () -> deactivateSkill(caster),
                timecast
        ).start();
    }

    private void ThucHienSkill(Player caster) {

        World world = caster.getWorld();
        Location baseLoc = caster.getLocation().clone().add(0, 1, 0);

        LivingEntity target = SkillManager.LayTargetTrongTamNhin(caster, 10);

        if (target == null) {
            caster.sendMessage("§cKhông tìm thấy mục tiêu.");
            return;
        }

        CircleRun.drawFastCircle(
                caster.getLocation().clone().add(0, 0.1, 0),
                1.0,  // bán kính
                20,   // số điểm trên vòng
                phapsu_Color
        );

        Vector backDir = baseLoc.getDirection().normalize().multiply(-1);
        Location spawnLoc = baseLoc.clone().add(backDir.clone().multiply(1.5));

        Vector facingDir = baseLoc.getDirection().normalize();
        Vector[] curveOffsets = new Vector[3];

        for (int i = 0; i < 3; i++) {
            if (i == 1) {
                Vector mid = spawnLoc.clone()
                        .add(new Vector(0, 6.5, 0))
                        .toVector();
                curveOffsets[i] = mid.subtract(spawnLoc.toVector());
            } else {
                double angleOffset = (i - 1) * 45;
                double radians = Math.toRadians(angleOffset);
                Vector rotatedDir = rotateVectorAroundY(facingDir.clone(), radians).normalize();

                double outwardDistance = 8.0;
                double upwardHeight = 3.5;
                Vector mid = spawnLoc.clone()
                        .add(rotatedDir.multiply(outwardDistance))
                        .add(new Vector(0, upwardHeight, 0)).toVector();

                curveOffsets[i] = mid.subtract(spawnLoc.toVector());
            }
        }

        for (int i = 0; i < 3; i++) {

            final int index = i;
            new BukkitRunnable() {
                @Override
                public void run() {
                    playSound(caster, caster.getLocation());
                    ItemDisplay fireball = (ItemDisplay) world.spawnEntity(spawnLoc, EntityType.ITEM_DISPLAY);
                    fireball.setItemStack(createFireballModel());
                    fireball.setInterpolationDuration(10);
                    fireball.setInterpolationDelay(0);
                    fireball.setTransformation(new Transformation(
                            new Vector3f(), new Quaternionf(), new Vector3f(1, 1, 1), new Quaternionf()
                    ));

                    world.spawnParticle(Particle.FLAME, spawnLoc, 10, 0.1, 0.1, 0.1, 0.01);

                    final Location from = spawnLoc.clone();
                    final Location mid = spawnLoc.clone().add(curveOffsets[index]);

                    new BukkitRunnable() {
                        int tick = 0;
                        final int totalTick = 20; // <-- chỉnh ở đây để tăng tốc bay (gốc là 40, giờ giảm còn 20)
                        Location lastLoc = from.clone();

                        @Override
                        public void run() {
                            if (tick > totalTick || fireball.isDead() || ((LivingEntity) target).isDead()) {
                                fireball.remove();
                                cancel();
                                return;
                            }

                            double progress = tick / (double) totalTick; // <-- tốc độ bay phụ thuộc vào số tick chia này
                            Location currentTargetLoc = (target).getEyeLocation().clone();
                            Vector arc = getDoubleArcPosition(from, mid, currentTargetLoc, progress);
                            Location currentLoc = from.clone().add(arc);
                            fireball.teleport(currentLoc);

                            Particle.DustOptions redDust = new Particle.DustOptions(Color.RED, 1.2f);
                            world.spawnParticle(Particle.REDSTONE, currentLoc, 3, 0.05, 0.05, 0.05, 0, redDust);

                            Vector motion = currentLoc.toVector().subtract(lastLoc.toVector()).normalize();
                            if (motion.lengthSquared() > 0.001) {
                                fireball.setRotation((float) Math.toDegrees(Math.atan2(-motion.getX(), motion.getZ())), 0);
                            }
                            lastLoc = currentLoc;

                            if (currentLoc.distanceSquared(currentTargetLoc) < 1.4) {
                                ( target).damage(damage, caster);
                                caster.playSound(currentLoc, Sound.ENTITY_BLAZE_HURT, 1f, 1.5f);
                                DamageSystem.dealDamage(caster, target, damage, true, false, 1.3);
                                SkillManager.itemdisplaySkill(target, null, Material.PAPER, 2726, 2731, 1, 0, 0, 0, 0);
                                fireball.remove();
                                cancel();
                            }

                            tick++;
                        }
                    }.runTaskTimer(Main.getPlugin(), 0, 1);
                }
            }.runTaskLater(Main.getPlugin(), i * 3L);
        }
    }

    private ItemStack createFireballModel() {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        meta.setCustomModelData(123);
        meta.setDisplayName("§cHỏa Cầu");
        item.setItemMeta(meta);
        return item;
    }

    private Vector getDoubleArcPosition(Location from, Location mid, Location to, double t) {
        Vector p0 = from.toVector();
        Vector p1 = mid.toVector();
        Vector p2 = to.toVector();

        Vector a = p0.clone().multiply(Math.pow(1 - t, 2));
        Vector b = p1.clone().multiply(2 * (1 - t) * t);
        Vector c = p2.clone().multiply(t * t);
        return a.add(b).add(c).subtract(p0);
    }

    private Vector rotateVectorAroundY(Vector vec, double radians) {
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        double x = vec.getX() * cos - vec.getZ() * sin;
        double z = vec.getX() * sin + vec.getZ() * cos;
        return new Vector(x, vec.getY(), z);
    }
}