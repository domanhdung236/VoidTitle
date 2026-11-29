package asia.lumine.voidtitle.manager;

import asia.lumine.voidtitle.VoidTitlePlugin;
import asia.lumine.voidtitle.model.PlayerData;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class DataManager {
    private final VoidTitlePlugin plugin;
    private final File file;
    private final Map<UUID, PlayerData> cache = new HashMap<>();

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

    public void loadAll() {
        if (!file.exists()) return;
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        var sec = cfg.getConfigurationSection("players");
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

                var starSec = cfg.getConfigurationSection(path + "stars");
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
        for (Map.Entry<UUID, PlayerData> entry : cache.entrySet()) {
            String path = "players." + entry.getKey() + ".";
            PlayerData d = entry.getValue();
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
        try {
            cfg.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Loi luu du lieu VoidTitle: " + e.getMessage());
        }
    }
}
