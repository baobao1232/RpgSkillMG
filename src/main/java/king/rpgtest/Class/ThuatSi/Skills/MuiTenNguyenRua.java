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
import org.bukkit.Location;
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

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class MuiTenNguyenRua extends Skill {

    public MuiTenNguyenRua(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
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

    public void ThucHienSkill(Player caster){
        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        int levelSkill = playerData.getSkillLevel(name);

        int duration = 1 + levelSkill;

        // Tạo một ItemStack với CustomModelData
        ItemStack itemStack = new ItemStack(Material.PAPER);
        ItemMeta meta = itemStack.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(123);
            itemStack.setItemMeta(meta);
        }

        // Tạo ItemDisplay
        ItemDisplay itemDisplay = caster.getWorld().spawn(caster.getEyeLocation(), ItemDisplay.class);
        itemDisplay.setItemStack(itemStack);

        Vector direction = caster.getEyeLocation().getDirection().normalize().multiply(1.5);
        Buff MuiTenNguyenRua = new Buff(name, "None", 0, duration, Buff.BuffType.DEBUFF);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (PlayerDeathManager.isPlayerDead(caster.getUniqueId())) {
                    deactivateSkill(caster);
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                if (!itemDisplay.isValid()) {
                    deactivateSkill(caster);
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                itemDisplay.setVelocity(direction);
                itemDisplay.teleport(itemDisplay.getLocation().add(direction));

                if (itemDisplay.getLocation().distance(caster.getLocation()) > 10) {
                    deactivateSkill(caster);
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                for (Entity entity : itemDisplay.getNearbyEntities(0.2,0.2,0.2)) {
                    if (entity instanceof LivingEntity && entity != caster) {
                        LivingEntity target = (LivingEntity) entity;

                        if (SkillManager.isTargetInParty(caster, target)){
                            continue;
                        }

                        DamageSystem.dealDamage(caster, target, damage, true, false, 1.2);
                        applyRandomEffectOrExplosion(caster, (LivingEntity) target, duration); // Áp dụng hiệu ứng ngẫu nhiên hoặc vụ nổ
                        MuiTenNguyenRua.apply((LivingEntity) target);
                        itemDisplay.remove();
                        cancel();
                        return;
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L);
        deactivateSkill(caster);
    }

    private void applyRandomEffectOrExplosion(Player caster, LivingEntity target, int duration) {
        // Random từ 0-99
        int random = new Random().nextInt(100);

        // Tính case group từ random
        int group = (random < 20) ? 0 : (random < 40) ? 1 : (random < 70) ? 2 : (random < 80) ? 3 : 4;

        switch (group) {
            case 0: // Poison (20%)
                applyPotionEffect(target, PotionEffectType.POISON, duration);
                break;
            case 1: // Blindness (20%)
                applyPotionEffect(target, PotionEffectType.BLINDNESS, duration);
                break;
            case 2: // Confusion (30%)
                applyPotionEffect(target, PotionEffectType.CONFUSION, duration);
                break;
            case 3: // ExplodeAndKnockback (10%)
                explodeAndKnockback(target, duration);
                break;
            case 4: // Particle Trap (10%)
                createParticleTrap(caster, target.getLocation(), duration, 5); // Bán kính = 5, thời gian hoạt động = 5 giây
                break;
        }
    }


    private void applyPotionEffect(LivingEntity target, PotionEffectType effectType, int duration) {
        target.addPotionEffect(new PotionEffect(effectType, duration * 20, 2));
    }

    private void explodeAndKnockback(LivingEntity target, double radius) {
        SkillManager.itemdisplaySkill(target,null, Material.PAPER,2726,2731,1,0,0,0,0);
        for (Entity entity : target.getWorld().getNearbyEntities(target.getLocation(), radius, radius, radius)) {
            if (entity instanceof LivingEntity) {
                Vector knockback = entity.getLocation().toVector().subtract(target.getLocation().toVector()).normalize().multiply(1.0);
                knockback.setY(0.6);
                entity.setVelocity(knockback);
            }
        }
    }

    private void createParticleTrap(Player caster, Location center, double radius, int delaySeconds) {
        // Tạo hiệu ứng particles
        new BukkitRunnable() {
            int timer = 0;
            boolean expanding = true;  // Cờ để kiểm soát giai đoạn bung ra hoặc thu vào
            int pullTimer = 0;  // Bộ đếm thời gian thu vào
            double currentRadius = 0; // Bán kính hiện tại để điều chỉnh kích thước của các particles
            boolean pulling = false;  // Cờ để xác định khi nào bắt đầu kéo entity vào

            @Override
            public void run() {
                // Đảm bảo hiệu ứng sẽ hoạt động sau một khoảng thời gian delay
                if (timer >= delaySeconds * 20) { // Sau `delaySeconds` giây
                    // Bắt đầu thu vào ngay lập tức khi particles bắt đầu thu lại
                    if (expanding) {
                        expanding = false;  // Chuyển sang thu vào
                        pulling = true;  // Bắt đầu kéo entity vào
                    }
                }

                // Tính bán kính hiện tại dựa trên giai đoạn bung ra hay thu vào
                if (expanding) {
                    // Bung ra nhanh chóng trong vòng 1 giây
                    currentRadius = radius * Math.min(1, (timer / (1.0 * 20.0))); // Tăng dần bán kính từ 0 đến radius trong 1 giây
                } else {
                    // Thu vào ngay lập tức khi bắt đầu thu lại
                    currentRadius = radius * (1 - (pullTimer / (2.0 * 20.0))); // Giảm bán kính từ radius về 0 trong 2 giây
                }

                // Hiển thị particle theo hình tròn
                for (int angle = 0; angle < 360; angle += 10) {
                    double radians = Math.toRadians(angle);
                    double x = center.getX() + currentRadius * Math.cos(radians);
                    double z = center.getZ() + currentRadius * Math.sin(radians);
                    center.getWorld().spawnParticle(
                            Particle.REDSTONE,  // Loại particle
                            x, center.getY(), z,  // Vị trí
                            1,  // Số lượng particle mỗi lần spawn
                            new Particle.DustOptions(ThuatSiListener.thuatsi_Color, 1)  // Màu và độ sáng của particle
                    );                }

                // Kéo các entity vào ngay lập tức khi bắt đầu thu vào
                if (pulling) {
                    pullEntitiesToCenter(caster, center, radius);  // Kéo các entity về tâm
                    pullTimer++; // Tăng bộ đếm thời gian thu vào

                    // Sau 2 giây (40 ticks), dừng thu vào
                    if (pullTimer >= 40) { // 40 ticks = 2 giây
                        cancel(); // Hủy công việc
                        return;
                    }
                }

                timer++;  // Tăng bộ đếm thời gian chung
            }
        }.runTaskTimer(Main.getPlugin(), 0, 1);  // Khởi chạy task
    }

    private void pullEntitiesToCenter(Player caster,Location center, double radius) {
        for (Entity entity : center.getWorld().getNearbyEntities(center, radius, radius, radius)) {
            if (entity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) entity;
                if (SkillManager.isTargetInParty(caster, livingEntity) || livingEntity == caster){
                    continue;
                }
                // Kéo về tâm
                Vector pullVector = center.toVector().subtract(livingEntity.getLocation().toVector()).normalize().multiply(1); // Tăng tốc độ kéo
                livingEntity.setVelocity(pullVector);
            }
        }
    }


}
