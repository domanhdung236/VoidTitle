package asia.lumine.voidtitle.manager;

import asia.lumine.voidtitle.model.TitleDef;
import org.bukkit.Material;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class TitleRegistry {

    private final Map<String, TitleDef> titles = new LinkedHashMap<>();

    public TitleRegistry() {
        // =========================================================================
        // TRANG 1: 7 RANK (xếp đối xứng kim cương: 19, 21, 23, 25 / 29, 31, 33)
        // =========================================================================
        reg("vip",       "&#F6B93B&l『 &#FFE066&lᴠɪᴘ &#F6B93B&l』",                        "&#F6B93B&lᴠ&#FFE066&lɪ&#FFF2B2&lᴘ",                      1, 19, Material.GOLD_INGOT,      0.0, 16, "&a20.000đ",  "&aVIP",         "", "", "Giảm 40% sát thương khi bị đánh + Khởi đầu rank");
        reg("mvp",       "&#0A7E8C&l『 &#48DBFB&lᴍᴠᴘ &#0A7E8C&l』",                        "&#0A7E8C&lᴍ&#22A6B3&lᴠ&#7ED6DF&lᴘ",                      1, 21, Material.DIAMOND,         0.0, 24, "&b50.000đ",  "&bMVP",         "", "", "Giảm 46% sát thương khi bị đánh + Máu ổn định");
        reg("legendary", "&#D35400&l『 &#F39C12&lʟᴇɢ&#FFBE76&lᴇɴᴅ &#D35400&l』",          "&#D35400&lʟᴇ&#F39C12&lɢᴇ&#FFBE76&lɴᴅ",                    1, 23, Material.BLAZE_POWDER,    0.0, 34, "&6100.000đ", "&6Huyền Thoại", "", "", "Giảm 52% sát thương khi bị đánh + Chiến binh huyền thoại");
        reg("god",       "&#B33939&l『 &#EB4D4B&lɢ&#FF7979&lᴏᴅ &#B33939&l』",             "&#B33939&lɢ&#EB4D4B&lᴏ&#FF7979&lᴅ",                      1, 25, Material.NETHERITE_SWORD, 0.0, 44, "&c200.000đ", "&cThần Thánh",  "", "", "Giảm 58% sát thương khi bị đánh + Khí chất đấu trường");
        reg("celestial", "&#00A8A8&l『 &#00CEC9&lᴄᴇʟᴇ&#81ECEC&lѕᴛɪᴀʟ &#00A8A8&l』",       "&#00A8A8&lᴄᴇʟᴇ&#00CEC9&lѕᴛ&#81ECEC&lɪᴀʟ",                1, 29, Material.BEACON,          0.0, 54, "&d300.000đ", "&dTinh Vân",    "", "", "Giảm 63% sát thương khi bị đánh + Tốc độ I");
        reg("cosmic",    "&#C0392B&l『 &#E67E22&lᴄᴏ&#FFBE76&lѕᴍɪᴄ &#C0392B&l』",          "&#C0392B&lᴄᴏ&#E67E22&lѕᴍ&#FFBE76&lɪᴄ",                    1, 31, Material.DRAGON_EGG,      0.0, 66, "&9400.000đ", "&9Vũ Trụ",      "", "", "Giảm 69% sát thương khi bị đánh + Tốc độ I");
        reg("void",      "&#5B2C6F&l『 &#9B59B6&lᴠᴏ&#D980FA&lɪᴅ &#E056FD✦ &#5B2C6F&l』",  "&#6C3483&lᴠ&#9B59B6&lᴏ&#D980FA&lɪ&#E056FD&lᴅ &d✦",      1, 33, Material.DRAGON_HEAD,     0.0, 80, "&5500.000đ", "&5Hư Không",    "", "", "Giảm 75% sát thương khi bị đánh + Tốc độ I");

        // =========================================================================
        // TRANG 2: 9 ĐÀO BLOCK (10..16, 21, 23) + 7 TOTEM (28..34)
        // =========================================================================
        reg("rookie",         "&#2ED573&l『 &#7BED9F&lᴋʜᴏɪ ɴɢʜɪᴇᴘ &#2ED573&l』",              "&#2ED573&lᴋʜᴏɪ &#7BED9F&lɴɢʜɪᴇᴘ",   2, 10, Material.WOODEN_PICKAXE,        0.0, 8,  "", "&aDễ",         "Đào 500 Block",      "", "Giảm 26% ST + Khởi đầu thợ mỏ");
        reg("novice_miner",   "&#1E90FF&l『 &#70A1FF&lᴛʜᴏ ᴍᴏ &#1E90FF&l』",                   "&#1E90FF&lᴛʜᴏ &#70A1FF&lᴍᴏ",        2, 11, Material.STONE_PICKAXE,         0.0, 12, "", "&aDễ",         "Đào 2.000 Block",    "", "Giảm 32% ST + Đào mỏ chuyên cần");
        reg("digger",         "&#00B894&l『 &#55EFC4&l⛏ ᴅᴀᴏ ᴠᴀɴɢ &#00B894&l』",               "&#00B894&l⛏ ᴅᴀᴏ &#55EFC4&lᴠᴀɴɢ",    2, 12, Material.GOLDEN_PICKAXE,        0.0, 18, "", "&aDễ",         "Đào 5.000 Block",    "", "Giảm 38% ST + Đào vàng nhanh tay");
        reg("excavator",      "&#0984E3&l『 &#74B9FF&l⛏ ᴘʜᴀ ɴᴜɪ &#0984E3&l』",                "&#0984E3&l⛏ ᴘʜᴀ &#74B9FF&lɴᴜɪ",     2, 13, Material.IRON_PICKAXE,          0.0, 26, "", "&eTrung bình", "Đào 15.000 Block",   "", "Giảm 45% ST + Khai quật hầm mỏ");
        reg("worldbreaker",   "&#00B894&l『 &#55EFC4&lᴅɪᴇᴛ &#FFEAA7&lᴛʜᴇ &#00B894&l』",       "&#00B894&lᴅɪᴇᴛ &#FFEAA7&lᴛʜᴇ",      2, 14, Material.DIAMOND_PICKAXE,       0.0, 36, "", "&6Khó",        "Đào 40.000 Block",   "", "Giảm 52% ST + Phá vỡ tầng đá");
        reg("core_digger",    "&#2C3E50&l『 &#7F8C8D&l⛏ ᴋʜᴏᴀɴ &#00CEC9&lʟᴏɪ &#2C3E50&l』",   "&#7F8C8D&lᴋʜᴏᴀɴ &#00CEC9&lʟᴏɪ",     2, 15, Material.NETHERITE_PICKAXE,     0.0, 46, "", "&6Khó",        "Đào 80.000 Block",   "", "Giảm 58% ST + Khoan sâu lõi đất");
        reg("earthshaker",    "&#B7950B&l『 &#F1C40F&lᴅɪᴀ &#F39C12&lᴄʜᴀɴ &#B7950B&l』",       "&#B7950B&lᴅɪᴀ &#F1C40F&lᴄʜ&#F39C12&lᴀɴ", 2, 16, Material.DEEPSLATE_DIAMOND_ORE, 0.0, 56, "", "&cRất khó",    "Đào 150.000 Block",  "", "Giảm 63% ST + Rung chuyển địa cầu");
        reg("abyss_miner",    "&#1B4F72&l『 &#2980B9&lᴍᴏ &#48C9B0&lᴠᴜᴄ &#1B4F72&l』",         "&#2980B9&lᴍᴏ &#48C9B0&lᴠᴜᴄ",        2, 21, Material.REINFORCED_DEEPSLATE,  0.0, 68, "", "&4Siêu khó",   "Đào 300.000 Block",  "", "Giảm 68% ST + Thợ mỏ vực thẳm");
        reg("planet_breaker", "&#16A085&l『 &#1ABC9C&lᴘʜᴀ &#F1C40F&lʜᴀɴʜ ᴛɪɴʜ &#16A085&l』", "&#1ABC9C&lᴘʜᴀ &#FFEAA7&lʜᴀɴʜ ᴛɪɴʜ", 2, 23, Material.ANCIENT_DEBRIS,        0.0, 82, "", "&5Huyền thoại","Đào 500.000 Block",  "", "Giảm 72% ST + Tốc độ I");

        reg("survivor",   "&#F39C12&l『 &#FFEAA7&lʙᴀᴛ ᴋʜᴜᴀᴛ &#F39C12&l』",               "&#F39C12&lʙᴀᴛ &#FFEAA7&lᴋʜᴜᴀᴛ",     2, 28, Material.TOTEM_OF_UNDYING,       0.0, 14, "", "&aDễ",         "Sử dụng 5 Totem",   "", "Giảm 38% ST + Sức sống bền bỉ");
        reg("resilient",  "&#E67E22&l『 &#FFD32A&lᴋɪᴇɴ ᴄᴜᴏɴɢ &#E67E22&l』",              "&#E67E22&lᴋɪᴇɴ &#FFD32A&lᴄᴜᴏɴɢ",    2, 29, Material.SHIELD,                 0.0, 26, "", "&eTrung bình", "Sử dụng 15 Totem",  "", "Giảm 50% ST + Khiên chắn kiên cố");
        reg("unyielding", "&#D35400&l『 &#FDCB6E&lʙᴀᴛ &#FFEAA7&lᴛᴜ &#D35400&l』",         "&#D35400&lʙᴀᴛ &#FFEAA7&lᴛᴜ",        2, 30, Material.GOLDEN_APPLE,           0.0, 40, "", "&6Khó",        "Sử dụng 35 Totem",  "", "Giảm 62% ST + Siêu lì đòn");
        reg("titan",      "&#B7950B&l『 &#F1C40F&lᴄᴜ &#E67E22&lᴛʜᴀɴ &#B7950B&l』",       "&#F1C40F&lᴄᴜ &#E67E22&lᴛʜᴀɴ",       2, 31, Material.ENCHANTED_GOLDEN_APPLE, 0.0, 54, "", "&cRất khó",    "Sử dụng 75 Totem",  "", "Giảm 68% ST + Thể chất cự thần");
        reg("immortal",   "&#CA6F1E&l『 &#F5B041&l✦ ᴠɪɴʜ &#FFF2B2&lʜᴀɴɢ &#CA6F1E&l』",   "&#F5B041&l✦ ᴠɪɴʜ &#FFF2B2&lʜᴀɴɢ",   2, 32, Material.GOLDEN_HELMET,          0.0, 66, "", "&4Siêu khó",   "Sử dụng 150 Totem", "", "Giảm 72% ST + Hộ thể vĩnh hằng");
        reg("phoenix",    "&#C0392B&l『 &#E67E22&lᴘʜᴜᴏɴɢ &#FFE066&lʜᴏᴀɴɢ &#C0392B&l』",  "&#E67E22&lᴘʜᴜᴏɴɢ &#FFE066&lʜᴏᴀɴɢ",  2, 33, Material.BLAZE_ROD,              0.0, 80, "", "&5Huyền thoại","Sử dụng 300 Totem", "", "Giảm 76% ST + Tốc độ I");
        reg("deathless",  "&#7D6608&l『 &#F1C40F&l✦ ᴠᴏ &#FFFFFF&lᴛᴜ ✦ &#7D6608&l』",      "&#F1C40F&l✦ ᴠᴏ &#FFFFFF&lᴛᴜ ✦",     2, 34, Material.TOTEM_OF_UNDYING,       0.0, 96, "", "&dBất tử",     "Sử dụng 500 Totem", "", "Giảm 80% ST + Tốc độ I");

        // =========================================================================
        // TRANG 3: 10 HẠ GỤC (căn giữa: 20..24 / 29..33)
        // =========================================================================
        reg("firstblood",   "&#E55039&l『 &#FF7979&lᴋʜᴀɪ ᴅᴀᴏ &#E55039&l』",              "&#E55039&lᴋʜᴀɪ &#FF7979&lᴅᴀᴏ",     3, 20, Material.STONE_SWORD,    0.0, 10, "", "&aDễ",         "Hạ gục 5 người chơi",     "", "Giảm 28% ST + Bước đầu đấu trường");
        reg("fighter",      "&#FF4757&l『 &#FF6B81&lᴄʜɪᴇɴ ʙɪɴʜ &#FF4757&l』",            "&#FF4757&lᴄʜɪᴇɴ &#FF6B81&lʙɪɴʜ",   3, 21, Material.IRON_SWORD,     0.0, 14, "", "&aDễ",         "Hạ gục 25 người chơi",    "", "Giảm 34% ST + Chiến binh dũng mãnh");
        reg("hunter",       "&#D35400&l『 &#E17055&lᴛʜᴏ &#FAB1A0&lѕᴀɴ &#D35400&l』",     "&#E17055&lᴛʜᴏ &#FAB1A0&lѕᴀɴ",      3, 22, Material.CROSSBOW,       0.0, 20, "", "&eTrung bình", "Hạ gục 60 người chơi",    "", "Giảm 41% ST + Tăng HP PvP");
        reg("slayer",       "&#C0392B&l『 &#E74C3C&l⚔ ѕᴀᴛ &#FF7675&lᴛʜᴀɴ &#C0392B&l』",  "&#E74C3C&l⚔ ѕᴀᴛ &#FF7675&lᴛʜᴀɴ",   3, 23, Material.DIAMOND_SWORD,  0.0, 28, "", "&eTrung bình", "Hạ gục 150 người chơi",   "", "Giảm 48% ST + Sát thần đấu trường");
        reg("executioner",  "&#922B21&l『 &#C0392B&l⚔ ᴅᴏ &#FF4757&lᴛᴇ &#922B21&l』",     "&#C0392B&l⚔ ᴅᴏ &#FF4757&lᴛᴇ",      3, 24, Material.NETHERITE_AXE,  0.0, 38, "", "&6Khó",        "Hạ gục 300 người chơi",   "", "Giảm 54% ST + Uy áp đao phủ");
        reg("bloodlust",    "&#7B241C&l『 &#B33939&lʜᴜʏᴇᴛ &#FF5252&lᴍᴀ &#7B241C&l』",    "&#B33939&lʜᴜʏᴇᴛ &#FF5252&lᴍᴀ",     3, 29, Material.WITHER_ROSE,    0.0, 48, "", "&cRất khó",    "Hạ gục 500 người chơi",   "", "Giảm 60% ST + Khát máu chiến trường");
        reg("reaper",       "&#641E16&l『 &#C0392B&l☠ ᴛᴜ &#E74C3C&lᴛʜᴀɴ &#641E16&l』",   "&#C0392B&l☠ ᴛᴜ &#E74C3C&lᴛʜᴀɴ",    3, 30, Material.NETHERITE_HOE,  0.0, 58, "", "&cRất khó",    "Hạ gục 800 người chơi",   "", "Giảm 65% ST + Lưỡi hái tử thần");
        reg("warlord",      "&#922B21&l『 &#E67E22&lᴄʜɪᴇɴ &#F1C40F&lᴛᴜᴏɴɢ &#922B21&l』", "&#E67E22&lᴄʜɪᴇɴ &#F1C40F&lᴛᴜᴏɴɢ",  3, 31, Material.NETHERITE_SWORD,0.0, 68, "", "&4Siêu khó",   "Hạ gục 1.200 người chơi", "", "Giảm 69% ST + Bá chủ chiến trận");
        reg("soul_eater",   "&#4A235A&l『 &#8E44AD&lᴘʜᴇ &#FF5252&lʜᴏɴ &#4A235A&l』",     "&#8E44AD&lᴘʜᴇ &#FF5252&lʜᴏɴ",      3, 32, Material.SOUL_LANTERN,   0.0, 78, "", "&5Huyền thoại","Hạ gục 2.000 người chơi", "", "Giảm 73% ST + Tốc độ I");
        reg("void_butcher", "&#2C0E37&l『 &#9B59B6&l☠ ᴅᴏ ᴛᴇ &#FF3838&lᴠᴏɪᴅ &#2C0E37&l』", "&#9B59B6&l☠ ᴅᴏ ᴛᴇ &#FF3838&lᴠᴏɪᴅ",3, 33, Material.SKELETON_SKULL, 0.0, 92, "", "&dTối thượng", "Hạ gục 3.500 người chơi", "", "Giảm 77% ST + Tốc độ I");

        // =========================================================================
        // TRANG 4: 14 ĐÀO THIÊN THẠCH (19..25 / 28..34)
        // =========================================================================
        reg("stargazer",         "&#6C5CE7&l『 &#A29BFE&lᴛɪɴʜ ᴠᴀɴ &#6C5CE7&l』",                   "&#6C5CE7&lᴛɪɴʜ &#A29BFE&lᴠᴀɴ",                 4, 19, Material.FIREWORK_STAR,    0.0, 16,  "", "&aDễ",         "Đào 15 Thiên Thạch",     "", "Giảm 40% ST + Khởi đầu săn lõi");
        reg("meteor_scout",      "&#0984E3&l『 &#74B9FF&l☄ ѕᴀɴ ᴛɪɴʜ &#0984E3&l』",                 "&#0984E3&l☄ ѕᴀɴ &#74B9FF&lᴛɪɴʜ",               4, 20, Material.AMETHYST_SHARD,   0.0, 22,  "", "&aDễ",         "Đào 40 Thiên Thạch",     "", "Giảm 44% ST + Trinh sát thiên thạch");
        reg("starcaller",        "&#5F27CD&l『 &#A29BFE&l✦ ᴛʀɪᴇᴜ &#C56CF0&lᴛɪɴʜ &#5F27CD&l』",    "&#5F27CD&l✦ ᴛʀɪᴇᴜ &#C56CF0&lᴛɪɴʜ",             4, 21, Material.ENDER_PEARL,      0.0, 30,  "", "&eTrung bình", "Đào 85 Thiên Thạch",     "", "Giảm 50% ST + Triệu hồi sao băng");
        reg("meteorlord",        "&#E26021&l『 &#FDCB6E&l☄ ᴛʜɪᴇɴ ᴛʜᴀᴄʜ &#E26021&l』",              "&#E26021&l☄ ᴛʜɪᴇɴ &#FDCB6E&lᴛʜᴀᴄʜ",            4, 22, Material.MAGMA_CREAM,      0.0, 38,  "", "&eTrung bình", "Đào 150 Thiên Thạch",    "", "Giảm 55% ST + Thợ săn tinh thể");
        reg("comet_hunter",      "&#00A8FF&l『 &#00CEC9&l☄ ѕᴀᴏ &#81ECEC&lʙᴀɴɢ &#00A8FF&l』",      "&#00A8FF&l☄ ѕᴀᴏ &#81ECEC&lʙᴀɴɢ",               4, 23, Material.PRISMARINE_SHARD, 0.0, 46,  "", "&6Khó",        "Đào 250 Thiên Thạch",    "", "Giảm 59% ST + Đuổi theo sao chổi");
        reg("meteor_breaker",    "&#D35400&l『 &#E67E22&lᴘʜᴀ &#FFE066&lᴛɪɴʜ &#D35400&l』",         "&#D35400&lᴘʜᴀ &#FFE066&lᴛɪɴʜ",                 4, 24, Material.FIRE_CHARGE,      0.0, 54,  "", "&6Khó",        "Đào 400 Thiên Thạch",    "", "Giảm 63% ST + Nghiền nát thiên thạch");
        reg("astral_knight",     "&#8E44AD&l『 &#D980FA&l✦ ᴛɪɴʜ &#F8A5C2&lᴋʏ &#8E44AD&l』",        "&#8E44AD&l✦ ᴛɪɴʜ &#F8A5C2&lᴋʏ",                4, 25, Material.CRYING_OBSIDIAN,  0.0, 62,  "", "&cRất khó",    "Đào 650 Thiên Thạch",    "", "Giảm 66% ST + Hiệp sĩ tinh không");
        reg("nebula_warden",     "&#1E3799&l『 &#4A69BD&lᴛɪɴʜ &#82CCDD&lᴠᴜᴄ &#1E3799&l』",         "&#4A69BD&lᴛɪɴʜ &#82CCDD&lᴠᴜᴄ",                 4, 28, Material.RESPAWN_ANCHOR,   0.0, 70,  "", "&cRất khó",    "Đào 1.000 Thiên Thạch",  "", "Giảm 69% ST + Thủ hộ tinh vân");
        reg("supernova",         "&#C0392B&l『 &#F39C12&l☄ ѕɪᴇᴜ &#FFEAA7&lᴛᴀɴ ᴛɪɴʜ &#C0392B&l』", "&#C0392B&l☄ ѕɪᴇᴜ &#F39C12&lᴛᴀɴ &#FFEAA7&lᴛɪɴʜ",4, 29, Material.GLOWSTONE,        0.0, 78,  "", "&4Siêu khó",   "Đào 1.500 Thiên Thạch",  "", "Giảm 72% ST + Tốc độ I");
        reg("star_devourer",     "&#6C5CE7&l『 &#BE2EDD&lᴘʜᴇ &#FF7979&lᴛɪɴʜ &#6C5CE7&l』",         "&#6C5CE7&lᴘʜᴇ &#BE2EDD&lᴛɪɴʜ",                 4, 30, Material.ENDER_EYE,        0.0, 86,  "", "&4Siêu khó",   "Đào 2.200 Thiên Thạch",  "", "Giảm 75% ST + Tốc độ I");
        reg("galaxy_crusher",    "&#2E86DE&l『 &#9B59B6&l✦ ɴɢᴀɴ &#48DBFB&lʜᴀ &#2E86DE&l』",        "&#2E86DE&l✦ ɴɢᴀɴ &#9B59B6&lʜ&#48DBFB&lᴀ",      4, 31, Material.LODESTONE,        0.0, 94,  "", "&5Huyền thoại","Đào 3.200 Thiên Thạch",  "", "Giảm 77% ST + Tốc độ I");
        reg("cosmic_miner",      "&#E17055&l『 &#FDCB6E&l⛏ ᴠᴜ &#00CEC9&lᴛʀᴜ &#E17055&l』",         "&#E17055&l⛏ ᴠᴜ &#FDCB6E&lᴛ&#00CEC9&lʀᴜ",       4, 32, Material.AMETHYST_CLUSTER, 0.0, 104, "", "&5Huyền thoại","Đào 4.500 Thiên Thạch",  "", "Giảm 79% ST + Tốc độ I");
        reg("celestial_breaker", "&#00A8A8&l『 &#81ECEC&lᴛʜɪᴇɴ &#FFEAA7&lᴄᴜɴɢ &#00A8A8&l』",       "&#00A8A8&lᴛʜɪᴇɴ &#81ECEC&lᴄ&#FFEAA7&lᴜɴɢ",     4, 33, Material.SEA_LANTERN,      0.0, 116, "", "&dThần thoại", "Đào 6.500 Thiên Thạch",  "", "Giảm 81% ST + Tốc độ I");
        reg("void_meteor_god",   "&#5B2C6F&l『 &#E056FD&l☄ ᴛɪɴʜ &#FFD32A&lᴅᴇ ☄ &#5B2C6F&l』",      "&#9B59B6&l☄ ᴛɪɴʜ &#E056FD&lᴅ&#FFD32A&lᴇ ☄",    4, 34, Material.NETHER_STAR,      0.0, 135, "", "&dTối thượng", "Đào 10.000 Thiên Thạch", "", "Giảm 84% ST + Tốc độ I");

        // =========================================================================
        // TRANG 5: 7 ĐẶC BIỆT (19..25) & 1 CHẾ TẠO CỔ NGỮ (31)
        // =========================================================================
        reg("brawler",        "&#BA4A00&l『 &#E67E22&lᴠᴏ &#F5B041&lѕɪ &#BA4A00&l』",           "&#E67E22&lᴠᴏ &#F5B041&lѕɪ",                    5, 19, Material.IRON_AXE,         0.0, 28, "", "&eĐặc biệt",    "Nhiệm vụ đặc biệt",          "", "Giảm 52% ST + Đấu sĩ đỡ đòn");
        reg("wardenbane",     "&#0E6251&l『 &#16A085&lᴅɪᴇᴛ &#48C9B0&lᴡᴀʀᴅᴇɴ &#0E6251&l』",     "&#16A085&lᴅɪᴇᴛ &#48C9B0&lᴡᴀʀᴅᴇɴ",              5, 20, Material.SCULK_CATALYST,   0.0, 42, "", "&6Đặc biệt",    "Nhiệm vụ đặc biệt",          "", "Giảm 60% ST + Kháng đòn cực mạnh");
        reg("duelist",        "&#1F618D&l『 &#3498DB&lǫᴜʏᴇᴛ &#85C1E9&lᴅᴀᴜ &#1F618D&l』",      "&#3498DB&lǫᴜʏᴇᴛ &#85C1E9&lᴅᴀᴜ",                5, 21, Material.TRIDENT,          0.0, 46, "", "&6Đặc biệt",    "Nhiệm vụ đặc biệt",          "", "Giảm 62% ST + Cân bằng PvP & Lõi");
        reg("sovereign",      "&#B7950B&l『 &#F1C40F&l♛ ᴅᴇ &#FFEAA7&lᴠᴜᴏɴɢ &#B7950B&l』",     "&#F1C40F&l♛ ᴅᴇ &#FFEAA7&lᴠᴜᴏɴɢ",              5, 22, Material.NETHERITE_HELMET, 0.0, 72, "", "&cCao quý",     "Danh hiệu Cao Quý",          "", "Giảm 72% ST + Tốc độ I");
        reg("abyssal",        "&#4A235A&l『 &#8E44AD&lᴠᴜᴄ &#AF7AC5&lᴛʜᴀᴍ &#4A235A&l』",       "&#8E44AD&lᴠᴜᴄ &#AF7AC5&lᴛʜᴀᴍ",                 5, 23, Material.OBSIDIAN,         0.0, 78, "", "&5Vực thẳm",    "Danh hiệu Vực Thẳm",         "", "Giảm 75% ST + Tốc độ I");
        reg("astral_emperor", "&#5F27CD&l『 &#48DBFB&l♛ ᴛɪɴʜ &#FFD32A&lʜᴏᴀɴɢ &#5F27CD&l』",   "&#48DBFB&l♛ ᴛɪɴʜ &#FFD32A&lʜᴏᴀɴɢ",             5, 24, Material.HEART_OF_THE_SEA, 0.0, 92, "", "&dSự kiện",     "Danh hiệu Sự Kiện / Admin",  "", "Giảm 78% ST + Tốc độ I");
        reg("chronos_king",   "&#006266&l『 &#12CBC4&l❖ ᴛʜᴏɪ &#FFEAA7&lɢɪᴀɴ ❖ &#006266&l』",  "&#12CBC4&l❖ ᴛʜᴏɪ &#FFEAA7&lɢɪᴀɴ ❖",            5, 25, Material.CLOCK,            0.0, 102,"", "&bĐộc quyền",   "Danh hiệu Độc Quyền / Admin","", "Giảm 80% ST + Tốc độ I");
        reg("runeforged",     "&#6C3483&l『 &#D980FA&l◈ ᴄᴏ &#F368E0&lɴɢᴜ ◈ &#6C3483&l』",     "&#8E44AD&l◈ ᴄᴏ &#D980FA&lɴ&#F368E0&lɢᴜ ◈",     5, 31, Material.ECHO_SHARD,       0.0, 88, "", "&dBí mật",      "Chế tạo bằng 120 Mảnh Cổ Ngữ","", "Giảm 72% ST + Tốc độ I");

        // =========================================================================
        // TRANG 6: 3 TỐI THƯỢNG (19..21) + 2 DANH HIỆU VIP SET 14 (24, 25)
        //          (slot 31 dành riêng cho bàn rèn Cổ Ngữ trong TitleGuiManager)
        // =========================================================================
        reg("nocturne_emperor", "&#4A148C&l『 &#9B59B6&l♛ ᴅᴀ &#E056FD&lᴅᴇ &#4A148C&l』",             "&#9B59B6&l♛ ᴅᴀ &#E056FD&lᴅᴇ",                   6, 19, Material.CHORUS_FRUIT, 0.0, 115, "", "&5Huyền bí",    "120 Totem | 200k Block",  "500 Lõi | 600 Kill",        "Giảm 82% ST + Tốc độ I");
        reg("eclipse_monarch",  "&#922B21&l『 &#FF5252&l✦ ɴʜᴀᴛ &#FFB142&lᴛʜᴜᴄ ✦ &#922B21&l』",       "&#FF5252&l✦ ɴʜᴀᴛ &#FFB142&lᴛʜᴜᴄ ✦",             6, 20, Material.NETHER_STAR,  0.0, 140, "", "&dTối thượng",  "250 Totem | 450k Block",  "1.500 Lõi | 1.500 Kill",    "Giảm 85% ST + Tốc độ I");
        reg("void_singularity", "&#2C0E37&l『 &#8E44AD&l❖ ᴋʏ &#E056FD&lᴅɪ &#FFD32A&lᴅɪᴇᴍ ❖ &#2C0E37&l』", "&#9B59B6&l❖ ᴋʏ &#E056FD&lᴅɪ &#FFD32A&lᴅɪᴇᴍ ❖",  6, 21, Material.END_CRYSTAL,  0.0, 160, "", "&4Độc quyền",   "Danh hiệu Huyền Thoại / Admin", "",                      "Giảm 86% ST + Tốc độ I");

        reg("void_sovereign",   "&#311042&l『 &#E056FD&l♛ ᴄʜᴜᴀ &#FFE066&lᴠᴏɪᴅ &#E056FD&l♛ &#311042&l』", "&#E056FD&l♛ ᴄʜᴜᴀ &#FFE066&lᴠᴏɪᴅ",             6, 24, Material.BEACON,       0.0, 240, "", "&5&lVIP ĐỈNH", "300 Totem | 450k Block",  "2.000 Lõi | 1.500 Kill",    "Giảm 88% ST + Tốc độ I + Set 14");
        reg("omnipotent_void",  "&#1A0524&l『 &#FF5252&l✦ ᴠᴏ &#FFE066&lɴɢᴀ &#D980FA&lᴠᴏɪᴅ ✦ &#1A0524&l』", "&#FF5252&l✦ ᴠᴏ &#FFE066&lɴɢᴀ &#D980FA&lᴠᴏɪᴅ", 6, 25, Material.DRAGON_EGG,   0.0, 280, "", "&c&lVIP TỐI ĐA","500 Totem | 800k Block",  "3.500 Lõi | 2.500 Kill",    "Giảm 88% ST (Trần) + Tốc độ I + Set 14");
    }

    private void reg(String id, String baseTag, String displayName, int page, int slot, Material icon,
                     double dmg, double hp, String price, String diff, String g1, String g2, String perk) {
        String norm = BuffManager.normalizeId(id);
        if (norm.isEmpty()) {
            return;
        }
        titles.put(norm, new TitleDef(norm, baseTag, displayName, page, slot, icon, dmg, hp, price, diff, g1, g2, perk));
    }

    public TitleDef get(String id) {
        if (id == null) {
            return null;
        }
        String norm = BuffManager.normalizeId(id);
        return norm.isEmpty() ? null : titles.get(norm);
    }

    public Collection<TitleDef> all() {
        return Collections.unmodifiableCollection(titles.values());
    }
}
