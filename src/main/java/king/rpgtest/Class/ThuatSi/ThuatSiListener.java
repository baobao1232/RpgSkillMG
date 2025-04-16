package king.rpgtest.Class.ThuatSi;

import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastManager;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ThuatSiListener implements Listener {
    public static Color thuatsi_Color = Color.fromRGB(186, 85, 211);
    public static net.md_5.bungee.api.ChatColor thuatsi_color_chat = net.md_5.bungee.api.ChatColor.of("#BA55D3");
    private boolean canShoot = true;

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onLeftClick(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) return;
        if (!(event.getEntity() instanceof LivingEntity)) return;

        Player player = (Player) event.getDamager();
        LivingEntity target = (LivingEntity) event.getEntity();
        ItemStack itemInHand = player.getInventory().getItemInMainHand();
        String playerClass = PlayerDataManager.getPlayerClass(player);
        // Kiểm tra nếu đang cầm WOODEN_HOE
        if (itemInHand.getType() == Material.WOODEN_HOE && playerClass.equals("THUATSI")) {
            double distance = player.getLocation().distance(target.getLocation());
            if (distance <= 5) {
                event.setCancelled(true);
                // player.sendMessage(ChatColor.RED + "Bạn không thể đánh cận chiến bằng gậy phép!");
            }
        }
    }

    @EventHandler
    public void onMageListener(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack itemInHand = player.getInventory().getItemInMainHand();
        String playerClass = PlayerDataManager.getPlayerClass(player);

        if (!playerClass.equalsIgnoreCase("THUATSI")) return;

        if (CastManager.isCasting(player.getName())) return;

        if (ItemManager.isWeaponItem(itemInHand) && event.getAction() == Action.RIGHT_CLICK_AIR) {

            if(!ItemManager.checkAndWarn(player, itemInHand)) return;

            if (canShoot) {
                AttackThuatSi(player);
                player.swingMainHand();
                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1, 1);
                canShoot = false;

                // Gọi hàm tính thời gian hồi chiêu tùy thuộc vào ATKSPD
                double cooldownSeconds = PlayerDataManager.getAttackCooldown(player, 3.0);
                long cooldownTicks = (long) (cooldownSeconds * 20);

                new BukkitRunnable() {
                    @Override
                    public void run() {
                        canShoot = true;
                    }
                }.runTaskLater(Main.getPlugin(), cooldownTicks);
            }
        }
    }

    private void AttackThuatSi(Player caster) {
        double speed = 1.5;
        double distance = 20;

        ItemStack itemStack = new ItemStack(Material.SKELETON_SKULL); // Chọn loại item bạn muốn

        // Lấy vị trí mắt của người chơi và hướng nhìn
        Location eyeLocation = caster.getEyeLocation();
        Vector direction = eyeLocation.getDirection().normalize(); // Hướng theo hướng nhìn của player

        // Tạo ItemDisplay
        ItemDisplay itemDisplay = caster.getWorld().spawn(eyeLocation.add(direction.multiply(0.5)), ItemDisplay.class); // Tạo item ở vị trí phía trước mắt
        itemDisplay.setItemStack(itemStack);
        itemDisplay.setGravity(false); // Để item không rơi xuống
        itemDisplay.setPersistent(true); // Để item không bị xóa khi người chơi rời khỏi

        // Sử dụng BukkitRunnable để xử lý di chuyển và va chạm
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks * speed >= distance) {
                    itemDisplay.remove();
                    this.cancel();
                    return;
                }

                // Cập nhật vị trí của itemDisplay theo hướng nhìn của player
                Location newLocation = eyeLocation.clone().add(direction.clone().multiply(ticks * speed)); // Sử dụng clone để tránh thay đổi hướng
                itemDisplay.teleport(newLocation); // Teleport đến vị trí mới

                // Hiển thị particles phù thủy
                caster.getWorld().spawnParticle(Particle.ENCHANTMENT_TABLE, itemDisplay.getLocation(), 1);
                caster.getWorld().spawnParticle(Particle.SPELL_WITCH, itemDisplay.getLocation(), 1);

                // Kiểm tra va chạm với block
                if (itemDisplay.getLocation().getBlock().getType() != Material.AIR) {
                    itemDisplay.remove();
                    SkillManager.itemdisplaySkill(caster, itemDisplay.getLocation(), Material.PAPER, 2726, 2731, 1,0,0,0,0);
                    this.cancel(); // Dừng khi va chạm với block
                    return;
                }

                // Kiểm tra va chạm với entity
                for (Entity entity : itemDisplay.getWorld().getNearbyEntities(itemDisplay.getLocation(), 0.5, 0.5, 0.5)) {
                    if (entity instanceof LivingEntity && !entity.equals(caster)) {
                        LivingEntity target = (LivingEntity) entity;

                        // Tính toán sát thương
                        double damage = PlayerDataManager.getPlayerDamage(caster, 1, target);
                        SkillManager.gaydmgSkill(caster, target, (int) damage);
                        // Hiển thị hologram sát thương
                        BigDecimal bdDamage = BigDecimal.valueOf(damage);
                        bdDamage = bdDamage.setScale(1, RoundingMode.HALF_UP);
                        int intbdDamage = bdDamage.intValue();
                        PlayerDataManager.showHologram(target, "attack", intbdDamage);
                        ItemManager.setDurabilityItem(caster, caster.getItemInHand());

                        // Hất tung entity về phía sau
                        Vector knockback = target.getLocation().toVector().subtract(caster.getLocation().toVector()).normalize().multiply(0.5);
                        knockback.setY(0.4); // Thêm lực nhảy nhẹ lên cao
                        target.setVelocity(knockback);
                        target.setKiller(caster);
                        SkillManager.itemdisplaySkill(caster, target.getLocation(), Material.PAPER, 2726, 2731, 1,0,0,0,0);

                        itemDisplay.remove();
                        this.cancel(); // Dừng khi đã gây sát thương
                        return;
                    }
                }

                ticks++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L);
    }

    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        Entity damager = event.getDamager();

        if(CastManager.isCasting(damager.getName())){
            return;
        }

        if (damager instanceof ItemDisplay && damager.hasMetadata("customDamage")) {
            int damage = damager.getMetadata("customDamage").get(0).asInt();
            if (event.getEntity() instanceof LivingEntity) {
                LivingEntity target = (LivingEntity) event.getEntity();
                target.damage(damage);
            }
        }
    }
}
