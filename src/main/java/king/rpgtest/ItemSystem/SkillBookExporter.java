package king.rpgtest.ItemSystem;

import king.rpgtest.Main;
import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.text.Normalizer;
import java.util.*;

public final class SkillBookExporter {
    private SkillBookExporter() {}
    public static String itemId(Skill skill) {
        String slug = Normalizer.normalize(skill.getName(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replace('đ', 'd').replace('Đ', 'D')
                .toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
        return "skillbook_" + skill.getclassNAME().toLowerCase(Locale.ROOT) + "_" + slug;
    }
    public static int exportMissing() {
        int created = 0;
        Set<String> ids = new HashSet<>();
        for (Skill skill : SkillManager.getSkillsList()) {
            if (skill.getName() == null || skill.getName().isBlank() || skill.getclassNAME() == null) continue;
            String id = itemId(skill);
            if (!ids.add(id)) {
                Main.getPlugin().getLogger().warning("Duplicate skill book id: " + id);
                continue;
            }
            File folder = new File(Main.getPlugin().getDataFolder(), "items/skillbooks/" + skill.getclassNAME().toLowerCase(Locale.ROOT));
            File file = new File(folder, id + ".yml");
            if (file.exists()) continue;
            YamlConfiguration yaml = new YamlConfiguration();
            yaml.set("item.type", "ENCHANTED_BOOK");
            yaml.set("item.name", "&6Sách kỹ năng: &f" + skill.getName());
            yaml.set("item.type-item", "skill_book");
            yaml.set("item.Skill", skill.getName());
            yaml.set("item.class_required", List.of(skill.getclassNAME()));
            yaml.set("item.stack", true);
            yaml.set("item.lore", List.of("&7Nghề: &e" + skill.getclassNAME(), "&7Kỹ năng: &f%skill_name%",
                    "&7Cấp độ nâng kỹ năng: &f" + skill.getLevelRequired(),
                    "&7Cấp tối đa: &f" + skill.getmaxLevel(), "", "&eChuột phải để mở khóa kỹ năng.",
                    "&7Dùng điểm kỹ năng để nâng cấp."));
            try {
                Files.createDirectories(folder.toPath());
                // Exclusive creation: never overwrite admin-edited books.
                Files.writeString(file.toPath(), yaml.saveToString(), java.nio.charset.StandardCharsets.UTF_8,
                        java.nio.file.StandardOpenOption.CREATE_NEW);
                created++;
            } catch (java.nio.file.FileAlreadyExistsException ignored) {
                // Existing file belongs to the administrator.
            } catch (IOException e) {
                Main.getPlugin().getLogger().warning("Cannot export " + id + ": " + e.getMessage());
            }
        }
        Main.getPlugin().getLogger().info("Skill books: " + created + " new files; " + ids.size() + " configured IDs.");
        return created;
    }
}
