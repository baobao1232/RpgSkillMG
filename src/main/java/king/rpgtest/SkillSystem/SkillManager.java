package king.rpgtest.SkillSystem;

import king.rpgtest.Class.XaThu.XaThuSkills;
import king.rpgtest.Class.KiSi.KiSiSkills;
import king.rpgtest.Class.KiemKhach.KiemKhachSkills;
import king.rpgtest.Class.MucSu.MucSuSkills;
import king.rpgtest.Class.Newbie.NewbieSkills;
import king.rpgtest.Class.PhapSuNguyenTo.PhapSuNguyenToSkills;
import king.rpgtest.Class.ThuatSi.ThuatSiSkills;
import king.rpgtest.Class.TrieuHoiSu.TrieuHoiSuSkills;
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

    private static void initializeSkills() {
        String kiemkhach = "KIEMKHACH";
        String phapsunguyento = "PHAPSUNGUYENTO";
        String thuatsi = "THUATSI";
        String xathu = "XATHU";
        String mucsu = "MUCSU";
        String trieuhoisu = "TRIEUHOISU";
        String kisi = "KISI";
        String newbie = "NEWBIE";

        Map<String, Integer> prerequisites = new HashMap<>();

        // Newbie
        skillsList.add(new NewbieSkills("Chấn Động", 1, 3, 5, 3, newbie, 1, 5, 123, "RRR", null));
        skillsList.add(new NewbieSkills("Thuật Hồi Máu", 3, 0, 10, 10, newbie, 1, 2, 123, "RLRL",
                new HashMap<String, Integer>() {{
                    put("Chấn Động", 5);  // Yêu cầu "Xiên Liên" cấp 5
                }}));
        skillsList.add(new NewbieSkills("Xung Kích", 5, 9, 7, 7, newbie, 1, 3, 123, "RLL",
                new HashMap<String, Integer>() {{
                    put("Thuật Hồi Máu", 2);  // Yêu cầu "Xiên Liên" cấp 5
                }}));
        // kiem khach
        //0 > 36
        skillsList.add(new KiemKhachSkills("Xiên Liên", 10, 5, 5, 3, kiemkhach, 1, 5, 123, "LLL", null));
        skillsList.add(new KiemKhachSkills("Tam Đoạn Trảm", 43, 5, 23, 15, kiemkhach, 1, 5, 123, "LRRL",
                new HashMap<String, Integer>() {{
                    put("Xiên Liên", 5);  // Yêu cầu "Kiếm Vũ Tinh Thông" cấp 5
                }}));

        skillsList.add(new KiemKhachSkills("Rút Đao Trảm", 35, 5, 13, 15, kiemkhach, 1, 5, 123, "RRLR",
                new HashMap<String, Integer>() {{
                    put("Lưu Tinh Thức", 5);  // Yêu cầu "Lưu Tinh Thức" cấp 5
                }}));


        skillsList.add(new KiemKhachSkills("Đâm Liên Chớp", 15, 3, 10, 7, kiemkhach, 1, 4, 123, "LRL",
                new HashMap<String, Integer>() {{
                    put("Tam Đoạn Trảm", 5);  // Yêu cầu "Xiên Liên" cấp 5
                }}));

        skillsList.add(new KiemKhachSkills("Hồi Phong Thức", 22, 5, 13, 12, kiemkhach, 1, 3, 123, "LLRR",
                new HashMap<String, Integer>() {{
                    put("Đâm Liên Chớp", 4);  // Yêu cầu "Đâm Liên Chớp" cấp 4
                }}));

        skillsList.add(new KiemKhachSkills("Kiếm Định Thiên Hạ", 25, 0, 60, 20, kiemkhach, 1, 5, 123, "LLLR",
                new HashMap<String, Integer>() {{
                    put("Tam Đoạn Trảm", 5);  // Yêu cầu "Hồi Phong Thức" cấp 3
                }}));

        skillsList.add(new KiemKhachSkills("Ngân Quang Lạc Nhẫn", 29, 7, 15, 17, kiemkhach, 1, 3, 123, "LRLR",
                new HashMap<String, Integer>() {{
                    put("Đâm Liên Chớp", 4);  // Yêu cầu "Kiếm Định Thiên Hạ" cấp 5
                }}));

        skillsList.add(new KiemKhachSkills("Lưu Tinh Thức", 33, 0, 15, 20, kiemkhach, 1, 5, 123, "LRRR",
                new HashMap<String, Integer>() {{
                    put("Hồi Phong Thức", 3);  // Yêu cầu "Ngân Quang Lạc Nhẫn" cấp 3
                }}));

        skillsList.add(new KiemKhachSkills("Kiếm Vũ Tinh Thông", 39, 0, 0, 0, kiemkhach, 1, 5, 123, "",
                new HashMap<String, Integer>() {{
                    put("Ngân Quang Lạc Nhẫn", 3);  // Yêu cầu "Rút Đao Trảm" cấp 5
                }}));

        skillsList.add(new KiemKhachSkills("Lưỡi Kiếm Bão Táp", 50, 7, 30, 25, kiemkhach, 1, 7, 123, "RLRRLR",
                new HashMap<String, Integer>() {{
                    put("Hồi Phong Thức", 3);  // Yêu cầu "Tam Đoạn Trảm" cấp 5
                }}));
        // phapsunguyento
        skillsList.add(new PhapSuNguyenToSkills("Hoả Diễm Bạo Đạn", 10, 5, 5, 4, phapsunguyento, 1, 10, 123, "RRR", null));

        skillsList.add(new PhapSuNguyenToSkills("Vòng Quang Điện", 15, 3, 15, 10, phapsunguyento, 1, 6, 123, "RLR",
                new HashMap<String, Integer>() {{
                    put("Hoả Diễm Bạo Đạn", 10);  // Yêu cầu "Hoả Diễm Bạo Đạn" cấp 10
                }}
        ));

        skillsList.add(new PhapSuNguyenToSkills("Ám Dạ Phi Ảnh", 20, 0, 17, 15, phapsunguyento, 1, 7, 123, "RLL",
                new HashMap<String, Integer>() {{
                    put("Vòng Quang Điện", 6);  // Yêu cầu "Vòng Quang Điện" cấp 6
                }}
        ));

        skillsList.add(new PhapSuNguyenToSkills("Chuyên Tâm Toàn Phần", 25, 0, 30, 25, phapsunguyento, 1, 9, 123, "RLRR",
                new HashMap<String, Integer>() {{
                    put("Ám Dạ Phi Ảnh", 7);  // Yêu cầu "Ám Dạ Phi Ảnh" cấp 7
                }}
        ));

        skillsList.add(new PhapSuNguyenToSkills("Dịch Chuyển", 32, 0, 25, 35, phapsunguyento, 1, 9, 123, "",
                new HashMap<String, Integer>() {{
                    put("Chuyên Tâm Toàn Phần", 9);  // Yêu cầu "Chuyên Tâm Toàn Phần" cấp 9
                }}
        ));

        skillsList.add(new PhapSuNguyenToSkills("Di Chuyển Ngâm Phép", 37, 0, 0, 0, phapsunguyento, 1, 1, 123, "",
                new HashMap<String, Integer>() {{
                    put("Dịch Chuyển", 9);  // Yêu cầu "Dịch Chuyển" cấp 9
                }}
        ));

        skillsList.add(new PhapSuNguyenToSkills("Tinh Hoa Pháp Thuật", 40, 0, 0, 0, phapsunguyento, 1, 10, 123, "",
                new HashMap<String, Integer>() {{
                    put("Di Chuyển Ngâm Phép", 1);  // Yêu cầu "Di Chuyển Ngâm Phép" cấp 1
                }}
        ));

        skillsList.add(new PhapSuNguyenToSkills("Địa Ngục Sấm Sét", 45, 7, 30, 20, phapsunguyento, 1, 7, 123, "LLRLR",
                new HashMap<String, Integer>() {{
                    put("Tinh Hoa Pháp Thuật", 10);  // Yêu cầu "Tinh Hoa Pháp Thuật" cấp 10
                }}
        ));

        skillsList.add(new PhapSuNguyenToSkills("Không Độ Tuyệt Đối", 49, 0, 40, 30, phapsunguyento, 1, 7, 123, "LRRRL",
                new HashMap<String, Integer>() {{
                    put("Địa Ngục Sấm Sét", 7);  // Yêu cầu "Địa Ngục Sấm Sét" cấp 7
                }}
        ));

        skillsList.add(new PhapSuNguyenToSkills("Liệt Diễm Xung Kích", 55, 10, 50, 50, phapsunguyento, 1, 6, 123, "RRLRL",
                new HashMap<String, Integer>() {{
                    put("Không Độ Tuyệt Đối", 7);
                }}
        ));

        //xathu
        skillsList.add(new XaThuSkills("Liệt Hoả Tiễn", 10, 5, 5, 3, xathu, 1, 7, 123, "LLL", null));
        skillsList.add(new XaThuSkills("Loạn Kích Tiễn", 15, 3, 7, 3, xathu, 1, 5, 123, "LRL", 
                new HashMap<String, Integer>() {{
                    put("Liệt Hoả Tiễn", 7);
                }}
        ));
        skillsList.add(new XaThuSkills("Cơn Thịnh Nộ", 18, 0, 10, 5, xathu, 1, 3, 123, "LLR",
                new HashMap<String, Integer>() {{
                    put("Loạn Kích Tiễn", 5);
                }}
        ));
        skillsList.add(new XaThuSkills("Liên Hoàn Tiễn", 25, 3, 13, 8, xathu, 1, 5, 123, "LRLL",
                new HashMap<String, Integer>() {{
                    put("Cơn Thịnh Nộ", 3);
                }}
        ));
        skillsList.add(new XaThuSkills("Khống Chế Hoả Lực", 30, 0, 20, 15, xathu, 1, 4, 123, "LRRLL",
                new HashMap<String, Integer>() {{
                    put("Liên Hoàn Tiễn", 5);
                }}
        ));
        skillsList.add(new XaThuSkills("Bộc Phá", 33, 5, 10, 5, xathu, 1, 3, 123, "LLRR",
                new HashMap<String, Integer>() {{
                    put("Khống Chế Hoả Lực", 4);
                }}
        ));
        skillsList.add(new XaThuSkills("Khí Thế Bùng Nổ", 35, 0, 0, 0, xathu, 1, 5, 123, "",
                new HashMap<String, Integer>() {{
                    put("Bộc Phá", 3);
                }}
        ));
        skillsList.add(new XaThuSkills("Xuyên Vân Tiễn", 38, 0, 15, 10, xathu, 1, 5, 123, "LRRR",
                new HashMap<String, Integer>() {{
                    put("Khí Thế Bùng Nổ", 5);
                }}
        ));
        skillsList.add(new XaThuSkills("Viêm Tiễn Truy Tung", 40, 5, 30, 12, xathu, 1, 5, 123, "LRRL",
                new HashMap<String, Integer>() {{
                    put("Xuyên Vân Tiễn", 5);
                }}
        ));
        skillsList.add(new XaThuSkills("Trọng Lực Tiễn", 43, 2, 35, 1, xathu, 1, 5, 123, "LLRL",
                new HashMap<String, Integer>() {{
                    put("Viêm Tiễn Truy Tung", 5);
                }}
        ));
        skillsList.add(new XaThuSkills("Thiên Hoả Loạn Tiễn", 45, 7, 45, 15, xathu, 1, 5, 123, "LLRRLR",
                new HashMap<String, Integer>() {{
                    put("Trọng Lực Tiễn", 5);
                }}
        ));

        //mucsu
        skillsList.add(new MucSuSkills("Sóng Ánh Sáng", 10, 5, 5, 4, mucsu, 1, 5, 123, "LRL", null));
        skillsList.add(new MucSuSkills("Hào Quang Hộ Mệnh", 13, 0, 15, 10, mucsu, 1, 3, 001001, "",
                new HashMap<String, Integer>() {{
                    put("Sóng Ánh Sáng", 5);
                }}
        ));
        skillsList.add(new MucSuSkills("Thánh Quang Trị Liệu", 17, 0, 19, 12, mucsu, 1, 6, 123, "RRL",
                new HashMap<String, Integer>() {{
                    put("Hào Quang Hộ Mệnh", 3);
                }}
        ));
        skillsList.add(new MucSuSkills("Thiên Phạt", 25, 7, 27, 20, mucsu, 1, 5, 123, "RLLR",
                new HashMap<String, Integer>() {{
                    put("Thánh Quang Trị Liệu", 6);
                }}
        ));
        skillsList.add(new MucSuSkills("Ánh Sáng Phước Lành", 29, 0, 25, 29, mucsu, 1, 7, 123, "RRLR",
                new HashMap<String, Integer>() {{
                    put("Thiên Phạt", 5);
                }}
        ));
        skillsList.add(new MucSuSkills("Lời Chúc Phúc Của Thần", 35, 0, 32, 30, mucsu, 1, 3, 123, "LLRL",
                new HashMap<String, Integer>() {{
                    put("Ánh Sáng Phước Lành", 7);
                }}
        ));
        skillsList.add(new MucSuSkills("Linh Hồn Bất Diệt", 39, 0, 64, 60, mucsu, 1, 2, 123, "LRLRR",
                new HashMap<String, Integer>() {{
                    put("Lời Chúc Phúc Của Thần", 3);
                }}
        ));
        skillsList.add(new MucSuSkills("Khúc Hát Ru Nữ Thần", 42, 0, 40, 39, mucsu, 1, 4, 123, "RLLRL",
                new HashMap<String, Integer>() {{
                    put("Lin Hồn Bất Diệt", 2);
                }}
        ));
        skillsList.add(new MucSuSkills("Ngọn Lửa Thần Thánh", 45, 0, 47, 50, mucsu, 1, 5, 123, "RRRLL",
                new HashMap<String, Integer>() {{
                    put("Khúc Hát Ru Nữ Thần", 4);
                }}
        ));
        skillsList.add(new MucSuSkills("Thánh Quang", 51, 13, 64, 70, mucsu, 1, 5, 123, "RLRRLL",
                new HashMap<String, Integer>() {{
                    put("Ngọc Lửa Thần Thánh", 5);
                }}
        ));

        //trieuhoisu
        skillsList.add(new TrieuHoiSuSkills("Triệu Hồi Sói", 1, 0, 1, 4, trieuhoisu, 1, 5, 123, "",null));

        //kisi
        skillsList.add(new KiSiSkills("Lạc Phượng Kích", 11, 4, 5, 4, kisi, 1, 5, 123, "LRL",null));
        skillsList.add(new KiSiSkills("Thuẫn Kích", 16, 3, 9, 8, kisi, 1, 5, 123, "RRL",
                new HashMap<String, Integer>() {{
                    put("Lạc Phượng Kích", 5);
                }}
        ));
        skillsList.add(new KiSiSkills("Gầm Rú", 25, 0, 23, 15, kisi, 1, 3, 123, "RRLR",
                new HashMap<String, Integer>() {{
                    put("Thuẫn Kích", 3);
                }}
        ));
        skillsList.add(new KiSiSkills("Khiêu Khích", 29, 0, 28, 20, kisi, 1, 3, 123, "",
                new HashMap<String, Integer>() {{
                    put("Gầm Rú", 3);
                }}
        ));
        skillsList.add(new KiSiSkills("Cố Thủ", 33, 0, 0, 0, kisi, 1, 5, 123, "",
                new HashMap<String, Integer>() {{
                    put("Khiêu Khích", 3);
                }}
        ));
        skillsList.add(new KiSiSkills("Tinh Thần Kị Sĩ", 35, 0, 35, 30, kisi, 1, 5, 123, "RLLR",
                new HashMap<String, Integer>() {{
                    put("Cố Thủ", 5);
                }}
        ));
        skillsList.add(new KiSiSkills("Anh Dũng Bật Nhảy", 39, 8, 40, 30, kisi, 1, 5, 123, "RRLLR",
                new HashMap<String, Integer>() {{
                    put("Tinh Thần Kị Sĩ", 5);
                }}
        ));
        skillsList.add(new KiSiSkills("Thuẫn Phản", 42, 0, 40, 35, kisi, 1, 3, 123, "RRLRL",
                new HashMap<String, Integer>() {{
                    put("Anh Dũng Bật Nhảy", 5);
                }}
        ));
        skillsList.add(new KiSiSkills("Phản Công Bão Táp", 45, 0, 45, 48, kisi, 1, 3, 123, "LLRLR",
                new HashMap<String, Integer>() {{
                    put("Thuẫn Phản", 3);
                }}
        ));
        skillsList.add(new KiSiSkills("Tĩnh Như Nước Đọng", 50, 0, 55, 60, kisi, 1, 3, 123, "LRRLL",
                new HashMap<String, Integer>() {{
                    put("Phản Công Bão Táp", 3);
                }}
        ));

        //thuatsi

        skillsList.add(new ThuatSiSkills("Bạo Liệt Hoả", 13, 4, 7, 5, thuatsi, 1, 8, 123,"LLL", null));
        skillsList.add(new ThuatSiSkills("Bóng Lửa", 18, 3, 15, 9, thuatsi, 1, 7, 123, "LLR",
                new HashMap<String, Integer>() {{
                    put("Bạo Liệt Hoả", 8);
                }}
        ));
        skillsList.add(new ThuatSiSkills("Tứ Tinh Quang Lao", 25, 0, 25, 30, thuatsi, 1, 5, 123,"LLRL",
                new HashMap<String, Integer>() {{
                    put("Bóng Lửa", 7);
                }}
        ));
        skillsList.add(new ThuatSiSkills("Huyết Phệ", 30, 4, 28, 30, thuatsi, 1, 5, 123,"",
                new HashMap<String, Integer>() {{
                    put("Tứ Tinh Quang Lao", 5);
                }}
        ));
        skillsList.add(new ThuatSiSkills("Mũi Tên Nguyền Rủa", 35, 5, 39, 39, thuatsi, 1, 5, 123,"",
                new HashMap<String, Integer>() {{
                    put("Huyết Phệ", 5);
                }}
        ));
        skillsList.add(new ThuatSiSkills("Tâm Thức Siêu Việt", 39, 0, 60, 50, thuatsi, 1, 5, 123, "LRLRL",
                new HashMap<String, Integer>() {{
                    put("Mũi Tên Nguyền Rủa", 5);
                }}
        ));
        skillsList.add(new ThuatSiSkills("Huyết Linh Thuật", 43, 47, 1, 1, thuatsi, 1, 5, 123,"LRL",
                new HashMap<String, Integer>() {{
                    put("Tâm Thức Siêu Việt", 5);
                }}
        ));
        skillsList.add(new ThuatSiSkills("Quỷ Ám", 47, 3, 47, 49, thuatsi, 1, 5, 123,"LLRLR",
                new HashMap<String, Integer>() {{
                    put("Huyết Linh Thuật", 5);
                }}
        ));
        skillsList.add(new ThuatSiSkills("U Hồn Đeo Bám", 49, 1, 1, 1, thuatsi, 1, 5, 123,"RRLLR",
                new HashMap<String, Integer>() {{
                    put("Quỷ Ám", 5);
                }}
        ));
        skillsList.add(new ThuatSiSkills("Cánh Cửa Tử Vong", 55, 14, 64, 80, thuatsi, 1, 5, 123,"LRRLRL",
                new HashMap<String, Integer>() {{
                    put("U Hồn Đeo Bám", 5);
                }}
        ));
    }

    public static List<Skill> getSkillsList() {
        return skillsList;
    }

    public long useSkill(Player player, int skillIndex, int hotbarSlot) {
        ItemStack item = player.getInventory().getItemInMainHand();

        if (!ItemManager.checkAndWarn(player, item)) return -1;

        if (skillIndex < 0 || skillIndex >= skillsList.size() || hotbarSlot < 0 || hotbarSlot >= 9) {
            return -1;
        }

        Skill skill = skillsList.get(skillIndex);

        // Kiểm tra trạng thái kỹ năng
        if (!skill.canActiveSkill(player)) {
            return -1;
        }

        // Kiểm tra nếu kỹ năng bị khóa
        if (isSkillLocked(player)) {
            player.sendMessage(Main.getPlugin().getMessage("message.items.admin.skill_locked",null));
            return -1;
        }

        // Lấy CharacterData của người chơi
        CharacterData characterData = PlayerDataManager.getCharacterData(player);
        if (characterData == null) {
            player.sendMessage("Dữ liệu nhân vật không tìm thấy!");
            return -1;
        }

        int manaCost = skill.getMana();
        int playerMana = characterData.getCURRENTMP();  // Sử dụng mana từ CharacterData

        // Kiểm tra nếu người chơi đủ mana
        if (playerMana < manaCost) {
            player.sendMessage(Main.getPlugin().getMessage("message.items.admin.skill_notenough_mana", null));
            return -1;
        }

        // Trừ mana của người chơi trong CharacterData
        characterData.setCURRENTMP(playerMana - manaCost);

        // Nếu kỹ năng không có cooldown, thực hiện kỹ năng và đặt cooldown
        if (!hasCooldown(player, skill.getName())) {
            skill.use(player);

            // Lấy cooldown giảm từ SkillManager
            int reducedCooldown = SkillManager.getCooldownByLevel(player, skill);

            // Đặt cooldown cho kỹ năng
            setCooldown(player, skill.getName(), reducedCooldown);

            // Cập nhật số lượng item stack trên hotbar với số cooldown
            updateItemStack(player, skill, reducedCooldown, hotbarSlot);

            // Tạo một BukkitRunnable để cập nhật lại lore sau mỗi khoảng thời gian nhất định
            BukkitRunnable updateLoreTask = new BukkitRunnable() {
                @Override
                public void run() {
                    long remainingCooldown = getRemainingCooldown(player, skill.getName());
                    if (remainingCooldown > 0) {
                        updateItemStack(player, skill, remainingCooldown, hotbarSlot);
                    } else {
                        cancel(); // Dừng cập nhật nếu cooldown đã kết thúc
                    }
                }
            };
            updateLoreTask.runTaskTimer(plugin, 20L, 20L); // Cập nhật sau mỗi giây
        } else {
            // Trả về thời gian cooldown còn lại nếu kỹ năng đang cooldown
            return getRemainingCooldown(player, skill.getName());
        }

        // Trả về thời gian cooldown đã giảm theo level của kỹ năng
        return SkillManager.getCooldownByLevel(player, skill);
    }

    private void updateItemStack(Player player, Skill skill, long cooldownSeconds, int hotbarSlot) {
        ItemStack[] contents = player.getInventory().getContents();
        ItemStack skillItem = contents[hotbarSlot];

        if (skillItem == null || !skillItem.hasItemMeta()) return;

        ItemMeta meta = skillItem.getItemMeta();
        if (meta == null) return;

        meta.setDisplayName(meta.getDisplayName()); // giữ nguyên
        skillItem.setItemMeta(meta);

        // ✅ Gán số lượng từ cooldown giây, nhưng trong giới hạn [1, 64]
        int amount = (int) Math.max(1, Math.min(64, cooldownSeconds));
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
        removeTroiChanDisplay(target);
        Location location = target.getLocation().add(0, 0, 0);
        ItemDisplay itemDisplay = (ItemDisplay) target.getWorld().spawn(location, ItemDisplay.class);
        ItemStack itemStack = new ItemStack(Material.PAPER); // Item hiển thị là băng
        ItemMeta meta = itemStack.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(19963);
            itemStack.setItemMeta(meta); // Gán lại item meta đã cập nhật
        }
        itemDisplay.setItemStack(itemStack);
        itemDisplay.setCustomName("Trói Chân!");
        itemDisplay.setCustomNameVisible(true);
        troichanDisplays.put(target, itemDisplay);
    }

    // Xóa hiển thị đóng băng trên đầu mục tiêu
    private static void removeTroiChanDisplay(LivingEntity target) {
        ItemDisplay itemDisplay = troichanDisplays.remove(target);
        if (itemDisplay != null) {
            itemDisplay.remove();
        }
    }

    public static void applyTroiChan(LivingEntity target, long durationMillis) {
        removeTroiChanDisplay(target);
        createTroiChanDisplay(target);
        Buff troiChan = new Buff("Trói Chân", "none", 0, (int) durationMillis, Buff.BuffType.DEBUFF);

        if (target.getType() == EntityType.PLAYER) {
            Player player = (Player) target;
            troiChan.apply(player);
        } else {
            target.setAI(false); // Tắt AI cho mob
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                if (target.getType() == EntityType.PLAYER) {
                    Player player = (Player) target;
                    troiChan.remove(player);
                } else {
                    target.setAI(true); // Bật lại AI cho mob
                }
                removeTroiChanDisplay(target); // Xóa hiển thị đóng băng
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
                        maintainItemDisplay(entity, itemDisplay, endModelID, duration);
                    } else {
                        itemDisplay.remove();
                    }
                    cancel();
                    return;
                }

                // Cập nhật model ID
                ItemStack updatedItemStack = itemDisplay.getItemStack();
                ItemMeta updatedMeta = updatedItemStack.getItemMeta();
                if (updatedMeta != null) {
                    updatedMeta.setCustomModelData(currentModelID);
                    updatedItemStack.setItemMeta(updatedMeta);
                    itemDisplay.setItemStack(updatedItemStack);
                }
                currentModelID++;

                // Di chuyển ItemDisplay (nếu cần)
                Location newLocation = (targetLocation != null) ? targetLocation.clone() : entity.getLocation().add(0, 1.0, 0);
                newLocation.setPitch(0);
                itemDisplay.teleport(newLocation);

                // 🎇 Tạo particles màu đỏ đi theo itemDisplay
                if (ticksElapsed % 2 == 0) { // Chỉ tạo particles mỗi 2 ticks để tối ưu hiệu suất
                    newLocation.getWorld().spawnParticle(Particle.REDSTONE, newLocation, 5, 0.1, 0.1, 0.1, new Particle.DustOptions(Color.RED, 1));
                }

                ticksElapsed++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 3L); // Cập nhật mỗi 3 ticks (~0.15 giây)
    }

    // Hàm duy trì endModelID theo player và thời gian duration
    public static void maintainItemDisplay(LivingEntity entity, ItemDisplay itemDisplay, int endModelID, int duration) {
        Location initialLocation = itemDisplay.getLocation(); // Lưu vị trí ban đầu

        new BukkitRunnable() {
            int ticksElapsed = 0;

            @Override
            public void run() {
                if (ticksElapsed >= duration * 20 || !entity.isValid() || !itemDisplay.isValid()) {
                    if (itemDisplay.isValid()) {
                        itemDisplay.remove();
                    }
                    cancel();
                    return;
                }

                // Cập nhật model ID cho ItemDisplay
                ItemStack updatedItemStack = itemDisplay.getItemStack();
                ItemMeta updatedMeta = updatedItemStack.getItemMeta();
                if (updatedMeta != null) {
                    updatedMeta.setCustomModelData(endModelID);
                    updatedItemStack.setItemMeta(updatedMeta);
                    itemDisplay.setItemStack(updatedItemStack);
                }

                // Lấy vị trí mới của entity (không thay đổi độ cao đột ngột)
                Location targetLocation = entity.getLocation().add(0, 1.0, 0); // Giữ nó trên đầu entity
                Location currentLocation = itemDisplay.getLocation();

                // Sử dụng vector nội suy để di chuyển mượt mà
                Vector direction = targetLocation.toVector().subtract(currentLocation.toVector()).multiply(1.0);
                Location smoothLocation = currentLocation.add(direction);

                // Cập nhật vị trí của ItemDisplay
                itemDisplay.teleport(smoothLocation);

                // Đếm tick
                ticksElapsed++;
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Cập nhật mỗi tick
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

    public static void castSpell(LivingEntity entity, Material material, int startModelID, int scale, int trucX, int trucY, int trucZ, int duration) {
        CharacterData playerData = PlayerDataManager.getCharacterData((Player) entity);
        if(playerData != null && playerData.getCLASS().equals("PHAPSUNGUYENTO")){
            if(!playerData.hasSkill("Di Chuyển Ngâm Phép")){
                PotionEffect slowness = new PotionEffect(PotionEffectType.SLOW, duration * 20, 5); // 1 = mức độ chậm
                entity.addPotionEffect(slowness);
            }
        }

        // Tạo ItemStack với Material và startModelID
        ItemStack itemstack = new ItemStack(material);
        ItemMeta meta = itemstack.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(startModelID);
            itemstack.setItemMeta(meta);
        }

        // Lấy vị trí của entity
        Location location = entity.getLocation().clone();
        location.setPitch(0); // Đặt pitch về 0 (góc nhìn lên/xuống)

        // Tạo ItemDisplay
        ItemDisplay itemDisplay = (ItemDisplay) location.getWorld().spawn(location, ItemDisplay.class);
        itemDisplay.setItemStack(itemstack);

        // Góc cố định ban đầu (baseRotation)
        Quaternionf baseRotation = new Quaternionf()
                .rotateX((float) Math.toRadians(trucX))
                .mul(new Quaternionf().rotateY((float) Math.toRadians(trucY)))
                .mul(new Quaternionf().rotateZ((float) Math.toRadians(trucZ)));

        // Áp dụng Transformation ban đầu
        Transformation initialTransformation = new Transformation(
                new Vector3f(), // Translation giữ nguyên
                baseRotation, // Base rotation (góc ban đầu)
                new Vector3f(scale, scale, scale), // Scale giữ nguyên
                new Quaternionf() // Right Rotation giữ nguyên
        );
        itemDisplay.setTransformation(initialTransformation);

        // Chuyển đổi duration từ giây sang ticks
        int durationTicks = duration * 20;
        AtomicInteger remainingTicks = new AtomicInteger(durationTicks);

        // Góc quay động
        AtomicInteger dynamicAngle = new AtomicInteger(0);

        // Chạy BukkitRunnable
        new BukkitRunnable() {
            @Override
            public void run() {
                if (PlayerDeathManager.isPlayerDead(entity.getUniqueId()) && entity.isValid()){
                    itemDisplay.remove();
                    cancel();
                    return;
                }

                // Kiểm tra thời gian còn lại
                int timeLeft = remainingTicks.decrementAndGet();
                if (timeLeft <= 0) {
                    itemDisplay.remove(); // Xóa ItemDisplay
                    cancel(); // Dừng Runnable
                    return;
                }

                // Cập nhật vị trí để di chuyển theo entity
                Location targetLocation = entity.getLocation().add(0, 1.0, 0);
                targetLocation.setPitch(0);
                itemDisplay.teleport(targetLocation);

                // Tính toán góc quay động
                int angleY = dynamicAngle.addAndGet(5); // Tăng 10 độ mỗi lần
                Quaternionf dynamicRotation = new Quaternionf().rotateY((float) Math.toRadians(angleY));
                Quaternionf combinedRotation = baseRotation.mul(dynamicRotation);

                // Cập nhật Transformation mới
                Transformation updatedTransformation = new Transformation(
                        new Vector3f(), // Translation giữ nguyên
                        combinedRotation, // Góc quay kết hợp
                        new Vector3f(scale, scale, scale), // Scale giữ nguyên
                        new Quaternionf() // Right Rotation giữ nguyên
                );
                itemDisplay.setTransformation(updatedTransformation);

                // Ghi log để kiểm tra
//                Bukkit.getLogger().info("ItemDisplay và particle còn lại: " + (timeLeft / 20.0) + " giây");
            }
        }.runTaskTimer(Main.getPlugin(), 0L, 1L); // Cập nhật mỗi tick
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
        if (playerData == null) return skill.getCooldown();

        int baseCooldown = skill.getCooldown();
        int level = playerData.getSkillLevel(skill.getName());

        // ✅ Giảm 2% mỗi cấp, tối đa 80%
        double levelReduction = Math.min(level * 0.04, 0.5);
        double cooldownAfterLevel = baseCooldown * (1.0 - levelReduction);

        // ✅ Áp dụng CDR từ stats (tối đa 40%)
        double cdr = 0.0;
        if (playerData.getSTATS() != null) {
            cdr = Math.min(playerData.getSTATS().getCDR(), 0.4);
        }

        double finalCooldown = cooldownAfterLevel * (1.0 - cdr);
        Bukkit.getLogger().info("Cooldown after level reduction: " + cooldownAfterLevel);
        Bukkit.getLogger().info("Cooldown after applying CDR: " + finalCooldown);

        return Math.max((int) Math.round(finalCooldown), 1);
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


}
