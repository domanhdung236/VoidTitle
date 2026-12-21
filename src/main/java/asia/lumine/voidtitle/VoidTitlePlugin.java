package asia.lumine.voidtitle.command;

import asia.lumine.voidtitle.VoidTitlePlugin;
import asia.lumine.voidtitle.manager.BuffManager;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static asia.lumine.voidtitle.manager.BuffManager.colorHex;

public class ResetTitleCommand implements CommandExecutor, TabCompleter {

    private final VoidTitlePlugin plugin;

    public ResetTitleCommand(VoidTitlePlugin plugin) {
        this.plugin = plugin;
    }

    private String prefix() {
        return colorHex(plugin.getConfig().getString(
                "messages.prefix",
                "&#5B2C6F✦ &#D980FA&lᴠᴏɪᴅ ᴛɪᴛʟᴇ &8┃ &7"
        ));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.isOp() && !sender.hasPermission("voidtitle.admin")) {
            sender.sendMessage(prefix() + colorHex(plugin.getConfig().getString(
                    "messages.no-permission",
                    "&cBạn không có quyền thực hiện lệnh này!"
            )));
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(prefix() + colorHex("&eCách dùng:"));
            sender.sendMessage(colorHex("  &7▪ &f/" + label + " <tên_hoặc_UUID> &8- Reset 1 người (online & offline)"));
            sender.sendMessage(colorHex("  &7▪ &f/" + label + " all confirm &8- Reset toàn server (online & offline)"));
            sender.sendMessage(colorHex("  &a✔ Danh hiệu nạp tiền (7 Rank + reset.keep-titles) luôn được giữ nguyên."));
            return true;
        }

        BuffManager bm = plugin.getBuffManager();

        if (args[0].equalsIgnoreCase("all")) {
            if (args.length < 2 || !args[1].equalsIgnoreCase("confirm")) {
                sender.sendMessage(prefix() + colorHex("&cCảnh báo! Thao tác này sẽ reset dữ liệu nhiệm vụ & danh hiệu cày của TOÀN SERVER."));
                sender.sendMessage(prefix() + colorHex("&7Danh hiệu nạp tiền (7 Rank + reset.keep-titles) vẫn giữ nguyên."));
                sender.sendMessage(prefix() + colorHex("&eGõ &f/" + label + " all confirm &eđể xác nhận."));
                return true;
            }
            BuffManager.MassResetResult res = bm.resetAllPlayers();
            sender.sendMessage(prefix() + colorHex("&aHoàn tất reset toàn server!"));
            sender.sendMessage(colorHex("  &7▪ Online đã reset: &f" + res.onlineReset()));
            sender.sendMessage(colorHex("  &7▪ Offline (cache) đã reset: &f" + res.offlineCacheReset()));
            sender.sendMessage(colorHex("  &7▪ Offline (YAML) đã reset: &f" + res.yamlPlayersReset()
                    + " &8(&7" + res.yamlFilesTouched() + " file&8)"));
            sender.sendMessage(colorHex("  &a✔ Toàn bộ danh hiệu nạp tiền vẫn giữ nguyên."));
            return true;
        }

        String targetArg = args[0].trim();
        UUID targetUuid = null;
        String targetName = targetArg;

        Player online = Bukkit.getPlayerExact(targetArg);
        if (online != null) {
            targetUuid = online.getUniqueId();
            targetName = online.getName();
        } else {
            UUID parsed = tryParseUuid(targetArg);
            if (parsed != null) {
                targetUuid = parsed;
                OfflinePlayer op = Bukkit.getOfflinePlayer(parsed);
                if (op.getName() != null && !op.getName().isEmpty()) {
                    targetName = op.getName();
                }
            } else {
                for (OfflinePlayer op : Bukkit.getOfflinePlayers()) {
                    if (op.getName() != null && op.getName().equalsIgnoreCase(targetArg)) {
                        targetUuid = op.getUniqueId();
                        targetName = op.getName();
                        break;
                    }
                }
            }
        }

        if (targetUuid == null) {
            sender.sendMessage(prefix() + colorHex(
                    "&cKhông tìm thấy người chơi &f" + targetArg
                            + " &ctrong lịch sử server! (Hoặc truyền thẳng UUID)"
            ));
            return true;
        }

        BuffManager.ResetResult res = bm.resetPlayer(targetUuid, targetName);
        if (res.updated()) {
            sender.sendMessage(prefix() + colorHex("&a" + res.message()));
            sender.sendMessage(colorHex("  &7▪ Trạng thái: " + (res.online() ? "&aONLINE" : "&7OFFLINE")
                    + " &8| &7Memory: " + (res.memoryTouched() ? "&aOK" : "&8-")
                    + " &8| &7YAML: " + (res.fileTouched() ? "&aOK" : "&8-")));
            sender.sendMessage(colorHex("  &7▪ Danh hiệu nạp tiền giữ trong data: &d" + res.keptOwnedCount()
                    + " &8(&7+ quyền LuckPerms giữ nguyên&8)"));
        } else {
            sender.sendMessage(prefix() + colorHex("&e" + res.message()));
        }
        return true;
    }

    private UUID tryParseUuid(String raw) {
        if (raw.length() != 36) return null;
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.isOp() && !sender.hasPermission("voidtitle.admin")) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            String input = args[0].toLowerCase(Locale.ROOT);
            List<String> out = new ArrayList<>();
            if ("all".startsWith(input)) out.add("all");
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getName().toLowerCase(Locale.ROOT).startsWith(input)) {
                    out.add(p.getName());
                }
            }
            return out;
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("all")) {
            String input = args[1].toLowerCase(Locale.ROOT);
            if ("confirm".startsWith(input)) {
                return List.of("confirm");
            }
        }
        return Collections.emptyList();
    }
}
