package asia.lumine.voidtitle.gui;

import asia.lumine.voidtitle.VoidTitlePlugin;
import asia.lumine.voidtitle.manager.BuffManager;
import asia.lumine.voidtitle.model.PlayerData;
import asia.lumine.voidtitle.model.TitleDef;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.lang.reflect.Method;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static asia.lumine.voidtitle.manager.BuffManager.colorHex;

public class TitleGuiManager {

    public static final String GUI_P1 = colorHex("&#5B2C6F✦ &#D980FA&lᴠᴏɪᴅ ᴛɪᴛʟᴇ &8┃ &#FFE066ʀᴀɴᴋ & ɢɪᴀ &8(&f1/4&8)");
    public static final String GUI_P2 = colorHex("&#5B2C6F✦ &#D980FA&lᴠᴏɪᴅ ᴛɪᴛʟᴇ &8┃ &#7BED9Fǫᴜᴇѕᴛ ᴄᴀʏ &8(&f2/4&8)");
    public static final String GUI_P3 = colorHex("&#5B2C6F✦ &#D980FA&lᴠᴏɪᴅ ᴛɪᴛʟᴇ &8┃ &#FF9F43ᴅᴀᴄ ʙɪᴇᴛ &8(&f3/4&8)");
    public static final String GUI_P4 = colorHex("&#5B2C6F✦ &#D980FA&lᴠᴏɪᴅ ᴛɪᴛʟᴇ &8┃ &#FF5252ᴛᴏɪ ᴛʜᴜᴏɴɢ &8(&f4/4&8)");

    private static final String LINE = "&#4A235A&m                               ";

    private static final int[] CORNER_SLOTS = {0, 8, 45, 53};
    private static final int[] INNER_CORNER_SLOTS = {1, 7, 46, 52};
    private static final int[] TOP_BOTTOM_ACCENT = {3, 5};
    private static final int[] SIDE_PURPLE = {9, 17, 36, 44};
    private static final int[] SIDE_MAGENTA = {18, 26, 27, 35};

    private final VoidTitlePlugin plugin;
    private final DecimalFormat df = new DecimalFormat("0.#");
    private final DecimalFormat nf = new DecimalFormat("#,###");

    public TitleGuiManager(VoidTitlePlugin plugin) {
        this.plugin = plugin;
    }

    public void openGui(Player p, int page) {
        if (p == null) {
            return;
        }
        int safePage = Math.max(1, Math.min(4, page));
        BuffManager bm = plugin.getBuffManager();
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d != null) {
            bm.checkQuests(p);
        }

        String title = switch (safePage) {
            case 2 -> GUI_P2;
            case 3 -> GUI_P3;
            case 4 -> GUI_P4;
            default -> GUI_P1;
        };

        Inventory inv = Bukkit.createInventory(null, 54, title);
        paintVoidFrame(inv);

        int kills = d != null ? d.getKills() : 0;
        int blocks = d != null ? d.getBlocks() : 0;
        int meteors = d != null ? d.getMeteors() : 0;
        int totems = d != null ? d.getTotems() : 0;
        int shards = d != null ? d.getShards() : 0;
        int shardsReq = Math.max(1, plugin.getConfig().getInt("crafting.shards-required", 50));

        // Slot 4: Hồ sơ người chơi dạng đầu nhân vật
        inv.setItem(4, buildProfileHead(p, d, kills, blocks, meteors, totems, shards, shardsReq));

        // Vẽ toàn bộ danh hiệu thuộc trang hiện tại từ TitleRegistry
        for (TitleDef def : plugin.getTitleRegistry().all()) {
            if (def.page() == safePage && def.slot() >= 0 && def.slot() < 54) {
                inv.setItem(def.slot(), buildIcon(p, d, def, kills, blocks, meteors, totems, shards, shardsReq));
            }
        }

        // Trang 4: Ấn tích & chế tạo Cổ Ngữ ở giữa (slot 31)
        if (safePage == 4) {
            inv.setItem(31, buildCraftAltar(kills, blocks, meteors, totems, shards, shardsReq));
        }

        // Thanh điều hướng cố định (giữ nguyên slot 48, 49, 50 & loại vật phẩm)
        int totalCatalog = Math.max(BuffManager.CATALOG.size(), plugin.getTitleRegistry().all().size());
        int ownedCount = bm.getOwnedCount(p);

        if (safePage == 1) {
            inv.setItem(48, makeItem(Material.BARRIER, "&#FF5252&l✖ ɢᴏ ᴅᴀɴʜ ʜɪᴇᴜ",
                    true,
                    LINE,
                    "&7Tháo danh hiệu và toàn bộ buff",
                    "&7đang kích hoạt trên nhân vật.",
                    "",
                    "&#FF7979▸ Click để gỡ ngay",
                    LINE
            ));
            inv.setItem(49, buildPageBook(1, "&#FFE066ʀᴀɴᴋ & ɢɪᴀ", ownedCount, totalCatalog,
                    "Danh hiệu theo Rank (vĩnh viễn & tạm)"));
            inv.setItem(50, makeItem(Material.SPECTRAL_ARROW, "&#7BED9F&lᴛʀᴀɴɢ 2/4 &8» &#FFEAA7ǫᴜᴇѕᴛ",
                    false,
                    LINE,
                    "&7Xem danh sách danh hiệu cày",
                    "&7nhiệm vụ Kill, Block, Thiên thạch.",
                    "",
                    "&#7BED9F▸ Click để sang trang 2",
                    LINE
            ));
        } else if (safePage == 2) {
            inv.setItem(48, makeItem(Material.ARROW, "&#FFE066&l« ᴛʀᴀɴɢ 1/4 &8┃ &7ʀᴀɴᴋ",
                    false,
                    LINE,
                    "&7Quay lại trang danh hiệu Rank",
                    "&7và bảng giá tham khảo.",
                    "",
                    "&#FFE066▸ Click để về trang 1",
                    LINE
            ));
            inv.setItem(49, buildPageBook(2, "&#7BED9Fǫᴜᴇѕᴛ ᴄᴀʏ", ownedCount, totalCatalog,
                    "Hoàn thành mốc cày để tự mở khóa"));
            inv.setItem(50, makeItem(Material.SPECTRAL_ARROW, "&#FF9F43&lᴛʀᴀɴɢ 3/4 &8» &#FDCB6Eᴅᴀᴄ ʙɪᴇᴛ",
                    false,
                    LINE,
                    "&7Khám phá danh hiệu cấp cao",
                    "&7và các mốc thử thách khó.",
                    "",
                    "&#FF9F43▸ Click để sang trang 3",
                    LINE
            ));
        } else if (safePage == 3) {
            inv.setItem(48, makeItem(Material.ARROW, "&#7BED9F&l« ᴛʀᴀɴɢ 2/4 &8┃ &7ǫᴜᴇѕᴛ",
                    false,
                    LINE,
                    "&7Quay lại trang Quest cày cơ bản.",
                    "",
                    "&#7BED9F▸ Click để về trang 2",
                    LINE
            ));
            inv.setItem(49, buildPageBook(3, "&#FF9F43ᴅᴀᴄ ʙɪᴇᴛ", ownedCount, totalCatalog,
                    "Các danh hiệu trung & cao cấp"));
            inv.setItem(50, makeItem(Material.SPECTRAL_ARROW, "&#D980FA&lᴛʀᴀɴɢ 4/4 &8» &#FF5252ᴛᴏɪ ᴛʜᴜᴏɴɢ",
                    false,
                    LINE,
                    "&7Xem Cổ Ngữ bí mật và các",
                    "&7danh hiệu Tối Thượng mạnh nhất.",
                    "",
                    "&#D980FA▸ Click để sang trang 4",
                    LINE
            ));
        } else {
            inv.setItem(48, makeItem(Material.ARROW, "&#FF9F43&l« ᴛʀᴀɴɢ 3/4 &8┃ &7ᴅᴀᴄ ʙɪᴇᴛ",
                    false,
                    LINE,
                    "&7Quay lại trang danh hiệu Đặc Biệt.",
                    "",
                    "&#FF9F43▸ Click để về trang 3",
                    LINE
            ));
            inv.setItem(49, buildPageBook(4, "&#FF5252ʜᴜʏᴇɴ ʙɪ ᴛᴏɪ ᴛʜᴜᴏɴɢ", ownedCount, totalCatalog,
                    "Đỉnh cao sức mạnh của Void BoxPvP"));
            inv.setItem(50, makeItem(Material.BARRIER, "&#FF5252&l✖ ɢᴏ ᴅᴀɴʜ ʜɪᴇᴜ",
                    true,
                    LINE,
                    "&7Tháo danh hiệu và toàn bộ buff",
                    "&7đang kích hoạt trên nhân vật.",
                    "",
                    "&#FF7979▸ Click để gỡ ngay",
                    LINE
            ));
        }

        p.openInventory(inv);
    }

    private void paintVoidFrame(Inventory inv) {
        ItemStack voidGlass = makeBlankPane(Material.BLACK_STAINED_GLASS_PANE);
        ItemStack purplePane = makeBlankPane(Material.PURPLE_STAINED_GLASS_PANE);
        ItemStack magentaPane = makeBlankPane(Material.MAGENTA_STAINED_GLASS_PANE);

        for (int i = 0; i < 54; i++) {
            inv.setItem(i, voidGlass);
        }
        for (int slot : CORNER_SLOTS) {
            inv.setItem(slot, magentaPane);
        }
        for (int slot : INNER_CORNER_SLOTS) {
            inv.setItem(slot, purplePane);
        }
        for (int slot : TOP_BOTTOM_ACCENT) {
            inv.setItem(slot, purplePane);
        }
        for (int slot : SIDE_PURPLE) {
            inv.setItem(slot, purplePane);
        }
        for (int slot : SIDE_MAGENTA) {
            inv.setItem(slot, magentaPane);
        }
    }

    private ItemStack buildProfileHead(
            Player p, PlayerData d,
            int kills, int blocks, int meteors, int totems, int shards, int shardsReq
    ) {
        BuffManager bm = plugin.getBuffManager();
        String activeId = getActiveTitleSafe(d);
        String curTag = activeId.isEmpty() ? "&7Chưa trang bị" : getDefTag(activeId);
        String rankId = bm.getCurrentRankId(p);
        String rankLabel = rankId.isEmpty() ? "&7ᴍᴇᴍʙᴇʀ" : getDefTag(rankId);
        double redPct = bm.getDamageReductionPercent(p);
        double titleHp = activeId.isEmpty() ? 0.0 : bm.getHpBonus(p, activeId);
        boolean speedOn = !activeId.isEmpty() && bm.hasSpeed(activeId);

        AttributeInstance maxHpAttr = p.getAttribute(Attribute.MAX_HEALTH);
        double totalMaxHp = maxHpAttr != null ? maxHpAttr.getValue() : 20.0;
        int totalCatalog = Math.max(BuffManager.CATALOG.size(), plugin.getTitleRegistry().all().size());

        ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) skull.getItemMeta();
        if (meta != null) {
            try {
                meta.setOwningPlayer(p);
            } catch (Throwable ignored) {
            }
            meta.setDisplayName(colorHex("&#E056FD&l✦ &#D980FA&lʜᴏ ѕᴏ ᴅᴀɴʜ ʜɪᴇᴜ &#E056FD&l✦"));
            List<String> lore = new ArrayList<>();
            lore.add(colorHex(LINE));
            lore.add(colorHex("&#BB8FCE❖ &7Người chơi: &f&l" + p.getName()));
            lore.add(colorHex("&#BB8FCE❖ &7Rank hiện tại: " + rankLabel));
            lore.add(colorHex("&#BB8FCE❖ &7Bộ sưu tập: &#7BED9F" + bm.getOwnedCount(p) + "&8/&7" + totalCatalog + " &7danh hiệu"));
            lore.add(colorHex("&#BB8FCE❖ &7Đang trang bị: " + curTag));
            lore.add("");
            lore.add(colorHex("&#81ECEC&lᴄʜɪ ѕᴏ ᴛɪᴛʟᴇ"));
            lore.add(colorHex("  &7▪ Giảm ST: &#74B9FF" + df.format(redPct) + "% &8| &7Máu Title: &#7BED9F+" + df.format(titleHp) + " HP"));
            lore.add(colorHex("  &7▪ Sát thương: &7+0% &8| &7Tốc chạy: " + (speedOn ? "&#55EFC4Speed I" : "&8Không")));
            lore.add(colorHex("  &7▪ Máu thực tế: &#FF7675❤ " + df.format(p.getHealth()) + "&8/&f" + df.format(totalMaxHp) + " HP"));
            lore.add("");
            lore.add(colorHex("&#FFD32A&lᴛɪᴇɴ ᴅᴏ ᴄᴀʏ"));
            lore.add(colorHex("  &7▪ Kill: &#FF7675" + nf.format(kills) + " &8| &7Block: &#74B9FF" + nf.format(blocks)));
            lore.add(colorHex("  &7▪ Thiên thạch: &#FF9F43" + nf.format(meteors) + " &8| &7Totem: &#FDCB6E" + nf.format(totems)));
            lore.add(colorHex("  &7▪ Mảnh Cổ Ngữ: &#D980FA" + nf.format(shards) + "&8/&7" + shardsReq
                    + " " + buildProgressBar(shards, shardsReq, 8, "&#D980FA", "&8")));
            lore.add("");
            lore.add(colorHex("&8▸ &e/title upgrade &7nâng sao  &8|  &d/title craft &7ghép Cổ Ngữ"));
            lore.add(colorHex(LINE));
            meta.setLore(lore);
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS);
            skull.setItemMeta(meta);
        }
        return skull;
    }

    private ItemStack buildCraftAltar(int kills, int blocks, int meteors, int totems, int shards, int shardsReq) {
        boolean ready = shards >= shardsReq;
        String craftStatus = ready ? "&#55EFC4&l✔ ĐỦ MẢNH CHẾ TẠO!" : "&#FDCB6EĐang thu thập mảnh...";

        return makeItem(Material.AMETHYST_CLUSTER,
                "&#E056FD&l❖ &#D980FA&lᴀɴ ᴛɪᴄʜ & ᴄʜᴇ ᴛᴀᴏ ᴄᴏ ɴɢᴜ &#E056FD&l❖",
                ready,
                LINE,
                "&7Danh hiệu bí mật: &#8E44AD&l『 &#F368E0ᴄᴏ ɴɢᴜ &#8E44AD&l』",
                "&7Mảnh Cổ Ngữ: &#D980FA" + nf.format(shards) + "&8/&7" + shardsReq,
                "  " + buildProgressBar(shards, shardsReq, 12, "&#E056FD", "&8"),
                "&7Trạng thái: " + craftStatus,
                "",
                "&#FFEAA7&lᴛʜᴏɴɢ ѕᴏ ᴄᴀʏ ʜɪᴇɴ ᴛᴀɪ",
                "  &7▪ Kill: &#FF7675" + nf.format(kills) + " &8| &7Block: &#74B9FF" + nf.format(blocks),
                "  &7▪ Thiên thạch: &#FF9F43" + nf.format(meteors) + " &8| &7Totem: &#FDCB6E" + nf.format(totems),
                "",
                ready ? "&#55EFC4▸ Gõ &f/title craft &#55EFC4để rèn ngay!" : "&7▸ Săn người chơi & đào Thiên thạch để rơi mảnh",
                LINE
        );
    }

    private ItemStack buildPageBook(int page, String label, int owned, int total, String desc) {
        return makeItem(Material.BOOK,
                "&#D980FA&lᴛʀᴀɴɢ " + page + "/4 &8┃ " + label,
                true,
                LINE,
                "&7" + desc,
                "&7Vị trí: " + buildPageDots(page),
                "&7Đã mở khóa: &#7BED9F" + owned + "&8/&7" + total + " &7danh hiệu",
                "",
                "&8▸ &7Lệnh nhanh: &e/title farm &8| &e/title stats &8| &e/title help",
                LINE
        );
    }

    private ItemStack buildIcon(
            Player p, PlayerData d, TitleDef def,
            int kills, int blocks, int meteors, int totems, int shards, int shardsReq
    ) {
        BuffManager bm = plugin.getBuffManager();
        String normId = BuffManager.normalizeId(def.id());
        BuffManager.TitleMeta tMeta = bm.getMeta(normId);
        String tag = getDefTag(def.id());
        int star = getStarFor(d, def.id());
        double baseHp = tMeta != null ? tMeta.hp() : getHpPreview(normId);
        double baseDr = tMeta != null ? tMeta.dr() : getReductionPreview(normId);
        double hp = baseHp + (star * 2.0);
        double red = Math.min(88.0, baseDr + (star * 1.0));
        boolean hasSpeed = bm.hasSpeed(normId);

        boolean owned = bm.hasTitle(p, def.id());
        String activeNorm = BuffManager.normalizeId(getActiveTitleSafe(d));
        boolean active = !activeNorm.isEmpty() && activeNorm.equals(normId);

        String displayTitle = (def.displayName() != null && !def.displayName().isEmpty())
                ? def.displayName()
                : (tMeta != null ? tMeta.displayName() : normId);

        String statusBadge;
        if (active) {
            statusBadge = "&#55EFC4&l● ĐANG TRANG BỊ";
        } else if (owned) {
            statusBadge = "&#7BED9F&l✔ ĐÃ MỞ KHÓA";
        } else if (def.page() == 1) {
            statusBadge = "&#FF7675&l✖ CHƯA SỞ HỮU RANK";
        } else {
            statusBadge = "&#FDCB6E&l◈ CHƯA HOÀN THÀNH";
        }

        List<String> lore = new ArrayList<>();
        lore.add(LINE);
        lore.add("&7Trạng thái: " + statusBadge);
        lore.add("&7Hiển thị: " + tag + " &f" + p.getName());
        lore.add("&7Cấp sao: " + buildStars(star) + " &8(&f" + star + "/3&8)");
        lore.add("");

        // Thông tin điều kiện / giá
        if (def.page() == 1) {
            String cfgPrice = plugin.getConfig().getString("rank-prices." + normId);
            String priceText = (cfgPrice != null && !cfgPrice.isEmpty())
                    ? "&#FFE066" + cfgPrice
                    : nullSafe(def.priceText(), "&7Liên hệ Admin");
            lore.add("&#FFE066&lᴛʜᴏɴɢ ᴛɪɴ ʀᴀɴᴋ");
            lore.add("  &7▪ Giá tham khảo: " + priceText);
            lore.add("  &7▪ Hỗ trợ cả Rank vĩnh viễn & Rank tạm");
        } else {
            lore.add("&#FFEAA7&lᴅɪᴇᴜ ᴋɪᴇɴ ᴍᴏ ᴋʜᴏᴀ");
            if (!nullSafe(def.diffLabel(), "").isEmpty()) {
                lore.add("  &7▪ Độ khó: " + def.diffLabel());
            }
            if (!nullSafe(def.goal1(), "").isEmpty()) {
                lore.add("  &7▪ " + def.goal1());
            }
            if (!nullSafe(def.goal2(), "").isEmpty()) {
                lore.add("  &7▪ " + def.goal2());
            }
            addProgressLines(lore, normId, tMeta, kills, blocks, meteors, totems, shards, shardsReq, p);
        }

        lore.add("");
        lore.add("&#81ECEC&lᴄʜɪ ѕᴏ ᴄᴏɴɢ ᴛʜᴇᴍ");
        lore.add("  &7▪ Phòng thủ: &#74B9FFGiảm " + df.format(red) + "% ST");
        lore.add("  &7▪ Sinh lực: &#7BED9F+" + df.format(hp) + " HP &8(&7+2 HP/sao&8)");
        lore.add("  &7▪ Sát thương: &7+0%");
        if (hasSpeed) {
            lore.add("  &7▪ Hiệu ứng: &#55EFC4Speed I vĩnh viễn");
        }
        String perk = nullSafe(def.perkText(), "");
        if (!perk.isEmpty()) {
            lore.add("  &7▪ Đặc quyền: &f" + perk);
        }

        lore.add("");
        if (active) {
            lore.add("&#55EFC4▸ Đang dùng &8| &e/title upgrade &7để nâng sao");
        } else if (owned) {
            lore.add("&#FFE066▸ Click chuột trái để trang bị ngay!");
        } else if (def.page() == 1) {
            lore.add("&#FF7979▸ Sở hữu Rank tương ứng để mở khóa");
        } else {
            lore.add("&#FDCB6E▸ Cày đủ mốc để tự động mở khóa");
        }
        lore.add(LINE);

        Material iconMat = def.icon() != null ? def.icon() : Material.NAME_TAG;
        String itemName = active
                ? tag + " &8┃ " + displayTitle + " &#55EFC4✦"
                : tag + " &8┃ " + displayTitle;

        return makeItem(iconMat, itemName, active, lore.toArray(new String[0]));
    }

    private void addProgressLines(
            List<String> lore, String normId, BuffManager.TitleMeta tMeta,
            int kills, int blocks, int meteors, int totems, int shards, int shardsReq, Player p
    ) {
        if ("runeforged".equals(normId)) {
            lore.add("  &7▪ Mảnh: &#D980FA" + nf.format(shards) + "&8/&7" + shardsReq
                    + " " + buildProgressBar(shards, shardsReq, 10, "&#D980FA", "&8"));
            return;
        }
        if ("nocturne_emperor".equals(normId) || "eclipse_monarch".equals(normId)) {
            String path = "nocturne_emperor".equals(normId)
                    ? "ultimate-quests.nocturne-emperor."
                    : "ultimate-quests.eclipse-monarch.";
            int reqT = plugin.getConfig().getInt(path + "totems", "nocturne_emperor".equals(normId) ? 15 : 30);
            int reqB = plugin.getConfig().getInt(path + "blocks", "nocturne_emperor".equals(normId) ? 25000 : 50000);
            int reqM = plugin.getConfig().getInt(path + "meteors", "nocturne_emperor".equals(normId) ? 40 : 80);
            int reqK = plugin.getConfig().getInt(path + "kills", "nocturne_emperor".equals(normId) ? 80 : 150);

            lore.add("  &7▪ Totem: &#FDCB6E" + nf.format(totems) + "&8/&7" + nf.format(reqT)
                    + " " + buildProgressBar(totems, reqT, 8, "&#FDCB6E", "&8"));
            lore.add("  &7▪ Block: &#74B9FF" + nf.format(blocks) + "&8/&7" + nf.format(reqB)
                    + " " + buildProgressBar(blocks, reqB, 8, "&#74B9FF", "&8"));
            lore.add("  &7▪ Lõi: &#FF9F43" + nf.format(meteors) + "&8/&7" + nf.format(reqM)
                    + " " + buildProgressBar(meteors, reqM, 8, "&#FF9F43", "&8"));
            lore.add("  &7▪ Kill: &#FF7675" + nf.format(kills) + "&8/&7" + nf.format(reqK)
                    + " " + buildProgressBar(kills, reqK, 8, "&#FF7675", "&8"));

            if ("eclipse_monarch".equals(normId) && plugin.getConfig().getBoolean(path + "require-set-xv", false)) {
                lore.add("  &7▪ Set 15 (XV): " + (plugin.getBuffManager().hasSetXV(p) ? "&#55EFC4✔ Đã có" : "&#FF7675✖ Chưa có"));
            }
            return;
        }

        if (tMeta == null || tMeta.reqAmount() <= 0) {
            return;
        }

        switch (tMeta.reqType()) {
            case KILLS -> lore.add("  &7▪ Tiến độ: &#FF7675" + nf.format(kills) + "&8/&7" + nf.format(tMeta.reqAmount())
                    + " " + buildProgressBar(kills, tMeta.reqAmount(), 10, "&#FF7675", "&8"));
            case BLOCKS -> lore.add("  &7▪ Tiến độ: &#74B9FF" + nf.format(blocks) + "&8/&7" + nf.format(tMeta.reqAmount())
                    + " " + buildProgressBar(blocks, tMeta.reqAmount(), 10, "&#74B9FF", "&8"));
            case METEORS -> lore.add("  &7▪ Tiến độ: &#FF9F43" + nf.format(meteors) + "&8/&7" + nf.format(tMeta.reqAmount())
                    + " " + buildProgressBar(meteors, tMeta.reqAmount(), 10, "&#FF9F43", "&8"));
            case TOTEMS -> lore.add("  &7▪ Tiến độ: &#FDCB6E" + nf.format(totems) + "&8/&7" + nf.format(tMeta.reqAmount())
                    + " " + buildProgressBar(totems, tMeta.reqAmount(), 10, "&#FDCB6E", "&8"));
            case SHARDS_CRAFT -> lore.add("  &7▪ Mảnh: &#D980FA" + nf.format(shards) + "&8/&7" + nf.format(tMeta.reqAmount())
                    + " " + buildProgressBar(shards, tMeta.reqAmount(), 10, "&#D980FA", "&8"));
            default -> {
            }
        }
    }

    private String buildProgressBar(int current, int max, int length, String filledHex, String emptyHex) {
        if (max <= 0) {
            return "";
        }
        double ratio = Math.max(0.0, Math.min(1.0, (double) current / (double) max));
        int filled = (int) Math.round(ratio * length);
        StringBuilder sb = new StringBuilder();
        sb.append(filledHex);
        for (int i = 0; i < filled; i++) {
            sb.append("▮");
        }
        sb.append(emptyHex);
        for (int i = filled; i < length; i++) {
            sb.append("▯");
        }
        int pct = (int) Math.round(ratio * 100.0);
        return sb.append(" &f").append(pct).append("%").toString();
    }

    private String buildStars(int star) {
        int clamped = Math.max(0, Math.min(3, star));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            sb.append(i < clamped ? "&#FFD32A★" : "&8☆");
        }
        return sb.toString();
    }

    private String buildPageDots(int currentPage) {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= 4; i++) {
            if (i > 1) {
                sb.append(" ");
            }
            sb.append(i == currentPage ? "&#E056FD●" : "&8○");
        }
        return sb.toString();
    }

    private String getDefTag(String id) {
        if (id == null || id.isEmpty()) {
            return "";
        }
        BuffManager.TitleMeta meta = plugin.getBuffManager().getMeta(id);
        if (meta != null && meta.tag() != null && !meta.tag().isEmpty()) {
            return meta.tag();
        }
        TitleDef def = plugin.getTitleRegistry().get(id);
        return (def == null || def.baseTag() == null) ? "" : def.baseTag();
    }

    private String getActiveTitleSafe(PlayerData d) {
        if (d == null) {
            return "";
        }
        try {
            Method m = d.getClass().getMethod("getActiveTitle");
            Object val = m.invoke(d);
            return val == null ? "" : val.toString();
        } catch (Exception ignored) {
            return "";
        }
    }

    private int getStarFor(PlayerData d, String titleId) {
        if (d == null || titleId == null) {
            return 0;
        }
        try {
            Object val = d.getClass().getMethod("getStars").invoke(d);
            if (val instanceof Map<?, ?> map) {
                Object entry = map.get(titleId);
                if (entry == null) {
                    entry = map.get(BuffManager.normalizeId(titleId));
                }
                if (entry == null && "legendary".equalsIgnoreCase(titleId)) {
                    entry = map.get("legend");
                }
                if (entry == null && "meteorlord".equalsIgnoreCase(titleId)) {
                    entry = map.get("meteor_85");
                }
                if (entry instanceof Number n) {
                    return Math.max(0, Math.min(3, n.intValue()));
                }
            } else if (val instanceof Number n) {
                return Math.max(0, Math.min(3, n.intValue()));
            }
        } catch (Exception ignored) {
        }
        return 0;
    }

    private double getHpPreview(String normId) {
        return switch (normId.toLowerCase(Locale.ROOT)) {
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

    private double getReductionPreview(String normId) {
        return switch (normId.toLowerCase(Locale.ROOT)) {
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
    }

    private String nullSafe(String s, String fallback) {
        return s == null ? fallback : s;
    }

    private ItemStack makeBlankPane(Material mat) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(colorHex("&8 "));
            try {
                meta.setHideTooltip(true);
            } catch (NoSuchMethodError ignored) {
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack makeItem(Material mat, String name, boolean glow, String... loreLines) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(colorHex(name));
            if (loreLines != null && loreLines.length > 0) {
                List<String> lore = new ArrayList<>(loreLines.length);
                for (String line : loreLines) {
                    lore.add(colorHex(line));
                }
                meta.setLore(lore);
            }
            if (glow) {
                meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            }
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ATTRIBUTES);
            item.setItemMeta(meta);
        }
        return item;
    }
}
