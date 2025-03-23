package king.rpgtest.SkillSystem.Cast;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.ActionBarManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.SkillSystem.Buff.Buff;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.UUID;

public class CastHandler {
    private static final HashMap<UUID, Long> slowEffectMap = new HashMap<>();

    private final String requiredCast;
    private final Player caster;
    private final Runnable onSuccess;
    private final Runnable onTimeout;
    private final long timeout;

    public CastHandler(String requiredCast, Player caster, Runnable onSuccess, Runnable onTimeout, long timeout) {
        this.requiredCast = requiredCast;
        this.caster = caster;
        this.onSuccess = onSuccess;
        this.onTimeout = onTimeout;
        this.timeout = timeout;
    }

    private void applySlowEffect(Player player, int durationTicks, int amplifier) {
        slowEffectMap.put(player.getUniqueId(), System.currentTimeMillis() + (durationTicks * 50L));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, durationTicks, amplifier));
    }

    private void removeSlowEffect(Player player) {
        Long expirationTime = slowEffectMap.get(player.getUniqueId());
        if (expirationTime != null && expirationTime > System.currentTimeMillis()) {
            player.removePotionEffect(PotionEffectType.SLOW);
            slowEffectMap.remove(player.getUniqueId());
        }
    }

    public void start() {
        CharacterData playerData = PlayerDataManager.getCharacterData(caster);

        // Nếu có buff đặc biệt -> bỏ qua cast
        if (Buff.hasBuff(caster, "Tâm Thức Siêu Việt")) {
            Buff.getActiveBuffForPlayer(caster).get("Tâm Thức Siêu Việt").remove(caster);
            onSuccess.run();
            return;
        }
        if (Buff.hasBuff(caster, "Chuyên Tâm Toàn Phần")) {
            Buff.getActiveBuffForPlayer(caster).get("Chuyên Tâm Toàn Phần").remove(caster);
            onSuccess.run();
            return;
        }

        // Nếu không phải pháp sư nguyên tố & không có skill "Di Chuyển Ngâm Phép" -> bị slow khi cast
        if (playerData != null && !playerData.getCLASS().equals("PHAPSUNGUYENTO")) {
            if (!playerData.hasSkill("Di Chuyển Ngâm Phép")) {
                applySlowEffect(caster, (int) timeout / 20, 3); // Slow cấp 3 khi cast
            }
        }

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

                if (PlayerDeathManager.isPlayerDead(caster.getUniqueId())) {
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
                    onSuccess.run();
                    cancel();
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L);

        // Kiểm tra liên tục để giữ slow trong thời gian cast
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!CastManager.isCasting(caster.getName())) {
                    removeSlowEffect(caster);
                    cancel();
                    return;
                }

                if (!caster.hasPotionEffect(PotionEffectType.SLOW)) {
                    applySlowEffect(caster, (int) timeout / 20, 255);
                }
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 20L); // Kiểm tra mỗi giây

        showActionBar(startTime);
    }

    private void showActionBar(long startTime) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!CastManager.isCasting(caster.getName())) {
                    ActionBarManager.updateCast("Không có");
                    cancel();
                    return;
                }

                long elapsed = System.currentTimeMillis() - startTime;
                long remaining = (timeout - elapsed) / 1000;

                if (remaining <= 0) {
                    ActionBarManager.updateCast("Không có");
                    cancel();
                    return;
                }

                String formattedCast = String.join("-", requiredCast.split(""));
                ActionBarManager.updateCast(ChatColor.YELLOW + "Cast: " + formattedCast + ChatColor.RED + " | " + remaining + "s");
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 20L);
    }

    private void stopCasting() {
        CastManager.clearCastEvent(caster.getName());
        CastManager.setCastingStatus(caster.getName(), false);
        removeSlowEffect(caster);
    }
}
