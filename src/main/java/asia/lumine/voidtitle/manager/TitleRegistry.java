package asia.lumine.voidtitle.manager;

import asia.lumine.voidtitle.model.TitleDef;
import org.bukkit.Material;

import java.util.*;

public class TitleRegistry {
    private final Map<String, TitleDef> titles = new LinkedHashMap<>();

    public TitleRegistry() {
        reg("vip", "&aᴠɪᴘ", "&aVIP", 1, 19, Material.EMERALD, 5, 20, "&a20.000đ", "&aVIP", "", "", "Danh hieu khoi dau rank");
        reg("mvp", "&bᴍᴠᴘ", "&bMVP", 1, 20, Material.DIAMOND, 10, 32, "&b50.000đ", "&bMVP", "", "", "Mau va sat thuong tang ro");
        reg("legendary", "&6ʟᴇɢᴇɴᴅᴀʀʏ", "&6Legendary", 1, 21, Material.GOLD_INGOT, 16, 46, "&6100.000đ", "&6Legendary", "", "", "Chien binh huyen thoai");
        reg("god", "&cɢᴏᴅ", "&cGod", 1, 22, Material.BLAZE_POWDER, 22, 60, "&c200.000đ", "&cGod", "", "", "Khi chat ap dao dau truong");
        reg("celestial", "&dᴄᴇʟᴇꜱᴛɪᴀʟ", "&dCelestial", 1, 29, Material.AMETHYST_SHARD, 28, 76, "&d300.000đ", "&dCelestial", "", "", "Tinh van cao quy + Speed 1");
        reg("cosmic", "&9ᴄᴏꜱᴍɪᴄ", "&9Cosmic", 1, 31, Material.ENDER_PEARL, 35, 92, "&9400.000đ", "&9Cosmic", "", "", "Quyen nang vu tru + Speed 1");
        reg("void", "&5ᴠᴏɪᴅ", "&5Void", 1, 33, Material.ECHO_SHARD, 45, 115, "&5500.000đ", "&5Void", "", "", "Hut tim + Giam sat thuong mau thap");

        reg("hunter", "&eʜᴜɴᴛᴇʀ", "&eHunter", 2, 19, Material.IRON_SWORD, 6, 16, "", "&aDe", "15 Kill", "", "Tang HP & Sat thuong PvP");
        reg("slayer", "&cꜱʟᴀʏᴇʀ", "&cSlayer", 2, 20, Material.GOLDEN_SWORD, 14, 34, "", "&eTrung binh", "60 Kill", "", "Hoi 2 tim khi ha guc");
        reg("executioner", "&4ᴇxᴇᴄᴜᴛɪᴏɴᴇʀ", "&4Executioner", 2, 21, Material.DIAMOND_SWORD, 24, 54, "", "&6Kho", "200 Kill", "", "Co hoi hut tim khi danh");
        reg("bloodlust", "&4ʙʟᴏᴏᴅʟᴜꜱᴛ", "&4Bloodlust", 2, 22, Material.NETHERITE_SWORD, 36, 78, "", "&cRat kho", "500 Kill", "", "Hut tim + Hoi tim khi kill");
        reg("duelist", "&dᴅᴜᴇʟɪꜱᴛ", "&dDuelist", 2, 23, Material.ENDER_EYE, 30, 72, "", "&dKet hop", "100 Kill", "10 Loi", "Can bang PvP & Thien thach");

        reg("digger", "&7ᴅɪɢɢᴇʀ", "&7Digger", 2, 28, Material.IRON_PICKAXE, 4, 16, "", "&aDe", "2.000 Block", "", "Kem Haste 1 khi dao");
        reg("excavator", "&3ᴇxᴄᴀᴠᴀᴛᴏʀ", "&3Excavator", 2, 29, Material.DIAMOND_PICKAXE, 10, 30, "", "&eTrung binh", "15.000 Block", "", "Kem Haste 1 khi dao");
        reg("worldbreaker", "&bᴡᴏʀʟᴅʙʀᴇᴀᴋᴇʀ", "&bWorldbreaker", 2, 30, Material.NETHERITE_PICKAXE, 20, 56, "", "&cRat kho", "60.000 Block", "", "HP cao + Haste 1 khi dao");
        reg("starcaller", "&6ꜱᴛᴀʀᴄᴀʟʟᴇʀ", "&6Starcaller", 2, 31, Material.CRYING_OBSIDIAN, 26, 68, "", "&6Kho", "25 Loi", "", "Chuyen san thien thach + Haste");

        reg("brawler", "&eʙʀᴀᴡʟᴇʀ", "&eBrawler", 3, 19, Material.SHIELD, 12, 36, "", "&eTrung binh", "35 Kill", "5.000 Block", "Danh hieu dau si da nang");
        reg("wardenbane", "&3ᴡᴀʀᴅᴇɴʙᴀɴᴇ", "&3Wardenbane", 3, 20, Material.SCULK_SENSOR, 25, 64, "", "&6Kho", "40 Loi", "", "Tang mau & suc manh san loi");
        reg("meteorlord", "&6ᴍᴇᴛᴇᴏʀʟᴏʀᴅ", "&6Meteorlord", 3, 21, Material.RESPAWN_ANCHOR, 32, 82, "", "&cRat kho", "80 Loi", "", "Haste 1 + HP & Sat thuong cao");
        reg("unyielding", "&aᴜɴʏɪᴇʟᴅɪɴɢ", "&aUnyielding", 3, 22, Material.TOTEM_OF_UNDYING, 18, 70, "", "&6Kho", "40.000 Block", "", "Giam 15% sat thuong khi mau thap");
        reg("titan", "&cᴛɪᴛᴀɴ", "&cTitan", 3, 29, Material.MACE, 40, 105, "", "&cRat kho", "750 Kill", "", "Giam sat thuong + Hoi tim khi kill");
        reg("sovereign", "&9ꜱᴏᴠᴇʀᴇɪɢɴ", "&9Sovereign", 3, 31, Material.GOLDEN_HELMET, 48, 110, "", "&cRat kho", "300 Kill", "35 Loi", "Giam sat thuong + Hoi tim khi kill");
        reg("abyssal", "&5ᴀʙʏꜱꜱᴀʟ", "&5Abyssal", 3, 33, Material.SCULK_CATALYST, 52, 120, "", "&4Sieu kho", "85.000 Block", "45 Loi", "Hut tim + Buff HP rat cao");

        reg("runeforged", "&6ʀᴜɴᴇꜰᴏʀɢᴇᴅ", "&6Runeforged", 0, -1, Material.AMETHYST_CLUSTER, 38, 140, "", "&6Bi mat", "50 Manh Co Ngu", "", "Ghep tu Manh Co Ngu");

        reg("nocturne_emperor", "&5ɴᴏᴄᴛᴜʀɴᴇ ᴇᴍᴘᴇʀᴏʀ", "&5Nocturne Emperor", 4, 21, Material.DRAGON_HEAD, 25, 220, "", "&5Huyen bi", "30 Totem | 80k Block", "100 Loi | 200 Kill", "Hut tim, Speed 1 & giam don");
        reg("eclipse_monarch", "&dᴇᴄʟɪᴘꜱᴇ ᴍᴏɴᴀʀᴄʜ", "&dEclipse Monarch", 4, 23, Material.HEAVY_CORE, 35, 320, "", "&dSieu VIP", "60 Totem | 150k Block", "200 Loi | 350 Kill | Set XV", "Hut tim, Hoi tim, Giam 20% don, Speed 1");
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
