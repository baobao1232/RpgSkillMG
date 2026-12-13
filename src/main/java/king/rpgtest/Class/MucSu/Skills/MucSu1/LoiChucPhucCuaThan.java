package king.rpgtest.Class.MucSu.Skills.MucSu1;

import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Cast.CastHandler;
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
import java.util.Map;

public class LoiChucPhucCuaThan extends Skill {
    public LoiChucPhucCuaThan(String name, int levelreq, int damage, int cooldown, int mana, String getClassPermission, int level, int maxlevel, int modelId, String cast, Map<String, Integer> prerequisites, String sound) {
        super(name, levelreq, damage, cooldown, mana, getClassPermission,level, maxlevel, modelId, cast, prerequisites, sound);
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

    public void ThucHienSkill(Player player){
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        if(playerData==null){deactivateSkill(player);return;}
        int levelSkill = playerData.getSkillLevel(name);
        int percentage=switch(levelSkill){case 2->15;case 3->29;default->5;};
        // The caster's maximum MP determines the support power for every recipient.
        int restoreAmount=(int)(Math.max(0L,(long)playerData.getMAXMP())*percentage/100L);

        // Lấy danh sách các thành viên trong đội của người chơi
        List<Player> partyMembers = PartyManager.getPartyMembers(player);

        if (partyMembers != null) {
            // Duyệt qua tất cả người chơi trong đội và hồi mana cho họ
            java.util.Set<Player> recipients=new java.util.LinkedHashSet<>(partyMembers);
            recipients.add(player);
            for (Player member : recipients) {
                restoreMana(player, member, restoreAmount);
            }
        }
        deactivateSkill(player); // Hủy kích hoạt kỹ năng sau khi niệm chú xong
    }

    private void restoreMana(Player player, Player member, int restoreAmount) {
        if(member==null||(!member.isOnline()&&!king.rpgtest.NPCSystem.CompanionAI.isBot(member))||!member.getWorld().equals(player.getWorld())||member.getLocation().distanceSquared(player.getLocation())>400||member.isDead()||king.rpgtest.PlayerDeathSystem.PlayerDeathManager.isPlayerDead(member.getUniqueId()))return;
        CharacterData playerData = PlayerDataManager.getCharacterData(member);

        if (playerData == null){
            return;
        }

        int currentMP = playerData.getCURRENTMP();
        int maxMP = playerData.getMAXMP();

        int newMP = (int)Math.min((long)currentMP + restoreAmount, (long)maxMP); // Đảm bảo không vượt quá max mana
        if(newMP<=currentMP)return;
        playerData.setCURRENTMP(newMP);
        king.rpgtest.PartySystem.EncounterRewards.support(player,member,newMP-currentMP);
        king.rpgtest.CombatSystem.Statistics.CombatStatistics.mana(player,0,newMP-currentMP);
        HealParticles.createHealParticles(member);
        king.rpgtest.effect.CombatHolograms.show(player,member,"mana",newMP-currentMP,null);

    }
}
