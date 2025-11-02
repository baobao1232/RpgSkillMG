package king.rpgtest.NPCSystem;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

public class NPCDamageListener implements Listener {
    private final NPCManager npcManager;

    public NPCDamageListener(NPCManager npcManager) {
        this.npcManager = npcManager;
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof LivingEntity) {
            LivingEntity entity = (LivingEntity) event.getEntity();

            // Kiểm tra nếu entity là NPC của hệ thống
            if (npcManager.getNPC(entity) != null) {
                // NPC nhận damage từ player
                if (event.getDamager() instanceof Player) {
                    Player damager = (Player) event.getDamager();
                    double damage = event.getDamage();

                    // Xử lý damage cho NPC
                    npcManager.onNPCDamage(entity, damage, damager);

                    // Cancel event gốc để xử lý damage theo cách riêng
                    event.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof LivingEntity) {
            LivingEntity entity = (LivingEntity) event.getEntity();

            // Kiểm tra nếu entity là NPC của hệ thống
            if (npcManager.getNPC(entity) != null) {
                // NPC nhận damage từ môi trường (lava, fall, etc.)
                double damage = event.getDamage();
                npcManager.onNPCDamage(entity, damage, null);

                // Cancel event gốc
                event.setCancelled(true);
            }
        }
    }
}