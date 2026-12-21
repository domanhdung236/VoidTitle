package asia.lumine.voidtitle.command;

import asia.lumine.voidtitle.VoidTitlePlugin;
import asia.lumine.voidtitle.manager.BuffManager;
import asia.lumine.voidtitle.model.PlayerData;
import asia.lumine.voidtitle.model.TitleDef;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.DecimalFormat;
import java.util.*;

import static asia.lumine.voidtitle.manager.BuffManager.colorHex;

public class TitleCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = List.of(
            "gui", "equip", "unequip", "upgrade", "craft", "stats", "farm", "help",
            "give", "unlock", "reset", "resetall", "reload"
    );

    private final VoidTitlePlugin plugin;
    private final DecimalFormat df = new DecimalFormat("0.#");
    private final DecimalFormat nf = new DecimalFormat("#,###");

    public TitleCommand(VoidTitlePlugin plugin) {
        this.plugin = plugin;
    }

    private String prefix() {
        return colorHex(plugin.getConfig().getString(
                "messages.prefix",
                "&#5B2C6F✦ &#D980FA&lᴠᴏɪᴅ ᴛɪᴛʟᴇ &8┃ &7"
        ));
    }

    private boolean invokeOpenGui(Object mgr, Player p, int page) {
        if (mgr == null) return false;
        String[] methods = {"openGui", "open", "openMenu"};
        for (String name : methods) {
            try {
                Method m = mgr.getClass().getMethod(name, Player.class, int.class);
                m.invoke(mgr, p, page);
                return true;
            } catch (NoSuchMethodException ignored) {
            } catch (Exception e) {
                e.printStackTrace();
                return true;
            }
            try {
                Method m = mgr.getClass().getMethod(name, Player.class);
                m.invoke(mgr, p);
                return true;
            } catch (NoSuchMethodException ignored) {
            } catch (Exception e) {
                e.printStackTrace();
                return true;
            }
        }
        return false;
    }

    private void openGuiSafe(Player p, int page) {
        if (p == null) return;
        String[] getterNames = {"getTitleGuiManager", "getGuiManager", "getTitleGui", "getGui"};
        for (String name : getterNames) {
            try {
                Method m = plugin.getClass().getMethod(name);
                if (invokeOpenGui(m.invoke(plugin), p, page)) return;
            } catch (Exception ignored) {
            }
        }
        try {
            for (Method m : plugin.getClass().getMethods()) {
                if (m.getParameterCount() == 0 && m.getReturnType().getSimpleName().toLowerCase(Locale.ROOT).contains("gui")) {
                    if (invokeOpenGui(m.invoke(plugin), p, page)) return;
                }
            }
            for (Field f : plugin.getClass().getDeclaredFields()) {
                if (f.getType().getSimpleName().toLowerCase(Locale.ROOT).contains("gui")) {
                    f.setAccessible(true);
                    if (invokeOpenGui(f.get(plugin), p, page)) return;
                }
            }
        } catch (Exception ignored) {
        }
        p.sendMessage(prefix() + colorHex("&cKhông tìm thấy GUI Manager trong plugin!"));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        BuffManager bm = plugin.getBuffManager();

        if (args.length == 0) {
            if (!(sender instanceof Player p)) {
                sender.sendMessage(colorHex("&cLệnh này chỉ dành cho người chơi! Dùng: &f/" + label + " help"));
                return true;
            }
            if (!p.hasPermission("voidtitle.use")) {
                p.sendMessage(prefix() + colorHex(plugin.getConfig().getString("messages.no-permission", "&cBạn không có quyền thực hiện lệnh này!")));
                return true;
            }
            openGuiSafe(p, 1);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);

        switch (sub) {
            case "gui", "menu", "open" -> {
                if (!(sender instanceof Player p)) {
                    sender.sendMessage(colorHex("&cLệnh này chỉ dành cho người chơi!"));
                    return true;
                }
                int page = 1;
                if (args.length >= 2) {
                    try {
                        page = Integer.parseInt(args[1]);
                    } catch (NumberFormatException ignored) {
                        page = 1;
                    }
                }
                openGuiSafe(p, page);
                return true;
            }

            case "equip", "wear", "select" -> {
                if (!(sender instanceof Player p)) {
                    sender.sendMessage(colorHex("&cLệnh này chỉ dành cho người chơi!"));
                    return true;
                }
                if (args.length < 2) {
                    p.sendMessage(prefix() + colorHex("&eCách dùng: &f/" + label + " equip <id_danh_hieu>"));
                    return true;
                }
                String normId = BuffManager.normalizeId(args[1]);
                TitleDef def = plugin.getTitleRegistry().get(normId);
                BuffManager.TitleMeta meta = bm.getMeta(normId);
                if (def == null && meta == null) {
                    p.sendMessage(prefix() + colorHex("&cKhông tìm thấy danh hiệu &f" + args[1] + "&c!"));
                    return true;
                }
                if (!bm.hasTitle(p, normId)) {
                    p.sendMessage(prefix() + colorHex(plugin.getConfig().getString("messages.not-owned", "&cBạn chưa mở khóa danh hiệu này!")));
                    return true;
                }
                bm.equip(p, normId);
                String tag = bm.getPlayerTag(p, normId);
                String msg = plugin.getConfig().getString("messages.equipped", "&aĐã trang bị danh hiệu %title%&a!")
                        .replace("%title%", tag);
                p.sendMessage(prefix() + colorHex(msg));
                return true;
            }

            case "unequip", "remove", "off" -> {
                if (!(sender instanceof Player p)) {
                    sender.sendMessage(colorHex("&cLệnh này chỉ dành cho người chơi!"));
                    return true;
                }
                bm.unequip(p);
                p.sendMessage(prefix() + colorHex(plugin.getConfig().getString("messages.unequipped", "&eĐã gỡ danh hiệu đang đeo và toàn bộ buff.")));
                return true;
            }

            case "upgrade", "star" -> {
                if (!(sender instanceof Player p)) {
                    sender.sendMessage(colorHex("&cLệnh này chỉ dành cho người chơi!"));
                    return true;
                }
                bm.upgradeActiveTitle(p);
                return true;
            }

            case "craft", "forge" -> {
                if (!(sender instanceof Player p)) {
                    sender.sendMessage(colorHex("&cLệnh này chỉ dành cho người chơi!"));
                    return true;
                }
                bm.craftSecretTitle(p);
                return true;
            }

            case "stats", "info" -> {
                if (!(sender instanceof Player p)) {
                    sender.sendMessage(colorHex("&cLệnh này chỉ dành cho người chơi!"));
                    return true;
                }
                PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
                if (d != null) {
                    bm.checkQuests(p);
                }
                String activeId = getActiveTitleSafe(d);
                String curTag = activeId.isEmpty() ? "&7Chưa trang bị" : bm.getPlayerTag(p, activeId);
                double drPct = bm.getDamageReductionPercent(p);
                double titleHp = activeId.isEmpty() ? 0.0 : bm.getHpBonus(p, activeId);
                double masteryHp = bm.getMasteryHp(p);
                AttributeInstance maxHpAttr = p.getAttribute(Attribute.MAX_HEALTH);
                double maxHp = maxHpAttr != null ? maxHpAttr.getValue() : 20.0;

                int kills = d != null ? d.getKills() : 0;
                int blocks = d != null ? d.getBlocks() : 0;
                int meteors = d != null ? d.getMeteors() : 0;
                int totems = d != null ? d.getTotems() : 0;
                int shards = d != null ? d.getShards() : 0;

                p.sendMessage(prefix() + colorHex("&d&lᴛʜᴏɴɢ ѕᴏ ᴅᴀɴʜ ʜɪᴇᴜ"));
                p.sendMessage(colorHex(" &7▪ Đang đeo: " + curTag));
                p.sendMessage(colorHex(" &7▪ Đã mở: &#7BED9F" + bm.getOwnedCount(p) + "&8/&7" + BuffManager.CATALOG.size() + " &7danh hiệu"));
                p.sendMessage(colorHex(" &7▪ Giảm ST: &#74B9FF" + df.format(drPct) + "% &8| &7HP Title: &#7BED9F+" + df.format(titleHp) + " &8| &7Mastery: &#A29BFE+" + df.format(masteryHp)));
                p.sendMessage(colorHex(" &7▪ Máu tối đa: &#FF7675" + df.format(maxHp) + " HP"));
                p.sendMessage(colorHex(" &7▪ Kill: &#FF7675" + nf.format(kills) + " &8| &7Block: &#74B9FF" + nf.format(blocks) + " &8| &7Lõi: &#FF9F43" + nf.format(meteors)));
                p.sendMessage(colorHex(" &7▪ Totem: &#FDCB6E" + nf.format(totems) + " &8| &7Mảnh Cổ Ngữ: &#D980FA" + nf.format(shards)));
                return true;
            }

            case "farm", "quests", "quest" -> {
                if (!(sender instanceof Player p)) {
                    sender.sendMessage(colorHex("&cLệnh này chỉ dành cho người chơi!"));
                    return true;
                }
                PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
                if (d != null) {
                    bm.checkQuests(p);
                }
                int kills = d != null ? d.getKills() : 0;
                int blocks = d != null ? d.getBlocks() : 0;
                int meteors = d != null ? d.getMeteors() : 0;
                int totems = d != null ? d.getTotems() : 0;

                int vTotem = plugin.getConfig().getInt("ultimate-quests.void-sovereign.totems", 300);
                int vBlock = plugin.getConfig().getInt("ultimate-quests.void-sovereign.blocks", 450000);
                int vMeteor = plugin.getConfig().getInt("ultimate-quests.void-sovereign.meteors", 2000);
                int vKill = plugin.getConfig().getInt("ultimate-quests.void-sovereign.kills", 1500);

                int oTotem = plugin.getConfig().getInt("ultimate-quests.omnipotent-void.totems", 500);
                int oBlock = plugin.getConfig().getInt("ultimate-quests.omnipotent-void.blocks", 800000);
                int oMeteor = plugin.getConfig().getInt("ultimate-quests.omnipotent-void.meteors", 3500);
                int oKill = plugin.getConfig().getInt("ultimate-quests.omnipotent-void.kills", 2500);

                p.sendMessage(prefix() + colorHex("&6&lᴛɪᴇɴ ᴅᴏ ᴄᴀʏ ᴅᴀɴʜ ʜɪᴇᴜ ᴠɪᴘ (ѕᴇᴛ 14)"));
                p.sendMessage(colorHex(" &7▪ Chỉ số hiện tại: Kill &f" + nf.format(kills) + "&7, Block &f" + nf.format(blocks) + "&7, Lõi &f" + nf.format(meteors) + "&7, Totem &f" + nf.format(totems)));
                p.sendMessage(colorHex(" &d▪ Chúa Tể Void: &f" + nf.format(totems) + "/" + nf.format(vTotem) + " Totem &8| &f" + nf.format(blocks) + "/" + nf.format(vBlock) + " Block &8| &f" + nf.format(meteors) + "/" + nf.format(vMeteor) + " Lõi &8| &f" + nf.format(kills) + "/" + nf.format(vKill) + " Kill"));
                p.sendMessage(colorHex(" &c▪ Vô Ngã Void: &f" + nf.format(totems) + "/" + nf.format(oTotem) + " Totem &8| &f" + nf.format(blocks) + "/" + nf.format(oBlock) + " Block &8| &f" + nf.format(meteors) + "/" + nf.format(oMeteor) + " Lõi &8| &f" + nf.format(kills) + "/" + nf.format(oKill) + " Kill"));
                return true;
            }

            case "give", "unlock" -> {
                if (!sender.hasPermission("voidtitle.admin")) {
                    sender.sendMessage(prefix() + colorHex(plugin.getConfig().getString("messages.no-permission", "&cBạn không có quyền thực hiện lệnh này!")));
                    return true;
                }
                if (args.length < 3) {
                    sender.sendMessage(prefix() + colorHex("&eCách dùng: &f/" + label + " " + sub + " <người_chơi> <id_danh_hieu>"));
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    sender.sendMessage(prefix() + colorHex("&cNgười chơi &f" + args[1] + " &ckhông online!"));
                    return true;
                }
                String normId = BuffManager.normalizeId(args[2]);
                if (plugin.getTitleRegistry().get(normId) == null && bm.getMeta(normId) == null) {
                    sender.sendMessage(prefix() + colorHex("&cKhông tồn tại danh hiệu &f" + args[2] + "&c!"));
                    return true;
                }
                bm.unlock(target, normId);
                bm.equip(target, normId);
                sender.sendMessage(prefix() + colorHex("&aĐã cấp và trang bị danh hiệu &f" + normId + " &acho &f" + target.getName() + "&a!"));
                return true;
            }

            case "reset" -> {
                if (!sender.hasPermission("voidtitle.admin")) {
                    sender.sendMessage(prefix() + colorHex(plugin.getConfig().getString("messages.no-permission", "&cBạn không có quyền thực hiện lệnh này!")));
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage(prefix() + colorHex("&eCách dùng: &f/" + label + " reset <người_chơi>"));
                    return true;
                }
                OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
                if (target.getUniqueId() == null) {
                    sender.sendMessage(prefix() + colorHex("&cKhông tìm thấy người chơi &f" + args[1] + "&c!"));
                    return true;
                }
                bm.resetPlayerOnline(target.getUniqueId());
                String name = target.getName() != null ? target.getName() : args[1];
                String msg = plugin.getConfig().getString("messages.reset-player-success", "&aĐã reset dữ liệu danh hiệu của &f%player%&a.")
                        .replace("%player%", name);
                sender.sendMessage(prefix() + colorHex(msg));
                return true;
            }

            case "resetall" -> {
                if (!sender.hasPermission("voidtitle.admin")) {
                    sender.sendMessage(prefix() + colorHex(plugin.getConfig().getString("messages.no-permission", "&cBạn không có quyền thực hiện lệnh này!")));
                    return true;
                }
                int count = Bukkit.getOnlinePlayers().size();
                bm.resetAllOnline();
                String msg = plugin.getConfig().getString("messages.reset-all-success", "&aĐã reset toàn bộ dữ liệu của &f%count% &angười chơi.")
                        .replace("%count%", String.valueOf(count));
                sender.sendMessage(prefix() + colorHex(msg));
                return true;
            }

            case "reload" -> {
                if (!sender.hasPermission("voidtitle.admin")) {
                    sender.sendMessage(prefix() + colorHex(plugin.getConfig().getString("messages.no-permission", "&cBạn không có quyền thực hiện lệnh này!")));
                    return true;
                }
                plugin.reloadConfig();
                for (Player online : Bukkit.getOnlinePlayers()) {
                    bm.applyBuffs(online);
                }
                sender.sendMessage(prefix() + colorHex(plugin.getConfig().getString("messages.reload-success", "&aĐã tải lại cấu hình VoidTitle thành công!")));
                return true;
            }

            case "help" -> {
                sender.sendMessage(prefix() + colorHex("&d&lᴅᴀɴʜ ѕᴀᴄʜ ʟᴇɴʜ ᴠᴏɪᴅ ᴛɪᴛʟᴇ"));
                sender.sendMessage(colorHex(" &e/" + label + " &8- &7Mở GUI danh hiệu (6 trang)"));
                sender.sendMessage(colorHex(" &e/" + label + " equip <id> &8- &7Trang bị danh hiệu đã mở"));
                sender.sendMessage(colorHex(" &e/" + label + " unequip &8- &7Tháo danh hiệu & buff"));
                sender.sendMessage(colorHex(" &e/" + label + " upgrade &8- &7Nâng cấp sao danh hiệu"));
                sender.sendMessage(colorHex(" &e/" + label + " craft &8- &7Chế tạo danh hiệu Cổ Ngữ"));
                sender.sendMessage(colorHex(" &e/" + label + " stats &8| &e/" + label + " farm &8- &7Xem chỉ số & mốc cày"));
                if (sender.hasPermission("voidtitle.admin")) {
                    sender.sendMessage(colorHex(" &c/" + label + " give <player> <id> &8- &7Cấp danh hiệu"));
                    sender.sendMessage(colorHex(" &c/" + label + " reset <player> &8| &cresetall &8| &creload"));
                }
                return true;
            }

            default -> {
                sender.sendMessage(prefix() + colorHex("&cLệnh con không hợp lệ! Dùng &f/" + label + " help&c."));
                return true;
            }
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            String input = args[0].toLowerCase(Locale.ROOT);
            List<String> out = new ArrayList<>();
            for (String s : SUBCOMMANDS) {
                if ((s.equals("give") || s.equals("unlock") || s.equals("reset") || s.equals("resetall") || s.equals("reload"))
                        && !sender.hasPermission("voidtitle.admin")) {
                    continue;
                }
                if (s.startsWith(input)) {
                    out.add(s);
                }
            }
            return out;
        }

        if (args.length == 2) {
            String sub = args[0].toLowerCase(Locale.ROOT);
            String input = args[1].toLowerCase(Locale.ROOT);
            if (sub.equals("equip") || sub.equals("wear") || sub.equals("select")) {
                List<String> ids = new ArrayList<>();
                for (BuffManager.TitleMeta meta : BuffManager.CATALOG.values()) {
                    if (meta.id().toLowerCase(Locale.ROOT).startsWith(input)) {
                        ids.add(meta.id());
                    }
                }
                return ids;
            }
            if (sub.equals("give") || sub.equals("unlock") || sub.equals("reset")) {
                List<String> names = new ArrayList<>();
                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (p.getName().toLowerCase(Locale.ROOT).startsWith(input)) {
                        names.add(p.getName());
                    }
                }
                return names;
            }
        }

        if (args.length == 3 && (args[0].equalsIgnoreCase("give") || args[0].equalsIgnoreCase("unlock"))) {
            String input = args[2].toLowerCase(Locale.ROOT);
            List<String> ids = new ArrayList<>();
            for (BuffManager.TitleMeta meta : BuffManager.CATALOG.values()) {
                if (meta.id().toLowerCase(Locale.ROOT).startsWith(input)) {
                    ids.add(meta.id());
                }
            }
            return ids;
        }

        return Collections.emptyList();
    }

    private String getActiveTitleSafe(PlayerData d) {
        if (d == null) return "";
        try {
            Method m = d.getClass().getMethod("getActiveTitle");
            Object val = m.invoke(d);
            return val == null ? "" : val.toString();
        } catch (Exception ignored) {
            return "";
        }
    }
}
