package king.rpgtest.Class.XaThu.Skills;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Map;

public class LienHoanTien extends Skill {
    public LienHoanTien(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }

    private final int damage = super.getDamage();
    private final String name = super.getName();

    @Override
    public void use(Player caster) {
        Bukkit.getLogger().info("Kich hoat");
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

    public void ThucHienSkill(Player caster){

        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        var session=king.rpgtest.SkillSystem.ExecutionSession.capture(caster);
        int numBullets = playerData.getSkillLevel(name) * 3; // Số đạn sẽ bằng level của skill * 3
        double maxDistance = 10.0; // Đạn bay tối đa 10m
        double bulletSpeed = 2.2; // Tốc độ bay của đạn

        // Tạo ItemStack cho đạn với CustomModelData
        ItemStack bulletItem = new ItemStack(Material.PAPER);
        ItemMeta meta = bulletItem.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(90106);
            bulletItem.setItemMeta(meta);
        }

        List<Player> partyMembers = PartyManager.getPartyMembers(caster);
        caster.getWorld().playSound(caster.getLocation(), "entity.arrow.shoot", 1.0f, 1.0f);

        // Sử dụng một runnable để bắn viên đạn
        new BukkitRunnable() {
            int count = 0;

            @Override
            public void run() {
                if(!session.valid()){cancel();return;}
                if (count >= numBullets) {
                    deactivateSkill(caster);
                    cancel(); // Dừng nếu đã bắn đủ số đạn
                    return;
                }

                // Lấy vị trí tay phải của người chơi
                Location eyeLocation = caster.getEyeLocation();
                Vector direction = eyeLocation.getDirection().normalize().multiply(bulletSpeed);
                Vector right = direction.clone().crossProduct(new Vector(0, 1, 0)).normalize().multiply(0.5);

                // Định vị trí đạn với độ lệch ngẫu nhiên
                double randomXOffset = (Math.random() - 0.5) * 0.5;
                double randomYOffset = (Math.random() - 0.5) * 0.5;
                double randomZOffset = (Math.random() - 0.5) * 0.5;
                Location bulletSpawnLoc = eyeLocation.clone().add(right).add(randomXOffset, randomYOffset, randomZOffset);

                // Spawn ItemDisplay cho viên đạn
                ItemDisplay bullet = (ItemDisplay) caster.getWorld().spawn(bulletSpawnLoc, ItemDisplay.class);
                bullet.setItemStack(bulletItem);
                bullet.setGravity(false);

                // Phát âm thanh mỗi khi bắn viên đạn
                bullet.getWorld().playSound(bullet.getLocation(), "entity.arrow.shoot", 1.0f, 1.0f);

                // Tạo runnable để xử lý ray tracing
                new BukkitRunnable() {
                    double distanceTravelled = 0;

                    @Override
                    public void run() {
                        if(!session.valid()||!bullet.isValid()){bullet.remove();cancel();return;}
                        // Cập nhật vị trí đạn
                        bullet.teleport(bullet.getLocation().add(direction));

                        // Kiểm tra va chạm bằng ray trace
                        RayTraceResult result = bullet.getWorld().rayTrace(bullet.getLocation(), direction, 0.5, FluidCollisionMode.NEVER, true, 0.5, entity -> entity instanceof LivingEntity && entity != caster);

                        if (result != null) {
                            // Xử lý va chạm
                            if (result.getHitEntity() instanceof LivingEntity) {
                                LivingEntity hitEntity = (LivingEntity) result.getHitEntity();

                                // Kiểm tra nếu hitEntity là thành viên trong party
                                if (!(hitEntity instanceof Player && partyMembers.contains((Player) hitEntity))) {

                                    DamageSystem.dealDamage(caster, hitEntity, damage,true, false, 1.4);

                                    bullet.getWorld().createExplosion(bullet.getLocation(), 0, false, false);
                                    bullet.remove();
                                    cancel();
                                }
                            } else if (result.getHitBlock() != null) {
                                bullet.getWorld().createExplosion(bullet.getLocation(), 0, false, false);
                                bullet.remove();
                                cancel();
                            }
                        }

                        // Kiểm tra khoảng cách bay
                        distanceTravelled += bulletSpeed; // Tăng khoảng cách bay
                        if (distanceTravelled >= maxDistance) {
                            bullet.remove();
                            cancel();
                        }
                    }
                }.runTaskTimer(Main.getPlugin(), 0, 1); // Chạy kiểm tra va chạm mỗi tick

                count++; // Tăng số lượng viên đạn sau khi đã bắn một viên
            }
        }.runTaskTimer(Main.getPlugin(), 0, 2); // Bắn mỗi 2 ticks
        deactivateSkill(caster);
    }

}
