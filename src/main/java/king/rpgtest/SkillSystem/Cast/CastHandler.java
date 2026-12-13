package king.rpgtest.SkillSystem.Cast;

import king.rpgtest.Hook.WorldGuardHook;
import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import king.rpgtest.PlayerData.ActionBarManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import king.rpgtest.SkillSystem.Skill;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import static king.rpgtest.PlayerData.ActionBarManager.startGlobalActionBarTask;

public class CastHandler {
    private static final HashMap<UUID, Long> slowEffectMap = new HashMap<>();

    private final Skill skill;
    private final String requiredCast;
    private final Player caster;
    private final Runnable onSuccess;
    private final Runnable onTimeout;
    private final long timeout;

    public CastHandler(Skill skill, String requiredCast, Player caster, Runnable onSuccess, Runnable onTimeout, long timeout) {
        this.skill = skill;
        this.requiredCast = requiredCast;
        this.caster = caster;
        this.onSuccess = onSuccess;
        this.onTimeout = onTimeout;

        this.timeout = timeout;
    }

    public void start() {
        // 🎯 THÊM CHECK NPC - BỎ QUA CAST NẾU LÀ NPC
        if (isNPC(caster)) {
            Bukkit.getLogger().info("🎭 CastHandler bypassed for NPC: " + caster.getName());
            completeCast();
            return;
        }

        CharacterData playerData = PlayerDataManager.getCharacterData(caster);
        ItemStack item = caster.getInventory().getItemInMainHand();

        if (!ItemManager.checkAndWarn(caster, item)){
            stopCasting();
            return;
        }

        // Nếu có buff đặc biệt -> bỏ qua cast
        if (hasSkipCastBuff(caster)) {
            completeCast();
            return;
        }

        CastManager.clearCastEvent(caster.getName());
        CastManager.setRequiredCast(caster.getName(), requiredCast);
        CastManager.setCastingStatus(caster.getName(), true);
        long startTime = System.currentTimeMillis();

        // Kiểm tra tiến trình cast
        new BukkitRunnable() {
            @Override
            public void run() {
                if (System.currentTimeMillis() - startTime > timeout) {
                    caster.sendMessage(ChatColor.RED + "Cast thất bại do hết thời gian!");
                    stopCasting();
                    onTimeout.run();
                    cancel();
                    return;
                }

                if (!caster.isOnline() || caster.isDead() || PlayerDeathManager.isPlayerDead(caster.getUniqueId()) || !CastManager.isCasting(caster.getName())) {
                    stopCasting();
                    cancel();
                    return;
                }

                StringBuilder currentCast = CastManager.castMap.getOrDefault(caster.getName(), new StringBuilder());
                if (currentCast.length() > requiredCast.length()) {
                    caster.sendMessage(Main.getPlugin().getMessage("message.items.admin.skill_cast_cancel", null));
                    stopCasting();
                    onTimeout.run();
                    cancel();
                    return;
                }

                if (CastManager.checkCast(caster.getName(), requiredCast)) {
                    stopCasting();
                    completeCast();
                    cancel();
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L);

        CastManager.setCastingStatus(caster.getName(), true);
        CastManager.setRequiredCast(caster.getName(), requiredCast);
        startGlobalActionBarTask();

    }

    private void completeCast(){
        if(skill!=null)king.rpgtest.effect.CombatHolograms.show(caster,caster,"skill",0,skill.getName());
        onSuccess.run();
    }

    private void stopCasting() {
        Bukkit.getLogger().info("Stopping casting for: " + caster.getName());
        CastManager.clearCastEvent(caster.getName());
        CastManager.clearRequiredCast(caster.getName()); // <-- Đưa ra ngoài để luôn được gọi
        CastManager.setCastingStatus(caster.getName(), false);

        if (skill != null) {
            skill.deactivateSkill(caster); // Tắt kỹ năng khi cast bị hủy
        }
    }

    private boolean hasSkipCastBuff(Player player) {
        for (String buff : List.of("Tâm Thức Siêu Việt", "Chuyên Tâm Toàn Phần")) {
            if (Buff.hasBuff(player, buff)) {
                Buff.getActiveBuffForPlayer(player).get(buff).remove(player);
                return true;
            }
        }
        return false;
    }

    // 🎯 THÊM METHOD KIỂM TRA NPC
    private boolean isNPC(Player player) {
        // CÁCH 1: KIỂM TRA METADATA
        if (player.hasMetadata("NPC")) {
            return true;
        }

        // CÁCH 2: KIỂM TRA CITIZENS NPC
        try {
            if (net.citizensnpcs.api.CitizensAPI.getNPCRegistry().isNPC(player)) {
                return true;
            }
        } catch (Exception e) {
            // Citizens không có sẵn, bỏ qua
        }

        // CÁCH 3: KIỂM TRA TÊN (FALLBACK)
        String playerName = player.getName().toLowerCase();
        return playerName.contains("bot") || playerName.contains("npc");
    }

}