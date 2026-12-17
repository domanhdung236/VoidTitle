package asia.lumine.voidtitle.manager;

import asia.lumine.voidtitle.VoidTitlePlugin;
import asia.lumine.voidtitle.model.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class DataManager {
    private final VoidTitlePlugin plugin;
    private final File file;
    private final Map<UUID, PlayerData> cache = new ConcurrentHashMap<>();
    private final Set<UUID> pendingSuffixClear = ConcurrentHashMap.newKeySet();

    public DataManager(VoidTitlePlugin plugin) {
        this.plugin = plugin;
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }
        this.file = new File(plugin.getDataFolder(), "players.yml");
        loadAll();
    }

    public PlayerData getData(UUID uuid) {
        return cache.computeIfAbsent(uuid, PlayerData::new);
    }

    public synchronized void loadAll() {
        cache.clear();
        pendingSuffixClear.clear();
        if (!file.exists()) return;

        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);

        for (String raw : cfg.getStringList("pending-suffix-clear")) {
            try {
                pendingSuffixClear.add(UUID.fromString(raw));
            } catch (IllegalArgumentException ignored) {}
        }

        ConfigurationSection sec = cfg.getConfigurationSection("players");
        if (sec == null) return;

        for (String key : sec.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                PlayerData data = new PlayerData(uuid);
                String path = "players." + key + ".";
                data.setActiveTitle(cfg.getString(path + "active", ""));
                data.getOwnedTitles().addAll(cfg.getStringList(path + "owned"));
                data.setKills(cfg.getInt(path + "kills", 0));
                data.setBlocks(cfg.getInt(path + "blocks", 0));
                data.setMeteors(cfg.getInt(path + "meteors", 0));
                data.setTotems(cfg.getInt(path + "totems", 0));
                data.setShards(cfg.getInt(path + "shards", 0));

                ConfigurationSection starSec = cfg.getConfigurationSection(path + "stars");
                if (starSec != null) {
                    for (String tId : starSec.getKeys(false)) {
                        data.setStar(tId, starSec.getInt(tId, 0));
                    }
                }
                cache.put(uuid, data);
            } catch (IllegalArgumentException ignored) {}
        }
    }

    public synchronized void saveAll() {
        YamlConfiguration cfg = new YamlConfiguration();
        cfg.createSection("players");

        for (Map.Entry<UUID, PlayerData> entry : cache.entrySet()) {
            PlayerData d = entry.getValue();
            if (!hasAnyData(d)) continue;

            String path = "players." + entry.getKey() + ".";
            cfg.set(path + "active", d.getActiveTitle());
            cfg.set(path + "owned", new ArrayList<>(d.getOwnedTitles()));
            cfg.set(path + "kills", d.getKills());
            cfg.set(path + "blocks", d.getBlocks());
            cfg.set(path + "meteors", d.getMeteors());
            cfg.set(path + "totems", d.getTotems());
            cfg.set(path + "shards", d.getShards());
            for (Map.Entry<String, Integer> st : d.getStars().entrySet()) {
                cfg.set(path + "stars." + st.getKey(), st.getValue());
            }
        }

        if (!pendingSuffixClear.isEmpty()) {
            List<String> pendingList = new ArrayList<>(pendingSuffixClear.size());
            for (UUID uuid : pendingSuffixClear) {
                pendingList.add(uuid.toString());
            }
            cfg.set("pending-suffix-clear", pendingList);
        }

        try {
            cfg.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Loi luu du lieu VoidTitle: " + e.getMessage());
        }
    }

    /**
     * Reset toan bo du lieu nguoi choi (ca online lan offline).
     * @return tong so nguoi choi da bi xoa du lieu
     */
    public synchronized int resetAllData() {
        backupPlayersFile();
        Set<UUID> affected = new HashSet<>();

        for (Map.Entry<UUID, PlayerData> entry : cache.entrySet()) {
            UUID uuid = entry.getKey();
            PlayerData d = entry.getValue();
            affected.add(uuid);
            if (d != null && d.getActiveTitle() != null && !d.getActiveTitle().isEmpty()) {
                if (!isPlayerOnline(uuid)) {
                    pendingSuffixClear.add(uuid);
                } else {
                    pendingSuffixClear.remove(uuid);
                }
            }
            // Xoa truc tiep ben trong object cu de tranh ghi de nguoc khi player thoat game
            clearPlayerDataInPlace(d);
        }

        if (file.exists()) {
            YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
            ConfigurationSection sec = cfg.getConfigurationSection("players");
            if (sec != null) {
                for (String key : sec.getKeys(false)) {
                    try {
                        UUID uuid = UUID.fromString(key);
                        affected.add(uuid);
                        String active = cfg.getString("players." + key + ".active", "");
                        if (active != null && !active.isEmpty() && !isPlayerOnline(uuid)) {
                            pendingSuffixClear.add(uuid);
                        }
                    } catch (IllegalArgumentException ignored) {}
                }
            }
        }

        cache.clear();
        saveAll();
        return affected.size();
    }

    /**
     * Reset du lieu cua 1 nguoi choi (ca online lan offline).
     * @return true neu nguoi choi tung co du lieu
     */
    public synchronized boolean resetPlayerData(UUID uuid) {
        if (uuid == null) return false;
        boolean existed = false;

        PlayerData cached = cache.remove(uuid);
        if (cached != null) {
            existed = true;
            String active = cached.getActiveTitle();
            if (active != null && !active.isEmpty() && !isPlayerOnline(uuid)) {
                pendingSuffixClear.add(uuid);
            } else {
                pendingSuffixClear.remove(uuid);
            }
            clearPlayerDataInPlace(cached);
        }

        if (file.exists()) {
            YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
            String path = "players." + uuid;
            if (cfg.contains(path)) {
                existed = true;
                String fileActive = cfg.getString(path + ".active", "");
                if (fileActive != null && !fileActive.isEmpty() && !isPlayerOnline(uuid)) {
                    pendingSuffixClear.add(uuid);
                }
            }
        }

        if (existed) {
            saveAll();
        }
        return existed;
    }

    /**
     * Goi trong BuffManager.syncAfterJoin() de go suffix LuckPerms cu cho nguoi offline khi ho vao lai.
     */
    public synchronized boolean consumePendingSuffixClear(UUID uuid) {
        if (uuid == null || !pendingSuffixClear.remove(uuid)) return false;
        saveAll();
        return true;
    }

    private void backupPlayersFile() {
        if (!file.exists()) return;
        File backup = new File(plugin.getDataFolder(), "players.yml.bak");
        try {
            Files.copy(file.toPath(), backup.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            plugin.getLogger().warning("Khong the tao file backup players.yml.bak: " + e.getMessage());
        }
    }

    private boolean isPlayerOnline(UUID uuid) {
        Player p = Bukkit.getPlayer(uuid);
        return p != null && p.isOnline();
    }

    private void clearPlayerDataInPlace(PlayerData d) {
        if (d == null) return;
        d.setActiveTitle("");
        if (d.getOwnedTitles() != null) d.getOwnedTitles().clear();
        d.setKills(0);
        d.setBlocks(0);
        d.setMeteors(0);
        d.setTotems(0);
        d.setShards(0);
        if (d.getStars() != null) d.getStars().clear();
    }

    private boolean hasAnyData(PlayerData d) {
        if (d == null) return false;
        if (d.getActiveTitle() != null && !d.getActiveTitle().isEmpty()) return true;
        if (d.getOwnedTitles() != null && !d.getOwnedTitles().isEmpty()) return true;
        if (d.getStars() != null && !d.getStars().isEmpty()) return true;
        return d.getKills() > 0 || d.getBlocks() > 0 || d.getMeteors() > 0
                || d.getTotems() > 0 || d.getShards() > 0;
    }
}
