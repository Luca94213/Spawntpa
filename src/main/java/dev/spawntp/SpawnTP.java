package dev.spawntp;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SpawnTP extends JavaPlugin implements Listener, CommandExecutor {

    private final Map<UUID, Long> lastHit = new ConcurrentHashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        var cmd = getCommand("spawn");
        if (cmd != null) cmd.setExecutor(this);
    }

    // ---------------------------------------------------------------- combat

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) return;

        // Only count hits from other players (melee or projectiles they shot)
        Player attacker = null;
        if (event.getDamager() instanceof Player p) {
            attacker = p;
        } else if (event.getDamager() instanceof Projectile proj && proj.getShooter() instanceof Player p) {
            attacker = p;
        }

        if (attacker != null && !attacker.getUniqueId().equals(victim.getUniqueId())) {
            lastHit.put(victim.getUniqueId(), System.currentTimeMillis());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lastHit.remove(event.getPlayer().getUniqueId());
    }

    private boolean inCombat(Player player) {
        Long last = lastHit.get(player.getUniqueId());
        if (last == null) return false;
        long window = getConfig().getLong("combat-seconds", 30) * 1000L;
        return System.currentTimeMillis() - last < window;
    }

    // --------------------------------------------------------------- command

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use /spawn.");
            return true;
        }

        if (inCombat(player)) {
            msg(player, "combat");
            return true;
        }

        World world = findSpawnWorld();
        if (world == null) {
            msg(player, "no-world");
            return true;
        }

        // Keep the way the player is facing, just move them to the spawn block
        Location spawn = world.getSpawnLocation().clone();
        spawn.setX(spawn.getBlockX() + 0.5);
        spawn.setZ(spawn.getBlockZ() + 0.5);
        spawn.setYaw(player.getLocation().getYaw());
        spawn.setPitch(player.getLocation().getPitch());

        player.teleportAsync(spawn).thenAccept(ok -> msg(player, ok ? "success" : "failed"));
        return true;
    }

    private World findSpawnWorld() {
        String name = getConfig().getString("world", "");
        if (name != null && !name.isBlank()) {
            return Bukkit.getWorld(name);
        }
        return Bukkit.getWorlds().get(0); // main world
    }

    // --------------------------------------------------------------- helpers

    private void msg(Player player, String key) {
        player.sendMessage(color(getConfig().getString("messages." + key, key)));
    }

    private static String color(String s) {
        return ChatColor.translateAlternateColorCodes('&', s);
    }
}
