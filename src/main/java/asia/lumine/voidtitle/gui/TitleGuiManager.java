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
import java.util.Map;

import static asia.lumine.voidtitle.manager.BuffManager.colorHex;

public class TitleGuiManager {

    public static final int TOTAL_PAGES = 6;

    public static final String GUI_P1 = colorHex("&#5B2C6F✦ &#D980FA&lᴠᴏɪᴅ ᴛɪᴛʟᴇ &8┃ &#FFE066ʀᴀɴᴋ & ɢɪᴀ &8(&f1/6&8)");
    public static final String GUI_P2 = colorHex("&#5B2C6F✦ &#D980FA&lᴠᴏɪᴅ ᴛɪᴛʟᴇ &8┃ &#7BED9Fʙʟᴏᴄᴋ & ᴛᴏᴛᴇᴍ &8(&f2/6&8)");
    public static final String GUI_P3 = colorHex("&#5B2C6F✦ &#D980FA&lᴠᴏɪᴅ ᴛɪᴛʟᴇ &8┃ &#FF7675ѕᴀᴛ ᴛʜᴜ ᴘᴠᴘ &8(&f3/6&8)");
    public static final String GUI_P4 = colorHex("&#5B2C6F✦ &#D980FA&lᴠᴏɪᴅ ᴛɪᴛʟᴇ &8┃ &#48DBFBᴛʜɪᴇɴ ᴛʜᴀᴄʜ &8(&f4/6&8)");
    public static final String GUI_P5 = colorHex("&#5B2C6F✦ &#D980FA&lᴠᴏɪᴅ ᴛɪᴛʟᴇ &8┃ &#FF9F43ᴅᴀᴄ ʙɪᴇᴛ & ᴄᴏ ɴɢᴜ &8(&f5/6&8)");
    public static final String GUI_P6 = colorHex("&#5B2C6F✦ &#D980FA&lᴠᴏɪᴅ ᴛɪᴛʟᴇ &8┃ &#FF5252ᴛᴏɪ ᴛʜᴜᴏɴɢ &8(&f6/6&8)");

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
        int safePage = Math.max(1, Math.min(TOTAL_PAGES, page));
        BuffManager bm = plugin.getBuffManager();
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d != null) {
            bm.checkQuests(p);
        }

        String title = switch (safePage) {
            case 2 -> GUI_P2;
            case 3 -> GUI_P3;
            case 4 -> GUI_P4;
            case 5 -> GUI_P5;
            case 6 -> GUI_P6;
            default -> GUI_P1;
        };

        Inventory inv = Bukkit.createInventory(null, 54, title);
        paintVoidFrame(inv);

        int kills = d != null ? d.getKills() : 0;
        int blocks = d != null ? d.getBlocks() : 0;
        int meteors = d != null ? d.getMeteors() : 0;
        int totems = d != null ? d.getTotems() : 0;
        int shards = d != null ? d.getShards() : 0;
        int shardsReq = Math.max(1, plugin.getConfig().getInt("crafting.shards-required", 120));
        int maxStar = Math.max(1, plugin.getConfig().getInt("star-upgrade.max-star", 3));

        int totalCatalog = Math.max(BuffManager.CATALOG.size(), plugin.getTitleRegistry().all().size());
        int ownedCount = bm.getOwnedCount(p);

        // Slot 4: Hồ sơ người chơi dạng đầu nhân vật
        inv.setItem(4, buildProfileHead(p, d, ownedCount, totalCatalog, kills, blocks, meteors, totems, shards, shardsReq));

        // Vẽ toàn bộ danh hiệu thuộc trang hiện tại từ TitleRegistry (chỉ chừa slot 31 ở trang 6)
        for (TitleDef def : plugin.getTitleRegistry().all()) {
            if (def.page() == safePage && def.slot() >= 0 && def.slot() < 54 && (safePage != 6 || def.slot() != 31)) {
                inv.setItem(def.slot(), buildIcon(p, d, def, maxStar, kills, blocks, meteors, totems, shards, shardsReq));
            }
        }

        // Trang 6: Ấn tích & chế tạo Cổ Ngữ ở giữa (slot 31)
        if (safePage == 6) {
            inv.setItem(31, buildCraftAltar(kills, blocks, meteors, totems, shards, shardsReq));
        }

        // Thanh điều hướng cố định (slot 48, 49, 50)
        String pageLabel = switch (safePage) {
            case 2 -> "&#7BED9Fʙʟᴏᴄᴋ & ᴛᴏᴛᴇᴍ";
            case 3 -> "&#FF7675ѕᴀᴛ ᴛʜᴜ ᴘᴠᴘ";
            case 4 -> "&#48DBFBᴛʜɪᴇɴ ᴛʜᴀᴄʜ";
            case 5 -> "&#FF9F43ᴅᴀᴄ ʙɪᴇᴛ & ᴄᴏ ɴɢᴜ";
            case 6 -> "&#FF5252ʜᴜʏᴇɴ ʙɪ ᴛᴏɪ ᴛʜᴜᴏɴɢ";
            default -> "&#FFE066ʀᴀɴᴋ & ɢɪᴀ";
        };
        String pageDesc = switch (safePage) {
            case 2 -> "Chuỗi cày Block & Totem";
            case 3 -> "Chuỗi Hạ gục người chơi (PvP)";
            case 4 -> "Chuỗi Đào Lõi Thiên Thạch";
            case 5 -> "Danh hiệu Đặc Biệt & Cổ Ngữ Bí Mật";
            case 6 -> "Tối Thượng & 2 Danh Hiệu VIP Đỉnh Cao";
            default -> "Danh hiệu theo Rank (vĩnh viễn & tạm)";
        };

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
        } else {
            int prev = safePage - 1;
            inv.setItem(48, makeItem(Material.ARROW, "&#FFE066&l« ᴛʀᴀɴɢ " + prev + "/" + TOTAL_PAGES,
                    false,
                    LINE,
                    "&7Quay lại trang trước.",
                    "",
                    "&#FFE066▸ Click để về trang " + prev,
                    LINE
            ));
        }

        inv.setItem(49, buildPageBook(safePage, pageLabel, ownedCount, totalCatalog, pageDesc));

        if (safePage == TOTAL_PAGES) {
            inv.setItem(50, makeItem(Material.BARRIER, "&#FF5252&l✖ ɢᴏ ᴅᴀɴʜ ʜɪᴇᴜ",
                    true,
                    LINE,
                    "&7Tháo danh hiệu và toàn bộ buff",
                    "&7đang kích hoạt trên nhân vật.",
                    "",
                    "&#FF7979▸ Click để gỡ ngay",
                    LINE
            ));
        } else {
            int next = safePage + 1;
            inv.setItem(50, makeItem(Material.SPECTRAL_ARROW, "&#7BED9F&lᴛʀᴀɴɢ " + next + "/" + TOTAL_PAGES + " &8»",
                    false,
                    LINE,
                    "&7Xem các danh hiệu ở trang tiếp theo.",
                    "",
                    "&#7BED9F▸ Click để sang trang " + next,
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
            Player p, PlayerData d, int ownedCount, int totalCatalog,
            int kills, int blocks, int meteors, int totems, int shards, int shardsReq
    ) {
        BuffManager bm = plugin.getBuffManager();
        String activeId = BuffManager.normalizeId(getActiveTitleSafe(d));
        String curTag = activeId.isEmpty() ? "" : getDefTag(activeId);
        if (curTag.isEmpty()) {
            curTag = "&7Chưa trang bị";
        }
        String rankId = bm.getCurrentRankId(p);
        String rankTag = rankId.isEmpty() ? "" : getDefTag(rankId);
        String rankLabel = rankTag.isEmpty() ? "&7ᴍᴇᴍʙᴇʀ" : rankTag;

        double redPct = bm.getDamageReductionPercent(p);
        double titleHp = activeId.isEmpty() ? 0.0 : bm.getHpBonus(p, activeId);
        boolean speedOn = !activeId.isEmpty() && bm.hasSpeed(activeId);

        AttributeInstance maxHpAttr = p.getAttribute(Attribute.MAX_HEALTH);
        double totalMaxHp = maxHpAttr != null ? maxHpAttr.getValue() : 20.0;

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
            lore.add(colorHex("&#BB8FCE❖ &7Bộ sưu tập: &#7BED9F" + ownedCount + "&8/&7" + totalCatalog + " &7danh hiệu"));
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
                "&#D980FA&lᴛʀᴀɴɢ " + page + "/" + TOTAL_PAGES + " &8┃ " + label,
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
            Player p, PlayerData d, TitleDef def, int maxStar,
            int kills, int blocks, int meteors, int totems, int shards, int shardsReq
    ) {
        BuffManager bm = plugin.getBuffManager();
        String normId = BuffManager.normalizeId(def.id());
        BuffManager.TitleMeta tMeta = bm.getMeta(normId);
        String tag = getDefTag(def.id());
        int star = getStarFor(d, def.id(), maxStar);
        double hpPerStar = plugin.getConfig().getDouble("star-upgrade.hp-per-star", 5.0);
        double drPerStar = plugin.getConfig().getDouble("star-upgrade.dr-per-star", 1.5);
        double maxDr = plugin.getConfig().getDouble("settings.max-dr-percent", 88.0);
        double baseHp = tMeta != null ? tMeta.hp() : 12.0;
        double baseDr = tMeta != null ? tMeta.dr() : 40.0;
        double hp = baseHp + (star * hpPerStar);
        double red = Math.min(maxDr, baseDr + (star * drPerStar));
        boolean hasSpeed = bm.hasSpeed(normId);

        boolean owned = bm.hasTitle(p, def.id());
        String activeNorm = BuffManager.normalizeId(getActiveTitleSafe(d));
        boolean active = !activeNorm.isEmpty() && activeNorm.equals(normId);

        String displayTitle = (tMeta != null && tMeta.displayName() != null && !tMeta.displayName().isEmpty())
                ? tMeta.displayName()
                : nullSafe(def.displayName(), normId);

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
        lore.add("&7Hiển thị: " + (tag.isEmpty() ? "&f" + p.getName() : tag + " &f" + p.getName()));
        lore.add("&7Cấp sao: " + buildStars(star, maxStar) + " &8(&f" + star + "/" + maxStar + "&8)");
        lore.add("");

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
        lore.add("  &7▪ Sinh lực: &#7BED9F+" + df.format(hp) + " HP &8(&7+" + df.format(hpPerStar) + " HP/sao&8)");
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

        Material iconMat = (def.icon() != null && def.icon() != Material.AIR) ? def.icon() : Material.NAME_TAG;
        String itemName = (tag.isEmpty() ? displayTitle : tag + " &8┃ " + displayTitle)
                + (active ? " &#55EFC4✦" : "");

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

        if ("nocturne_emperor".equals(normId) || "eclipse_monarch".equals(normId)
                || "void_sovereign".equals(normId) || "omnipotent_void".equals(normId)) {
            String path = switch (normId) {
                case "nocturne_emperor" -> "ultimate-quests.nocturne-emperor.";
                case "eclipse_monarch" -> "ultimate-quests.eclipse-monarch.";
                case "void_sovereign" -> "ultimate-quests.void-sovereign.";
                default -> "ultimate-quests.omnipotent-void.";
            };
            int defT = switch (normId) {
                case "nocturne_emperor" -> 120;
                case "eclipse_monarch" -> 250;
                case "void_sovereign" -> 300;
                default -> 500;
            };
            int defB = switch (normId) {
                case "nocturne_emperor" -> 200000;
                case "eclipse_monarch" -> 450000;
                case "void_sovereign" -> 450000;
                default -> 800000;
            };
            int defM = switch (normId) {
                case "nocturne_emperor" -> 500;
                case "eclipse_monarch" -> 1500;
                case "void_sovereign" -> 2000;
                default -> 3500;
            };
            int defK = switch (normId) {
                case "nocturne_emperor" -> 600;
                case "eclipse_monarch" -> 1500;
                case "void_sovereign" -> 1500;
                default -> 2500;
            };
            boolean defNeedSet = "void_sovereign".equals(normId) || "omnipotent_void".equals(normId);

            int reqT = plugin.getConfig().getInt(path + "totems", defT);
            int reqB = plugin.getConfig().getInt(path + "blocks", defB);
            int reqM = plugin.getConfig().getInt(path + "meteors", defM);
            int reqK = plugin.getConfig().getInt(path + "kills", defK);

            lore.add("  &7▪ Totem: &#FDCB6E" + nf.format(totems) + "&8/&7" + nf.format(reqT)
                    + " " + buildProgressBar(totems, reqT, 8, "&#FDCB6E", "&8"));
            lore.add("  &7▪ Block: &#74B9FF" + nf.format(blocks) + "&8/&7" + nf.format(reqB)
                    + " " + buildProgressBar(blocks, reqB, 8, "&#74B9FF", "&8"));
            lore.add("  &7▪ Lõi: &#FF9F43" + nf.format(meteors) + "&8/&7" + nf.format(reqM)
                    + " " + buildProgressBar(meteors, reqM, 8, "&#FF9F43", "&8"));
            lore.add("  &7▪ Kill: &#FF7675" + nf.format(kills) + "&8/&7" + nf.format(reqK)
                    + " " + buildProgressBar(kills, reqK, 8, "&#FF7675", "&8"));

            if (plugin.getConfig().getBoolean(path + "require-set-14", defNeedSet)) {
                lore.add("  &7▪ Set 14: " + (plugin.getBuffManager().hasSetXV(p) ? "&#55EFC4✔ Đã có" : "&#FF7675✖ Chưa có"));
            }
            return;
        }

        if (tMeta == null || tMeta.reqAmount() <= 0) {
            return;
        }

        int reqAmt = (int) Math.min(Integer.MAX_VALUE, tMeta.reqAmount());
        switch (tMeta.reqType()) {
            case KILLS -> lore.add("  &7▪ Tiến độ: &#FF7675" + nf.format(kills) + "&8/&7" + nf.format(reqAmt)
                    + " " + buildProgressBar(kills, reqAmt, 10, "&#FF7675", "&8"));
            case BLOCKS -> lore.add("  &7▪ Tiến độ: &#74B9FF" + nf.format(blocks) + "&8/&7" + nf.format(reqAmt)
                    + " " + buildProgressBar(blocks, reqAmt, 10, "&#74B9FF", "&8"));
            case METEORS -> lore.add("  &7▪ Tiến độ: &#FF9F43" + nf.format(meteors) + "&8/&7" + nf.format(reqAmt)
                    + " " + buildProgressBar(meteors, reqAmt, 10, "&#FF9F43", "&8"));
            case TOTEMS -> lore.add("  &7▪ Tiến độ: &#FDCB6E" + nf.format(totems) + "&8/&7" + nf.format(reqAmt)
                    + " " + buildProgressBar(totems, reqAmt, 10, "&#FDCB6E", "&8"));
            case SHARDS_CRAFT -> lore.add("  &7▪ Mảnh: &#D980FA" + nf.format(shards) + "&8/&7" + nf.format(reqAmt)
                    + " " + buildProgressBar(shards, reqAmt, 10, "&#D980FA", "&8"));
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

    private String buildStars(int star, int maxStar) {
        int clamped = Math.max(0, Math.min(maxStar, star));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < maxStar; i++) {
            sb.append(i < clamped ? "&#FFD32A★" : "&8☆");
        }
        return sb.toString();
    }

    private String buildPageDots(int currentPage) {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= TOTAL_PAGES; i++) {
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
            if (val == null) {
                return "";
            }
            String s = val.toString().trim();
            return (s.equalsIgnoreCase("none") || s.equalsIgnoreCase("null")) ? "" : s;
        } catch (Exception ignored) {
            return "";
        }
    }

    private int getStarFor(PlayerData d, String titleId, int maxStar) {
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
                    return Math.max(0, Math.min(maxStar, n.intValue()));
                }
            } else if (val instanceof Number n) {
                return Math.max(0, Math.min(maxStar, n.intValue()));
            }
        } catch (Exception ignored) {
        }
        return 0;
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
