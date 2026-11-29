package asia.lumine.voidtitle.command;

import asia.lumine.voidtitle.VoidTitlePlugin;
import asia.lumine.voidtitle.model.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

import static asia.lumine.voidtitle.VoidTitlePlugin.*;

public class TitleCommand implements CommandExecutor, TabCompleter {
    private final VoidTitlePlugin plugin;

    public TitleCommand(VoidTitlePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage("Lệnh này chỉ dành cho người chơi.");
            return true;
        }

        if (args.length == 0) {
            plugin.getGuiManager().openGui(p, 1);
            return true;
        }

        String sub = args[0].toLowerCase();
        var bm = plugin.getBuffManager();
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());

        switch (sub) {
            case "help", "huongdan", "?" -> {
                p.sendMessage(color("&8&m----------------------------------------------"));
                p.sendMessage(color("&5&lVOID BOXPVP &8- &dHƯỚNG DẪN HỆ THỐNG DANH HIỆU"));
                p.sendMessage(color("&e/title &8- &7Mở giao diện danh hiệu & bảng giá rank (Trang 1/4)."));
                p.sendMessage(color("&e/title farm &8- &7Kiểm tra tiến độ cày & mở trang quest (Trang 2/4)."));
                p.sendMessage(color("&e/title upgrade &8- &7Nâng cấp sao (★ -> ★★★) cho danh hiệu đang đeo."));
                p.sendMessage(color("&e/title craft &8- &7Ghép 50 Mảnh Cổ Ngữ lấy danh hiệu bí mật."));
                p.sendMessage(color("&e/title mastery &8- &7Xem chỉ số cộng dồn từ bộ sưu tập danh hiệu."));
                p.sendMessage(color("&e/title stats &8- &7Xem Kill, Block, Lõi thiên thạch, Totem & Mảnh."));
                p.sendMessage(color("&e/title off &8- &7Gỡ danh hiệu và buff chỉ số đang dùng."));
                p.sendMessage(color("&e/quest &8- &7Mở nhanh trang nhiệm vụ cày danh hiệu."));
                p.sendMessage(color("&8&m----------------------------------------------"));
            }
            case "upgrade", "nangsao", "prestige" -> bm.upgradeActiveTitle(p);
            case "craft", "ghep" -> bm.craftSecretTitle(p);
            case "mastery", "bosuutap" -> p.sendMessage(PREFIX + color("&7Bộ sưu tập đã mở: &a" + bm.getOwnedCount(p) + "/26 &7danh hiệu &8(&a+" + (int) bm.getMasteryHp(p) + " HP &8| &c+" + (int) bm.getMasteryDmg(p) + "% DMG&8)"));
            case "farm", "claim", "check" -> {
                bm.checkQuests(p);
                p.sendMessage(PREFIX + color("&7Totem: &e" + d.getTotems() + " &8| &7Khối: &b" + d.getBlocks() + " &8| &7Lõi: &6" + d.getMeteors() + " &8| &7Kill: &c" + d.getKills()));
                plugin.getGuiManager().openGui(p, 2);
            }
            case "off", "remove", "go" -> bm.unequip(p);
            case "stats" -> p.sendMessage(PREFIX + color("&7Kill: &c" + d.getKills() + " &8| &7Block: &b" + d.getBlocks() + " &8| &7Thiên thạch: &6" + d.getMeteors() + " &8| &7Totem: &e" + d.getTotems() + " &8| &7Mảnh: &e" + d.getShards()));
            case "give" -> {
                if (!p.hasPermission("title.admin")) {
                    p.sendMessage(PREFIX + color("&cBạn không có quyền dùng lệnh này."));
                    return true;
                }
                if (args.length < 3) {
                    p.sendMessage(PREFIX + color("&cDùng: &e/title give <id> <player>"));
                    return true;
                }
                var def = plugin.getTitleRegistry().get(args[1]);
                Player target = Bukkit.getPlayer(args[2]);
                if (def == null || target == null) {
                    p.sendMessage(PREFIX + color("&cID danh hiệu hoặc người chơi không hợp lệ."));
                    return true;
                }
                bm.unlock(target, def.id());
                bm.equip(target, def.id());
                p.sendMessage(PREFIX + color("&aĐã cấp và gắn danh hiệu &f" + def.id() + " &acho &f" + target.getName() + "&a."));
            }
            default -> plugin.getGuiManager().openGui(p, 1);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> subs = new ArrayList<>(List.of("help", "farm", "upgrade", "craft", "mastery", "stats", "off"));
            if (sender.hasPermission("title.admin")) {
                subs.add("give");
            }
            return subs;
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("give") && sender.hasPermission("title.admin")) {
            return plugin.getTitleRegistry().all().stream().map(t -> t.id()).toList();
        }
        return List.of();
    }
}
