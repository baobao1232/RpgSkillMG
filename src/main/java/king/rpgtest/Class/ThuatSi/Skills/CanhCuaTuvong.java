package king.rpgtest.Class.ThuatSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

public class CanhCuaTuvong extends Skill {

    public CanhCuaTuvong(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }

    private final int damage = super.getDamage();
    private final String name = super.getName();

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
        double maxHeight = 3.0; // Độ cao tối đa mà ArmorStand có thể chồi lên
        double yIncrement = 0.2; // Mỗi tick tăng thêm 0.2 block
        int duration = 5 * 20; // Thời gian chồi lên (5 giây)

        // Tính toán vị trí ArmorStand
        Location standLocation = caster.getLocation()
                .add(caster.getLocation().getDirection().multiply(-1)) // Sau lưng 1 block
                .subtract(0, 3, 0); // Dưới mặt đất 3 block

        // Lưu vị trí ban đầu của ArmorStand
        Location initialLocation = standLocation.clone();

        // Spawn ArmorStand
        ArmorStand armorStand = caster.getWorld().spawn(standLocation, ArmorStand.class);
        armorStand.setGravity(false);
        armorStand.setInvisible(false);
        armorStand.setMarker(true);
        ItemStack paperItem = new ItemStack(Material.PAPER);
        ItemMeta paperMeta = paperItem.getItemMeta();
        if (paperMeta != null) {
            paperMeta.setCustomModelData(167807);
            paperItem.setItemMeta(paperMeta);
        }

        armorStand.getEquipment().setHelmet(paperItem);

        // Animation: Chồi lên trong 5 giây
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks >= duration) {
                    deactivateSkill(caster);
                    this.cancel();
                    return;
                }

                // Tăng vị trí Y của ArmorStand
                if (standLocation.getY() < initialLocation.getY() + maxHeight) {
                    standLocation.add(0, yIncrement, 0);
                    armorStand.teleport(standLocation);
                }

                ticks++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L);

        // **Chờ 5 giây, sau đó bắt đầu hút mục tiêu**
        new BukkitRunnable() {
            @Override
            public void run() {
                checkmuctieuxungquanh(armorStand, caster);
            }
        }.runTaskLater(Main.getPlugin(), 100L); // 5 giây delay (100 ticks)
        deactivateSkill(caster);
    }

    private void checkmuctieuxungquanh(ArmorStand armorstand, Player caster) {
        int levelSkill = SkillManager.getLevelSkill(caster, name);
        double radius = 2 + levelSkill;
        int duration = 2 + levelSkill; // 5 giây kéo mục tiêu

        new BukkitRunnable() {
            int ticksElapsed = 0;

            @Override
            public void run() {
                Location center = armorstand.getLocation();
                boolean isExploding = ticksElapsed >= duration * 20 || !armorstand.isValid();

                // Nếu đã đến thời điểm nổ
                if (isExploding) {
                    armorstand.getWorld().createExplosion(center, 0F, false, false);
                    armorstand.remove();
                    cancel();
                }

                // Duyệt tất cả entity chỉ 1 lần
                for (Entity entity : center.getWorld().getNearbyEntities(center, radius, radius, radius)) {
                    if (!(entity instanceof LivingEntity) || entity == caster || SkillManager.isTargetInParty(caster, (LivingEntity) entity)) {
                        continue;
                    }

                    LivingEntity target = (LivingEntity) entity;

                    if (target instanceof ArmorStand || (target instanceof Player && target.equals(caster))) {
                        continue;
                    }

                    if (isExploding) {

                        DamageSystem.dealDamage(caster, target, damage, true, false, 1.7);
                        Vector knockback = target.getLocation().toVector().subtract(center.toVector()).normalize().multiply(1.2);
                        knockback.setY(0.4); // Hất nhẹ lên để làm mượt knockback
                        target.setVelocity(knockback);
                    } else {
                        // Khi chưa nổ, hút mục tiêu vào trung tâm
                        Vector pullVector = center.toVector().subtract(target.getLocation().toVector()).normalize().multiply(0.01);
                        target.setVelocity(pullVector);
                    }
                }

                if (!isExploding) {
                    createWhirlpoolEffect(armorstand, ticksElapsed, radius);
                    ticksElapsed++;
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Chạy mỗi tick
    }

    private void createWhirlpoolEffect(ArmorStand armorstand, int ticksElapsed, double radius) {
        Location center = armorstand.getLocation();

        for (double angle = 0; angle < 2 * Math.PI; angle += Math.PI / 8) {
            double x = radius * Math.cos(angle);
            double z = radius * Math.sin(angle);
            Location particleLoc = center.clone().add(x, 0.1, z); // Hạ thấp xuống gần đất

            // Hiệu ứng vòng tròn cố định
            armorstand.getWorld().spawnParticle(org.bukkit.Particle.SPELL_WITCH, particleLoc, 0, 0, 0, 0, 0.05);

            // Hiệu ứng xoắn ốc sát mặt đất
            for (double step = 0; step <= 1; step += 0.15) {
                double spiralAngle = angle + step * Math.PI * 2; // Tạo vòng xoắn quanh tâm
                double spiralX = radius * Math.cos(spiralAngle) * (1 - step);
                double spiralZ = radius * Math.sin(spiralAngle) * (1 - step);

                double curveY = Math.sin(step * Math.PI) * 0.2; // Giảm độ cao xoắn ốc

                Location pullLoc = center.clone().add(spiralX, 0.1 + curveY, spiralZ); // Sát đất hơn
                armorstand.getWorld().spawnParticle(org.bukkit.Particle.CRIT_MAGIC, pullLoc, 0, 0, 0, 0, 0.05);
            }
        }
    }


}
