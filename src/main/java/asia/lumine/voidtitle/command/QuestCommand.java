package asia.lumine.voidtitle.command;

import asia.lumine.voidtitle.VoidTitlePlugin;
import asia.lumine.voidtitle.gui.TitleGuiManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import static asia.lumine.voidtitle.manager.BuffManager.colorHex;

public class QuestCommand implements CommandExecutor, TabCompleter {

    private static final List<String> PAGE_HINTS = List.of(
            "1", "2", "3", "4", "5", "6",
            "block", "totem", "pvp", "meteor", "special", "vip"
    );

    private final VoidTitlePlugin plugin;

    public QuestCommand(VoidTitlePlugin plugin) {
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
        if (!(sender instanceof Player p)) {
            sender.sendMessage(colorHex("&cLệnh này chỉ dành cho người chơi!"));
            return true;
        }

        if (!p.hasPermission("voidtitle.use")) {
            p.sendMessage(prefix() + colorHex(plugin.getConfig().getString(
                    "messages.no-permission",
                    "&cBạn không có quyền thực hiện lệnh này!"
            )));
            return true;
        }

        if (plugin.getGuiManager() == null) {
            p.sendMessage(prefix() + colorHex("&cGUI danh hiệu chưa sẵn sàng, vui lòng thử lại sau!"));
            return true;
        }

        int page = 2;
        if (args.length >= 1) {
            Integer parsed = parsePage(args[0]);
            if (parsed == null) {
                p.sendMessage(prefix() + colorHex(
                        "&eCách dùng: &f/" + label + " [1-" + TitleGuiManager.TOTAL_PAGES
                                + " | block | totem | pvp | meteor | special | vip]"
                ));
                return true;
            }
            page = parsed;
        }

        plugin.getGuiManager().openGui(p, page);
        return true;
    }

    private Integer parsePage(String input) {
        String key = input.trim().toLowerCase(Locale.ROOT);
        switch (key) {
            case "block", "blocks", "totem", "totems", "mine":
                return 2;
            case "pvp", "kill", "kills":
                return 3;
            case "meteor", "meteors", "loi", "thienthach":
                return 4;
            case "special", "dacbiet", "congu", "rune":
                return 5;
            case "vip", "ultimate", "toithuong", "max":
                return 6;
            default:
                try {
                    int num = Integer.parseInt(key);
                    return Math.max(1, Math.min(TitleGuiManager.TOTAL_PAGES, num));
                } catch (NumberFormatException ignored) {
                    return null;
                }
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1 || !sender.hasPermission("voidtitle.use")) {
            return Collections.emptyList();
        }
        String input = args[0].toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        for (String hint : PAGE_HINTS) {
            if (hint.startsWith(input)) {
                out.add(hint);
            }
        }
        return out;
    }
}
