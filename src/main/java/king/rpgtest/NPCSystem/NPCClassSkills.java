package king.rpgtest.NPCSystem;

import king.rpgtest.SkillSystem.Skill;
import king.rpgtest.SkillSystem.SkillManager;
import org.bukkit.Bukkit;

import java.util.*;

public class NPCClassSkills {
    private static final Map<String, List<Skill>> CLASS_SKILLS_CACHE = new HashMap<>();

    public static List<Skill> getSkillsForClass(String className) {
        // Check cache first
        if (CLASS_SKILLS_CACHE.containsKey(className.toUpperCase())) {
            return new ArrayList<>(CLASS_SKILLS_CACHE.get(className.toUpperCase()));
        }

        // Load from SkillManager
        List<Skill> classSkills = new ArrayList<>();
        List<Skill> allSkills = SkillManager.getSkillsList();

        for (Skill skill : allSkills) {
            // Kiểm tra nếu skill thuộc về class này - SỬA getClassKey() thành getClassName()
            if (skill.getclassNAME() != null && skill.getclassNAME().equalsIgnoreCase(className)) {
                classSkills.add(skill);
            }
        }

        // Cache kết quả
        CLASS_SKILLS_CACHE.put(className.toUpperCase(), classSkills);

        Bukkit.getLogger().info("Loaded " + classSkills.size() + " skills for class: " + className);
        return classSkills;
    }

    public static boolean isValidClass(String className) {
        // Kiểm tra xem class có skill nào không
        return !getSkillsForClass(className).isEmpty();
    }

    public static List<String> getAvailableClasses() {
        Set<String> classes = new HashSet<>();
        List<Skill> allSkills = SkillManager.getSkillsList();

        for (Skill skill : allSkills) {
            // SỬA getClassKey() thành getClassName()
            if (skill.getclassNAME() != null && !skill.getclassNAME().isEmpty()) {
                classes.add(skill.getclassNAME().toUpperCase());
            }
        }

        return new ArrayList<>(classes);
    }

    public static Skill getSkillForClass(String className, String skillName) {
        List<Skill> classSkills = getSkillsForClass(className);
        for (Skill skill : classSkills) {
            if (skill.getName().equalsIgnoreCase(skillName)) {
                return skill;
            }
        }
        return null;
    }

    public static Skill getRandomSkillForClass(String className) {
        List<Skill> classSkills = getSkillsForClass(className);
        if (classSkills.isEmpty()) return null;

        Random random = new Random();
        return classSkills.get(random.nextInt(classSkills.size()));
    }

    // Clear cache khi reload skills
    public static void clearCache() {
        CLASS_SKILLS_CACHE.clear();
    }
}