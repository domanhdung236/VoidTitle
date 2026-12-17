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
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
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
    private static final double DEFAULT_MAX_DR_PERCENT = 88.0;

    private static final Set<String> RANK_TITLES = Set.of("vip", "mvp", "legendary", "god", "celestial", "cosmic", "void");
    private static final List<String> RANK_PRIORITY = List.of("void", "cosmic", "celestial", "god", "legendary", "mvp", "vip");

    public static final List<TitleMeta> CATALOG = List.of(
            // === 7 RANK (Gradient mượt, giữ nguyên ID & quyền) ===
            new TitleMeta("vip", "&#F6B93B&l『 &#FFE066&lᴠɪᴘ &#F6B93B&l』", "&#F6B93B&lᴠ&#FFE066&lɪ&#FFF2B2&lᴘ", Material.GOLD_INGOT, 16, 40, false, ReqType.RANK, 0, "Sở hữu Rank VIP"),
            new TitleMeta("mvp", "&#0A7E8C&l『 &#48DBFB&lᴍᴠᴘ &#0A7E8C&l』", "&#0A7E8C&lᴍ&#22A6B3&lᴠ&#7ED6DF&lᴘ", Material.DIAMOND, 24, 46, false, ReqType.RANK, 0, "Sở hữu Rank MVP"),
            new TitleMeta("legendary", "&#D35400&l『 &#F39C12&lʟᴇɢ&#FFBE76&lᴇɴᴅ &#D35400&l』", "&#D35400&lʟᴇ&#F39C12&lɢᴇ&#FFBE76&lɴᴅ", Material.BLAZE_POWDER, 34, 52, false, ReqType.RANK, 0, "Sở hữu Rank LEGEND"),
            new TitleMeta("god", "&#B33939&l『 &#EB4D4B&lɢ&#FF7979&lᴏᴅ &#B33939&l』", "&#B33939&lɢ&#EB4D4B&lᴏ&#FF7979&lᴅ", Material.NETHERITE_SWORD, 44, 58, false, ReqType.RANK, 0, "Sở hữu Rank GOD"),
            new TitleMeta("celestial", "&#00A8A8&l『 &#00CEC9&lᴄᴇʟᴇ&#81ECEC&lѕᴛɪᴀʟ &#00A8A8&l』", "&#00A8A8&lᴄᴇʟᴇ&#00CEC9&lѕᴛ&#81ECEC&lɪᴀʟ", Material.BEACON, 54, 63, true, ReqType.RANK, 0, "Sở hữu Rank CELESTIAL"),
            new TitleMeta("cosmic", "&#C0392B&l『 &#E67E22&lᴄᴏ&#FFBE76&lѕᴍɪᴄ &#C0392B&l』", "&#C0392B&lᴄᴏ&#E67E22&lѕᴍ&#FFBE76&lɪᴄ", Material.DRAGON_EGG, 66, 69, true, ReqType.RANK, 0, "Sở hữu Rank COSMIC"),
            new TitleMeta("void", "&#5B2C6F&l『 &#9B59B6&lᴠᴏ&#D980FA&lɪᴅ &#E056FD✦ &#5B2C6F&l』", "&#6C3483&lᴠ&#9B59B6&lᴏ&#D980FA&lɪ&#E056FD&lᴅ &d✦", Material.DRAGON_HEAD, 80, 75, true, ReqType.RANK, 0, "Sở hữu Rank VOID"),
            // === 9 ĐÀO BLOCK (Tăng độ khó: 500 -> 500,000) ===
            new TitleMeta("rookie", "&#2ED573&l『 &#7BED9F&lᴋʜᴏɪ ɴɢʜɪᴇᴘ &#2ED573&l』", "&#2ED573&lᴋʜᴏɪ &#7BED9F&lɴɢʜɪᴇᴘ", Material.WOODEN_PICKAXE, 8, 26, false, ReqType.BLOCKS, 500, "Đào 500 Block"),
            new TitleMeta("novice_miner", "&#1E90FF&l『 &#70A1FF&lᴛʜᴏ ᴍᴏ &#1E90FF&l』", "&#1E90FF&lᴛʜᴏ &#70A1FF&lᴍᴏ", Material.STONE_PICKAXE, 12, 32, false, ReqType.BLOCKS, 2000, "Đào 2,000 Block"),
            new TitleMeta("digger", "&#00B894&l『 &#55EFC4&l⛏ ᴅᴀᴏ ᴠᴀɴɢ &#00B894&l』", "&#00B894&l⛏ ᴅᴀᴏ &#55EFC4&lᴠᴀɴɢ", Material.GOLDEN_PICKAXE, 18, 38, false, ReqType.BLOCKS, 5000, "Đào 5,000 Block"),
            new TitleMeta("excavator", "&#0984E3&l『 &#74B9FF&l⛏ ᴘʜᴀ ɴᴜɪ &#0984E3&l』", "&#0984E3&l⛏ ᴘʜᴀ &#74B9FF&lɴᴜɪ", Material.IRON_PICKAXE, 26, 45, false, ReqType.BLOCKS, 15000, "Đào 15,000 Block"),
            new TitleMeta("worldbreaker", "&#00B894&l『 &#55EFC4&lᴅɪᴇᴛ &#FFEAA7&lᴛʜᴇ &#00B894&l』", "&#00B894&lᴅɪᴇᴛ &#FFEAA7&lᴛʜᴇ", Material.DIAMOND_PICKAXE, 36, 52, false, ReqType.BLOCKS, 40000, "Đào 40,000 Block"),
            new TitleMeta("core_digger", "&#2C3E50&l『 &#7F8C8D&l⛏ ᴋʜᴏᴀɴ &#00CEC9&lʟᴏɪ &#2C3E50&l』", "&#7F8C8D&lᴋʜᴏᴀɴ &#00CEC9&lʟᴏɪ", Material.NETHERITE_PICKAXE, 46, 58, false, ReqType.BLOCKS, 80000, "Đào 80,000 Block"),
            new TitleMeta("earthshaker", "&#B7950B&l『 &#F1C40F&lᴅɪᴀ &#F39C12&lᴄʜᴀɴ &#B7950B&l』", "&#B7950B&lᴅɪᴀ &#F1C40F&lᴄʜ&#F39C12&lᴀɴ", Material.DEEPSLATE_DIAMOND_ORE, 56, 63, false, ReqType.BLOCKS, 150000, "Đào 150,000 Block"),
            new TitleMeta("abyss_miner", "&#1B4F72&l『 &#2980B9&lᴍᴏ &#48C9B0&lᴠᴜᴄ &#1B4F72&l』", "&#2980B9&lᴍᴏ &#48C9B0&lᴠᴜᴄ", Material.REINFORCED_DEEPSLATE, 68, 68, false, ReqType.BLOCKS, 300000, "Đào 300,000 Block"),
            new TitleMeta("planet_breaker", "&#16A085&l『 &#1ABC9C&lᴘʜᴀ &#F1C40F&lʜᴀɴʜ ᴛɪɴʜ &#16A085&l』", "&#1ABC9C&lᴘʜᴀ &#FFEAA7&lʜᴀɴʜ ᴛɪɴʜ", Material.ANCIENT_DEBRIS, 82, 72, true, ReqType.BLOCKS, 500000, "Đào 500,000 Block"),
            // === 10 HẠ GỤC (Tăng độ khó: 5 -> 3,500) ===
            new TitleMeta("firstblood", "&#E55039&l『 &#FF7979&lᴋʜᴀɪ ᴅᴀᴏ &#E55039&l』", "&#E55039&lᴋʜᴀɪ &#FF7979&lᴅᴀᴏ", Material.STONE_SWORD, 10, 28, false, ReqType.KILLS, 5, "Hạ gục 5 người chơi"),
            new TitleMeta("fighter", "&#FF4757&l『 &#FF6B81&lᴄʜɪᴇɴ ʙɪɴʜ &#FF4757&l』", "&#FF4757&lᴄʜɪᴇɴ &#FF6B81&lʙɪɴʜ", Material.IRON_SWORD, 14, 34, false, ReqType.KILLS, 25, "Hạ gục 25 người chơi"),
            new TitleMeta("hunter", "&#D35400&l『 &#E17055&lᴛʜᴏ &#FAB1A0&lѕᴀɴ &#D35400&l』", "&#E17055&lᴛʜᴏ &#FAB1A0&lѕᴀɴ", Material.CROSSBOW, 20, 41, false, ReqType.KILLS, 60, "Hạ gục 60 người chơi"),
            new TitleMeta("slayer", "&#C0392B&l『 &#E74C3C&l⚔ ѕᴀᴛ &#FF7675&lᴛʜᴀɴ &#C0392B&l』", "&#E74C3C&l⚔ ѕᴀᴛ &#FF7675&lᴛʜᴀɴ", Material.DIAMOND_SWORD, 28, 48, false, ReqType.KILLS, 150, "Hạ gục 150 người chơi"),
            new TitleMeta("executioner", "&#922B21&l『 &#C0392B&l⚔ ᴅᴏ &#FF4757&lᴛᴇ &#922B21&l』", "&#C0392B&l⚔ ᴅᴏ &#FF4757&lᴛᴇ", Material.NETHERITE_AXE, 38, 54, false, ReqType.KILLS, 300, "Hạ gục 300 người chơi"),
            new TitleMeta("bloodlust", "&#7B241C&l『 &#B33939&lʜᴜʏᴇᴛ &#FF5252&lᴍᴀ &#7B241C&l』", "&#B33939&lʜᴜʏᴇᴛ &#FF5252&lᴍᴀ", Material.WITHER_ROSE, 48, 60, false, ReqType.KILLS, 500, "Hạ gục 500 người chơi"),
            new TitleMeta("reaper", "&#641E16&l『 &#C0392B&l☠ ᴛᴜ &#E74C3C&lᴛʜᴀɴ &#641E16&l』", "&#C0392B&l☠ ᴛᴜ &#E74C3C&lᴛʜᴀɴ", Material.NETHERITE_HOE, 58, 65, false, ReqType.KILLS, 800, "Hạ gục 800 người chơi"),
            new TitleMeta("warlord", "&#922B21&l『 &#E67E22&lᴄʜɪᴇɴ &#F1C40F&lᴛᴜᴏɴɢ &#922B21&l』", "&#E67E22&lᴄʜɪᴇɴ &#F1C40F&lᴛᴜᴏɴɢ", Material.NETHERITE_SWORD, 68, 69, false, ReqType.KILLS, 1200, "Hạ gục 1,200 người chơi"),
            new TitleMeta("soul_eater", "&#4A235A&l『 &#8E44AD&lᴘʜᴇ &#FF5252&lʜᴏɴ &#4A235A&l』", "&#8E44AD&lᴘʜᴇ &#FF5252&lʜᴏɴ", Material.SOUL_LANTERN, 78, 73, true, ReqType.KILLS, 2000, "Hạ gục 2,000 người chơi"),
            new TitleMeta("void_butcher", "&#2C0E37&l『 &#9B59B6&l☠ ᴅᴏ ᴛᴇ &#FF3838&lᴠᴏɪᴅ &#2C0E37&l』", "&#9B59B6&l☠ ᴅᴏ ᴛᴇ &#FF3838&lᴠᴏɪᴅ", Material.SKELETON_SKULL, 92, 77, true, ReqType.KILLS, 3500, "Hạ gục 3,500 người chơi"),
            // === 7 TOTEM (Tăng độ khó: 5 -> 500) ===
            new TitleMeta("survivor", "&#F39C12&l『 &#FFEAA7&lʙᴀᴛ ᴋʜᴜᴀᴛ &#F39C12&l』", "&#F39C12&lʙᴀᴛ &#FFEAA7&lᴋʜᴜᴀᴛ", Material.TOTEM_OF_UNDYING, 14, 38, false, ReqType.TOTEMS, 5, "Sử dụng 5 Totem"),
            new TitleMeta("resilient", "&#E67E22&l『 &#FFD32A&lᴋɪᴇɴ ᴄᴜᴏɴɢ &#E67E22&l』", "&#E67E22&lᴋɪᴇɴ &#FFD32A&lᴄᴜᴏɴɢ", Material.SHIELD, 26, 50, false, ReqType.TOTEMS, 15, "Sử dụng 15 Totem"),
            new TitleMeta("unyielding", "&#D35400&l『 &#FDCB6E&lʙᴀᴛ &#FFEAA7&lᴛᴜ &#D35400&l』", "&#D35400&lʙᴀᴛ &#FFEAA7&lᴛᴜ", Material.GOLDEN_APPLE, 40, 62, false, ReqType.TOTEMS, 35, "Sử dụng 35 Totem"),
            new TitleMeta("titan", "&#B7950B&l『 &#F1C40F&lᴄᴜ &#E67E22&lᴛʜᴀɴ &#B7950B&l』", "&#F1C40F&lᴄᴜ &#E67E22&lᴛʜᴀɴ", Material.ENCHANTED_GOLDEN_APPLE, 54, 68, false, ReqType.TOTEMS, 75, "Sử dụng 75 Totem"),
            new TitleMeta("immortal", "&#CA6F1E&l『 &#F5B041&l✦ ᴠɪɴʜ &#FFF2B2&lʜᴀɴɢ &#CA6F1E&l』", "&#F5B041&l✦ ᴠɪɴʜ &#FFF2B2&lʜᴀɴɢ", Material.GOLDEN_HELMET, 66, 72, false, ReqType.TOTEMS, 150, "Sử dụng 150 Totem"),
            new TitleMeta("phoenix", "&#C0392B&l『 &#E67E22&lᴘʜᴜᴏɴɢ &#FFE066&lʜᴏᴀɴɢ &#C0392B&l』", "&#E67E22&lᴘʜᴜᴏɴɢ &#FFE066&lʜᴏᴀɴɢ", Material.BLAZE_ROD, 80, 76, true, ReqType.TOTEMS, 300, "Sử dụng 300 Totem"),
            new TitleMeta("deathless", "&#7D6608&l『 &#F1C40F&l✦ ᴠᴏ &#FFFFFF&lᴛᴜ ✦ &#7D6608&l』", "&#F1C40F&l✦ ᴠᴏ &#FFFFFF&lᴛᴜ ✦", Material.TOTEM_OF_UNDYING, 96, 80, true, ReqType.TOTEMS, 500, "Sử dụng 500 Totem"),
            // === 14 ĐÀO THIÊN THẠCH (15 -> 10,000 lõi, đồng bộ tt.sk V13) ===
            new TitleMeta("stargazer", "&#6C5CE7&l『 &#A29BFE&lᴛɪɴʜ ᴠᴀɴ &#6C5CE7&l』", "&#6C5CE7&lᴛɪɴʜ &#A29BFE&lᴠᴀɴ", Material.FIREWORK_STAR, 16, 40, false, ReqType.METEORS, 15, "Đào 15 Thiên Thạch"),
            new TitleMeta("meteor_scout", "&#0984E3&l『 &#74B9FF&l☄ ѕᴀɴ ᴛɪɴʜ &#0984E3&l』", "&#0984E3&l☄ ѕᴀɴ &#74B9FF&lᴛɪɴʜ", Material.AMETHYST_SHARD, 22, 44, false, ReqType.METEORS, 40, "Đào 40 Thiên Thạch"),
            new TitleMeta("starcaller", "&#5F27CD&l『 &#A29BFE&l✦ ᴛʀɪᴇᴜ &#C56CF0&lᴛɪɴʜ &#5F27CD&l』", "&#5F27CD&l✦ ᴛʀɪᴇᴜ &#C56CF0&lᴛɪɴʜ", Material.ENDER_PEARL, 30, 50, false, ReqType.METEORS, 85, "Đào 85 Thiên Thạch"),
            new TitleMeta("meteorlord", "&#E26021&l『 &#FDCB6E&l☄ ᴛʜɪᴇɴ ᴛʜᴀᴄʜ &#E26021&l』", "&#E26021&l☄ ᴛʜɪᴇɴ &#FDCB6E&lᴛʜᴀᴄʜ", Material.MAGMA_CREAM, 38, 55, false, ReqType.METEORS, 150, "Đào 150 Thiên Thạch"),
            new TitleMeta("comet_hunter", "&#00A8FF&l『 &#00CEC9&l☄ ѕᴀᴏ &#81ECEC&lʙᴀɴɢ &#00A8FF&l』", "&#00A8FF&l☄ ѕᴀᴏ &#81ECEC&lʙᴀɴɢ", Material.PRISMARINE_SHARD, 46, 59, false, ReqType.METEORS, 250, "Đào 250 Thiên Thạch"),
            new TitleMeta("meteor_breaker", "&#D35400&l『 &#E67E22&lᴘʜᴀ &#FFE066&lᴛɪɴʜ &#D35400&l』", "&#D35400&lᴘʜᴀ &#FFE066&lᴛɪɴʜ", Material.FIRE_CHARGE, 54, 63, false, ReqType.METEORS, 400, "Đào 400 Thiên Thạch"),
            new TitleMeta("astral_knight", "&#8E44AD&l『 &#D980FA&l✦ ᴛɪɴʜ &#F8A5C2&lᴋʏ &#8E44AD&l』", "&#8E44AD&l✦ ᴛɪɴʜ &#F8A5C2&lᴋʏ", Material.CRYING_OBSIDIAN, 62, 66, false, ReqType.METEORS, 650, "Đào 650 Thiên Thạch"),
            new TitleMeta("nebula_warden", "&#1E3799&l『 &#4A69BD&lᴛɪɴʜ &#82CCDD&lᴠᴜᴄ &#1E3799&l』", "&#4A69BD&lᴛɪɴʜ &#82CCDD&lᴠᴜᴄ", Material.RESPAWN_ANCHOR, 70, 69, false, ReqType.METEORS, 1000, "Đào 1,000 Thiên Thạch"),
            new TitleMeta("supernova", "&#C0392B&l『 &#F39C12&l☄ ѕɪᴇᴜ &#FFEAA7&lᴛᴀɴ ᴛɪɴʜ &#C0392B&l』", "&#C0392B&l☄ ѕɪᴇᴜ &#F39C12&lᴛᴀɴ &#FFEAA7&lᴛɪɴʜ", Material.GLOWSTONE, 78, 72, true, ReqType.METEORS, 1500, "Đào 1,500 Thiên Thạch"),
            new TitleMeta("star_devourer", "&#6C5CE7&l『 &#BE2EDD&lᴘʜᴇ &#FF7979&lᴛɪɴʜ &#6C5CE7&l』", "&#6C5CE7&lᴘʜᴇ &#BE2EDD&lᴛɪɴʜ", Material.ENDER_EYE, 86, 75, true, ReqType.METEORS, 2200, "Đào 2,200 Thiên Thạch"),
            new TitleMeta("galaxy_crusher", "&#2E86DE&l『 &#9B59B6&l✦ ɴɢᴀɴ &#48DBFB&lʜᴀ &#2E86DE&l』", "&#2E86DE&l✦ ɴɢᴀɴ &#9B59B6&lʜ&#48DBFB&lᴀ", Material.LODESTONE, 94, 77, true, ReqType.METEORS, 3200, "Đào 3,200 Thiên Thạch"),
            new TitleMeta("cosmic_miner", "&#E17055&l『 &#FDCB6E&l⛏ ᴠᴜ &#00CEC9&lᴛʀᴜ &#E17055&l』", "&#E17055&l⛏ ᴠᴜ &#FDCB6E&lᴛ&#00CEC9&lʀᴜ", Material.AMETHYST_CLUSTER, 104, 79, true, ReqType.METEORS, 4500, "Đào 4,500 Thiên Thạch"),
            new TitleMeta("celestial_breaker", "&#00A8A8&l『 &#81ECEC&lᴛʜɪᴇɴ &#FFEAA7&lᴄᴜɴɢ &#00A8A8&l』", "&#00A8A8&lᴛʜɪᴇɴ &#81ECEC&lᴄ&#FFEAA7&lᴜɴɢ", Material.SEA_LANTERN, 116, 81, true, ReqType.METEORS, 6500, "Đào 6,500 Thiên Thạch"),
            new TitleMeta("void_meteor_god", "&#5B2C6F&l『 &#E056FD&l☄ ᴛɪɴʜ &#FFD32A&lᴅᴇ ☄ &#5B2C6F&l』", "&#9B59B6&l☄ ᴛɪɴʜ &#E056FD&lᴅ&#FFD32A&lᴇ ☄", Material.NETHER_STAR, 135, 84, true, ReqType.METEORS, 10000, "Đào 10,000 Thiên Thạch"),
            // === 1 CHẾ TẠO CỔ NGỮ (Tăng độ khó: 50 -> 120 mảnh) ===
            new TitleMeta("runeforged", "&#6C3483&l『 &#D980FA&l◈ ᴄᴏ &#F368E0&lɴɢᴜ ◈ &#6C3483&l』", "&#8E44AD&l◈ ᴄᴏ &#D980FA&lɴ&#F368E0&lɢᴜ ◈", Material.ECHO_SHARD, 88, 72, true, ReqType.SHARDS_CRAFT, 120, "Chế tạo bằng 120 Mảnh Cổ Ngữ"),
            // === 10 ĐẶC BIỆT & TỐI THƯỢNG (7 cũ + 3 mới) ===
            new TitleMeta("brawler", "&#BA4A00&l『 &#E67E22&lᴠᴏ &#F5B041&lѕɪ &#BA4A00&l』", "&#E67E22&lᴠᴏ &#F5B041&lѕɪ", Material.IRON_AXE, 28, 52, false, ReqType.SPECIAL, 0, "Nhiệm vụ đặc biệt"),
            new TitleMeta("wardenbane", "&#0E6251&l『 &#16A085&lᴅɪᴇᴛ &#48C9B0&lᴡᴀʀᴅᴇɴ &#0E6251&l』", "&#16A085&lᴅɪᴇᴛ &#48C9B0&lᴡᴀʀᴅᴇɴ", Material.SCULK_CATALYST, 42, 60, false, ReqType.SPECIAL, 0, "Nhiệm vụ đặc biệt"),
            new TitleMeta("duelist", "&#1F618D&l『 &#3498DB&lǫᴜʏᴇᴛ &#85C1E9&lᴅᴀᴜ &#1F618D&l』", "&#3498DB&lǫᴜʏᴇᴛ &#85C1E9&lᴅᴀᴜ", Material.TRIDENT, 46, 62, false, ReqType.SPECIAL, 0, "Nhiệm vụ đặc biệt"),
            new TitleMeta("sovereign", "&#B7950B&l『 &#F1C40F&l♛ ᴅᴇ &#FFEAA7&lᴠᴜᴏɴɢ &#B7950B&l』", "&#F1C40F&l♛ ᴅᴇ &#FFEAA7&lᴠᴜᴏɴɢ", Material.NETHERITE_HELMET, 72, 72, true, ReqType.SPECIAL, 0, "Danh hiệu Cao Quý"),
            new TitleMeta("abyssal", "&#4A235A&l『 &#8E44AD&lᴠᴜᴄ &#AF7AC5&lᴛʜᴀᴍ &#4A235A&l』", "&#8E44AD&lᴠᴜᴄ &#AF7AC5&lᴛʜᴀᴍ", Material.OBSIDIAN, 78, 75, true, ReqType.SPECIAL, 0, "Danh hiệu Vực Thẳm"),
            new TitleMeta("astral_emperor", "&#5F27CD&l『 &#48DBFB&l♛ ᴛɪɴʜ &#FFD32A&lʜᴏᴀɴɢ &#5F27CD&l』", "&#48DBFB&l♛ ᴛɪɴʜ &#FFD32A&lʜᴏᴀɴɢ", Material.HEART_OF_THE_SEA, 92, 78, true, ReqType.SPECIAL, 0, "Danh hiệu Sự Kiện / Admin"),
            new TitleMeta("chronos_king", "&#006266&l『 &#12CBC4&l❖ ᴛʜᴏɪ &#FFEAA7&lɢɪᴀɴ ❖ &#006266&l』", "&#12CBC4&l❖ ᴛʜᴏɪ &#FFEAA7&lɢɪᴀɴ ❖", Material.CLOCK, 102, 80, true, ReqType.SPECIAL, 0, "Danh hiệu Độc Quyền / Admin"),
            new TitleMeta("nocturne_emperor", "&#4A148C&l『 &#9B59B6&l♛ ᴅᴀ &#E056FD&lᴅᴇ &#4A148C&l』", "&#9B59B6&l♛ ᴅᴀ &#E056FD&lᴅᴇ", Material.CHORUS_FRUIT, 115, 82, true, ReqType.SPECIAL, 0, "Tối Thượng: Nocturne Emperor"),
            new TitleMeta("eclipse_monarch", "&#922B21&l『 &#FF5252&l✦ ɴʜᴀᴛ &#FFB142&lᴛʜᴜᴄ ✦ &#922B21&l』", "&#FF5252&l✦ ɴʜᴀᴛ &#FFB142&lᴛʜᴜᴄ ✦", Material.NETHER_STAR, 140, 85, true, ReqType.SPECIAL, 0, "Tối Thượng: Eclipse Monarch"),
            new TitleMeta("void_singularity", "&#2C0E37&l『 &#8E44AD&l❖ ᴋʏ &#E056FD&lᴅɪ ᴅɪᴇᴍ ❖ &#2C0E37&l』", "&#9B59B6&l❖ ᴋʏ &#E056FD&lᴅɪ &#FFD32A&lᴅɪᴇᴍ ❖", Material.END_CRYSTAL, 160, 86, true, ReqType.SPECIAL, 0, "Danh hiệu Huyền Thoại / Admin")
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
        if ("meteor_150".equals(lower)) return "meteorlord";
        return lower;
    }

    private FileConfiguration cfg() {
        return plugin.getConfig();
    }

    private double getMaxDrPercent() {
        return Math.max(10.0, Math.min(95.0, cfg().getDouble("settings.max-dr-percent", DEFAULT_MAX_DR_PERCENT)));
    }

    private int getMaxStars() {
        return Math.max(1, Math.min(5, cfg().getInt("star-upgrade.max-stars", 3)));
    }

    private double getHpPerStar() {
        return Math.max(0.0, cfg().getDouble("star-upgrade.hp-per-star", 5.0));
    }

    private double getDrPerStar() {
        return Math.max(0.0, cfg().getDouble("star-upgrade.dr-per-star", 1.5));
    }

    private int getShardsRequired() {
        return Math.max(1, cfg().getInt("crafting.shards-required", 120));
    }

    private String overridePath(String normId, String field) {
        return "title-overrides." + normId + "." + field;
    }

    public List<TitleMeta> getCatalog() { return CATALOG; }

    public TitleMeta getMeta(String id) {
        String norm = normalizeId(id);
        TitleMeta base = META_MAP.get(norm);
        if (base == null) return null;
        FileConfiguration c = cfg();
        if (!c.contains("title-overrides." + norm)) return base;
        String tag = c.getString(overridePath(norm, "tag"), base.tag());
        String disp = c.getString(overridePath(norm, "display-name"), base.displayName());
        double hp = c.getDouble(overridePath(norm, "hp"), base.hp());
        double dr = c.getDouble(overridePath(norm, "dr"), base.dr());
        boolean spd = c.getBoolean(overridePath(norm, "speed"), base.speed());
        int req = c.getInt(overridePath(norm, "req"), base.reqAmount());
        String reqText = c.getString(overridePath(norm, "req-text"), base.reqText());
        return new TitleMeta(base.id(), tag, disp, base.icon(), hp, dr, spd, base.reqType(), req, reqText);
    }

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
        if ("nocturne_emperor".equals(normId)) return cfg().getDouble("ultimate-quests.nocturne-emperor.hp", meta != null ? meta.hp() : 115.0);
        if ("eclipse_monarch".equals(normId)) return cfg().getDouble("ultimate-quests.eclipse-monarch.hp", meta != null ? meta.hp() : 140.0);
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
        return getBaseHp(id) + (getStarFor(d, id) * getHpPerStar());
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

    private boolean meetsUltimateQuest(PlayerData d, String normId) {
        if (d == null || !cfg().getBoolean("ultimate-quests.auto-unlock", true)) return false;
        String sectionKey = switch (normId) {
            case "nocturne_emperor" -> "ultimate-quests.nocturne-emperor";
            case "eclipse_monarch" -> "ultimate-quests.eclipse-monarch";
            default -> null;
        };
        if (sectionKey == null) return false;
        ConfigurationSection sec = cfg().getConfigurationSection(sectionKey);
        if (sec == null) return false;
        if (d.getTotems() < sec.getInt("totems", 999999)) return false;
        if (d.getBlocks() < sec.getInt("blocks", 99999999)) return false;
        if (d.getMeteors() < sec.getInt("meteors", 999999)) return false;
        if (d.getKills() < sec.getInt("kills", 999999)) return false;
        return true;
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
            case SPECIAL -> meetsUltimateQuest(d, meta.id());
            case RANK, SHARDS_CRAFT -> false;
        };
    }

    public double getDamageReductionPercent(Player victim) {
        if (victim == null) return 0.0;
        String equipped = resolveEquippedId(victim);
        if (equipped.isEmpty() || (getMeta(equipped) == null && getRegistryDef(equipped) == null)) return 0.0;
        PlayerData d = plugin.getDataManager().getData(victim.getUniqueId());
        double total = getBaseDr(equipped) + (getStarFor(d, equipped) * getDrPerStar());
        return Math.min(getMaxDrPercent(), total);
    }

    public double applyDamageReduction(Player victim, double incomingDamage) {
        if (incomingDamage <= 0.0) return 0.0;
        double pct = getDamageReductionPercent(victim);
        return pct <= 0.0 ? incomingDamage : Math.max(MIN_DAMAGE, incomingDamage * (1.0 - (pct / 100.0)));
    }

    // Giu 0.0 de an toan voi moi CombatListener (tranh cong nham % thanh sat thuong co dinh)
    public double getBonusDamage(Player attacker) { return 0.0; }

    public double getMasteryDmg(Player p) {
        if (p == null) return 0.0;
        int owned = getOwnedCount(p);
        double best = 0.0;
        ConfigurationSection sec = cfg().getConfigurationSection("mastery");
        if (sec == null) return 0.0;
        for (String key : sec.getKeys(false)) {
            ConfigurationSection tier = sec.getConfigurationSection(key);
            if (tier == null) continue;
            if (owned >= tier.getInt("owned", 9999)) {
                best = Math.max(best, tier.getDouble("dmg-percent", 0.0));
            }
        }
        return best;
    }

    public double getMasteryHp(Player p) {
        if (p == null || !cfg().getBoolean("settings.enable-mastery-hp", true)) return 0.0;
        int owned = getOwnedCount(p);
        double best = 0.0;
        ConfigurationSection sec = cfg().getConfigurationSection("mastery");
        if (sec == null) return 0.0;
        for (String key : sec.getKeys(false)) {
            ConfigurationSection tier = sec.getConfigurationSection(key);
            if (tier == null) continue;
            if (owned >= tier.getInt("owned", 9999)) {
                best = Math.max(best, tier.getDouble("hp", 0.0));
            }
        }
        return best;
    }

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
        double masteryHp = getMasteryHp(p);
        if (tag.isEmpty()) {
            syncHpModifier(p, masteryHp);
            syncSpeedEffect(p, false);
            refreshVisualName(p, "");
            return;
        }
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        double bonusHp = getBaseHp(equipped) + (getStarFor(d, equipped) * getHpPerStar()) + masteryHp;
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
        syncHpModifier(p, getMasteryHp(p));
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
        double titleHp = getBaseHp(id) + (getStarFor(d, id) * getHpPerStar());
        double masteryHp = getMasteryHp(p);
        String spdTxt = hasSpeed(id) ? " &8| &eSpeed I" : "";
        String mTxt = masteryHp > 0 ? " &7(+&f" + df.format(masteryHp) + " Mastery&7)" : "";
        p.sendMessage(colorHex(PREFIX + "&aĐã trang bị " + tag + " &8(&bGiảm " + df.format(red) + "% ST &8| &a+" + df.format(titleHp) + " HP" + mTxt + spdTxt + "&8)"));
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
        int maxStars = getMaxStars();
        int cur = getStarFor(d, eq);
        if (cur >= maxStars) {
            p.sendMessage(colorHex(PREFIX + "&eDanh hiệu này đã đạt tối đa &6" + "★".repeat(maxStars) + "&e."));
            return;
        }
        int nextStar = cur + 1;
        if (cfg().getBoolean("star-upgrade.check-cost", true) && !isAdmin(p)) {
            int reqK = cfg().getInt("star-upgrade.cost-per-star.kills", 60) * nextStar;
            int reqB = cfg().getInt("star-upgrade.cost-per-star.blocks", 15000) * nextStar;
            int reqM = cfg().getInt("star-upgrade.cost-per-star.meteors", 25) * nextStar;
            if (d.getKills() < reqK || d.getBlocks() < reqB || d.getMeteors() < reqM) {
                p.sendMessage(colorHex(PREFIX + "&cChưa đủ điều kiện nâng &6" + nextStar + "★&c! Cần: "
                        + "&f" + d.getKills() + "/" + reqK + " Kill &8| "
                        + "&f" + d.getBlocks() + "/" + reqB + " Block &8| "
                        + "&f" + d.getMeteors() + "/" + reqM + " Thiên Thạch"));
                return;
            }
        }
        Map<String, Integer> starsMap = d.getStars();
        if (starsMap != null) starsMap.put(eq, nextStar);
        saveDataSafe(p, d, true);
        applyStats(p);
        p.playSound(p.getLocation(), "entity.player.levelup", 0.7f, 1.3f);
        p.sendMessage(colorHex(PREFIX + "&aĐã nâng lên &6" + nextStar + "/" + maxStars + "★&a! &8(&bGiảm " + df.format(getDamageReductionPercent(p)) + "% ST &8| &a+" + df.format(getHpBonus(p, eq)) + " HP&8)"));
    }

    public void craftSecretTitle(Player p) {
        if (p == null) return;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) return;
        if (hasUnlockedTitle(p, "runeforged")) {
            p.sendMessage(colorHex(PREFIX + "&eBạn đã sở hữu danh hiệu " + resolvePrettyTag("runeforged") + " &erồi!"));
            equip(p, "runeforged");
            return;
        }
        int req = getShardsRequired();
        int shards = d.getShards();
        if (shards < req) {
            p.sendMessage(colorHex(PREFIX + "&cBạn cần &e" + req + " &cMảnh Cổ Ngữ (hiện có: &f" + shards + "&c)."));
            return;
        }
        d.setShards(shards - req);
        unlockInternal(p, "runeforged", false);
        saveDataSafe(p, d, true);
        p.playSound(p.getLocation(), "ui.toast.challenge_complete", 0.8f, 1.1f);
        equip(p, "runeforged");
    }

    public void checkQuests(Player p) {
        checkQuests(p, cfg().getBoolean("settings.notify-unlock", true));
    }

    private void checkQuests(Player p, boolean notify) {
        if (p == null) return;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) return;
        List<TitleMeta> newlyUnlocked = new ArrayList<>();
        for (TitleMeta meta : CATALOG) {
            if (meetsRequirement(d, meta.id()) && unlockInternal(p, meta.id(), false)) {
                newlyUnlocked.add(meta);
            }
        }
        if (!newlyUnlocked.isEmpty()) {
            saveDataSafe(p, d, false);
            if (notify) {
                if (newlyUnlocked.size() <= 3) {
                    for (TitleMeta m : newlyUnlocked) {
                        p.sendMessage(colorHex(PREFIX + "&a✦ Đã mở khóa danh hiệu mới: " + m.tag() + " &7(" + m.reqText() + ")"));
                    }
                } else {
                    p.sendMessage(colorHex(PREFIX + "&a✦ Đã mở khóa thêm &e" + newlyUnlocked.size() + " &adanh hiệu mới! Gõ &f/title &ađể xem."));
                }
                p.playSound(p.getLocation(), "entity.player.levelup", 0.6f, 1.4f);
            }
        }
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
        checkQuests(p, false);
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
        return val == null ? 0 : Math.max(0, Math.min(getMaxStars(), val));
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
