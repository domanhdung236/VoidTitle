package asia.lumine.voidtitle.gui;

import asia.lumine.voidtitle.VoidTitlePlugin;
import asia.lumine.voidtitle.model.PlayerData;
import asia.lumine.voidtitle.model.TitleDef;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import static asia.lumine.voidtitle.VoidTitlePlugin.color;

public class TitleGuiManager {
    public static final String GUI_P1 = color("&8✦ &5Void Title &8- &aRank & Gia (1/4)");
    public static final String GUI_P2 = color("&8✦ &5Void Title &8- &eQuest Cay (2/4)");
    public static final String GUI_P3 = color("&8✦ &5Void Title &8- &dDac Biet (3/4)");
    public static final String GUI_P4 = color("&8✦ &5Void Title &8- &5Huyen Bi Toi Thuong (4/4)");

    private final VoidTitlePlugin plugin;
    private final DecimalFormat df = new DecimalFormat("0.#");

    public TitleGuiManager(VoidTitlePlugin plugin) {
        this.plugin = plugin;
    }

    public void openGui(Player p, int page) {
        plugin.getBuffManager().checkQuests(p);
        String title = switch (page) {
            case 2 -> GUI_P2;
            case 3 -> GUI_P3;
            case 4 -> GUI_P4;
            default -> GUI_P1;
        };

        Inventory inv = Bukkit.createInventory(null, 54, title);
        ItemStack dark = makeItem(Material.BLACK_STAINED_GLASS_PANE, "&8 ");
        ItemStack purple = makeItem(Material.PURPLE_STAINED_GLASS_PANE, "&5✦");
        ItemStack pink = makeItem(Material.MAGENTA_STAINED_GLASS_PANE, "&d✧");

        for (int i = 0; i < 54; i++) inv.setItem(i, dark);
        for (int i : new int[]{0, 8, 45, 53}) inv.setItem(i, purple);
        for (int i : new int[]{1, 7, 46, 52}) inv.setItem(i, pink);

        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        var bm = plugin.getBuffManager();
        String activeId = getActiveTitleSafe(d);
        String curTag = activeId.isEmpty() ? "&7Chua gan" : getDefTag(activeId);
        double redPct = bm.getDamageReductionPercent(p);
        double hpBonus = Math.max(0.0, (p.getMaxHealth() - 20.0));

        inv.setItem(4, makeItem(Material.NETHER_STAR, "&dHo so danh hieu cua ban",
                "&8----------------------------------",
                "&7Nguoi choi: &f" + p.getName() + " &8(&7Da mo: &a" + bm.getOwnedCount(p) + " &7title&8)",
                "&7Danh hieu hien tai: " + curTag,
                "&7Phong thu dang co: &bGiam " + df.format(redPct) + "% sat thuong &8| &a+" + df.format(hpBonus) + " HP",
                "&7Sat thuong danh hieu: &7+0% Sat thuong",
                "&7Kill: &c" + d.getKills() + " &8| &7Block: &b" + d.getBlocks() + " &8| &7Loi: &6" + d.getMeteors() + " &8| &7Totem: &e" + d.getTotems(),
                "&7Manh Co Ngu: &e" + d.getShards() + "&7/50 &8(&7/title craft&8)",
                "&8----------------------------------"
        ));

        for (TitleDef def : plugin.getTitleRegistry().all()) {
            if (def.page() == page && def.slot() >= 0) {
                inv.setItem(def.slot(), buildIcon(p, d, def));
            }
        }

        if (page == 1) {
            inv.setItem(48, makeItem(Material.BARRIER, "&cGo danh hieu", "&7Xoa danh hieu va buff hien tai"));
            inv.setItem(49, makeItem(Material.BOOK, "&aTrang 1 / 4", "&7Rank Title & Bang gia"));
            inv.setItem(50, makeItem(Material.SPECTRAL_ARROW, "&6Trang 2 / 4 (Quest)", "&7Xem danh sach Quest cay"));
        } else if (page == 2) {
            inv.setItem(48, makeItem(Material.ARROW, "&eTrang 1 / 4 (Rank)", "&7Quay lai trang Rank Title"));
            inv.setItem(49, makeItem(Material.BOOK, "&eTrang 2 / 4", "&7Quest Cay Danh Hieu"));
            inv.setItem(50, makeItem(Material.SPECTRAL_ARROW, "&dTrang 3 / 4 (Dac Biet)", "&7Xem danh hieu Dac Biet"));
        } else if (page == 3) {
            inv.setItem(48, makeItem(Material.ARROW, "&eTrang 2 / 4 (Quest)", "&7Quay lai trang Quest Cay"));
            inv.setItem(49, makeItem(Material.BOOK, "&dTrang 3 / 4", "&7Danh hieu Dac Biet"));
            inv.setItem(50, makeItem(Material.SPECTRAL_ARROW, "&5Trang 4 / 4 (Huyen Bi)", "&7Xem danh hieu Toi Thuong"));
        } else {
            inv.setItem(31, makeItem(Material.AMETHYST_CLUSTER, "&6Che Tao & An Tich Bi Mat",
                    "&8----------------------------------",
                    "&7• Manh Co Ngu: &e" + d.getShards() + "&7/50 &8(&e/title craft&8)",
                    "&7• Danh hieu bi mat: &8[&6ʀᴜɴᴇꜰᴏʀɢᴇᴅ&8]",
                    "&7• Totem: &e" + d.getTotems() + " &8| &7Khoi: &b" + d.getBlocks() + " &8| &7Loi: &6" + d.getMeteors() + " &8| &7Kill: &c" + d.getKills(),
                    "&8----------------------------------"
            ));
            inv.setItem(48, makeItem(Material.ARROW, "&eTrang 3 / 4 (Dac Biet)", "&7Quay lai trang 3"));
            inv.setItem(49, makeItem(Material.BOOK, "&5Trang 4 / 4", "&7Huyen Bi Toi Thuong"));
            inv.setItem(50, makeItem(Material.BARRIER, "&cGo danh hieu", "&7Xoa danh hieu va buff hien tai"));
        }

        p.openInventory(inv);
    }

    private ItemStack buildIcon(Player p, PlayerData d, TitleDef def) {
        var bm = plugin.getBuffManager();
        String tag = getDefTag(def.id());
        int star = getStarsSafe(d);
        double hp = getHpPreview(def.id()) + (star * 2.0);
        double red = getReductionPreview(def.id(), star);
        boolean owned = bm.hasTitle(p, def.id());
        boolean active = def.id().equalsIgnoreCase(getActiveTitleSafe(d));

        List<String> lore = new ArrayList<>();
        lore.add("&8----------------------------------");
        lore.add("&7Hien thi canh ten: &f" + p.getName() + " " + tag);
        if (def.page() == 1) {
            lore.add("&7Gia rank: " + def.priceText() + " &8| &7Cap sao: &e" + star + "/3★");
        } else {
            lore.add("&7Do kho: " + def.diffLabel() + " &8| &7Cap sao: &e" + star + "/3★");
            lore.add("&7Dieu kien: &f" + def.goal1());
            if (!def.goal2().isEmpty()) lore.add("&7Dieu kien: &f" + def.goal2());
            if ("eclipse_monarch".equals(def.id())) {
                lore.add("&7Set 15 (XV): " + (bm.hasSetXV(p) ? "&aDa so huu Set XV" : "&cChua co Set XV"));
            }
        }
        lore.add("&7Phong thu: &bGiam " + df.format(red) + "% sat thuong &8| &a+" + df.format(hp) + " HP");
        lore.add("&7Sat thuong danh hieu: &7+0% Sat thuong");
        lore.add("&7Dac quyen: &f" + def.perkText());
        lore.add("&8----------------------------------");
        if (owned) {
            lore.add(active ? "&a● Dang trang bi &8(&e/title upgrade &7de nang sao&8)" : "&e▸ Bam chuot trai de gan danh hieu");
        } else {
            lore.add(def.page() == 1 ? "&c✖ Chua so huu (Gia: " + def.priceText() + "&c)" : "&6◈ Dang cay nhiem vu (/title)");
        }
        return makeItem(def.icon(), tag + " &8- " + def.displayName(), lore.toArray(new String[0]));
    }

    private String getDefTag(String id) {
        TitleDef def = plugin.getTitleRegistry().get(id);
        return def == null ? "" : def.baseTag();
    }

    private String getActiveTitleSafe(PlayerData d) {
        if (d == null) return "";
        try {
            Object val = d.getClass().getMethod("getActiveTitle").invoke(d);
            return val == null ? "" : val.toString();
        } catch (Exception ignored) {
            return "";
        }
    }

    private int getStarsSafe(PlayerData d) {
        if (d == null) return 0;
        try {
            Object val = d.getClass().getMethod("getStars").invoke(d);
            if (val instanceof Number n) return n.intValue();
        } catch (Exception ignored) {
        }
        return 0;
    }

    private double getHpPreview(String id) {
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
            case "meteorlord" -> 46.0;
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

    private double getReductionPreview(String id, int stars) {
        double base = switch (id.toLowerCase()) {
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
            case "meteorlord" -> 62.0;
            case "unyielding" -> 70.0;
            case "titan" -> 68.0;
            case "sovereign" -> 70.0;
            case "abyssal" -> 74.0;

            case "runeforged" -> 68.0;
            case "nocturne_emperor" -> 80.0;
            case "eclipse_monarch" -> 85.0;
            default -> 40.0;
        };
        return Math.min(88.0, base + (Math.max(0, stars) * 1.0));
    }

    private ItemStack makeItem(Material mat, String name, String... loreLines) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(color(name));
            List<String> lore = new ArrayList<>();
            for (String line : loreLines) lore.add(color(line));
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }
}
