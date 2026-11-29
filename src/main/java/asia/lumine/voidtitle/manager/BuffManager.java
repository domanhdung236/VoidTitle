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

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.DecimalFormat;

import static asia.lumine.voidtitle.VoidTitlePlugin.*;

public class BuffManager {
    private final VoidTitlePlugin plugin;
    private final DecimalFormat df = new DecimalFormat("0.#");

    public BuffManager(VoidTitlePlugin plugin) {
        this.plugin = plugin;
    }

    public double getDamageReductionPercent(Player victim) {
        if (victim == null) {
            return 0.0;
        }
        PlayerData d = plugin.getDataManager().getData(victim.getUniqueId());
        if (d == null) {
            return 0.0;
        }
        String equipped = getEquippedId(d);
        if (equipped.isEmpty()) {
            return 0.0;
        }

        TitleDef def = plugin.getTitleRegistry().get(equipped);
        if (def == null) {
            return 0.0;
        }

        double baseReduction = switch (equipped.toLowerCase()) {
            case "vip" -> 40.0;
            case "mvp" -> 45.0;
            case "legendary" -> 50.0;
            case "god" -> 55.0;
            case "celestial" -> 60.0;
            case "cosmic" -> 66.0;
            case "void" -> 72.0;

            case "hunter", "digger" -> 40.0;
            case "slayer", "excavator" -> 46.0;
            case "executioner", "worldbreaker" -> 52.0;
            case "starcaller" -> 58.0;
            case "duelist" -> 58.0;
            case "bloodlust" -> 60.0;

            case "brawler" -> 50.0;
            case "wardenbane" -> 58.0;
            case "meteorlord" -> 62.0;
            case "unyielding" -> 70.0;
            case "titan" -> 68.0;
            case "sovereign" -> 70.0;
            case "abyssal" -> 74.0;

            case "runeforged" -> 68.0;
            case "nocturne_emperor" -> 80.0;
            case "eclipse_monarch" -> 85.0;
            default -> 40.0;
        };

        int stars = Math.max(0, getCurrentStars(d));
        return Math.min(88.0, baseReduction + (stars * 1.0));
    }

    public double applyDamageReduction(Player victim, double incomingDamage) {
        if (incomingDamage <= 0.0) {
            return 0.0;
        }
        double pct = getDamageReductionPercent(victim);
        if (pct <= 0.0) {
            return incomingDamage;
        }
        return Math.max(0.2, incomingDamage * (1.0 - (pct / 100.0)));
    }

    public boolean canEquipTitle(Player p, String titleId) {
        if (p == null || titleId == null || titleId.isEmpty()) {
            return false;
        }
        if (p.isOp() || p.hasPermission("voidtitle.admin") || p.hasPermission("title.admin")) {
            return plugin.getTitleRegistry().get(titleId) != null;
        }
        return hasUnlockedTitle(p, titleId);
    }

    public boolean hasUnlockedTitle(Player p, String titleId) {
        if (p == null || titleId == null || titleId.isEmpty()) {
            return false;
        }
        if (p.isOp() || p.hasPermission("voidtitle.admin") || p.hasPermission("title.admin")) {
            return true;
        }
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) {
            return false;
        }
        try {
            Object col = d.getClass().getMethod("getUnlockedTitles").invoke(d);
            if (col instanceof java.util.Collection<?> c) {
                for (Object item : c) {
                    if (item != null && titleId.equalsIgnoreCase(item.toString())) {
                        return true;
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    public double getBonusDamage(Player attacker) {
        return 0.0;
    }

    public double getMasteryDmg(Player p) {
        return 0.0;
    }

    public double getMasteryHp(Player p) {
        return 0.0;
    }

    public boolean hasSetXV(Player p) {
        return false;
    }

    public boolean hasTitle(Player p, String titleId) {
        if (p == null || titleId == null) {
            return false;
        }
        if (p.isOp() || p.hasPermission("voidtitle.admin") || p.hasPermission("title.admin")) {
            return true;
        }
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) {
            return false;
        }
        return titleId.equalsIgnoreCase(getEquippedId(d)) || hasUnlockedTitle(p, titleId);
    }

    public String getPlayerTag(Player p, String titleId) {
        String targetId = titleId;
        if ((targetId == null || targetId.isEmpty()) && p != null) {
            PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
            targetId = getEquippedId(d);
        }
        if (targetId == null || targetId.isEmpty()) {
            return "";
        }
        TitleDef def = plugin.getTitleRegistry().get(targetId);
        if (def == null) {
            return "";
        }
        return def.baseTag();
    }

    public void applyStats(Player p) {
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        AttributeInstance maxHpAttr = p.getAttribute(Attribute.MAX_HEALTH);
        if (maxHpAttr == null) {
            return;
        }

        maxHpAttr.setBaseValue(20.0);

        if (d == null) {
            if (p.getHealth() > maxHpAttr.getValue()) {
                p.setHealth(maxHpAttr.getValue());
            }
            refreshVisualName(p, null);
            return;
        }

        String equipped = getEquippedId(d);
        if (equipped.isEmpty()) {
            if (p.getHealth() > maxHpAttr.getValue()) {
                p.setHealth(maxHpAttr.getValue());
            }
            refreshVisualName(p, null);
            return;
        }

        TitleDef def = plugin.getTitleRegistry().get(equipped);
        if (def == null) {
            refreshVisualName(p, null);
            return;
        }

        int stars = Math.max(0, getCurrentStars(d));
        double hpBonus = getHpForTitle(equipped) + (stars * 2.0);
        double newMaxHp = 20.0 + hpBonus;

        maxHpAttr.setBaseValue(newMaxHp);
        if (p.getHealth() > newMaxHp) {
            p.setHealth(newMaxHp);
        }

        p.removePotionEffect(PotionEffectType.SPEED);
        if (equipped.equalsIgnoreCase("celestial")
                || equipped.equalsIgnoreCase("cosmic")
                || equipped.equalsIgnoreCase("nocturne_emperor")
                || equipped.equalsIgnoreCase("eclipse_monarch")) {
            p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20 * 15, 0, true, false, false));
        }

        refreshVisualName(p, def);
    }

    public void applyBuffs(Player p, String titleId) {
        if (titleId != null && !titleId.isEmpty()) {
            equip(p, titleId);
        } else {
            applyStats(p);
        }
    }

    public void clearBuffs(Player p) {
        AttributeInstance maxHpAttr = p.getAttribute(Attribute.MAX_HEALTH);
        if (maxHpAttr != null) {
            maxHpAttr.setBaseValue(20.0);
            if (p.getHealth() > 20.0) {
                p.setHealth(20.0);
            }
        }
        p.removePotionEffect(PotionEffectType.SPEED);
        refreshVisualName(p, null);
    }

    public void equip(Player p, String titleId) {
        TitleDef def = plugin.getTitleRegistry().get(titleId);
        if (def == null) {
            p.sendMessage(PREFIX + color("&cDanh hiệu không tồn tại."));
            return;
        }

        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (p.isOp() || p.hasPermission("voidtitle.admin") || p.hasPermission("title.admin")) {
            unlock(p, def.id());
        }

        // Ghi đè danh hiệu mới vào PlayerData và lưu dữ liệu ngay
        setEquippedId(d, def.id());
        savePlayerData(p, d);

        // Áp dụng lại chỉ số và cập nhật ngay tên hiển thị mới
        applyStats(p);

        double redPct = getDamageReductionPercent(p);
        double hpShown = getHpForTitle(def.id()) + (Math.max(0, getCurrentStars(d)) * 2.0);

        p.sendMessage(PREFIX + color(
                "&aĐã chuyển sang danh hiệu " + def.baseTag() + " &7(&bGiảm " + df.format(redPct)
                        + "% sát thương &8| &a+" + df.format(hpShown) + " HP &8| &7+0% Sát thương&7)"
        ));
    }

    public void unequip(Player p) {
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        setEquippedId(d, "");
        savePlayerData(p, d);
        clearBuffs(p);
        p.sendMessage(PREFIX + color("&7Đã gỡ danh hiệu và đặt lại tên & chỉ số về mặc định."));
    }

    public void unlock(Player p, String titleId) {
        TitleDef def = plugin.getTitleRegistry().get(titleId);
        if (def == null) {
            return;
        }
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        try {
            d.getClass().getMethod("unlockTitle", String.class).invoke(d, def.id());
        } catch (Exception ignored) {
        }
    }

    public void upgradeActiveTitle(Player p) {
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        String equipped = getEquippedId(d);
        if (equipped.isEmpty()) {
            p.sendMessage(PREFIX + color("&cBạn chưa đeo danh hiệu nào để nâng sao."));
            return;
        }

        int cur = Math.max(0, getCurrentStars(d));
        if (cur >= 3) {
            p.sendMessage(PREFIX + color("&eDanh hiệu này đã đạt tối đa ★★★."));
            return;
        }

        setCurrentStars(d, cur + 1);
        savePlayerData(p, d);
        applyStats(p);
        p.sendMessage(PREFIX + color("&aĐã nâng cấp danh hiệu lên &e" + (cur + 1) + "/3★&a! Giảm &b"
                + df.format(getDamageReductionPercent(p)) + "% &asát thương."));
    }

    public void craftSecretTitle(Player p) {
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        int shards = 0;
        try {
            Object val = d.getClass().getMethod("getShards").invoke(d);
            if (val instanceof Number n) {
                shards = n.intValue();
            }
        } catch (Exception ignored) {
        }

        if (shards < 50) {
            p.sendMessage(PREFIX + color("&cBạn cần 50 Mảnh Cổ Ngữ (hiện có: &e" + shards + "&c)."));
            return;
        }

        try {
            d.getClass().getMethod("setShards", int.class).invoke(d, shards - 50);
        } catch (Exception ignored) {
        }
        unlock(p, "runeforged");
        equip(p, "runeforged");
    }

    public void checkQuests(Player p) {
        Bukkit.getScheduler().runTask(plugin, () -> applyStats(p));
    }

    public int getOwnedCount(Player p) {
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) {
            return 0;
        }
        try {
            Object col = d.getClass().getMethod("getUnlockedTitles").invoke(d);
            if (col instanceof java.util.Collection<?> c) {
                return c.size();
            }
        } catch (Exception ignored) {
        }
        return 0;
    }

    /**
     * Cập nhật ngay danh hiệu hiển thị cạnh tên trên chat và tablist khi đổi danh hiệu.
     */
    private void refreshVisualName(Player p, TitleDef def) {
        if (p == null) {
            return;
        }
        if (def == null) {
            p.setDisplayName(p.getName());
            p.setPlayerListName(p.getName());
            return;
        }
        String formatted = color(def.baseTag() + " &f" + p.getName());
        p.setDisplayName(formatted);
        p.setPlayerListName(formatted);
    }

    private void savePlayerData(Player p, PlayerData d) {
        if (p == null || d == null) {
            return;
        }
        Object dm = plugin.getDataManager();
        if (dm == null) {
            return;
        }
        for (Method m : dm.getClass().getMethods()) {
            try {
                if (m.getName().toLowerCase().contains("save") && m.getParameterCount() == 1) {
                    Class<?> param = m.getParameterTypes()[0];
                    if (param.isAssignableFrom(Player.class)) {
                        m.invoke(dm, p);
                        return;
                    } else if (param.isAssignableFrom(java.util.UUID.class)) {
                        m.invoke(dm, p.getUniqueId());
                        return;
                    } else if (param.isAssignableFrom(PlayerData.class)) {
                        m.invoke(dm, d);
                        return;
                    }
                }
            } catch (Exception ignored) {
            }
        }
    }

    private double getHpForTitle(String id) {
        return switch (id.toLowerCase()) {
            case "vip" -> 14.0;
            case "mvp" -> 20.0;
            case "legendary" -> 28.0;
            case "god" -> 36.0;
            case "celestial" -> 44.0;
            case "cosmic" -> 52.0;
            case "void" -> 64.0;

            case "hunter", "digger" -> 12.0;
            case "slayer", "excavator" -> 22.0;
            case "executioner", "worldbreaker" -> 30.0;
            case "starcaller" -> 38.0;
            case "duelist" -> 40.0;
            case "bloodlust" -> 42.0;

            case "brawler" -> 24.0;
            case "wardenbane" -> 36.0;
            case "meteorlord" -> 46.0;
            case "unyielding" -> 44.0;
            case "titan" -> 56.0;
            case "sovereign" -> 60.0;
            case "abyssal" -> 66.0;

            case "runeforged" -> 70.0;
            case "nocturne_emperor" -> 95.0;
            case "eclipse_monarch" -> 120.0;
            default -> 12.0;
        };
    }

    private String getEquippedId(PlayerData d) {
        if (d == null) return "";
        for (String method : new String[]{
                "getEquippedTitle", "getActiveTitle", "getCurrentTitle", "getSelectedTitle", "getTitle", "getEquipped"
        }) {
            try {
                Object res = d.getClass().getMethod(method).invoke(d);
                if (res != null) return res.toString();
            } catch (Exception ignored) {
            }
        }
        for (String fieldName : new String[]{
                "equippedTitle", "activeTitle", "currentTitle", "selectedTitle", "title", "equipped"
        }) {
            try {
                Field f = d.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                Object res = f.get(d);
                if (res != null) return res.toString();
            } catch (Exception ignored) {
            }
        }
        return "";
    }

    private void setEquippedId(PlayerData d, String val) {
        if (d == null) return;
        for (String method : new String[]{
                "setEquippedTitle", "setActiveTitle", "setCurrentTitle", "setSelectedTitle", "setTitle", "setEquipped"
        }) {
            try {
                d.getClass().getMethod(method, String.class).invoke(d, val);
                return;
            } catch (Exception ignored) {
            }
        }
        for (String fieldName : new String[]{
                "equippedTitle", "activeTitle", "currentTitle", "selectedTitle", "title", "equipped"
        }) {
            try {
                Field f = d.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(d, val);
                return;
            } catch (Exception ignored) {
            }
        }
    }

    private int getCurrentStars(PlayerData d) {
        if (d == null) return 0;
        try {
            Object res = d.getClass().getMethod("getStars").invoke(d);
            if (res instanceof Number n) return n.intValue();
        } catch (Exception ignored) {
        }
        return 0;
    }

    private void setCurrentStars(PlayerData d, int stars) {
        if (d == null) return;
        try {
            d.getClass().getMethod("setStars", int.class).invoke(d, stars);
        } catch (Exception ignored) {
        }
    }
}
