package asia.lumine.voidtitle.manager;

import asia.lumine.voidtitle.VoidTitlePlugin;
import asia.lumine.voidtitle.model.PlayerData;
import asia.lumine.voidtitle.model.TitleDef;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;
import java.util.Set;

import static asia.lumine.voidtitle.VoidTitlePlugin.*;

public class BuffManager {
    private final VoidTitlePlugin plugin;

    private static final Set<String> END_PAGE_TOP_TITLES = Set.of(
            "nocturne_emperor", "eclipse_monarch"
    );

    private static final Set<String> END_PAGE_HIGH_TITLES = Set.of(
            "void", "cosmic", "celestial", "runeforged", "abyssal", "sovereign"
    );

    private static final Set<String> LATE_MID_TITLES = Set.of(
            "titan", "meteorlord", "unyielding", "worldbreaker", "wardenbane", "duelist", "starcaller"
    );

    public BuffManager(VoidTitlePlugin plugin) {
        this.plugin = plugin;
    }

    public String getPlayerTag(Player p, String id) {
        TitleDef def = plugin.getTitleRegistry().get(id);
        if (def == null) return "";
        int star = plugin.getDataManager().getData(p.getUniqueId()).getStar(id);
        String suffix = switch (star) {
            case 1 -> " &e★";
            case 2 -> " &6★★";
            case 3 -> " &c★★★";
            default -> "";
        };
        return color("&8[" + def.baseTag() + suffix + "&8]");
    }

    public boolean hasTitle(Player p, String id) {
        if (p.hasPermission("title." + id) || p.hasPermission("title.*")) return true;
        return plugin.getDataManager().getData(p.getUniqueId()).getOwnedTitles().contains(id);
    }

    public int getOwnedCount(Player p) {
        int count = 0;
        for (TitleDef def : plugin.getTitleRegistry().all()) {
            if (hasTitle(p, def.id())) count++;
        }
        return count;
    }

    public double getMasteryHp(Player p) {
        int c = getOwnedCount(p);
        if (c >= 20) return 40;
        if (c >= 15) return 25;
        if (c >= 10) return 15;
        if (c >= 5) return 8;
        return 0;
    }

    public double getMasteryDmg(Player p) {
        int c = getOwnedCount(p);
        if (c >= 20) return 8;
        if (c >= 15) return 5;
        if (c >= 10) return 3;
        if (c >= 5) return 1.5;
        return 0;
    }

    private double getEndPageHpMultiplier(String id) {
        if (END_PAGE_TOP_TITLES.contains(id)) return 0.25;
        if (END_PAGE_HIGH_TITLES.contains(id)) return 0.35;
        if (LATE_MID_TITLES.contains(id)) return 0.4;
        return 0.5;
    }

    public boolean hasSetXV(Player p) {
        if (p.hasPermission("void.set.xv") || p.hasPermission("set.15") || p.hasPermission("set.xv")) return true;
        int armorCount = 0;
        for (ItemStack armor : p.getInventory().getArmorContents()) {
            if (armor == null || !armor.hasItemMeta()) continue;
            String name = ChatColor.stripColor(armor.getItemMeta().getDisplayName());
            if (name.contains("XV") || name.contains("15")) {
                armorCount++;
            } else if (armor.getItemMeta().hasLore()) {
                for (String line : armor.getItemMeta().getLore()) {
                    String clean = ChatColor.stripColor(line);
                    if (clean.contains("XV") || clean.contains("Set 15")) {
                        armorCount++;
                        break;
                    }
                }
            }
        }
        if (armorCount >= 4) return true;

        for (ItemStack item : p.getInventory().getContents()) {
            if (item == null || !item.hasItemMeta()) continue;
            String name = ChatColor.stripColor(item.getItemMeta().getDisplayName());
            if (name.contains("Set XV") || name.contains("Set 15") || name.contains("[XV]")) return true;
        }
        return false;
    }

    public void clearBuffs(Player p) {
        PlayerData data = plugin.getDataManager().getData(p.getUniqueId());
        double prevHp = data.getAppliedHp();
        if (prevHp > 0) {
            AttributeInstance attr = p.getAttribute(Attribute.MAX_HEALTH);
            if (attr != null) {
                attr.setBaseValue(Math.max(20.0, attr.getBaseValue() - prevHp));
            }
            data.setAppliedHp(0);
        }
        data.setAppliedDmg(0);
    }

    public void applyBuffs(Player p, String id) {
        clearBuffs(p);
        TitleDef def = plugin.getTitleRegistry().get(id);
        if (def == null) return;

        PlayerData data = plugin.getDataManager().getData(p.getUniqueId());
        int star = data.getStar(id);
        double endMult = getEndPageHpMultiplier(id);

        double baseHalfHp = def.hpBonus() * 0.5;
        double starHp = star * 4.0;
        double masteryHp = getMasteryHp(p) * 0.5;
        double totalHp = (baseHalfHp + starHp + masteryHp) * (endMult / 0.5);

        double totalDmg = (def.dmgBonus() * 0.75) + (star * 2.0) + (getMasteryDmg(p) * 0.75);

        if (totalHp > 0) {
            AttributeInstance attr = p.getAttribute(Attribute.MAX_HEALTH);
            if (attr != null) {
                attr.setBaseValue(attr.getBaseValue() + totalHp);
                data.setAppliedHp(totalHp);
                p.setHealth(Math.min(attr.getValue(), p.getHealth() + (totalHp * 0.25)));
            }
        }
        data.setAppliedDmg(totalDmg);

        if (List.of("digger", "excavator", "worldbreaker", "starcaller", "meteorlord").contains(id)) {
            p.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 300, 0, false, false));
        }
        if (List.of("celestial", "cosmic", "void", "nocturne_emperor", "eclipse_monarch").contains(id)) {
            p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 240, 0, false, false));
        }
    }

    public void unlock(Player p, String id) {
        PlayerData data = plugin.getDataManager().getData(p.getUniqueId());
        data.getOwnedTitles().add(id);
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + p.getName() + " permission set title." + id + " true");
    }

    public void equip(Player p, String id) {
        TitleDef def = plugin.getTitleRegistry().get(id);
        if (def == null) return;
        PlayerData data = plugin.getDataManager().getData(p.getUniqueId());
        data.setActiveTitle(id);
        applyBuffs(p, id);

        String tag = getPlayerTag(p, id);
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + p.getName() + " meta setsuffix 50 \"" + tag + "\"");
        p.sendMessage(PREFIX + color("&aDa gan danh hieu ") + tag + color(" &acan ten &8(&c+" + (int) data.getAppliedDmg() + "% Sat thuong &8| &a+" + (int) data.getAppliedHp() + " HP&8)"));
        p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.45f, 1.2f);
    }

    public void unequip(Player p) {
        PlayerData data = plugin.getDataManager().getData(p.getUniqueId());
        data.setActiveTitle("");
        clearBuffs(p);
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + p.getName() + " meta clearsuffix 50");
        p.sendMessage(PREFIX + color("&eDa go danh hieu va buff khoi nhan vat."));
    }

    public void checkQuests(Player p) {
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        int k = d.getKills(), b = d.getBlocks(), m = d.getMeteors(), t = d.getTotems();

        checkUnlock(p, "hunter", k >= 15, "&aMo khoa &8[&eʜᴜɴᴛᴇʀ&8] &7(15 Kill)");
        checkUnlock(p, "slayer", k >= 60, "&aMo khoa &8[&cꜱʟᴀʏᴇʀ&8] &7(60 Kill)");
        checkUnlock(p, "executioner", k >= 200, "&aMo khoa &8[&4ᴇxᴇᴄᴜᴛɪᴏɴᴇʀ&8] &7(200 Kill)");
        checkUnlock(p, "bloodlust", k >= 500, "&cMo khoa &8[&4ʙʟᴏᴏᴅʟᴜꜱᴛ&8] &7(500 Kill)");

        checkUnlock(p, "digger", b >= 2000, "&aMo khoa &8[&7ᴅɪɢɢᴇʀ&8] &7(2.000 Block)");
        checkUnlock(p, "excavator", b >= 15000, "&aMo khoa &8[&3ᴇxᴄᴀᴠᴀᴛᴏʀ&8] &7(15.000 Block)");
        checkUnlock(p, "worldbreaker", b >= 60000, "&bMo khoa &8[&bᴡᴏʀʟᴅʙʀᴇᴀᴋᴇʀ&8] &7(60.000 Block)");
        checkUnlock(p, "starcaller", m >= 25, "&6Mo khoa &8[&6ꜱᴛᴀʀᴄᴀʟʟᴇʀ&8] &7(25 Loi Thien Thach)");
        checkUnlock(p, "duelist", k >= 100 && m >= 10, "&dMo khoa &8[&dᴅᴜᴇʟɪꜱᴛ&8] &7(100 Kill + 10 Thien Thach)");

        checkUnlock(p, "brawler", k >= 35 && b >= 5000, "&eMo khoa &8[&eʙʀᴀᴡʟᴇʀ&8] &7(35 Kill + 5.000 Block)");
        checkUnlock(p, "wardenbane", m >= 40, "&3Mo khoa &8[&3ᴡᴀʀᴅᴇɴʙᴀɴᴇ&8] &7(40 Loi Thien Thach)");
        checkUnlock(p, "meteorlord", m >= 80, "&6Mo khoa &8[&6ᴍᴇᴛᴇᴏʀʟᴏʀᴅ&8] &7(80 Loi Thien Thach)");
        checkUnlock(p, "unyielding", b >= 40000, "&aMo khoa &8[&aᴜɴʏɪᴇʟᴅɪɴɢ&8] &7(40.000 Block)");
        checkUnlock(p, "titan", k >= 750, "&cMo khoa &8[&cᴛɪᴛᴀɴ&8] &7(750 Kill)");
        checkUnlock(p, "sovereign", k >= 300 && m >= 35, "&9Mo khoa &8[&9ꜱᴏᴠᴇʀᴇɪɢɴ&8] &7(300 Kill + 35 Thien Thach)");
        checkUnlock(p, "abyssal", b >= 85000 && m >= 45, "&5Mo khoa &8[&5ᴀʙʏꜱꜱᴀʟ&8] &7(85.000 Block + 45 Thien Thach)");

        if (t >= 30 && b >= 80000 && m >= 100 && k >= 200 && !hasTitle(p, "nocturne_emperor")) {
            unlock(p, "nocturne_emperor");
            Bukkit.broadcastMessage(QUEST_PREFIX + color("&5✦ &f" + p.getName() + " &dvuot qua thu thach huyen bi va nhan &8[&5ɴᴏᴄᴛᴜʀɴᴇ ᴇᴍᴘᴇʀᴏʀ&8]&d!"));
        }

        if (t >= 60 && b >= 150000 && m >= 200 && k >= 350 && hasSetXV(p) && !hasTitle(p, "eclipse_monarch")) {
            unlock(p, "eclipse_monarch");
            Bukkit.broadcastMessage(QUEST_PREFIX + color("&d✦ &f" + p.getName() + " &ddat dinh cao Toi Thuong voi Set XV va mo khoa &8[&dᴇᴄʟɪᴘꜱᴇ ᴍᴏɴᴀʀᴄʜ&8]&d!"));
        }
    }

    private void checkUnlock(Player p, String id, boolean cond, String msg) {
        if (cond && !hasTitle(p, id)) {
            unlock(p, id);
            p.sendMessage(QUEST_PREFIX + color(msg));
        }
    }

    public void upgradeActiveTitle(Player p) {
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        String id = d.getActiveTitle();
        if (id.isEmpty()) {
            p.sendMessage(PREFIX + color("&cBan can deo mot danh hieu truoc khi nang sao (&e/title&c)."));
            return;
        }
        int star = d.getStar(id);
        if (star >= 3) {
            p.sendMessage(PREFIX + color("&6Danh hieu nay da dat cap toi da &c★★★&6!"));
            return;
        }
        int next = star + 1;
        int reqK = next * 50, reqB = next * 10000, reqM = next * 15;
        if (d.getKills() < reqK || d.getBlocks() < reqB || d.getMeteors() < reqM) {
            p.sendMessage(PREFIX + color("&cCan &e" + reqK + " Kill, " + reqB + " Block, " + reqM + " Loi &cde nang len &e" + next + " Sao&c."));
            return;
        }
        d.setKills(d.getKills() - reqK);
        d.setBlocks(d.getBlocks() - reqB);
        d.setMeteors(d.getMeteors() - reqM);
        d.setStar(id, next);
        equip(p, id);
        p.sendMessage(QUEST_PREFIX + color("&aNang cap thanh cong danh hieu ") + getPlayerTag(p, id) + color(" &alen cap &e" + next + " Sao &8(&a+4 HP &c+2% DMG&8)!"));
        p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.7f, 1.3f);
    }

    public void craftSecretTitle(Player p) {
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (hasTitle(p, "runeforged")) {
            p.sendMessage(PREFIX + color("&eBan da che tao danh hieu bi mat &8[&6ʀᴜɴᴇꜰᴏʀɢᴇᴅ&8] &eroi!"));
            equip(p, "runeforged");
            return;
        }
        if (d.getShards() < 50) {
            p.sendMessage(PREFIX + color("&cCan &e50 Manh Co Ngu &cde ghep danh hieu bi mat &8[&6ʀᴜɴᴇꜰᴏʀɢᴇᴅ&8] &7(Hien co: &e" + d.getShards() + "&7)."));
            return;
        }
        d.setShards(d.getShards() - 50);
        unlock(p, "runeforged");
        equip(p, "runeforged");
        Bukkit.broadcastMessage(QUEST_PREFIX + color("&6✦ &f" + p.getName() + " &6da dung 50 Manh Co Ngu ghep thanh cong danh hieu bi mat &8[&6ʀᴜɴᴇꜰᴏʀɢᴇᴅ&8]&6!"));
    }
}
