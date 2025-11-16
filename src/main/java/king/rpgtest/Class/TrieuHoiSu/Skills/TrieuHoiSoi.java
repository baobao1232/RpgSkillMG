package king.rpgtest.Class.TrieuHoiSu.Skills;

import king.rpgtest.Class.TrieuHoiSu.PetManager;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Map;

public class TrieuHoiSoi extends Skill {

    public TrieuHoiSoi(String name, int levelreq, int damage, int cooldown, int mana,
                       String getClassPermission, int level, int maxlevel, int modelId,
                       String cast, Map<String, Integer> prerequisites, String sound) {

        super(name, levelreq, damage, cooldown, mana, getClassPermission,
                level, maxlevel, modelId, cast, prerequisites, sound);
    }

    private final String name = super.getName();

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

    public void ThucHienSkill(Player player) {

        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        int levelSkill = playerData.getSkillLevel(name);
        int maxPets;

        if (levelSkill >= 5) maxPets = 3;
        else if (levelSkill >= 2) maxPets = 2;
        else maxPets = 1;

        // CHỈ XOÁ PET LOẠI SÓI, KHÔNG XOÁ PET KHÁC
        PetManager.removePetsOfType(player, "SOI");

        Location loc = player.getLocation();

        player.sendMessage("§a§lBạn triệu hồi §e" + maxPets + " §aSói Chiến!");

        for (int i = 0; i < maxPets; i++) {

            Wolf wolf = loc.getWorld().spawn(loc, Wolf.class);

            wolf.setOwner(player);
            wolf.setCustomName("§eSói Chiến Lv." + levelSkill + " của " + player.getName());
            wolf.setCustomNameVisible(true);
            wolf.setAdult();

            // Buff
            wolf.setHealth(20);
            wolf.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 999999, 1));
            wolf.addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 999999, 1));

            // TAG type = SOI
            wolf.getPersistentDataContainer().set(
                    new NamespacedKey(Main.getPlugin(), "pet_type"),
                    PersistentDataType.STRING,
                    "SOI"
            );

            PetManager.addPet(player, wolf);

            new BukkitRunnable() {
                @Override
                public void run() {
                    PetManager.removePet(player, wolf);
                }
            }.runTaskLater(Main.getPlugin(), 20 * 300);
        }

        playSound(player, player.getLocation());
    }



}
