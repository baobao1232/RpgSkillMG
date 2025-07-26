package king.rpgtest.SkillSystem.Buff;

import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.List;

public class SkillEffects {
    public static final StatusEffect STUN = new StatusEffect(
            "Choáng",
            Buff.BuffType.DEBUFF,
            19962,
            StatusEffect.DisplayType.ARMOR_STAND,
            true,
            List.of(new PotionEffect(PotionEffectType.BLINDNESS, 20 * 5, 1, false, false)),
            true,
            new Vector(1, 1, 1),
            null
    );

    public static final StatusEffect FREEZE = new StatusEffect(
            "Đóng Băng",
            Buff.BuffType.DEBUFF,
            1311501,
            StatusEffect.DisplayType.ITEM_DISPLAY,
            true,
            List.of(),
            false,
            new Vector(1.5, 1.5, 1.5),
            "§b§lĐóng Băng"
    );

    public static final StatusEffect NGU = new StatusEffect(
            "Ngủ",
            Buff.BuffType.DEBUFF,
            19963,
            StatusEffect.DisplayType.ITEM_DISPLAY,
            true,
            List.of(
                    new PotionEffect(PotionEffectType.GLOWING, 20 * 5, 5),
                    new PotionEffect(PotionEffectType.BLINDNESS, 20 * 5, 5)
            ),
            false,
            new Vector(1, 1, 1),
            "§d§lNgủ"
    );

    public static final StatusEffect TROICHAN = new StatusEffect(
            "Trói Chân",
            Buff.BuffType.DEBUFF,
            19963,
            StatusEffect.DisplayType.ITEM_DISPLAY,
            false,
            List.of(),
            false,
            new Vector(1, 1, 1),
            "§e§lTrói Chân"
    );
}
