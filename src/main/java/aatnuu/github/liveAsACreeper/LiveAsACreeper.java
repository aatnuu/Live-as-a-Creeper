package aatnuu.github.liveAsACreeper;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.ShadowColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.SpawnCategory;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.awt.*;
import java.util.Hashtable;
import java.util.Map;
import java.util.UUID;

public final class LiveAsACreeper extends JavaPlugin implements Listener
{
    public static LiveAsACreeper plugin;
    CommandManager commandManager;

    Map<UUID, Boolean> creeperedPlayers;

    Server server;

    int barLength = 50;
    double sensingDistance = 8.0;
    double criticalDistance = 3.0;

    @Override
    public void onEnable() {
        plugin = this;
        commandManager = new CommandManager();
        creeperedPlayers = new Hashtable<>();
        server = getServer();

        if (getCommand("becreeper") != null) {
            getCommand("becreeper").setExecutor(commandManager);
        } else {
            getLogger().severe("◇ Command not found!");
        }

        Bukkit.getPluginManager().registerEvents(this, this);

        new BukkitRunnable() {
            @Override
            public void run() {
                for (Map.Entry<UUID, Boolean> entry : creeperedPlayers.entrySet()) {

                    UUID playerID = entry.getKey();
                    Player player = Bukkit.getPlayer(playerID);
                    if (player == null) continue;

                    if (player.getHealth() <= 0) {
                        player.sendActionBar(Component.text("|".repeat(barLength)).color(NamedTextColor.BLACK).shadowColor(ShadowColor.none()).decorate(TextDecoration.BOLD));
                        continue;
                    }

                    double nearest = sensingDistance;

                    for (Entity entity : player.getLocation().getNearbyEntities(sensingDistance, sensingDistance, sensingDistance)) {
                        if (entity.getSpawnCategory() == SpawnCategory.MISC) continue;
                        if (entity.equals(player)) continue;
                        if (entity.isDead()) continue;
                        if (nearest == sensingDistance) { nearest = player.getLocation().distance(entity.getLocation()); continue; }
                        if (player.getLocation().distance(entity.getLocation()) >= nearest) continue;
                        nearest = player.getLocation().distance(entity.getLocation());
                    }

                    if (nearest < criticalDistance) {
                        if (entry.getValue() == false) {
                            creeperedPlayers.put(playerID, true);
                            blowUpPlayer(playerID);
                            player.sendActionBar(Component.text("|".repeat(barLength)).color(TextColor.color(Color.HSBtoRGB(0f, 1f, 1f))).decorate(TextDecoration.BOLD));
                        }
                        continue;
                    } else creeperedPlayers.put(playerID, false);

                    if (nearest >= sensingDistance) {
                        player.sendActionBar(Component.empty());
                        continue;
                    }

                    double numerator = nearest - criticalDistance;
                    double denominator = sensingDistance - criticalDistance;
                    int count = (int)(numerator / denominator * barLength);
                    float hue = (float)(numerator / denominator) * 0.35f;

                    player.sendActionBar(Component.text("|".repeat(barLength - count)).color(TextColor.color(Color.HSBtoRGB(hue, 1f, 1f))).shadowColor(ShadowColor.none()).decorate(TextDecoration.BOLD)
                            .append(Component.text("|".repeat(count)).color(TextColor.color(0.2f, 0.2f, 0.2f)).shadowColor(ShadowColor.none()).decorate(TextDecoration.BOLD)));
                }
            }
        }.runTaskTimer(plugin, 0, 1);
    }

    void makePlayerCreeper(Player player) {
        UUID playerID = player.getUniqueId();
        if (creeperedPlayers.get(playerID) == null) {
            creeperedPlayers.put(playerID, false);
        } else {
            creeperedPlayers.remove(playerID);
            player.sendActionBar(Component.empty());
        }
    }

    void blowUpPlayer(UUID playerID) {
        Player player = Bukkit.getPlayer(playerID);
        new BukkitRunnable() {
            int tick = 0;
            final int limitTick = 30;
            @Override
            public void run() {
                if (creeperedPlayers.get(playerID) == false) { cancel(); return; }
                tick++;
                player.sendActionBar(Component.text("|".repeat(Math.round((float)tick / (float)limitTick * (float)barLength))).color(NamedTextColor.DARK_RED).shadowColor(ShadowColor.none()).decorate(TextDecoration.BOLD)
                        .append(Component.text("|".repeat(Math.round((1f - (float)tick / (float)limitTick) * (float)barLength))).color(TextColor.color(1f, 0f, 0f)).shadowColor(ShadowColor.none()).decorate(TextDecoration.BOLD)));
                if (tick == limitTick) {
                    cancel();
                    player.getWorld().createExplosion(player.getLocation(), 10f);
                    player.sendActionBar(Component.text("|".repeat(barLength)).color(NamedTextColor.DARK_RED).shadowColor(ShadowColor.none()).decorate(TextDecoration.BOLD));
                }
            }
        }.runTaskTimer(plugin, 0, 1);

        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_CREEPER_PRIMED, 1f, 1f);
    }

    @EventHandler
    void onPlayerDeath (PlayerDeathEvent event) {
        event.deathMessage(Component.text(""));
    }
}
