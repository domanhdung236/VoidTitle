package asia.lumine.voidtitle.model;

import org.bukkit.Material;

public record TitleDef(
        String id,
        String baseTag,
        String displayName,
        int page,
        int slot,
        Material icon,
        double dmgBonus,
        double hpBonus,
        String priceText,
        String diffLabel,
        String goal1,
        String goal2,
        String perkText
) {}
