package asia.lumine.voidtitle.manager;

import asia.lumine.voidtitle.VoidTitlePlugin;
import asia.lumine.voidtitle.model.PlayerData;
import asia.lumine.voidtitle.model.TitleDef;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.model.group.Group;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.NodeType;
import net.luckperms.api.node.types.SuffixNode;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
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
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static asia.lumine.voidtitle.VoidTitlePlugin.PREFIX;

public class BuffManager {

    public enum ReqType { RANK, KILLS, BLOCKS, METEORS, TOTEMS, SHARDS_CRAFT, SPECIAL }

    public record TitleMeta(
            String id, String tag, String displayName, Material icon,
            double hp, double dr, boolean speed, ReqType reqType, int reqAmount, String reqText
    ) {}

    private static final Pattern HEX_BRACKET = Pattern.compile("<#([A-Fa-f0-9]{6})>");
    private static final Pattern HEX_AMP = Pattern.compile("&#([A-Fa-f0-9]{6})");
    private static final long SAVE_COOLDOWN_MS = 5000L;
    private static final double MIN_DAMAGE = 0.2;
    private static final double MAX_DR_PERCENT = 88.0;

    private static final Set<String> RANK_TITLES = Set.of("vip", "mvp", "legendary", "god", "celestial", "cosmic", "void");
    private static final List<String> RANK_PRIORITY = List.of("void", "cosmic", "celestial", "god", "legendary", "mvp", "vip");

    public static final List<TitleMeta> CATALOG = List.of(
            // 7 Rank
            new TitleMeta("vip", "&#F9CA24&l『 &#FFE066&lᴠɪᴘ &#F9CA24&l』", "&#FFE066&lᴠɪᴘ", Material.GOLD_INGOT, 14, 40, false, ReqType.RANK, 0, "Sở hữu Rank VIP"),
            new TitleMeta("mvp", "&#22A6B3&l『 &#7ED6DF&lᴍᴠᴘ &#22A6B3&l』", "&#7ED6DF&lᴍᴠᴘ", Material.DIAMOND, 20, 45, false, ReqType.RANK, 0, "Sở hữu Rank MVP"),
            new TitleMeta("legendary", "&#F0932B&l『 &#FFBE76&lʟᴇɢᴇɴᴅ &#F0932B&l』", "&#FFBE76&lʟᴇɢᴇɴᴅ", Material.BLAZE_POWDER, 28, 50, false, ReqType.RANK, 0, "Sở hữu Rank LEGEND"),
            new TitleMeta("god", "&#EB4D4B&l『 &#FF7979&lɢᴏᴅ &#EB4D4B&l』", "&#FF7979&lɢᴏᴅ", Material.NETHERITE_SWORD, 36, 55, false, ReqType.RANK, 0, "Sở hữu Rank GOD"),
            new TitleMeta("celestial", "&#00CEC9&l『 &#81ECEC&lᴄᴇʟᴇѕᴛɪᴀʟ &#00CEC9&l』", "&#81ECEC&lᴄᴇʟᴇѕᴛɪᴀʟ", Material.BEACON, 44, 60, true, ReqType.RANK, 0, "Sở hữu Rank CELESTIAL"),
            new TitleMeta("cosmic", "&#E26021&l『 &#FF9F43&lᴄᴏѕᴍɪᴄ &#E26021&l』", "&#FF9F43&lᴄᴏѕᴍɪᴄ", Material.DRAGON_EGG, 52, 66, true, ReqType.RANK, 0, "Sở hữu Rank COSMIC"),
            new TitleMeta("void", "&#9B59B6&l『 &#D980FA&lᴠᴏɪᴅ &#E056FD✦ &#9B59B6&l』", "&#D980FA&lᴠᴏɪᴅ &d✦", Material.DRAGON_HEAD, 64, 72, false, ReqType.RANK, 0, "Sở hữu Rank VOID"),
            // 7 Dễ cày
            new TitleMeta("rookie", "&#7BED9F&l『 &#2ED573ᴋʜᴏɪ ɴɢʜɪᴇᴘ &#7BED9F&l』", "&#2ED573&lᴋʜᴏɪ ɴɢʜɪᴇᴘ", Material.WOODEN_PICKAXE, 6, 24, false, ReqType.BLOCKS, 100, "Đào 100 Block"),
            new TitleMeta("novice_miner", "&#70A1FF&l『 &#1E90FFᴛʜᴏ ᴍᴏ &#70A1FF&l』", "&#1E90FF&lᴛʜᴏ ᴍᴏ", Material.IRON_PICKAXE, 8, 30, false, ReqType.BLOCKS, 250, "Đào 250 Block"),
            new TitleMeta("firstblood", "&#FF9F43&l『 &#FF5252ᴋʜᴀɪ ᴅᴀᴏ &#FF9F43&l』", "&#FF5252&lᴋʜᴀɪ ᴅᴀᴏ", Material.STONE_SWORD, 8, 28, false, ReqType.KILLS, 1, "Hạ gục 1 người chơi"),
            new TitleMeta("fighter", "&#FF6B81&l『 &#FF4757ᴄʜɪᴇɴ ʙɪɴʜ &#FF6B81&l』", "&#FF4757&lᴄʜɪᴇɴ ʙɪɴʜ", Material.IRON_SWORD, 10, 34, false, ReqType.KILLS, 5, "Hạ gục 5 người chơi"),
            new TitleMeta("survivor", "&#FFEAA7&l『 &#FDCB6Eʙᴀᴛ ᴋʜᴜᴀᴛ &#FFEAA7&l』", "&#FDCB6E&lʙᴀᴛ ᴋʜᴜᴀᴛ", Material.TOTEM_OF_UNDYING, 12, 36, false, ReqType.TOTEMS, 1, "Sử dụng 1 Totem"),
            new TitleMeta("stargazer", "&#A29BFE&l『 &#6C5CE7ᴛɪɴʜ ᴠᴀɴ &#A29BFE&l』", "&#A29BFE&lᴛɪɴʜ ᴠᴀɴ", Material.FIREWORK_STAR, 16, 40, false, ReqType.METEORS, 5, "Đào 5 Thiên Thạch"),
            new TitleMeta("resilient", "&#FFD32A&l『 &#FFA801ᴋɪᴇɴ ᴄᴜᴏɴɢ &#FFD32A&l』", "&#FFD32A&lᴋɪᴇɴ ᴄᴜᴏɴɢ", Material.SHIELD, 24, 52, false, ReqType.TOTEMS, 5, "Sử dụng 5 Totem"),
            // 7 Trung cấp
            new TitleMeta("digger", "&#55EFC4&l『 &#00B894ᴅᴀᴏ ᴠᴀɴɢ &#55EFC4&l』", "&#00B894&lᴅᴀᴏ ᴠᴀɴɢ", Material.GOLDEN_PICKAXE, 12, 40, false, ReqType.BLOCKS, 500, "Đào 500 Block"),
            new TitleMeta("excavator", "&#0984E3&l『 &#74B9FFᴘʜᴀ ɴᴜɪ &#0984E3&l』", "&#74B9FF&lᴘʜᴀ ɴᴜɪ", Material.DIAMOND_PICKAXE, 22, 46, false, ReqType.BLOCKS, 2500, "Đào 2,500 Block"),
            new TitleMeta("worldbreaker", "&#00B894&l『 &#FFEAA7ᴅɪᴇᴛ ᴛʜᴇ &#00B894&l』", "&#00B894&lᴅɪᴇᴛ ᴛʜᴇ", Material.NETHERITE_PICKAXE, 30, 52, false, ReqType.BLOCKS, 10000, "Đào 10,000 Block"),
            new TitleMeta("hunter", "&#E17055&l『 &#FAB1A0ᴛʜᴏ ѕᴀɴ &#E17055&l』", "&#E17055&lᴛʜᴏ ѕᴀɴ", Material.CROSSBOW, 12, 40, false, ReqType.KILLS, 10, "Hạ gục 10 người chơi"),
            new TitleMeta("slayer", "&#D63031&l『 &#FF7675ѕᴀᴛ ᴛʜᴀɴ &#D63031&l』", "&#FF7675&lѕᴀᴛ ᴛʜᴀɴ", Material.DIAMOND_SWORD, 22, 46, false, ReqType.KILLS, 50, "Hạ gục 50 người chơi"),
            new TitleMeta("executioner", "&#C0392B&l『 &#FF4757ᴅᴏ ᴛᴇ &#C0392B&l』", "&#FF4757&lᴅᴏ ᴛᴇ", Material.NETHERITE_AXE, 30, 52, false, ReqType.KILLS, 150, "Hạ gục 150 người chơi"),
            new TitleMeta("unyielding", "&#FDCB6E&l『 &#E17055ʙᴀᴛ ᴛᴜ &#FDCB6E&l』", "&#FDCB6E&lʙᴀᴛ ᴛᴜ", Material.GOLDEN_APPLE, 44, 70, false, ReqType.TOTEMS, 10, "Sử dụng 10 Totem"),
            // 5 Danh hiệu gốc khôi phục
            new TitleMeta("brawler", "&#E67E22&l『 &#F39C12ᴠᴏ ѕɪ &#E67E22&l』", "&#F39C12&lᴠᴏ ѕɪ", Material.IRON_AXE, 24, 50, false, ReqType.SPECIAL, 0, "Nhiệm vụ đặc biệt"),
            new TitleMeta("wardenbane", "&#16A085&l『 &#48C9B0ᴅɪᴇᴛ ᴡᴀʀᴅᴇɴ &#16A085&l』", "&#48C9B0&lᴅɪᴇᴛ ᴡᴀʀᴅᴇɴ", Material.SCULK_CATALYST, 36, 58, false, ReqType.SPECIAL, 0, "Nhiệm vụ đặc biệt"),
            new TitleMeta("duelist", "&#3498DB&l『 &#85C1E9ǫᴜʏᴇᴛ ᴅᴀᴜ &#3498DB&l』", "&#85C1E9&lǫᴜʏᴇᴛ ᴅᴀᴜ", Material.TRIDENT, 40, 58, false, ReqType.SPECIAL, 0, "Nhiệm vụ đặc biệt"),
            new TitleMeta("sovereign", "&#F1C40F&l『 &#FFEAA7ᴅᴇ ᴠᴜᴏɴɢ &#F1C40F&l』", "&#FFEAA7&lᴅᴇ ᴠᴜᴏɴɢ", Material.NETHERITE_HELMET, 60, 70, false, ReqType.SPECIAL, 0, "Danh hiệu Cao Quý"),
            new TitleMeta("abyssal", "&#4A235A&l『 &#AF7AC5ᴠᴜᴄ ᴛʜᴀᴍ &#4A235A&l』", "&#AF7AC5&lᴠᴜᴄ ᴛʜᴀᴍ", Material.OBSIDIAN, 66, 74, false, ReqType.SPECIAL, 0, "Danh hiệu Vực Thẳm"),
            // 7 Cao cấp & Cổ ngữ
            new TitleMeta("bloodlust", "&#B33939&l『 &#FF5252ʜᴜʏᴇᴛ ᴍᴀ &#B33939&l』", "&#FF5252&lʜᴜʏᴇᴛ ᴍᴀ", Material.WITHER_ROSE, 42, 60, false, ReqType.KILLS, 250, "Hạ gục 250 người chơi"),
            new TitleMeta("starcaller", "&#6C5CE7&l『 &#A29BFEᴛʀɪᴇᴜ ᴛɪɴʜ &#6C5CE7&l』", "&#A29BFE&lᴛʀɪᴇᴜ ᴛɪɴʜ", Material.ENDER_PEARL, 38, 58, false, ReqType.METEORS, 25, "Đào 25 Thiên Thạch"),
            new TitleMeta("meteorlord", "&#E26021&l『 &#FDCB6Eᴛʜɪᴇɴ ᴛʜᴀᴄʜ &#E26021&l』", "&#FDCB6E&lᴛʜɪᴇɴ ᴛʜᴀᴄʜ", Material.MAGMA_CREAM, 46, 62, false, ReqType.METEORS, 85, "Đào 85 Thiên Thạch"),
            new TitleMeta("runeforged", "&#8E44AD&l『 &#F368E0ᴄᴏ ɴɢᴜ &#8E44AD&l』", "&#F368E0&lᴄᴏ ɴɢᴜ", Material.ECHO_SHARD, 70, 68, false, ReqType.SHARDS_CRAFT, 50, "Chế tạo bằng 50 Mảnh Cổ Ngữ"),
            new TitleMeta("titan", "&#E67E22&l『 &#F1C40Fᴄᴜ ᴛʜᴀɴ &#E67E22&l』", "&#F1C40F&lᴄᴜ ᴛʜᴀɴ", Material.ENCHANTED_GOLDEN_APPLE, 56, 68, false, ReqType.TOTEMS, 25, "Sử dụng 25 Totem"),
            new TitleMeta("nocturne_emperor", "&#5F27CD&l『 &#C56CF0ᴅᴀ ᴅᴇ &#5F27CD&l』", "&#C56CF0&lᴅᴀ ᴅᴇ", Material.CHORUS_FRUIT, 95, 80, true, ReqType.SPECIAL, 0, "Danh hiệu Độc Quyền / Admin"),
            new TitleMeta("eclipse_monarch", "&#FF5252&l『 &#FFB142ɴʜᴀᴛ ᴛʜᴜᴄ &#FF5252&l』", "&#FFB142&lɴʜᴀᴛ ᴛʜᴜᴄ", Material.NETHER_STAR, 120, 85, true, ReqType.SPECIAL, 0, "Danh hiệu Tối Thượng / Admin")
    );

    private static final Map<String, TitleMeta> META_MAP = new LinkedHashMap<>();
    static {
        for (TitleMeta meta : CATALOG) META_MAP.put(meta.id(), meta);
    }

    private final VoidTitlePlugin plugin;
    private final NamespacedKey hpModifierKey;
    private final DecimalFormat df = new DecimalFormat("0.#");
    private final Map<UUID, String> activeTitleCache = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastSaveMillis = new ConcurrentHashMap<>();
    private final Set<UUID> speedAppliedByTitle = ConcurrentHashMap.newKeySet();

    private volatile LuckPerms cachedLuckPerms;
    private volatile Field cachedOwnedField;
    private volatile boolean ownedFieldResolved = false;
    private volatile Method cachedSaveMethod;
    private volatile int cachedSaveMode = 0;

    public BuffManager(VoidTitlePlugin plugin) {
        this.plugin = plugin;
        this.hpModifierKey = new NamespacedKey(plugin, "voidtitle_hp");
    }

    public static String colorHex(String input) {
        if (input == null || input.isEmpty()) return "";
        String s = replaceHex(input, HEX_BRACKET);
        s = replaceHex(s, HEX_AMP);
        return ChatColor.translateAlternateColorCodes('&', s);
    }

    private static String replaceHex(String input, Pattern pattern) {
        Matcher m = pattern.matcher(input);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            m.appendReplacement(sb, Matcher.quoteReplacement(ChatColor.of("#" + m.group(1)).toString()));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    public static String normalizeId(String raw) {
        if (raw == null) return "";
        String lower = raw.toLowerCase(Locale.ROOT).trim();
        if ("legend".equals(lower)) return "legendary";
        if ("meteor_85".equals(lower)) return "meteorlord";
        return lower;
    }

    public List<TitleMeta> getCatalog() { return CATALOG; }
    public TitleMeta getMeta(String id) { return META_MAP.get(normalizeId(id)); }

    private TitleDef getRegistryDef(String normId) {
        TitleDef def = plugin.getTitleRegistry().get(normId);
        if (def != null) return def;
        if ("legendary".equals(normId)) return plugin.getTitleRegistry().get("legend");
        if ("meteorlord".equals(normId)) return plugin.getTitleRegistry().get("meteor_85");
        return null;
    }

    private String resolvePrettyTag(String normId) {
        TitleMeta meta = getMeta(normId);
        if (meta != null) return colorHex(meta.tag());
        TitleDef def = getRegistryDef(normId);
        return (def == null || def.baseTag() == null) ? "" : colorHex(def.baseTag());
    }

    private double getBaseHp(String normId) {
        TitleMeta meta = getMeta(normId);
        return meta != null ? meta.hp() : 12.0;
    }

    private double getBaseDr(String normId) {
        TitleMeta meta = getMeta(normId);
        return meta != null ? meta.dr() : 40.0;
    }

    public boolean hasSpeed(String titleId) {
        TitleMeta meta = getMeta(titleId);
        return meta != null && meta.speed();
    }

    public double getHpBonus(Player p, String titleId) {
        String id = normalizeId(titleId);
        PlayerData d = p == null ? null : plugin.getDataManager().getData(p.getUniqueId());
        return getBaseHp(id) + (getStarFor(d, id) * 2.0);
    }

    public int getProgress(PlayerData d, TitleMeta meta) {
        if (d == null || meta == null) return 0;
        return switch (meta.reqType()) {
            case KILLS -> d.getKills();
            case BLOCKS -> d.getBlocks();
            case METEORS -> d.getMeteors();
            case TOTEMS -> d.getTotems();
            case SHARDS_CRAFT -> d.getShards();
            default -> 0;
        };
    }

    public boolean meetsRequirement(PlayerData d, String titleId) {
        if (d == null || titleId == null) return false;
        TitleMeta meta = getMeta(titleId);
        if (meta == null) return false;
        return switch (meta.reqType()) {
            case KILLS -> d.getKills() >= meta.reqAmount();
            case BLOCKS -> d.getBlocks() >= meta.reqAmount();
            case METEORS -> d.getMeteors() >= meta.reqAmount();
            case TOTEMS -> d.getTotems() >= meta.reqAmount();
            case RANK, SHARDS_CRAFT, SPECIAL -> false;
        };
    }

    public double getDamageReductionPercent(Player victim) {
        if (victim == null) return 0.0;
        String equipped = resolveEquippedId(victim);
        if (equipped.isEmpty() || (getMeta(equipped) == null && getRegistryDef(equipped) == null)) return 0.0;
        PlayerData d = plugin.getDataManager().getData(victim.getUniqueId());
        return Math.min(MAX_DR_PERCENT, getBaseDr(equipped) + getStarFor(d, equipped));
    }

    public double applyDamageReduction(Player victim, double incomingDamage) {
        if (incomingDamage <= 0.0) return 0.0;
        double pct = getDamageReductionPercent(victim);
        return pct <= 0.0 ? incomingDamage : Math.max(MIN_DAMAGE, incomingDamage * (1.0 - (pct / 100.0)));
    }

    public double getBonusDamage(Player attacker) { return 0.0; }
    public double getMasteryDmg(Player p) { return 0.0; }
    public double getMasteryHp(Player p) { return 0.0; }
    public boolean hasSetXV(Player p) { return false; }

    private LuckPerms getLuckPerms() {
        if (cachedLuckPerms != null) return cachedLuckPerms;
        try {
            RegisteredServiceProvider<LuckPerms> provider = Bukkit.getServicesManager().getRegistration(LuckPerms.class);
            if (provider != null) cachedLuckPerms = provider.getProvider();
        } catch (Throwable ignored) {}
        return cachedLuckPerms;
    }

    private User getLuckPermsUser(Player p) {
        LuckPerms lp = getLuckPerms();
        if (lp == null || p == null) return null;
        try {
            return lp.getUserManager().getUser(p.getUniqueId());
        } catch (Throwable ignored) {
            return null;
        }
    }

    private boolean isAdmin(Player p) {
        return p != null && (p.isOp() || p.hasPermission("voidtitle.admin") || p.hasPermission("title.admin"));
    }

    private boolean hasRankAccessDirect(Player p, String normId) {
        if (p.hasPermission("voidtitle." + normId) || p.hasPermission("title." + normId) || p.hasPermission("group." + normId)) return true;
        if ("legendary".equals(normId) && (p.hasPermission("group.legend") || p.hasPermission("voidtitle.legend") || p.hasPermission("title.legend"))) return true;
        User user = getLuckPermsUser(p);
        if (user != null) {
            if (normId.equals(normalizeId(user.getPrimaryGroup()))) return true;
            for (Group g : user.getInheritedGroups(user.getQueryOptions())) {
                if (normId.equals(normalizeId(g.getName()))) return true;
            }
        }
        return false;
    }

    public String getCurrentRankId(Player p) {
        if (p == null) return "";
        for (String r : RANK_PRIORITY) {
            if (hasRankAccessDirect(p, r)) return r;
        }
        return "";
    }

    public boolean hasRankAccess(Player p, String titleId) {
        if (p == null || titleId == null || titleId.isEmpty()) return false;
        String id = normalizeId(titleId);
        return RANK_TITLES.contains(id) && (isAdmin(p) || hasRankAccessDirect(p, id));
    }

    private void syncLuckPermsSuffix(Player p, String coloredTag) {
        LuckPerms lp = getLuckPerms();
        if (lp == null || p == null) return;
        try {
            User user = lp.getUserManager().getUser(p.getUniqueId());
            if (user == null) return;
            user.data().clear(NodeType.SUFFIX.predicate());
            if (coloredTag != null && !coloredTag.isEmpty()) {
                user.data().add(SuffixNode.builder(" " + coloredTag, 100).build());
            }
            lp.getUserManager().saveUser(user);
        } catch (Throwable ignored) {}
    }

    public boolean canEquipTitle(Player p, String titleId) {
        if (p == null || titleId == null || titleId.isEmpty()) return false;
        String id = normalizeId(titleId);
        if (getMeta(id) == null && getRegistryDef(id) == null) return false;
        if (RANK_TITLES.contains(id)) return hasRankAccess(p, id);
        return isAdmin(p) || hasUnlockedTitle(p, id);
    }

    public boolean hasUnlockedTitle(Player p, String titleId) {
        if (p == null || titleId == null || titleId.isEmpty()) return false;
        String id = normalizeId(titleId);
        if (RANK_TITLES.contains(id)) return hasRankAccess(p, id);
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) return false;
        if (meetsRequirement(d, id)) return true;
        if (collectionContainsNormalized(getOwnedCollection(d), id)) return true;
        Map<String, Integer> starsMap = d.getStars();
        if (starsMap != null) {
            for (String k : starsMap.keySet()) {
                if (k != null && id.equals(normalizeId(k))) return true;
            }
        }
        return false;
    }

    public boolean hasTitle(Player p, String titleId) {
        if (p == null || titleId == null) return false;
        String id = normalizeId(titleId);
        if (RANK_TITLES.contains(id)) return hasRankAccess(p, id);
        return id.equals(resolveEquippedId(p)) || hasUnlockedTitle(p, id);
    }

    public String getPlayerTag(Player p, String titleId) {
        String cur = resolveEquippedId(p);
        String target = !cur.isEmpty() ? cur : normalizeId(titleId);
        return target.isEmpty() ? "" : resolvePrettyTag(target);
    }

    @SuppressWarnings("deprecation")
    private boolean isTitleHpModifier(AttributeModifier mod) {
        try { if (hpModifierKey.equals(mod.getKey())) return true; } catch (Throwable ignored) {}
        try { return "voidtitle_hp".equalsIgnoreCase(mod.getName()); } catch (Throwable ignored) { return false; }
    }

    private void syncHpModifier(Player p, double bonusHp) {
        AttributeInstance attr = p.getAttribute(Attribute.MAX_HEALTH);
        if (attr == null) return;
        int matchCount = 0;
        double currentBonus = 0.0;
        for (AttributeModifier mod : attr.getModifiers()) {
            if (isTitleHpModifier(mod)) {
                matchCount++;
                currentBonus = mod.getAmount();
            }
        }
        boolean needsUpdate = (bonusHp <= 0.0 && matchCount > 0)
                || (bonusHp > 0.0 && (matchCount != 1 || Math.abs(currentBonus - bonusHp) > 0.001));
        if (needsUpdate) {
            if (matchCount > 0) {
                List<AttributeModifier> rem = new ArrayList<>(matchCount);
                for (AttributeModifier mod : attr.getModifiers()) {
                    if (isTitleHpModifier(mod)) rem.add(mod);
                }
                for (AttributeModifier mod : rem) attr.removeModifier(mod);
            }
            if (bonusHp > 0.0) {
                attr.addModifier(new AttributeModifier(hpModifierKey, bonusHp, AttributeModifier.Operation.ADD_NUMBER));
            }
        }
        double maxVal = attr.getValue();
        if (p.getHealth() > maxVal) p.setHealth(Math.max(1.0, maxVal));
    }

    private void syncSpeedEffect(Player p, boolean enable) {
        UUID uuid = p.getUniqueId();
        if (enable) {
            PotionEffect cur = p.getPotionEffect(PotionEffectType.SPEED);
            if (cur == null) {
                p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20 * 30, 0, true, false, false));
                speedAppliedByTitle.add(uuid);
            } else if (cur.getAmplifier() == 0 && speedAppliedByTitle.contains(uuid) && cur.getDuration() < 100) {
                p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20 * 30, 0, true, false, false));
            }
        } else if (speedAppliedByTitle.remove(uuid)) {
            PotionEffect cur = p.getPotionEffect(PotionEffectType.SPEED);
            if (cur != null && cur.getAmplifier() == 0) p.removePotionEffect(PotionEffectType.SPEED);
        }
    }

    private void refreshVisualName(Player p, String coloredTag) {
        if (p == null) return;
        String target = (coloredTag == null || coloredTag.isEmpty())
                ? p.getName()
                : coloredTag + colorHex(" &f") + p.getName();
        if (!target.equals(p.getDisplayName())) p.setDisplayName(target);
        if (!target.equals(p.getPlayerListName())) p.setPlayerListName(target);
    }

    public void applyStats(Player p) {
        if (p == null) return;
        String equipped = resolveEquippedId(p);
        if (!equipped.isEmpty() && RANK_TITLES.contains(equipped) && getLuckPermsUser(p) != null && !hasRankAccess(p, equipped)) {
            equipped = "";
            activeTitleCache.put(p.getUniqueId(), "");
            PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
            if (d != null) {
                d.setActiveTitle("");
                saveDataSafe(p, d, false);
            }
        }
        String tag = equipped.isEmpty() ? "" : resolvePrettyTag(equipped);
        if (tag.isEmpty()) {
            syncHpModifier(p, 0.0);
            syncSpeedEffect(p, false);
            refreshVisualName(p, "");
            return;
        }
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        double bonusHp = getBaseHp(equipped) + (getStarFor(d, equipped) * 2.0);
        syncHpModifier(p, bonusHp);
        syncSpeedEffect(p, hasSpeed(equipped));
        refreshVisualName(p, tag);
    }

    public void applyBuffs(Player p, String titleId) {
        if (p == null) return;
        if (titleId != null && !titleId.isEmpty()) {
            String id = normalizeId(titleId);
            activeTitleCache.put(p.getUniqueId(), id);
            PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
            if (d != null) {
                d.setActiveTitle(id);
                saveDataSafe(p, d, true);
            }
        }
        applyStats(p);
    }

    public void clearBuffs(Player p) {
        if (p == null) return;
        activeTitleCache.put(p.getUniqueId(), "");
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d != null) {
            d.setActiveTitle("");
            saveDataSafe(p, d, true);
        }
        syncHpModifier(p, 0.0);
        syncSpeedEffect(p, false);
        refreshVisualName(p, "");
        syncLuckPermsSuffix(p, "");
    }

    public void equip(Player p, String titleId) {
        if (p == null) return;
        String id = normalizeId(titleId);
        TitleMeta meta = getMeta(id);
        if (meta == null && getRegistryDef(id) == null) {
            p.sendMessage(colorHex(PREFIX + "&cDanh hiệu không tồn tại."));
            return;
        }
        checkQuests(p);
        String tag = resolvePrettyTag(id);
        if (!canEquipTitle(p, id)) {
            if (RANK_TITLES.contains(id)) {
                p.sendMessage(colorHex(PREFIX + "&cBạn chưa có rank " + tag + " &cnên không thể đeo danh hiệu này!"));
            } else {
                String reqMsg = meta != null ? " &7(&e" + meta.reqText() + "&7)" : "";
                p.sendMessage(colorHex(PREFIX + "&cBạn chưa đủ điều kiện mở khóa " + tag + reqMsg + "&c!"));
            }
            return;
        }
        if (!RANK_TITLES.contains(id)) unlockInternal(p, id, false);
        activeTitleCache.put(p.getUniqueId(), id);
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d != null) {
            d.setActiveTitle(id);
            saveDataSafe(p, d, true);
        }
        applyStats(p);
        syncLuckPermsSuffix(p, tag);
        double red = getDamageReductionPercent(p);
        double hp = getBaseHp(id) + (getStarFor(d, id) * 2.0);
        p.sendMessage(colorHex(PREFIX + "&aĐã trang bị " + tag + " &8(&bGiảm " + df.format(red) + "% ST &8| &a+" + df.format(hp) + " HP &8| &7+0% ST&8)"));
    }

    public void unequip(Player p) {
        if (p == null) return;
        clearBuffs(p);
        p.sendMessage(colorHex(PREFIX + "&7Đã gỡ danh hiệu đang đeo."));
    }

    public void unlock(Player p, String titleId) { unlockInternal(p, titleId, true); }

    private boolean unlockInternal(Player p, String titleId, boolean saveNow) {
        if (p == null || titleId == null) return false;
        String id = normalizeId(titleId);
        if (RANK_TITLES.contains(id)) return false;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) return false;
        boolean changed = false;
        Collection<String> owned = getOwnedCollection(d);
        if (owned != null && !collectionContainsNormalized(owned, id)) {
            owned.add(id);
            changed = true;
        }
        Map<String, Integer> starsMap = d.getStars();
        if (starsMap != null && !starsMap.containsKey(id)) {
            starsMap.put(id, 0);
            changed = true;
        }
        if (changed && saveNow) saveDataSafe(p, d, false);
        return changed;
    }

    public void upgradeActiveTitle(Player p) {
        if (p == null) return;
        String eq = resolveEquippedId(p);
        if (eq.isEmpty()) {
            p.sendMessage(colorHex(PREFIX + "&cBạn chưa đeo danh hiệu nào để nâng sao."));
            return;
        }
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) return;
        int cur = getStarFor(d, eq);
        if (cur >= 3) {
            p.sendMessage(colorHex(PREFIX + "&eDanh hiệu này đã đạt tối đa &6★★★&e."));
            return;
        }
        Map<String, Integer> starsMap = d.getStars();
        if (starsMap != null) starsMap.put(eq, cur + 1);
        saveDataSafe(p, d, true);
        applyStats(p);
        p.sendMessage(colorHex(PREFIX + "&aĐã nâng sao lên &e" + (cur + 1) + "/3★&a! Giảm &b" + df.format(getDamageReductionPercent(p)) + "% &asát thương."));
    }

    public void craftSecretTitle(Player p) {
        if (p == null) return;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) return;
        int shards = d.getShards();
        if (shards < 50) {
            p.sendMessage(colorHex(PREFIX + "&cBạn cần 50 Mảnh Cổ Ngữ (hiện có: &e" + shards + "&c)."));
            return;
        }
        d.setShards(shards - 50);
        unlockInternal(p, "runeforged", false);
        saveDataSafe(p, d, true);
        equip(p, "runeforged");
    }

    public void checkQuests(Player p) {
        if (p == null) return;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) return;
        boolean changed = false;
        for (TitleMeta meta : CATALOG) {
            if (meetsRequirement(d, meta.id()) && unlockInternal(p, meta.id(), false)) changed = true;
        }
        if (changed) saveDataSafe(p, d, false);
    }

    public int getOwnedCount(Player p) {
        if (p == null) return 0;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) return 0;
        Set<String> unique = new HashSet<>();
        for (TitleMeta meta : CATALOG) {
            if (meetsRequirement(d, meta.id())) unique.add(meta.id());
        }
        Collection<String> owned = getOwnedCollection(d);
        if (owned != null) {
            for (String s : owned) if (s != null && !s.isEmpty()) unique.add(normalizeId(s));
        }
        Map<String, Integer> starsMap = d.getStars();
        if (starsMap != null) {
            for (String k : starsMap.keySet()) if (k != null && !k.isEmpty()) unique.add(normalizeId(k));
        }
        return unique.size();
    }

    public void onPlayerJoin(Player p) {
        if (p == null) return;
        UUID uuid = p.getUniqueId();
        activeTitleCache.remove(uuid);
        speedAppliedByTitle.remove(uuid);
        Bukkit.getScheduler().runTaskLater(plugin, () -> syncAfterJoin(p, true), 20L);
    }

    private void syncAfterJoin(Player p, boolean allowRetry) {
        if (p == null || !p.isOnline()) return;
        if (plugin.getDataManager().getData(p.getUniqueId()) == null) {
            if (allowRetry) Bukkit.getScheduler().runTaskLater(plugin, () -> syncAfterJoin(p, false), 40L);
            return;
        }
        checkQuests(p);
        applyStats(p);
        String eq = resolveEquippedId(p);
        if (!eq.isEmpty()) syncLuckPermsSuffix(p, resolvePrettyTag(eq));
    }

    public void onPlayerQuit(Player p) {
        if (p == null) return;
        UUID uuid = p.getUniqueId();
        PlayerData d = plugin.getDataManager().getData(uuid);
        if (d != null) saveDataSafe(p, d, true);
        activeTitleCache.remove(uuid);
        lastSaveMillis.remove(uuid);
        speedAppliedByTitle.remove(uuid);
    }

    private void stripOnlineVisuals(Player p, String msg) {
        syncHpModifier(p, 0.0);
        PotionEffect cur = p.getPotionEffect(PotionEffectType.SPEED);
        if (cur != null && cur.getAmplifier() == 0 && cur.isAmbient()) p.removePotionEffect(PotionEffectType.SPEED);
        refreshVisualName(p, "");
        syncLuckPermsSuffix(p, "");
        p.closeInventory();
        p.sendMessage(colorHex(PREFIX + msg));
    }

    public void resetAllOnline() {
        activeTitleCache.clear();
        lastSaveMillis.clear();
        speedAppliedByTitle.clear();
        for (Player p : Bukkit.getOnlinePlayers()) {
            stripOnlineVisuals(p, "&eToàn bộ dữ liệu danh hiệu đã được reset. Hãy cày lại từ đầu!");
        }
    }

    public void resetPlayerOnline(UUID uuid) {
        if (uuid == null) return;
        activeTitleCache.remove(uuid);
        lastSaveMillis.remove(uuid);
        speedAppliedByTitle.remove(uuid);
        Player p = Bukkit.getPlayer(uuid);
        if (p != null && p.isOnline()) {
            stripOnlineVisuals(p, "&eDữ liệu danh hiệu của bạn đã được Admin reset về mặc định.");
        }
    }

    private String resolveEquippedId(Player p) {
        if (p == null) return "";
        String cached = activeTitleCache.get(p.getUniqueId());
        if (cached != null) return cached;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) return "";
        String norm = d.getActiveTitle() == null ? "" : normalizeId(d.getActiveTitle());
        activeTitleCache.put(p.getUniqueId(), norm);
        return norm;
    }

    private int getStarFor(PlayerData d, String titleId) {
        if (d == null || titleId == null) return 0;
        Map<String, Integer> map = d.getStars();
        if (map == null) return 0;
        Integer val = map.get(titleId);
        if (val == null) val = map.get(normalizeId(titleId));
        return val == null ? 0 : Math.max(0, Math.min(3, val));
    }

    private boolean collectionContainsNormalized(Collection<String> col, String normId) {
        if (col == null || normId == null) return false;
        for (String item : col) {
            if (item != null && normId.equals(normalizeId(item))) return true;
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private Collection<String> getOwnedCollection(PlayerData d) {
        if (d == null) return null;
        if (!ownedFieldResolved) {
            Field fallback = null;
            for (Field f : d.getClass().getDeclaredFields()) {
                if (!Collection.class.isAssignableFrom(f.getType())) continue;
                String name = f.getName().toLowerCase(Locale.ROOT);
                if (name.contains("owned") || name.contains("unlock") || name.contains("title")) {
                    f.setAccessible(true);
                    cachedOwnedField = f;
                    break;
                }
                if (fallback == null) fallback = f;
            }
            if (cachedOwnedField == null && fallback != null) {
                fallback.setAccessible(true);
                cachedOwnedField = fallback;
            }
            ownedFieldResolved = true;
        }
        if (cachedOwnedField == null) return null;
        try {
            Object obj = cachedOwnedField.get(d);
            if (obj instanceof Collection<?> c) return (Collection<String>) c;
        } catch (Exception ignored) {}
        return null;
    }

    private void saveDataSafe(Player p, PlayerData d, boolean force) {
        Object dm = plugin.getDataManager();
        if (dm == null || p == null) return;
        long now = System.currentTimeMillis();
        if (!force) {
            Long last = lastSaveMillis.get(p.getUniqueId());
            if (last != null && (now - last) < SAVE_COOLDOWN_MS) return;
        }
        lastSaveMillis.put(p.getUniqueId(), now);
        if (cachedSaveMode == 0) resolveSaveMethod(dm);
        try {
            switch (cachedSaveMode) {
                case 1 -> cachedSaveMethod.invoke(dm, p);
                case 2 -> { if (d != null) cachedSaveMethod.invoke(dm, d); }
                case 3 -> cachedSaveMethod.invoke(dm, p.getUniqueId());
                case 4 -> { if (d != null) cachedSaveMethod.invoke(dm, p.getUniqueId(), d); }
                case 5 -> { if (d != null) cachedSaveMethod.invoke(dm, p, d); }
                case 6 -> cachedSaveMethod.invoke(dm);
                default -> {}
            }
        } catch (Exception ignored) {}
    }

    private void resolveSaveMethod(Object dm) {
        Method mTwoUuid = null, mTwoPlayer = null, mOnePlayer = null, mOneData = null, mOneUuid = null, mZero = null;
        for (Method m : dm.getClass().getMethods()) {
            if (!m.getName().toLowerCase(Locale.ROOT).contains("save")) continue;
            int n = m.getParameterCount();
            Class<?>[] pts = m.getParameterTypes();
            if (n == 2) {
                if (pts[0].isAssignableFrom(UUID.class) && pts[1].isAssignableFrom(PlayerData.class)) mTwoUuid = m;
                else if (pts[0].isAssignableFrom(Player.class) && pts[1].isAssignableFrom(PlayerData.class)) mTwoPlayer = m;
            } else if (n == 1) {
                if (pts[0].isAssignableFrom(Player.class)) mOnePlayer = m;
                else if (pts[0].isAssignableFrom(PlayerData.class)) mOneData = m;
                else if (pts[0].isAssignableFrom(UUID.class)) mOneUuid = m;
            } else if (n == 0) {
                mZero = m;
            }
        }
        if (mTwoUuid != null) { cachedSaveMethod = mTwoUuid; cachedSaveMode = 4; }
        else if (mTwoPlayer != null) { cachedSaveMethod = mTwoPlayer; cachedSaveMode = 5; }
        else if (mOneUuid != null) { cachedSaveMethod = mOneUuid; cachedSaveMode = 3; }
        else if (mOnePlayer != null) { cachedSaveMethod = mOnePlayer; cachedSaveMode = 1; }
        else if (mOneData != null) { cachedSaveMethod = mOneData; cachedSaveMode = 2; }
        else if (mZero != null) { cachedSaveMethod = mZero; cachedSaveMode = 6; }
        else { cachedSaveMode = -1; plugin.getLogger().warning("[VoidTitle] Không tìm thấy hàm save trong DataManager!"); }
    }
}
