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

    public static boolean canHit(Player attacker,LivingEntity target){return validHit(attacker,target);}
    private static boolean validHit(Player attacker,LivingEntity target){
        if(attacker==null||target==null||(!attacker.isOnline()&&!attacker.hasMetadata("NPC")&&!CitizensAPI.getNPCRegistry().isNPC(attacker))||attacker.isDead()||!target.isValid()||target.isDead()||target instanceof ArmorStand||attacker.equals(target)||!attacker.getWorld().equals(target.getWorld()))return false;
        if(PlayerDeathManager.isPlayerDead(attacker.getUniqueId())||PlayerDataManager.getCharacterData(attacker)==null)return false;
        if(king.rpgtest.NPCSystem.CompanionAI.isBot(attacker)&&target instanceof Player)return false;
        if(target instanceof Player p){
            if(p.getGameMode()==GameMode.CREATIVE||p.getGameMode()==GameMode.SPECTATOR||PlayerDeathManager.isPlayerDead(p.getUniqueId())||SkillManager.isTargetInParty(attacker,p))return false;
            if(!king.rpgtest.Hook.WorldGuardHook.isPvPEnabled(attacker.getLocation())||!king.rpgtest.Hook.WorldGuardHook.isPvPEnabled(p.getLocation()))return false;
        }
        if(CitizensAPI.getNPCRegistry().isNPC(target)&&!target.hasMetadata("NPC"))return false;
        if(king.rpgtest.Class.TrieuHoiSu.PetManager.getPets(attacker).contains(target))return false;
        return !king.rpgtest.CombatSystem.Mobs.ThreatManager.returning(target);
    }

    /** Preserves fixed/percentage damage: no extra STR/AP, crit, DEF or soul multiplier. */
    public static double dealFixedSkillDamage(Player attacker,LivingEntity target,double amount,boolean magic){
        if(!validHit(attacker,target)||!Double.isFinite(amount)||amount<=0)return 0;
        double actual=Math.min(amount,target.getHealth());
        // Dummy uses simulated HP; never convert simulated drain into real healing.
        if(king.rpgtest.CombatSystem.Dummy.TrainingDummy.record(attacker,target,amount,true,false,false)){
            king.rpgtest.CombatSystem.Statistics.CombatStatistics.damage(attacker,target,"Kỹ năng cố định",amount,false,false);
            king.rpgtest.effect.CombatHolograms.show(attacker,target,magic?"magic":"damage",amount,null);
            return 0;
        }
        double dealt=applyValidatedDamage(attacker,target,actual,magic?"magic":"damage",false);
        king.rpgtest.CombatSystem.Statistics.CombatStatistics.damage(attacker,target,"Kỹ năng cố định",dealt,false,false);
        return dealt;
    }

    public static int dealDamage(Player attacker, LivingEntity target, int baseDamage, boolean isSkill, boolean ignoreDef, double scale) {
        if(!validHit(attacker,target))return 0;
        CharacterData data=PlayerDataManager.getCharacterData(attacker);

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
        String category=isSkill?"Kỹ năng (legacy)":"Đánh thường / legacy";
        if (king.rpgtest.CombatSystem.Dummy.TrainingDummy.record(attacker, target, finalDamage, isSkill, result.critical(), result.missed())) {
            king.rpgtest.CombatSystem.Statistics.CombatStatistics.damage(attacker,target,category,finalDamage,result.critical(),result.missed());
            king.rpgtest.effect.CombatHolograms.show(attacker,target,result.missed()?"miss":hologramKind,finalDamage,null);
            return finalDamage;
        }
        if (result.missed()) {
            king.rpgtest.CombatSystem.Statistics.CombatStatistics.damage(attacker,target,category,0,false,true);
            king.rpgtest.effect.CombatHolograms.show(attacker,target,"miss",0,null);
            return 0;
        }
        if (finalDamage <= 0) return 0;
        double dealt=applyValidatedDamage(attacker,target,finalDamage,hologramKind,true);
        king.rpgtest.CombatSystem.Statistics.CombatStatistics.damage(attacker,target,category,dealt,result.critical(),false);
        return (int)Math.min(Integer.MAX_VALUE,dealt);
    }

    private static double applyValidatedDamage(Player damager,LivingEntity target,double damage,String hologramKind,boolean normalEffects){
        if(!validHit(damager,target))return 0;
        EntityDamageByEntityEvent fakeEvent=new EntityDamageByEntityEvent(damager,target,EntityDamageEvent.DamageCause.CUSTOM,damage);
        Bukkit.getPluginManager().callEvent(fakeEvent);
        if(fakeEvent.isCancelled())return 0;
        double finalDamage=fakeEvent.getDamage();
        if(!Double.isFinite(finalDamage)||finalDamage<=0||!validHit(damager,target))return 0;
        if(target instanceof Player targetPlayer&&SkillManager.onPhanDmg(targetPlayer)){
            double reflected=Math.min(damager.getHealth(),finalDamage);
            double newHealth=Math.max(0,damager.getHealth()-reflected);
            if(!king.rpgtest.PlayerDeathSystem.PlayerDeathListener.preventLethal(damager,targetPlayer,newHealth))damager.setHealth(newHealth);
            king.rpgtest.CombatSystem.Statistics.CombatStatistics.damage(targetPlayer,damager,"Phản đòn",reflected,false,false);
            king.rpgtest.effect.CombatHolograms.show(targetPlayer,damager,"reflect",reflected,null);
            return 0;
        }
        king.rpgtest.CombatSystem.Mobs.ThreatManager.damage(damager,target,finalDamage);
        LastDamagerTracker.setLastDamager(target, damager);
        double displayedDamage=Math.min(target.getHealth(),finalDamage);
        double newHealth = Math.max(0, target.getHealth() - finalDamage);
        if(target instanceof Player victim && king.rpgtest.PlayerDeathSystem.PlayerDeathListener.preventLethal(victim,damager,newHealth)){
            king.rpgtest.effect.CombatHolograms.show(damager,target,hologramKind,displayedDamage,null);
            return displayedDamage;
        }
        king.rpgtest.PartySystem.EncounterRewards.damage(damager,target,displayedDamage);
        target.setHealth(newHealth);
        target.playHurtAnimation(1);

        // Giảm độ bền item
        if(normalEffects&&!king.rpgtest.NPCSystem.CompanionAI.isBot(damager))ItemManager.setDurabilityItem(damager, damager.getInventory().getItemInMainHand());

        if (normalEffects && target instanceof Player) {
            // Giảm độ bền giáp nếu target là player
            ItemManager.reduceArmorDurability((Player) target);
        }

        king.rpgtest.effect.CombatHolograms.show(damager,target,hologramKind,displayedDamage,null);

        if (normalEffects && king.rpgtest.CombatSystem.DamageEngine.knockback()&&!target.isDead()) applyKnockback(damager, target);
        return displayedDamage;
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
