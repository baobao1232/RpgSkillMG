package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.Class.PhapSuNguyenTo.PhapSuNguyenToListener;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class VongQuangDien extends Skill {

    public VongQuangDien(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast);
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

    private void ThucHienSkill(Player player){
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        int levelSkill = playerData.getSkillLevel(name);

        int duration = (levelSkill == 1) ? 5 : (levelSkill == 2) ? 7 : (levelSkill == 3) ? 9 : (levelSkill == 4) ? 11 : (levelSkill == 5) ? 13 : (levelSkill == 6) ? 15 : 5;

        int radius = (levelSkill == 1) ? 1 : (levelSkill == 3) ? 2 : (levelSkill == 5) ? 3 : (levelSkill == 6) ? 4 : 2; // Bán kính của vòng particles
        int particlesCount = 20; // Số lượng particles tạo ra

        new BukkitRunnable() {
            double angle = 0;
            int ticks = 0;

            @Override
            public void run() {
                System.out.println("Skill Duration: " + duration);
                System.out.println("Ticks Running: " + ticks);

                if (PlayerDeathManager.isPlayerDead(player.getUniqueId())){
                    deactivateSkill(player);
                    cancel();
                    return;
                }

                if (ticks >= duration * 20 || !player.isOnline()) {
                    deactivateSkill(player);
                    cancel();
                    return;
                }

                Location center = player.getLocation();
                World world = player.getWorld();

                // Tạo particles xung quanh người chơi
                for (int i = 0; i < particlesCount; i++) {
                    double radians = Math.toRadians(angle + i * (360.0 / particlesCount));
                    double x = center.getX() + radius * Math.cos(radians);
                    double z = center.getZ() + radius * Math.sin(radians);

                    Location particleLocation = new Location(world, x, center.getY() + 1.5, z);

                    world.spawnParticle(
                            Particle.DUST_COLOR_TRANSITION,
                            particleLocation,
                            1,          // Số lượng particle
                            0, 0, 0,    // Offset (không di chuyển ngẫu nhiên)
                            1,          // Tốc độ (1 là phù hợp để kích hoạt transition)
                            new Particle.DustTransition(PhapSuNguyenToListener.phapsu_Color, Color.WHITE, 1) // Màu chính và màu chuyển tiếp
                    );
                }

                // Gây sát thương cho các sinh vật trong bán kính vòng particles
                for (Entity entity : player.getNearbyEntities(radius, radius, radius)) {

                    if (entity instanceof ArmorStand){
                        continue;
                    }
                    if (entity instanceof LivingEntity && !(entity instanceof Player) && entity.getLocation().distance(center) <= radius) {
                        int finaldmg = SkillManager.tinhDmgSkill(player, damage, name, 1.2, (LivingEntity) entity);
                        SkillManager.gaydmgSkill(player, (LivingEntity) entity, finaldmg);
                        Vector direction = entity.getLocation().toVector().subtract(center.toVector()).normalize().multiply(1.0);
                        direction.setY(0.6); // Hất ngược lên
                        entity.setVelocity(direction);
                    }
                }

                angle += 10; // Tăng giá trị của góc để particles chạy quanh vòng
                ticks++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Lặp lại mỗi tick
        deactivateSkill(player);
    }
}
