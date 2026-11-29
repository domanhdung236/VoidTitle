package asia.lumine.voidtitle.manager;

import asia.lumine.voidtitle.model.TitleDef;
import org.bukkit.Material;

import java.util.*;

public class TitleRegistry {
    private final Map<String, TitleDef> titles = new LinkedHashMap<>();

    public TitleRegistry() {
        reg("vip", "&aᴠɪᴘ", "&aVIP", 1, 19, Material.EMERALD, 0.0, 14, "&a20.000đ", "&aVIP", "", "", "Giảm 40% sát thương khi bị đánh + Khởi đầu rank");
        reg("mvp", "&bᴍᴠᴘ", "&bMVP", 1, 20, Material.DIAMOND, 0.0, 20, "&b50.000đ", "&bMVP", "", "", "Giảm 45% sát thương khi bị đánh + Máu ổn định");
        reg("legendary", "&6ʟᴇɢᴇɴᴅᴀʀʏ", "&6Huyền Thoại", 1, 21, Material.GOLD_INGOT, 0.0, 28, "&6100.000đ", "&6Huyền Thoại", "", "", "Giảm 50% sát thương khi bị đánh + Chiến binh huyền thoại");
        reg("god", "&cɢᴏᴅ", "&cThần Thánh", 1, 22, Material.BLAZE_POWDER, 0.0, 36, "&c200.000đ", "&cThần Thánh", "", "", "Giảm 55% sát thương khi bị đánh + Khí chất đấu trường");
        reg("celestial", "&dᴄᴇʟᴇꜱᴛɪᴀʟ", "&dTinh Vân", 1, 29, Material.AMETHYST_SHARD, 0.0, 44, "&d300.000đ", "&dTinh Vân", "", "", "Giảm 60% sát thương khi bị đánh + Tốc độ 1");
        reg("cosmic", "&9ᴄᴏꜱᴍɪᴄ", "&9Vũ Trụ", 1, 31, Material.ENDER_PEARL, 0.0, 52, "&9400.000đ", "&9Vũ Trụ", "", "", "Giảm 66% sát thương khi bị đánh + Tốc độ 1");
        reg("void", "&5ᴠᴏɪᴅ", "&5Hư Không", 1, 33, Material.ECHO_SHARD, 0.0, 64, "&5500.000đ", "&5Hư Không", "", "", "Giảm 72% sát thương khi bị đánh + Hút tim");

        reg("hunter", "&eʜᴜɴᴛᴇʀ", "&eThợ Săn", 2, 19, Material.IRON_SWORD, 0.0, 12, "", "&aDễ", "15 Kill", "", "Giảm 40% sát thương khi bị đánh + Tăng HP PvP");
        reg("slayer", "&cꜱʟᴀʏᴇʀ", "&cĐồ Sát", 2, 20, Material.GOLDEN_SWORD, 0.0, 22, "", "&eTrung bình", "60 Kill", "", "Giảm 46% sát thương khi bị đánh + Hồi 2 tim khi kill");
        reg("executioner", "&4ᴇxᴇᴄᴜᴛɪᴏɴᴇʀ", "&4Đao Phủ", 2, 21, Material.DIAMOND_SWORD, 0.0, 32, "", "&6Khó", "200 Kill", "", "Giảm 52% sát thương khi bị đánh + Hút tim khi đánh");
        reg("bloodlust", "&4ʙʟᴏᴏᴅʟᴜꜱᴛ", "&4Khát Máu", 2, 22, Material.NETHERITE_SWORD, 0.0, 42, "", "&cRất khó", "500 Kill", "", "Giảm 60% sát thương khi bị đánh + Hút & hồi tim");
        reg("duelist", "&dᴅᴜᴇʟɪꜱᴛ", "&dĐấu Sĩ", 2, 23, Material.ENDER_EYE, 0.0, 40, "", "&dKết hợp", "100 Kill", "10 Lõi", "Giảm 58% sát thương khi bị đánh + Cân bằng PvP & Lõi");

        reg("digger", "&7ᴅɪɢɢᴇʀ", "&7Đào Mỏ", 2, 28, Material.IRON_PICKAXE, 0.0, 12, "", "&aDễ", "2.000 Block", "", "Giảm 40% sát thương khi bị đánh + Đào Nhanh 1");
        reg("excavator", "&3ᴇxᴄᴀᴠᴀᴛᴏʀ", "&3Khai Quật", 2, 29, Material.DIAMOND_PICKAXE, 0.0, 20, "", "&eTrung bình", "15.000 Block", "", "Giảm 46% sát thương khi bị đánh + Đào Nhanh 1");
        reg("worldbreaker", "&bᴡᴏʀʟᴅʙʀᴇᴀᴋᴇʀ", "&bPhá Thế Giới", 2, 30, Material.NETHERITE_PICKAXE, 0.0, 30, "", "&cRất khó", "60.000 Block", "", "Giảm 54% sát thương khi bị đánh + Đào Nhanh 1");
        reg("starcaller", "&6ꜱᴛᴀʀᴄᴀʟʟᴇʀ", "&6Triệu Tinh", 2, 31, Material.CRYING_OBSIDIAN, 0.0, 38, "", "&6Khó", "25 Lõi", "", "Giảm 58% sát thương khi bị đánh + Săn thiên thạch");

        reg("brawler", "&eʙʀᴀᴡʟᴇʀ", "&eVõ Sĩ", 3, 19, Material.SHIELD, 0.0, 24, "", "&eTrung bình", "35 Kill", "5.000 Block", "Giảm 50% sát thương khi bị đánh + Đấu sĩ đỡ đòn");
        reg("wardenbane", "&3ᴡᴀʀᴅᴇɴʙᴀɴᴇ", "&3Diệt Vệ Binh", 3, 20, Material.SCULK_SENSOR, 0.0, 36, "", "&6Khó", "40 Lõi", "", "Giảm 58% sát thương khi bị đánh + Kháng đòn");
        reg("meteorlord", "&6ᴍᴇᴛᴇᴏʀʟᴏʀᴅ", "&6Chúa Tể Thiên Thạch", 3, 21, Material.RESPAWN_ANCHOR, 0.0, 46, "", "&cRất khó", "80 Lõi", "", "Giảm 62% sát thương khi bị đánh + Đào Nhanh 1");
        reg("unyielding", "&aᴜɴʏɪᴇʟᴅɪɴɢ", "&aBất Khuất", 3, 22, Material.TOTEM_OF_UNDYING, 0.0, 44, "", "&6Khó", "40.000 Block", "", "Giảm 70% sát thương khi bị đánh + Siêu lì đòn");
        reg("titan", "&cᴛɪᴛᴀɴ", "&cKhổng Lồ", 3, 29, Material.MACE, 0.0, 56, "", "&cRất khó", "750 Kill", "", "Giảm 68% sát thương khi bị đánh + Hồi tim khi kill");
        reg("sovereign", "&9ꜱᴏᴠᴇʀᴇɪɢɴ", "&9Đế Vương", 3, 31, Material.GOLDEN_HELMET, 0.0, 60, "", "&cRất khó", "300 Kill", "35 Lõi", "Giảm 70% sát thương khi bị đánh + Hồi tim khi kill");
        reg("abyssal", "&5ᴀʙʏꜱꜱᴀʟ", "&5Thâm Uyên", 3, 33, Material.SCULK_CATALYST, 0.0, 66, "", "&4Siêu khó", "85.000 Block", "45 Lõi", "Giảm 74% sát thương khi bị đánh + Hút tim");

        reg("runeforged", "&6ʀᴜɴᴇꜰᴏʀɢᴇᴅ", "&6Rèn Cổ Ngữ", 0, -1, Material.AMETHYST_CLUSTER, 0.0, 70, "", "&6Bí mật", "50 Mảnh Cổ Ngữ", "", "Giảm 68% sát thương khi bị đánh + Ghép Mảnh Cổ Ngữ");

        reg("nocturne_emperor", "&5ɴᴏᴄᴛᴜʀɴᴇ ᴇᴍᴘᴇʀᴏʀ", "&5Hoàng Đế Bóng Đêm", 4, 21, Material.DRAGON_HEAD, 0.0, 95, "", "&5Huyền bí", "30 Totem | 80k Block", "100 Lõi | 200 Kill", "Giảm 80% sát thương khi bị đánh + Hút tim & Tốc độ 1");
        reg("eclipse_monarch", "&dᴇᴄʟɪᴘꜱᴇ ᴍᴏɴᴀʀᴄʜ", "&dQuân Vương Nhật Thực", 4, 23, Material.HEAVY_CORE, 0.0, 120, "", "&dSiêu VIP", "60 Totem | 150k Block", "200 Lõi | 350 Kill | Set XV", "Giảm 85% sát thương khi bị đánh + Hút & hồi tim");
    }

    private void reg(String id, String baseTag, String displayName, int page, int slot, Material icon,
                     double dmg, double hp, String price, String diff, String g1, String g2, String perk) {
        titles.put(id, new TitleDef(id, baseTag, displayName, page, slot, icon, dmg, hp, price, diff, g1, g2, perk));
    }

    public TitleDef get(String id) {
        return titles.get(id.toLowerCase());
    }

    public Collection<TitleDef> all() {
        return titles.values();
    }
}
