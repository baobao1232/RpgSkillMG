package king.rpgtest.Class.MucSu.Skills.MucSu1;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.effect.HealParticles;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public class LoiNguyenCau extends Skill {
    public LoiNguyenCau(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission, level, maxlevel);
    }
    private final int damage = super.getDamage();
    private final int levelreq = super.getLevelRequired();
    private final int cooldown = super.getCooldown();
    private final int mana = super.getMana();
    private final String getclass = super.getclassNAME();
    private final String name = super.getName();
    private final int level = super.getLevel();
    private final int maxlevel = super.getmaxLevel();

    private static final int MANA_RESTORE_PERCENTAGE = 10; // Tỉ lệ hồi mana

    @Override
    public void use(Player player) {
        if (!canActiveSkill(player)) {
            player.sendMessage("Bạn đang kích hoạt kỹ năng, vui lòng đợi");
            return;
        }

        activateSkill(player);
        PotionEffect slowness = new PotionEffect(PotionEffectType.SLOW, 3 * 20, 5); // 1 = mức độ chậm
        ItemStack paperitem = new ItemStack(Material.PAPER);
        PlayerDataManager.showHologramSkill(player, paperitem, 1311401, 1311405, 3, "DAU");
        player.addPotionEffect(slowness);
        // Đặt thời gian chờ (3 giây) trước khi thực hiện hành động
        new BukkitRunnable() {
            @Override
            public void run() {
                deactivateSkill(player); // Hủy kích hoạt kỹ năng sau khi niệm chú xong
                // Lấy danh sách các thành viên trong đội của người chơi
                List<Player> partyMembers = PartyManager.getPartyMembers(player);

                if (partyMembers != null) {
                    // Duyệt qua tất cả người chơi trong đội và hồi mana cho họ
                    for (Player member : partyMembers) {
                        restoreMana(player, member, MANA_RESTORE_PERCENTAGE);
                    }
                }
            }
        }.runTaskLater(Main.getPlugin(), 60L); // 60 ticks = 3 giây
    }

    private void restoreMana(Player player, Player member, int percentage) {
        PlayerData playerData = PlayerDataManager.getPlayerDataCache().get(player.getUniqueId());

        if (playerData == null){
            return;
        }

        int currentMP = playerData.getCURRENTMP();
        int maxMP = playerData.getMAXMP();

        int restoreAmount = (maxMP * percentage) / 100;

        int newMP = Math.min(currentMP + restoreAmount, maxMP); // Đảm bảo không vượt quá max mana
        playerData.setCURRENTMP(newMP);
        HealParticles.createHealParticles(member);
        PlayerDataManager.showHologram(member, "mp", newMP);

    }
}
