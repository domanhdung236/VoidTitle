package asia.lumine.voidtitle.command;

import asia.lumine.voidtitle.VoidTitlePlugin;
import asia.lumine.voidtitle.model.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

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
            sender.sendMessage("Lenh nay chi danh cho nguoi choi.");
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
                p.sendMessage(color("&5&lVOID BOXPVP &8- &dHUONG DAN HE THONG DANH HIEU"));
                p.sendMessage(color("&e/title &8- &7Mo giao dien danh hieu & bang gia rank (Trang 1/4)."));
                p.sendMessage(color("&e/title farm &8- &7Kiem tra tien do cay & mo trang quest (Trang 2/4)."));
                p.sendMessage(color("&e/title upgrade &8- &7Nang cap sao (★ -> ★★★) cho danh hieu dang deo."));
                p.sendMessage(color("&e/title craft &8- &7Ghep 50 Manh Co Ngu lay danh hieu bi mat."));
                p.sendMessage(color("&e/title mastery &8- &7Xem chi so cong don tu bo suu tap danh hieu."));
                p.sendMessage(color("&e/title stats &8- &7Xem Kill, Block, Loi thien thach, Totem & Manh."));
                p.sendMessage(color("&e/title off &8- &7Go danh hieu va buff chi so dang dung."));
                p.sendMessage(color("&e/quest &8- &7Mo nhanh trang nhiem vu cay danh hieu."));
                p.sendMessage(color("&8&m----------------------------------------------"));
            }
            case "upgrade", "nangsao", "prestige" -> bm.upgradeActiveTitle(p);
            case "craft", "ghep" -> bm.craftSecretTitle(p);
            case "mastery", "bosuutap" -> p.sendMessage(PREFIX + color("&7Bo suu tap da mo: &a" + bm.getOwnedCount(p) + "/26 &7danh hieu &8(&a+" + (int) bm.getMasteryHp(p) + " HP &8| &c+" + (int) bm.getMasteryDmg(p) + "% DMG&8)"));
            case "farm", "claim", "check" -> {
                bm.checkQuests(p);
                p.sendMessage(PREFIX + color("&7Totem: &e" + d.getTotems() + " &8| &7Khoi: &b" + d.getBlocks() + " &8| &7Loi: &6" + d.getMeteors() + " &8| &7Kill: &c" + d.getKills()));
                plugin.getGuiManager().openGui(p, 2);
            }
            case "off", "remove", "go" -> bm.unequip(p);
            case "stats" -> p.sendMessage(PREFIX + color("&7Kill: &c" + d.getKills() + " &8| &7Block: &b" + d.getBlocks() + " &8| &7Thien thach: &6" + d.getMeteors() + " &8| &7Totem: &e" + d.getTotems() + " &8| &7Manh: &e" + d.getShards()));
            case "give" -> {
                if (!p.hasPermission("title.admin")) {
                    p.sendMessage(PREFIX + color("&cBan khong co quyen dung lenh nay."));
                    return true;
                }
                if (args.length < 3) {
                    p.sendMessage(PREFIX + color("&cDung: &e/title give <id> <player>"));
                    return true;
                }
                var def = plugin.getTitleRegistry().get(args[1]);
                Player target = Bukkit.getPlayer(args[2]);
                if (def == null || target == null) {
                    p.sendMessage(PREFIX + color("&cID danh hieu hoac nguoi choi khong hop le."));
                    return true;
                }
                bm.unlock(target, def.id());
                bm.equip(target, def.id());
                p.sendMessage(PREFIX + color("&aDa cap va gan danh hieu &f" + def.id() + " &acho &f" + target.getName() + "&a."));
            }
            default -> plugin.getGuiManager().openGui(p, 1);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("help", "farm", "upgrade", "craft", "mastery", "stats", "off", "give");
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            return plugin.getTitleRegistry().all().stream().map(t -> t.id()).toList();
        }
        return List.of();
    }
}
