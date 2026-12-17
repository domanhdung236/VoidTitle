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
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static asia.lumine.voidtitle.VoidTitlePlugin.PREFIX;

public class TitleCommand implements CommandExecutor, TabCompleter {

    private static final String[] DATA_FOLDERS = {"data", "playerdata", "players", "userdata"};
    private static final String[] DATA_FILES = {"data.yml", "playerdata.yml", "players.yml", "userdata.yml"};

    private final VoidTitlePlugin plugin;
    private final Map<String, Long> pendingReset = new ConcurrentHashMap<>();

    public TitleCommand(VoidTitlePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length >= 1) {
            String first = args[0].toLowerCase(Locale.ROOT);
            if (first.equals("reset")) {
                return handleReset(sender, args, false);
            }
            if (first.equals("resetdata")) {
                return handleReset(sender, args, true);
            }
            if (first.equals("give")) {
                return handleGive(sender, args);
            }
        }

        if (!(sender instanceof Player p)) {
            sender.sendMessage("Console dùng: /title reset data [all|<player>] | /title give <id> <player>");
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
                    p.sendMessage(BuffManager.colorHex("&c/title reset data [all|<player>] &8- &7Reset dữ liệu Title."));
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
                    p.sendMessage(BuffManager.colorHex(PREFIX + "&eDữ liệu đang tải, thử lại sau vài giây!"));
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
                    p.sendMessage(BuffManager.colorHex(PREFIX + "&eDữ liệu đang tải, thử lại sau vài giây!"));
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

    private boolean handleReset(CommandSender sender, String[] args, boolean compactAlias) {
        if (!isAdmin(sender)) {
            sender.sendMessage(BuffManager.colorHex(PREFIX + "&cBạn không có quyền dùng lệnh này."));
            return true;
        }

        if (!compactAlias && (args.length < 2 || !args[1].equalsIgnoreCase("data"))) {
            sender.sendMessage(BuffManager.colorHex(PREFIX + "&cCách dùng:"));
            sender.sendMessage(BuffManager.colorHex("&7  • &f/title reset data all &8- &7Reset toàn bộ dữ liệu Title"));
            sender.sendMessage(BuffManager.colorHex("&7  • &f/title reset data <tên> &8- &7Reset dữ liệu Title 1 người"));
            return true;
        }

        String baseCmd = compactAlias ? "/title resetdata" : "/title reset data";
        int idx = compactAlias ? 1 : 2;

        String targetArg = "all";
        String actionArg = "";
        if (args.length > idx) {
            String sub = args[idx];
            if (sub.equalsIgnoreCase("confirm") || sub.equalsIgnoreCase("cancel")) {
                targetArg = "all";
                actionArg = sub;
            } else {
                targetArg = sub;
                if (args.length > idx + 1) {
                    actionArg = args[idx + 1];
                }
            }
        }

        String senderKey = (sender instanceof Player p) ? p.getUniqueId().toString() : "CONSOLE";
        long timeoutSec = Math.max(5L, plugin.getConfig().getLong("reset.confirm-timeout-seconds", 30L));
        long timeoutMs = timeoutSec * 1000L;

        // Reset toàn bộ server (yêu cầu confirm để tránh bấm nhầm)
        if (targetArg.equalsIgnoreCase("all")) {
            if (actionArg.equalsIgnoreCase("cancel")) {
                pendingReset.remove(senderKey);
                sender.sendMessage(BuffManager.colorHex(PREFIX + "&7Đã hủy thao tác reset dữ liệu."));
                return true;
            }
            if (actionArg.equalsIgnoreCase("confirm")) {
                Long ts = pendingReset.remove(senderKey);
                if (ts == null || (System.currentTimeMillis() - ts) > timeoutMs) {
                    sender.sendMessage(BuffManager.colorHex(
                            PREFIX + "&cHãy gõ &f" + baseCmd + " &ctrước rồi xác nhận trong &e" + timeoutSec + " giây&c!"
                    ));
                    return true;
                }
                int deleted = wipeAllData();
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
                    PREFIX + "&7Gõ &f" + baseCmd + " confirm &7trong &e" + timeoutSec
                            + " giây &7để xác nhận, hoặc &f" + baseCmd + " cancel &7để hủy."
            ));
            return true;
        }

        // Reset riêng 1 người chơi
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
        boolean wiped = wipePlayerData(uuid);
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

    // Tự xử lý xóa dữ liệu ngay trong TitleCommand - không cần sửa DataManager.java
    private int wipeAllData() {
        int deleted = 0;
        Object dm = plugin.getDataManager();

        if (dm != null) {
            for (Field f : dm.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                try {
                    f.setAccessible(true);
                    Object val = f.get(dm);
                    if (val instanceof Map<?, ?> map) {
                        for (Object entryVal : map.values()) {
                            wipePlayerDataObject(entryVal);
                        }
                        map.clear();
                    } else if (val instanceof FileConfiguration cfg && isSafeDataConfig(f.getName(), cfg)) {
                        for (String key : new HashSet<>(cfg.getKeys(false))) {
                            cfg.set(key, null);
                        }
                    }
                } catch (Exception ignored) {
                }
            }
        }

        File dataFolder = plugin.getDataFolder();
        for (String folderName : DATA_FOLDERS) {
            File folder = new File(dataFolder, folderName);
            if (folder.exists() && folder.isDirectory()) {
                File[] files = folder.listFiles((dir, name) -> name.toLowerCase(Locale.ROOT).endsWith(".yml"));
                if (files != null) {
                    for (File file : files) {
                        if (file.delete()) deleted++;
                    }
                }
            }
        }
        for (String fileName : DATA_FILES) {
            File file = new File(dataFolder, fileName);
            if (file.exists() && file.delete()) deleted++;
        }

        if (dm != null) invokeZeroArgSave(dm);
        return deleted;
    }

    private boolean wipePlayerData(UUID uuid) {
        if (uuid == null) return false;
        boolean removed = false;
        String uuidStr = uuid.toString();
        Object dm = plugin.getDataManager();

        if (dm != null) {
            for (Field f : dm.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                try {
                    f.setAccessible(true);
                    Object val = f.get(dm);
                    if (val instanceof Map<?, ?> map) {
                        try {
                            Object obj = map.remove(uuid);
                            if (obj != null) {
                                wipePlayerDataObject(obj);
                                removed = true;
                            }
                        } catch (ClassCastException | NullPointerException ignored) {
                        }
                        try {
                            Object obj = map.remove(uuidStr);
                            if (obj != null) {
                                wipePlayerDataObject(obj);
                                removed = true;
                            }
                        } catch (ClassCastException | NullPointerException ignored) {
                        }
                    } else if (val instanceof FileConfiguration cfg && isSafeDataConfig(f.getName(), cfg)) {
                        if (cfg.contains(uuidStr)) {
                            cfg.set(uuidStr, null);
                            removed = true;
                        }
                        for (String secName : new String[]{"players", "data"}) {
                            ConfigurationSection sec = cfg.getConfigurationSection(secName);
                            if (sec != null && sec.contains(uuidStr)) {
                                sec.set(uuidStr, null);
                                removed = true;
                            }
                        }
                    }
                } catch (Exception ignored) {
                }
            }
        }

        File dataFolder = plugin.getDataFolder();
        for (String folderName : DATA_FOLDERS) {
            File playerFile = new File(new File(dataFolder, folderName), uuidStr + ".yml");
            if (playerFile.exists() && playerFile.delete()) removed = true;
        }

        if (removed && dm != null) invokeZeroArgSave(dm);
        return removed;
    }

    private boolean isSafeDataConfig(String fieldName, FileConfiguration cfg) {
        if (cfg == plugin.getConfig()) return false;
        String name = fieldName.toLowerCase(Locale.ROOT);
        if (name.contains("data") || name.contains("player") || name.contains("user")) return true;
        return !name.contains("msg") && !name.contains("lang") && !name.contains("message") && !name.contains("title");
    }

    private void wipePlayerDataObject(Object pd) {
        if (!(pd instanceof PlayerData)) return;
        for (Field f : pd.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            try {
                f.setAccessible(true);
                Class<?> type = f.getType();
                if (type == int.class) {
                    f.setInt(pd, 0);
                } else if (type == long.class) {
                    f.setLong(pd, 0L);
                } else if (type == double.class) {
                    f.setDouble(pd, 0.0);
                } else if (type == String.class) {
                    String n = f.getName().toLowerCase(Locale.ROOT);
                    if (n.contains("title") || n.contains("active")) f.set(pd, "");
                } else {
                    Object val = f.get(pd);
                    if (val instanceof Collection<?> col) col.clear();
                    else if (val instanceof Map<?, ?> map) map.clear();
                }
            } catch (Exception ignored) {
            }
        }
    }

    private void invokeZeroArgSave(Object dm) {
        for (Method m : dm.getClass().getDeclaredMethods()) {
            if (m.getParameterCount() == 0
                    && m.getReturnType() == void.class
                    && m.getName().toLowerCase(Locale.ROOT).contains("save")) {
                try {
                    m.setAccessible(true);
                    m.invoke(dm);
                    return;
                } catch (Exception ignored) {
                }
            }
        }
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
                subs.add("reset");
                subs.add("resetdata");
            }
            for (String s : subs) {
                if (s.startsWith(prefix)) out.add(s);
            }
            return out;
        }

        if (!isAdmin(sender)) return List.of();
        String sub = args[0].toLowerCase(Locale.ROOT);

        if (sub.equals("give")) {
            if (args.length == 2) {
                String prefix = args[1].toLowerCase(Locale.ROOT);
                Set<String> ids = new LinkedHashSet<>();
                for (var meta : BuffManager.CATALOG) ids.add(meta.id());
                for (var def : plugin.getTitleRegistry().all()) ids.add(def.id());
                for (String id : ids) {
                    if (id.toLowerCase(Locale.ROOT).startsWith(prefix)) out.add(id);
                }
            } else if (args.length == 3) {
                String prefix = args[2].toLowerCase(Locale.ROOT);
                for (Player online : Bukkit.getOnlinePlayers()) {
                    if (online.getName().toLowerCase(Locale.ROOT).startsWith(prefix)) out.add(online.getName());
                }
            }
            return out;
        }

        if (sub.equals("reset")) {
            if (args.length == 2 && "data".startsWith(args[1].toLowerCase(Locale.ROOT))) {
                out.add("data");
            } else if (args.length == 3 && args[1].equalsIgnoreCase("data")) {
                addResetTargets(out, args[2]);
            } else if (args.length == 4 && args[1].equalsIgnoreCase("data") && args[2].equalsIgnoreCase("all")) {
                addConfirmCancel(out, args[3]);
            }
            return out;
        }

        if (sub.equals("resetdata")) {
            if (args.length == 2) {
                addResetTargets(out, args[1]);
            } else if (args.length == 3 && args[1].equalsIgnoreCase("all")) {
                addConfirmCancel(out, args[2]);
            }
            return out;
        }

        return List.of();
    }

    private void addResetTargets(List<String> out, String rawPrefix) {
        String prefix = rawPrefix.toLowerCase(Locale.ROOT);
        for (String kw : List.of("all", "confirm", "cancel")) {
            if (kw.startsWith(prefix)) out.add(kw);
        }
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.getName().toLowerCase(Locale.ROOT).startsWith(prefix)) out.add(online.getName());
        }
    }

    private void addConfirmCancel(List<String> out, String rawPrefix) {
        String prefix = rawPrefix.toLowerCase(Locale.ROOT);
        if ("confirm".startsWith(prefix)) out.add("confirm");
        if ("cancel".startsWith(prefix)) out.add("cancel");
    }
}
