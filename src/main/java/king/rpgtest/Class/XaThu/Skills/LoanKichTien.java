package king.rpgtest.Class.XaThu.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Map;
import java.util.Random;

public class LoanKichTien extends Skill {

    public LoanKichTien(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }


    private final int damage = super.getDamage();
    private final String name = super.getName();


    @Override
    public void use(Player caster) {
        Bukkit.getLogger().info("gi do");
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

    public void ThucHienSkill(Player player){

        // Tạo ItemStack với CustomModelData cho ItemDisplay
        ItemStack displayItem = new ItemStack(Material.FIREWORK_STAR); // Chọn item để hiển thị
        ItemMeta meta = displayItem.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(90106); // CustomModelData của item
            displayItem.setItemMeta(meta);
        }

        // Tạo ItemDisplay để bắn ra
        Location spawnLocation = player.getEyeLocation().add(player.getEyeLocation().getDirection().multiply(1.5)); // Vị trí xuất hiện
        ItemDisplay itemDisplay = (ItemDisplay) player.getWorld().spawn(spawnLocation, ItemDisplay.class);
        itemDisplay.setItemStack(displayItem); // Đặt item cho ItemDisplay
        itemDisplay.setCustomName("LoanKichTien");

        // Đặt hướng bắn và tốc độ
        Vector direction = player.getEyeLocation().getDirection().normalize().multiply(2.0); // Tăng tốc độ bay
        final int maxDistance = 10; // Khoảng cách tối đa là 10m

        // Sử dụng BukkitRunnable để di chuyển ItemDisplay
        new BukkitRunnable() {
            double distanceTravelled = 0;

            @Override
            public void run() {
                deactivateSkill(player);
                // Kiểm tra nếu ItemDisplay chạm vào bất kỳ LivingEntity nào
                LivingEntity target = null;
                for (Entity entity : itemDisplay.getNearbyEntities(0.5, 0.5, 0.5)) {
                    if (entity instanceof LivingEntity && !entity.equals(player)) {
                        target = (LivingEntity) entity;
                        if(target instanceof ArmorStand){
                            continue;
                        }

                        if(target instanceof Player && SkillManager.isTargetInParty(player, target)){
                            continue;
                        }

                        break;
                    }
                }

                // Nếu trúng mục tiêu hoặc đạt khoảng cách tối đa
                if (target != null || distanceTravelled >= maxDistance || itemDisplay.isOnGround()) {
                    // Hiệu ứng va chạm
                    player.getWorld().spawnParticle(Particle.POOF, itemDisplay.getLocation(), 1);
                    player.getWorld().playSound(itemDisplay.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f);

                    if (target != null) {
                        // Xử lý hiệu ứng khi trúng mục tiêu
                        handleCollisionEffect(player, target);
                    }

                    // Xóa ItemDisplay sau khi xử lý
                    itemDisplay.remove();
                    cancel(); // Dừng task
                } else {
                    // Di chuyển ItemDisplay theo hướng
                    Location currentLocation = itemDisplay.getLocation();
                    currentLocation.add(direction); // Di chuyển theo hướng
                    itemDisplay.teleport(currentLocation);
                    distanceTravelled += direction.length(); // Cập nhật khoảng cách di chuyển
                }
            }
        }.runTaskTimer(Main.getPlugin(), 1L, 1L); // Kiểm tra và cập nhật mỗi tick
    }

    private void handleCollisionEffect(Player shooter, LivingEntity target) {
        CharacterData playerData = PlayerDataManager.getCharacterData(shooter);
        // Chọn ngẫu nhiên một trong ba hiệu ứng
        int durationTime = 2 + playerData.getSkillLevel(name);


        Random random = new Random();
        int effectChoice = random.nextInt(3); // Ngẫu nhiên giữa 0, 1, 2

        switch (effectChoice) {
            case 0:
                // Thiêu đốt đối tượng (Fire)
                SkillManager.itemdisplaySkill(target, null, Material.PAPER, 4100001, 4100006, 2,0,0,0,0);
                king.rpgtest.CombatSystem.AttributedEffects.burn(shooter,target,durationTime * 20); // Thiêu đốt trong 5 giây
                shooter.getWorld().playSound(target.getLocation(), Sound.ITEM_FIRECHARGE_USE, 1.0f, 1.0f);
                break;
            case 1:
                // Gây hiệu ứng mù (Blindness)
                SkillManager.itemdisplaySkill(target, null, Material.PAPER, 2669, 2677, 2,0,0,0,0);
                target.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, durationTime * 20, 1)); // Mù trong 5 giây
                shooter.getWorld().playSound(target.getLocation(), Sound.ENTITY_ENDERMAN_SCREAM, 1.0f, 1.0f);
                break;
            case 2:
                // Hất tung ngược đối tượng (Knockback)
                SkillManager.itemdisplaySkill(target,target.getLocation(), Material.PAPER, 2726, 2731, 2,0,90,0,0);
                Vector knockback = target.getLocation().getDirection().multiply(-1).setY(0.5); // Hất ngược và hất lên
                target.setVelocity(knockback);
                shooter.getWorld().playSound(target.getLocation(), Sound.ENTITY_ZOMBIE_ATTACK_IRON_DOOR, 1.0f, 1.0f);
                break;
        }

        DamageSystem.dealDamage(shooter, target, damage, true, false, 1.2);

    }
}
