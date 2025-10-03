package king.rpgtest.Class.KiSi.Skills;

import king.rpgtest.Class.KiSi.KiSiListener;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import king.rpgtest.effect.EffectManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.*;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Map;

public class AnhDungBatNhay extends Skill {

    public AnhDungBatNhay(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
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

        // Nhảy về phía trước (3m)
        Vector jumpDirection = player.getLocation().getDirection().multiply(1.5).setY(1);
        player.setVelocity(jumpDirection); // Nhảy theo hướng

        // Chạy kiểm tra tiếp đất sau 1 tick (0.05 giây)
        new BukkitRunnable() {
            @Override
            public void run() {
                // Kiểm tra tiếp đất sau 10 ticks (0.5 giây)
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        if (player.isOnGround()) {
                            onLand(player); // Gọi khi tiếp đất
                            cancel(); // Dừng task
                        }
                    }
                }.runTaskTimer(Main.getPlugin(), 0, 2); // Kiểm tra mỗi 2 tick (0.1 giây)
            }
        }.runTaskLater(Main.getPlugin(), 10); // Trì hoãn 1 tick để đảm bảo người chơi đã nhảy
    }

    private void onLand(Player player) {
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        int levelSkill = playerData.getSkillLevel(name);
        int radius = (levelSkill == 1) ? 3 : (levelSkill == 3) ? 4 : (levelSkill == 5) ? 6 : 1;
        Location location = player.getLocation();
        SkillManager.itemdisplaySkill(player,null, Material.PAPER, 191100, 191107, 4,90,0,0,0);
        SkillManager.itemdisplaySkill(player, player.getLocation(), Material.PAPER, 2508, 2513, 3,0,0,0,0);
        EffectManager.LapLanhXungQuanhPlayer(player, KiSiListener.kiSi_color,30);
        player.swingMainHand();

        for (Entity entity : location.getWorld().getNearbyEntities(location, radius, radius, radius)) {
            if (!(entity instanceof LivingEntity target)) continue;
            if (target instanceof ArmorStand) continue;
            if (target.equals(player)) continue;

            // Log để kiểm tra entity

            // Tính sát thương và gây damage
            int finaldmg = DamageSystem.dealDamage(player, target, damage, true, false, 1.5);

            target.setVelocity(target.getVelocity().add(new Vector(0, 0.5, 0)));
        }


        deactivateSkill(player);
    }

}
