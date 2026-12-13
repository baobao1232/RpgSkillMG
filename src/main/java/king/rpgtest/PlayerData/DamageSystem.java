package king.rpgtest.PlayerData;
import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketContainer;
import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import king.rpgtest.CombatSystem.Stats.StatType;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.PlayerUntil;
import king.rpgtest.SkillSystem.Cast.CastManager;
import king.rpgtest.SkillSystem.SkillManager;
import net.citizensnpcs.api.CitizensAPI;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;


public class DamageSystem {

    public static int dealDamage(Player attacker, LivingEntity target, int baseDamage, boolean isSkill, boolean ignoreDef, double scale) {
        if (attacker == null || target == null || target.isDead() || target instanceof ArmorStand || attacker.equals(target) || !attacker.getWorld().equals(target.getWorld()) || CastManager.isCasting(attacker.getName())) return 0;
        if (target instanceof Player p && (p.getGameMode() == GameMode.CREATIVE || p.getGameMode() == GameMode.SPECTATOR)) return 0;
        if (CitizensAPI.getNPCRegistry().isNPC(target)) {
            if (!target.hasMetadata("NPC")) {
                return 0;
            }
        }


        if (target instanceof Player) {
            Player deathTarget = (Player) target;
            if (PlayerDeathManager.isPlayerDead(deathTarget.getUniqueId())) return 0;
            if (SkillManager.isTargetInParty(attacker, target)) return 0;
        }

        CharacterData data = PlayerDataManager.getCharacterData(attacker);
        if (data == null) return 0;

        boolean isMagicClass = data.getCLASS().matches("(?i)MUCSU|PHAPSUNGUYENTO|THUATSI|NHACCONG");

        var stats = king.rpgtest.CombatSystem.Stats.StatEngine.snapshot(attacker);
        int power = Math.max(1, (int) stats.combat(isMagicClass ? StatType.AP : StatType.STR));
        int dex = (int) stats.combat(StatType.DEX);
        int def = (int) stats.combat(StatType.DEF);
        int id = (int) stats.combat(StatType.ID);
        int eva = (int) stats.combat(StatType.EVA);

        double elementalBonus = isSkill ? king.rpgtest.CombatSystem.Mobs.MobManager.elementalBonus(data,target) : 0;
        double rawDamage = (baseDamage + power) * scale + elementalBonus;

        if (data.getCLASS().equalsIgnoreCase("KISI")) {
            rawDamage += def * 0.3;
        }

        var result = king.rpgtest.CombatSystem.DamageEngine.calculate(rawDamage, dex, id, target, ignoreDef, true);
        int finalDamage = (int) king.rpgtest.CombatSystem.DamageEngine.soul(result.damage(), data.getSOUL());
        result = new king.rpgtest.CombatSystem.DamageEngine.Result(finalDamage, result.critical(), result.missed());
        king.rpgtest.CombatSystem.DamageEngine.debug(attacker, rawDamage, result);
        String hologramKind=result.critical()?"critical":isMagicClass?"magic":"damage";
        if (king.rpgtest.CombatSystem.Dummy.TrainingDummy.record(attacker, target, finalDamage, isSkill, result.critical(), result.missed())) {
            king.rpgtest.effect.CombatHolograms.show(attacker,target,result.missed()?"miss":hologramKind,finalDamage,null);
            return finalDamage;
        }
        if (result.missed()) {
            king.rpgtest.effect.CombatHolograms.show(attacker,target,"miss",0,null);
            return 0;
        }
        if (finalDamage <= 0) return 0;
        return applyCustomDamage(attacker, target, finalDamage,hologramKind);
    }

    private static int applyCustomDamage(Player damager, LivingEntity target, int damage,String hologramKind) {
        if (target.isDead()) return 0;
        if (target instanceof ArmorStand) return 0;
        if (target instanceof Player && ((Player) target).getGameMode() == GameMode.CREATIVE) return 0;

        // Nếu target là Player và có bật phản damage
        if (target instanceof Player) {
            Player targetPlayer = (Player) target;
            if (SkillManager.onPhanDmg(targetPlayer)) {
                // Phản damage ngược lại cho damager
                double newHealth = Math.max(0, damager.getHealth() - damage);
                if(!king.rpgtest.PlayerDeathSystem.PlayerDeathListener.preventLethal(damager,targetPlayer,newHealth))damager.setHealth(newHealth);
                Bukkit.getLogger().info("Damager: " + damager.getName());
                Bukkit.getLogger().info("Target: " + targetPlayer.getName());
                Bukkit.getLogger().info("Damage: " + damage);
                king.rpgtest.effect.CombatHolograms.show(targetPlayer,damager,"reflect",damage,null);
//                PlayerDataListener.phanDmg.remove(targetPlayer.getUniqueId()); // Xóa trạng thái phản dmg
                return 0;
            }
        }


        // Gọi sự kiện fake để các plugin khác bắt được
        EntityDamageByEntityEvent fakeEvent = new EntityDamageByEntityEvent(damager, target, EntityDamageEvent.DamageCause.CUSTOM, damage);
        Bukkit.getPluginManager().callEvent(fakeEvent);

        if (fakeEvent.isCancelled()) return 0;

        double finalDamage = fakeEvent.getDamage();
        if (!Double.isFinite(finalDamage) || finalDamage <= 0 || target.isDead()) return 0;
        king.rpgtest.CombatSystem.Mobs.ThreatManager.damage(damager,target,finalDamage);
        LastDamagerTracker.setLastDamager(target, damager);
        double displayedDamage=Math.min(target.getHealth(),finalDamage);
        double newHealth = Math.max(0, target.getHealth() - finalDamage);
        if(target instanceof Player victim && king.rpgtest.PlayerDeathSystem.PlayerDeathListener.preventLethal(victim,damager,newHealth)){
            king.rpgtest.effect.CombatHolograms.show(damager,target,hologramKind,displayedDamage,null);
            return (int)Math.min(Integer.MAX_VALUE,finalDamage);
        }
        target.setHealth(newHealth);
        target.playHurtAnimation(1);

        // Giảm độ bền item
        ItemManager.setDurabilityItem(damager, damager.getInventory().getItemInMainHand());

        if (target instanceof Player) {
            // Giảm độ bền giáp nếu target là player
            ItemManager.reduceArmorDurability((Player) target);
        }

        king.rpgtest.effect.CombatHolograms.show(damager,target,hologramKind,displayedDamage,null);

        if (king.rpgtest.CombatSystem.DamageEngine.knockback()) applyKnockback(damager, target);
        return (int)Math.min(Integer.MAX_VALUE, finalDamage);
    }


    private static void applyKnockback(Player damager, LivingEntity target) {
        // Vector hướng từ damager tới target
        double dx = target.getLocation().getX() - damager.getLocation().getX();
        double dz = target.getLocation().getZ() - damager.getLocation().getZ();
        double magnitude = Math.sqrt(dx * dx + dz * dz);

        if (magnitude == 0) {
            dx = 1;
            dz = 0;
            magnitude = 1;
        }

        // Normalize và scale lực
        dx = dx / magnitude * king.rpgtest.CombatSystem.DamageEngine.number("knockback.horizontal", .4, 0, 5);
        dz = dz / magnitude * king.rpgtest.CombatSystem.DamageEngine.number("knockback.horizontal", .4, 0, 5);

        target.setVelocity(target.getVelocity().add(new org.bukkit.util.Vector(dx, king.rpgtest.CombatSystem.DamageEngine.number("knockback.vertical", .25, 0, 5), dz)));
    }

}
