package king.rpgtest.Class.ThuatSi.Skills;

import king.rpgtest.Class.ThuatSi.ThuatSiListener;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Map;

public class HuyetPhe extends Skill {

    public HuyetPhe(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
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

    private void ThucHienSkill(Player caster){

        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        int levelSkill = playerData.getSkillLevel(name);
        int duration = 3 + levelSkill;
        int distance = 8 + levelSkill;
        ItemStack arrowItem = new ItemStack(Material.PAPER);
        ItemMeta meta = arrowItem.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(123); // Tùy chỉnh model ID
            arrowItem.setItemMeta(meta);
        }

        // Tạo ItemDisplay thay cho Item
        ItemDisplay arrow = caster.getWorld().spawn(caster.getEyeLocation(), ItemDisplay.class);
        arrow.setItemStack(arrowItem);
        arrow.setGravity(false); // Không rơi xuống

        Vector direction = caster.getLocation().getDirection().normalize().multiply(0.9);
        Buff HuyetPheDebuff = new Buff(name, "None", 0, duration, Buff.BuffType.DEBUFF);

        new BukkitRunnable() {
            double distanceTraveled = 0;
            double angle = 0;  // Để tạo hiệu ứng lượn sóng

            @Override
            public void run() {
                if (PlayerDeathManager.isPlayerDead(caster.getUniqueId())) {
                    deactivateSkill(caster);
                    arrow.remove();
                    cancel();
                    return;
                }

                if (!arrow.isValid() || distanceTraveled >= distance) {
                    deactivateSkill(caster);
                    arrow.remove();
                    cancel();
                    return;
                }


                // Tạo hiệu ứng lượn sóng cho mũi tên
                double amplitude = 0.2; // Độ rộng của sóng (sự thay đổi theo chiều ngang)
                double waveSpeed = Math.PI / 8; // Tốc độ thay đổi sóng

                // Tính toán độ lệch sóng theo chiều ngang (X, Y) và chiều dọc (Z)
                angle += waveSpeed; // Thay đổi góc để tạo hiệu ứng sóng
                double xOffset = Math.cos(angle) * amplitude;
                double yOffset = Math.sin(angle) * amplitude;

                // Di chuyển ItemDisplay vẫn giữ hướng thẳng nhưng có lượn sóng
                arrow.teleport(arrow.getLocation().add(direction.getX() + xOffset, direction.getY() + yOffset, direction.getZ()));

                // Phát hiệu ứng hạt màu đen bay theo mũi tên
                arrow.getWorld().spawnParticle(
                        Particle.REDSTONE,
                        arrow.getLocation().add(xOffset, yOffset, 0),
                        1, 0, 0, 0, 0,
                        new Particle.DustOptions(ThuatSiListener.thuatsi_Color, 1)
                );

                // Kiểm tra trúng mục tiêu
                for (Entity entity : arrow.getNearbyEntities(0.2, 0.2, 0.2)) {
                    if (entity instanceof LivingEntity && entity != caster) {
                        LivingEntity target = (LivingEntity) entity;

                        if(SkillManager.isTargetInParty(caster, target)){
                            continue;
                        }
                        if (!Buff.hasBuff((Player) entity, name)){
                            deactivateSkill(caster);
                            this.cancel();
                            return;
                        }
                        HuyetPheDebuff.apply(target);
                        DamageSystem.dealDamage(caster, target, damage, true, false, 1.3);
                        target.addPotionEffect(new PotionEffect(PotionEffectType.POISON, duration * 20, 3));
                        target.addPotionEffect(new PotionEffect(PotionEffectType.CONFUSION, duration * 20, 3));
                        arrow.remove();
                        cancel();
                        return;
                    }
                }

                distanceTraveled += direction.length();
            }
        }.runTaskTimer(Main.getPlugin(), 0, 1);
        deactivateSkill(caster);
    }
}
