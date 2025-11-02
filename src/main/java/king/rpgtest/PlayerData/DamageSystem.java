package king.rpgtest.PlayerData;
import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketContainer;
import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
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
        if (CastManager.isCasting(attacker.getName())) return 0;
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

        int basePower = isMagicClass ? data.getSTATS().getAP() : data.getSTATS().getSTR();
        int dex       = data.getSTATS().getDEX();
        int def       = data.getSTATS().getDEF();
        int id        = data.getSTATS().getID();
        int eva       = data.getSTATS().getEVA();

        WeaponStatBonus bonus = getWeaponStatBonus(attacker);
        int bonusPower = bonus.getPower(isMagicClass);
        int power = Math.max(1, basePower + bonusPower);
        dex += bonus.dex;
        def += bonus.def;
        id  += bonus.id;
        eva += bonus.eva;

        // Debug stats
//        Bukkit.getLogger().info("[DamageDebug] Player: " + attacker.getName());
//        Bukkit.getLogger().info("[DamageDebug] Base Power: " + basePower + ", Bonus Power: " + bonusPower + ", Final Power: " + power);
//        Bukkit.getLogger().info("[DamageDebug] DEX: base=" + data.getSTATS().getDEX() + ", bonus=" + bonus.dex + ", final=" + dex);
//        Bukkit.getLogger().info("[DamageDebug] DEF: base=" + data.getSTATS().getDEF() + ", bonus=" + bonus.def + ", final=" + def);
//        Bukkit.getLogger().info("[DamageDebug] ID:  base=" + data.getSTATS().getID()  + ", bonus=" + bonus.id  + ", final=" + id);

        int elementalBonus = isSkill ? data.getTotalElementalDamageBonus() : 0;
        double rawDamage = (baseDamage + power) * scale + elementalBonus;

        if (data.getCLASS().equalsIgnoreCase("KISI")) {
            rawDamage += def * 0.3;
        }

        if (!ignoreDef && target instanceof Player) {
            CharacterData targetData = PlayerDataManager.getCharacterData((Player) target);
            if (targetData != null) {
                rawDamage -= targetData.getSTATS().getDEF();
            }
        }

        rawDamage = Math.max(0, rawDamage);
        // Tính xác suất né: ví dụ EVA 100 thì 10% né
        double evadeChance = Math.min(0.5, eva * 0.001); // Giới hạn max né là 50%
        if (Math.random() < evadeChance) {
            PlayerDataManager.showHologram(target, "Né", 0); // Hiển thị chữ "Evade" trên đầu target
            return 0; // Né thành công, không gây damage
        }

        int finalDamage = PlayerUntil.crit(0, dex, id, (int) rawDamage, target, (isSkill ? "skill" : "normal") + (ignoreDef ? " ignoreDef" : ""));
        applyCustomDamage(attacker, target, finalDamage);

        return finalDamage;
    }

    private static void applyCustomDamage(Player damager, LivingEntity target, int damage) {
        if (target.isDead()) return;
        if (target instanceof ArmorStand) return;
        if (target instanceof Player && ((Player) target).getGameMode() == GameMode.CREATIVE) return;

        // Nếu target là Player và có bật phản damage
        if (target instanceof Player) {
            Player targetPlayer = (Player) target;
            if (SkillManager.onPhanDmg(targetPlayer)) {
                // Phản damage ngược lại cho damager
                double newHealth = Math.max(0, damager.getHealth() - damage);
                damager.setHealth(newHealth);
                Bukkit.getLogger().info("Damager: " + damager.getName());
                Bukkit.getLogger().info("Target: " + targetPlayer.getName());
                Bukkit.getLogger().info("Damage: " + damage);
                PlayerDataManager.showHologram(damager, "phan", damage);
//                PlayerDataListener.phanDmg.remove(targetPlayer.getUniqueId()); // Xóa trạng thái phản dmg
                return;
            }
        }

        LastDamagerTracker.setLastDamager(target, damager);

        // Gọi sự kiện fake để các plugin khác bắt được
        EntityDamageByEntityEvent fakeEvent = new EntityDamageByEntityEvent(damager, target, EntityDamageEvent.DamageCause.CUSTOM, damage);
        Bukkit.getPluginManager().callEvent(fakeEvent);

        if (fakeEvent.isCancelled()) return;

        double finalDamage = fakeEvent.getDamage();
        double newHealth = Math.max(0, target.getHealth() - finalDamage);
        target.setHealth(newHealth);
        target.playHurtAnimation(1);

        // Giảm độ bền item
        ItemManager.setDurabilityItem(damager, damager.getInventory().getItemInMainHand());

        if (target instanceof Player) {
            // Giảm độ bền giáp nếu target là player
            ItemManager.reduceArmorDurability((Player) target);
        }

        PlayerDataManager.showHologram(target, "attack", (int) finalDamage);

        applyKnockback(damager, target);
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
        dx = dx / magnitude * 0.4;
        dz = dz / magnitude * 0.4;

        target.setVelocity(target.getVelocity().add(new org.bukkit.util.Vector(dx, 0.25, dz)));
    }

    private static WeaponStatBonus getWeaponStatBonus(Player player) {
        WeaponStatBonus bonus = new WeaponStatBonus();
        ItemStack mainHand = player.getInventory().getItemInMainHand();

        if (mainHand != null && ItemManager.isWeaponItem(mainHand) && !ItemManager.isItemUnidentified(mainHand)) {
            HashMap<String, Integer> baseStats = ItemManager.getWeaponStats(mainHand);
            ItemMeta meta = mainHand.getItemMeta();
            if (meta == null) return bonus;

            PersistentDataContainer container = meta.getPersistentDataContainer();

            for (String stat : new String[]{"AP", "STR", "DEX", "DEF", "ID", "EVA"}) {
                int base = baseStats.getOrDefault(stat, 0);
                int up = 0;
                NamespacedKey key = new NamespacedKey(Main.getPlugin(), stat + "_up");
                if (container.has(key, PersistentDataType.INTEGER)) {
                    up = container.get(key, PersistentDataType.INTEGER);
                }

                switch (stat) {
                    case "AP"  -> bonus.ap  = base + up;
                    case "STR" -> bonus.str = base + up;
                    case "DEX" -> bonus.dex = base + up;
                    case "DEF" -> bonus.def = base + up;
                    case "ID"  -> bonus.id  = base + up;
                    case "EVA" -> bonus.eva = base + up;
                }
            }
        }

        return bonus;
    }

    private static class WeaponStatBonus {
        int ap = 0, str = 0, dex = 0, def = 0, id = 0, eva = 0;
        int getPower(boolean isMagic) {
            return isMagic ? ap : str;
        }
    }


}