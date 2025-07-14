package king.rpgtest.SkillSystem;

import king.rpgtest.Class.NhacCong.NhacCongSkills;
import king.rpgtest.Class.XaThu.XaThuSkills;
import king.rpgtest.Class.KiSi.KiSiSkills;
import king.rpgtest.Class.KiemKhach.KiemKhachSkills;
import king.rpgtest.Class.MucSu.MucSuSkills;
import king.rpgtest.Class.Newbie.NewbieSkills;
import king.rpgtest.Class.PhapSuNguyenTo.PhapSuNguyenToSkills;
import king.rpgtest.Class.ThuatSi.ThuatSiSkills;
import king.rpgtest.Class.TrieuHoiSu.TrieuHoiSuSkills;
import king.rpgtest.ConfigManager;
import king.rpgtest.Hook.WorldGuardHook;
import king.rpgtest.ItemSystem.ItemManager;
import king.rpgtest.Main;
import king.rpgtest.PartySystem.PartyManager;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerDataListener;
import king.rpgtest.PlayerData.PlayerDataManager;
import king.rpgtest.PlayerDeathSystem.PlayerDeathManager;
import king.rpgtest.PlayerUntil;
import king.rpgtest.SkillSystem.Buff.Buff;
import org.bukkit.*;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SkillManager {
    private final JavaPlugin plugin;
    private static final List<Skill> skillsList = new ArrayList<>();
    private static final Map<Player, Map<String, Long>> cooldowns = new HashMap<>(); // Lưu trữ cooldown của mỗi kỹ năng cho mỗi người chơi
    private static final Set<Player> lockedPlayers = new HashSet<>();
    private static final Map<String, Boolean> skillStatus = new HashMap<>();
    private static final Map<Player, Long> lockExpireTimes = new HashMap<>();
    private static HashMap<LivingEntity, ArmorStand> stunDisplays = new HashMap<>();
    private static final Map<LivingEntity, ItemDisplay> freezeDisplays = new HashMap<>();
    private static final Map<LivingEntity, ItemDisplay> troichanDisplays = new HashMap<>();
    private static final Map<LivingEntity, ItemDisplay> nguDisplays = new HashMap<>();

    public SkillManager(JavaPlugin plugin) {
        this.plugin = plugin;
        initializeSkills();
    }


    public static void initializeSkills() {
        Map<String, Class<? extends Skill>> skillClasses = new HashMap<>();
        skillClasses.put("MUCSU", MucSuSkills.class);
        skillClasses.put("KIEMKHACH", KiemKhachSkills.class);
        skillClasses.put("PHAPSUNGUYENTO", PhapSuNguyenToSkills.class);
        skillClasses.put("THUATSI", ThuatSiSkills.class);
        skillClasses.put("XATHU", XaThuSkills.class);
        skillClasses.put("TRIEUHOISU", TrieuHoiSuSkills.class);
        skillClasses.put("KISI", KiSiSkills.class);
        skillClasses.put("NHACCONG", NhacCongSkills.class);
        skillClasses.put("NEWBIE", NewbieSkills.class);

        for (String classKey : skillClasses.keySet()) {
            loadSkillsFromYAML(classKey.toLowerCase(), classKey, skillClasses.get(classKey));
        }
    }

    private static void loadSkillsFromYAML(String fileName, String className, Class<? extends Skill> skillClass) {
        FileConfiguration config = ConfigManager.getCustomConfig(fileName);
        for (String key : config.getKeys(false)) {
            try {
                String name = config.getString(key + ".name");
                int level = config.getInt(key + ".level");
                int mana = config.getInt(key + ".mana_cost");
                int damage = config.getInt(key + ".damage");
                int cooldown = config.getInt(key + ".cooldown");
                int skillLevel = config.getInt(key + ".skill_level");
                int maxLevel = config.getInt(key + ".max_level");
                int modelId = config.getInt(key + ".model_id");
                String skillOrder = config.getString(key + ".skill_order", "");

                Map<String, Integer> prerequisites = new HashMap<>();
                if (config.contains(key + ".prerequisites")) {
                    String prereqSkill = config.getString(key + ".prerequisites.Skill");
                    int prereqLevel = config.getInt(key + ".prerequisites.Level");
                    prerequisites.put(prereqSkill, prereqLevel);
                }

                Skill skill = skillClass.getConstructor(
                        String.class, int.class, int.class, int.class, int.class,
                        String.class, int.class, int.class, int.class,
                        String.class, Map.class
                ).newInstance(name, level, damage , cooldown, mana, className,
                        skillLevel, maxLevel, modelId, skillOrder, prerequisites);
                Bukkit.getLogger().info("Skill: " + name + ", Level: " + level + ", Mana: " + mana + ", Damage: " + damage);

                SkillManager.getSkillsList().add(skill);
            } catch (Exception e) {
                System.out.println("[SkillLoader] Error loading skill: " + key + " from " + fileName + ".yml");
                e.printStackTrace();
            }
        }
    }

    public static List<Skill> getSkillsList() {
        return skillsList;
    }

    public static void clearSkills() {
        skillsList.clear();  // Giả sử skillsList là danh sách chứa các kỹ năng.
    }

    public long useSkill(Player player, int skillIndex, int hotbarSlot) {
        ItemStack item = player.getInventory().getItemInMainHand();

        if (!ItemManager.checkAndWarn(player, item)) return -1;

        if (!WorldGuardHook.isPvPEnabled(player.getLocation())) {
            player.sendMessage(ChatColor.RED + "Bạn không thể sử dụng kỹ năng trong khu vực an toàn!");
            return -1;
        }

        if (!isValidIndex(skillIndex, skillsList.size()) || !isValidIndex(hotbarSlot, 9)) return -1;


        Skill skill = skillsList.get(skillIndex);

        if (!skill.canActiveSkill(player)) return -1;
        if (isSkillLocked(player)) {
            player.sendMessage(Main.getPlugin().getMessage("message.items.admin.skill_locked", null));
            return -1;
        }
        CharacterData characterData = PlayerDataManager.getCharacterData(player);
        if (characterData == null) {
            player.sendMessage("Dữ liệu nhân vật không tìm thấy!");
            return -1;
        }
        String nameSkill = skill.getName();
        int manaCost = skill.getMana();
        int playerMana = characterData.getCURRENTMP();
        if (playerMana < manaCost) {
            player.sendMessage(Main.getPlugin().getMessage("message.items.admin.skill_notenough_mana", null));
            return -1;
        }
        if (!hasCooldown(player, skill.getName())) {
            skill.use(player);
            characterData.setCURRENTMP(playerMana - manaCost);
            int reducedCooldown = SkillManager.getCooldownByLevel(player, skill);
            setCooldown(player, skill.getName(), reducedCooldown);
            updateItemStack(player, skill, reducedCooldown, hotbarSlot);

            new BukkitRunnable() {
                @Override
                public void run() {
                    long remaining = getRemainingCooldown(player, skill.getName());
                    if (remaining > 0) {
                        updateItemStack(player, skill, remaining, hotbarSlot);
                    } else {
                        cancel();
                    }
                }
            }.runTaskTimer(plugin, 20L, 20L);
        } else {
            return getRemainingCooldown(player, skill.getName());
        }

        return SkillManager.getCooldownByLevel(player, skill);
    }

    private boolean isValidIndex(int index, int maxExclusive) {
        return index >= 0 && index < maxExclusive;
    }

    private void updateItemStack(Player player, Skill skill, long cooldownSeconds, int hotbarSlot) {
        ItemStack[] contents = player.getInventory().getContents();
        ItemStack skillItem = contents[hotbarSlot];

        if (skillItem == null || !skillItem.hasItemMeta()) return;

        ItemMeta meta = skillItem.getItemMeta();
        if (meta == null) return;

        meta.setDisplayName(meta.getDisplayName());

        List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
        lore.removeIf(line -> line.startsWith("Cooldown:"));

        int amount;
        if (cooldownSeconds > 64) {
            amount = 64;
            lore.add("Cooldown: " + cooldownSeconds + "s");
        } else {
            amount = (int) Math.max(1, cooldownSeconds);
        }

        meta.setLore(lore);
        skillItem.setItemMeta(meta);
        skillItem.setAmount(amount);

        player.getInventory().setItem(hotbarSlot, skillItem);
    }


    // Phương thức để kiểm tra xem một kỹ năng có trong cooldown không
    public boolean hasCooldown(Player player, String skillName) {
        String realname = extractName(skillName);
        if (!cooldowns.containsKey(player) || !cooldowns.get(player).containsKey(realname)) {
            return false;
        }
        long cooldownTime = cooldowns.get(player).get(realname);
        long currentTime = System.currentTimeMillis();
        return cooldownTime > currentTime;
    }

    public void setCooldown(Player player, String skillName, long cooldown) {
        String realname = extractName(skillName);
        Map<String, Long> playerCooldowns = cooldowns.computeIfAbsent(player, k -> new HashMap<>());
        long currentTime = System.currentTimeMillis();
        long cooldownTime = currentTime + (cooldown * 1000);
        playerCooldowns.put(realname, cooldownTime);
    }

    public void removeCooldown(Player player) {
        cooldowns.remove(player);
    }

    // Phương thức giả định để lấy tất cả kỹ năng
    private List<Skill> getAllSkills() {
        // Trả về danh sách tất cả kỹ năng
        return new ArrayList<>(); // Cần được thay thế bằng logic thực tế để lấy kỹ năng
    }

    public long getRemainingCooldown(Player player, String skillName) {
        String realname = extractName(skillName);
        if (!cooldowns.containsKey(player) || !cooldowns.get(player).containsKey(realname)) {
            return 0; // Trả về 0 nếu không có cooldown hoặc không có cooldown cho kỹ năng này
        }
        long cooldownTime = cooldowns.get(player).get(realname);
        long currentTime = System.currentTimeMillis();
        long remainingTime = cooldownTime - currentTime;
        return remainingTime > 0 ? remainingTime / 1000 : 0; // Chia cho 1000 để chuyển từ milliseconds thành giây
    }

    public static boolean isSkillItem(ItemStack itemStack) {
        if (itemStack == null || !itemStack.hasItemMeta()) {
            return false;
        }

        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null || !meta.hasDisplayName()) {
            return false;
        }

        // Lấy display name và loại bỏ màu sắc
        String displayName = ChatColor.stripColor(extractName(meta.getDisplayName()));

        // Kiểm tra xem display name có trùng với tên của bất kỳ skill nào hay không
        for (Skill skill : getSkillsList()) {
            if (displayName.equals(skill.getName())) {
                return true;
            }
        }

        return false;
    }

    public static Skill getSkillFromItem(ItemStack itemStack) {
        if (!isSkillItem(itemStack)) {
            return null;
        }

        ItemMeta meta = itemStack.getItemMeta();
        if (meta == null || !meta.hasDisplayName()) {
            return null;
        }

        String strippedName = ChatColor.stripColor(meta.getDisplayName());

        for (Skill skill : getSkillsList()) {
            if (strippedName.equals(skill.getName())) {
                return skill;
            }
        }

        return null;
    }


    public static Skill getSkillByName(String name) {
        if (name == null || name.isEmpty()) {
            return null; // Trả về null nếu tên không hợp lệ
        }

        String strippedName = ChatColor.stripColor(extractName(name)); // Loại bỏ màu sắc khỏi tên tìm kiếm

        for (Skill skill : skillsList) {
            if (skill != null && skill.getName() != null &&
                    ChatColor.stripColor(skill.getName()).equals(strippedName)) {
                return skill; // Trả về kỹ năng nếu tên không có màu sắc giống nhau
            }
        }
        return null; // Trả về null nếu không tìm thấy kỹ năng nào có tên tương ứng
    }

    public static int getMaxSkillLevel(String skillName) {
        int maxLevel = 0; // Khởi tạo maxLevel bằng 0
        String strippedName = ChatColor.stripColor(extractName(skillName));

        for (Skill skill : skillsList) {
            if (skill != null && skill.getName() != null && ChatColor.stripColor(skill.getName()).equals(strippedName)) {
                maxLevel = skill.getmaxLevel();
            }
        }
        return maxLevel;
    }

    public static int getLevelSkill(Player player, String name) {
        if (player == null || name == null || name.trim().isEmpty()) {
            return 0;
        }

        CharacterData characterData = PlayerDataManager.getCharacterData(player);
        if (characterData == null) {
            return 0;
        }

        return characterData.getSkillLevel(name);
    }

    //Debuff

    public static void lockAllSkills(Player player, long durationSeconds) {
        // Chuyển đổi từ giây sang mili giây
        long durationMillis = durationSeconds * 1000L;

        // Tính thời gian hết hạn
        long expireTime = System.currentTimeMillis() + durationMillis;
        lockExpireTimes.put(player, expireTime);
        lockedPlayers.add(player);

        // Debug thông tin khóa
        Bukkit.getLogger().info("Locked skills for player " + player.getName() + " until " + expireTime);

        Buff khoaSkill = new Buff("Câm Lặng", "None", 0, (int) durationSeconds, Buff.BuffType.DEBUFF);
        khoaSkill.apply(player);

        // Chuyển đổi mili giây sang ticks
        long ticks = durationMillis / 50L;

        // Tạo một task để tự động mở khóa sau thời gian hết hạn
        Bukkit.getScheduler().runTaskLater(Main.getPlugin(), () -> {
            unlockAllSkills(player);  // Mở khóa kỹ năng
            khoaSkill.remove(player); // Xóa buff "Câm Lặng"
        }, ticks);
    }


    // Mở khóa tất cả kỹ năng của người chơi
    public static void unlockAllSkills(Player player) {
        // Debug thông tin mở khóa
        Bukkit.getLogger().info("Unlocking skills for player " + player.getName());

        lockedPlayers.remove(player);
        lockExpireTimes.remove(player);
    }

    // Kiểm tra xem người chơi có đang bị khóa không
    public static boolean isSkillLocked(Player player) {
        // Kiểm tra thời gian hết hạn
        Long expireTime = lockExpireTimes.get(player);

        if (expireTime != null) {
            // Debug thông tin hết hạn
            Bukkit.getLogger().info("Checking lock for player " + player.getName() + ": expireTime = " + expireTime);

            if (System.currentTimeMillis() > expireTime) {
                // Thời gian khóa đã hết, mở khóa
                unlockAllSkills(player);
                return false;
            }
        }

        // Debug thông tin trạng thái khóa
        boolean isLocked = lockedPlayers.contains(player);
        Bukkit.getLogger().info("Player " + player.getName() + " is " + (isLocked ? "locked" : "not locked"));

        return isLocked;
    }

    //choang
    private static void createStunDisplay(LivingEntity entity) {
        removeStunDisplay(entity);
        // Lấy vị trí của entity và thêm 1 khối lên trên để hiển thị ở khoảng giữa entity
        Location location = entity.getLocation().add(0, 0, 0); // Cộng thêm 1 đơn vị để không chồng lên entity

        // Tạo một ArmorStand tại vị trí đã xác định
        ArmorStand armorStand = (ArmorStand) entity.getWorld().spawn(location, ArmorStand.class);

        // Thiết lập thuộc tính của ArmorStand
        armorStand.setGravity(false); // Không bị rơi
        armorStand.setMarker(true); // Đặt để armor stand không bị va chạm
        armorStand.setInvisible(true); // Ẩn armor stand

        // Tạo item Paper với model data ID là 19962
        ItemStack paperItem = new ItemStack(Material.PAPER);
        ItemMeta meta = paperItem.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(19962); // Set model data ID
            paperItem.setItemMeta(meta);
        }

        // Đặt item Paper vào tay chính của ArmorStand
        armorStand.getEquipment().setHelmet(paperItem);

        // Lưu ArmorStand vào HashMap (sử dụng LivingEntity làm key)
        stunDisplays.put(entity, armorStand);

        // Tạo hiệu ứng quay vòng vòng
        new BukkitRunnable() {
            private float angle = 0; // Góc quay ban đầu

            @Override
            public void run() {
                // Kiểm tra nếu ArmorStand không tồn tại hoặc entity đã bị xóa khỏi stunDisplays
                if (!stunDisplays.containsKey(entity) || !armorStand.isValid()) {
                    this.cancel(); // Dừng runnable
                    return;
                }

                // Cập nhật vị trí và góc quay
                angle -= 5; // Giảm góc quay (quay ngược chiều kim đồng hồ)
                if (angle < 0) angle += 360; // Reset góc khi nhỏ hơn 0

                Location newLocation = armorStand.getLocation();
                newLocation.setYaw(angle); // Đặt hướng quay
                armorStand.teleport(newLocation); // Cập nhật vị trí của ArmorStand
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 2L); // Chạy mỗi 2 tick (0.1 giây)
    }

    // Phương thức gỡ bỏ ItemDisplay
    public static void removeStunDisplay(LivingEntity target) {
        if (stunDisplays.containsKey(target)) {
            ArmorStand stunIndicator = stunDisplays.get(target);
            if (stunIndicator != null && !stunIndicator.isDead()) {
                stunIndicator.remove(); // Xóa ArmorStand
            }
            stunDisplays.remove(target); // Xóa khỏi danh sách
        }
    }


    // Phương thức applyStun (như đã đề cập trước đó)
    public static void applyStun(LivingEntity target, long timeInSeconds) {
        String stunName = "Choáng";
        removeStunDisplay(target);
        // Kiểm tra nếu target đang ở trên không, nếu có thì đưa xuống đất
        double targetY = target.getLocation().getY();
        double groundY = getGroundY(target.getLocation());

        // Nếu Y của target cao hơn mặt đất, và không phải là vị trí Y của target đang ở dưới mặt đất
        if (targetY > groundY) {
            Location groundLocation = target.getLocation().clone();
            // Đảm bảo không đưa target xuống quá sâu, chỉ cần đưa xuống đúng mặt đất
            groundLocation.setY(groundY + 1); // Đặt target lên một block phía trên mặt đất (chỉ đứng trên block)
            target.teleport(groundLocation); // Đưa target xuống đất
        }
        createStunDisplay(target); // Hiển thị hiệu ứng stun

        // Nếu là Player, kiểm tra buff stun hiện tại
        if (target.getType() == EntityType.PLAYER) {
            Player player = (Player) target;

            // Kiểm tra nếu player đã có stun
            Map<String, Buff> playerBuffs = Buff.getActiveBuffForPlayer(player);
            if (playerBuffs.containsKey(stunName)) {
                Buff existingStun = playerBuffs.get(stunName);
                existingStun.extend((int) timeInSeconds); // Kéo dài thời gian stun
                return;
            }

            // Áp dụng stun mới nếu chưa có
            Buff stun = new Buff(stunName, "None", 0, (int) timeInSeconds, Buff.BuffType.DEBUFF);
            lockAllSkills(player, timeInSeconds); // Khóa kỹ năng
            player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, (int) timeInSeconds * 20, 1, false, false)); // Thêm hiệu ứng mù
            stun.apply(player);
        } else {
            // Nếu là mob, tắt AI
            target.setAI(false);
        }

        // Lên lịch để gỡ stun sau thời gian hiệu lực
        new BukkitRunnable() {
            @Override
            public void run() {
                if (target.getType() == EntityType.PLAYER) {
                    Player player = (Player) target;
                    unlockAllSkills(player); // Mở khóa kỹ năng
                    player.removePotionEffect(PotionEffectType.BLINDNESS); // Xóa hiệu ứng mù
                    Buff.getActiveBuffForPlayer(player).remove(stunName); // Xóa buff stun
                } else {
                    target.setAI(true); // Bật lại AI cho mob
                }
                removeStunDisplay(target); // Gỡ hiệu ứng stun
            }
        }.runTaskLater(Main.getPlugin(), timeInSeconds * 20L);
    }


    //dong bang
    private static void createFreezeDisplay(LivingEntity target) {
        removeFreezeDisplay(target);
        Location location = target.getLocation().add(0, 0, 0);
        ItemDisplay itemDisplay = (ItemDisplay) target.getWorld().spawn(location, ItemDisplay.class);
        ItemStack itemStack = new ItemStack(Material.PAPER); // Item hiển thị là băng
        ItemMeta meta = itemStack.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(1311501);
            itemStack.setItemMeta(meta); // Gán lại item meta đã cập nhật
        }
        itemDisplay.setItemStack(itemStack);
        itemDisplay.setCustomName("Đóng Băng!");
        itemDisplay.setCustomNameVisible(true);
        itemDisplay.setTransformation(new Transformation(
                new Vector3f(0, 0, 0), // Vị trí (offset)
                new Quaternionf(),      // Xoay
                new Vector3f(1.5f, 1.5f, 1.5f), // Tăng kích thước
                new Quaternionf()       // Xoay bổ sung (không cần thiết ở đây)
        ));


        freezeDisplays.put(target, itemDisplay);
    }

    // Xóa hiển thị đóng băng trên đầu mục tiêu
    private static void removeFreezeDisplay(LivingEntity target) {
        ItemDisplay itemDisplay = freezeDisplays.remove(target);
        if (itemDisplay != null) {
            itemDisplay.remove();
        }
    }

    public static void applyFreeze(LivingEntity target, long durationMillis) {
        // Xóa hiển thị cũ nếu có
        removeFreezeDisplay(target);
        createFreezeDisplay(target); // Tạo hiển thị mới

        String freezeName = "Đóng Băng";

        if (target.getType() == EntityType.PLAYER) {
            Player player = (Player) target;

            // Kiểm tra xem người chơi đã có hiệu ứng "Đóng Băng" chưa
            Map<String, Buff> playerBuffs = Buff.getActiveBuffForPlayer(player);
            if (playerBuffs.containsKey(freezeName)) {
                Buff existingFreeze = playerBuffs.get(freezeName);
                existingFreeze.extend((int) durationMillis); // Kéo dài thời gian đóng băng
                player.setFreezeTicks(Math.max(player.getFreezeTicks(), (int) (durationMillis * 20))); // Kéo dài thời gian đóng băng
                return;
            }

            // Tạo buff mới và áp dụng
            Buff freeze = new Buff(freezeName, "none", 0, (int) durationMillis, Buff.BuffType.DEBUFF);
            player.setFreezeTicks((int) (durationMillis * 20)); // Đóng băng người chơi
            freeze.apply(player);
            lockAllSkills(player, durationMillis); // Khóa kỹ năng
        } else {
            target.setAI(false); // Tắt AI cho mob
        }

        // Tự động kết thúc hiệu ứng sau thời gian
        new BukkitRunnable() {
            @Override
            public void run() {
                if (target.getType() == EntityType.PLAYER) {
                    Player player = (Player) target;
                    unlockAllSkills(player); // Mở khóa kỹ năng
                    Buff.getActiveBuffForPlayer(player).remove(freezeName); // Xóa buff khỏi danh sách
                } else {
                    target.setAI(true); // Bật lại AI cho mob
                }
                removeFreezeDisplay(target); // Xóa hiển thị
            }
        }.runTaskLater(Main.getPlugin(), durationMillis * 20L);
    }


    //troi chan
    private static void createTroiChanDisplay(LivingEntity target) {
//        removeTroiChanDisplay(target);
//        Location location = target.getLocation().add(0, 0, 0);
//        ItemDisplay itemDisplay = (ItemDisplay) target.getWorld().spawn(location, ItemDisplay.class);
//        ItemStack itemStack = new ItemStack(Material.PAPER); // Item hiển thị là băng
//        ItemMeta meta = itemStack.getItemMeta();
//        if (meta != null) {
//            meta.setCustomModelData(19963);
//            itemStack.setItemMeta(meta); // Gán lại item meta đã cập nhật
//        }
//        itemDisplay.setItemStack(itemStack);
//        itemDisplay.setCustomName("Trói Chân!");
//        itemDisplay.setCustomNameVisible(true);
//        troichanDisplays.put(target, itemDisplay);
    }

    // Xóa hiển thị đóng băng trên đầu mục tiêu
    private static void removeTroiChanDisplay(LivingEntity target) {
        ItemDisplay itemDisplay = troichanDisplays.remove(target);
        if (itemDisplay != null) {
            itemDisplay.remove();
        }
    }

    public static void applyTroiChan(LivingEntity target, long durationMillis) {
        if (target == null || !target.isValid() || target.isDead()) return;

//        removeTroiChanDisplay(target);
//        createTroiChanDisplay(target);
        Buff troiChan = new Buff("Trói Chân", "none", 0, (int) durationMillis, Buff.BuffType.DEBUFF);

        if (target.getType() == EntityType.PLAYER) {
            Player player = (Player) target;
            troiChan.apply(player);
        } else {
            target.setAI(false);
            target.setVelocity(new Vector(0, 0, 0));
            target.setGravity(false);
            target.setSilent(true);
            if (target instanceof Mob mob) {
                mob.setTarget(null); // Ngăn nó đuổi player
            }
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                if (target == null || !target.isValid() || PlayerDeathManager.isPlayerDead(target.getUniqueId())) {
                    //removeTroiChanDisplay(target);
                    cancel();
                    return;
                }

                if (target.getType() == EntityType.PLAYER) {
                    troiChan.remove((Player) target);
                } else {
                    target.setAI(true);
                    target.setGravity(true);
                    target.setSilent(false);
                }

                //removeTroiChanDisplay(target);
            }
        }.runTaskLater(Main.getPlugin(), durationMillis * 20L);
    }



    //ngu
    private static void createNguDisplay(LivingEntity target) {
        removeNguDisplay(target);
        Location location = target.getLocation().add(0, 0, 0);
        ItemDisplay itemDisplay = (ItemDisplay) target.getWorld().spawn(location, ItemDisplay.class);
        ItemStack itemStack = new ItemStack(Material.PAPER); // Item hiển thị là băng
        ItemMeta meta = itemStack.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(19963);
            itemStack.setItemMeta(meta); // Gán lại item meta đã cập nhật
        }
        itemDisplay.setItemStack(itemStack);
        itemDisplay.setCustomName("Ngủ!");
        itemDisplay.setCustomNameVisible(true);
        nguDisplays.put(target, itemDisplay);
    }

    // Xóa hiển thị đóng băng trên đầu mục tiêu
    private static void removeNguDisplay(LivingEntity target) {
        ItemDisplay itemDisplay = nguDisplays.remove(target);
        if (itemDisplay != null) {
            itemDisplay.remove();
        }
    }

    public static void applyNgu(LivingEntity target, long durationMillis) {
        removeNguDisplay(target);
        createNguDisplay(target);
        Buff ngu = new Buff("Ngủ", "none", 0, (int) durationMillis, Buff.BuffType.DEBUFF);

        if (target.getType() == EntityType.PLAYER) {
            Player player = (Player) target;
            ngu.apply(player);
            lockAllSkills(player, durationMillis); // Khóa kỹ năng
        } else {
            target.setAI(false); // Tắt AI cho mob
        }
        target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, (int) durationMillis * 20, 5)); // 200 ticks (10 giây), cấp độ 1
        target.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, (int) durationMillis * 20, 5)); // 200 ticks (10 giây), cấp độ 0

        new BukkitRunnable() {
            @Override
            public void run() {
                if (target.getType() == EntityType.PLAYER) {
                    Player player = (Player) target;
                    unlockAllSkills(player);
                    ngu.remove(player);
                } else {
                    target.setAI(true); // Bật lại AI cho mob
                }
                removeNguDisplay(target); // Xóa hiển thị đóng băng
            }
        }.runTaskLater(Main.getPlugin(), durationMillis * 20L);
    }

    public static int healAmout(Player player, int baseHeal, double factor, String name) {
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        int playerAP = playerData.getSTATS().getAP();
        int playerBA = playerData.getSTATS().getBA(); // Lấy chỉ số BA
        int baseUP = playerData.getSkillLevel(name) + baseHeal;
        double sqrtAP = Math.sqrt(playerAP);
        double additionalHealFromAP = sqrtAP * factor;
        // Tính thêm lượng hồi phục dựa trên BA
        int additionalHealFromBA = playerBA * 5; // Mỗi điểm BA tăng 5 điểm hồi phục
        int additionalHealInt = (int) Math.floor(additionalHealFromAP) + additionalHealFromBA;
        int totalHeal = baseHeal + additionalHealInt;
        return totalHeal;
    }

    public static boolean isSkillActive(String skillName) {
        String realName = extractName(skillName);
        return skillStatus.getOrDefault(realName, false);
    }

    public static void setSkillActive(String skillName, boolean isActive) {
        String realName = extractName(skillName);
        skillStatus.put(realName, isActive);
    }

    public static LivingEntity getTargetEntity(Player player, double range) {
        // Lấy vị trí và hướng nhìn của player
        Location eyeLocation = player.getEyeLocation();
        Vector direction = eyeLocation.getDirection().normalize();

        // Tính toán vị trí cuối cùng theo khoảng cách
        Location targetLocation = eyeLocation.clone().add(direction.multiply(range));

        // Quét các entity trong phạm vi của khoảng cách
        for (Entity entity : player.getWorld().getNearbyEntities(eyeLocation, range, range, range)) {
            // Kiểm tra xem entity có phải là LivingEntity không và không phải chính người chơi
            if (entity instanceof LivingEntity && entity != player) {
                LivingEntity livingEntity = (LivingEntity) entity;
                // Kiểm tra xem entity có nằm trên đường thẳng giữa player và vị trí cuối không
                if (isEntityInLineOfSight(eyeLocation, targetLocation, livingEntity)) {
                    return livingEntity; // Trả về entity đầu tiên nằm trên đường ngắm
                }
            }
        }
        return null; // Không có entity nào trong tầm ngắm
    }

    private static boolean isEntityInLineOfSight(Location start, Location end, LivingEntity entity) {
        // Kiểm tra nếu entity nằm trong vùng đường ngắm
        Location entityLocation = entity.getLocation();
        Vector lineToEntity = entityLocation.toVector().subtract(start.toVector());
        Vector direction = end.toVector().subtract(start.toVector()).normalize();
        double dotProduct = lineToEntity.normalize().dot(direction);

        // Nếu dotProduct gần với 1 nghĩa là entity gần đường ngắm
        return dotProduct > 0.99;
    }

    public static LivingEntity LayTargetTrongTamNhin(Player player, double range) {
        // Sử dụng ray tracing để tìm thực thể sống
        RayTraceResult result = player.getWorld().rayTraceEntities(
                player.getEyeLocation(), // Vị trí mắt của player
                player.getEyeLocation().getDirection(), // Hướng nhìn của player
                range, // Khoảng cách ray trace
                entity -> entity instanceof LivingEntity
                        && !(entity instanceof ArmorStand) // Bỏ qua ArmorStand
                        && entity != player
                        && !isTargetInParty(player, (LivingEntity) entity) // Bỏ qua mục tiêu trong cùng party
        );

        if (result != null && result.getHitEntity() instanceof LivingEntity) {
            return (LivingEntity) result.getHitEntity(); // Trả về LivingEntity đầu tiên tìm thấy
        }

        return null; // Không có thực thể nào trong tầm nhìn
    }

    public static int tinhDmgSkill(Player player, int baseDamage, String nameSkill, double heSoLevel, LivingEntity target) {
        // Kiểm tra xem playerData có null không
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        if (playerData == null) {
            Bukkit.getLogger().info("PlayerData is null. Cannot calculate skill damage.");
            return 0; // Trả về 0 nếu playerData là null
        }
        // Lấy cấp độ kỹ năng
        int skillLevel = playerData.getSkillLevel(SkillManager.extractName(nameSkill));
        if (skillLevel == 0) {
            Bukkit.getLogger().info("Skill level is 0. No skill level data found.");
            return 0; // Trả về 0 nếu không tìm thấy cấp độ kỹ năng
        }
        String playerClass = playerData.getCLASS();
        int power;
        if (playerClass.equalsIgnoreCase("MUCSU") ||
                playerClass.equalsIgnoreCase("PHAPSUNGUYENTO") ||
                playerClass.equalsIgnoreCase("THUATSI")) {
            power = playerData.getSTATS().getAP();
        } else {
            power = playerData.getSTATS().getSTR();
        }

        int dex = playerData.getSTATS().getDEX();
        int id = playerData.getSTATS().getID();
        // Tính toán sát thương cơ bản
        double damage = baseDamage + power + (skillLevel * heSoLevel);
        // Lấy elements từ playerData
        // Lấy điểm từ các nguyên tố
        int firePoints = playerData.getElementValue("FIRE");
        int wiltedPoints = playerData.getElementValue("WILTED");
        int poisonPoints = playerData.getElementValue("POISON");
        int icePoints = playerData.getElementValue("ICE");
        // Tính toán sát thương từ các nguyên tố
        if (firePoints > 0) {
            damage += firePoints * 2; // Mỗi điểm FIRE tăng thêm 2 sát thương
            player.sendMessage("diem FIRE la: " + firePoints);
            //applyBurnEffect(target, 1); // 1 giây đốt lửa
        }
        if (wiltedPoints > 0) {
            damage += wiltedPoints * 2; // Mỗi điểm WILTED tăng thêm 2 sát thương
            player.sendMessage("diem WILTED la: " + wiltedPoints);
            //applyWiltedEffect(target, 1); // Áp dụng hiệu ứng khô héo
        }
        if (poisonPoints > 0) {
            damage += poisonPoints * 2; // Mỗi điểm POISON tăng thêm 2 sát thương
            player.sendMessage("diem POISON la: " + poisonPoints);
            //applyPoisonEffect(target, 1); // Áp dụng hiệu ứng độc
        }
        if (icePoints > 0) {
            damage += icePoints * 2; // Mỗi điểm ICE tăng thêm 2 sát thương
            player.sendMessage("diem ICE la: " + icePoints);
            //applyIceEffect(target, 1); // Áp dụng hiệu ứng chậm
        }
        // Tính toán sát thương cuối cùng với chỉ số crit
        int finaldmg = PlayerUntil.crit(power, dex, id, (int) damage, target, "skill");
        // Trả về kết quả, ép kiểu về int
        return finaldmg;
    }
    private static void applyBurnEffect(LivingEntity target, int durationInSeconds) {
        // Tạo hiệu ứng đốt lửa
        target.setFireTicks(durationInSeconds * 20); // 20 ticks = 1 giây
    }
    private static void applyWiltedEffect(LivingEntity target, int durationInSeconds) {
        // Tạo hiệu ứng khô héo (ví dụ: giảm tốc độ di chuyển)
        target.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, durationInSeconds * 20, 0)); // 1 giây khô héo
    }
    private static void applyPoisonEffect(LivingEntity target, int durationInSeconds) {
        // Tạo hiệu ứng độc
        target.addPotionEffect(new PotionEffect(PotionEffectType.POISON, durationInSeconds * 20, 0)); // 1 giây độc
    }
    private static void applyIceEffect(LivingEntity target, int durationInSeconds) {
        // Tạo hiệu ứng chậm
        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, durationInSeconds * 20, 0)); // 1 giây chậm
    }

    public static Set<Material> passThroughBlocks = new HashSet<>(Arrays.asList(
            // Glass và các biến thể
            Material.GLASS, Material.GLASS_PANE, Material.WHITE_STAINED_GLASS, Material.WHITE_STAINED_GLASS_PANE,
            Material.BLACK_STAINED_GLASS, Material.BLACK_STAINED_GLASS_PANE, Material.BLUE_STAINED_GLASS,
            Material.BLUE_STAINED_GLASS_PANE, Material.BROWN_STAINED_GLASS, Material.BROWN_STAINED_GLASS_PANE,
            Material.CYAN_STAINED_GLASS, Material.CYAN_STAINED_GLASS_PANE, Material.GRAY_STAINED_GLASS,
            Material.GRAY_STAINED_GLASS_PANE, Material.GREEN_STAINED_GLASS, Material.GREEN_STAINED_GLASS_PANE,
            Material.LIGHT_BLUE_STAINED_GLASS, Material.LIGHT_BLUE_STAINED_GLASS_PANE,
            Material.LIGHT_GRAY_STAINED_GLASS, Material.LIGHT_GRAY_STAINED_GLASS_PANE,
            Material.LIME_STAINED_GLASS, Material.LIME_STAINED_GLASS_PANE, Material.MAGENTA_STAINED_GLASS,
            Material.MAGENTA_STAINED_GLASS_PANE, Material.ORANGE_STAINED_GLASS, Material.ORANGE_STAINED_GLASS_PANE,
            Material.PINK_STAINED_GLASS, Material.PINK_STAINED_GLASS_PANE, Material.PURPLE_STAINED_GLASS,
            Material.PURPLE_STAINED_GLASS_PANE, Material.RED_STAINED_GLASS, Material.RED_STAINED_GLASS_PANE,
            Material.YELLOW_STAINED_GLASS, Material.YELLOW_STAINED_GLASS_PANE,

            // Fences và các biến thể
            Material.OAK_FENCE, Material.SPRUCE_FENCE, Material.BIRCH_FENCE, Material.JUNGLE_FENCE,
            Material.ACACIA_FENCE, Material.DARK_OAK_FENCE, Material.NETHER_BRICK_FENCE, Material.WARPED_FENCE,
            Material.CRIMSON_FENCE,

            // Walls và các biến thể
            Material.COBBLESTONE_WALL, Material.MOSSY_COBBLESTONE_WALL, Material.BRICK_WALL, Material.PRISMARINE_WALL,
            Material.RED_SANDSTONE_WALL, Material.MOSSY_STONE_BRICK_WALL, Material.GRANITE_WALL, Material.STONE_BRICK_WALL,
            Material.NETHER_BRICK_WALL, Material.SANDSTONE_WALL, Material.RED_NETHER_BRICK_WALL, Material.END_STONE_BRICK_WALL,
            Material.DIORITE_WALL, Material.BLACKSTONE_WALL, Material.POLISHED_BLACKSTONE_WALL,
            Material.POLISHED_BLACKSTONE_BRICK_WALL,

            // Các block bán trong suốt khác
            Material.IRON_BARS, Material.CHAIN, Material.COBWEB
    ));

    public static String extractName(String displayName) {
        // Loại bỏ các ký tự màu trong displayName
        String plainName = displayName.replaceAll("&[0-9a-fk-or]", "");

        // Biểu thức regex để bắt phần tên giữa các dấu ngoặc vuông
        String regex = "\\[SKILL\\] (.*?) \\[Mana";

        // Tạo pattern và matcher
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(plainName);

        // Kiểm tra và trả về kết quả nếu có match
        if (matcher.find()) {
            return matcher.group(1); // Lấy phần tên
        }

        return plainName; // Trả về displayName đã được xử lý nếu không tìm thấy
    }


    public static boolean onPhanDmg(Player target) {
        return PlayerDataListener.phanDmg.contains(target.getUniqueId());
    }

    public static boolean isTargetInParty(Player shooter, LivingEntity target) {
        // Kiểm tra xem mục tiêu có trong party không
        List<Player> partyMembers = PartyManager.getPartyMembers(shooter);
        return partyMembers.contains(target);
    }

    public static void gaydmgSkill(Player player, LivingEntity target, int finaldmg) {

        if (target instanceof Player) {
            Player targetPlayer = (Player) target;

            if (onPhanDmg(targetPlayer)) {
                int reflectedDmg = calculateReflectedDamage(finaldmg);
                player.damage(reflectedDmg, player);
                PlayerDataManager.showHologram(player, "phandon", reflectedDmg);
                return;
            }
        }

        target.damage(finaldmg, player);
        PlayerDataManager.showHologram(target, "attack", finaldmg);
        ItemManager.setDurabilityItem(player, player.getInventory().getItemInMainHand());

        if (target instanceof Player) {
            ItemManager.reduceArmorDurability((Player) target);
        }
    }

    // Tính toán sát thương phản lại (có thể thay đổi công thức này tùy theo nhu cầu)
    public static int calculateReflectedDamage(int originalDamage) {
        // Giả sử phản damage chỉ phản lại 50% sát thương
        return (int) (originalDamage * 0.5);
    }

    // File: ItemDisplayUtil.java

    public static void itemdisplaySkillWithHold(LivingEntity entity, Location targetLocation, Material material, int startModelID, int endModelID, double scale, int trucX, int trucY, int trucZ, int duration) {
        ItemStack itemstack = new ItemStack(material);
        ItemMeta meta = itemstack.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(startModelID);
            itemstack.setItemMeta(meta);
        }

        Location location = (targetLocation != null) ? targetLocation.clone() : entity.getLocation().clone();
        location.setPitch(0);

        ItemDisplay itemDisplay = (ItemDisplay) location.getWorld().spawn(location, ItemDisplay.class);
        itemDisplay.setItemStack(itemstack);

        Quaternionf rotation = new Quaternionf().rotateX((float) Math.toRadians(trucX))
                .mul(new Quaternionf().rotateY((float) Math.toRadians(trucY)))
                .mul(new Quaternionf().rotateZ((float) Math.toRadians(trucZ)));

        Transformation transformation = new Transformation(
                new Vector3f(0, 0, 0),
                rotation,
                new Vector3f((float) scale, (float) scale, (float) scale),
                new Quaternionf()
        );
        itemDisplay.setTransformation(transformation);

        new BukkitRunnable() {
            int currentModelID = startModelID;
            int ticksAfterEnd = 0;
            final int holdRuns = duration * 10; // Mỗi lần run là 2 ticks = 0.1s

            @Override
            public void run() {
                if (currentModelID <= endModelID) {
                    ItemStack updatedStack = itemDisplay.getItemStack();
                    ItemMeta updatedMeta = updatedStack.getItemMeta();
                    if (updatedMeta != null) {
                        updatedMeta.setCustomModelData(currentModelID);
                        updatedStack.setItemMeta(updatedMeta);
                        itemDisplay.setItemStack(updatedStack);
                    }
                    currentModelID++;
                } else {
                    if (ticksAfterEnd++ >= holdRuns) {
                        itemDisplay.remove();
                        cancel();
                        return;
                    }
                }

                Location newLocation = (targetLocation != null) ? targetLocation.clone() : entity.getLocation().add(0, 1.0, 0);
                newLocation.setPitch(0);
                itemDisplay.teleport(newLocation);
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 2L);
    }

    public static void itemdisplaySkill(LivingEntity entity, Location targetLocation, Material material, int startModelID, int endModelID, double scale, int trucX, int trucY, int trucZ, int duration) {
        // Tạo ItemStack với Material và startModelID
        ItemStack itemstack = new ItemStack(material);
        ItemMeta meta = itemstack.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(startModelID);
            itemstack.setItemMeta(meta);
        }

        // Xác định vị trí hiển thị (mặc định là entity, nếu có target thì dùng target)
        Location location = (targetLocation != null) ? targetLocation.clone() : entity.getLocation();
        location.setPitch(0); // Đặt pitch về 0 (góc nhìn lên/xuống)

        // Tạo ItemDisplay
        ItemDisplay itemDisplay = (ItemDisplay) location.getWorld().spawn(location, ItemDisplay.class);
        itemDisplay.setItemStack(itemstack);

        // Lấy Transformation hiện tại của itemDisplay
        Transformation transformation = itemDisplay.getTransformation();

        // Tạo Quaternionf cho Rotation với các góc trucX, trucY, trucZ
        Quaternionf rotation = new Quaternionf().rotateX((float) Math.toRadians(trucX))
                .mul(new Quaternionf().rotateY((float) Math.toRadians(trucY)))
                .mul(new Quaternionf().rotateZ((float) Math.toRadians(trucZ)));

        // Tạo Transformation mới
        Transformation newTransformation = new Transformation(
                transformation.getTranslation(), // Giữ nguyên vị trí (Translation)
                rotation, // Cập nhật Rotation
                new Vector3f((float) scale, (float) scale, (float) scale), // Scale
                transformation.getRightRotation() // Giữ nguyên Right Rotation
        );
        itemDisplay.setTransformation(newTransformation);

        // Chạy Runnable để cập nhật model ID từ startModelID -> endModelID
        new BukkitRunnable() {
            int currentModelID = startModelID;
            int ticksElapsed = 0; // Đếm số ticks đã chạy

            @Override
            public void run() {
                // Dừng khi đạt đến model ID cuối
                if (currentModelID > endModelID) {
                    if (duration > 0) {
                        maintainItemDisplay(entity, itemDisplay, startModelID, endModelID, duration);
                    } else {
                        itemDisplay.remove();
                    }
                    cancel();
                    return;
                }

                ItemStack updatedItemStack = itemDisplay.getItemStack();
                ItemMeta updatedMeta = updatedItemStack.getItemMeta();
                if (updatedMeta != null) {
                    updatedMeta.setCustomModelData(currentModelID);
                    updatedItemStack.setItemMeta(updatedMeta);
                    itemDisplay.setItemStack(updatedItemStack);
                }
                currentModelID++;

                Location newLocation = (targetLocation != null) ? targetLocation.clone() : entity.getLocation().add(0, 1.0, 0);
                newLocation.setPitch(0);
                itemDisplay.teleport(newLocation);

                ticksElapsed++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 2L);
    }

    public static void maintainItemDisplay(LivingEntity entity, ItemDisplay itemDisplay, int startModelID, int endModelID, int duration) {
        new BukkitRunnable() {
            int ticksElapsed = 0;
            int currentModelID = startModelID;

            @Override
            public void run() {
                if (ticksElapsed * 2 >= duration * 20 || !entity.isValid() || !itemDisplay.isValid()) {
                    if (itemDisplay.isValid()) {
                        itemDisplay.remove();
                    }
                    cancel();
                    return;
                }

                // Cập nhật model ID luân phiên
                ItemStack updatedItemStack = itemDisplay.getItemStack();
                ItemMeta updatedMeta = updatedItemStack.getItemMeta();
                if (updatedMeta != null) {
                    updatedMeta.setCustomModelData(currentModelID);
                    updatedItemStack.setItemMeta(updatedMeta);
                    itemDisplay.setItemStack(updatedItemStack);
                }

                currentModelID++;
                if (currentModelID > endModelID) {
                    currentModelID = startModelID; // reset về model đầu
                }

                // Cập nhật vị trí itemDisplay bám theo entity
                Location targetLocation = entity.getLocation().add(0, 1.0, 0);
                Location currentLocation = itemDisplay.getLocation();
                Vector direction = targetLocation.toVector().subtract(currentLocation.toVector());
                Location smoothLocation = currentLocation.add(direction);

                itemDisplay.teleport(smoothLocation);

                ticksElapsed++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 2L); // 3 tick/lần để đồng bộ với itemdisplaySkill
    }

    public static void itemDisplaySkillLoop(LivingEntity entity, Location targetLocation, Material material, int startModelID, int endModelID, double scale, int trucX, int trucY, int trucZ, int duration) {
        ItemStack itemstack = new ItemStack(material);
        ItemMeta meta = itemstack.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(startModelID);
            itemstack.setItemMeta(meta);
        }

        Location location = (targetLocation != null) ? targetLocation.clone() : entity.getLocation();
        location.setPitch(0);

        ItemDisplay itemDisplay = (ItemDisplay) location.getWorld().spawn(location, ItemDisplay.class);
        itemDisplay.setItemStack(itemstack);

        Transformation transformation = itemDisplay.getTransformation();

        Quaternionf rotation = new Quaternionf().rotateX((float) Math.toRadians(trucX))
                .mul(new Quaternionf().rotateY((float) Math.toRadians(trucY)))
                .mul(new Quaternionf().rotateZ((float) Math.toRadians(trucZ)));

        Transformation newTransformation = new Transformation(
                transformation.getTranslation(),
                rotation,
                new Vector3f((float) scale, (float) scale, (float) scale),
                transformation.getRightRotation()
        );
        itemDisplay.setTransformation(newTransformation);

        new BukkitRunnable() {
            int currentModelID = startModelID;
            boolean forward = true;
            int ticksElapsed = 0;
            int maxTicks = duration * 20;

            @Override
            public void run() {
                if (ticksElapsed >= maxTicks) {
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                ItemStack updatedItemStack = itemDisplay.getItemStack();
                ItemMeta updatedMeta = updatedItemStack.getItemMeta();
                if (updatedMeta != null) {
                    updatedMeta.setCustomModelData(currentModelID);
                    updatedItemStack.setItemMeta(updatedMeta);
                    itemDisplay.setItemStack(updatedItemStack);
                }

                if (forward) {
                    if (currentModelID < endModelID) {
                        currentModelID++;
                    } else {
                        forward = false;
                    }
                } else {
                    if (currentModelID > startModelID) {
                        currentModelID--;
                    } else {
                        forward = true;
                    }
                }

                ticksElapsed += 2;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 2L);
    }

    private static Location getRandomLocation(LivingEntity entity, Random random, double radius) {
        Location entityLocation = entity.getLocation().add(0, 1.0, 0); // Vị trí entity (1 block trên đầu)
        double randomX = entityLocation.getX() + (random.nextDouble() * 2 - 1) * radius;
        double randomY = entityLocation.getY() + (random.nextDouble() * 0.5) - 0.25; // Điều chỉnh cao thấp
        double randomZ = entityLocation.getZ() + (random.nextDouble() * 2 - 1) * radius;

        return new Location(entityLocation.getWorld(), randomX, randomY, randomZ);
    }

    private static Location updateTargetLocationIfClose(LivingEntity entity, Location currentLocation, Location targetLocation, Random random, double radius) {
        // Nếu ItemDisplay đã gần đến vị trí mục tiêu, chọn vị trí mục tiêu mới dựa trên vị trí hiện tại của entity
        if (currentLocation.distance(targetLocation) < 0.2) {
            targetLocation = getRandomLocation(entity, random, radius);
        }
        return targetLocation;
    }

    public static void itemdisplaySkillbuff(Player player, Material material, int startModelID, int endModelID, int scale, int trucX, int trucY, int trucZ) {
        // Tạo ItemStack với Material và startModelID
        ItemStack itemstack = new ItemStack(material);
        ItemMeta meta = itemstack.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(startModelID);
            itemstack.setItemMeta(meta);
        }

        // Lấy vị trí của player
        Location location = player.getLocation();

        // Tạo ItemDisplay
        ItemDisplay itemDisplay = (ItemDisplay) location.getWorld().spawn(location, ItemDisplay.class);
        itemDisplay.setItemStack(itemstack);

        // Tạo đối tượng Transformation mới
        Transformation transformation = itemDisplay.getTransformation();

        // Điều chỉnh scale và xoay
        Transformation newTransformation = new Transformation(
                transformation.getTranslation(), // Giữ nguyên vị trí
                new Quaternionf().rotateX((float) Math.toRadians(trucX))
                        .mul(new Quaternionf().rotateY((float) Math.toRadians(trucY)))
                        .mul(new Quaternionf().rotateZ((float) Math.toRadians(trucZ))),
                new Vector3f(scale, scale, scale), // Cập nhật scale
                transformation.getRightRotation() // Giữ nguyên xoay phải
        );
        itemDisplay.setTransformation(newTransformation);

        // Chạy hiệu ứng thay đổi model id từ startModelID đến endModelID và nâng lên
        new BukkitRunnable() {
            int currentModelID = startModelID;
            double currentHeight = 0.0; // Khởi tạo độ cao ban đầu của ItemDisplay

            @Override
            public void run() {
                if (currentModelID > endModelID) {
                    // Xóa ItemDisplay khi đã đạt endModelID
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                // Cập nhật model id cho itemstack
                ItemStack updatedItemStack = itemDisplay.getItemStack();
                ItemMeta updatedMeta = updatedItemStack.getItemMeta();
                if (updatedMeta != null) {
                    updatedMeta.setCustomModelData(currentModelID);
                    updatedItemStack.setItemMeta(updatedMeta);
                    itemDisplay.setItemStack(updatedItemStack);
                }

                // Tăng model id lên
                currentModelID++;

                // Nâng ItemDisplay lên dần dần (1 block mỗi lần nâng)
                currentHeight += 0.5; // Nâng lên nhanh chóng, bạn có thể điều chỉnh giá trị này nếu muốn chậm hơn hoặc nhanh hơn.
                Location newLocation = location.clone().add(0, currentHeight, 0); // Tăng độ cao
                itemDisplay.teleport(newLocation); // Di chuyển ItemDisplay đến vị trí mới
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Chạy mỗi 1 tick (0.05 giây)
    }

    public static double getGroundY(Location location) {
        double y = location.getWorld().getHighestBlockYAt(location);
        return y;
    }

    public static String convertCast(String input) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);

            // Thay thế ký tự
            if (c == 'L') {
                result.append("᎘");
            } else if (c == 'R') {
                result.append("᎙");
            } else {
                result.append(c);
            }

            // Thêm khoảng trắng nếu không phải ký tự cuối
            if (i < input.length() - 1) {
                result.append(" ");
            }
        }

        return result.toString();
    }

    public static int getCooldownByLevel(Player player, Skill skill) {
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        if (playerData == null || playerData.getSTATS() == null) return skill.getCooldown();

        int level = playerData.getSkillLevel(skill.getName());
        double levelReduction = Math.min(level * 0.04, 0.5); // Max 50%
        double statReduction = Math.min(playerData.getSTATS().getCDR(), 0.4); // Max 40%

        double cooldown = skill.getCooldown() * (1.0 - levelReduction) * (1.0 - statReduction);

        return Math.max((int) Math.round(cooldown), 1); // Ít nhất là 1 giây
    }


    public static boolean hasPrerequisite(Player player, Skill skill) {
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        Map<String, Integer> requiredSkills = skill.getPrerequisites();

        if (requiredSkills == null || requiredSkills.isEmpty()) return true;

        for (Map.Entry<String, Integer> entry : requiredSkills.entrySet()) {
            String requiredSkill = entry.getKey();
            int requiredLevel = entry.getValue();

            Integer playerSkillLevel = playerData.getSkillLevel(requiredSkill);
            if (playerSkillLevel == null || playerSkillLevel < requiredLevel) {
                return false;
            }
        }
        return true;
    }

    public static ItemDisplay createItemDisplay(Location loc, Material material, int customModelData, float scale,
                                                boolean glow, Color glowColor,
                                                float rotateXDeg, float rotateYDeg, float rotateZDeg) {
        World world = loc.getWorld();
        if (world == null) return null;

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(customModelData);
            item.setItemMeta(meta);
        }

        ItemDisplay display = (ItemDisplay) world.spawn(loc, ItemDisplay.class);
        display.setItemStack(item);
        display.setBillboard(Display.Billboard.FIXED);
        display.setBrightness(new Display.Brightness(15, 15));

        if (glow) {
            display.setGlowing(true);
            display.setGlowColorOverride(glowColor);
        }

        Vector3f scaleVector = new Vector3f(scale, scale, scale);

        // 👉 Tạo quaternion xoay theo X, Y, Z (theo thứ tự ZYX)
        Quaternionf rotation = new Quaternionf()
                .rotateZ((float) Math.toRadians(rotateZDeg))
                .rotateY((float) Math.toRadians(rotateYDeg))
                .rotateX((float) Math.toRadians(rotateXDeg));

        Transformation transformation = new Transformation(
                new Vector3f(),      // translation
                rotation,            // left rotation
                scaleVector,
                new Quaternionf()    // right rotation (identity)
        );

        display.setTransformation(transformation);
        return display;
    }

    public static boolean learnSkillFromItem(Player player, ItemStack item) {
        if (!isSkillItem(item)) return false;

        Skill skill = getSkillFromItem(item);
        if (skill == null) return false;

        CharacterData data = PlayerDataManager.getCharacterData(player);
        if (data == null) return false;

        String skillName = skill.getName();
        if (data.hasSkill(skillName)) {
            player.sendMessage(ChatColor.YELLOW + "Bạn đã học kỹ năng này rồi.");
            return false;
        }

        data.setSkillLevel(skillName, 1); // Học kỹ năng ở cấp 1
        player.sendMessage(ChatColor.GREEN + "Đã học kỹ năng: " + skillName);
        return true;
    }

}
