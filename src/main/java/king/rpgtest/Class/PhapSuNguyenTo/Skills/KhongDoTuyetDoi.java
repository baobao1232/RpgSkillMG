package king.rpgtest.Class.PhapSuNguyenTo.Skills;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class KhongDoTuyetDoi extends Skill {

    public KhongDoTuyetDoi(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel, modelId);
    }

    @Override
    public void use(Player caster) {
        if (!canActiveSkill(caster)) {
            caster.sendMessage("Bạn đang sử dụng kỹ năng, vui lòng chờ");
            return;
        }

        activateSkill(caster);
        ItemStack displayItem = createCustomItem(Material.SNOWBALL, 123456);
        Location spawnLocation = caster.getEyeLocation().add(caster.getEyeLocation().getDirection().multiply(1.5));
        ItemDisplay itemDisplay = (ItemDisplay) caster.getWorld().spawn(spawnLocation, ItemDisplay.class);
        itemDisplay.setItemStack(displayItem);

        Vector direction = caster.getEyeLocation().getDirection().normalize().multiply(1.5);
        new BukkitRunnable() {
            @Override
            public void run() {
                deactivateSkill(caster);
                if (!itemDisplay.isValid() || caster.isDead()) {
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                itemDisplay.setVelocity(direction);
                itemDisplay.teleport(itemDisplay.getLocation().add(direction));

                // Kiểm tra va chạm với LivingEntity
                for (Entity entity : itemDisplay.getNearbyEntities(0.5, 0.5, 0.5)) {
                    if (entity instanceof LivingEntity && entity != caster) {
                        SkillManager.applyFreeze((LivingEntity) entity, 5000); // Đóng băng mục tiêu trong 5 giây
                        itemDisplay.remove(); // Xóa itemDisplay
                        cancel();
                        return;
                    }
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Thực hiện mỗi tick
    }

    private ItemStack createCustomItem(Material material, int customModelData) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(customModelData);
            item.setItemMeta(meta);
        }
        return item;
    }
}
