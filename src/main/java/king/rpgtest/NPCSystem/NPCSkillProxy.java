package king.rpgtest.NPCSystem;

import king.rpgtest.Class.KiSi.Skills.LacPhuongKich;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class NPCSkillProxy {

    public static void executeSkill(Skill skill, NPCSkillUser npcUser, Player target) {
        try {
            Bukkit.getLogger().info("🔍 === NPC SKILL EXECUTION DEBUG START ===");
            Bukkit.getLogger().info("🔍 Skill name: " + skill.getName());

            Skill realSkill = SkillManager.getSkillByName(skill.getName());
            Bukkit.getLogger().info("🔍 Real skill found: " + (realSkill != null));

            if (realSkill == null) {
                Bukkit.getLogger().warning("🔍 ❌ Real skill is NULL!");
                return;
            }

            if (npcUser.getEntity() instanceof Player npcPlayer) {
                Bukkit.getLogger().info("🔍 NPC Player valid: " + npcPlayer.getName());

                // KIỂM TRA METHOD useForNPC CÓ TỒN TẠI KHÔNG
                boolean hasUseForNPCMethod = false;
                try {
                    realSkill.getClass().getMethod("useForNPC", Player.class);
                    hasUseForNPCMethod = true;
                    Bukkit.getLogger().info("🔍 useForNPC method: FOUND");
                } catch (NoSuchMethodException e) {
                    Bukkit.getLogger().info("🔍 useForNPC method: NOT FOUND");
                }

                // THỰC THI SKILL
                if (hasUseForNPCMethod) {
                    Bukkit.getLogger().info("🔍 📞 Calling useForNPC()...");
                    realSkill.getClass().getMethod("useForNPC", Player.class).invoke(realSkill, npcPlayer);
                    Bukkit.getLogger().info("🔍 ✅ useForNPC() called successfully");
                } else {
                    Bukkit.getLogger().info("🔍 📞 Calling use() directly...");
                    realSkill.use(npcPlayer);
                    Bukkit.getLogger().info("🔍 ✅ use() called successfully");
                }

                // KIỂM TRA XEM SKILL CÓ THỰC SỰ CHẠY KHÔNG
                Bukkit.getLogger().info("🔍 🎯 Checking if skill actually executed...");

            } else {
                Bukkit.getLogger().warning("🔍 ❌ NPC entity is not a Player!");
            }

            Bukkit.getLogger().info("🔍 === NPC SKILL EXECUTION DEBUG END ===");

        } catch (Exception e) {
            Bukkit.getLogger().warning("🔍 ❌ NPC skill execution FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void executeUseMethodWithBypass(Skill skill, Player npcPlayer) {
        try {
            // GỌI use() METHOD NHƯNG BỎ QUA TẤT CẢ CHECK BẰNG REFLECTION
            java.lang.reflect.Method useMethod = skill.getClass().getMethod("use", Player.class);
            useMethod.invoke(skill, npcPlayer);
        } catch (Exception e) {
            Bukkit.getLogger().warning("Use method also failed: " + e.getMessage());
        }
    }

    private static boolean isBuffSkill(Skill skill) {
        String skillName = skill.getName().toLowerCase();
        return skillName.contains("buff") || skillName.contains("tăng") ||
                skillName.contains("hồi") || skillName.contains("giáp") ||
                skillName.contains("phòng") || skillName.contains("tốc độ");
    }

    private static Player createNPCPlayerProxy(NPCSkillUser npcUser) {
        // TRẢ VỀ PLAYER BẤT KỲ (TẠM THỜI)
        // HOẶC TẠO PROXY PLAYER CHO NPC
        return Bukkit.getOnlinePlayers().iterator().next(); // TẠM THỜI
    }

    private static void playSkillSound(Skill skill, Location location) {
        try {
            // DÙNG SOUND TỪ SKILL THẬT
            String soundName = skill.getSound();
            if (soundName != null && !soundName.isEmpty()) {
                location.getWorld().playSound(location,
                        org.bukkit.Sound.valueOf(soundName), 1.0f, 1.0f);
            }
        } catch (Exception e) {
            // SOUND MẶC ĐỊNH
            location.getWorld().playSound(location,
                    org.bukkit.Sound.ENTITY_PLAYER_ATTACK_STRONG, 1.0f, 1.0f);
        }
    }

    private static void spawnSkillParticles(Skill skill, Location location) {
        // PARTICLE EFFECT TỪ SKILL THẬT
        try {
            location.getWorld().spawnParticle(org.bukkit.Particle.SWEEP_ATTACK,
                    location.add(0, 1, 0), 5, 0.5, 0.5, 0.5, 0.1);
        } catch (Exception e) {
            // Ignore particle errors
        }
    }
}