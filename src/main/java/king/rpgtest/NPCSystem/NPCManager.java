package king.rpgtest.NPCSystem;

import king.rpgtest.Main;
import king.rpgtest.PlayerData.DamageSystem;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.npc.NPC;
import net.citizensnpcs.api.npc.NPCRegistry;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;

public class NPCManager {
    private static final Map<LivingEntity, NPCSkillUser> activeNPCs = new HashMap<>();
    private static final Map<NPCSkillUser, Map<String, Long>> npcCooldowns = new HashMap<>();
    private static final Map<NPCSkillUser, Integer> npcActionCooldowns = new HashMap<>();
    private static NPCManager instance;

    public static NPCManager getInstance() {
        if (instance == null) {
            instance = new NPCManager();
        }
        return instance;
    }

    public NPCSkillUser spawnNPC(Location location, String className, String npcName, int level) {
        if (!NPCClassSkills.isValidClass(className)) {
            Bukkit.getLogger().warning("Invalid class: " + className);
            return null;
        }

        try {
            // Spawn NPC sử dụng Citizens
            LivingEntity npcEntity = spawnCitizensNPC(location, npcName, className, level);

            if (npcEntity == null) {
                Bukkit.getLogger().warning("Failed to spawn NPC!");
                return null;
            }

            // Create NPCSkillUser
            NPCSkillUser npcUser = new NPCSkillUser(npcEntity, className, npcName, level);

            // Learn all skills for the class
            learnClassSkills(npcUser);

            // Register NPC
            activeNPCs.put(npcEntity, npcUser);
            npcCooldowns.put(npcUser, new HashMap<>());
            npcActionCooldowns.put(npcUser, 0);

            if(npcEntity instanceof Player p)CompanionAI.equip(p,npcUser);
            // Start AI behavior
            startNPCAI(npcUser);

            Bukkit.getLogger().info("Spawned NPC: " + npcName + " (" + className + ") at " + location);

            return npcUser;

        } catch (Exception e) {
            Bukkit.getLogger().severe("Error spawning NPC: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private LivingEntity spawnCitizensNPC(Location location, String npcName, String className, int level) {
        try {
            NPCRegistry registry = CitizensAPI.getNPCRegistry();
            NPC citizensNPC = registry.createNPC(EntityType.PLAYER, npcName);

            // 🛡️ QUAN TRỌNG: TẮT CHẾ ĐỘ BẢO VỆ ĐỂ NPC CÓ THỂ BỊ TẤN CÔNG
            citizensNPC.setProtected(false);

            citizensNPC.spawn(location);

            LivingEntity entity = (LivingEntity) citizensNPC.getEntity();
            if (entity == null) {
                Bukkit.getLogger().warning("Failed to get entity from Citizens NPC");
                return null;
            }

            // THÊM METADATA ĐỂ ĐÁNH DẤU ĐÂY LÀ NPC
            entity.setMetadata("NPC", new FixedMetadataValue(Main.getPlugin(), true));

            // SETUP NPC
            setupNPCAppearance(entity, className, npcName, level);

            return entity;

        } catch (Exception e) {
            Bukkit.getLogger().warning("Citizens spawn failed: " + e.getMessage());
            return null;
        }
    }

    private void setupNPCSkin(NPC citizensNPC, String className) {
        try {
            String skinName = getSkinForClass(className);
            Bukkit.getLogger().info("✅ NPC will use skin: " + skinName);

            // Citizens sẽ tự động xử lý skin, không cần set thủ công

        } catch (Exception e) {
            Bukkit.getLogger().warning("❌ Skin setup skipped: " + e.getMessage());
        }
    }

    private String getSkinForClass(String className) {
        // Skin cố định theo class
        switch (className.toUpperCase()) {
            case "KIEMKHACH":
                return "Steve";
            case "MUCSU":
                return "Alex";
            case "PHAPSUNGUYENTO":
                return "MHF_Enderman";
            case "THUATSI":
                return "MHF_Skeleton";
            case "XATHU":
                return "MHF_Creeper";
            case "TRIEUHOISU":
                return "MHF_Blaze";
            case "KISI":
                return "MHF_Zombie";
            case "NHACCONG":
                return "Notch";
            default:
                return "Steve";
        }
    }

    private void setupNPCAppearance(LivingEntity entity, String className, String name, int level) {
        // Customize NPC appearance
        entity.setCustomName("§e" + name + " §7[" + className + "]");
        entity.setCustomNameVisible(true);

        // 🛡️ THÊM CÁC SETTING ĐỂ NPC CÓ THỂ BỊ TẤN CÔNG
        if (entity instanceof Player) {
            Player npcPlayer = (Player) entity;
            // Cho phép NPC bị damage
            npcPlayer.setInvulnerable(false);
        }

        // Đảm bảo NPC không bị bất tử
        entity.setInvulnerable(false);

        // 🛡️ QUAN TRỌNG: SET HEALTH VÀ MAX HEALTH CHO NPC
        int maxHealth = Math.min(1024,100 + (level * 10)); // Ví dụ: 100 + 10 mỗi level
        entity.setMaxHealth(maxHealth);
        entity.setHealth(maxHealth);
    }

    public void learnClassSkills(NPCSkillUser npcUser) {
        List<Skill> classSkills = NPCClassSkills.getSkillsForClass(npcUser.getClassName());

        for (Skill skill : classSkills) {
            int maxLevel=Math.max(1,skill.getmaxLevel());
            String key=SkillManager.extractName(skill.getName());
            npcUser.setSkillLevel(key,maxLevel);
            if(!key.equals(skill.getName()))npcUser.getCharacterData().getSKILLS().put(skill.getName(),maxLevel);
            Bukkit.getLogger().info("NPC " + npcUser.getName() + " learned: " + skill.getName()+" MAX "+maxLevel);
        }
    }

    private void startNPCAI(NPCSkillUser npcUser) {
        new BukkitRunnable() {
            @Override
            public void run() {
                LivingEntity entity = npcUser.getEntity();

                // Check if NPC is still valid
                if (entity == null || !entity.isValid() || entity.isDead()) {
                    removeNPC(entity);
                    cancel();
                    return;
                }

                // Regenerate resources
                npcUser.regenerateMana();

                // Regenerate health khi không combat
                if (!isInCombat(npcUser)) {
                    npcUser.regenerateHealth();
                }

                if(entity instanceof Player p&&CompanionAI.isBot(p)){CompanionAI.tick(npcUser);return;}
                // Find target
                Player target = findNearestPlayer(entity, 15);

                if (target != null) {
                    // Di chuyển về phía target
                    moveTowardsTarget(npcUser, target);

                    // Thực hiện hành động (đánh thường hoặc skill)
                    performCombatAction(npcUser, target);
                } else {
                    // Reset action cooldown khi không có target
                    npcActionCooldowns.put(npcUser, 0);
                }

            }
        }.runTaskTimer(Main.getPlugin(), 20L, 10L); // Run every 0.5 second
    }

    private void performBasicAttack(NPCSkillUser npcUser, Player target) {
        try {
            LivingEntity entity = npcUser.getEntity();
            double distance = entity.getLocation().distance(target.getLocation());

            // Chỉ đánh thường nếu trong tầm (3 blocks)
            if (distance <= 3.0) {
                // ANIMATION: Swing arm
                entity.swingMainHand();

                // Tính damage đánh thường
                int damage = calculateBasicAttackDamage(npcUser);

                // SỬA: DÙNG DamageSystem.dealDamage() THAY VÌ target.damage()
                if (entity instanceof Player npcPlayer) {
                    DamageSystem.dealDamage(npcPlayer, target, damage, true, false, 1.0);
                } else {
                    // Fallback nếu không cast được thành Player
                    target.damage(damage, entity);
                }

                // Set combat state
                npcUser.setInCombat();

                // Hiệu ứng âm thanh
                target.getWorld().playSound(target.getLocation(),
                        org.bukkit.Sound.ENTITY_PLAYER_ATTACK_STRONG, 1.0f, 1.0f);


                // Particle effect
                target.getWorld().spawnParticle(org.bukkit.Particle.CRIT,
                        target.getLocation().add(0, 1, 0), 8, 0.3, 0.3, 0.3, 0.1);

                Bukkit.getLogger().info("NPC " + npcUser.getName() + " basic attack: " + damage + " damage");
            }
        } catch (Exception e) {
            Bukkit.getLogger().warning("Error in NPC basic attack: " + e.getMessage());
        }
    }

    private int calculateBasicAttackDamage(NPCSkillUser npcUser) {
        // Damage đánh thường dựa trên STR và level
        int baseDamage = 5 + (npcUser.getLevel() / 2);
        int strBonus = npcUser.getSTR() / 2;

        Random random = new Random();
        double variation = 0.8 + (random.nextDouble() * 0.4); // 0.8 - 1.2

        int damage = (int) ((baseDamage + strBonus) * variation);
        return Math.max(1, damage);
    }

    private void useRandomSkillByNPCClass(NPCSkillUser npcUser, Player target) {
        // Lấy class của NPC
        String npcClass = npcUser.getClassName();

        // Lấy danh sách skill theo class của NPC
        List<Skill> classSkills = NPCClassSkills.getSkillsForClass(npcClass);

        if (classSkills.isEmpty()) {
            // Nếu không có skill, đánh thường
            performBasicAttack(npcUser, target);
            return;
        }

        // Lọc skill có thể dùng (đủ mana, hết cooldown)
        List<Skill> usableSkills = new ArrayList<>();
        for (Skill skill : classSkills) {
            if (canUseSkill(npcUser, skill)) {
                usableSkills.add(skill);
            }
        }

        if (!usableSkills.isEmpty()) {
            // Chọn skill ngẫu nhiên từ những skill có thể dùng
            Random random = new Random();
            Skill selectedSkill = usableSkills.get(random.nextInt(usableSkills.size()));

            // Sử dụng skill
            useSkill(npcUser, selectedSkill, target);
        } else {
            // Nếu không có skill nào khả dụng, đánh thường
            performBasicAttack(npcUser, target);
        }
    }

    private void moveTowardsTarget(NPCSkillUser npcUser, Player target) {
        LivingEntity entity = npcUser.getEntity();
        Location npcLoc = entity.getLocation();
        Location targetLoc = target.getLocation();

        double distance = npcLoc.distance(targetLoc);

        // FIX: DÙNG CITIZENS NAVIGATOR ĐỂ DI CHUYỂN
        NPC citizensNPC = CitizensAPI.getNPCRegistry().getNPC(entity);
        if (citizensNPC != null) {
            if (distance > 3.0) {
                // DI CHUYỂN ĐẾN TARGET
                citizensNPC.getNavigator().setTarget(target, true);
                citizensNPC.getNavigator().getLocalParameters()
                        .speedModifier(1.5f)
                        .baseSpeed(0.5f);

                // ANIMATION DI CHUYỂN
                entity.swingMainHand();
            } else {
                // DỪNG LẠI KHI ĐỦ GẦN
                citizensNPC.getNavigator().cancelNavigation();
            }
        }

        // LUÔN NHÌN VỀ TARGET
        entity.teleport(new Location(
                npcLoc.getWorld(),
                npcLoc.getX(),
                npcLoc.getY(),
                npcLoc.getZ(),
                getYawTowards(npcLoc, targetLoc),
                npcLoc.getPitch()
        ));
    }

    private void performCombatAction(NPCSkillUser npcUser, Player target) {
        LivingEntity entity = npcUser.getEntity();
        double distance = entity.getLocation().distance(target.getLocation());

        // KIỂM TRA COOLDOWN
        int actionCooldown = npcActionCooldowns.getOrDefault(npcUser, 0);
        if (actionCooldown > 0) {
            npcActionCooldowns.put(npcUser, actionCooldown - 1);
            return;
        }

        Random random = new Random();

        // CHỈ HÀNH ĐỘNG KHI TRONG TẦM 5 BLOCKS
        if (distance <= 5.0) {
            if (distance <= 3.0) {
                // TRONG TẦM TẤN CÔNG
                if (random.nextDouble() < 0.4 && npcUser.getMana() > 10) {
                    useRandomSkillByNPCClass(npcUser, target);
                } else {
                    performBasicAttack(npcUser, target);
                }
            } else {
                // DI CHUYỂN ĐẾN GẦN HƠN
                moveTowardsTarget(npcUser, target);
            }

            // SET COOLDOWN
            npcActionCooldowns.put(npcUser, random.nextInt(3) + 2);
        } else {
            // DI CHUYỂN ĐẾN TARGET KHI XA
            moveTowardsTarget(npcUser, target);
        }
    }

    private float getYawTowards(Location from, Location to) {
        double dx = to.getX() - from.getX();
        double dz = to.getZ() - from.getZ();
        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90;

        // Normalize yaw to 0-360
        while (yaw < 0) {
            yaw += 360;
        }
        while (yaw > 360) {
            yaw -= 360;
        }

        return yaw;
    }

    private Player findNearestPlayer(LivingEntity npc, double radius) {
        Player nearest = null;
        double nearestDistance = radius;
        Location npcLoc = npc.getLocation();

        for (Player player : npc.getWorld().getPlayers()) {
            // Kiểm tra line of sight và không phải là NPC
            if (!hasLineOfSight(npc, player) || isNPC(player)) {
                continue;
            }

            double distance = player.getLocation().distance(npcLoc);
            if (distance <= radius && distance < nearestDistance) {
                nearest = player;
                nearestDistance = distance;
            }
        }

        return nearest;
    }

    private boolean isNPC(Player player) {
        // Kiểm tra nếu player thực sự là NPC
        return CitizensAPI.getNPCRegistry().isNPC(player);
    }

    private boolean hasLineOfSight(LivingEntity npc, Player player) {
        // Kiểm tra xem NPC có nhìn thấy player không
        return npc.hasLineOfSight(player);
    }

    private boolean isInCombat(NPCSkillUser npcUser) {
        return npcUser.isInCombat();
    }

    private boolean canUseSkill(NPCSkillUser npcUser, Skill skill) {
        // Check mana
        if (npcUser.getMana() < skill.getMana()) {
            return false;
        }

        // Check cooldown
        Map<String, Long> cooldowns = npcCooldowns.get(npcUser);
        if (cooldowns.containsKey(skill.getName())) {
            long cooldownTime = cooldowns.get(skill.getName());
            if (System.currentTimeMillis() < cooldownTime) {
                return false;
            }
        }

        return true;
    }

    // THÊM VÀO NPCManager.java - trong class NPCManager

    private void useSkill(NPCSkillUser npcUser, Skill skill, Player target) {
        try {
            // VALIDATION
            if (skill == null) {
                performBasicAttack(npcUser, target);
                return;
            }

            // GỌI SKILL THÔNG QUA PROXY
            NPCSkillProxy.executeSkill(skill, npcUser, target);

            // SET COOLDOWN VÀ MANA
            int cooldown = calculateNPCCooldown(npcUser, skill);
            long cooldownEnd = System.currentTimeMillis() + (cooldown * 1000L);
            npcCooldowns.get(npcUser).put(skill.getName(), cooldownEnd);
            npcUser.reduceMana(skill.getMana());
            npcUser.setInCombat();

            // ANIMATION
            npcUser.getEntity().swingMainHand();

            Bukkit.getLogger().info("NPC " + npcUser.getName() + " successfully used " + skill.getName());

        } catch (Exception e) {
            Bukkit.getLogger().warning("Error using skill " + skill.getName() + " for NPC: " + e.getMessage());
            // FALLBACK: ĐÁNH THƯỜNG
            performBasicAttack(npcUser, target);
        }
    }

    private int calculateNPCCooldown(NPCSkillUser npcUser, Skill skill) {
        // Base cooldown với reduction từ stats
        double baseCooldown = skill.getCooldown();
        double cdr = npcUser.getCharacterData().getSTATS().getCDR();
        return (int) (baseCooldown * (1.0 - cdr));
    }

    // === NPC DAMAGE SYSTEM ===
    public void onNPCDamage(LivingEntity npc, double damage, Player damager) {
        NPCSkillUser npcUser = getNPC(npc);
        if (npcUser != null && npcUser.isAlive()) {
            // Giảm health của NPC
            npcUser.damage((int) damage);

            // Set combat state
            npcUser.setInCombat();

            // Hiệu ứng khi nhận damage
            npc.getWorld().playSound(npc.getLocation(),
                    org.bukkit.Sound.ENTITY_PLAYER_HURT, 1.0f, 1.0f);

            // Particle effect
            npc.getWorld().spawnParticle(org.bukkit.Particle.DAMAGE_INDICATOR,
                    npc.getLocation().add(0, 1, 0), 5, 0.3, 0.3, 0.3, 0.1);

            // Kiểm tra nếu NPC chết
            if (!npcUser.isAlive()) {
                onNPCDeath(npc, damager);
            }

            Bukkit.getLogger().info("NPC " + npcUser.getName() + " took " + damage + " damage from " + (damager==null?"environment":damager.getName()));
        }
    }

    private void onNPCDeath(LivingEntity npc, Player killer) {
        NPCSkillUser npcUser = getNPC(npc);
        if (npcUser != null) {
            // Hiệu ứng chết
            npc.getWorld().playSound(npc.getLocation(),
                    org.bukkit.Sound.ENTITY_PLAYER_DEATH, 1.0f, 1.0f);

            npc.getWorld().spawnParticle(org.bukkit.Particle.POOF,
                    npc.getLocation().add(0, 1, 0), 10, 0.5, 0.5, 0.5, 0.1);

            // Thông báo
            if (killer != null) {
                killer.sendMessage("§6Bạn đã đánh bại " + npcUser.getName() + "!");
            }

            // Remove NPC
            removeNPC(npc);

            Bukkit.getLogger().info("NPC " + npcUser.getName() + " was killed by " + (killer != null ? killer.getName() : "unknown"));
        }
    }

    public boolean canNPCTakeDamage(LivingEntity npc) {
        NPCSkillUser npcUser = getNPC(npc);
        return npcUser != null && npcUser.isAlive();
    }

    public void removeNPC(LivingEntity npc) {
        NPCSkillUser npcUser = activeNPCs.remove(npc);
        if(npc instanceof Player p)CompanionAI.clear(p);
        if (npcUser != null) {
            npcCooldowns.remove(npcUser);
            npcActionCooldowns.remove(npcUser);

            // Remove Citizens NPC
            NPC citizensNPC = CitizensAPI.getNPCRegistry().getNPC(npc);
            if (citizensNPC != null) {
                citizensNPC.destroy();
            }

            Bukkit.getLogger().info("Removed NPC: " + npcUser.getName());
        }
    }

    public NPCSkillUser getNPC(LivingEntity entity) {
        return activeNPCs.get(entity);
    }

    public Collection<NPCSkillUser> getAllNPCs() {
        return activeNPCs.values();
    }

    public void cleanup() {
        for (LivingEntity entity : new ArrayList<>(activeNPCs.keySet())) {
            if (!entity.isValid() || entity.isDead()) {
                removeNPC(entity);
            }
        }
    }

    public void deleteAllNPCs() {
        for (LivingEntity entity : new HashSet<>(activeNPCs.keySet())) {
            removeNPC(entity);
        }
        Bukkit.getLogger().info("All NPCs were deleted on server shutdown.");
    }
}