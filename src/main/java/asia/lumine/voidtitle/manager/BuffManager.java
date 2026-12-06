package asia.lumine.voidtitle.manager;

import asia.lumine.voidtitle.VoidTitlePlugin;
import asia.lumine.voidtitle.model.PlayerData;
import asia.lumine.voidtitle.model.TitleDef;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.NodeType;
import net.luckperms.api.node.types.SuffixNode;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.DecimalFormat;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static asia.lumine.voidtitle.VoidTitlePlugin.*;

public class BuffManager {
    private static final Set<String> RANK_TITLES = Set.of(
            "vip", "mvp", "legendary", "god", "celestial", "cosmic", "void"
    );
    private static final List<String> RANK_PRIORITY = List.of(
            "void", "cosmic", "celestial", "god", "legendary", "mvp", "vip"
    );

    private final VoidTitlePlugin plugin;
    private final DecimalFormat df = new DecimalFormat("0.#");
    private final Map<UUID, String> activeTitleCache = new ConcurrentHashMap<>();

    public BuffManager(VoidTitlePlugin plugin) {
        this.plugin = plugin;
    }

    public double getDamageReductionPercent(Player victim) {
        if (victim == null) return 0.0;
        String equipped = resolveEquippedId(victim);
        if (equipped.isEmpty()) return 0.0;

        TitleDef def = plugin.getTitleRegistry().get(equipped);
        if (def == null) return 0.0;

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
            case "meteorlord", "meteor_85" -> 62.0;
            case "unyielding" -> 70.0;
            case "titan" -> 68.0;
            case "sovereign" -> 70.0;
            case "abyssal" -> 74.0;

            case "runeforged" -> 68.0;
            case "nocturne_emperor" -> 80.0;
            case "eclipse_monarch" -> 85.0;
            default -> 40.0;
        };

        PlayerData d = plugin.getDataManager().getData(victim.getUniqueId());
        int stars = getStarFor(d, equipped);
        return Math.min(88.0, baseReduction + (stars * 1.0));
    }

    public double applyDamageReduction(Player victim, double incomingDamage) {
        if (incomingDamage <= 0.0) return 0.0;
        double pct = getDamageReductionPercent(victim);
        if (pct <= 0.0) return incomingDamage;
        return Math.max(0.2, incomingDamage * (1.0 - (pct / 100.0)));
    }

    public String getCurrentRankId(Player p) {
        if (p == null) return "";

        try {
            RegisteredServiceProvider<LuckPerms> provider = Bukkit.getServicesManager().getRegistration(LuckPerms.class);
            if (provider != null) {
                LuckPerms lp = provider.getProvider();
                User user = lp.getUserManager().getUser(p.getUniqueId());
                if (user != null && user.getPrimaryGroup() != null) {
                    String primary = normalizeRankId(user.getPrimaryGroup());
                    if (RANK_TITLES.contains(primary)) {
                        return primary;
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        for (String rankId : RANK_PRIORITY) {
            if (p.hasPermission("voidtitle." + rankId) || p.hasPermission("title." + rankId)) {
                return rankId;
            }
        }
        return "";
    }

    private String normalizeRankId(String raw) {
        if (raw == null) return "";
        String lower = raw.toLowerCase();
        if ("legend".equals(lower)) return "legendary";
        return lower;
    }

    public boolean hasRankAccess(Player p, String titleId) {
        if (p == null || titleId == null || titleId.isEmpty()) return false;
        String id = normalizeRankId(titleId);
        if (!RANK_TITLES.contains(id)) return false;

        if (p.isOp() || p.hasPermission("voidtitle.admin") || p.hasPermission("title.admin")) {
            return true;
        }
        if (p.hasPermission("voidtitle." + id) || p.hasPermission("title." + id)) {
            return true;
        }
        return id.equals(getCurrentRankId(p));
    }

    public boolean canEquipTitle(Player p, String titleId) {
        if (p == null || titleId == null || titleId.isEmpty()) return false;
        if (plugin.getTitleRegistry().get(titleId) == null) return false;
        String id = titleId.toLowerCase();
        if (RANK_TITLES.contains(id)) {
            return hasRankAccess(p, id);
        }
        return hasUnlockedTitle(p, id);
    }

    public boolean hasUnlockedTitle(Player p, String titleId) {
        if (p == null || titleId == null || titleId.isEmpty()) return false;
        String id = titleId.toLowerCase();
        if (RANK_TITLES.contains(id)) {
            return hasRankAccess(p, id);
        }

        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) return false;

        Collection<String> owned = getOwnedCollection(d);
        if (owned != null) {
            for (String s : owned) {
                if (s != null && id.equalsIgnoreCase(s)) return true;
            }
        }
        Map<String, Integer> starsMap = d.getStars();
        return starsMap != null && (starsMap.containsKey(titleId) || starsMap.containsKey(id));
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
        if (p == null || titleId == null) return false;
        String id = titleId.toLowerCase();
        if (RANK_TITLES.contains(id)) {
            return hasRankAccess(p, id);
        }
        return id.equalsIgnoreCase(resolveEquippedId(p)) || hasUnlockedTitle(p, id);
    }

    public String getPlayerTag(Player p, String titleId) {
        String currentId = resolveEquippedId(p);
        String targetId = (currentId != null && !currentId.isEmpty()) ? currentId : titleId;
        if (targetId == null || targetId.isEmpty()) return "";
        TitleDef def = plugin.getTitleRegistry().get(targetId);
        return def == null ? "" : def.baseTag();
    }

    private void removeTitleHpModifier(AttributeInstance maxHpAttr) {
        if (maxHpAttr == null) return;
        NamespacedKey key = new NamespacedKey(plugin, "voidtitle_hp");
        for (AttributeModifier mod : List.copyOf(maxHpAttr.getModifiers())) {
            try {
                if (mod.getKey().equals(key)) {
                    maxHpAttr.removeModifier(mod);
                    continue;
                }
            } catch (Throwable ignored) {
            }
            if ("voidtitle_hp".equalsIgnoreCase(mod.getName())) {
                maxHpAttr.removeModifier(mod);
            }
        }
    }

    public void applyStats(Player p) {
        if (p == null) return;
        String equipped = resolveEquippedId(p);
        if (!equipped.isEmpty() && RANK_TITLES.contains(equipped) && !hasRankAccess(p, equipped)) {
            equipped = "";
            activeTitleCache.remove(p.getUniqueId());
            PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
            if (d != null) {
                d.setActiveTitle("");
                saveDataSafe(p, d);
            }
        }

        AttributeInstance maxHpAttr = p.getAttribute(Attribute.MAX_HEALTH);
        if (equipped.isEmpty()) {
            if (maxHpAttr != null) {
                removeTitleHpModifier(maxHpAttr);
                double currentMax = maxHpAttr.getValue();
                if (p.getHealth() > currentMax) {
                    p.setHealth(Math.max(1.0, currentMax));
                }
            }
            p.removePotionEffect(PotionEffectType.SPEED);
            refreshVisualName(p, null);
            return;
        }

        TitleDef def = plugin.getTitleRegistry().get(equipped);
        if (def == null) {
            refreshVisualName(p, null);
            return;
        }

        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        int stars = getStarFor(d, equipped);
        double bonusHp = getHpForTitle(equipped) + (stars * 2.0);

        if (maxHpAttr != null) {
            removeTitleHpModifier(maxHpAttr);
            if (bonusHp > 0.0) {
                NamespacedKey key = new NamespacedKey(plugin, "voidtitle_hp");
                AttributeModifier mod = new AttributeModifier(key, bonusHp, AttributeModifier.Operation.ADD_NUMBER);
                maxHpAttr.addModifier(mod);
            }
            double currentMax = maxHpAttr.getValue();
            if (p.getHealth() > currentMax) {
                p.setHealth(Math.max(1.0, currentMax));
            }
        }

        if (equipped.equalsIgnoreCase("celestial")
                || equipped.equalsIgnoreCase("cosmic")
                || equipped.equalsIgnoreCase("nocturne_emperor")
                || equipped.equalsIgnoreCase("eclipse_monarch")) {
            if (!p.hasPotionEffect(PotionEffectType.SPEED)) {
                p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20 * 30, 0, true, false, false));
            }
        } else {
            p.removePotionEffect(PotionEffectType.SPEED);
        }

        refreshVisualName(p, def);
    }

    public void applyBuffs(Player p, String titleId) {
        if (p == null) return;
        if (titleId != null && !titleId.isEmpty()) {
            String id = titleId.toLowerCase();
            activeTitleCache.put(p.getUniqueId(), id);
            PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
            if (d != null) {
                d.setActiveTitle(id);
                saveDataSafe(p, d);
            }
        }
        applyStats(p);
    }

    public void clearBuffs(Player p) {
        if (p == null) return;
        activeTitleCache.remove(p.getUniqueId());
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d != null) {
            d.setActiveTitle("");
            saveDataSafe(p, d);
        }

        AttributeInstance maxHpAttr = p.getAttribute(Attribute.MAX_HEALTH);
        if (maxHpAttr != null) {
            removeTitleHpModifier(maxHpAttr);
            double currentMax = maxHpAttr.getValue();
            if (p.getHealth() > currentMax) {
                p.setHealth(Math.max(1.0, currentMax));
            }
        }
        p.removePotionEffect(PotionEffectType.SPEED);
        refreshVisualName(p, null);
        syncLuckPermsSuffix(p, null);
    }

    public void equip(Player p, String titleId) {
        if (p == null) return;
        TitleDef def = plugin.getTitleRegistry().get(titleId);
        if (def == null) {
            p.sendMessage(PREFIX + color("&cDanh hiệu không tồn tại."));
            return;
        }

        String newId = def.id().toLowerCase();
        if (!canEquipTitle(p, newId)) {
            if (RANK_TITLES.contains(newId)) {
                p.sendMessage(PREFIX + color("&cBạn đang không ở rank " + def.baseTag() + " &cnên không thể dùng danh hiệu này!"));
            } else {
                p.sendMessage(PREFIX + color("&cBạn chưa sở hữu danh hiệu " + def.baseTag() + "&c!"));
            }
            return;
        }

        if (!RANK_TITLES.contains(newId) && (p.isOp() || p.hasPermission("voidtitle.admin") || p.hasPermission("title.admin"))) {
            unlock(p, newId);
        }

        activeTitleCache.put(p.getUniqueId(), newId);
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d != null) {
            d.setActiveTitle(newId);
            saveDataSafe(p, d);
        }

        applyStats(p);
        syncLuckPermsSuffix(p, def);

        double redPct = getDamageReductionPercent(p);
        int stars = getStarFor(d, newId);
        double hpShown = getHpForTitle(newId) + (stars * 2.0);

        p.sendMessage(PREFIX + color(
                "&aĐã chuyển sang danh hiệu " + def.baseTag() + " &7(&bGiảm " + df.format(redPct)
                        + "% sát thương &8| &a+" + df.format(hpShown) + " HP &8| &7+0% Sát thương&7)"
        ));
    }

    public void unequip(Player p) {
        if (p == null) return;
        clearBuffs(p);
        p.sendMessage(PREFIX + color("&7Đã gỡ danh hiệu và đặt lại tên & chỉ số về mặc định."));
    }

    public void onPlayerJoin(Player p) {
        if (p == null) return;
        activeTitleCache.remove(p.getUniqueId());
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!p.isOnline()) return;
            checkQuests(p);
            applyStats(p);
            String equipped = resolveEquippedId(p);
            if (!equipped.isEmpty()) {
                TitleDef def = plugin.getTitleRegistry().get(equipped);
                if (def != null) syncLuckPermsSuffix(p, def);
            }
        }, 20L);
    }

    public void onPlayerQuit(Player p) {
        if (p == null) return;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d != null) saveDataSafe(p, d);
        activeTitleCache.remove(p.getUniqueId());
    }

    private void syncLuckPermsSuffix(Player p, TitleDef def) {
        if (p == null) return;
        try {
            RegisteredServiceProvider<LuckPerms> provider = Bukkit.getServicesManager().getRegistration(LuckPerms.class);
            if (provider != null) {
                LuckPerms lp = provider.getProvider();
                User user = lp.getUserManager().getUser(p.getUniqueId());
                if (user != null) {
                    user.data().clear(NodeType.SUFFIX.predicate());
                    if (def != null && def.baseTag() != null && !def.baseTag().isEmpty()) {
                        String suffixText = "[" + def.baseTag() + "]";
                        user.data().add(SuffixNode.builder(suffixText, 100).build());
                    }
                    lp.getUserManager().saveUser(user);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public void unlock(Player p, String titleId) {
        if (p == null) return;
        TitleDef def = plugin.getTitleRegistry().get(titleId);
        if (def == null) return;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) return;

        Collection<String> owned = getOwnedCollection(d);
        if (owned != null && !owned.contains(def.id())) {
            owned.add(def.id());
        }
        Map<String, Integer> starsMap = d.getStars();
        if (starsMap != null) {
            starsMap.putIfAbsent(def.id(), 0);
        }
        saveDataSafe(p, d);
    }

    public void upgradeActiveTitle(Player p) {
        if (p == null) return;
        String equipped = resolveEquippedId(p);
        if (equipped.isEmpty()) {
            p.sendMessage(PREFIX + color("&cBạn chưa đeo danh hiệu nào để nâng sao."));
            return;
        }

        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) return;
        int cur = getStarFor(d, equipped);
        if (cur >= 3) {
            p.sendMessage(PREFIX + color("&eDanh hiệu này đã đạt tối đa ★★★."));
            return;
        }

        Map<String, Integer> starsMap = d.getStars();
        if (starsMap != null) {
            starsMap.put(equipped, cur + 1);
        }
        saveDataSafe(p, d);
        applyStats(p);
        p.sendMessage(PREFIX + color("&aĐã nâng cấp danh hiệu lên &e" + (cur + 1) + "/3★&a! Giảm &b"
                + df.format(getDamageReductionPercent(p)) + "% &asát thương."));
    }

    public void craftSecretTitle(Player p) {
        if (p == null) return;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) return;
        int shards = d.getShards();
        if (shards < 50) {
            p.sendMessage(PREFIX + color("&cBạn cần 50 Mảnh Cổ Ngữ (hiện có: &e" + shards + "&c)."));
            return;
        }

        d.setShards(shards - 50);
        unlock(p, "runeforged");
        equip(p, "runeforged");
    }

    public void checkQuests(Player p) {
        if (p == null) return;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) return;

        Collection<String> owned = getOwnedCollection(d);
        if (owned != null) {
            owned.removeIf(id -> id != null && RANK_TITLES.contains(id.toLowerCase()));
        }

        String currentRank = getCurrentRankId(p);
        if (!currentRank.isEmpty() && hasRankAccess(p, currentRank)) {
            unlock(p, currentRank);
        }

        int beforeSize = owned == null ? 0 : owned.size();

        if (d.getKills() >= 10) unlock(p, "hunter");
        if (d.getKills() >= 50) unlock(p, "slayer");
        if (d.getKills() >= 150) unlock(p, "executioner");
        if (d.getBlocks() >= 500) unlock(p, "digger");
        if (d.getBlocks() >= 2500) unlock(p, "excavator");
        if (d.getBlocks() >= 10000) unlock(p, "worldbreaker");
        if (d.getMeteors() >= 25) unlock(p, "starcaller");
        if (d.getMeteors() >= 85) {
            unlock(p, "meteorlord");
            unlock(p, "meteor_85");
        }
        if (d.getTotems() >= 10) unlock(p, "unyielding");

        int afterSize = owned == null ? 0 : owned.size();
        if (afterSize > beforeSize) {
            saveDataSafe(p, d);
        }
    }

    public int getOwnedCount(Player p) {
        if (p == null) return 0;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) return 0;
        Collection<String> owned = getOwnedCollection(d);
        if (owned != null) return owned.size();
        Map<String, Integer> starsMap = d.getStars();
        return starsMap == null ? 0 : starsMap.size();
    }

    private int getStarFor(PlayerData d, String titleId) {
        if (d == null || titleId == null) return 0;
        Map<String, Integer> map = d.getStars();
        if (map == null) return 0;
        Integer val = map.get(titleId);
        if (val == null) val = map.get(titleId.toLowerCase());
        return val == null ? 0 : Math.max(0, val);
    }

    @SuppressWarnings("unchecked")
    private Collection<String> getOwnedCollection(PlayerData d) {
        if (d == null) return null;
        for (Field f : d.getClass().getDeclaredFields()) {
            if (Collection.class.isAssignableFrom(f.getType())) {
                try {
                    f.setAccessible(true);
                    Object obj = f.get(d);
                    if (obj instanceof Collection<?> c) {
                        return (Collection<String>) c;
                    }
                } catch (Exception ignored) {
                }
            }
        }
        return null;
    }

    private void saveDataSafe(Player p, PlayerData d) {
        Object dm = plugin.getDataManager();
        if (dm == null) return;
        for (Method m : dm.getClass().getMethods()) {
            if (!m.getName().toLowerCase().contains("save")) continue;
            try {
                int count = m.getParameterCount();
                Class<?>[] pts = m.getParameterTypes();
                if (count == 1) {
                    if (pts[0].isAssignableFrom(Player.class) && p != null) {
                        m.invoke(dm, p);
                        return;
                    } else if (pts[0].isAssignableFrom(PlayerData.class) && d != null) {
                        m.invoke(dm, d);
                        return;
                    } else if (pts[0].isAssignableFrom(UUID.class) && p != null) {
                        m.invoke(dm, p.getUniqueId());
                        return;
                    }
                } else if (count == 2 && p != null && d != null) {
                    if (pts[0].isAssignableFrom(UUID.class) && pts[1].isAssignableFrom(PlayerData.class)) {
                        m.invoke(dm, p.getUniqueId(), d);
                        return;
                    } else if (pts[0].isAssignableFrom(Player.class) && pts[1].isAssignableFrom(PlayerData.class)) {
                        m.invoke(dm, p, d);
                        return;
                    }
                }
            } catch (Exception ignored) {
            }
        }
        for (Method m : dm.getClass().getMethods()) {
            if (m.getName().toLowerCase().contains("save") && m.getParameterCount() == 0) {
                try {
                    m.invoke(dm);
                    return;
                } catch (Exception ignored) {
                }
            }
        }
    }

    private String resolveEquippedId(Player p) {
        if (p == null) return "";
        String cached = activeTitleCache.get(p.getUniqueId());
        if (cached != null) return cached;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null || d.getActiveTitle() == null) return "";
        String fromData = d.getActiveTitle().toLowerCase();
        if (!fromData.isEmpty()) activeTitleCache.put(p.getUniqueId(), fromData);
        return fromData;
    }

    private void refreshVisualName(Player p, TitleDef def) {
        if (p == null) return;
        String target = (def == null) ? p.getName() : color(def.baseTag() + " &f" + p.getName());
        if (!target.equals(p.getDisplayName())) p.setDisplayName(target);
        if (!target.equals(p.getPlayerListName())) p.setPlayerListName(target);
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
            case "meteorlord", "meteor_85" -> 46.0;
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
}
