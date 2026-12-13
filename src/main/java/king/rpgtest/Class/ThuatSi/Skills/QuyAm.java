// Rewritten QuyAm.java using SkillManager.createItemDisplay

package king.rpgtest.Class.ThuatSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import java.util.Map;

import static king.rpgtest.SkillSystem.SkillManager.LayTargetTrongTamNhin;

public class QuyAm extends Skill {

    public QuyAm(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId, cast, prerequisites, sound);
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

    public void ThucHienSkill(Player caster) {
        deactivateSkill(caster);
        var session=king.rpgtest.SkillSystem.ExecutionSession.capture(caster);
        LivingEntity target = LayTargetTrongTamNhin(caster, 10);
        if (target == null || !target.isValid()) return;

        Location startLoc = caster.getEyeLocation();
        Location endLoc = target.getLocation().add(0, 0.5, 0);
        Vector direction = endLoc.toVector().subtract(startLoc.toVector()).normalize().multiply(0.7);

        ItemDisplay itemDisplay = SkillManager.createItemDisplay(startLoc, Material.PAPER, 123, 1f, false, null, 0f, 0f, 0f);

        new BukkitRunnable() {
            double distanceTraveled = 0;

            @Override
            public void run() {
                if (!session.valid() || !target.isValid() || !target.getWorld().equals(caster.getWorld()) || itemDisplay.isDead()) {
                    deactivateSkill(caster);
                    itemDisplay.remove();
                    this.cancel();
                    return;
                }

                if (distanceTraveled >= 15) {
                    deactivateSkill(caster);
                    itemDisplay.remove();
                    this.cancel();
                    return;
                }

                itemDisplay.teleport(itemDisplay.getLocation().add(direction));

                if (itemDisplay.getLocation().distance(target.getLocation()) < 1) {
                    if (target != caster) {
                        itemDisplay.remove();
                        target.getWorld().playSound(target.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
                        attachFollowerToTarget(target, caster);
                        deactivateSkill(caster);
                        this.cancel();
                        return;
                    }
                }

                distanceTraveled += direction.length();
            }
        }.runTaskTimer(Main.getPlugin(), 0, 1);
    }

    private void attachFollowerToTarget(LivingEntity target, Player caster) {
        deactivateSkill(caster);
        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        int levelSkill = playerData.getSkillLevel(name);
        int duration = 5 + levelSkill;
        var session=king.rpgtest.SkillSystem.ExecutionSession.capture(caster);
        var returning=new java.util.concurrent.atomic.AtomicBoolean();

        ItemDisplay follower = SkillManager.createItemDisplay(target.getLocation().add(0, 1, 0), Material.PAPER, 123, 1f, false, null, 0f, 0f, 0f);

        if (target instanceof Player) {
            Buff deBuffQuyAm = new Buff(name, "none", 0, duration, Buff.BuffType.DEBUFF);
            deBuffQuyAm.apply(target);
        }

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!session.valid() || !target.isValid() || !target.getWorld().equals(caster.getWorld())) {
                    follower.remove();
                    this.cancel();
                    return;
                }

                if (PlayerDeathManager.isPlayerDead(target.getUniqueId())) {
                    if(returning.compareAndSet(false,true))returnToCaster(caster,follower);
                    Buff.removeBuffByName((Player) target, name);
                    this.cancel();
                    return;
                }

                if (target instanceof Player && !Buff.hasBuff((Player) target, name)) {
                    if(returning.compareAndSet(false,true))returnToCaster(caster,follower);
                    this.cancel();
                    return;
                }

                if (ticks >= duration * 20) {
                    if(returning.compareAndSet(false,true))returnToCaster(caster,follower);
                    this.cancel();
                    return;
                }

                follower.teleport(target.getLocation().add(0, 1, 0));
                ticks++;
            }
        }.runTaskTimer(Main.getPlugin(), 0, 1);

        new BukkitRunnable() {
            int seconds = 0;

            @Override
            public void run() {
                if(!session.valid()||!target.isValid()||!target.getWorld().equals(caster.getWorld())||returning.get()){cancel();return;}
                if (PlayerDeathManager.isPlayerDead(target.getUniqueId()) || seconds >= duration) {
                    if(returning.compareAndSet(false,true))returnToCaster(caster,follower);
                    this.cancel();
                    return;
                }

                if (target instanceof Player && !Buff.hasBuff((Player) target, name)) {
                    follower.remove();
                    this.cancel();
                    return;
                }

                DamageSystem.dealDamage(caster, target, damage, true, false, 1.2);
                seconds++;
            }
        }.runTaskTimer(Main.getPlugin(), 0, 20);
    }

    private void returnToCaster(Player caster, ItemDisplay follower) {
        var session=king.rpgtest.SkillSystem.ExecutionSession.capture(caster);
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!session.valid()||!follower.isValid()||!follower.getWorld().equals(caster.getWorld())) {
                    follower.remove();
                    this.cancel();
                    return;
                }

                double distance = follower.getLocation().distance(caster.getLocation());
                if (distance < 1) {
                    follower.remove();
                    king.rpgtest.CombatSystem.Mobs.ThreatManager.heal(caster,caster,4);
                    caster.getWorld().spawnParticle(Particle.HEART, caster.getLocation().add(0, 1, 0), 10, 0.5, 0.5, 0.5, 0);
                    this.cancel();
                    return;
                }

                Vector direction = caster.getLocation().toVector()
                        .subtract(follower.getLocation().toVector())
                        .normalize()
                        .multiply(0.5);

                follower.teleport(follower.getLocation().add(direction));
            }
        }.runTaskTimer(Main.getPlugin(), 0, 1);
    }
}
