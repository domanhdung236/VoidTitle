package asia.lumine.voidtitle.manager;

import asia.lumine.voidtitle.model.TitleDef;
import org.bukkit.Material;

import java.util.*;

public class TitleRegistry {
    private final Map<String, TitleDef> titles = new LinkedHashMap<>();

    public TitleRegistry() {
        reg("vip", "&aᴠɪᴘ", "&aVIP", 1, 19, Material.EMERALD, 3.5, 10, "&a20.000đ", "&aVIP", "", "", "Giảm 2% đòn + Danh hiệu khởi đầu rank");
        reg("mvp", "&bᴍᴠᴘ", "&bMVP", 1, 20, Material.DIAMOND, 6, 16, "&b50.000đ", "&bMVP", "", "", "Giảm 4% đòn + Máu và sát thương tăng rõ");
        reg("legendary", "&6ʟᴇɢᴇɴᴅᴀʀʏ", "&6Huyền Thoại", 1, 21, Material.GOLD_INGOT, 9.5, 24, "&6100.000đ", "&6Huyền Thoại", "", "", "Giảm 6% đòn + Chiến binh huyền thoại");
        reg("god", "&cɢᴏᴅ", "&cThần Thánh", 1, 22, Material.BLAZE_POWDER, 13, 32, "&c200.000đ", "&cThần Thánh", "", "", "Giảm 8% đòn + Khí chất áp đảo đấu trường");
        reg("celestial", "&dᴄᴇʟᴇꜱᴛɪᴀʟ", "&dTinh Vân", 1, 29, Material.AMETHYST_SHARD, 16, 40, "&d300.000đ", "&dTinh Vân", "", "", "Giảm 10% đòn + Tinh vân cao quý + Tốc độ 1");
        reg("cosmic", "&9ᴄᴏꜱᴍɪᴄ", "&9Vũ Trụ", 1, 31, Material.ENDER_PEARL, 19, 48, "&9400.000đ", "&9Vũ Trụ", "", "", "Giảm 12% đòn + Quyền năng vũ trụ + Tốc độ 1");
        reg("void", "&5ᴠᴏɪᴅ", "&5Hư Không", 1, 33, Material.ECHO_SHARD, 24, 60, "&5500.000đ", "&5Hư Không", "", "", "Giảm 15% đòn + Hút tim + Giảm đòn máu thấp");

        reg("hunter", "&eʜᴜɴᴛᴇʀ", "&eThợ Săn", 2, 19, Material.IRON_SWORD, 4, 8, "", "&aDễ", "15 Kill", "", "Giảm 2% đòn + Tăng HP & Sát thương PvP");
        reg("slayer", "&cꜱʟᴀʏᴇʀ", "&cĐồ Sát", 2, 20, Material.GOLDEN_SWORD, 8, 18, "", "&eTrung bình", "60 Kill", "", "Giảm 4% đòn + Hồi 2 tim khi hạ gục");
        reg("executioner", "&4ᴇxᴇᴄᴜᴛɪᴏɴᴇʀ", "&4Đao Phủ", 2, 21, Material.DIAMOND_SWORD, 13.5, 28, "", "&6Khó", "200 Kill", "", "Giảm 6% đòn + Cơ hội hút tim khi đánh");
        reg("bloodlust", "&4ʙʟᴏᴏᴅʟᴜꜱᴛ", "&4Khát Máu", 2, 22, Material.NETHERITE_SWORD, 20, 40, "", "&cRất khó", "500 Kill", "", "Giảm 9% đòn + Hút tim + Hồi tim khi kill");
        reg("duelist", "&dᴅᴜᴇʟɪꜱᴛ", "&dĐấu Sĩ", 2, 23, Material.ENDER_EYE, 16.5, 36, "", "&dKết hợp", "100 Kill", "10 Lõi", "Giảm 8% đòn + Cân bằng PvP & Thiên thạch");

        reg("digger", "&7ᴅɪɢɢᴇʀ", "&7Đào Mỏ", 2, 28, Material.IRON_PICKAXE, 3, 8, "", "&aDễ", "2.000 Block", "", "Giảm 2% đòn + Kèm Đào Nhanh 1 khi đào");
        reg("excavator", "&3ᴇxᴄᴀᴠᴀᴛᴏʀ", "&3Khai Quật", 2, 29, Material.DIAMOND_PICKAXE, 6, 16, "", "&eTrung bình", "15.000 Block", "", "Giảm 5% đòn + Kèm Đào Nhanh 1 khi đào");
        reg("worldbreaker", "&bᴡᴏʀʟᴅʙʀᴇᴀᴋᴇʀ", "&bPhá Thế Giới", 2, 30, Material.NETHERITE_PICKAXE, 11.5, 28, "", "&cRất khó", "60.000 Block", "", "Giảm 8% đòn + HP cao + Đào Nhanh 1 khi đào");
        reg("starcaller", "&6ꜱᴛᴀʀᴄᴀʟʟᴇʀ", "&6Triệu Tinh", 2, 31, Material.CRYING_OBSIDIAN, 14.5, 34, "", "&6Khó", "25 Lõi", "", "Giảm 9% đòn + Chuyên săn thiên thạch + Đào Nhanh");

        reg("brawler", "&eʙʀᴀᴡʟᴇʀ", "&eVõ Sĩ", 3, 19, Material.SHIELD, 7.5, 18, "", "&eTrung bình", "35 Kill", "5.000 Block", "Giảm 6% đòn + Danh hiệu đấu sĩ đa năng");
        reg("wardenbane", "&3ᴡᴀʀᴅᴇɴʙᴀɴᴇ", "&3Diệt Vệ Binh", 3, 20, Material.SCULK_SENSOR, 14, 32, "", "&6Khó", "40 Lõi", "", "Giảm 9% đòn + Tăng máu & sức mạnh săn lõi");
        reg("meteorlord", "&6ᴍᴇᴛᴇᴏʀʟᴏʀᴅ", "&6Chúa Tể Thiên Thạch", 3, 21, Material.RESPAWN_ANCHOR, 17.5, 42, "", "&cRất khó", "80 Lõi", "", "Giảm 10% đòn + Đào Nhanh 1 + HP & Sát thương cao");
        reg("unyielding", "&aᴜɴʏɪᴇʟᴅɪɴɢ", "&aBất Khuất", 3, 22, Material.TOTEM_OF_UNDYING, 10.5, 36, "", "&6Khó", "40.000 Block", "", "Giảm 18% đòn khi máu thấp + Trâu lì đòn");
        reg("titan", "&cᴛɪᴛᴀɴ", "&cKhổng Lồ", 3, 29, Material.MACE, 22, 52, "", "&cRất khó", "750 Kill", "", "Giảm 14% đòn + Hồi tim khi kill");
        reg("sovereign", "&9ꜱᴏᴠᴇʀᴇɪɢɴ", "&9Đế Vương", 3, 31, Material.GOLDEN_HELMET, 26, 56, "", "&cRất khó", "300 Kill", "35 Lõi", "Giảm 15% đòn + Hồi tim khi kill");
        reg("abyssal", "&5ᴀʙʏꜱꜱᴀʟ", "&5Thâm Uyên", 3, 33, Material.SCULK_CATALYST, 28, 60, "", "&4Siêu khó", "85.000 Block", "45 Lõi", "Giảm 16% đòn + Hút tim + Buff HP rất cao");

        reg("runeforged", "&6ʀᴜɴᴇꜰᴏʀɢᴇᴅ", "&6Rèn Cổ Ngữ", 0, -1, Material.AMETHYST_CLUSTER, 21, 70, "", "&6Bí mật", "50 Mảnh Cổ Ngữ", "", "Giảm 14% đòn + Ghép từ Mảnh Cổ Ngữ");

        reg("nocturne_emperor", "&5ɴᴏᴄᴛᴜʀɴᴇ ᴇᴍᴘᴇʀᴏʀ", "&5Hoàng Đế Bóng Đêm", 4, 21, Material.DRAGON_HEAD, 14.5, 110, "", "&5Huyền bí", "30 Totem | 80k Block", "100 Lõi | 200 Kill", "Giảm 18% đòn + Hút tim & Tốc độ 1");
        reg("eclipse_monarch", "&dᴇᴄʟɪᴘꜱᴇ ᴍᴏɴᴀʀᴄʜ", "&dQuân Vương Nhật Thực", 4, 23, Material.HEAVY_CORE, 20.5, 160, "", "&dSiêu VIP", "60 Totem | 150k Block", "200 Lõi | 350 Kill | Set XV", "Giảm 25% đòn + Hút tim, Hồi tim & Tốc độ 1");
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
