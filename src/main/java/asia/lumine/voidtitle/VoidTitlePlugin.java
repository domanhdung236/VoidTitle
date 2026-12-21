package asia.lumine.voidtitle;

import asia.lumine.voidtitle.command.QuestCommand;
import asia.lumine.voidtitle.command.TitleCommand;
import asia.lumine.voidtitle.gui.TitleGuiManager;
import asia.lumine.voidtitle.listener.GameListener;
import asia.lumine.voidtitle.manager.BuffManager;
import asia.lumine.voidtitle.manager.DataManager;
import asia.lumine.voidtitle.manager.TitleRegistry;
import asia.lumine.voidtitle.model.PlayerData;
import asia.lumine.voidtitle.model.TitleDef;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.OfflinePlayer;
import org.bukkit.Particle;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class VoidTitlePlugin extends JavaPlugin {

    public static String PREFIX;
    public static String QUEST_PREFIX;

    private TitleRegistry titleRegistry;
    private DataManager dataManager;
    private BuffManager buffManager;
    private TitleGuiManager guiManager;
    private Runnable papiUnregister;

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
        registerCommand("quest", questCmd, (questCmd instanceof TabCompleter) ? (TabCompleter) questCmd : null);

        ResetTitleCommand resetCmd = new ResetTitleCommand(this);
        registerCommand("vtreset", resetCmd, resetCmd);

        getServer().getPluginManager().registerEvents(new GameListener(this), this);
        hookPlaceholderAPI();

        for (Player p : Bukkit.getOnlinePlayers()) {
            if (dataManager.getData(p.getUniqueId()) != null) {
                buffManager.applyBuffs(p);
            }
        }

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
        if (papiUnregister != null) {
            try {
                papiUnregister.run();
            } catch (Throwable ignored) {
            }
            papiUnregister = null;
        }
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

    private void hookPlaceholderAPI() {
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") == null) {
            getLogger().warning("Khong tim thay PlaceholderAPI! Cai PlaceholderAPI vao plugins/ de hien %voidtitle_tag% tren TAB.");
            return;
        }
        try {
            VoidTitleExpansion expansion = new VoidTitleExpansion(this);
            if (expansion.register()) {
                this.papiUnregister = expansion::unregister;
                getLogger().info("Da ket noi PlaceholderAPI! Dung %voidtitle_tag% hoac %voidtitle_space_tag% tren TAB.");
            } else {
                getLogger().warning("Khong the dang ky PlaceholderAPI expansion 'voidtitle'!");
            }
        } catch (Throwable t) {
            getLogger().warning("Loi khi ket noi PlaceholderAPI: " + t.getMessage());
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

    private static class VoidTitleExpansion extends PlaceholderExpansion {

        private final VoidTitlePlugin plugin;

        private VoidTitleExpansion(VoidTitlePlugin plugin) {
            this.plugin = plugin;
        }

        @Override
        public String getIdentifier() {
            return "voidtitle";
        }

        @Override
        public String getAuthor() {
            List<String> authors = plugin.getDescription().getAuthors();
            return authors.isEmpty() ? "VoidMC" : String.join(", ", authors);
        }

        @Override
        public String getVersion() {
            return plugin.getDescription().getVersion();
        }

        @Override
        public boolean persist() {
            return true;
        }

        @Override
        public String onRequest(OfflinePlayer offlinePlayer, String params) {
            if (offlinePlayer == null || params == null) {
                return "";
            }
            Player p = offlinePlayer.getPlayer();
            if (p == null) {
                return "";
            }

            BuffManager bm = plugin.getBuffManager();
            DataManager dm = plugin.getDataManager();
            if (bm == null || dm == null) {
                return "";
            }

            PlayerData d = dm.getData(p.getUniqueId());
            String activeId = bm.getValidActiveTitle(p);
            String key = params.toLowerCase(Locale.ROOT);

            return switch (key) {
                case "tag" -> activeId.isEmpty() ? "" : bm.getPlayerTag(p, activeId);
                case "space_tag" -> {
                    if (activeId.isEmpty()) yield "";
                    String tag = bm.getPlayerTag(p, activeId);
                    yield tag.isEmpty() ? "" : " " + tag;
                }
                case "tag_space" -> {
                    if (activeId.isEmpty()) yield "";
                    String tag = bm.getPlayerTag(p, activeId);
                    yield tag.isEmpty() ? "" : tag + " ";
                }
                case "tag_raw" -> {
                    if (activeId.isEmpty()) yield "";
                    BuffManager.TitleMeta meta = bm.getMeta(activeId);
                    if (meta != null && meta.tag() != null) yield meta.tag();
                    TitleDef def = plugin.getTitleRegistry().get(activeId);
                    yield (def != null && def.baseTag() != null) ? def.baseTag() : "";
                }
                case "name" -> {
                    if (activeId.isEmpty()) yield "";
                    BuffManager.TitleMeta meta = bm.getMeta(activeId);
                    if (meta != null && meta.displayName() != null) {
                        yield BuffManager.colorHex(meta.displayName());
                    }
                    TitleDef def = plugin.getTitleRegistry().get(activeId);
                    yield (def != null && def.displayName() != null)
                            ? BuffManager.colorHex(def.displayName())
                            : activeId;
                }
                case "id" -> activeId;
                case "dr" -> formatOneDecimal(bm.getDamageReductionPercent(p));
                case "hp" -> activeId.isEmpty() ? "0" : formatOneDecimal(bm.getHpBonus(p, activeId));
                case "owned" -> String.valueOf(bm.getOwnedCount(p));
                case "total" -> String.valueOf(Math.max(BuffManager.CATALOG.size(), plugin.getTitleRegistry().all().size()));
                case "kills" -> d == null ? "0" : String.valueOf(d.getKills());
                case "blocks" -> d == null ? "0" : String.valueOf(d.getBlocks());
                case "meteors" -> d == null ? "0" : String.valueOf(d.getMeteors());
                case "totems" -> d == null ? "0" : String.valueOf(d.getTotems());
                case "shards" -> d == null ? "0" : String.valueOf(d.getShards());
                default -> null;
            };
        }

        private static String formatOneDecimal(double val) {
            String s = String.format(Locale.US, "%.1f", val);
            return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s;
        }
    }

    private static class ResetTitleCommand implements CommandExecutor, TabCompleter {

        private final VoidTitlePlugin plugin;

        private ResetTitleCommand(VoidTitlePlugin plugin) {
            this.plugin = plugin;
        }

        private String prefix() {
            return BuffManager.colorHex(plugin.getConfig().getString(
                    "messages.prefix",
                    "&#5B2C6F✦ &#D980FA&lᴠᴏɪᴅ ᴛɪᴛʟᴇ &8┃ &7"
            ));
        }

        @Override
        public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
            if (!sender.isOp() && !sender.hasPermission("voidtitle.admin")) {
                sender.sendMessage(prefix() + BuffManager.colorHex(plugin.getConfig().getString(
                        "messages.no-permission",
                        "&cBạn không có quyền thực hiện lệnh này!"
                )));
                return true;
            }

            if (args.length == 0) {
                sender.sendMessage(prefix() + BuffManager.colorHex("&eCách dùng:"));
                sender.sendMessage(BuffManager.colorHex("  &7▪ &f/" + label + " <tên_hoặc_UUID> &8- Reset 1 người (online & offline)"));
                sender.sendMessage(BuffManager.colorHex("  &7▪ &f/" + label + " all confirm &8- Reset toàn server (online & offline)"));
                sender.sendMessage(BuffManager.colorHex("  &a✔ Danh hiệu nạp tiền (7 Rank + reset.keep-titles) luôn được giữ nguyên."));
                return true;
            }

            BuffManager bm = plugin.getBuffManager();

            if (args[0].equalsIgnoreCase("all")) {
                if (args.length < 2 || !args[1].equalsIgnoreCase("confirm")) {
                    sender.sendMessage(prefix() + BuffManager.colorHex("&cCảnh báo! Thao tác này sẽ reset dữ liệu nhiệm vụ & danh hiệu cày của TOÀN SERVER."));
                    sender.sendMessage(prefix() + BuffManager.colorHex("&7Danh hiệu nạp tiền (7 Rank + reset.keep-titles) vẫn giữ nguyên."));
                    sender.sendMessage(prefix() + BuffManager.colorHex("&eGõ &f/" + label + " all confirm &eđể xác nhận."));
                    return true;
                }
                BuffManager.MassResetResult res = bm.resetAllPlayers();
                sender.sendMessage(prefix() + BuffManager.colorHex("&aHoàn tất reset toàn server!"));
                sender.sendMessage(BuffManager.colorHex("  &7▪ Online đã reset: &f" + res.onlineReset()));
                sender.sendMessage(BuffManager.colorHex("  &7▪ Offline (cache) đã reset: &f" + res.offlineCacheReset()));
                sender.sendMessage(BuffManager.colorHex("  &7▪ Offline (YAML) đã reset: &f" + res.yamlPlayersReset()
                        + " &8(&7" + res.yamlFilesTouched() + " file&8)"));
                sender.sendMessage(BuffManager.colorHex("  &a✔ Toàn bộ danh hiệu nạp tiền vẫn giữ nguyên."));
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
                sender.sendMessage(prefix() + BuffManager.colorHex(
                        "&cKhông tìm thấy người chơi &f" + targetArg
                                + " &ctrong lịch sử server! (Hoặc truyền thẳng UUID)"
                ));
                return true;
            }

            BuffManager.ResetResult res = bm.resetPlayer(targetUuid, targetName);
            if (res.updated()) {
                sender.sendMessage(prefix() + BuffManager.colorHex("&a" + res.message()));
                sender.sendMessage(BuffManager.colorHex("  &7▪ Trạng thái: " + (res.online() ? "&aONLINE" : "&7OFFLINE")
                        + " &8| &7Memory: " + (res.memoryTouched() ? "&aOK" : "&8-")
                        + " &8| &7YAML: " + (res.fileTouched() ? "&aOK" : "&8-")));
                sender.sendMessage(BuffManager.colorHex("  &7▪ Danh hiệu nạp tiền giữ trong data: &d" + res.keptOwnedCount()
                        + " &8(&7+ quyền LuckPerms giữ nguyên&8)"));
            } else {
                sender.sendMessage(prefix() + BuffManager.colorHex("&e" + res.message()));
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
}
