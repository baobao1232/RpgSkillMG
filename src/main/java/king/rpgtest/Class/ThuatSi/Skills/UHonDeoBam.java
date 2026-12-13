package king.rpgtest.Class.ThuatSi.Skills;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import king.rpgtest.effect.VongTronBungRa;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class UHonDeoBam extends Skill {

    public UHonDeoBam(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
    }

    private final String name = super.getName();

    @Override
    public void use(Player caster) {
        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        int levelSkill = playerData.getSkillLevel(name);

        double radius = 2 + levelSkill;// Bán kính để tìm LivingEntity
        int duration = 1 + levelSkill; // Thời gian tồn tại (5 giây)

        // Lấy danh sách các LivingEntity trong bán kính
        List<LivingEntity> entitiesInRange = caster.getWorld().getLivingEntities().stream()
                .filter(entity -> entity.getLocation().distance(caster.getLocation()) <= radius && entity != caster)
                .collect(Collectors.toList());
        Buff UHonDeoBam = new Buff(name, "none", 0, duration, Buff.BuffType.DEBUFF);
        // Kích hoạt hàm VongTronBungRa
        SkillManager.itemdisplaySkill(caster, null, Material.PAPER, 167801, 167804, (int) radius, 90, 0, 0,0);

        // Tạo ArmorStand cho mỗi LivingEntity
        for (LivingEntity entity : entitiesInRange) {
            if (entity instanceof Player && SkillManager.isTargetInParty(caster, entity)){
                continue;
            }

            if (entity instanceof Player && Buff.hasBuff((Player) entity, name)){
                continue;
            }
            UHonDeoBam.apply(entity);

            // Tạo ArmorStand
            ArmorStand armorStand = caster.getWorld().spawn(entity.getLocation().add(0, 1, 0), ArmorStand.class);
            armorStand.setVisible(false);
            armorStand.setGravity(false);
            armorStand.setMarker(true);

            // Tạo ItemStack mà ArmorStand sẽ đeo
            ItemStack itemStack = new ItemStack(Material.PAPER);
            armorStand.getEquipment().setHelmet(itemStack);

            // Đặt ArmorStand làm passenger của LivingEntity
            entity.addPassenger(armorStand);

            entity.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, duration * 20, 3));
            king.rpgtest.CombatSystem.AttributedEffects.burn(caster,entity,duration * 20);
            entity.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, duration * 20, 3));

            entity.setMetadata("UHonDeoBamEffect", new FixedMetadataValue(Main.getPlugin(), true));

            // Tạo Runnable để xóa ArmorStand sau thời gian tồn tại
            new BukkitRunnable() {
                int ticks = 0;
                @Override
                public void run() {
                    if (ticks >= duration * 20){
                        deactivateSkill(caster);
                        deactivateEffect(entity);
                        armorStand.remove();
                        this.cancel();
                        return;
                    }

                    if (entity instanceof  Player && !Buff.hasBuff((Player) entity, name)){
                        deactivateSkill(caster);
                        deactivateEffect(entity);
                        armorStand.remove();
                        this.cancel();
                        return;
                    }

                    if (entity instanceof Player && PlayerDeathManager.isPlayerDead(entity.getUniqueId())){
                        deactivateSkill(caster);
                        deactivateEffect(entity);
                        armorStand.remove();
                        this.cancel();
                        return;
                    }

                    if (entity.isDead()){
                        deactivateSkill(caster);
                        deactivateEffect(entity);
                        armorStand.remove();
                        this.cancel();
                        return;
                    }

                    ticks++;
                }
            }.runTaskTimer(Main.getPlugin(), 0, 1);

        }
    }

    private void deactivateEffect(LivingEntity entity) {
        if (entity.hasMetadata("UHonDeoBamEffect")) {
            entity.removePotionEffect(PotionEffectType.SLOWNESS);
            entity.removePotionEffect(PotionEffectType.NAUSEA);
            entity.removeMetadata("UHonDeoBamEffect", Main.getPlugin());
        }
    }


}
