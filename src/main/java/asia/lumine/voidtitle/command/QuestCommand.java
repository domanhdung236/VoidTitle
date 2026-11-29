package asia.lumine.voidtitle.command;

import asia.lumine.voidtitle.VoidTitlePlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class QuestCommand implements CommandExecutor {
    private final VoidTitlePlugin plugin;

    public QuestCommand(VoidTitlePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player p) {
            plugin.getGuiManager().openGui(p, 2);
        }
        return true;
    }
}
