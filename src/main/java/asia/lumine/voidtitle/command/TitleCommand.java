package asia.lumine.voidtitle.command;

import asia.lumine.voidtitle.VoidTitlePlugin;
import asia.lumine.voidtitle.manager.BuffManager;
import asia.lumine.voidtitle.model.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static asia.lumine.voidtitle.VoidTitlePlugin.PREFIX;

public class TitleCommand implements CommandExecutor, TabCompleter {

    private final VoidTitlePlugin plugin;
    private final Map<String, Long> pendingReset = new ConcurrentHashMap<>();

    public TitleCommand(VoidTitlePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Cho phép cả Console lẫn Admin dùng /title resetdata và /title give
        if (args.length >= 1) {
            String first = args[0].toLowerCase(Locale.ROOT);
            if (first.equals("resetdata")) {
                return handleResetData(sender, args);
            }
            if (first.equals("give")) {
                return handleGive(sender, args);
            }
        }

        if (!(sender instanceof Player p)) {
            sender.sendMessage("Lệnh này chỉ dành cho người chơi (Console dùng: /title resetdata | /title give).");
            return true;
        }

        if (args.length == 0) {
            plugin.getGuiManager().openGui(p, 1);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        var bm = plugin.getBuffManager();
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());

        switch (sub) {
            case "help", "huongdan", "?" -> {
                p.sendMessage(BuffManager.colorHex("&8&m----------------------------------------------"));
                p.sendMessage(BuffManager.colorHex("&5&lᴠᴏɪᴅ ʙᴏxᴘᴠᴘ &8- &d&lʜᴜᴏɴɢ ᴅᴀɴ ᴅᴀɴʜ ʜɪᴇᴜ"));
                p.sendMessage(BuffManager.colorHex("&e/title &8- &7Mở giao diện danh hiệu & bảng giá rank (Trang 1/4)."));
                p.sendMessage(BuffManager.colorHex("&e/title farm &8- &7Kiểm tra tiến độ cày & mở trang quest (Trang 2/4)."));
                p.sendMessage(BuffManager.colorHex("&e/title upgrade &8- &7Nâng cấp sao (★ -> ★★★) cho danh hiệu đang đeo."));
                p.sendMessage(BuffManager.colorHex("&e/title craft &8- &7Ghép 50 Mảnh Cổ Ngữ lấy danh hiệu bí mật."));
                p.sendMessage(BuffManager.colorHex("&e/title mastery &8- &7Xem tiến độ bộ sưu tập danh hiệu."));
                p.sendMessage(BuffManager.colorHex("&e/title stats &8- &7Xem Kill, Block, Thiên thạch, Totem & Mảnh."));
                p.sendMessage(BuffManager.colorHex("&e/title off &8- &7Gỡ danh hiệu đang dùng."));
                p.sendMessage(BuffManager.colorHex("&e/quest &8- &7Mở nhanh trang nhiệm vụ cày danh hiệu."));
                if (isAdmin(p)) {
                    p.sendMessage(BuffManager.colorHex("&c/title give <id> <player> &8- &7Cấp & đeo danh hiệu."));
                    p.sendMessage(BuffManager.colorHex("&c/title resetdata [all|<player>] &8- &7Reset dữ liệu Title."));
                }
                p.sendMessage(BuffManager.colorHex("&8&m----------------------------------------------"));
            }
            case "upgrade", "nangsao", "prestige" -> bm.upgradeActiveTitle(p);
            case "craft", "ghep" -> bm.craftSecretTitle(p);
            case "mastery", "bosuutap" -> p.sendMessage(BuffManager.colorHex(
                    PREFIX + "&7Bộ sưu tập đã mở: &a" + bm.getOwnedCount(p) + "/" + BuffManager.CATALOG.size()
                            + " &7danh hiệu &8(&a+" + (int) bm.getMasteryHp(p) + " HP &8| &bGiảm "
                            + (int) bm.getDamageReductionPercent(p) + "% ST&8)"
            ));
            case "farm", "claim", "check" -> {
                if (d == null) {
                    p.sendMessage(BuffManager.colorHex(PREFIX + "&eDữ liệu đang được tải, vui lòng thử lại sau vài giây!"));
                    return true;
                }
                bm.checkQuests(p);
                p.sendMessage(BuffManager.colorHex(
                        PREFIX + "&7Totem: &e" + d.getTotems()
                                + " &8| &7Khối: &b" + d.getBlocks()
                                + " &8| &7Lõi: &6" + d.getMeteors()
                                + " &8| &7Kill: &c" + d.getKills()
                ));
                plugin.getGuiManager().openGui(p, 2);
            }
            case "off", "remove", "go" -> bm.unequip(p);
            case "stats" -> {
                if (d == null) {
                    p.sendMessage(BuffManager.colorHex(PREFIX + "&eDữ liệu đang được tải, vui lòng thử lại sau vài giây!"));
                    return true;
                }
                p.sendMessage(BuffManager.colorHex(
                        PREFIX + "&7Kill: &c" + d.getKills()
                                + " &8| &7Block: &b" + d.getBlocks()
                                + " &8| &7Thiên thạch: &6" + d.getMeteors()
                                + " &8| &7Totem: &e" + d.getTotems()
                                + " &8| &7Mảnh: &d" + d.getShards()
                ));
            }
            default -> plugin.getGuiManager().openGui(p, 1);
        }
        return true;
    }

    private boolean handleGive(CommandSender sender, String[] args) {
        if (!isAdmin(sender)) {
            sender.sendMessage(BuffManager.colorHex(PREFIX + "&cBạn không có quyền dùng lệnh này."));
            return true;
        }
        if (args.length < 3) {
            sender.sendMessage(BuffManager.colorHex(PREFIX + "&cDùng: &e/title give <id> <player>"));
            return true;
        }

        var bm = plugin.getBuffManager();
        String normId = BuffManager.normalizeId(args[1]);
        var meta = bm.getMeta(normId);
        var def = plugin.getTitleRegistry().get(args[1]);
        if (def == null && !normId.equalsIgnoreCase(args[1])) {
            def = plugin.getTitleRegistry().get(normId);
        }
        String finalId = (meta != null) ? meta.id() : (def != null ? def.id() : "");

        Player target = Bukkit.getPlayerExact(args[2]);
        if (target == null) {
            target = Bukkit.getPlayer(args[2]);
        }

        if (finalId.isEmpty() || target == null) {
            sender.sendMessage(BuffManager.colorHex(PREFIX + "&cID danh hiệu hoặc người chơi không hợp lệ."));
            return true;
        }

        bm.unlock(target, finalId);
        bm.equip(target, finalId);
        sender.sendMessage(BuffManager.colorHex(
                PREFIX + "&aĐã cấp và gắn danh hiệu &f" + finalId + " &acho &f" + target.getName() + "&a."
        ));
        return true;
    }

    private boolean handleResetData(CommandSender sender, String[] args) {
        if (!isAdmin(sender)) {
            sender.sendMessage(BuffManager.colorHex(PREFIX + "&cBạn không có quyền dùng lệnh này."));
            return true;
        }

        String senderKey = (sender instanceof Player p) ? p.getUniqueId().toString() : "CONSOLE";
        long timeoutSec = Math.max(5L, plugin.getConfig().getLong("reset.confirm-timeout-seconds", 30L));
        long timeoutMs = timeoutSec * 1000L;

        String targetArg = "all";
        String actionArg = "";
        if (args.length >= 2) {
            String sub = args[1];
            if (sub.equalsIgnoreCase("confirm") || sub.equalsIgnoreCase("cancel")) {
                targetArg = "all";
                actionArg = sub;
            } else {
                targetArg = sub;
                if (args.length >= 3) {
                    actionArg = args[2];
                }
            }
        }

        // Reset toàn bộ (cần confirm để tránh bấm nhầm)
        if (targetArg.equalsIgnoreCase("all")) {
            if (actionArg.equalsIgnoreCase("cancel")) {
                pendingReset.remove(senderKey);
                sender.sendMessage(BuffManager.colorHex(PREFIX + "&7Đã hủy thao tác reset toàn bộ dữ liệu."));
                return true;
            }
            if (actionArg.equalsIgnoreCase("confirm")) {
                Long ts = pendingReset.remove(senderKey);
                if (ts == null || (System.currentTimeMillis() - ts) > timeoutMs) {
                    sender.sendMessage(BuffManager.colorHex(
                            PREFIX + "&cHãy gõ &f/title resetdata &ctrước, rồi xác nhận trong &e" + timeoutSec + " giây&c!"
                    ));
                    return true;
                }
                int deleted = plugin.getDataManager().resetAllData();
                plugin.getBuffManager().resetAllOnline();
                sender.sendMessage(BuffManager.colorHex(
                        PREFIX + "&aĐã reset toàn bộ dữ liệu Title! &7(&e" + deleted + " &7file đã xóa)"
                ));
                return true;
            }

            pendingReset.put(senderKey, System.currentTimeMillis());
            sender.sendMessage(BuffManager.colorHex(
                    PREFIX + "&c&lCẢNH BÁO! &eSẽ xóa toàn bộ Title & tiến độ của tất cả người chơi."
            ));
            sender.sendMessage(BuffManager.colorHex(
                    PREFIX + "&7Gõ &f/title resetdata confirm &7trong &e" + timeoutSec
                            + " giây &7để xác nhận, hoặc &f/title resetdata cancel &7để hủy."
            ));
            return true;
        }

        // Reset riêng 1 người chơi (hỗ trợ cả online và offline đã từng vào server)
        Player onlineTarget = Bukkit.getPlayerExact(targetArg);
        OfflinePlayer target = (onlineTarget != null) ? onlineTarget : Bukkit.getOfflinePlayerIfCached(targetArg);
        if (target == null) {
            sender.sendMessage(BuffManager.colorHex(
                    PREFIX + "&cKhông tìm thấy người chơi &e" + targetArg + " &ctrong dữ liệu server."
            ));
            return true;
        }

        UUID uuid = target.getUniqueId();
        String realName = (target.getName() != null) ? target.getName() : targetArg;
        boolean wiped = plugin.getDataManager().resetPlayerData(uuid);
        plugin.getBuffManager().resetPlayerOnline(uuid);

        if (wiped || onlineTarget != null) {
            sender.sendMessage(BuffManager.colorHex(
                    PREFIX + "&aĐã reset dữ liệu Title của &e" + realName + " &avề mặc định!"
            ));
        } else {
            sender.sendMessage(BuffManager.colorHex(
                    PREFIX + "&e" + realName + " &7chưa có file dữ liệu lưu, đã dọn cache & hiệu ứng nếu có."
            ));
        }
        return true;
    }

    private boolean isAdmin(CommandSender sender) {
        return sender.isOp()
                || sender.hasPermission("title.admin")
                || sender.hasPermission("voidtitle.admin");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            String prefix = args[0].toLowerCase(Locale.ROOT);
            List<String> subs = new ArrayList<>(List.of("help", "farm", "upgrade", "craft", "mastery", "stats", "off"));
            if (isAdmin(sender)) {
                subs.add("give");
                subs.add("resetdata");
            }
            for (String s : subs) {
                if (s.startsWith(prefix)) {
                    out.add(s);
                }
            }
            return out;
        }

        if (!isAdmin(sender)) {
            return List.of();
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("give")) {
            if (args.length == 2) {
                String prefix = args[1].toLowerCase(Locale.ROOT);
                Set<String> ids = new LinkedHashSet<>();
                for (var meta : BuffManager.CATALOG) {
                    ids.add(meta.id());
                }
                for (var def : plugin.getTitleRegistry().all()) {
                    ids.add(def.id());
                }
                for (String id : ids) {
                    if (id.toLowerCase(Locale.ROOT).startsWith(prefix)) {
                        out.add(id);
                    }
                }
            } else if (args.length == 3) {
                String prefix = args[2].toLowerCase(Locale.ROOT);
                for (Player online : Bukkit.getOnlinePlayers()) {
                    if (online.getName().toLowerCase(Locale.ROOT).startsWith(prefix)) {
                        out.add(online.getName());
                    }
                }
            }
            return out;
        }

        if (sub.equals("resetdata")) {
            if (args.length == 2) {
                String prefix = args[1].toLowerCase(Locale.ROOT);
                for (String kw : List.of("all", "confirm", "cancel")) {
                    if (kw.startsWith(prefix)) {
                        out.add(kw);
                    }
                }
                for (Player online : Bukkit.getOnlinePlayers()) {
                    if (online.getName().toLowerCase(Locale.ROOT).startsWith(prefix)) {
                        out.add(online.getName());
                    }
                }
            } else if (args.length == 3 && args[1].equalsIgnoreCase("all")) {
                String prefix = args[2].toLowerCase(Locale.ROOT);
                if ("confirm".startsWith(prefix)) {
                    out.add("confirm");
                }
                if ("cancel".startsWith(prefix)) {
                    out.add("cancel");
                }
            }
            return out;
        }

        return List.of();
    }
}
