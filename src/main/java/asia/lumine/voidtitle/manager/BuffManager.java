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
            String id,
            String tag,
            String displayName,
            Material icon,
            double hp,
            double dr,
            boolean speed,
            ReqType reqType,
            int reqAmount,
            String reqText
    ) {}

    private static final Pattern HEX_BRACKET = Pattern.compile("<#([A-Fa-f0-9]{6})>");
    private static final Pattern HEX_AMP = Pattern.compile("&#([A-Fa-f0-9]{6})");
    private static final Set<String> RANK_TITLES = Set.of("vip", "mvp", "legendary", "god", "celestial", "cosmic", "void");
    private static final List<String> RANK_PRIORITY = List.of("void", "cosmic", "celestial", "god", "legendary", "mvp", "vip");

    public static final List<TitleMeta> CATALOG = List.of(
            // === 7 DANH HIỆU RANK (Nhận cả rank vĩnh viễn lẫn 3d/7d từ /menu) ===
            new TitleMeta("vip", "&#F9CA24&l『 &#FFE066&lᴠɪᴘ &#F9CA24&l』", "&#FFE066&lᴠɪᴘ", Material.GOLD_INGOT, 14, 40, false, ReqType.RANK, 0, "Sở hữu Rank VIP"),
            new TitleMeta("mvp", "&#22A6B3&l『 &#7ED6DF&lᴍᴠᴘ &#22A6B3&l』", "&#7ED6DF&lᴍᴠᴘ", Material.DIAMOND, 20, 45, false, ReqType.RANK, 0, "Sở hữu Rank MVP"),
            new TitleMeta("legendary", "&#F0932B&l『 &#FFBE76&lʟᴇɢᴇɴᴅ &#F0932B&l』", "&#FFBE76&lʟᴇɢᴇɴᴅ", Material.BLAZE_POWDER, 28, 50, false, ReqType.RANK, 0, "Sở hữu Rank LEGEND"),
            new TitleMeta("god", "&#EB4D4B&l『 &#FF7979&lɢᴏᴅ &#EB4D4B&l』", "&#FF7979&lɢᴏᴅ", Material.NETHERITE_SWORD, 36, 55, false, ReqType.RANK, 0, "Sở hữu Rank GOD"),
            new TitleMeta("celestial", "&#00CEC9&l『 &#81ECEC&lᴄᴇʟᴇѕᴛɪᴀʟ &#00CEC9&l』", "&#81ECEC&lᴄᴇʟᴇѕᴛɪᴀʟ", Material.BEACON, 44, 60, true, ReqType.RANK, 0, "Sở hữu Rank CELESTIAL"),
            new TitleMeta("cosmic", "&#E26021&l『 &#FF9F43&lᴄᴏѕᴍɪᴄ &#E26021&l』", "&#FF9F43&lᴄᴏѕᴍɪᴄ", Material.DRAGON_EGG, 52, 66, true, ReqType.RANK, 0, "Sở hữu Rank COSMIC"),
            new TitleMeta("void", "&#9B59B6&l『 &#D980FA&lᴠᴏɪᴅ &#E056FD✦ &#9B59B6&l』", "&#D980FA&lᴠᴏɪᴅ &d✦", Material.DRAGON_HEAD, 64, 72, false, ReqType.RANK, 0, "Sở hữu Rank VOID"),

            // === 7 DANH HIỆU MỚI - SIÊU DỄ CÀY ===
            new TitleMeta("rookie", "&#7BED9F&l『 &#2ED573ᴋʜᴏɪ ɴɢʜɪᴇᴘ &#7BED9F&l』", "&#2ED573&lᴋʜᴏɪ ɴɢʜɪᴇᴘ", Material.WOODEN_PICKAXE, 6, 24, false, ReqType.BLOCKS, 100, "Đào 100 Block"),
            new TitleMeta("novice_miner", "&#70A1FF&l『 &#1E90FFᴛʜᴏ ᴍᴏ &#70A1FF&l』", "&#1E90FF&lᴛʜᴏ ᴍᴏ", Material.IRON_PICKAXE, 8, 30, false, ReqType.BLOCKS, 250, "Đào 250 Block"),
            new TitleMeta("firstblood", "&#FF9F43&l『 &#FF5252ᴋʜᴀɪ ᴅᴀᴏ &#FF9F43&l』", "&#FF5252&lᴋʜᴀɪ ᴅᴀᴏ", Material.STONE_SWORD, 8, 28, false, ReqType.KILLS, 1, "Hạ gục 1 người chơi"),
            new TitleMeta("fighter", "&#FF6B81&l『 &#FF4757ᴄʜɪᴇɴ ʙɪɴʜ &#FF6B81&l』", "&#FF4757&lᴄʜɪᴇɴ ʙɪɴʜ", Material.IRON_SWORD, 10, 34, false, ReqType.KILLS, 5, "Hạ gục 5 người chơi"),
            new TitleMeta("survivor", "&#FFEAA7&l『 &#FDCB6Eʙᴀᴛ ᴋʜᴜᴀᴛ &#FFEAA7&l』", "&#FDCB6E&lʙᴀᴛ ᴋʜᴜᴀᴛ", Material.TOTEM_OF_UNDYING, 12, 36, false, ReqType.TOTEMS, 1, "Sử dụng 1 Totem"),
            new TitleMeta("stargazer", "&#A29BFE&l『 &#6C5CE7ᴛɪɴʜ ᴠᴀɴ &#A29BFE&l』", "&#A29BFE&lᴛɪɴʜ ᴠᴀɴ", Material.FIREWORK_STAR, 16, 40, false, ReqType.METEORS, 5, "Đào 5 Thiên Thạch"),
            new TitleMeta("resilient", "&#FFD32A&l『 &#FFA801ᴋɪᴇɴ ᴄᴜᴏɴɢ &#FFD32A&l』", "&#FFD32A&lᴋɪᴇɴ ᴄᴜᴏɴɢ", Material.SHIELD, 24, 52, false, ReqType.TOTEMS, 5, "Sử dụng 5 Totem"),

            // === 7 DANH HIỆU TRUNG CẤP ===
            new TitleMeta("digger", "&#55EFC4&l『 &#00B894ᴅᴀᴏ ᴠᴀɴɢ &#55EFC4&l』", "&#00B894&lᴅᴀᴏ ᴠᴀɴɢ", Material.GOLDEN_PICKAXE, 12, 40, false, ReqType.BLOCKS, 500, "Đào 500 Block"),
            new TitleMeta("excavator", "&#0984E3&l『 &#74B9FFᴘʜᴀ ɴᴜɪ &#0984E3&l』", "&#74B9FF&lᴘʜᴀ ɴᴜɪ", Material.DIAMOND_PICKAXE, 22, 46, false, ReqType.BLOCKS, 2500, "Đào 2,500 Block"),
            new TitleMeta("worldbreaker", "&#00B894&l『 &#FFEAA7ᴅɪᴇᴛ ᴛʜᴇ &#00B894&l』", "&#00B894&lᴅɪᴇᴛ ᴛʜᴇ", Material.NETHERITE_PICKAXE, 30, 52, false, ReqType.BLOCKS, 10000, "Đào 10,000 Block"),
            new TitleMeta("hunter", "&#E17055&l『 &#FAB1A0ᴛʜᴏ ѕᴀɴ &#E17055&l』", "&#E17055&lᴛʜᴏ ѕᴀɴ", Material.CROSSBOW, 12, 40, false, ReqType.KILLS, 10, "Hạ gục 10 người chơi"),
            new TitleMeta("slayer", "&#D63031&l『 &#FF7675ѕᴀᴛ ᴛʜᴀɴ &#D63031&l』", "&#FF7675&lѕᴀᴛ ᴛʜᴀɴ", Material.DIAMOND_SWORD, 22, 46, false, ReqType.KILLS, 50, "Hạ gục 50 người chơi"),
            new TitleMeta("executioner", "&#C0392B&l『 &#FF4757ᴅᴏ ᴛᴇ &#C0392B&l』", "&#FF4757&lᴅᴏ ᴛᴇ", Material.NETHERITE_AXE, 30, 52, false, ReqType.KILLS, 150, "Hạ gục 150 người chơi"),
            new TitleMeta("unyielding", "&#FDCB6E&l『 &#E17055ʙᴀᴛ ᴛᴜ &#FDCB6E&l』", "&#FDCB6E&lʙᴀᴛ ᴛᴜ", Material.GOLDEN_APPLE, 44, 70, false, ReqType.TOTEMS, 10, "Sử dụng 10 Totem"),

            // === 7 DANH HIỆU CAO CẤP & CỔ NGỮ ===
            new TitleMeta("bloodlust", "&#B33939&l『 &#FF5252ʜᴜʏᴇᴛ ᴍᴀ &#B33939&l』", "&#FF5252&lʜᴜʏᴇᴛ ᴍᴀ", Material.WITHER_ROSE, 42, 60, false, ReqType.KILLS, 250, "Hạ gục 250 người chơi"),
            new TitleMeta("starcaller", "&#6C5CE7&l『 &#A29BFEᴛʀɪᴇᴜ ᴛɪɴʜ &#6C5CE7&l』", "&#A29BFE&lᴛʀɪᴇᴜ ᴛɪɴʜ", Material.ENDER_PEARL, 38, 58, false, ReqType.METEORS, 25, "Đào 25 Thiên Thạch"),
            new TitleMeta("meteorlord", "&#E26021&l『 &#FDCB6Eᴛʜɪᴇɴ ᴛʜᴀᴄʜ &#E26021&l』", "&#FDCB6E&lᴛʜɪᴇɴ ᴛʜᴀᴄʜ", Material.MAGMA_CREAM, 46, 62, false, ReqType.METEORS, 85, "Đào 85 Thiên Thạch"),
            new TitleMeta("runeforged", "&#8E44AD&l『 &#F368E0ᴄᴏ ɴɢᴜ &#8E44AD&l』", "&#F368E0&lᴄᴏ ɴɢᴜ", Material.ECHO_SHARD, 70, 68, false, ReqType.SHARDS_CRAFT, 50, "Chế tạo bằng 50 Mảnh Cổ Ngữ"),
            new TitleMeta("titan", "&#E67E22&l『 &#F1C40Fᴄᴜ ᴛʜᴀɴ &#E67E22&l』", "&#F1C40F&lᴄᴜ ᴛʜᴀɴ", Material.ENCHANTED_GOLDEN_APPLE, 56,
