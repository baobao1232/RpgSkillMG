package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import king.rpgtest.effect.EffectManager;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

import static king.rpgtest.Class.PhapSuNguyenTo.PhapSuNguyenToListener.phapsu_Color;

public class MuaSaoBang extends Skill {

    public MuaSaoBang(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast, prerequisites, sound);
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

    public void ThucHienSkill(Player caster) {
        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        int levelSkill = playerData.getSkillLevel(name);
        int radius = levelSkill + 2;

        spawnMeteorRain(caster, damage, radius);
    }

    public static void spawnMeteorRain(Player caster, int damage, int radius) {
        World world = caster.getWorld();
        if (world == null) return;

        Location targetLoc = caster.getLocation().clone();
        EffectManager.VongTronBungRa(caster, caster.getLocation().clone().add(0,1,0), radius,1.0, 100,phapsu_Color, 0);
// 👉 Lấy hướng ngang (XZ) bỏ trục Y để không bị ảnh hưởng ngửa mặt
        Vector facing = caster.getLocation().getDirection();
        facing.setY(0).normalize(); // bỏ Y để giữ hướng ngang

// 👉 Vector bên phải theo hướng ngang
        Vector right = facing.clone().crossProduct(new Vector(0, 1, 0)).normalize();

        Location spawnLoc = targetLoc.clone()
                .add(right.multiply(7)) // bên phải
                .add(0, 25, 0);         // trên cao

        Vector direction = targetLoc.toVector().subtract(spawnLoc.toVector()).normalize().multiply(1.7);

        ItemDisplay display = SkillManager.createItemDisplay(
                targetLoc, Material.PAPER, 2718, 6.0f, true, Color.ORANGE,
                0f, 0f, 15f); // rotateZ = 15 độ, giữ nguyên xoay ban đầu

        if (display == null) {
            caster.sendMessage("§cLỗi tạo meteor");
            return;
        }

        new BukkitRunnable() {
            Location currentLoc = spawnLoc.clone();

            @Override
            public void run() {
                currentLoc.add(direction);
                display.teleport(currentLoc);

                Block block = currentLoc.getBlock();
                Material blockType = block.getType();

                if (blockType != Material.AIR && blockType.isSolid()) {
                    triggerMeteorEffect(currentLoc, caster, radius, targetLoc, world, display, damage);
                    cancel();
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L);
    }

    private static void triggerMeteorEffect(Location impactLoc, Player caster, int radius,
                                            Location targetLoc, World world, ItemDisplay display, int damage) {
        List<Block> frozenBlocks = new ArrayList<>();

        // ❄️ Đóng băng block WATER trong vùng
        for (int x = -radius; x <= radius; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -radius; z <= radius; z++) {
                    Block b = impactLoc.clone().add(x, y, z).getBlock();
                    if (b.getType() == Material.WATER) {
                        b.setType(Material.FROSTED_ICE);
                        frozenBlocks.add(b);
                    }
                }
            }
        }

        // 🌨️ Particle tuyết
        world.spawnParticle(Particle.SNOWFLAKE, impactLoc.clone().add(0, 1, 0),
                100, radius, 1, radius, 0.05);

        // ⏳ Gỡ băng sau 2 giây
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Block b : frozenBlocks) {
                    if (b.getType() == Material.FROSTED_ICE) {
                        b.setType(Material.WATER);
                    }
                }
            }
        }.runTaskLater(Main.getPlugin(), 40L);

        // 💥 Gây damage và slow cho entity trong vùng
        for (Entity entity : world.getNearbyEntities(impactLoc, radius, radius, radius)) {
            if (entity instanceof LivingEntity target) {
                if (target.equals(caster)) continue;

                DamageSystem.dealDamage(caster, target, damage, true, false, 1.7);

                target.addPotionEffect(new PotionEffect(
                        PotionEffectType.SLOWNESS, 60, 1)); // 3 giây slow cấp 1
            }
        }

        // 🔥 Gọi hiệu ứng skill
        SkillManager.itemdisplaySkill(caster, targetLoc,
                Material.PAPER, 2719, 2725, radius, 0, 0, 0, 0);

        display.remove();
    }

}
