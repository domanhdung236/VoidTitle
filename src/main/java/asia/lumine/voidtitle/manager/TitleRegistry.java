package asia.lumine.voidtitle.manager;

import asia.lumine.voidtitle.model.TitleDef;
import org.bukkit.Material;

import java.util.*;

public class TitleRegistry {
    private final Map<String, TitleDef> titles = new LinkedHashMap<>();

    public TitleRegistry() {
        // dmg = 0.0 cho toàn bộ danh hiệu; hp vừa phải; reduction = % giảm sát thương khi bị đánh
        reg("vip", "&aᴠɪᴘ", "&aVIP", 1, 19, Material.EMERALD, 0.0, 8, 5.0, "&a20.000đ", "&aVIP", "", "", "Khởi đầu rank & giảm đòn");
        reg("mvp", "&bᴍᴠᴘ", "&bMVP", 1, 20, Material.DIAMOND, 0.0, 12, 8.0, "&b50.000đ", "&bMVP", "", "", "Máu & đỡ đòn tốt hơn");
        reg("legendary", "&6ʟᴇɢᴇɴᴅᴀʀʏ", "&6Huyền Thoại", 1, 21, Material.GOLD_INGOT, 0.0, 18, 11.0, "&6100.000đ", "&6Huyền Thoại", "", "", "Chiến binh huyền thoại");
        reg("god", "&cɢᴏᴅ", "&cThần Thánh", 1, 22, Material.BLAZE_POWDER, 0.0, 24, 14.0, "&c200.000đ", "&cThần Thánh", "", "", "Khí chất áp đảo đấu trường");
        reg("celestial", "&dᴄᴇʟᴇꜱᴛɪᴀʟ", "&dTinh Vân", 1, 29, Material.AMETHYST_SHARD, 0.0, 30, 17.0, "&d300.000đ", "&dTinh Vân", "", "", "Tinh vân cao quý + Tốc độ 1");
        reg("cosmic", "&9ᴄᴏꜱᴍɪᴄ", "&9Vũ Trụ", 1, 31, Material.ENDER_PEARL, 0.0, 36, 20.0, "&9400.000đ", "&9Vũ Trụ", "", "", "Quyền năng vũ trụ + Tốc độ 1");
        reg("void", "&5ᴠᴏɪᴅ", "&5Hư Không", 1, 33, Material.ECHO_SHARD, 0.0, 44, 24.0, "&5500.000đ", "&5Hư Không", "", "", "Hút tim + Giảm đòn máu thấp");

        reg("hunter", "&eʜᴜɴᴛᴇʀ", "&eThợ Săn", 2, 19, Material.IRON_SWORD, 0.0, 6, 5.0, "", "&aDễ", "15 Kill", "", "Tăng HP & giảm đòn PvP");
        reg("slayer", "&cꜱʟᴀʏᴇʀ", "&cĐồ Sát", 2, 20, Material.GOLDEN_SWORD, 0.0, 14, 8.0, "", "&eTrung bình", "60 Kill", "", "Hồi 2 tim khi hạ gục");
        reg("executioner", "&4ᴇxᴇᴄᴜᴛɪᴏɴᴇʀ", "&4Đao Phủ", 2, 21, Material.DIAMOND_SWORD, 0.0, 22, 11.0, "", "&6Khó", "200 Kill", "", "Cơ hội hút tim khi đánh");
        reg("bloodlust", "&4ʙʟᴏᴏᴅʟᴜꜱᴛ", "&4Khát Máu", 2, 22, Material.NETHERITE_SWORD, 0.0, 30, 15.0, "", "&cRất khó", "500 Kill", "", "Hút tim + Hồi tim khi kill");
        reg("duelist", "&dᴅᴜᴇʟɪꜱᴛ", "&dĐấu Sĩ", 2, 23, Material.ENDER_EYE, 0.0, 28, 14.0, "", "&dKết hợp", "100 Kill", "10 Lõi", "Cân bằng PvP & Thiên thạch");

        reg("digger", "&7ᴅɪɢɢᴇʀ", "&7Đào Mỏ", 2, 28, Material.IRON_PICKAXE, 0.0, 6, 5.0, "", "&aDễ", "2.000 Block", "", "Kèm Đào Nhanh 1 khi đào");
        reg("excavator", "&3ᴇxᴄᴀᴠᴀᴛᴏʀ", "&3Khai Quật", 2, 29, Material.DIAMOND_PICKAXE, 0.0, 12, 9.0, "", "&eTrung bình", "15.000 Block", "", "Kèm Đào Nhanh 1 khi đào");
        reg("worldbreaker", "&bᴡᴏʀʟᴅʙʀᴇᴀᴋᴇʀ", "&bPhá Thế Giới", 2, 30, Material.NETHERITE_PICKAXE, 0.0, 20, 13.0, "", "&cRất khó", "60.000 Block", "", "HP vừa + Đào Nhanh 1 khi đào");
        reg("starcaller", "&6ꜱᴛᴀʀᴄᴀʟʟᴇʀ", "&6Triệu Tinh", 2, 31, Material.CRYING_OBSIDIAN, 0.0, 26, 15.0, "", "&6Khó", "25 Lõi", "", "Chuyên săn thiên thạch + Đào Nhanh");

        reg("brawler", "&eʙʀᴀᴡʟᴇʀ", "&eVõ Sĩ", 3, 19, Material.SHIELD, 0.0, 14, 10.0, "", "&eTrung bình", "35 Kill", "5.000 Block", "Danh hiệu đấu sĩ đỡ đòn");
        reg("wardenbane", "&3ᴡᴀʀᴅᴇɴʙᴀɴᴇ", "&3Diệt Vệ Binh", 3, 20, Material.SCULK_SENSOR, 0.0, 24, 15.0, "", "&6Khó", "40 Lõi", "", "Tăng máu & kháng đòn");
        reg("meteorlord", "&6ᴍᴇᴛᴇᴏʀʟᴏʀᴅ", "&6Chúa Tể Thiên Thạch", 3, 21, Material.RESPAWN_ANCHOR, 0.0, 32, 18.0, "", "&cRất khó", "80 Lõi", "", "Đào Nhanh 1 + HP & đỡ đòn");
        reg("unyielding", "&aᴜɴʏɪᴇʟᴅɪɴɢ", "&aBất Khuất", 3, 22, Material.TOTEM_OF_UNDYING, 0.0, 28, 22.0, "", "&6Khó", "40.000 Block", "", "Giảm đòn mạnh khi máu thấp");
        reg("titan", "&cᴛɪᴛᴀɴ", "&cKhổng Lồ", 3, 29, Material.MACE, 0.0, 38, 20.0, "", "&cRất khó", "750 Kill", "", "Giảm đòn + Hồi tim khi kill");
        reg("sovereign", "&9ꜱᴏᴠᴇʀᴇɪɢɴ", "&9Đế Vương", 3, 31, Material.GOLDEN_HELMET, 0.0, 42, 22.0, "", "&cRất khó", "300 Kill", "35 Lõi", "Giảm đòn + Hồi tim khi kill");
        reg("abyssal", "&5ᴀʙʏꜱꜱᴀʟ", "&5Thâm Uyên", 3, 33, Material.SCULK_CATALYST, 0.0, 46, 25.0, "", "&4Siêu khó", "85.000 Block", "45 Lõi", "Hút tim + Buff HP rất tốt");

        reg("runeforged", "&6ʀᴜɴᴇꜰᴏʀɢᴇᴅ", "&6Rèn Cổ Ngữ", 0, -1, Material.AMETHYST_CLUSTER, 0.0, 50, 21.0, "", "&6Bí mật", "50 Mảnh Cổ Ngữ", "", "Ghép từ Mảnh Cổ Ngữ");

        reg("nocturne_emperor", "&5ɴᴏᴄᴛᴜʀɴᴇ ᴇᴍᴘᴇʀᴏʀ", "&5Hoàng Đế Bóng Đêm", 4, 21, Material.DRAGON_HEAD, 0.0, 75, 28.0, "", "&5Huyền bí", "30 Totem | 80k Block", "100 Lõi | 200 Kill", "Hút tim & Tốc độ 1");
        reg("eclipse_monarch", "&dᴇᴄʟɪᴘꜱᴇ ᴍᴏɴᴀʀᴄʜ", "&dQuân Vương Nhật Thực", 4, 23, Material.HEAVY_CORE, 0.0, 95, 35.0, "", "&dSiêu VIP", "60 Totem | 150k Block", "200 Lõi | 350 Kill | Set XV", "Hút tim, Hồi tim & Tốc độ 1");
    }

    private void reg(String id, String baseTag, String displayName, int page, int slot, Material icon,
                     double dmg, double hp, double reduction, String price, String diff, String g1, String g2, String perk) {
        titles.put(id, new TitleDef(id, baseTag, displayName, page, slot, icon, dmg, hp, reduction, price, diff, g1, g2, perk));
    }

    public TitleDef get(String id) {
        return titles.get(id.toLowerCase());
    }

    public Collection<TitleDef> all() {
        return titles.values();
    }
}
