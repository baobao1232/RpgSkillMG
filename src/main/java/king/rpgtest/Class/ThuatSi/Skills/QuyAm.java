package king.rpgtest.Class.ThuatSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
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
        deactivateSkill(caster);
        // Lấy target trong tầm nhìn
        LivingEntity target = LayTargetTrongTamNhin(caster, 10);
        if (target == null || !target.isValid()) return; // Kiểm tra target hợp lệ

        // Tạo ArmorStand đầu tiên bay đến target
        ArmorStand projectileStand = (ArmorStand) caster.getWorld().spawn(caster.getEyeLocation(), ArmorStand.class);
        projectileStand.setInvisible(true);
        projectileStand.setSmall(true);
        projectileStand.setMarker(true);
        projectileStand.setGravity(false);

        // Đặt mô hình cho ArmorStand
        ItemStack paperItem = new ItemStack(Material.PAPER);
        ItemMeta meta = paperItem.getItemMeta();
        meta.setCustomModelData(123); // Model data ID 123
        paperItem.setItemMeta(meta);
        projectileStand.getEquipment().setHelmet(paperItem);

        // Hướng và tốc độ bay của ArmorStand
        Vector direction = target.getLocation().add(0, 0.5, 0) // Nhắm vào giữa thân target
                .toVector()
                .subtract(projectileStand.getLocation().toVector())
                .normalize()
                .multiply(0.7); // Tốc độ bay


        // Runnable để xử lý di chuyển
        new BukkitRunnable() {
            double distanceTraveled = 0;

            @Override
            public void run() {
                // Kiểm tra trạng thái của target và caster
                if (!target.isValid() || !caster.isOnline() || projectileStand.isDead()) {
                    deactivateSkill(caster);
                    projectileStand.remove();
                    this.cancel();
                    return;
                }

                // Nếu vượt quá khoảng cách tối đa hoặc ArmorStand bị xóa
                if (distanceTraveled >= 15) {
                    deactivateSkill(caster);
                    projectileStand.remove();
                    this.cancel();
                    return;
                }

                // Di chuyển ArmorStand
                projectileStand.teleport(projectileStand.getLocation().add(direction));

                // Kiểm tra va chạm với target
                if (projectileStand.getLocation().distance(target.getLocation()) < 1) {
                    if (target != caster){
                        projectileStand.remove();

                        // Phát âm thanh khi va chạm
                        target.getWorld().playSound(target.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);

                        // Thực hiện hành động khi va chạm
                        attachFollowerToTarget(target, caster);
                        deactivateSkill(caster);
                        this.cancel();
                        return;
                    }
                }

                // Tăng khoảng cách đã di chuyển
                distanceTraveled += direction.length();
            }
        }.runTaskTimer(Main.getPlugin(), 0, 1); // Chạy mỗi tick
    }


    // Hàm tạo ArmorStand đi theo target trong 10 giây và hồi máu cho caster
    private void attachFollowerToTarget(LivingEntity target, Player caster) {
        deactivateSkill(caster);
        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        int levelSkill = playerData.getSkillLevel(name);
        int duration = 5 + levelSkill;

        ArmorStand followerStand = (ArmorStand) target.getWorld().spawn(target.getLocation(), ArmorStand.class);
        followerStand.setInvisible(true);
        followerStand.setMarker(true);
        followerStand.setGravity(false);

        ItemStack paperItem = new ItemStack(Material.PAPER);
        ItemMeta meta = paperItem.getItemMeta();
        meta.setCustomModelData(123);
        paperItem.setItemMeta(meta);
        followerStand.getEquipment().setHelmet(paperItem);
        if(target instanceof Player){
            Buff deBuffQuyAm = new Buff(name, "none", 0, duration, Buff.BuffType.DEBUFF);
            deBuffQuyAm.apply(target);
            caster.sendMessage("phai");
        }

        caster.sendMessage("khong");

        // Cho ArmorStand đi theo target trong 10 giây
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (PlayerDeathManager.isPlayerDead(caster.getUniqueId())){
                    followerStand.remove();
                    this.cancel();
                    return;
                }

                if (PlayerDeathManager.isPlayerDead(target.getUniqueId())){
                    returnToCaster(caster, followerStand);
                    Buff.removeBuffByName((Player) target, name);
                    this.cancel();
                    return;
                }

                if (target instanceof Player && !Buff.hasBuff((Player) target, name)){
                    returnToCaster(caster, followerStand);
                    this.cancel();
                    return;
                }

                if (ticks >= duration * 20) { // 10 giây (20 ticks mỗi giây)
                    returnToCaster(caster, followerStand); // Truyền caster vào đây
                    this.cancel();
                    return;
                }


                followerStand.teleport(target.getLocation().add(0, 1, 0));
                ticks++;
            }
        }.runTaskTimer(Main.getPlugin(), 0, 1);

        new BukkitRunnable() {
            int seconds = 0;

            @Override
            public void run() {
                if (PlayerDeathManager.isPlayerDead(target.getUniqueId()) || seconds >= duration) {
                    returnToCaster(caster, followerStand);
                    this.cancel();
                    return;
                }

                if (target instanceof Player && !Buff.hasBuff((Player) target, name)){
                    followerStand.remove();
                    this.cancel();
                    return;
                }

                // Gây sát thương cho target
                int finaldmg = SkillManager.tinhDmgSkill(caster, damage, name, 1.2, target);
                SkillManager.gaydmgSkill(caster, target, finaldmg);

                seconds++;
            }
        }.runTaskTimer(Main.getPlugin(), 0, 20); // Chạy mỗi giây (20 ticks)
    }

    // Hàm để ArmorStand bay về caster và hồi máu cho caster
    private void returnToCaster(Player caster, ArmorStand followerStand) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (PlayerDeathManager.isPlayerDead(caster.getUniqueId())) {
                    followerStand.remove();
                    this.cancel();
                    return;
                }

                // Lấy khoảng cách từ ArmorStand đến vị trí hiện tại của caster
                double distance = followerStand.getLocation().distance(caster.getLocation());
                if (distance < 1) {
                    followerStand.remove();
                    caster.setHealth(Math.min(caster.getMaxHealth(), caster.getHealth() + 4)); // Hồi máu cho caster
                    caster.getWorld().spawnParticle(Particle.HEART, caster.getLocation().add(0, 1, 0), 10, 0.5, 0.5, 0.5, 0);

                    this.cancel();
                    return;
                }

                // Tính toán hướng bay mới nhất tới caster
                Vector direction = caster.getLocation().toVector()
                        .subtract(followerStand.getLocation().toVector())
                        .normalize()
                        .multiply(0.5);

                // Dịch chuyển ArmorStand
                followerStand.teleport(followerStand.getLocation().add(direction));
            }
        }.runTaskTimer(Main.getPlugin(), 0, 1); // Chạy mỗi tick
    }

}
