package asia.lumine.voidtitle.listener;

import asia.lumine.voidtitle.VoidTitlePlugin;
import asia.lumine.voidtitle.gui.TitleGuiManager;
import asia.lumine.voidtitle.model.PlayerData;
import asia.lumine.voidtitle.model.TitleDef;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import static asia.lumine.voidtitle.VoidTitlePlugin.*;

public class GameListener implements Listener {
    private static final Set<Material> METEOR_BLOCKS = Set.of(
            Material.CRYING_OBSIDIAN, Material.RESPAWN_ANCHOR, Material.LODESTONE,
            Material.AMETHYST_BLOCK, Material.BUDDING_AMETHYST, Material.GILDED_BLACKSTONE,
            Material.RAW_GOLD_BLOCK, Material.RAW_IRON_BLOCK, Material.MAGMA_BLOCK
    );

    private final VoidTitlePlugin plugin;

    public GameListener(VoidTitlePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        String active = plugin.getDataManager().getData(p.getUniqueId()).getActiveTitle();
        if (!active.isEmpty()) {
            plugin.getBuffManager().applyBuffs(p, active);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        plugin.getBuffManager().clearBuffs(e.getPlayer());
        plugin.getDataManager().saveAll();
    }

    @EventHandler
    public void onResurrect(EntityResurrectEvent e) {
        if (!e.isCancelled() && e.getEntity() instanceof Player p) {
            PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
            d.setTotems(d.getTotems() + 1);
            plugin.getBuffManager().checkQuests(p);
        }
    }

    @EventHandler
    public void onDamageByEntity(EntityDamageByEntityEvent e) {
        if (e.getDamager() instanceof Player attacker) {
            PlayerData d = plugin.getDataManager().getData(attacker.getUniqueId());
            String id = d.getActiveTitle();
            if (!id.isEmpty()) {
                double dmgPct = d.getAppliedDmg();
                if (dmgPct > 0) {
                    e.setDamage(e.getDamage() * (1.0 + (dmgPct / 100.0)));
                }
                if (List.of("bloodlust", "executioner", "void", "abyssal", "nocturne_emperor", "eclipse_monarch").contains(id)) {
                    if (ThreadLocalRandom.current().nextInt(100) < 25) {
                        var attr = attacker.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH);
                        if (attr != null && attacker.getHealth() < attr.getValue()) {
                            attacker.setHealth(Math.min(attr.getValue(), attacker.getHealth() + 4.0));
                        }
                    }
                }
            }
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent e) {
        if (e.getEntity() instanceof Player victim) {
            PlayerData d = plugin.getDataManager().getData(victim.getUniqueId());
            String id = d.getActiveTitle();
            var attr = victim.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH);
            if (attr == null) return;

            if (List.of("unyielding", "titan", "sovereign", "void", "nocturne_emperor").contains(id)) {
                if (victim.getHealth() <= attr.getValue() * 0.35) {
                    e.setDamage(e.getDamage() * 0.85);
                }
            } else if ("eclipse_monarch".equals(id)) {
                if (victim.getHealth() <= attr.getValue() * 0.40) {
                    e.setDamage(e.getDamage() * 0.80);
                }
            }
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player victim = e.getEntity();
        Player attacker = victim.getKiller();
        if (attacker != null && !attacker.equals(victim)) {
            PlayerData d = plugin.getDataManager().getData(attacker.getUniqueId());
            d.setKills(d.getKills() + 1);
            String id = d.getActiveTitle();
            if (List.of("slayer", "bloodlust", "titan", "sovereign", "nocturne_emperor", "eclipse_monarch", "runeforged").contains(id)) {
                var attr = attacker.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH);
                if (attr != null) {
                    attacker.setHealth(Math.min(attr.getValue(), attacker.getHealth() + 4.0));
                }
            }

            String vicTitle = plugin.getDataManager().getData(victim.getUniqueId()).getActiveTitle();
            if (!vicTitle.isEmpty() && ThreadLocalRandom.current().nextInt(100) < 40) {
                d.setShards(d.getShards() + 1);
                attacker.sendMessage(QUEST_PREFIX + color("&6+1 Manh Co Ngu &7(Tong: &e" + d.getShards() + "&7/50)"));
            }
            plugin.getBuffManager().checkQuests(attacker);
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        if (e.isCancelled()) return;
        Player p = e.getPlayer();
        Block b = e.getBlock();
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        d.setBlocks(d.getBlocks() + 1);

        if (List.of("digger", "excavator", "worldbreaker", "starcaller", "meteorlord").contains(d.getActiveTitle()) && d.getBlocks() % 15 == 0) {
            p.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 240, 0, false, false));
        }

        if (METEOR_BLOCKS.contains(b.getType())) {
            recordMeteor(p);
        } else {
            plugin.getBuffManager().checkQuests(p);
        }
    }

    @EventHandler
    public void onCommandPreprocess(PlayerCommandPreprocessEvent e) {
        String msg = e.getMessage().toLowerCase();
        if (msg.equals("/tt") || msg.startsWith("/tt ")) {
            recordMeteor(e.getPlayer());
        }
    }

    private void recordMeteor(Player p) {
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        long now = System.currentTimeMillis();
        if (now - d.getLastMeteorTimestamp() < 250L) return;
        d.setLastMeteorTimestamp(now);
        d.setMeteors(d.getMeteors() + 1);

        if (ThreadLocalRandom.current().nextInt(100) < 50) {
            d.setShards(d.getShards() + 1);
        }
        plugin.getBuffManager().checkQuests(p);
    }

    @EventHandler
    public void onInvClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;
        String title = e.getView().getTitle();
        int page = 0;
        if (title.equals(TitleGuiManager.GUI_P1)) page = 1;
        else if (title.equals(TitleGuiManager.GUI_P2)) page = 2;
        else if (title.equals(TitleGuiManager.GUI_P3)) page = 3;
        else if (title.equals(TitleGuiManager.GUI_P4)) page = 4;
        if (page == 0) return;

        e.setCancelled(true);
        if (e.getClickedInventory() != e.getView().getTopInventory()) return;
        int slot = e.getSlot();

        if (page == 1 && slot == 48) {
            plugin.getBuffManager().unequip(p);
            p.closeInventory();
            return;
        }
        if (page == 4 && slot == 50) {
            plugin.getBuffManager().unequip(p);
            p.closeInventory();
            return;
        }
        if (page == 4 && slot == 31) {
            plugin.getBuffManager().craftSecretTitle(p);
            p.closeInventory();
            return;
        }
        if (slot == 48 && page > 1) {
            plugin.getGuiManager().openGui(p, page - 1);
            return;
        }
        if (slot == 50 && page < 4) {
            plugin.getGuiManager().openGui(p, page + 1);
            return;
        }

        for (TitleDef def : plugin.getTitleRegistry().all()) {
            if (def.page() == page && def.slot() == slot) {
                if (plugin.getBuffManager().hasTitle(p, def.id())) {
                    plugin.getBuffManager().equip(p, def.id());
                    p.closeInventory();
                }
                break;
            }
        }
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent e) {
        Player p = e.getPlayer();
        String id = plugin.getDataManager().getData(p.getUniqueId()).getActiveTitle();
        if (!id.isEmpty()) {
            String tag = plugin.getBuffManager().getPlayerTag(p, id);
            if (!tag.isEmpty()) {
                e.setFormat(color("&f%1$s ") + tag + color(" &8» &f%2$s"));
                return;
            }
        }
        e.setFormat(color("&f%1$s &8» &f%2$s"));
    }
}
