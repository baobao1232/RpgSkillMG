package king.rpgtest.Class.NhacCong;

import king.rpgtest.Hook.WorldGuardHook;
import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastManager;
import org.bukkit.Color;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.UUID;

public class NhacCongListener {
    public static Color nhaccong_color = Color.fromRGB(3, 252, 169);
    public static net.md_5.bungee.api.ChatColor nhaccong_color_chat = net.md_5.bungee.api.ChatColor.of("#03fca9");
    private final HashMap<UUID, Long> attackTimestamps = new HashMap<>();
    private final double baseCooldown = 3.0;

    @EventHandler
    public void onThuatSiClick(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) return;
        if (!(event.getEntity() instanceof LivingEntity)) return;

        Player player = (Player) event.getDamager();
        LivingEntity target = (LivingEntity) event.getEntity();
        ItemStack itemInHand = player.getInventory().getItemInMainHand();
        String playerClass = PlayerDataManager.getPlayerClass(player);
        CharacterData data = PlayerDataManager.getCharacterData(player);
        if (data == null || !data.getCLASS().equalsIgnoreCase("NHACCONG")) return;

        if (ItemManager.isWeaponItem(itemInHand) && playerClass.equals("NHACCONG")) {
            double distance = player.getLocation().distance(target.getLocation());
            if (distance <= 3) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onThuatSiListener(PlayerInteractEvent event) {

        Player player = event.getPlayer();
        if (event.getHand() != org.bukkit.inventory.EquipmentSlot.HAND) return;
        if (CastManager.isCasting(player.getName())) {
            event.setCancelled(true);
            return;
        }
        ItemStack itemInHand = player.getInventory().getItemInMainHand();
        CharacterData data = PlayerDataManager.getCharacterData(player);

        if (ItemManager.isWeapon(itemInHand) &&
                (event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK)) {
            event.setCancelled(true);
            return;
        }
        if (ItemManager.isWeaponItem(itemInHand) && event.getAction() == Action.RIGHT_CLICK_AIR) {

            if (data == null || !data.getCLASS().equalsIgnoreCase("THUATSI")) return;
            if (!ItemManager.checkAndWarn(player, itemInHand)) return;

            if (CastManager.isCasting(player.getName())) {
                event.setCancelled(true);
                return;
            }

            if (!WorldGuardHook.isPvPEnabled(player.getLocation())) {
                player.sendMessage(org.bukkit.ChatColor.RED + "Bạn không thể tấn công trong khu vực an toàn!");
                event.setCancelled(true);
                return;
            }

            UUID playerUUID = player.getUniqueId();
            long currentTime = System.currentTimeMillis();
            double cooldownSeconds = PlayerDataManager.getAttackCooldown(player, baseCooldown);

            if (attackTimestamps.containsKey(playerUUID)) {
                long lastAttack = attackTimestamps.get(playerUUID);
                if (currentTime - lastAttack < cooldownSeconds * 1000) {
                    event.setCancelled(true);
                    return;
                }
            }



            attackTimestamps.put(playerUUID, currentTime);
            king.rpgtest.CombatSystem.AttackSwingGuard.record(player,currentTime,cooldownSeconds);
            player.setCooldown(player.getItemInHand().getType(), (int) (cooldownSeconds * 20));
        }
    }


}
