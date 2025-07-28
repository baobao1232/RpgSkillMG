package king.rpgtest.SkillSystem;

import king.rpgtest.Class.NhacCong.NhacCongListener;
import king.rpgtest.Class.XaThu.XaThuListener;
import king.rpgtest.Class.KiSi.KiSiListener;
import king.rpgtest.Class.KiemKhach.KiemKhachListener;
import king.rpgtest.Class.MucSu.MucSuListener;
import king.rpgtest.Class.Newbie.NewbieListener;
import king.rpgtest.Class.PhapSuNguyenTo.PhapSuNguyenToListener;
import king.rpgtest.Class.ThuatSi.ThuatSiListener;
import king.rpgtest.PlayerData.CharacterData;
import king.rpgtest.PlayerData.PlayerDataManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class SkillLore {
    private static final Map<String, String[]> skillInfoMap = new HashMap<>();

    static {
        //Newbie
        skillInfoMap.put("Chấn Động", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Xung Kích", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Thuật Hồi Máu", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        // XATHU
        skillInfoMap.put("Phẫn Hoả Tiễn", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Loạn Kích Tiễn", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Cơn Thịnh Nộ", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Liên Hoàn Tiễn", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Bộc Phá", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Thiên Hoả Loạn Tiễn", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Viêm Tiễn Truy Tung", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Xuyên Vân Tiễn", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Trọng Lực Tiẽn", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Khống Chế Hoả Lực", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Khí Thế Bùng Nổ", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        //KIEMKHACH
        skillInfoMap.put("Xiên Liên", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Đâm Liên Chớp", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Ngân Quang Lạc Nhẫn", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Rút Đao Trảm", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("KIếm Vũ Tinh Thông", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Tam Đoạn Trảm", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Kiếm Định Thiên Hạ", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Lưỡi Kiếm Bão Táp", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Hồi Phong Thức", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Lưu Tinh Thức", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        //PHAPSUNGUYENTO
        skillInfoMap.put("Vòng Quang Điện", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Hoả Diễm Bạo Đạn", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Ám Dạ Phi Ảnh", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Chuyên Tâm Toàn Phần", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Dịch Chuyển", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Địa Ngục Sấm Sét", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Không Độ Tuyệt Đối", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Liệt Diễm Xung Kích", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        //MUCSU
        skillInfoMap.put("Hào Quang Hộ Mệnh", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Thánh Quang Trị Liệu", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Ánh Sáng Phước Lành", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Thiên Phạt", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Lời Chúc Phúc Của Thần", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Sóng Ánh Sáng", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Ngọn Lửa Thần Thánh", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Linh Hồn Bất Diệt", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Khúc Hát Ru Nữ Thần", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Thánh Quang", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});

        //TRIEUHOISU
        skillInfoMap.put("Triệu Hồi Sói", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});

        //KISI
        skillInfoMap.put("Lạc Phượng Kích", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Thuẫn Kích", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Gầm Rú", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Khiêu Khích", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Anh Dũng Bật Nhảy", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Thuẫn Phản", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Cố Thủ", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Phản Công Bão Táp", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Tinh Thần Kị Sĩ", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Tĩnh Như Nước Đọng", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});

        //THUATSI

        skillInfoMap.put("Bóng Lửa", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Làn Sóng Hắc Ám", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Tứ Tinh Lao Quang", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Mũi Tên Nguyền Rủa", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Tâm Thức Siêu Việt", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Huyết Phệ", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Quỷ Ám", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Huyết Linh Thuật", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("U Hồn Đeo Bám", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
        skillInfoMap.put("Cánh Cửa Tử Vong", new String[]{"Damage", "Cooldown", "Mana", "Level", "Maxlevel", "ModelId", "Cast"});
    }

    public static ItemStack addLore(ItemStack item, String skillName, int damage, int cooldown, int mana,
                                    int levelRequired, int level, int maxlevel, int modelId, String cast,
                                    Player player, String guiType, String prerequisites){

        if (item == null || !item.hasItemMeta()) {
            return item;
        }

        if (skillName == null || guiType == null || player == null) {
            throw new IllegalArgumentException("skillName, guiType, hoặc player không được là null.");
        }

        // Lấy dữ liệu của người chơi, kiểm tra null
        CharacterData playerData = PlayerDataManager.getCharacterData(player);
        if (playerData == null) {
            throw new IllegalStateException("Dữ liệu của người chơi không tồn tại.");
        }

        ItemMeta meta = item.getItemMeta();

        if (item != null && item.hasItemMeta()) {

            String skillDisplayName;
            String playerClass = playerData.getCLASS();
            int totalCD = (int) ((cooldown * (1.0 - Math.min(level * 0.04, 0.5))) * (1.0 - Math.min(playerData.getSTATS() != null ? playerData.getSTATS().getCDR() : 0.0, 0.4)));

            if(guiType.equalsIgnoreCase("skilltree")){
                skillDisplayName = KiSiListener.kiSi_color_chat+skillName;
            }else{
                if (playerClass.equals("XATHU")) {
                    skillDisplayName = "&8[&c&lSKILL&8] " + XaThuListener.xathu_Color_chat+skillName + " &8[&bMana &f" + mana + " &8&o/ &fLevel &a" + level + "&8/&a" + maxlevel + "&8 &8/ &eCD &c" + totalCD + "s&8]";
                } else if (playerClass.equals("KISI")) {
                    skillDisplayName = "&8[&c&lSKILL&8] " + KiSiListener.kiSi_color_chat+skillName + " &8[&bMana &f" + mana + " &8&o/ &fLevel &a" + level + "&8/&a" + maxlevel + "&8 &8/ &eCD &c" + totalCD + "s&8]";
                } else if (playerClass.equals("PHAPSUNGUYENTO")) {
                    skillDisplayName = "&8[&c&lSKILL&8] " + PhapSuNguyenToListener.phapsu_color_chat + skillName + " &8[&bMana &f" + mana + " &8&o/ &fLevel &a" + level + "&8/&a" + maxlevel + "&8 &8/ &eCD &c" + totalCD + "s&8]";
                } else if (playerClass.equals("KIEMKHACH")){
                    skillDisplayName = "&8[&c&lSKILL&8] " + KiemKhachListener.kiemkhach_Color_chat + skillName + " &8[&bMana &f" + mana + " &8&o/ &fLevel &a" + level + "&8/&a" + maxlevel + "&8 &8/ &eCD &c" + totalCD + "s&8]";
                } else if (playerClass.equals("MUCSU")){
                    skillDisplayName = "&8[&c&lSKILL&8] " + MucSuListener.mucSu_Color_chat + skillName + " &8[&bMana &f" + mana + " &8&o/ &fLevel &a" + level + "&8/&a" + maxlevel + "&8 &8/ &eCD &c" + totalCD + "s&8]";
                } else if (playerClass.equals("THUATSI")) {
                    skillDisplayName = "&8[&c&lSKILL&8] " + ThuatSiListener.thuatsi_color_chat + skillName + " &8[&bMana &f" + mana + " &8&o/ &fLevel &a" + level + "&8/&a" + maxlevel + "&8 &8/ &eCD &c" + totalCD + "s&8]";
                } else if (playerClass.equals("NHACCONG")){
                    skillDisplayName = "&8[&c&lSKILL&8] " + NhacCongListener.nhaccong_color_chat + skillName + " &8[&bMana &f" + mana + " &8&o/ &fLevel &a" + level + "&8/&a" + maxlevel + "&8 &8/ &eCD &c" + totalCD + "s&8]";
                } else {
                    skillDisplayName = "&8[&c&lSKILL&8] " + NewbieListener.newbie_color_chat + skillName + " &8[&bMana &f" + mana + " &8&o/ &fLevel &a" + level + "&8/&a" + maxlevel + "&8 &8/ &eCD &c" + totalCD + "s&8]";
                }
            }

            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&',skillDisplayName));

            if (modelId > 0) {
                meta.setCustomModelData(modelId);
            }

            List<String> lore = new ArrayList<>();
            String skillNoColor = ChatColor.stripColor(SkillManager.extractName(skillDisplayName));
            int str = playerData.getSTATS().getSTR();
            int ap = playerData.getSTATS().getAP();
            // Thêm mô tả kỹ năng với mã màu tùy theo loại GUI
            switch (guiType) {

                case "skill":
                    switch (skillNoColor) {
                        //newbie
                        case "Chấn Động":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Dùng sức tạo 1 cú nổ lớn ở trước mặt");
                            lore.add("&7 Hất tung kẻ địch ở trước mặt ra xa");
                            lore.add(" &8[&c" + damage + " &f+ &c" + str + "&f + (&c" + level + " &f* &c1.5&f)&8] &7sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Xung Kích":
                            int range = SkillManager.getLevelSkill(player, skillName) + 4;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Lướt thẳng về mục tiêu trước mặt &7(&e" + range + "&7)");
                            lore.add("&7 Chém mục tiêu gây sát thương");
                            lore.add(" &8[&c" + damage + " &f+ &c" + str + "&f + (&c" + level + " &f* &c1.3&f)&8] &7sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Thuật Hồi Máu":
                            int basehealNB = SkillManager.healAmout(player, 3, 0.5, skillName);
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Một kỹ thuật nhỏ dùng để hồi máu &7(&e" + basehealNB +"&7) cho bản thân");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;

                        //xathu
                        case "Phẫn Hoả Tiễn":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add(" &7Bắn ra một viên đạn về phía mục tiêu.");
                            lore.add(" &7Khi trúng đích, viên đạn sẽ phát nổ");
                            lore.add(" &7và &chất tung &eMục Tiêu &7lên không.");
                            lore.add(" &8[&c" + damage + " &f+ &c" + str + "&f + (&c" + level + " &f* &c1.6&f)&8] &7sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;

                        case "Loạn Kích Tiễn":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Bắn ra một viên đạn không thể");
                            lore.add("&7 ngăn chặn về phía &emục tiêu&f.");
                            lore.add("&7 Khi trúng đích, viên đạn có thể gây");
                            lore.add("&7 ngẫu nhiên một trong các hiệu ứng:");
                            lore.add("&7 &cThiêu Đốt&7, &8Mù&7, hoặc &eHất Tung&7.");
                            lore.add(" &8[&c" + damage + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.2&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Cơn Thịnh Nộ":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Tạo một vụ nổ xung quanh bản thân.");
                            lore.add("&7 &eHất tung&7 tất cả &emục tiêu&7 văng ra xa.");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Liên Hoàn Tiễn":
                            int cosoDan = level * 3;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Bắn liên tục &c" + cosoDan + "&7 viên đạn siêu tốc về trước");
                            lore.add("&7 Gây sát thương lên các &emục tiêu&7 bị dính đạn");
                            lore.add(" &8[&c" + damage + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.4&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Bộc Phá":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Bắn ra một &cmũi tên bộc phá&7 cực mạnh.");
                            lore.add("&7 Khi trúng mục tiêu, nó &ebộc phát dữ dội&7.");
                            lore.add("&7 Vụ nổ &ctung sát thương &7và &ehất tung &7mọi kẻ địch xung quanh.");
                            lore.add("&8 [&c" + damage + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.7&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Khí Thế Bùng Nổ":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Gia tăng tốc độ di chuyển,");
                            lore.add("&7 Giúp bạn linh hoạt và né tránh dễ dàng hơn.");
                            lore.add("&7 Sức mạnh bùng nổ theo từng cấp độ.");
                            lore.add("&7 Tăng &bSPD&7: &f2&7/&a2&7/&e3&7/&64&7/&c7");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Thiên Hoả Loạn Tiễn":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Ném &chộp quẹt&f xuống đất,");
                            lore.add("&7 tạo ra cơn mưa đạn kinh hoàng.");
                            lore.add("&7 Từng viên đạn rơi xuống,");
                            lore.add("&7 gây sát thương mạnh mẽ cho &ekẻ thù");
                            lore.add("&7 trong bán kính xung quanh.");
                            lore.add("&8 [&c" + damage + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c2.0&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Xuyên Vân Tiễn":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Bắn một mũi tên huyền băng về phía trước");
                            lore.add("&7 Khi đụng &emục tiêu&7 hoặc xuống đất");
                            lore.add("&7 &bĐóng băng &7mặt đất xung quanh &emục tiêu");
                            lore.add("&7 Có tỉ lệ &c10%&7 mục tiêu (player) bị &bĐóng băng");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Trọng Lực Tiẽn":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Mũi tên này mang trong mình sức mạnh");
                            lore.add("&7 trọng lực, khiến &ekẻ thù&7 không thể thoát.");
                            lore.add("&7 Khi phát nổ, nó sẽ tạo ra");
                            lore.add("&7 hiệu ứng làm &6chậm&f, khiến địch");
                            lore.add("&7 phải chật vật di chuyển.");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Khống Chế Hoả Lực":
                            int time = 3 * level;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Tăng cường tỉ lệ &6Crit&7 cho bản thân và đồng đội.");
                            lore.add("&7 Buff được duy trì trong &a" + time + "&7 giây.");
                            lore.add("&7 Tăng &6CRIT&7: &f5%&7/&a10%&7/&e15%&7/&620%&7/&c40%");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Viêm Tiễn Truy Tung":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Quét toàn bộ mục tiêu xung quanh.");
                            lore.add("&7 Mỗi kẻ địch sẽ bị &cđánh dấu&7.");
                            lore.add("&7 Sau đó, &cviêm tiễn&7 tự động lao tới mục tiêu,");
                            lore.add("&7 gây &c sát thương &7và thiêu đốt khi trúng.");
                            lore.add("&8 [&c" + damage + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.8&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Xiên Liên":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Dùng mũi kiếm quét 1 đường từ dưới lên");
                            lore.add("&7 &eHất tung &7kẻ địch đang nhìn lên không trung");
                            lore.add("&8 [&c" + damage + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.3&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Đâm Liên Chớp":
                            int solan = level * 2;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Đâm liên tục về phía trước &8(&c"+ solan +"&8)");
                            lore.add("&7 Gây tổn thương cho &emục tiêu&7 trước mặt");
                            lore.add("&8 [&c" + damage + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.5&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Hồi Phong Thức":
                            int radius_hoiphong = level * 3;
                            int timestun = (level == 1) ? 2 : (level == 2) ? 3 : (level == 3) ? 5 : 0;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Lướt thẳng về &emục tiêu&7 ở phía trước mặt &8(&c" + radius_hoiphong + "&8)");
                            lore.add("&7 Chém 1 nhát thật mạnh vào mục tiêu, gây &cchoáng &a " + timestun + "&7 giây");
                            lore.add("&8 [&c" + damage + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.7&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Ngân Quang Lạc Nhẫn":
                            int radius_nganquang = level * 2;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Tung mình lên không trung, vung kiếm tạo vòng");
                            lore.add("&7 sáng chói lóa, quét sạch &ekẻ địch&7 xung quanh &8(&c" + radius_nganquang + "&8)");
                            lore.add("&8 [&c" + damage + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.5&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Lưu Tinh Thức":
                            int time_ltt = 3 * level;
                            lore.add("");
                            lore.add("&7 Tạo một &elá chắn&7 mạnh mẽ cho bản thân và &ađồng đội");
                            lore.add("&7 Tăng &f5&7/&a10&7/&e15&7/&625&7/&c35&7 máu và phòng thủ");
                            lore.add("&7 Duy trì trong &a" + time_ltt + "&7 giây");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Rút Đao Trảm":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 &eHất tung&7 mục tiêu lên không trung,");
                            lore.add("&7 lao theo với một nhát chém uy lực,");
                            lore.add("&7 khiến &ekẻ địch&7 văng mạnh xuống mặt đất.");
                            lore.add("&8 [&c" + damage + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.6&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Kiếm Vũ Tinh Thông":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Bên trong bạn là một ngọn lửa không bao giờ tắt,");
                            lore.add("&7 khuếch đại sức mạnh vượt khỏi giới hạn phàm nhân.");
                            lore.add("&7 Vĩnh viễn tăng &cSTR&7: &f3&7/&a5&7/&e7&7/&69&7/&c15");
                            lore.add("&7trở thành biểu tượng của quyền uy tuyệt đối.");
                            lore.add("");
                            break;
                        case "Tam Đoạn Trảm":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Chém liên tục 3 lần về phía trước,");
                            lore.add("&7 mỗi nhát chém gây sát thương cho &emục tiêu&7.");
                            lore.add("&7 Mỗi đòn khiến mục tiêu bị đẩy lùi.");
                            lore.add("&8 [&c" + damage + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.5&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Kiếm Định Thiên Hạ":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Khi kích hoạt, kỹ năng này sẽ tăng cường");
                            lore.add("&7 &cSức Mạnh&7 lên &f10%&7/&a15%&7/&e25%&7/&635%&7/&c45%");
                            lore.add("&7 Giúp bạn mạnh mẽ hơn trong trận chiến!");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Lưỡi Kiếm Bão Táp":
                            lore.add("");
                            lore.add("&7 Tạo ra lốc xoáy kiếm khí");
                            lore.add("&7 gây sát thương lớn và &ehất tung&7 kẻ địch");
                            lore.add("&8 [&c" + damage + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.6&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        //MUc su
                        case "Sóng Ánh Sáng":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Phát ra một đợt sóng ánh sáng mạnh mẽ");
                            lore.add("&7 Bắn thẳng về phía trước, gây sát thương");
                            lore.add("&7 Và đẩy lùi &ekẻ địch&7 ra xa bản thân.");
                            lore.add("&8 [&c" + damage + " &f+ &c" + ap + " &f+ (&c" + level + " &f* &c1.5&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");

                            break;
                        case "Hào Quang Hộ Mệnh":
                            int baseheal = SkillManager.healAmout(player, 5, 0.5, skillName);
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Tạo ra một hào quang mình");
                            lore.add("&7 Hồi phục một ít máu &7(&e" + baseheal +"&7) cho bản thân.");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Thánh Quang Trị Liệu":
                            int basehealHaoQuang = SkillManager.healAmout(player, 5, 0.5, skillName);
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Sau khi ngâm xướng, một dòng năng lượng hồi phục");
                            lore.add("&7 Thiêng liêng được giải phóng, hồi phục máu &7(&e" + basehealHaoQuang + "&7)");
                            lore.add("&7 Cho tất cả &ađồng đội&7 xung quanh &7(&c20&7).");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Thiên Phạt":
                            int radiusTP = (int) (level * 1.5);
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Thánh giá linh thiêng lơ lửng, tỏa sáng rực rỡ.");
                            lore.add("&7 Tạo vòng sáng, gây sát thương liên tục cho kẻ thù trong phạm vi &7(&c" + radiusTP +"&7).");
                            lore.add("&7 Mục tiêu trong vòng sáng sẽ bị ảnh hưởng.");
                            lore.add("&8 [&c" + damage + " &f+ &c" + ap + " &f+ (&c" + level + " &f* &c1.5&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Ánh Sáng Phước Lành":
                            int healanhsangphuoclanh = SkillManager.healAmout(player, 3, 0.5, skillName);
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add ("");
                            lore.add("&7 Sau một bài ngâm xướng, người sử dụng tạo ra một vòng sáng");
                            lore.add("&7 thần thánh. Tất cả thành viên đứng trong vòng");
                            lore.add("&7 sẽ được hồi phục &7(&e" + healanhsangphuoclanh  + "&7) máu theo thời gian trong &e" + 20 * level + "&7 giây.");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Lời Chúc Phúc Của Thần":
                            lore.add("");
                            lore.add("&7 Dâng lên một lời cầu nguyện, chúc phúc cho toàn bộ đồng đội");
                            lore.add("&7 Hồi phục &f5&7%/&615&7%/&c29&7% &bmana&7 cho tất cả &ethành viên");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Linh Hồn Bất Diệt":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Sử dụng sức mạnh của những vị thần.");
                            lore.add("&7 Triệu hồi sức mạnh huyền bí để &6hồi sinh&7 đồng đội");
                            lore.add("&7 Trở lại với cuộc chiến");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Khúc Hát Ru Nữ Thần":
                            double radiusKhucRu = (level == 1) ? 4.0 : (level == 2) ? 4.5 : (level == 3) ? 5.0 : (level == 4) ? 6.0 : 4.0;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Phát ra một vòng ánh sáng bao trùm khu vực &7(&c" +(int) radiusKhucRu + "&7)");
                            lore.add("&7 Mục tiêu trong tầm ảnh hưởng sẽ rơi vào trạng thái &cngủ say");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Ngọn Lửa Thần Thánh":
                            int timeLock = (level == 1) ? 1 : (level == 2) ? 2 : (level == 3) ? 3 : (level == 4) ? 4 : (level == 5) ? 5 : 1;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Triệu hồi ngọn lửa thiên tạ vị trí chỉ định.");
                            lore.add("&e Kẻ thù&7 đứng trong vùng lửa đó sẽ bị khoá kỹ năng &7(&c" + timeLock + "&7).");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Thánh Quang":
                            double radiusthanHQuang = 2.0 * level;
                            int healAmount = SkillManager.healAmout(player, 8, 0.8, skillName);
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Bay lên cao, tạo một vòng tròn ánh sáng &7(&c" +radiusthanHQuang+ "&7)");
                            lore.add("&7 Gây sát thương cho kẻ thù và tạo thêm một");
                            lore.add("&7 vòng tròn phục hồi &7(&c"+healAmount+"&7) máu cho các &eđồng đội");
                            lore.add("&8 [&c" + damage + " &f+ &c" + ap + " &f+ (&c" + level + " &f* &c1.7&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                            //Kisi
                        case "Lạc Phượng Kích":
                            lore.add("");
                            lore.add("&7 Đập mạnh kiếm xuống đất tạo một trận động đốt");
                            lore.add("&7 &eHất tung&7 kẻ địch xung quanh lên");
                            lore.add("&8 [&c" + damage + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.7&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Thuẫn Kích":
                            int radius = level * 2;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Ném một lá chắn về phía mục tiêu (&c" + radius + "&7).");
                            lore.add("&7 Trúng mục tiêu sẽ gây &echoáng &7và sát thương.");
                            lore.add("&7 Trúng vật cản sẽ phát nổ và &ehất tung &7xung quanh.");
                            lore.add("&8 [&c" + damage + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.3&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Gầm Rú":
                            int radiusGR = (level == 1) ? 2 : (level == 2) ? 5 : (level == 3) ? 7 : 1;
                            int cuongcheTimeGR = (level == 1) ? 2 : (level == 2) ? 4 : (level == 3) ? 5 : 1;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Gầm lên một tiếng, hút tất cả kẻ thù xung quanh &7(&c" + radiusGR + "&7)!");
                            lore.add("&7 Cuỡng chế &emục tiêu&7 đi theo bản thân &c" + cuongcheTimeGR + "&7 giây");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Khiêu Khích":
                            int cuongcheTimeKK = (level == 1) ? 2 : (level == 2) ? 4 : (level == 3) ? 5 : 1;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Gầm lên &ekhiêu khích&7 đối phương trước mặt");
                            lore.add("&7 Kéo về phía bản thân và cưỡng chế trong &c" + cuongcheTimeKK + "&7 giây");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Cố Thủ":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 gia tăng chỉ số phòng thủ &7(&3DEF&7) vững chắc");
                            lore.add("&7 Tăng thêo cấp độ &f3&7/&a5&7/&e7&7/&69&7/&c15&7, mang lại sự bền bỉ ");
                            lore.add("&7 như một cổ thụ vững chãi.");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Tinh Thần Kị Sĩ":
                            int timebuffTTKS = 15 * level;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Tăng cường sức mạnh thể chất, gia tăng &cHP&7 và &3DEF&7.");
                            lore.add("&7 Tăng theo cấp độ: &f10%&7/&a20%&7/&e30%&7/&69%&7/&c50%&7 &7(&a"+ timebuffTTKS + "&7).");
                            lore.add("&7 Giúp trở nên mạnh mẽ hơn trong trận chiến.");
                            lore.add("");
                            break;
                        case "Anh Dũng Bật Nhảy":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Nhảy vọt về phía trước với lòng dũng cảm bất tận.");
                            lore.add("&7 Tiếp đất gây sát thương lớn cho &ekẻ địch&7 gần đó.");
                            lore.add("&7 Kẻ địch xa hơn bị &ehất văng&7 khỏi tâm chấn.");
                            lore.add("&8 [&c" + damage + " &f+ &c" + str + " &f+ (&c" + level + " &f* &c1.5&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Thuẫn Phản":
                            int timePhan = (level == 1) ? 3 : (level == 2) ? 5 : (level == 3) ? 9 : 3;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Kỹ năng phòng thủ, hấp thụ và &ephản lại&7 sát thương nhận phải.");
                            lore.add("&7 Hiệu quả tăng theo cấp độ, bảo vệ người sử dụng .");
                            lore.add("&7 trong thời gian &7(&c" + timePhan + "&7) giây");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Phản Công Bão Táp":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Áp dụng khiên bảo vệ và phản lại sát thương khi bị tấn công.");
                            lore.add("&7 Hỗ trợ đồng đội trong những trận chiến cam go.");
                            lore.add("&7 Tăng theo cấp độ: &f3s&7/&a5s&7/&e8s&7/&69s&7/&c15s&7 thời gian buff.");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Tĩnh Như Nước Đọng":
                            int timebuff = (level == 1) ? 9 : (level == 2) ? 15 : (level == 3) ? 25 : 9;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Dưới lời cầu nguyện của thần thánh, tất cả");
                            lore.add("&7 hiệu ứng xấu sẽ được xóa bỏ khỏi cơ thể bạn.");
                            lore.add("&7 Bạn sẽ được bảo vệ khỏi mọi hiệu ứng xấu trong &7(&c"+ timebuff +")&7 giây.");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        //phapsugnuyento
                        case "Hoả Diễm Bạo Đạn":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Bắn một quả cầu lửa bay thẳng về phía trước.");
                            lore.add("&7 Khi va chạm, gây sát thương và hất văng &ekẻ địch&7 ra xa.");
                            lore.add("&8 [&c" + damage + " &f+ &c" + ap + " &f+ (&c" + level + " &f* &c1.4&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Vòng Quang Điện":
                            int duraVQD = (level == 1) ? 5 : (level == 2) ? 7 : (level == 3) ? 9 : (level == 4) ? 11 : (level == 5) ? 13 : (level == 6) ? 15 : 5;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Kích hoạt 1 vòng tròn phép thuật xung quanh &7(&c"+ duraVQD +"&7s)");
                            lore.add("&7 Bảo vệ bản thân và hất tung &ekẻ địch&7 ra ngoài");
                            lore.add("&8 [&c" + damage + " &f+ &c" + ap + " &f+ (&c" + level + " &f* &c1.2&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Ám Dạ Phi Ảnh":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Tạo một vòng tròn năng lượng đen tối bung ra xung quanh.");
                            lore.add("&7 &eMục tiêu&7 dính phải sẽ bị &chất tung&7 lên trời và mất kiểm soát.");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Chuyên Tâm Toàn Phần":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Hiệu ứng đặc biệt:");
                            lore.add("&7 Kỹ năng kế tiếp sẽ được sử dụng ngay lập tức");
                            lore.add("&7 Bỏ qua thời gian niệm chú.");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Dịch Chuyển":
                            int khoangcach = (level == 1) ? 2 : (level == 2) ? 3 : (level == 3) ? 4 : (level == 4) ? 5 : (level == 5) ? 6 : (level == 6) ? 7 : (level == 7) ? 8 : (level == 8) ? 9 : (level == 9) ? 10 : 1;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("§7 Một kỹ năng cho phép pháp sư dịch chuyển");
                            lore.add("§7 về phía trước một khoảng &7(&e" + khoangcach +"&7), né tránh đòn tấn công");
                            lore.add("§7 hoặc tiếp cận mục tiêu nhanh chóng.");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Mưa Sao Băng":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Bỏ qua giới hạn của bản thân");
                            lore.add("&7 Khi ngâm phép có thể di chuyển thoải moái");
                            lore.add("");
                            break;
                        case "Tinh Hoa Pháp Thuật":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Hấp thụ tinh hoa của trời và đất");
                            lore.add("&7 Và dùng những tinh hoa đó tăng pháp thuật của bản thân");
                            lore.add("&7 Tăng theo cấp độ: &82&7/&f4&7/&a6&7/&b8&7/&e10&7/&612/&914/&d16/&c18/&420.");
                            lore.add("");
                            break;
                        case "Địa Ngục Sấm Sét":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Kỹ năng có sát thương cao, phạm vi tấn công rộng");
                            lore.add("&7 Khi niệm tạo ra 1 vùng &cĐịa ngục sấm sét");
                            lore.add("&7 Gây ra nỗi khiếp sợ cho &ekẻ địch");
                            lore.add("&8 [&c" + damage + " &f+ &c" + ap + " &f+ (&c" + level + " &f* &c1.6&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Không Độ Tuyệt Đối":
                            int radiusKDTD = (level == 1)? 2: (level == 2)? 4: (level == 4)? 5: (level == 6)? 7: 2;
                            int duraKDTD = (level == 1)? 1: (level == 2)? 2: (level == 3)? 3: (level == 4)? 4: (level == 5)? 5: (level == 6)? 6: 1;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Dùng nguyên tố làm chất dẫn, ngưng tụ thành mũi tên");
                            lore.add("&7 Bắn thẳng ra, khi va chạm với &emục tiêu");
                            lore.add("&7 &bĐóng băng&7 &7(&c" + duraKDTD +"&7) mục tiêu và mặt đất xung quanh &7(&c" + radiusKDTD + "&7)");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Liệt Diễm Xung Kích":
                            int RADIUSLDXK = (level == 1) ? 2 : (level == 2) ? 3 : (level == 3) ? 4 : (level == 4) ? 5 : (level == 5) ? 6 : (level == 6) ? 7 : 2;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Đánh dấu mục tiêu mà bạn nhìn vào trong vòng 3 giây");
                            lore.add("&7 Nguyên tố tại vị trí của &emục tiêu&7 sẽ gây ra vụ nổ");
                            lore.add("&7 Hất tung tất cả mục tiêu xung quanh &7(&c"+ RADIUSLDXK +"&7)");
                            lore.add("&8 [&c" + damage + " &f+ &c" + ap + " &f+ (&c" + level + " &f* &c1.7&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                            //THUATSI
                        case "Bạo Liệt Hoả":
                            int radiusblh = level + 1;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Tạo ra vụ nổ ở phía trước mặt, gây sát thương");
                            lore.add("&7 diện rộng lên &emục tiêu&7 phía trước (&c" +radiusblh+ "&7m)");
                            lore.add("&8 [&c" + damage + " &f+ &c" + ap + " &f+ (&c" + level + " &f* &c1.3&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Bóng Lửa":
                            double radius_bl = (level == 1) ? 2 : (level == 2) ? 3: (level == 3) ? 4: (level == 4) ? 5: (level == 5) ? 6: (level == 6) ? 7: (level == 7) ? 8 : 1;
                            int timedot_bl = (level == 1) ? 2 : (level == 4) ? 4 : (level == 7) ? 6 : 1;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Quét 1 vùng xung quanh (&c" + radius_bl + "&7) bản thân");
                            lore.add("&7 Gây sát thương diện rộng lên &emục tiêu&7 xung quanh");
                            lore.add("&7 Mục tiêu bị &6làm chậm&7 và &cthiêu đốt&7 liên tục trong &c" + timedot_bl + " giây");
                            lore.add("&8 [&c" + damage + " &f+ &c" + ap + " &f+ (&c" + level + " &f* &c1.3&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Tứ Tinh Quang Lao":
                            int ttqlTroi = 1 + level;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Tạo ra một sợi dây xích ánh sáng trói chặt mục tiêu");
                            lore.add("&7 Mục tiêu không thể di chuyển trong &c" + ttqlTroi +" giây");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Mũi Tên Nguyền Rủa":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Bắn một mũi mang theo lời nguyền hướng về phía mục tiêu");
                            lore.add("&7 Gây sát thương và áp dụng một trong các hiệu ứng ngẫu nhiên:");
                            lore.add("&7⤷ &5Tử Độc");
                            lore.add("&7⤷ &7Hắc Ám");
                            lore.add("&7⤷ &dTâm Loạn");
                            lore.add("&7⤷ &aMa Bạo");
                            lore.add("&7⤷ &cHấp Linh Trận");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Tâm Thức Siêu Việt":
                            lore.add("&8 PASSIVE sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Với sự tập trung tuyệt đối, bạn vừa di chuyển");
                            lore.add("&7 vừa thi triển phép thuật như dòng nước cuốn");
                            lore.add("");
                            break;
                        case "Huyết Phệ":
                            lore.add("");
                            lore.add("&7 Bắn ra 1 mũi tên ma thuật với sát ý mạnh mẽ");
                            lore.add("&7 &eMục tiêu&7 dính phải sẽ bị gán hiệu ứng xấu");
                            lore.add("&8 [&c" + damage + " &f+ &c" + ap + " &f+ (&c" + level + " &f* &c1.3&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Huyết Linh Thuật":
                            int chanceHut = (level == 1) ? 2 : (level == 3) ? 4 : (level == 5) ? 5 : (level == 7) ? 7 : 1;
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Tạo ra một huyết trận, tìm kiếm &emục tiêu&7 xung quanh");
                            lore.add("&7 Trực tiếp rút máu của những mục tiêu đó và &chồi máu&7 cho bản thân");
                            lore.add("&7 Mỗi mục tiêu sẽ hút được &c" + chanceHut + "%&7 tổng máu của mục tiêu");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Quỷ Ám":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&e Triệu hồi một con &cquỷ&7 bay đến ám &emục tiêu&7 được chọn");
                            lore.add("&7 Mục tiêu bị ám sẽ phải chịu sát thương theo thời gian");
                            lore.add("&7 Khi con quỷ quay về, người thi triển sẽ được hồi máu");
                            lore.add("&8 [&c" + damage + " &f+ &c" + ap + " &f+ (&c" + level + " &f* &c1.2&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "U Hồn Đeo Bám":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Lấy bản thân làm trung tâm của trận pháp");
                            lore.add("&7 Triệu hồi u hồn bám vào &emục tiêu&7 xung quanh");
                            lore.add("&7 Mục tiêu bị u hồn bám vào sẽ bị &6làm chậm&7 và &9chóng mặt");
                            lore.add("&7 Ngoài ra, mục tiêu còn bị &cnguyền rủa&7 theo thời gian");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;
                        case "Cánh Cửa Tử Vong":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add("&7 Triệu hồi một cánh cửa nối tới địa ngục.");
                            lore.add("&7 Kéo tất cả mục tiêu trong tầm về phía cửa.");
                            lore.add("&7 Mục tiêu bị kéo sẽ nhận sát thương và hiệu ứng nguy hiểm.");
                            lore.add("&8 [&c" + damage + " &f+ &c" + ap + " &f+ (&c" + level + " &f* &c1.7&f)&8]&7 sát thương");
                            lore.add("");
                            lore.add("&f" + SkillManager.convertCast(cast));
                            lore.add("");
                            break;

                    }
                    break;

                case "skillTree":
                    switch (skillNoColor){
                        //xathu
                        case "Phẫn Hoả Tiễn":
                            lore.add("&8ᴀᴄᴛɪᴠᴇ sᴋɪʟʟ");
                            lore.add("");
                            lore.add(" &7Bắn ra một viên đạn về phía mục tiêu.");
                            lore.add(" &7Khi trúng đích, viên đạn sẽ phát nổ");
                            lore.add(" &7và &chất tung &eMục Tiêu &7lên không.");
                            lore.add("");
                            break;
                        case "Loạn Kích Tiễn":
                            lore.add("");
                            lore.add("&7 Bắn ra một viên đạn về phía &emục tiêu&7.");
                            lore.add("&7 Khi trúng đích, viên đạn có thể gây");
                            lore.add("&7 ngẫu nhiên một trong các hiệu ứng:");
                            lore.add("&7 Thiêu Đốt&7, &8Mù&7, hoặc &eHất Tung&7.");
                            lore.add("");
                            break;
                        case "Cơn Thịnh Nộ":
                            lore.add("");
                            lore.add("&7 Tạo một vụ nổ xung quanh bản thân.");
                            lore.add("&7 &eHất tung&7 tất cả &emục tiêu&7 văng ra xa");
                            lore.add("");
                            break;
                        case "Liên Hoàn Tiễn":
                            lore.add("");
                            lore.add("&7 Bắn liên tục các viên đạn siêu tốc về trước");
                            lore.add("&7 Gây sát thương lên các &emục tiêu&7 bị dính đạn");
                            lore.add("");
                            break;
                        case "Bộc Phá":
                            lore.add("");
                            lore.add("&7 Bắn ra một &cmũi tên bộc phá&7 cực mạnh.");
                            lore.add("&7 Khi trúng mục tiêu, nó &ebộc phát dữ dội&7.");
                            lore.add("&7 Vụ nổ &ctung sát thương &7và &ehất tung &7mọi kẻ địch xung quanh.");
                            lore.add("");
                            break;
                        case "Khí Thế Bùng Nổ":
                            lore.add("");
                            lore.add("&7 Gia tăng tốc độ di chuyển,");
                            lore.add("&7 Giúp bạn linh hoạt và né tránh dễ dàng hơn.");
                            lore.add("&7 Sức mạnh bùng nổ theo từng cấp độ.");
                            lore.add("");
                            break;
                        case "Thiên Hoả Loạn Tiễn":
                            lore.add("");
                            lore.add("&7 Ném hộp quẹt xuống đất,");
                            lore.add("&7 tạo ra cơn mưa đạn kinh hoàng.");
                            lore.add("&7 Từng viên đạn rơi xuống,");
                            lore.add("&7 gây sát thương mạnh mẽ cho &ekẻ thù");
                            lore.add("&7 trong bán kính xung quanh.");
                            lore.add("");
                            break;
                        case "Xuyên Vân Tiễn":
                            lore.add("");
                            lore.add("&7 Bắn một mũi tên huyền băng về phía trước");
                            lore.add("&7 Khi đụng &emục tiêu&7 hoặc xuống đất");
                            lore.add("&7 &bĐóng băng &7mặt đất xung quanh &emục tiêu");
                            lore.add("&7 Có tỉ lệ &c10%&7 mục tiêu bị &bĐóng băng");
                            lore.add("");
                            break;
                        case "Trọng Lực Tiẽn":
                            lore.add("");
                            lore.add("&7 Mũi tên này mang trong mình sức mạnh");
                            lore.add("&7 trọng lực, khiến &ekẻ thù&7 không thể thoát.");
                            lore.add("&7 Khi phát nổ, nó sẽ tạo ra");
                            lore.add("&7 hiệu ứng làm &6chậm&f, khiến địch");
                            lore.add("&7 phải chật vật di chuyển.");
                            lore.add("");
                            break;
                        case "Khống Chế Hoả Lực":
                            lore.add("");
                            lore.add("&7 Tăng cường tỉ lệ &eCrit &7cho bản thân và đồng đội.");
                            lore.add("");
                            break;
                        case "Viêm Tiễn Truy Tung":
                            lore.add("");
                            lore.add("&7 Quét toàn bộ mục tiêu xung quanh.");
                            lore.add("&7 Mỗi kẻ địch sẽ bị &cđánh dấu&7.");
                            lore.add("&7 Sau đó, &cviêm tiễn&7 tự động lao tới mục tiêu,");
                            lore.add("&7 gây &c sát thương &7và thiêu đốt khi trúng.");
                            lore.add("");
                            break;
                            //kiemkhach
                        case "Xiên Liên":
                            lore.add("");
                            lore.add("&7 Dùng mũi kiếm quét 1 đường từ dưới lên");
                            lore.add("&7 &eHất tung &7kẻ địch đang nhìn lên không trung");
                            lore.add("");
                            break;
                        case "Đâm Liên Chớp":
                            lore.add("");
                            lore.add("&7 Đâm liên tục về phía trước");
                            lore.add("&7 Gây tổn thương cho &emục tiêu&7 trước mặt");
                            lore.add("");
                            break;
                        case "Hồi Phong Thức":
                            lore.add("");
                            lore.add("&7 Lướt thẳng về &emục tiêu&7 ở phía trước mặt");
                            lore.add("&7 Chém 1 nhát thật mạnh vào mục tiêu, gây &cchoáng");
                            lore.add("");
                            break;
                        case "Ngân Quang Lạc Nhẫn":
                            lore.add("");
                            lore.add("&7 Tung mình lên không trung, vung kiếm tạo vòng");
                            lore.add("&7 sáng chói lóa, quét sạch &ekẻ địch&7 xung quanh");
                            lore.add("");
                            break;
                        case "Lưu Tinh Thức":
                            lore.add("");
                            lore.add("&7 Tạo một &elá chắn&7 mạnh mẽ cho bản thân và &ađồng đội");
                            lore.add("&7 Tăng mạnh máu và phòng thủ");
                            lore.add("");
                            break;
                        case "Rút Đao Trảm":
                            lore.add("");
                            lore.add("&7 &eHất tung&7 mục tiêu lên không trung,");
                            lore.add("&7 lao theo với một nhát chém uy lực,");
                            lore.add("&7 khiến &ekẻ địch&7 văng mạnh xuống mặt đất.");
                            lore.add("");
                            break;
                        case "Kiếm Vũ Tinh Thông":
                            lore.add("");
                            lore.add("&7 Bên trong bạn là một ngọn lửa không bao giờ tắt,");
                            lore.add("&7 khuếch đại sức mạnh vượt khỏi giới hạn phàm nhân.");
                            lore.add("&7 Vĩnh viễn tăng &cSTR&7: &a3&7/&a5&7/&a7&7/&a9&7/&a15");
                            lore.add("&7 trở thành biểu tượng của quyền uy tuyệt đối.");
                            lore.add("");
                            break;
                        case "Tam Đoạn Trảm":
                            lore.add("");
                            lore.add("&7 Chém liên tục 3 lần về phía trước,");
                            lore.add("&7 mỗi nhát chém gây sát thương cho &emục tiêu&7.");
                            lore.add("&7 Mỗi đòn khiến mục tiêu bị đẩy lùi.");
                            lore.add("");
                            break;
                        case "Kiếm Định Thiên Hạ":
                            lore.add("");
                            lore.add("&7 Khi kích hoạt, kỹ năng này sẽ tăng cường");
                            lore.add("&7 &cSức Mạnh&7 tăng theo từng &ecấp bậc");
                            lore.add("&7 Giúp bạn mạnh mẽ hơn trong trận chiến!");
                            lore.add("");
                            break;
                        case "Lưỡi Kiếm Bão Táp":
                            lore.add("");
                            lore.add("&7 Tạo ra lốc xoáy kiếm khí");
                            lore.add("&7 Gây sát thương lớn và hất tung kẻ địch");
                            lore.add("");
                            break;
                        //mucsu
                        case "Sóng Ánh Sáng": //lv 10
                            lore.add("");
                            lore.add("&7 Phát ra một đợt sóng ánh sáng mạnh mẽ");
                            lore.add("&7 Bắn thẳng về phía trước, gây sát thương");
                            lore.add("&7 Và đẩy lùi &ekẻ địch&7 ra xa bản thân.");
                            lore.add("");
                            break;
                        case "Hào Quang Hộ Mệnh":
                            lore.add("");
                            lore.add("&7 Ngâm xướng trong 3 giây");
                            lore.add("&7 Tạo ra một hào quang mình");
                            lore.add("&7 Hồi phục một ít máu cho bản thân.");
                            lore.add("");
                            break;
                        case "Thánh Quang Trị Liệu":
                            lore.add("");
                            lore.add("&7 Sau khi ngâm xướng, một dòng năng lượng hồi phục");
                            lore.add("&7 Thiêng liêng được giải phóng, hồi phục máu ");
                            lore.add("&7 Cho tất cả &eđồng đội&7 xung quanh");
                            lore.add("");
                            break;
                        case "Thiên Phạt":
                            lore.add("");
                            lore.add("&7 Thánh giá linh thiêng lơ lửng, tỏa sáng rực rỡ.");
                            lore.add("&7 Tạo vòng sáng, gây sát thương liên tục cho &ekẻ thù&7 trong phạm vi.");
                            lore.add("&7 Mục tiêu trong vòng sáng sẽ bị ảnh hưởng.");
                            lore.add("");
                            break;
                        case "Ánh Sáng Phước Lành":
                            lore.add("");
                            lore.add("&7 Sau một bài ngâm xướng, người sử dụng tạo ra một vòng sáng");
                            lore.add("&7 thần thánh. Tất cả &ethành viên&7 đứng trong vòng");
                            lore.add("&7 sẽ được hồi phục &cmáu&7 theo thời gian.");
                            lore.add("");
                            break;
                        case "Lời Chúc Phúc Của Thần":
                            lore.add("");
                            lore.add("&7 Dâng lên một lời cầu nguyện, chúc phúc cho toàn bộ");
                            lore.add("&7 đồng đội, hồi phục &bmana&7 cho tất cả thành viên");
                            lore.add("");
                            break;
                        case "Linh Hồn Bất Diệt":
                            lore.add("");
                            lore.add("&7 Sử dụng sức mạnh của những vị thần.");
                            lore.add("&7 Triệu hồi sức mạnh huyền bí để &6hồi sinh&7 đồng đội");
                            lore.add("&7 Trở lại với cuộc chiến");
                            lore.add("");
                            break;
                        case "Khúc Hát Ru Nữ Thần":
                            lore.add("");
                            lore.add("&7 Phát ra một vòng ánh sáng bao trùm khu vực");
                            lore.add("&7 Mục tiêu trong tầm ảnh hưởng sẽ rơi vào trạng thái &cngủ say");
                            lore.add("");
                            break;
                        case "Ngọn Lửa Thần Thánh":
                            lore.add("");
                            lore.add("&7 Triệu hồi ngọn lửa thiên tạ vị trí chỉ định.");
                            lore.add("&7 &eKẻ thù&7 đứng trong vùng lửa đó sẽ bị khoá kỹ năng.");
                            lore.add("");
                            break;
                        case "Thánh Quang":
                            lore.add("");
                            lore.add("&7 Bay lên cao, tạo một vòng tròn ánh sáng");
                            lore.add("&7 Gây sát thương cho kẻ thù và tạo thêm một");
                            lore.add("&7 vòng tròn phục hồi &cmáu&7 cho các &eđồng đội&7.");
                            lore.add("");
                            break;
                        //KiSi
                        case "Lạc Phượng Kích":
                            lore.add("");
                            lore.add("&7 Đập mạnh kiếm xuống đất tạo một trận động đốt");
                            lore.add("&7 Hất tung kẻ địch xung quanh lên");
                            lore.add("");
                            break;
                        case "Thuẫn Kích":
                            lore.add("");
                            lore.add("&7 Ném một lá chắn về phía mục tiêu.");
                            lore.add("&7 Trúng &emục tiêu &7sẽ gây &echoáng&7 và sát thương.");
                            lore.add("&7 Trúng vật cản sẽ phát nổ và &ehất tung&7 xung quanh.");
                            lore.add("");
                            break;
                        case "Gầm Rú":
                            lore.add("");
                            lore.add("&7 Gầm lên một tiếng, hút tất cả kẻ thù xung quanh!");
                            lore.add("&7 Cuỡng chế &emục tiêu&7 đi theo bản thân");
                            lore.add("");
                            break;
                        case "Khiêu Khích":
                            lore.add("");
                            lore.add("&7 Gầm lên &ekhiêu khích&7 đối phương trước mặt");
                            lore.add("&7 Kéo về phía bản thân và cưỡng chế &eđối phương");
                            lore.add("");
                            break;
                        case "Cố Thủ":
                            lore.add("");
                            lore.add("&7 gia tăng chỉ số phòng thủ &7(&3DEF&7) vững chắc");
                            lore.add("&7 Hiệu quả tăng theo cấp độ, mang lại sự bền bỉ ");
                            lore.add("&7 như một cổ thụ vững chãi.");
                            lore.add("");
                            break;
                        case "Tinh Thần Kị Sĩ":
                            lore.add("");
                            lore.add("&7 Tăng cường sức mạnh thể chất, gia tăng &cHP&7 và &3DEF&7.");
                            lore.add("&7 Giúp trở nên mạnh mẽ hơn trong trận chiến.");
                            lore.add("");
                            break;
                        case "Anh Dũng Bật Nhảy":
                            lore.add("");
                            lore.add("&7 Nhảy vọt về phía trước với lòng dũng cảm bất tận.");
                            lore.add("&7 Tiếp đất gây sát thương lớn cho &ekẻ địch&7 gần đó.");
                            lore.add("&7 Kẻ địch xa hơn bị &ehất văng&7 khỏi tâm chấn.");
                            lore.add("");
                            break;
                        case "Thuẫn Phản":
                            lore.add("");
                            lore.add("&7 Kỹ năng phòng thủ, hấp thụ và &ephản lại&7 sát thương nhận phải.");
                            lore.add("&7 Hiệu quả tăng theo cấp độ, bảo vệ người sử dụng .");
                            lore.add("&7 trong thời gian ngắn");
                            lore.add("");
                            break;
                        case "Phản Công Bão Táp":
                            lore.add("");
                            lore.add("&7 Áp dụng khiên bảo vệ và phản lại sát thương khi bị tấn công.");
                            lore.add("&7 Hỗ trợ đồng đội trong những trận chiến cam go.");
                            lore.add("");
                            break;
                        case "Tĩnh Như Nước Đọng":
                            lore.add("");
                            lore.add("&7 Dưới lời cầu nguyện của thần thánh, tất cả");
                            lore.add("&7 hiệu ứng xấu sẽ được xóa bỏ khỏi cơ thể bạn.");
                            lore.add("&7 Bạn sẽ được bảo vệ khỏi mọi hiệu ứng xấu.");
                            lore.add("");
                            break;
                        //phapsunguyento
                        case "Hoả Diễm Bạo Đạn":
                            lore.add("");
                            lore.add("&7 Bắn một quả cầu lửa bay thẳng về phía trước.");
                            lore.add("&7 Khi va chạm, gây sát thương và hất văng &ekẻ địch&7 ra xa.");
                            lore.add("");
                            break;
                        case "Vòng Quang Điện":
                            lore.add("");
                            lore.add("&7 Kích hoạt 1 vòng tròn phép thuật xung quanh");
                            lore.add("&7 Bảo vệ bản thân và hất tung &ekẻ địch&7 ra ngoài");
                            lore.add("");
                            break;
                        case "Ám Dạ Phi Ảnh":
                            lore.add("");
                            lore.add("&7 Tạo một vòng tròn năng lượng đen tối bung ra xung quanh.");
                            lore.add("&7 &eMục tiêu&7 dính phải sẽ bị &chất tung&7 lên trời và mất kiểm soát.");
                            lore.add("");
                            break;
                        case "Chuyên Tâm Toàn Phần":
                            lore.add("");
                            lore.add("&7 Hiệu ứng đặc biệt:");
                            lore.add("&7 Kỹ năng kế tiếp sẽ được sử dụng ngay lập tức");
                            lore.add("&7 Bỏ qua thời gian niệm chú.");
                            lore.add("");
                            break;
                        case "Dịch Chuyển":
                            lore.add("");
                            lore.add("§7 Một kỹ năng cho phép pháp sư dịch chuyển");
                            lore.add("§7 về phía trước một khoảng ngắn, né tránh đòn tấn công");
                            lore.add("§7 hoặc tiếp cận mục tiêu nhanh chóng.");
                            lore.add("");
                            break;
                        case "Mưa Sao Băng":
                            lore.add("");
                            lore.add("&7 Bỏ qua giới hạn của bản thân");
                            lore.add("&7 Khi ngâm phép có thể di chuyển thoải moái");
                            lore.add("");
                            break;
                        case "Tinh Hoa Pháp Thuật":
                            lore.add("");
                            lore.add("&7 Hấp thụ tinh hoa của trời và đất");
                            lore.add("&7 Và dùng những tinh hoa đó tăng pháp thuật của bản thân");
                            lore.add("&7 Tăng theo cấp độ: &82&7/&f4&7/&a6&7/&b8&7/&e10&7/&612/&914/&d16/&c18/&420.");
                            lore.add("");
                            break;
                        case "Địa Ngục Sấm Sét":
                            lore.add("");
                            lore.add("&7 Kỹ năng có sát thương cao, phạm vi tấn công rộng");
                            lore.add("&7 Khi niệm tạo ra 1 vùng &cĐịa ngục sấm sét");
                            lore.add("&7 Gây ra nỗi khiếp sợ cho &ekẻ địch");
                            lore.add("");
                            break;
                        case "Không Độ Tuyệt Đối":
                            lore.add("");
                            lore.add("&7 Dùng nguyên tố làm chất dẫn, ngưng tụ thành mũi tên");
                            lore.add("&7 Bắn thẳng ra, khi va chạm với &emục tiêu");
                            lore.add("Sẽ &bđóng băng&7 mục tiêu và mặt đất xung quanh");
                            lore.add("");
                            break;
                        case "Liệt Diễm Xung Kích":
                            lore.add("");
                            lore.add("&7 Đánh dấu mục tiêu mà bạn nhìn vào trong vòng 3 giây");
                            lore.add("&7 Nguyên tố tại vị trí của &emục tiêu&7 sẽ gây ra vụ nổ");
                            lore.add("&7 Hất tung tất cả mục tiêu xung quanh");
                            lore.add("");
                            break;
                            //THUATSI
                        case "Bạo Liệt Hoả":
                            lore.add("");
                            lore.add("&7 Tạo ra vụ nổ ở phía trước mặt, gây sát thương");
                            lore.add("&7 diện rộng lên &emục tiêu&7 phía trước");
                            lore.add("");
                            break;
                        case "Bóng Lửa":
                            lore.add("");
                            lore.add("&7 Quét 1 vùng xung quanh bản thân");
                            lore.add("&7 Gây sát thương diện rộng lên &emục tiêu&7 xung quanh");
                            lore.add("&7 Mục tiêu bị &6làm chậm&7 và &cthiêu đốt&7 liên tục trong");
                            lore.add("");
                            break;
                        case "Tứ Tinh Quang Lao":
                            lore.add("");
                            lore.add("&7 Tạo ra một sợi dây xích ánh sáng trói chặt mục tiêu");
                            lore.add("&7 Mục tiêu không thể di chuyển trong 1 khoản thời gian");
                            lore.add("");
                            break;
                        case "Mũi Tên Nguyền Rủa":
                            lore.add("");
                            lore.add("&7 Bắn một mũi mang theo lời nguyền hướng về phía mục tiêu");
                            lore.add("&7 Gây sát thương và áp dụng một trong các hiệu ứng ngẫu nhiên:");
                            lore.add("&7⤷ &5Tử Độc");
                            lore.add("&7⤷ &7Hắc Ám");
                            lore.add("&7⤷ &dTâm Loạn");
                            lore.add("&7⤷ &aMa Bạo");
                            lore.add("&7⤷ &cHấp Linh Trận");
                            lore.add("");
                            break;
                        case "Tâm Thức Siêu Việt":
                            lore.add("");
                            lore.add("&7 Với sự tập trung tuyệt đối, bạn vừa di chuyển");
                            lore.add("&7 vừa thi triển phép thuật như dòng nước cuốn");
                            lore.add("");
                            break;
                        case "Huyết Linh Thuật":
                            lore.add("");
                            lore.add("&7 Tạo ra một huyết trận, tìm kiếm mục tiêu xung quanh");
                            lore.add("&7 Trực tiếp rút máu của những mục tiêu đó và hồi máu cho bản thân");
                            lore.add("");
                            break;
                        case "Quỷ Ám":
                            lore.add("");
                            lore.add("&e Triệu hồi một con &cquỷ&7 bay đến ám &emục tiêu&7 được chọn");
                            lore.add("&7 Mục tiêu bị ám sẽ phải chịu sát thương theo thời gian");
                            lore.add("&7 Khi con quỷ quay về, người thi triển sẽ được hồi máu");
                            lore.add("");
                            break;
                        case "U Hồn Đeo Bám":
                            lore.add("");
                            lore.add("&7 Lấy bản thân làm trung tâm của trận pháp");
                            lore.add("&7 Triệu hồi u hồn bám vào &emục tiêu&7 xung quanh");
                            lore.add("&7 Mục tiêu bị u hồn bám vào sẽ bị &6làm chậm&7 và &9chóng mặt");
                            lore.add("&7 Ngoài ra, mục tiêu còn bị &cnguyền rủa&7 theo thời gian");
                            lore.add("");
                            break;
                        case "Cánh Cửa Tử Vong":
                            lore.add("");
                            lore.add("&7 Triệu hồi một cánh cửa nối tới địa ngục.");
                            lore.add("&7 Kéo tất cả mục tiêu trong tầm về phía cửa.");
                            lore.add("&7 Mục tiêu bị kéo sẽ nhận sát thương và hiệu ứng nguy hiểm.");
                            lore.add("");
                            break;
                        case "Huyết Phệ":
                            lore.add("");
                            lore.add("&7 Bắn ra 1 mũi tên ma thuật với sát ý mạnh mẽ");
                            lore.add("&7 &eMục tiêu&7 dính phải sẽ bị gán hiệu ứng xấu");
                            lore.add("");
                            break;

                    }

                    int playerLevel = 0;
                    if (playerData != null) {
                        Integer skillLevel = playerData.getSkillLevel(skillName);
                        if (skillLevel != null) {
                            playerLevel = skillLevel;
                        }
                    }
                    lore.add(" &cThông tin:");
                    lore.add("");
                    if (playerLevel <= 0) {
                        playerLevel = 0;
                    }
                    if (playerLevel == maxlevel) {
                        lore.add("  &c• &fLevel: &cMAX");
                    } else {
                        lore.add("  &c• &fLevel: &a" + playerLevel);
                    }
                    lore.add("  &c• &fMax Levels: &a" + maxlevel);
                    lore.add("");
                    lore.add(" &cYêu cầu:");
                    lore.add("");
                    lore.add("  &c• &fLevels req: &e" + levelRequired);
                    lore.add("  &c• &fSkill Points: &a" + playerData.getSTATS().getSkillPoints());
                    lore.add("  &c• &fPrerequisite Skill: &e" + prerequisites); // Thêm yêu cầu kỹ năng
                    lore.add("");
                    break;
            }

            // Thêm thông tin về level required và các điểm kỹ năng với mã màu

            // Áp dụng màu sắc cho lore
            List<String> coloredLore = new ArrayList<>();
            for (String line : lore) {
                coloredLore.add(ChatColor.translateAlternateColorCodes('&', line));
            }
            meta.setLore(coloredLore);
            item.setItemMeta(meta);
            return item;
        }
        return item;
    }

    public static ItemStack addSimpleLore(ItemStack item, String line) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setLore(Collections.singletonList(line));
            item.setItemMeta(meta);
        }
        return item;
    }


}

