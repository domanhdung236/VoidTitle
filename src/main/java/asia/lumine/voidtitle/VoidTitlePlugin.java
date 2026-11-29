package asia.lumine.voidtitle;

import asia.lumine.voidtitle.command.QuestCommand;
import asia.lumine.voidtitle.command.TitleCommand;
import asia.lumine.voidtitle.gui.TitleGuiManager;
import asia.lumine.voidtitle.listener.GameListener;
import asia.lumine.voidtitle.manager.BuffManager;
import asia.lumine.voidtitle.manager.DataManager;
import asia.lumine.voidtitle.manager.TitleRegistry;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Particle;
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
        PREFIX = color(getConfig().getString("prefix", "&8[&5VoidTitle&8] &r"));
        QUEST_PREFIX = color(getConfig().getString("quest-prefix", "&8[&dVoidQuest&8] &r"));

        this.titleRegistry = new TitleRegistry();
        this.dataManager = new DataManager(this);
        this.buffManager = new BuffManager(this);
        this.guiManager = new TitleGuiManager(this);

        TitleCommand titleCmd = new TitleCommand(this);
        getCommand("title").setExecutor(titleCmd);
        getCommand("title").setTabCompleter(titleCmd);
        getCommand("quest").setExecutor(new QuestCommand(this));

        getServer().getPluginManager().registerEvents(new GameListener(this), this);

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) {
                var data = dataManager.getData(p.getUniqueId());
                String active = data.getActiveTitle();
                if ("eclipse_monarch".equals(active)) {
                    p.getWorld().spawnParticle(Particle.PORTAL, p.getLocation(), 6, 0.35, 0.2, 0.35, 0.05);
                } else if (buffManager.getOwnedCount(p) >= 15) {
                    p.getWorld().spawnParticle(Particle.WITCH, p.getLocation(), 4, 0.3, 0.15, 0.3, 0.02);
                }
            }
        }, 40L, 40L);

        Bukkit.getScheduler().runTaskTimerAsynchronously(this, () -> dataManager.saveAll(), 6000L, 6000L);

        getLogger().info("VoidTitle 1.0.0 da khoi dong thanh cong!");
    }

    @Override
    public void onDisable() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            buffManager.clearBuffs(p);
        }
        dataManager.saveAll();
    }

    public static String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    public TitleRegistry getTitleRegistry() { return titleRegistry; }
    public DataManager getDataManager() { return dataManager; }
    public BuffManager getBuffManager() { return buffManager; }
    public TitleGuiManager getGuiManager() { return guiManager; }
}
