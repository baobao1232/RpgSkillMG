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

import java.util.Map;

public class VongQuangDien extends Skill {

    public VongQuangDien(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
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

    private void ThucHienSkill(Player player){
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        int levelSkill = playerData.getSkillLevel(name);

        int duration = (levelSkill == 1) ? 5 : (levelSkill == 2) ? 7 : (levelSkill == 3) ? 9 : (levelSkill == 4) ? 11 : (levelSkill == 5) ? 13 : (levelSkill == 6) ? 15 : 5;

        int radius = (levelSkill == 1) ? 1 : (levelSkill == 3) ? 2 : (levelSkill == 5) ? 3 : (levelSkill == 6) ? 4 : 2; // Bán kính của vòng particles
        int particlesCount = 20; // Số lượng particles tạo ra
        SkillManager.itemdisplaySkill(player, null, Material.PAPER, 1311301, 1311304, radius, 0, 0, 0, duration);
        new BukkitRunnable() {
            double angle = 0;
            int ticks = 0;

            @Override
            public void run() {
                Bukkit.getLogger().info("Skill Duration: " + duration);
                Bukkit.getLogger().info("Ticks Running: " + ticks);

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


                // Gây sát thương cho các sinh vật trong bán kính vòng particles
                for (Entity entity : player.getNearbyEntities(radius, radius, radius)) {

                    if (entity instanceof ArmorStand){
                        continue;
                    }
                    if (entity instanceof LivingEntity && !(entity instanceof Player) && entity.getLocation().distance(center) <= radius) {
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
