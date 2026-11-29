package asia.lumine.voidtitle.model;

import java.util.*;

public class PlayerData {
    private final UUID uuid;
    private String activeTitle = "";
    private final Set<String> ownedTitles = new HashSet<>();
    private final Map<String, Integer> stars = new HashMap<>();

    private int kills = 0;
    private int blocks = 0;
    private int meteors = 0;
    private int totems = 0;
    private int shards = 0;

    private double appliedHp = 0;
    private double appliedDmg = 0;
    private long lastMeteorTimestamp = 0;

    public PlayerData(UUID uuid) {
        this.uuid = uuid;
    }

    public UUID getUuid() { return uuid; }
    public String getActiveTitle() { return activeTitle; }
    public void setActiveTitle(String activeTitle) { this.activeTitle = activeTitle == null ? "" : activeTitle; }
    public Set<String> getOwnedTitles() { return ownedTitles; }
    public Map<String, Integer> getStars() { return stars; }
    public int getStar(String id) { return stars.getOrDefault(id, 0); }
    public void setStar(String id, int star) { stars.put(id, star); }

    public int getKills() { return kills; }
    public void setKills(int kills) { this.kills = Math.max(0, kills); }
    public int getBlocks() { return blocks; }
    public void setBlocks(int blocks) { this.blocks = Math.max(0, blocks); }
    public int getMeteors() { return meteors; }
    public void setMeteors(int meteors) { this.meteors = Math.max(0, meteors); }
    public int getTotems() { return totems; }
    public void setTotems(int totems) { this.totems = Math.max(0, totems); }
    public int getShards() { return shards; }
    public void setShards(int shards) { this.shards = Math.max(0, shards); }

    public double getAppliedHp() { return appliedHp; }
    public void setAppliedHp(double appliedHp) { this.appliedHp = appliedHp; }
    public double getAppliedDmg() { return appliedDmg; }
    public void setAppliedDmg(double appliedDmg) { this.appliedDmg = appliedDmg; }
    public long getLastMeteorTimestamp() { return lastMeteorTimestamp; }
    public void setLastMeteorTimestamp(long lastMeteorTimestamp) { this.lastMeteorTimestamp = lastMeteorTimestamp; }
}
