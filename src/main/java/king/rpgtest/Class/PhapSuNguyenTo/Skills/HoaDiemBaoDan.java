package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;
import java.util.Map;

public class HoaDiemBaoDan extends Skill {

    public HoaDiemBaoDan(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast, prerequisites);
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

        final Entity target = caster.getNearbyEntities(10, 6, 10).stream()
                .filter(e -> e instanceof LivingEntity le && le != caster && !le.isDead()
                        && baseLoc.getDirection().dot(le.getLocation().toVector().subtract(baseLoc.toVector()).normalize()) > 0.9)
                .findFirst()
                .orElse(null);

        if (target == null) {
            caster.sendMessage("§cKhông tìm thấy mục tiêu.");
            return;
        }

        Vector backDir = baseLoc.getDirection().normalize().multiply(-1);
        Location spawnLoc = baseLoc.clone().add(backDir.clone().multiply(1.5));

        Vector[] curveOffsets = new Vector[]{
                new Vector(-1.5, 0, 2), // trái vòng ra trước
                new Vector(0, 1.8, 2),  // trên vòng ra trước
                new Vector(1.5, 0, 2)   // phải vòng ra trước
        };

        for (int i = 0; i < 3; i++) {
            final int index = i;
            new BukkitRunnable() {
                @Override
                public void run() {
                    ItemDisplay fireball = (ItemDisplay) world.spawnEntity(spawnLoc, EntityType.ITEM_DISPLAY);
                    fireball.setItemStack(createFireballModel());
                    fireball.setInterpolationDuration(0);
                    fireball.setTransformation(new Transformation(
                            new Vector3f(), new Quaternionf(), new Vector3f(1, 1, 1), new Quaternionf()
                    ));

                    final Location from = spawnLoc.clone();
                    final Location mid = spawnLoc.clone().add(curveOffsets[index]);
                    final Location to = ((LivingEntity) target).getEyeLocation().clone();

                    new BukkitRunnable() {
                        int tick = 0;

                        @Override
                        public void run() {
                            if (tick > 40 || fireball.isDead() || target.isDead()) {
                                fireball.remove();
                                cancel();
                                return;
                            }

                            double progress = tick / 40.0;
                            Vector arc = getDoubleArcPosition(from, mid, to, progress);
                            fireball.teleport(from.clone().add(arc));

                            if (fireball.getLocation().distanceSquared(to) < 1.4) {
                                ((LivingEntity) target).damage(damage, caster);
                                caster.playSound(fireball.getLocation(), Sound.ENTITY_BLAZE_HURT, 1f, 1.5f);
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
}
