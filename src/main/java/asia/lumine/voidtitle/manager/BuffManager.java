package asia.lumine.voidtitle.manager;

import asia.lumine.voidtitle.VoidTitlePlugin;
import asia.lumine.voidtitle.model.PlayerData;
import asia.lumine.voidtitle.model.TitleDef;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.text.DecimalFormat;

import static asia.lumine.voidtitle.VoidTitlePlugin.*;

public class BuffManager {
    private final VoidTitlePlugin plugin;
    private final DecimalFormat df = new DecimalFormat("0.#");

    public BuffManager(VoidTitlePlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Tính % giảm sát thương khi người chơi BỊ ĐÁNH (ưu tiên theo danh hiệu + cấp sao).
     * Tăng mạnh để khi bị kiếm chém sẽ đỡ đau rõ rệt.
     */
    public double getDamageReductionPercent(Player victim) {
        if (victim == null) {
            return 0.0;
        }
        PlayerData d = plugin.getDataManager().getData(victim.getUniqueId());
        if (d == null || d.getEquippedTitle() == null || d.getEquippedTitle().isEmpty()) {
            return 0.0;
        }

        TitleDef def = plugin.getTitleRegistry().get(d.getEquippedTitle());
        if (def == null) {
            return 0.0;
        }

        double baseReduction = switch (def.id().toLowerCase()) {
            case "vip" -> 25.0;
            case "mvp" -> 30.0;
            case "legendary" -> 35.0;
            case "god" -> 40.0;
            case "celestial" -> 45.0;
            case "cosmic" -> 50.0;
            case "void" -> 58.0;

            case "hunter", "digger" -> 25.0;
            case "slayer", "excavator" -> 32.0;
            case "executioner", "worldbreaker" -> 38.0;
            case "starcaller" -> 42.0;
            case "duelist" -> 44.0;
            case "bloodlust" -> 48.0;

            case "brawler" -> 36.0;
            case "wardenbane" -> 42.0;
            case "meteorlord" -> 46.0;
            case "unyielding" -> 55.0;
            case "titan" -> 52.0;
            case "sovereign" -> 56.0;
            case "abyssal" -> 60.0;

            case "runeforged" -> 54.0;
            case "nocturne_emperor" -> 65.0;
            case "eclipse_monarch" -> 75.0;
            default -> 25.0;
        };

        int stars = Math.max(0, d.getStars(def.id()));
        double starBonus = stars * 3.0; // mỗi sao tăng thêm 3% giảm đòn

        // Giới hạn tối đa 85% để vẫn nhận sát thương hợp lý, không bị kẹt máu
        return Math.min(85.0, baseReduction + starBonus);
    }

    /**
     * Trừ sát thương nhận vào khi bị tấn công (kể cả sát thương từ kiếm).
     */
    public double applyDamageReduction(Player victim, double incomingDamage) {
        if (incomingDamage <= 0.0) {
            return 0.0;
        }
        double pct = getDamageReductionPercent(victim);
        if (pct <= 0.0) {
            return incomingDamage;
        }
        double finalDamage = incomingDamage * (1.0 - (pct / 100.0));
        return Math.max(0.25, finalDamage);
    }

    /**
     * Luôn trả về 0 để tuyệt đối không cộng thêm sát thương gây ra từ title.
     */
    public double getBonusDamage(Player attacker) {
        return 0.0;
    }

    public double getMasteryDmg(Player p) {
        return 0.0;
    }

    public double getMasteryHp(Player p) {
        return 0.0;
    }

    public void applyStats(Player p) {
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        AttributeInstance maxHpAttr = p.getAttribute(Attribute.MAX_HEALTH);
        if (maxHpAttr == null) {
            return;
        }

        // Đặt lại máu cơ bản 20 HP trước khi cộng buff từ title
        maxHpAttr.setBaseValue(20.0);

        if (d == null || d.getEquippedTitle() == null || d.getEquippedTitle().isEmpty()) {
            if (p.getHealth() > maxHpAttr.getValue()) {
                p.setHealth(maxHpAttr.getValue());
            }
            return;
        }

        TitleDef def = plugin.getTitleRegistry().get(d.getEquippedTitle());
        if (def == null) {
            return;
        }

        int stars = Math.max(0, d.getStars(def.id()));
        double hpBonus = def.hp() + (stars * 2.0);
        double newMaxHp = 20.0 + hpBonus;

        maxHpAttr.setBaseValue(newMaxHp);
        if (p.getHealth() > newMaxHp) {
            p.setHealth(newMaxHp);
        }

        if (def.perk().contains("Tốc độ 1")) {
            p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20 * 15, 0, true, false, false));
        }
    }

    public void equip(Player p, String titleId) {
        TitleDef def = plugin.getTitleRegistry().get(titleId);
        if (def == null) {
            p.sendMessage(PREFIX + color("&cDanh hiệu không tồn tại."));
            return;
        }

        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        d.setEquippedTitle(def.id());
        applyStats(p);

        double redPct = getDamageReductionPercent(p);
        double hpShown = def.hp() + (Math.max(0, d.getStars(def.id())) * 2.0);

        p.sendMessage(PREFIX + color(
                "&aĐã gắn danh hiệu " + def.baseTag() + " &acạnh tên &7(&bGiảm " + df.format(redPct)
                        + "% sát thương &8| &a+" + df.format(hpShown) + " HP &8| &7+0% Sát thương&7)"
        ));
    }

    public void unequip(Player p) {
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        d.setEquippedTitle("");
        applyStats(p);
        p.sendMessage(PREFIX + color("&7Đã gỡ danh hiệu và đặt lại chỉ số về mặc định."));
    }

    public void unlock(Player p, String titleId) {
        TitleDef def = plugin.getTitleRegistry().get(titleId);
        if (def == null) return;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        d.unlockTitle(def.id());
    }

    public void upgradeActiveTitle(Player p) {
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d.getEquippedTitle() == null || d.getEquippedTitle().isEmpty()) {
            p.sendMessage(PREFIX + color("&cBạn chưa đeo danh hiệu nào để nâng sao."));
            return;
        }
        TitleDef def = plugin.getTitleRegistry().get(d.getEquippedTitle());
        if (def == null) return;

        int cur = d.getStars(def.id());
        if (cur >= 3) {
            p.sendMessage(PREFIX + color("&eDanh hiệu này đã đạt tối đa ★★★."));
            return;
        }
        d.setStars(def.id(), cur + 1);
        applyStats(p);
        p.sendMessage(PREFIX + color("&aĐã nâng cấp danh hiệu lên &e" + (cur + 1) + "/3★&a! Giảm &b"
                + df.format(getDamageReductionPercent(p)) + "% &asát thương."));
    }

    public void craftSecretTitle(Player p) {
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d.getShards() < 50) {
            p.sendMessage(PREFIX + color("&cBạn cần 50 Mảnh Cổ Ngữ (hiện có: &e" + d.getShards() + "&c)."));
            return;
        }
        d.setShards(d.getShards() - 50);
        unlock(p, "runeforged");
        equip(p, "runeforged");
    }

    public void checkQuests(Player p) {
        Bukkit.getScheduler().runTask(plugin, () -> applyStats(p));
    }

    public int getOwnedCount(Player p) {
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        return d == null ? 0 : d.getUnlockedTitles().size();
    }
}
