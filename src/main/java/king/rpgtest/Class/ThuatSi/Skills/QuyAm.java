package king.rpgtest.Class.ThuatSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import static king.rpgtest.SkillSystem.SkillManager.LayTargetTrongTamNhin;

public class QuyAm extends Skill {

    public QuyAm(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast);
    }


    @Override
    public void use(Player caster) {
        // Lấy target trong tầm nhìn
        LivingEntity target = LayTargetTrongTamNhin(caster, 10);
        if (target == null) return;

        // Tạo ArmorStand đầu tiên bay đến target
        ArmorStand projectileStand = (ArmorStand) caster.getWorld().spawn(caster.getEyeLocation(), ArmorStand.class);
        projectileStand.setInvisible(true);
        projectileStand.setSmall(true);
        projectileStand.setMarker(true);
        projectileStand.setGravity(false);

        ItemStack paperItem = new ItemStack(Material.PAPER);
        ItemMeta meta = paperItem.getItemMeta();
        meta.setCustomModelData(123); // Model data ID 123
        paperItem.setItemMeta(meta);
        projectileStand.getEquipment().setHelmet(paperItem);

        // Hướng và tốc độ bay của ArmorStand
        Vector direction = caster.getLocation().getDirection().normalize().multiply(0.5);

        new BukkitRunnable() {
            double distanceTraveled = 0;

            @Override
            public void run() {
                if (projectileStand.isDead() || distanceTraveled >= 10) {
                    projectileStand.remove();
                    cancel();
                    return;
                }

                projectileStand.teleport(projectileStand.getLocation().add(direction));

                // Kiểm tra va chạm với target
                if (projectileStand.getLocation().distance(target.getLocation()) < 1) {
                    projectileStand.remove();
                    attachFollowerToTarget(target, caster);
                    this.cancel();
                    return;
                }

                distanceTraveled += direction.length();
            }
        }.runTaskTimer(Main.getPlugin(), 0, 1); // Chạy mỗi tick
    }

    // Hàm tạo ArmorStand đi theo target trong 10 giây và hồi máu cho caster
    private void attachFollowerToTarget(LivingEntity target, Player caster) {
        ArmorStand followerStand = (ArmorStand) target.getWorld().spawn(target.getLocation(), ArmorStand.class);
        followerStand.setInvisible(true);
        followerStand.setMarker(true);
        followerStand.setGravity(false);

        ItemStack paperItem = new ItemStack(Material.PAPER);
        ItemMeta meta = paperItem.getItemMeta();
        meta.setCustomModelData(123);
        paperItem.setItemMeta(meta);
        followerStand.getEquipment().setHelmet(paperItem);

        // Cho ArmorStand đi theo target trong 10 giây
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (PlayerDeathManager.isPlayerDead(caster.getUniqueId())){
                    returnToCaster(caster, followerStand); // Truyền caster vào đây
                    this.cancel();
                    return;
                }

                if (PlayerDeathManager.isPlayerDead(target.getUniqueId())){
                    returnToCaster(caster, followerStand); // Truyền caster vào đây
                    this.cancel();
                    return;
                }
                if (ticks >= 200) { // 10 giây (20 ticks mỗi giây)
                    returnToCaster(caster, followerStand); // Truyền caster vào đây
                    this.cancel();
                    return;
                }

                followerStand.teleport(target.getLocation().add(0, 1, 0));
                ticks++;
            }
        }.runTaskTimer(Main.getPlugin(), 0, 1);
    }

    // Hàm để ArmorStand bay về caster và hồi máu cho caster
    private void returnToCaster(Player caster, ArmorStand followerStand) { // Thay đổi tham số ở đây
        Vector direction = caster.getLocation().toVector().subtract(followerStand.getLocation().toVector()).normalize().multiply(0.5);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (followerStand.isDead() || followerStand.getLocation().distance(caster.getLocation()) < 1) {
                    followerStand.remove();
                    caster.setHealth(Math.min(caster.getMaxHealth(), caster.getHealth() + 4)); // Hồi máu cho caster
                    this.cancel();
                    return;
                }

                followerStand.teleport(followerStand.getLocation().add(direction));
            }
        }.runTaskTimer(Main.getPlugin(), 0, 1);
    }
}
