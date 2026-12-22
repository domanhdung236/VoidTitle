package asia.lumine.voidtitle.manager;

import asia.lumine.voidtitle.VoidTitlePlugin;
import asia.lumine.voidtitle.model.PlayerData;
import asia.lumine.voidtitle.model.TitleDef;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BuffManager {

    public enum ReqType {
        NONE, RANK, KILLS, BLOCKS, METEORS, TOTEMS, SHARDS_CRAFT, ULTIMATE
    }

    public record TitleMeta(
            String id,
            String tag,
            String displayName,
            double dr,
            double hp,
            boolean speed,
            ReqType reqType,
            int reqAmount,
            String permission
    ) {}

    public record ResetResult(
            boolean updated,
            boolean online,
            boolean memoryTouched,
            boolean fileTouched,
            int keptOwnedCount,
            String message
    ) {}

    public record MassResetResult(
            int onlineReset,
            int offlineCacheReset,
            int yamlPlayersReset,
            int yamlFilesTouched
    ) {}

    public static final Map<String, TitleMeta> CATALOG = new LinkedHashMap<>();

    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");
    private static final Pattern LEVEL_NOISE = Pattern.compile("\\b(?:LV|LEVEL)\\s*\\d+\\b");
    private static final Pattern SET_XV_PATTERN = Pattern.compile(
            "(?:\\b(?:SET|TIER|BO|AMONG)\\s*(?:14|15|XIV|XV)\\b"
                    + "|(?<![0-9A-Z+%])(?:XIV|XV)(?![0-9A-Z%])"
                    + "|(?<![0-9A-Z+./-])(?:14|15)(?![0-9A-Z%./-]|\\s*(?:%|HP|DMG|ST|DEF|GIAY|SLOT)))"
    );

    private static final String[] RANK_ORDER = {
            "void", "cosmic", "celestial", "god", "legendary", "mvp", "vip"
    };

    private static final String[] STAT_NAMES = {"kills", "blocks", "meteors", "totems", "shards"};
    private static final String[] YAML_STAT_KEYS = {
            "kills", "blocks", "meteors", "totems", "shards",
            "stats.kills", "stats.blocks", "stats.meteors", "stats.totems", "stats.shards",
            "blocks-broken", "meteor-broken", "totems-used", "rune-shards"
    };
    private static final String[] YAML_OWNED_KEYS = {
            "owned", "ownedTitles", "owned-titles", "titles", "unlocked", "unlockedTitles", "unlocked-titles"
    };
    private static final String[] YAML_ACTIVE_KEYS = {
            "active", "activeTitle", "active-title", "equipped", "equippedTitle", "equipped-title"
    };
    private static final String[] YAML_STAR_KEYS = {"stars", "title-stars", "titleStars"};
    private static final String[] YAML_CONTAINERS = {"players", "data", "users"};
    private static final Set<String> IGNORED_YAML_FILES = Set.of(
            "config.yml", "plugin.yml", "messages.yml", "lang.yml"
    );

    private final VoidTitlePlugin plugin;
    private boolean tabSyncStarted = false;
    private boolean tabHookLoggedOk = false;
    private String lastTabError = "";

    static {
        // 7 Rank (nạp tiền — luôn giữ khi reset)
        putMeta("vip",       "&#F6B93B&l『 &#FFE066&lᴠɪᴘ &#F6B93B&l』",                  "&#F6B93B&lᴠ&#FFE066&lɪ&#FFF2B2&lᴘ",               40.0, 16.0, false, ReqType.RANK, 0, "voidtitle.rank.vip");
        putMeta("mvp",       "&#0A7E8C&l『 &#48DBFB&lᴍᴠᴘ &#0A7E8C&l』",                  "&#0A7E8C&lᴍ&#22A6B3&lᴠ&#7ED6DF&lᴘ",               46.0, 24.0, false, ReqType.RANK, 0, "voidtitle.rank.mvp");
        putMeta("legendary", "&#D35400&l『 &#F39C12&lʟᴇɢ&#FFBE76&lᴇɴᴅ &#D35400&l』",    "&#D35400&lʟᴇ&#F39C12&lɢᴇ&#FFBE76&lɴᴅ",             52.0, 34.0, false, ReqType.RANK, 0, "voidtitle.rank.legendary");
        putMeta("god",       "&#B33939&l『 &#EB4D4B&lɢ&#FF7979&lᴏᴅ &#B33939&l』",       "&#B33939&lɢ&#EB4D4B&lᴏ&#FF7979&lᴅ",               58.0, 44.0, false, ReqType.RANK, 0, "voidtitle.rank.god");
        putMeta("celestial", "&#00A8A8&l『 &#00CEC9&lᴄᴇʟᴇ&#81ECEC&lѕᴛɪᴀʟ &#00A8A8&l』", "&#00A8A8&lᴄᴇʟᴇ&#00CEC9&lѕᴛ&#81ECEC&lɪᴀʟ",         63.0, 54.0, true,  ReqType.RANK, 0, "voidtitle.rank.celestial");
        putMeta("cosmic",    "&#C0392B&l『 &#E67E22&lᴄᴏ&#FFBE76&lѕᴍɪᴄ &#C0392B&l』",    "&#C0392B&lᴄᴏ&#E67E22&lѕᴍ&#FFBE76&lɪᴄ",             69.0, 66.0, true,  ReqType.RANK, 0, "voidtitle.rank.cosmic");
        putMeta("void",      "&#5B2C6F&l『 &#9B59B6&lᴠᴏ&#D980FA&lɪᴅ &#E056FD✦ &#5B2C6F&l』","&#6C3483&lᴠ&#9B59B6&lᴏ&#D980FA&lɪ&#E056FD&lᴅ &d✦",75.0, 80.0, true,  ReqType.RANK, 0, "voidtitle.rank.void");

        // 9 Đào Block (mốc đã giảm ~50%)
        putMeta("rookie",         "&#2ED573&l『 &#7BED9F&lᴋʜᴏɪ ɴɢʜɪᴇᴘ &#2ED573&l』",              "&#2ED573&lᴋʜᴏɪ &#7BED9F&lɴɢʜɪᴇᴘ",   26.0, 8.0,  false, ReqType.BLOCKS, 300,    null);
        putMeta("novice_miner",   "&#1E90FF&l『 &#70A1FF&lᴛʜᴏ ᴍᴏ &#1E90FF&l』",                   "&#1E90FF&lᴛʜᴏ &#70A1FF&lᴍᴏ",        32.0, 12.0, false, ReqType.BLOCKS, 1000,   null);
        putMeta("digger",         "&#00B894&l『 &#55EFC4&l⛏ ᴅᴀᴏ ᴠᴀɴɢ &#00B894&l』",               "&#00B894&l⛏ ᴅᴀᴏ &#55EFC4&lᴠᴀɴɢ",    38.0, 18.0, false, ReqType.BLOCKS, 2500,   null);
        putMeta("excavator",      "&#0984E3&l『 &#74B9FF&l⛏ ᴘʜᴀ ɴᴜɪ &#0984E3&l』",                "&#0984E3&l⛏ ᴘʜᴀ &#74B9FF&lɴᴜɪ",     45.0, 26.0, false, ReqType.BLOCKS, 7500,   null);
        putMeta("worldbreaker",   "&#00B894&l『 &#55EFC4&lᴅɪᴇᴛ &#FFEAA7&lᴛʜᴇ &#00B894&l』",       "&#00B894&lᴅɪᴇᴛ &#FFEAA7&lᴛʜᴇ",      52.0, 36.0, false, ReqType.BLOCKS, 20000,  null);
        putMeta("core_digger",    "&#2C3E50&l『 &#7F8C8D&l⛏ ᴋʜᴏᴀɴ &#00CEC9&lʟᴏɪ &#2C3E50&l』",   "&#7F8C8D&lᴋʜᴏᴀɴ &#00CEC9&lʟᴏɪ",     58.0, 46.0, false, ReqType.BLOCKS, 40000,  null);
        putMeta("earthshaker",    "&#B7950B&l『 &#F1C40F&lᴅɪᴀ &#F39C12&lᴄʜᴀɴ &#B7950B&l』",       "&#B7950B&lᴅɪᴀ &#F1C40F&lᴄʜ&#F39C12&lᴀɴ", 63.0, 56.0, false, ReqType.BLOCKS, 75000,  null);
        putMeta("abyss_miner",    "&#1B4F72&l『 &#2980B9&lᴍᴏ &#48C9B0&lᴠᴜᴄ &#1B4F72&l』",         "&#2980B9&lᴍᴏ &#48C9B0&lᴠᴜᴄ",        68.0, 68.0, false, ReqType.BLOCKS, 150000, null);
        putMeta("planet_breaker", "&#16A085&l『 &#1ABC9C&lᴘʜᴀ &#F1C40F&lʜᴀɴʜ ᴛɪɴʜ &#16A085&l』", "&#1ABC9C&lᴘʜᴀ &#FFEAA7&lʜᴀɴʜ ᴛɪɴʜ", 72.0, 82.0, true,  ReqType.BLOCKS, 250000, null);

        // 7 Totem (mốc đã giảm ~50%)
        putMeta("survivor",   "&#F39C12&l『 &#FFEAA7&lʙᴀᴛ ᴋʜᴜᴀᴛ &#F39C12&l』",               "&#F39C12&lʙᴀᴛ &#FFEAA7&lᴋʜᴜᴀᴛ",     38.0, 14.0, false, ReqType.TOTEMS, 3,   null);
        putMeta("resilient",  "&#E67E22&l『 &#FFD32A&lᴋɪᴇɴ ᴄᴜᴏɴɢ &#E67E22&l』",              "&#E67E22&lᴋɪᴇɴ &#FFD32A&lᴄᴜᴏɴɢ",    50.0, 26.0, false, ReqType.TOTEMS, 8,   null);
        putMeta("unyielding", "&#D35400&l『 &#FDCB6E&lʙᴀᴛ &#FFEAA7&lᴛᴜ &#D35400&l』",         "&#D35400&lʙᴀᴛ &#FFEAA7&lᴛᴜ",        62.0, 40.0, false, ReqType.TOTEMS, 18,  null);
        putMeta("titan",      "&#B7950B&l『 &#F1C40F&lᴄᴜ &#E67E22&lᴛʜᴀɴ &#B7950B&l』",       "&#F1C40F&lᴄᴜ &#E67E22&lᴛʜᴀɴ",       68.0, 54.0, false, ReqType.TOTEMS, 40,  null);
        putMeta("immortal",   "&#CA6F1E&l『 &#F5B041&l✦ ᴠɪɴʜ &#FFF2B2&lʜᴀɴɢ &#CA6F1E&l』",   "&#F5B041&l✦ ᴠɪɴʜ &#FFF2B2&lʜᴀɴɢ",   72.0, 66.0, false, ReqType.TOTEMS, 75,  null);
        putMeta("phoenix",    "&#C0392B&l『 &#E67E22&lᴘʜᴜᴏɴɢ &#FFE066&lʜᴏᴀɴɢ &#C0392B&l』",  "&#E67E22&lᴘʜᴜᴏɴɢ &#FFE066&lʜᴏᴀɴɢ",  76.0, 80.0, true,  ReqType.TOTEMS, 150, null);
        putMeta("deathless",  "&#7D6608&l『 &#F1C40F&l✦ ᴠᴏ &#FFFFFF&lᴛᴜ ✦ &#7D6608&l』",      "&#F1C40F&l✦ ᴠᴏ &#FFFFFF&lᴛᴜ ✦",     80.0, 96.0, true,  ReqType.TOTEMS, 250, null);

        // 10 Hạ gục (đã giảm mạnh 4–5x cho member)
        putMeta("firstblood",   "&#E55039&l『 &#FF7979&lᴋʜᴀɪ ᴅᴀᴏ &#E55039&l』",              "&#E55039&lᴋʜᴀɪ &#FF7979&lᴅᴀᴏ",     28.0, 10.0, false, ReqType.KILLS, 2,   null);
        putMeta("fighter",      "&#FF4757&l『 &#FF6B81&lᴄʜɪᴇɴ ʙɪɴʜ &#FF4757&l』",            "&#FF4757&lᴄʜɪᴇɴ &#FF6B81&lʙɪɴʜ",   34.0, 14.0, false, ReqType.KILLS, 8,   null);
        putMeta("hunter",       "&#D35400&l『 &#E17055&lᴛʜᴏ &#FAB1A0&lѕᴀɴ &#D35400&l』",     "&#E17055&lᴛʜᴏ &#FAB1A0&lѕᴀɴ",      41.0, 20.0, false, ReqType.KILLS, 20,  null);
        putMeta("slayer",       "&#C0392B&l『 &#E74C3C&l⚔ ѕᴀᴛ &#FF7675&lᴛʜᴀɴ &#C0392B&l』",  "&#E74C3C&l⚔ ѕᴀᴛ &#FF7675&lᴛʜᴀɴ",   48.0, 28.0, false, ReqType.KILLS, 45,  null);
        putMeta("executioner",  "&#922B21&l『 &#C0392B&l⚔ ᴅᴏ &#FF4757&lᴛᴇ &#922B21&l』",     "&#C0392B&l⚔ ᴅᴏ &#FF4757&lᴛᴇ",      54.0, 38.0, false, ReqType.KILLS, 80,  null);
        putMeta("bloodlust",    "&#7B241C&l『 &#B33939&lʜᴜʏᴇᴛ &#FF5252&lᴍᴀ &#7B241C&l』",    "&#B33939&lʜᴜʏᴇᴛ &#FF5252&lᴍᴀ",     60.0, 48.0, false, ReqType.KILLS, 130, null);
        putMeta("reaper",       "&#641E16&l『 &#C0392B&l☠ ᴛᴜ &#E74C3C&lᴛʜᴀɴ &#641E16&l』",   "&#C0392B&l☠ ᴛᴜ &#E74C3C&lᴛʜᴀɴ",    65.0, 58.0, false, ReqType.KILLS, 200, null);
        putMeta("warlord",      "&#922B21&l『 &#E67E22&lᴄʜɪᴇɴ &#F1C40F&lᴛᴜᴏɴɢ &#922B21&l』", "&#E67E22&lᴄʜɪᴇɴ &#F1C40F&lᴛᴜᴏɴɢ",  69.0, 68.0, false, ReqType.KILLS, 300, null);
        putMeta("soul_eater",   "&#4A235A&l『 &#8E44AD&lᴘʜᴇ &#FF5252&lʜᴏɴ &#4A235A&l』",     "&#8E44AD&lᴘʜᴇ &#FF5252&lʜᴏɴ",      73.0, 78.0, true,  ReqType.KILLS, 450, null);
        putMeta("void_butcher", "&#2C0E37&l『 &#9B59B6&l☠ ᴅᴏ ᴛᴇ &#FF3838&lᴠᴏɪᴅ &#2C0E37&l』", "&#9B59B6&l☠ ᴅᴏ ᴛᴇ &#FF3838&lᴠᴏɪᴅ",77.0, 92.0, true,  ReqType.KILLS, 700, null);

        // 14 Đào Thiên Thạch (mốc đã giảm ~50%)
        putMeta("stargazer",         "&#6C5CE7&l『 &#A29BFE&lᴛɪɴʜ ᴠᴀɴ &#6C5CE7&l』",                   "&#6C5CE7&lᴛɪɴʜ &#A29BFE&lᴠᴀɴ",                 40.0, 16.0,  false, ReqType.METEORS, 8,    null);
        putMeta("meteor_scout",      "&#0984E3&l『 &#74B9FF&l☄ ѕᴀɴ ᴛɪɴʜ &#0984E3&l』",                 "&#0984E3&l☄ ѕᴀɴ &#74B9FF&lᴛɪɴʜ",               44.0, 22.0,  false, ReqType.METEORS, 20,   null);
        putMeta("starcaller",        "&#5F27CD&l『 &#A29BFE&l✦ ᴛʀɪᴇᴜ &#C56CF0&lᴛɪɴʜ &#5F27CD&l』",    "&#5F27CD&l✦ ᴛʀɪᴇᴜ &#C56CF0&lᴛɪɴʜ",             50.0, 30.0,  false, ReqType.METEORS, 40,   null);
        putMeta("meteorlord",        "&#E26021&l『 &#FDCB6E&l☄ ᴛʜɪᴇɴ ᴛʜᴀᴄʜ &#E26021&l』",              "&#E26021&l☄ ᴛʜɪᴇɴ &#FDCB6E&lᴛʜᴀᴄʜ",            55.0, 38.0,  false, ReqType.METEORS, 75,   null);
        putMeta("comet_hunter",      "&#00A8FF&l『 &#00CEC9&l☄ ѕᴀᴏ &#81ECEC&lʙᴀɴɢ &#00A8FF&l』",      "&#00A8FF&l☄ ѕᴀᴏ &#81ECEC&lʙᴀɴɢ",               59.0, 46.0,  false, ReqType.METEORS, 120,  null);
        putMeta("meteor_breaker",    "&#D35400&l『 &#E67E22&lᴘʜᴀ &#FFE066&lᴛɪɴʜ &#D35400&l』",         "&#D35400&lᴘʜᴀ &#FFE066&lᴛɪɴʜ",                 63.0, 54.0,  false, ReqType.METEORS, 200,  null);
        putMeta("astral_knight",     "&#8E44AD&l『 &#D980FA&l✦ ᴛɪɴʜ &#F8A5C2&lᴋʏ &#8E44AD&l』",        "&#8E44AD&l✦ ᴛɪɴʜ &#F8A5C2&lᴋʏ",                66.0, 62.0,  false, ReqType.METEORS, 320,  null);
        putMeta("nebula_warden",     "&#1E3799&l『 &#4A69BD&lᴛɪɴʜ &#82CCDD&lᴠᴜᴄ &#1E3799&l』",         "&#4A69BD&lᴛɪɴʜ &#82CCDD&lᴠᴜᴄ",                 69.0, 70.0,  false, ReqType.METEORS, 500,  null);
        putMeta("supernova",         "&#C0392B&l『 &#F39C12&l☄ ѕɪᴇᴜ &#FFEAA7&lᴛᴀɴ ᴛɪɴʜ &#C0392B&l』", "&#C0392B&l☄ ѕɪᴇᴜ &#F39C12&lᴛᴀɴ &#FFEAA7&lᴛɪɴʜ",72.0, 78.0,  true,  ReqType.METEORS, 750,  null);
        putMeta("star_devourer",     "&#6C5CE7&l『 &#BE2EDD&lᴘʜᴇ &#FF7979&lᴛɪɴʜ &#6C5CE7&l』",         "&#6C5CE7&lᴘʜᴇ &#BE2EDD&lᴛɪɴʜ",                 75.0, 86.0,  true,  ReqType.METEORS, 1100, null);
        putMeta("galaxy_crusher",    "&#2E86DE&l『 &#9B59B6&l✦ ɴɢᴀɴ &#48DBFB&lʜᴀ &#2E86DE&l』",        "&#2E86DE&l✦ ɴɢᴀɴ &#9B59B6&lʜ&#48DBFB&lᴀ",      77.0, 94.0,  true,  ReqType.METEORS, 1600, null);
        putMeta("cosmic_miner",      "&#E17055&l『 &#FDCB6E&l⛏ ᴠᴜ &#00CEC9&lᴛʀᴜ &#E17055&l』",         "&#E17055&l⛏ ᴠᴜ &#FDCB6E&lᴛ&#00CEC9&lʀᴜ",       79.0, 104.0, true,  ReqType.METEORS, 2200, null);
        putMeta("celestial_breaker", "&#00A8A8&l『 &#81ECEC&lᴛʜɪᴇɴ &#FFEAA7&lᴄᴜɴɢ &#00A8A8&l』",       "&#00A8A8&lᴛʜɪᴇɴ &#81ECEC&lᴄ&#FFEAA7&lᴜɴɢ",     81.0, 116.0, true,  ReqType.METEORS, 3000, null);
        putMeta("void_meteor_god",   "&#5B2C6F&l『 &#E056FD&l☄ ᴛɪɴʜ &#FFD32A&lᴅᴇ ☄ &#5B2C6F&l』",      "&#9B59B6&l☄ ᴛɪɴʜ &#E056FD&lᴅ&#FFD32A&lᴇ ☄",    84.0, 135.0, true,  ReqType.METEORS, 4500, null);

        // Đặc biệt & Cổ Ngữ
        putMeta("brawler",        "&#BA4A00&l『 &#E67E22&lᴠᴏ &#F5B041&lѕɪ &#BA4A00&l』",           "&#E67E22&lᴠᴏ &#F5B041&lѕɪ",                   52.0, 28.0,  false, ReqType.NONE, 0,  null);
        putMeta("wardenbane",     "&#0E6251&l『 &#16A085&lᴅɪᴇᴛ &#48C9B0&lᴡᴀʀᴅᴇɴ &#0E6251&l』",     "&#16A085&lᴅɪᴇᴛ &#48C9B0&lᴡᴀʀᴅᴇɴ",             60.0, 42.0,  false, ReqType.NONE, 0,  null);
        putMeta("duelist",        "&#1F618D&l『 &#3498DB&lǫᴜʏᴇᴛ &#85C1E9&lᴅᴀᴜ &#1F618D&l』",      "&#3498DB&lǫᴜʏᴇᴛ &#85C1E9&lᴅᴀᴜ",               62.0, 46.0,  false, ReqType.NONE, 0,  null);
        putMeta("sovereign",      "&#B7950B&l『 &#F1C40F&l♛ ᴅᴇ &#FFEAA7&lᴠᴜᴏɴɢ &#B7950B&l』",     "&#F1C40F&l♛ ᴅᴇ &#FFEAA7&lᴠᴜᴏɴɢ",             72.0, 72.0,  true,  ReqType.NONE, 0,  null);
        putMeta("abyssal",        "&#4A235A&l『 &#8E44AD&lᴠᴜᴄ &#AF7AC5&lᴛʜᴀᴍ &#4A235A&l』",       "&#8E44AD&lᴠᴜᴄ &#AF7AC5&lᴛʜᴀᴍ",                75.0, 78.0,  true,  ReqType.NONE, 0,  null);
        putMeta("astral_emperor", "&#5F27CD&l『 &#48DBFB&l♛ ᴛɪɴʜ &#FFD32A&lʜᴏᴀɴɢ &#5F27CD&l』",   "&#48DBFB&l♛ ᴛɪɴʜ &#FFD32A&lʜᴏᴀɴɢ",            78.0, 92.0,  true,  ReqType.NONE, 0,  null);
        putMeta("chronos_king",   "&#006266&l『 &#12CBC4&l❖ ᴛʜᴏɪ &#FFEAA7&lɢɪᴀɴ ❖ &#006266&l』",  "&#12CBC4&l❖ ᴛʜᴏɪ &#FFEAA7&lɢɪᴀɴ ❖",           80.0, 102.0, true,  ReqType.NONE, 0,  null);
        putMeta("runeforged",     "&#6C3483&l『 &#D980FA&l◈ ᴄᴏ &#F368E0&lɴɢᴜ ◈ &#6C3483&l』",     "&#8E44AD&l◈ ᴄᴏ &#D980FA&lɴ&#F368E0&lɢᴜ ◈",    72.0, 88.0,  true,  ReqType.SHARDS_CRAFT, 60, null);

        // Tối thượng & 2 VIP đỉnh cao cho Set 14
        putMeta("nocturne_emperor", "&#4A148C&l『 &#9B59B6&l♛ ᴅᴀ &#E056FD&lᴅᴇ &#4A148C&l』",             "&#9B59B6&l♛ ᴅᴀ &#E056FD&lᴅᴇ",                   82.0, 115.0, true, ReqType.ULTIMATE, 0, null);
        putMeta("eclipse_monarch",  "&#922B21&l『 &#FF5252&l✦ ɴʜᴀᴛ &#FFB142&lᴛʜᴜᴄ ✦ &#922B21&l』",       "&#FF5252&l✦ ɴʜᴀᴛ &#FFB142&lᴛʜᴜᴄ ✦",             85.0, 140.0, true, ReqType.ULTIMATE, 0, null);
        putMeta("void_singularity", "&#2C0E37&l『 &#8E44AD&l❖ ᴋʏ &#E056FD&lᴅɪ &#FFD32A&lᴅɪᴇᴍ ❖ &#2C0E37&l』", "&#9B59B6&l❖ ᴋʏ &#E056FD&lᴅɪ &#FFD32A&lᴅɪᴇᴍ ❖",  86.0, 160.0, true, ReqType.NONE,     0, null);
        putMeta("void_sovereign",   "&#311042&l『 &#E056FD&l♛ ᴄʜᴜᴀ &#FFE066&lᴠᴏɪᴅ &#E056FD&l♛ &#311042&l』", "&#E056FD&l♛ ᴄʜᴜᴀ &#FFE066&lᴠᴏɪᴅ",             88.0, 240.0, true, ReqType.ULTIMATE, 0, null);
        putMeta("omnipotent_void",  "&#1A0524&l『 &#FF5252&l✦ ᴠᴏ &#FFE066&lɴɢᴀ &#D980FA&lᴠᴏɪᴅ ✦ &#1A0524&l』", "&#FF5252&l✦ ᴠᴏ &#FFE066&lɴɢᴀ &#D980FA&lᴠᴏɪᴅ", 88.0, 280.0, true, ReqType.ULTIMATE, 0, null);
    }

    private static void putMeta(String id, String tag, String displayName, double dr, double hp,
                                boolean speed, ReqType reqType, int reqAmount, String perm) {
        CATALOG.put(id, new TitleMeta(id, tag, displayName, dr, hp, speed, reqType, reqAmount, perm));
    }

    public BuffManager(VoidTitlePlugin plugin) {
        this.plugin = plugin;
        startTabSyncTask();
    }

    private String prefix() {
        return colorHex(plugin.getConfig().getString(
                "messages.prefix",
                "&#5B2C6F✦ &#D980FA&lᴠᴏɪᴅ ᴛɪᴛʟᴇ &8┃ &7"
        ));
    }

    public static String normalizeId(String id) {
        if (id == null) return "";
        String lower = id.trim().toLowerCase(Locale.ROOT);
        if (lower.isEmpty() || lower.equals("none") || lower.equals("null")) return "";
        return switch (lower) {
            case "legend" -> "legendary";
            case "meteor_85" -> "meteorlord";
            default -> lower;
        };
    }

    public static String colorHex(String text) {
        if (text == null || text.isEmpty()) return "";
        Matcher matcher = HEX_PATTERN.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            String hex = matcher.group(1);
            StringBuilder replacement = new StringBuilder("&x");
            for (char c : hex.toCharArray()) {
                replacement.append('&').append(c);
            }
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement.toString()));
        }
        matcher.appendTail(sb);
        return ChatColor.translateAlternateColorCodes('&', sb.toString());
    }

    public TitleMeta getMeta(String id) {
        String norm = normalizeId(id);
        return norm.isEmpty() ? null : CATALOG.get(norm);
    }

    public Set<String> getKeptTitleIds() {
        Set<String> kept = new LinkedHashSet<>();
        for (TitleMeta meta : CATALOG.values()) {
            if (meta.reqType() == ReqType.RANK) {
                kept.add(meta.id());
            }
        }
        for (String raw : plugin.getConfig().getStringList("reset.keep-titles")) {
            String norm = normalizeId(raw);
            if (!norm.isEmpty()) {
                kept.add(norm);
            }
        }
        return kept;
    }

    public boolean isKeptOnReset(String titleId) {
        String norm = normalizeId(titleId);
        return !norm.isEmpty() && getKeptTitleIds().contains(norm);
    }

    public String getCurrentRankId(Player p) {
        if (p == null) return "";
        for (String rank : RANK_ORDER) {
            TitleMeta meta = CATALOG.get(rank);
            String perm = (meta != null && meta.permission() != null)
                    ? meta.permission()
                    : "voidtitle.rank." + rank;
            if (p.hasPermission(perm)) {
                return rank;
            }
        }
        return "";
    }

    public boolean hasTitle(Player p, String titleId) {
        if (p == null || titleId == null) return false;
        String norm = normalizeId(titleId);
        if (norm.isEmpty()) return false;
        TitleMeta meta = CATALOG.get(norm);
        if (meta != null && meta.reqType() == ReqType.RANK) {
            String perm = meta.permission() != null ? meta.permission() : "voidtitle.rank." + norm;
            if (p.hasPermission(perm)) return true;
        }
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        return getOwnedSet(d).contains(norm);
    }

    public String getValidActiveTitle(Player p) {
        if (p == null) return "";
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        String activeId = getActiveTitle(d);
        if (activeId.isEmpty()) return "";
        TitleMeta meta = CATALOG.get(activeId);
        TitleDef def = plugin.getTitleRegistry().get(activeId);
        if (meta == null && def == null) return "";
        if (meta != null && meta.reqType() == ReqType.RANK && !hasTitle(p, activeId)) return "";
        return activeId;
    }

    public void cleanupExpiredActiveRank(Player p) {
        if (p == null) return;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) return;
        String activeId = getActiveTitle(d);
        if (activeId.isEmpty()) return;
        TitleMeta meta = CATALOG.get(activeId);
        if (meta != null && meta.reqType() == ReqType.RANK && !hasTitle(p, activeId)) {
            setActiveTitleSafe(d, "");
            clearBuffs(p);
            p.sendMessage(prefix() + colorHex("&eRank của danh hiệu đang đeo đã hết hạn nên đã tự động gỡ."));
        }
    }

    public int getOwnedCount(Player p) {
        if (p == null) return 0;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        Set<String> ownedSet = getOwnedSet(d);
        int count = 0;
        for (TitleMeta meta : CATALOG.values()) {
            if (hasTitleWithCache(p, meta, ownedSet)) {
                count++;
            }
        }
        return count;
    }

    public double getHpBonus(Player p, String titleId) {
        String norm = normalizeId(titleId);
        if (norm.isEmpty()) return 0.0;
        TitleMeta meta = CATALOG.get(norm);
        TitleDef def = plugin.getTitleRegistry().get(norm);
        if (meta == null && def == null) return 0.0;

        double baseHp = meta != null ? meta.hp() : 12.0;
        int star = getStar(p, norm);
        double hpPerStar = plugin.getConfig().getDouble("star-upgrade.hp-per-star", 5.0);
        return Math.max(0.0, baseHp + (star * hpPerStar));
    }

    public double getMasteryHp(Player p) {
        if (p == null) return 0.0;
        return getOwnedCount(p) * 0.5;
    }

    public double getDamageReductionPercent(Player p) {
        if (p == null) return 0.0;
        String activeId = getValidActiveTitle(p);
        if (activeId.isEmpty()) return 0.0;

        TitleMeta meta = CATALOG.get(activeId);
        double maxDr = plugin.getConfig().getDouble("settings.max-dr-percent", 88.0);
        double baseDr = meta != null ? meta.dr() : 40.0;
        int star = getStar(p, activeId);
        double drPerStar = plugin.getConfig().getDouble("star-upgrade.dr-per-star", 1.5);
        return Math.max(0.0, Math.min(maxDr, baseDr + (star * drPerStar)));
    }

    public boolean hasSpeed(String titleId) {
        String norm = normalizeId(titleId);
        if (norm.isEmpty()) return false;
        TitleMeta meta = CATALOG.get(norm);
        return meta != null && meta.speed();
    }

    public String getRawTag(String titleId) {
        String norm = normalizeId(titleId);
        if (norm.isEmpty()) return "";
        TitleMeta meta = CATALOG.get(norm);
        if (meta != null && meta.tag() != null) return meta.tag();
        TitleDef def = plugin.getTitleRegistry().get(norm);
        return (def != null && def.baseTag() != null) ? def.baseTag() : "";
    }

    public String getPlayerTag(Player p, String titleId) {
        return colorHex(getRawTag(titleId));
    }

    public void unlock(Player p, String titleId) {
        if (p == null || titleId == null) return;
        String norm = normalizeId(titleId);
        if (norm.isEmpty()) return;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) return;
        addOwnedTitle(d, norm);
    }

    public void equip(Player p, String titleId) {
        if (p == null) return;
        String norm = normalizeId(titleId);
        if (norm.isEmpty()) {
            unequip(p);
            return;
        }
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d != null) {
            setActiveTitleSafe(d, norm);
        }
        applyBuffs(p);
    }

    public void unequip(Player p) {
        if (p == null) return;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d != null) {
            setActiveTitleSafe(d, "");
        }
        clearBuffs(p);
    }

    public void upgradeActiveTitle(Player p) {
        if (p == null) return;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) {
            p.sendMessage(prefix() + colorHex("&cDữ liệu người chơi chưa sẵn sàng, vui lòng thử lại!"));
            return;
        }
        String activeId = getActiveTitle(d);
        if (activeId.isEmpty()) {
            p.sendMessage(prefix() + colorHex("&cBạn chưa trang bị danh hiệu nào để nâng sao!"));
            return;
        }
        if (!hasTitle(p, activeId)) {
            unequip(p);
            p.sendMessage(prefix() + colorHex("&cDanh hiệu đang đeo không còn hợp lệ hoặc Rank đã hết hạn, đã tự động gỡ!"));
            return;
        }
        int maxStar = Math.max(1, plugin.getConfig().getInt("star-upgrade.max-star", 3));
        int curStar = getStar(p, activeId);
        if (curStar >= maxStar) {
            p.sendMessage(prefix() + colorHex("&eDanh hiệu hiện tại đã đạt cấp sao tối đa (&6" + maxStar + "★&e)!"));
            return;
        }
        int nextStar = curStar + 1;
        if (!setStar(d, activeId, nextStar)) {
            p.sendMessage(prefix() + colorHex("&cLỗi lưu cấp sao vào dữ liệu, vui lòng báo Admin!"));
            return;
        }
        applyBuffs(p);
        p.sendMessage(prefix() + colorHex("&aĐã nâng cấp danh hiệu lên &6" + nextStar + "★ &a!"));
    }

    public void craftSecretTitle(Player p) {
        if (p == null) return;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) {
            p.sendMessage(prefix() + colorHex("&cDữ liệu người chơi chưa sẵn sàng, vui lòng thử lại!"));
            return;
        }
        int req = Math.max(1, plugin.getConfig().getInt("crafting.shards-required", 60));
        int curShards = d.getShards();
        if (hasTitle(p, "runeforged")) {
            p.sendMessage(prefix() + colorHex("&eBạn đã sở hữu danh hiệu &d◈ ᴄᴏ ɴɢᴜ ◈ &erồi!"));
            return;
        }
        if (curShards < req) {
            p.sendMessage(prefix() + colorHex("&cBạn cần &d" + req + " Mảnh Cổ Ngữ &cđể chế tạo (hiện có: &f" + curShards + "&c)!"));
            return;
        }
        if (!deductShards(d, req, curShards)) {
            p.sendMessage(prefix() + colorHex("&cLỗi trừ Mảnh Cổ Ngữ, vui lòng báo Admin!"));
            return;
        }
        if (!addOwnedTitle(d, "runeforged")) {
            setShardsSafe(d, curShards);
            p.sendMessage(prefix() + colorHex("&cLỗi mở khóa danh hiệu Cổ Ngữ (đã hoàn mảnh), vui lòng báo Admin!"));
            return;
        }
        equip(p, "runeforged");
        p.sendMessage(prefix() + colorHex("&aChế tạo thành công danh hiệu bí mật &#8E44AD&l◈ ᴄᴏ &#D980FA&lɴ&#F368E0ɢᴜ ◈ &a!"));
    }

    // =========================================================================
    // TỰ ĐỘNG HIỂN THỊ DANH HIỆU TRỰC TIẾP LÊN TAB (KHÔNG CẦN SỬA CONFIG TAB)
    // =========================================================================

    public void startTabSyncTask() {
        if (tabSyncStarted) return;
        tabSyncStarted = true;
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player online : Bukkit.getOnlinePlayers()) {
                syncTabName(online);
            }
        }, 20L, 30L);
    }

    public void syncTabName(Player p) {
        if (p == null || !p.isOnline()) return;
        if (plugin.getDataManager().getData(p.getUniqueId()) == null) return;
        syncTabName(p, getValidActiveTitle(p));
    }

    public void syncTabName(Player p, String activeId) {
        if (p == null || !p.isOnline()) return;
        String rawTag = (activeId == null || activeId.isEmpty()) ? "" : getRawTag(activeId);

        if (syncViaTabApi(p, rawTag)) {
            return;
        }

        if (rawTag.isEmpty()) {
            p.setPlayerListName(p.getName());
        } else {
            p.setPlayerListName(p.getName() + " " + colorHex(rawTag));
        }
    }

    private boolean syncViaTabApi(Player p, String rawTag) {
        Plugin tabPlugin = Bukkit.getPluginManager().getPlugin("TAB");
        if (tabPlugin == null || !tabPlugin.isEnabled()) {
            return false;
        }

        try {
            // Dùng chính ClassLoader của TAB để tránh bị Paper 1.21 tách ClassLoader
            ClassLoader loader = tabPlugin.getClass().getClassLoader();
            Class<?> tabApiClass = Class.forName("me.neznamy.tab.api.TabAPI", true, loader);
            Object tabApi = tabApiClass.getMethod("getInstance").invoke(null);
            if (tabApi == null) return false;

            Method getMgrMethod;
            Class<?> mgrInterface;
            try {
                // TAB v4 / v5
                getMgrMethod = tabApiClass.getMethod("getTabListFormatManager");
                mgrInterface = Class.forName("me.neznamy.tab.api.tablist.TabListFormatManager", true, loader);
            } catch (NoSuchMethodException | ClassNotFoundException v4Miss) {
                // Fallback TAB v3
                getMgrMethod = tabApiClass.getMethod("getTablistFormatManager");
                mgrInterface = Class.forName("me.neznamy.tab.api.TablistFormatManager", true, loader);
            }

            Object manager = getMgrMethod.invoke(tabApi);
            if (manager == null) return false;

            Object tabPlayer = tabApiClass.getMethod("getPlayer", UUID.class).invoke(tabApi, p.getUniqueId());
            if (tabPlayer == null) return true; // TAB đang nạp dữ liệu người chơi, chờ tick sau

            Class<?> tabPlayerClass = Class.forName("me.neznamy.tab.api.TabPlayer", true, loader);

            // Giữ nguyên suffix gốc (ví dụ %luckperms-suffix%) và gỡ placeholder cũ nếu từng gắn
            String orig = "";
            try {
                Object val = mgrInterface.getMethod("getOriginalSuffix", tabPlayerClass).invoke(manager, tabPlayer);
                if (val instanceof String s) orig = s;
            } catch (NoSuchMethodException ignored) {
            }

            String cleanOrig = orig
                    .replace("%voidtitle_space_tag%", "")
                    .replace("%voidtitle_tag_space%", "")
                    .replace("%voidtitle_tag%", "")
                    .trim();
            boolean hadPlaceholder = orig.contains("%voidtitle_");

            String desiredSuffix;
            if (rawTag == null || rawTag.isEmpty()) {
                desiredSuffix = hadPlaceholder ? cleanOrig : null;
            } else {
                desiredSuffix = cleanOrig.isEmpty() ? (" " + rawTag) : (cleanOrig + " " + rawTag);
            }

            // Không gửi lại nếu TAB đã giữ đúng giá trị (tránh spam gói tin; vẫn tự bù khi /tab reload)
            try {
                Method getCustom = mgrInterface.getMethod("getCustomSuffix", tabPlayerClass);
                Object current = getCustom.invoke(manager, tabPlayer);
                if (Objects.equals(current, desiredSuffix)) {
                    logTabConnectedOnce(mgrInterface.getName());
                    return true;
                }
            } catch (NoSuchMethodException ignored) {
            }

            Method setSuffix = mgrInterface.getMethod("setSuffix", tabPlayerClass, String.class);
            setSuffix.invoke(manager, tabPlayer, desiredSuffix);

            logTabConnectedOnce(mgrInterface.getName());
            lastTabError = "";
            return true;
        } catch (Throwable t) {
            Throwable cause = (t instanceof InvocationTargetException ite && ite.getCause() != null)
                    ? ite.getCause()
                    : t;
            String errKey = cause.getClass().getSimpleName() + ": " + cause.getMessage();
            if (!errKey.equals(lastTabError)) {
                lastTabError = errKey;
                plugin.getLogger().warning("[VoidTitle-TAB] Khong the dong bo len TAB: " + errKey);
            }
            return false;
        }
    }

    private void logTabConnectedOnce(String mgrName) {
        if (!tabHookLoggedOk) {
            tabHookLoggedOk = true;
            plugin.getLogger().info("[VoidTitle-TAB] Da ket noi truc tiep TAB API (" + mgrName + ") thanh cong!");
        }
    }

    // =========================================================================
    // RESET DATA (ONLINE & OFFLINE) — GIỮ NGUYÊN DANH HIỆU NẠP TIỀN
    // =========================================================================

    public void resetAllOnline() {
        Set<String> keptIds = getKeptTitleIds();
        for (Player online : Bukkit.getOnlinePlayers()) {
            resetOnlineInternal(online, keptIds, false);
        }
        invokeSaveAllOnly();
    }

    public void resetPlayerOnline(UUID uuid) {
        if (uuid == null) return;
        Player p = Bukkit.getPlayer(uuid);
        if (p != null) {
            resetOnlineInternal(p, getKeptTitleIds(), true);
        } else {
            resetPlayer(uuid, uuid.toString());
        }
    }

    public ResetResult resetPlayer(UUID uuid, String knownName) {
        if (uuid == null) {
            return new ResetResult(false, false, false, false, 0, "UUID không hợp lệ!");
        }
        Set<String> keptIds = getKeptTitleIds();
        Player online = Bukkit.getPlayer(uuid);

        if (online != null) {
            int keptOwned = resetOnlineInternal(online, keptIds, true);
            boolean fileTouched = resetYamlForPlayer(uuid, keptIds) > 0;
            String label = knownName != null && !knownName.isEmpty() ? knownName : online.getName();
            return new ResetResult(true, true, true, fileTouched, keptOwned,
                    "Đã reset " + label + " (ONLINE). Danh hiệu nạp tiền vẫn giữ nguyên.");
        }

        boolean memoryTouched = false;
        int keptCount = 0;
        PlayerData cached = findCachedData(uuid);
        if (cached != null) {
            keptCount = resetPlayerDataObject(cached, keptIds);
            invokeSaveForPlayer(uuid, cached, true);
            memoryTouched = true;
        }

        int[] yamlStats = resetYamlForPlayerWithCount(uuid, keptIds);
        boolean fileTouched = yamlStats[0] > 0;
        keptCount = Math.max(keptCount, yamlStats[1]);

        boolean updated = memoryTouched || fileTouched;
        String display = (knownName != null && !knownName.isEmpty()) ? knownName : uuid.toString();
        String msg = updated
                ? "Đã reset " + display + " (OFFLINE). Danh hiệu nạp tiền vẫn giữ nguyên."
                : "Không tìm thấy file YAML/cache dữ liệu cho " + display
                  + " (người chơi chưa có data hoặc plugin dùng lưu trữ SQL/tên file riêng).";
        return new ResetResult(updated, false, memoryTouched, fileTouched, keptCount, msg);
    }

    public MassResetResult resetAllPlayers() {
        Set<String> keptIds = getKeptTitleIds();
        Set<UUID> handledOnline = new HashSet<>();
        int onlineCount = 0;
        int offlineCacheCount = 0;

        for (Player p : Bukkit.getOnlinePlayers()) {
            handledOnline.add(p.getUniqueId());
            resetOnlineInternal(p, keptIds, false);
            onlineCount++;
        }

        for (Map.Entry<UUID, PlayerData> entry : findAllCachedData().entrySet()) {
            UUID id = entry.getKey();
            if (handledOnline.contains(id)) continue;
            resetPlayerDataObject(entry.getValue(), keptIds);
            offlineCacheCount++;
        }

        invokeSaveAllOnly();

        int[] yamlCounts = resetAllYamlFiles(keptIds, handledOnline);
        return new MassResetResult(onlineCount, offlineCacheCount, yamlCounts[0], yamlCounts[1]);
    }

    private int resetOnlineInternal(Player p, Set<String> keptIds, boolean saveNow) {
        UUID uuid = p.getUniqueId();
        PlayerData d = plugin.getDataManager().getData(uuid);
        int keptOwned = 0;
        if (d != null) {
            keptOwned = resetPlayerDataObject(d, keptIds);
            if (saveNow) {
                invokeSaveForPlayer(uuid, d, true);
            }
        }
        applyBuffs(p);
        p.sendMessage(prefix() + colorHex(
                "&eDữ liệu nhiệm vụ & danh hiệu cày của bạn đã được Admin reset "
                        + "(&aDanh hiệu nạp tiền vẫn giữ nguyên&e)!"
        ));
        return keptOwned;
    }

    private int resetPlayerDataObject(PlayerData d, Set<String> keptIds) {
        if (d == null) return 0;

        for (String stat : STAT_NAMES) {
            setStatZero(d, stat);
        }

        int keptOwnedCount = filterOwnedTitles(d, keptIds);
        String activeId = getActiveTitle(d);
        boolean keepActive = !activeId.isEmpty() && keptIds.contains(activeId);
        if (!keepActive && !activeId.isEmpty()) {
            setActiveTitleSafe(d, "");
        }
        filterStars(d, keptIds, keepActive);
        return keptOwnedCount;
    }

    private int filterOwnedTitles(PlayerData d, Set<String> keptIds) {
        int keptCount = 0;
        try {
            Object ownedObj = d.getClass().getMethod("getOwnedTitles").invoke(d);
            if (ownedObj instanceof Collection<?> col) {
                try {
                    Iterator<?> it = col.iterator();
                    while (it.hasNext()) {
                        Object item = it.next();
                        String norm = item == null ? "" : normalizeId(item.toString());
                        if (keptIds.contains(norm)) {
                            keptCount++;
                        } else {
                            it.remove();
                        }
                    }
                    return keptCount;
                } catch (UnsupportedOperationException ignored) {
                }
            }
        } catch (Exception ignored) {
        }

        for (String fieldName : new String[]{"ownedTitles", "owned", "titles"}) {
            Field f = findField(d.getClass(), fieldName);
            if (f == null) continue;
            try {
                f.setAccessible(true);
                Object raw = f.get(d);
                if (raw instanceof Collection<?> col) {
                    keptCount = 0;
                    Iterator<?> it = col.iterator();
                    while (it.hasNext()) {
                        Object item = it.next();
                        String norm = item == null ? "" : normalizeId(item.toString());
                        if (keptIds.contains(norm)) {
                            keptCount++;
                        } else {
                            it.remove();
                        }
                    }
                    return keptCount;
                }
            } catch (Exception e) {
                plugin.getLogger().warning("Không lọc được " + fieldName + ": " + e.getMessage());
            }
        }
        return keptCount;
    }

    private void filterStars(PlayerData d, Set<String> keptIds, boolean keepScalarStar) {
        try {
            Object val = d.getClass().getMethod("getStars").invoke(d);
            if (val instanceof Map<?, ?> map) {
                try {
                    Iterator<?> it = map.entrySet().iterator();
                    while (it.hasNext()) {
                        Map.Entry<?, ?> e = (Map.Entry<?, ?>) it.next();
                        String key = e.getKey() == null ? "" : e.getKey().toString();
                        if (!keptIds.contains(normalizeId(key))) {
                            it.remove();
                        }
                    }
                    return;
                } catch (UnsupportedOperationException ignored) {
                }
            } else if (val instanceof Number) {
                if (!keepScalarStar) {
                    d.getClass().getMethod("setStars", int.class).invoke(d, 0);
                }
                return;
            }
        } catch (Exception ignored) {
        }

        Field f = findField(d.getClass(), "stars");
        if (f != null) {
            try {
                f.setAccessible(true);
                Object raw = f.get(d);
                if (raw instanceof Map<?, ?> map) {
                    Iterator<?> it = map.entrySet().iterator();
                    while (it.hasNext()) {
                        Map.Entry<?, ?> e = (Map.Entry<?, ?>) it.next();
                        String key = e.getKey() == null ? "" : e.getKey().toString();
                        if (!keptIds.contains(normalizeId(key))) {
                            it.remove();
                        }
                    }
                } else if (raw instanceof Number && !keepScalarStar) {
                    if (f.getType() == int.class) f.setInt(d, 0);
                    else if (f.getType() == long.class) f.setLong(d, 0L);
                }
            } catch (Exception e) {
                plugin.getLogger().warning("Không lọc được stars: " + e.getMessage());
            }
        }
    }

    private void setStatZero(PlayerData d, String stat) {
        String cap = Character.toUpperCase(stat.charAt(0)) + stat.substring(1);
        String setterName = "set" + cap;
        try {
            Method m = d.getClass().getMethod(setterName, int.class);
            m.invoke(d, 0);
            return;
        } catch (NoSuchMethodException ignored) {
        } catch (Exception e) {
            plugin.getLogger().warning("Lỗi gọi " + setterName + ": " + e.getMessage());
            return;
        }
        try {
            Method m = d.getClass().getMethod(setterName, long.class);
            m.invoke(d, 0L);
            return;
        } catch (NoSuchMethodException ignored) {
        } catch (Exception e) {
            plugin.getLogger().warning("Lỗi gọi " + setterName + ": " + e.getMessage());
            return;
        }
        Field f = findField(d.getClass(), stat);
        if (f != null) {
            try {
                f.setAccessible(true);
                if (f.getType() == int.class) f.setInt(d, 0);
                else if (f.getType() == long.class) f.setLong(d, 0L);
            } catch (Exception e) {
                plugin.getLogger().warning("Không reset được field " + stat + ": " + e.getMessage());
            }
        }
    }

    private PlayerData findCachedData(UUID uuid) {
        Object dm = plugin.getDataManager();
        if (dm == null) return null;
        String uuidStr = uuid.toString();
        Class<?> cls = dm.getClass();
        while (cls != null && cls != Object.class) {
            for (Field f : cls.getDeclaredFields()) {
                if (!Map.class.isAssignableFrom(f.getType())) continue;
                try {
                    f.setAccessible(true);
                    Object obj = f.get(dm);
                    if (obj instanceof Map<?, ?> map) {
                        Object hit = map.get(uuid);
                        if (hit == null) hit = map.get(uuidStr);
                        if (hit instanceof PlayerData pd) {
                            return pd;
                        }
                    }
                } catch (Exception ignored) {
                }
            }
            cls = cls.getSuperclass();
        }
        return null;
    }

    private Map<UUID, PlayerData> findAllCachedData() {
        Map<UUID, PlayerData> result = new LinkedHashMap<>();
        Object dm = plugin.getDataManager();
        if (dm == null) return result;
        Class<?> cls = dm.getClass();
        while (cls != null && cls != Object.class) {
            for (Field f : cls.getDeclaredFields()) {
                if (!Map.class.isAssignableFrom(f.getType())) continue;
                try {
                    f.setAccessible(true);
                    Object obj = f.get(dm);
                    if (obj instanceof Map<?, ?> map) {
                        for (Map.Entry<?, ?> entry : map.entrySet()) {
                            if (!(entry.getValue() instanceof PlayerData pd)) continue;
                            UUID keyUuid = null;
                            if (entry.getKey() instanceof UUID u) keyUuid = u;
                            else if (entry.getKey() instanceof String s) keyUuid = tryParseUuid(s);
                            if (keyUuid != null) result.putIfAbsent(keyUuid, pd);
                        }
                    }
                } catch (Exception ignored) {
                }
            }
            cls = cls.getSuperclass();
        }
        return result;
    }

    private void invokeSaveForPlayer(UUID uuid, PlayerData data, boolean allowSaveAll) {
        Object dm = plugin.getDataManager();
        if (dm == null) return;
        String[] singleNames = {"saveData", "savePlayer", "save"};
        for (String name : singleNames) {
            try {
                Method m = dm.getClass().getMethod(name, UUID.class);
                m.invoke(dm, uuid);
                return;
            } catch (NoSuchMethodException ignored) {
            } catch (Exception e) {
                plugin.getLogger().warning("Lỗi gọi " + name + "(UUID): " + e.getMessage());
            }
            if (data != null) {
                try {
                    Method m = dm.getClass().getMethod(name, data.getClass());
                    m.invoke(dm, data);
                    return;
                } catch (NoSuchMethodException ignored) {
                } catch (Exception e) {
                    plugin.getLogger().warning("Lỗi gọi " + name + "(PlayerData): " + e.getMessage());
                }
            }
        }
        if (allowSaveAll) {
            invokeSaveAllOnly();
        }
    }

    private void invokeSaveAllOnly() {
        Object dm = plugin.getDataManager();
        if (dm == null) return;
        for (String name : new String[]{"saveAll", "save"}) {
            try {
                Method m = dm.getClass().getMethod(name);
                m.invoke(dm);
                return;
            } catch (NoSuchMethodException ignored) {
            } catch (Exception e) {
                plugin.getLogger().warning("Lỗi gọi " + name + "(): " + e.getMessage());
            }
        }
    }

    private int resetYamlForPlayer(UUID uuid, Set<String> keptIds) {
        return resetYamlForPlayerWithCount(uuid, keptIds)[0];
    }

    private int[] resetYamlForPlayerWithCount(UUID uuid, Set<String> keptIds) {
        int filesTouched = 0;
        int maxKept = 0;
        String uuidStr = uuid.toString();
        String uuidFileName = uuidStr.toLowerCase(Locale.ROOT) + ".yml";

        for (File file : collectCandidateYamlFiles()) {
            boolean isPlayerFile = file.getName().toLowerCase(Locale.ROOT).equals(uuidFileName);
            YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
            boolean matched = false;
            boolean modified = false;
            int keptHere = 0;

            if (isPlayerFile) {
                int[] res = resetYamlSection(cfg, keptIds);
                matched = res[0] > 0;
                modified = res[1] > 0;
                keptHere = res[2];
            } else {
                ConfigurationSection sec = findUuidSection(cfg, uuidStr);
                if (sec != null) {
                    int[] res = resetYamlSection(sec, keptIds);
                    matched = true;
                    modified = res[1] > 0;
                    keptHere = res[2];
                }
            }

            if (matched) {
                filesTouched++;
                maxKept = Math.max(maxKept, keptHere);
                if (modified) {
                    try {
                        cfg.save(file);
                    } catch (IOException e) {
                        plugin.getLogger().warning("Không lưu được " + file.getName() + ": " + e.getMessage());
                    }
                }
            }
        }
        return new int[]{filesTouched, maxKept};
    }

    private int[] resetAllYamlFiles(Set<String> keptIds, Set<UUID> skipCountUuids) {
        int playersReset = 0;
        int filesTouched = 0;

        for (File file : collectCandidateYamlFiles()) {
            YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
            boolean fileModified = false;
            boolean fileMatched = false;

            String baseName = file.getName().substring(0, file.getName().length() - 4);
            UUID fileUuid = tryParseUuid(baseName);
            if (fileUuid != null) {
                int[] res = resetYamlSection(cfg, keptIds);
                if (res[0] > 0) {
                    fileMatched = true;
                    if (!skipCountUuids.contains(fileUuid)) playersReset++;
                    if (res[1] > 0) fileModified = true;
                }
            } else {
                for (String key : new ArrayList<>(cfg.getKeys(false))) {
                    UUID u = tryParseUuid(key);
                    if (u != null && cfg.isConfigurationSection(key)) {
                        int[] res = resetYamlSection(cfg.getConfigurationSection(key), keptIds);
                        fileMatched = true;
                        if (!skipCountUuids.contains(u)) playersReset++;
                        if (res[1] > 0) fileModified = true;
                    }
                }
                for (String container : YAML_CONTAINERS) {
                    ConfigurationSection cSec = cfg.getConfigurationSection(container);
                    if (cSec == null) continue;
                    for (String key : new ArrayList<>(cSec.getKeys(false))) {
                        UUID u = tryParseUuid(key);
                        if (u != null && cSec.isConfigurationSection(key)) {
                            int[] res = resetYamlSection(cSec.getConfigurationSection(key), keptIds);
                            fileMatched = true;
                            if (!skipCountUuids.contains(u)) playersReset++;
                            if (res[1] > 0) fileModified = true;
                        }
                    }
                }
            }

            if (fileMatched) {
                filesTouched++;
                if (fileModified) {
                    try {
                        cfg.save(file);
                    } catch (IOException e) {
                        plugin.getLogger().warning("Không lưu được " + file.getName() + ": " + e.getMessage());
                    }
                }
            }
        }
        return new int[]{playersReset, filesTouched};
    }

    /**
     * @return int[]{matched(0/1), modified(0/1), keptOwnedCount}
     */
    private int[] resetYamlSection(ConfigurationSection sec, Set<String> keptIds) {
        if (sec == null) return new int[]{0, 0, 0};
        boolean matched = false;
        boolean modified = false;
        int keptOwned = 0;

        for (String key : YAML_STAT_KEYS) {
            if (sec.contains(key) && (sec.isInt(key) || sec.isLong(key) || sec.isDouble(key))) {
                matched = true;
                if (sec.getDouble(key) != 0.0) {
                    sec.set(key, 0);
                    modified = true;
                }
            }
        }

        for (String key : YAML_OWNED_KEYS) {
            if (sec.isList(key)) {
                matched = true;
                List<String> orig = sec.getStringList(key);
                List<String> kept = new ArrayList<>();
                for (String item : orig) {
                    if (keptIds.contains(normalizeId(item))) {
                        kept.add(item);
                    }
                }
                keptOwned = Math.max(keptOwned, kept.size());
                if (kept.size() != orig.size()) {
                    sec.set(key, kept);
                    modified = true;
                }
            }
        }

        boolean activeKept = false;
        for (String key : YAML_ACTIVE_KEYS) {
            if (sec.isString(key)) {
                matched = true;
                String cur = normalizeId(sec.getString(key));
                if (!cur.isEmpty()) {
                    if (keptIds.contains(cur)) {
                        activeKept = true;
                    } else {
                        sec.set(key, "");
                        modified = true;
                    }
                }
            }
        }

        for (String key : YAML_STAR_KEYS) {
            if (sec.isConfigurationSection(key)) {
                matched = true;
                ConfigurationSection starSec = sec.getConfigurationSection(key);
                if (starSec != null) {
                    for (String titleKey : new ArrayList<>(starSec.getKeys(false))) {
                        if (!keptIds.contains(normalizeId(titleKey))) {
                            starSec.set(titleKey, null);
                            modified = true;
                        }
                    }
                }
            } else if (sec.isInt(key) || sec.isLong(key)) {
                matched = true;
                if (!activeKept && sec.getInt(key) != 0) {
                    sec.set(key, 0);
                    modified = true;
                }
            }
        }

        return new int[]{matched ? 1 : 0, modified ? 1 : 0, keptOwned};
    }

    private ConfigurationSection findUuidSection(YamlConfiguration cfg, String uuidStr) {
        if (cfg.isConfigurationSection(uuidStr)) {
            return cfg.getConfigurationSection(uuidStr);
        }
        for (String container : YAML_CONTAINERS) {
            String path = container + "." + uuidStr;
            if (cfg.isConfigurationSection(path)) {
                return cfg.getConfigurationSection(path);
            }
        }
        return null;
    }

    private List<File> collectCandidateYamlFiles() {
        List<File> out = new ArrayList<>();
        File root = plugin.getDataFolder();
        if (root == null || !root.isDirectory()) return out;
        collectYamlRecursive(root, 0, out);
        return out;
    }

    private void collectYamlRecursive(File dir, int depth, List<File> out) {
        if (depth > 2) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            String nameLower = f.getName().toLowerCase(Locale.ROOT);
            if (f.isDirectory()) {
                if (!nameLower.contains("backup")) {
                    collectYamlRecursive(f, depth + 1, out);
                }
            } else if (nameLower.endsWith(".yml") && !IGNORED_YAML_FILES.contains(nameLower)) {
                out.add(f);
            }
        }
    }

    private UUID tryParseUuid(String raw) {
        if (raw == null) return null;
        String trimmed = raw.trim();
        if (trimmed.length() != 36) return null;
        try {
            return UUID.fromString(trimmed);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private Field findField(Class<?> cls, String name) {
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            try {
                return cur.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                cur = cur.getSuperclass();
            }
        }
        return null;
    }

    // =========================================================================
    // KIỂM TRA SET 14/15 & NHIỆM VỤ & BUFF
    // =========================================================================

    public boolean hasSetXV(Player p) {
        if (p == null) return false;
        ItemStack[] armor = p.getInventory().getArmorContents();
        if (armor == null || armor.length < 4) return false;
        int count = 0;
        for (ItemStack piece : armor) {
            if (piece == null || piece.getType() == Material.AIR) continue;
            ItemMeta meta = piece.getItemMeta();
            if (meta == null) continue;

            boolean match = meta.hasDisplayName() && matchesSetTier(meta.getDisplayName());
            if (!match && meta.hasLore() && meta.getLore() != null) {
                for (String line : meta.getLore()) {
                    if (matchesSetTier(line)) {
                        match = true;
                        break;
                    }
                }
            }
            if (match) count++;
        }
        return count >= 4;
    }

    private boolean matchesSetTier(String raw) {
        if (raw == null || raw.isEmpty()) return false;
        String stripped = HEX_PATTERN.matcher(raw).replaceAll("");
        stripped = ChatColor.stripColor(stripped);
        if (stripped == null || stripped.isEmpty()) return false;

        String normalized = normalizeSmallCaps(stripped).toUpperCase(Locale.ROOT);
        normalized = LEVEL_NOISE.matcher(normalized).replaceAll(" ");
        return SET_XV_PATTERN.matcher(normalized).find();
    }

    private String normalizeSmallCaps(String text) {
        String s = text
                .replace("Ⅳ", "IV")
                .replace("Ⅸ", "IX")
                .replace("Ⅺ", "XI")
                .replace("Ⅻ", "XII")
                .replace("Ⅰ", "I")
                .replace("Ⅴ", "V")
                .replace("Ⅹ", "X");
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            sb.append(switch (c) {
                case 'ᴀ' -> 'A';
                case 'ʙ' -> 'B';
                case 'ᴄ' -> 'C';
                case 'ᴅ' -> 'D';
                case 'ᴇ', 'É', 'é' -> 'E';
                case 'ɢ' -> 'G';
                case 'ɪ' -> 'I';
                case 'ʟ' -> 'L';
                case 'ᴍ' -> 'M';
                case 'ɴ' -> 'N';
                case 'ᴏ', 'Ộ', 'ộ' -> 'O';
                case 'ꜱ', 'ѕ' -> 'S';
                case 'ᴛ' -> 'T';
                case 'ᴜ' -> 'U';
                case 'ᴠ' -> 'V';
                case 'х', 'Х' -> 'X';
                default -> c;
            });
        }
        return sb.toString();
    }

    public void checkQuests(Player p) {
        if (p == null) return;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) return;

        int kills = d.getKills();
        int blocks = d.getBlocks();
        int meteors = d.getMeteors();
        int totems = d.getTotems();
        Set<String> ownedSet = getOwnedSet(d);

        for (TitleMeta meta : CATALOG.values()) {
            if (hasTitleWithCache(p, meta, ownedSet)) continue;
            boolean unlocked = switch (meta.reqType()) {
                case KILLS -> kills >= meta.reqAmount();
                case BLOCKS -> blocks >= meta.reqAmount();
                case METEORS -> meteors >= meta.reqAmount();
                case TOTEMS -> totems >= meta.reqAmount();
                case ULTIMATE -> checkUltimateUnlocked(p, meta.id(), kills, blocks, meteors, totems);
                default -> false;
            };
            if (unlocked && grantTitle(p, d, meta)) {
                ownedSet.add(meta.id());
            }
        }
    }

    private boolean checkUltimateUnlocked(Player p, String id, int kills, int blocks, int meteors, int totems) {
        String path = switch (id) {
            case "nocturne_emperor" -> "ultimate-quests.nocturne-emperor.";
            case "eclipse_monarch" -> "ultimate-quests.eclipse-monarch.";
            case "void_sovereign" -> "ultimate-quests.void-sovereign.";
            case "omnipotent_void" -> "ultimate-quests.omnipotent-void.";
            default -> null;
        };
        if (path == null) return false;

        int defT = switch (id) {
            case "nocturne_emperor" -> 60;
            case "eclipse_monarch" -> 120;
            case "void_sovereign" -> 150;
            default -> 250;
        };
        int defB = switch (id) {
            case "nocturne_emperor" -> 100000;
            case "eclipse_monarch" -> 200000;
            case "void_sovereign" -> 220000;
            default -> 350000;
        };
        int defM = switch (id) {
            case "nocturne_emperor" -> 250;
            case "eclipse_monarch" -> 700;
            case "void_sovereign" -> 900;
            default -> 1500;
        };
        int defK = switch (id) {
            case "nocturne_emperor" -> 150;
            case "eclipse_monarch" -> 300;
            case "void_sovereign" -> 400;
            default -> 600;
        };

        int reqT = plugin.getConfig().getInt(path + "totems", defT);
        int reqB = plugin.getConfig().getInt(path + "blocks", defB);
        int reqM = plugin.getConfig().getInt(path + "meteors", defM);
        int reqK = plugin.getConfig().getInt(path + "kills", defK);
        boolean needSet = plugin.getConfig().getBoolean(
                path + "require-set-14",
                "void_sovereign".equals(id) || "omnipotent_void".equals(id)
        );

        if (totems < reqT || blocks < reqB || meteors < reqM || kills < reqK) return false;
        return !needSet || hasSetXV(p);
    }

    private boolean grantTitle(Player p, PlayerData d, TitleMeta meta) {
        if (!addOwnedTitle(d, meta.id())) {
            return false;
        }
        String pfx = prefix();
        p.sendMessage(pfx + colorHex("&aĐã mở khóa danh hiệu " + meta.tag() + " &a!"));
        if (plugin.getConfig().getBoolean("settings.broadcast-unlock", true)) {
            Bukkit.broadcastMessage(pfx + colorHex("&f" + p.getName() + " &7vừa mở khóa danh hiệu " + meta.tag() + "&7!"));
        }
        return true;
    }

    public void applyBuffs(Player p, String titleId) {
        equip(p, titleId);
    }

    public void applyBuffs(Player p) {
        if (p == null) return;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) return;

        String activeId = getActiveTitle(d);
        if (activeId.isEmpty()) {
            clearBuffs(p);
            return;
        }

        TitleMeta meta = CATALOG.get(activeId);
        TitleDef def = plugin.getTitleRegistry().get(activeId);
        if (meta == null && def == null) {
            clearBuffs(p);
            return;
        }

        if (meta != null && meta.reqType() == ReqType.RANK && !hasTitle(p, activeId)) {
            setActiveTitleSafe(d, "");
            clearBuffs(p);
            p.sendMessage(prefix() + colorHex("&eRank của danh hiệu đang đeo đã hết hạn nên đã tự động gỡ."));
            return;
        }

        AttributeInstance maxHpAttr = p.getAttribute(Attribute.MAX_HEALTH);
        double targetBase = 20.0 + getHpBonus(p, activeId);
        if (maxHpAttr != null) {
            if (Math.abs(maxHpAttr.getBaseValue() - targetBase) > 1e-4) {
                maxHpAttr.setBaseValue(targetBase);
            }
            if (!p.isDead() && p.getHealth() > maxHpAttr.getValue()) {
                p.setHealth(maxHpAttr.getValue());
            }
        }

        PotionEffect currentSpeed = p.getPotionEffect(PotionEffectType.SPEED);
        if (hasSpeed(activeId)) {
            if (currentSpeed == null || (currentSpeed.getAmplifier() == 0 && !currentSpeed.isInfinite())) {
                p.addPotionEffect(new PotionEffect(
                        PotionEffectType.SPEED,
                        PotionEffect.INFINITE_DURATION,
                        0,
                        false,
                        false,
                        false
                ));
            }
        } else if (isTitleSpeedEffect(currentSpeed)) {
            p.removePotionEffect(PotionEffectType.SPEED);
        }

        syncTabName(p, activeId);
    }

    public void clearBuffs(Player p) {
        if (p == null) return;
        AttributeInstance maxHpAttr = p.getAttribute(Attribute.MAX_HEALTH);
        if (maxHpAttr != null) {
            if (Math.abs(maxHpAttr.getBaseValue() - 20.0) > 1e-4) {
                maxHpAttr.setBaseValue(20.0);
            }
            if (!p.isDead() && p.getHealth() > maxHpAttr.getValue()) {
                p.setHealth(maxHpAttr.getValue());
            }
        }
        PotionEffect currentSpeed = p.getPotionEffect(PotionEffectType.SPEED);
        if (isTitleSpeedEffect(currentSpeed)) {
            p.removePotionEffect(PotionEffectType.SPEED);
        }
        syncTabName(p, "");
    }

    public void removeBuffs(Player p) {
        clearBuffs(p);
    }

    private boolean isTitleSpeedEffect(PotionEffect eff) {
        return eff != null && eff.getAmplifier() == 0
                && (eff.isInfinite() || eff.getDuration() > 20 * 60 * 60);
    }

    private boolean hasTitleWithCache(Player p, TitleMeta meta, Set<String> ownedSet) {
        if (meta.reqType() == ReqType.RANK) {
            String perm = meta.permission() != null ? meta.permission() : "voidtitle.rank." + meta.id();
            if (p.hasPermission(perm)) return true;
        }
        return ownedSet.contains(meta.id());
    }

    private Set<String> getOwnedSet(PlayerData d) {
        Set<String> set = new HashSet<>();
        if (d == null) return set;
        try {
            Object ownedObj = d.getClass().getMethod("getOwnedTitles").invoke(d);
            if (ownedObj instanceof Collection<?> col) {
                for (Object item : col) {
                    if (item != null) {
                        String norm = normalizeId(item.toString());
                        if (!norm.isEmpty()) set.add(norm);
                    }
                }
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Không đọc được ownedTitles: " + e.getMessage());
        }
        return set;
    }

    private boolean addOwnedTitle(PlayerData d, String norm) {
        if (d == null || norm.isEmpty()) return false;
        for (String name : new String[]{"unlockTitle", "addOwnedTitle", "addTitle"}) {
            try {
                Method m = d.getClass().getMethod(name, String.class);
                m.invoke(d, norm);
                return true;
            } catch (NoSuchMethodException ignored) {
            } catch (Exception e) {
                plugin.getLogger().warning("Lỗi gọi " + name + ": " + e.getMessage());
                return false;
            }
        }
        try {
            Object ownedObj = d.getClass().getMethod("getOwnedTitles").invoke(d);
            if (ownedObj instanceof Collection<?> col) {
                @SuppressWarnings("unchecked")
                Collection<String> mutable = (Collection<String>) col;
                for (Object existing : mutable) {
                    if (existing != null && normalizeId(existing.toString()).equals(norm)) {
                        return true;
                    }
                }
                mutable.add(norm);
                return true;
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Không thể thêm danh hiệu '" + norm + "' vào ownedTitles: " + e.getMessage());
        }
        return false;
    }

    private String getActiveTitle(PlayerData d) {
        if (d == null) return "";
        for (String name : new String[]{"getActiveTitle", "getEquippedTitle", "getActive"}) {
            try {
                Method m = d.getClass().getMethod(name);
                Object val = m.invoke(d);
                return normalizeId(val == null ? "" : val.toString());
            } catch (NoSuchMethodException ignored) {
            } catch (Exception ignored) {
                return "";
            }
        }
        Field f = findField(d.getClass(), "activeTitle");
        if (f != null) {
            try {
                f.setAccessible(true);
                Object val = f.get(d);
                return normalizeId(val == null ? "" : val.toString());
            } catch (Exception ignored) {
            }
        }
        return "";
    }

    private boolean setActiveTitleSafe(PlayerData d, String norm) {
        if (d == null) return false;
        for (String name : new String[]{"setActiveTitle", "setEquippedTitle", "setActive"}) {
            try {
                Method m = d.getClass().getMethod(name, String.class);
                m.invoke(d, norm);
                return true;
            } catch (NoSuchMethodException ignored) {
            } catch (Exception e) {
                plugin.getLogger().warning("Lỗi gọi " + name + ": " + e.getMessage());
                return false;
            }
        }
        Field f = findField(d.getClass(), "activeTitle");
        if (f != null) {
            try {
                f.setAccessible(true);
                f.set(d, norm);
                return true;
            } catch (Exception e) {
                plugin.getLogger().warning("Không thể cập nhật activeTitle: " + e.getMessage());
                return false;
            }
        }
        return false;
    }

    private int getStar(Player p, String titleId) {
        if (p == null || titleId == null) return 0;
        String norm = normalizeId(titleId);
        if (norm.isEmpty()) return 0;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) return 0;

        int maxStar = Math.max(1, plugin.getConfig().getInt("star-upgrade.max-star", 3));
        try {
            Object val = d.getClass().getMethod("getStars").invoke(d);
            if (val instanceof Map<?, ?> map) {
                Object entry = map.get(titleId);
                if (entry == null) entry = map.get(norm);
                if (entry == null && "legendary".equals(norm)) entry = map.get("legend");
                if (entry == null && "meteorlord".equals(norm)) entry = map.get("meteor_85");
                if (entry instanceof Number n) return Math.max(0, Math.min(maxStar, n.intValue()));
            } else if (val instanceof Number n) {
                return Math.max(0, Math.min(maxStar, n.intValue()));
            }
        } catch (Exception ignored) {
        }
        return 0;
    }

    private boolean setStar(PlayerData d, String titleId, int star) {
        if (d == null || titleId == null) return false;
        String norm = normalizeId(titleId);
        if (norm.isEmpty()) return false;

        try {
            Method m = d.getClass().getMethod("setStar", String.class, int.class);
            m.invoke(d, norm, star);
            return true;
        } catch (NoSuchMethodException ignored) {
        } catch (Exception e) {
            plugin.getLogger().warning("Lỗi gọi setStar: " + e.getMessage());
            return false;
        }
        try {
            Object val = d.getClass().getMethod("getStars").invoke(d);
            if (val instanceof Map<?, ?> map) {
                @SuppressWarnings("unchecked")
                Map<String, Integer> mutable = (Map<String, Integer>) map;
                mutable.put(norm, star);
                if ("legendary".equals(norm)) mutable.remove("legend");
                if ("meteorlord".equals(norm)) mutable.remove("meteor_85");
                return true;
            } else if (val instanceof Number) {
                d.getClass().getMethod("setStars", int.class).invoke(d, star);
                return true;
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Không thể lưu cấp sao cho '" + norm + "': " + e.getMessage());
        }
        return false;
    }

    private boolean deductShards(PlayerData d, int cost, int current) {
        int next = Math.max(0, current - cost);
        if (setShardsSafe(d, next)) return true;

        for (String name : new String[]{"removeShards", "takeShards"}) {
            try {
                Method m = d.getClass().getMethod(name, int.class);
                m.invoke(d, cost);
                return true;
            } catch (NoSuchMethodException ignored) {
            } catch (Exception e) {
                plugin.getLogger().warning("Lỗi gọi " + name + ": " + e.getMessage());
                return false;
            }
        }
        try {
            Method m = d.getClass().getMethod("addShards", int.class);
            m.invoke(d, -cost);
            return true;
        } catch (Exception e) {
            plugin.getLogger().warning("Không thể trừ Mảnh Cổ Ngữ: " + e.getMessage());
            return false;
        }
    }

    private boolean setShardsSafe(PlayerData d, int value) {
        try {
            Method m = d.getClass().getMethod("setShards", int.class);
            m.invoke(d, Math.max(0, value));
            return true;
        } catch (NoSuchMethodException ignored) {
        } catch (Exception e) {
            plugin.getLogger().warning("Lỗi gọi setShards: " + e.getMessage());
            return false;
        }
        Field f = findField(d.getClass(), "shards");
        if (f != null) {
            try {
                f.setAccessible(true);
                f.setInt(d, Math.max(0, value));
                return true;
            } catch (Exception ignored) {
            }
        }
        return false;
    }
}
