package asia.lumine.voidtitle;

import asia.lumine.voidtitle.command.QuestCommand;
import asia.lumine.voidtitle.command.ResetTitleCommand;
import asia.lumine.voidtitle.command.TitleCommand;
import asia.lumine.voidtitle.gui.TitleGuiManager;
import asia.lumine.voidtitle.listener.GameListener;
import asia.lumine.voidtitle.manager.BuffManager;
import asia.lumine.voidtitle.manager.DataManager;
import asia.lumine.voidtitle.manager.TitleRegistry;
import asia.lumine.voidtitle.model.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Particle;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class VoidTitlePlugin extends JavaPlugin {

    public static String PREFIX;
    public static String QUEST_PREFIX;

    private TitleRegistry titleRegistry;
    private DataManager dataManager;
    private BuffManager buffManager;
    private TitleGuiManager guiManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadPrefixes();

        this.titleRegistry = new TitleRegistry();
        this.dataManager = new DataManager(this);
        this.buffManager = new BuffManager(this);
        this.guiManager = new TitleGuiManager(this);

        TitleCommand titleCmd = new TitleCommand(this);
        registerCommand("title", titleCmd, titleCmd);

        QuestCommand questCmd = new QuestCommand(this);
        registerCommand("quest", questCmd, (questCmd instanceof TabCompleter tab) ? tab : null);

        ResetTitleCommand resetCmd = new ResetTitleCommand(this);
        registerCommand("vtreset", resetCmd, resetCmd);

        getServer().getPluginManager().registerEvents(new GameListener(this), this);

        // Khôi phục buff nếu plugin được nạp lại khi đang có người chơi online
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (dataManager.getData(p.getUniqueId()) != null) {
                buffManager.applyBuffs(p);
            }
        }

        // Hiệu ứng hạt định kỳ (bỏ qua spectator và người đang chết)
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (!p.isOnline() || p.isDead() || p.getGameMode() == GameMode.SPECTATOR) {
                    continue;
                }
                PlayerData data = dataManager.getData(p.getUniqueId());
                if (data == null) {
                    continue;
                }
                String active = buffManager.getValidActiveTitle(p);
                if ("eclipse_monarch".equals(active)
                        || "void_sovereign".equals(active)
                        || "omnipotent_void".equals(active)) {
                    p.getWorld().spawnParticle(Particle.PORTAL, p.getLocation(), 6, 0.35, 0.2, 0.35, 0.05);
                } else if (buffManager.getOwnedCount(p) >= 15) {
                    p.getWorld().spawnParticle(Particle.WITCH, p.getLocation(), 4, 0.3, 0.15, 0.3, 0.02);
                }
            }
        }, 40L, 40L);

        // Tự động lưu dữ liệu định kỳ mỗi 5 phút (6000 tick)
        Bukkit.getScheduler().runTaskTimerAsynchronously(this, () -> {
            try {
                dataManager.saveAll();
            } catch (Exception e) {
                getLogger().warning("Loi khi tu dong luu du lieu VoidTitle: " + e.getMessage());
            }
        }, 6000L, 6000L);

        getLogger().info("VoidTitle " + getDescription().getVersion() + " da khoi dong thanh cong!");
    }

    @Override
    public void onDisable() {
        Bukkit.getScheduler().cancelTasks(this);
        if (buffManager != null) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                buffManager.clearBuffs(p);
            }
        }
        if (dataManager != null) {
            try {
                dataManager.saveAll();
            } catch (Exception e) {
                getLogger().warning("Loi khi luu du lieu luc tat server: " + e.getMessage());
            }
        }
    }

    private void loadPrefixes() {
        String rawPrefix = getConfig().getString(
                "prefix",
                getConfig().getString("messages.prefix", "&8[&5VoidTitle&8] &r")
        );
        String rawQuestPrefix = getConfig().getString(
                "quest-prefix",
                getConfig().getString("messages.quest-prefix", "&8[&dVoidQuest&8] &r")
        );
        PREFIX = color(rawPrefix);
        QUEST_PREFIX = color(rawQuestPrefix);
    }

    private void registerCommand(String name, CommandExecutor executor, TabCompleter completer) {
        PluginCommand cmd = getCommand(name);
        if (cmd == null) {
            getLogger().warning("Chua khai bao lenh '/" + name + "' trong plugin.yml!");
            return;
        }
        cmd.setExecutor(executor);
        if (completer != null) {
            cmd.setTabCompleter(completer);
        }
    }

    public static String color(String text) {
        return BuffManager.colorHex(text);
    }

    public TitleRegistry getTitleRegistry() {
        return titleRegistry;
    }

    public DataManager getDataManager() {
        return dataManager;
    }

    public BuffManager getBuffManager() {
        return buffManager;
    }

    public TitleGuiManager getGuiManager() {
        return guiManager;
    }
}
