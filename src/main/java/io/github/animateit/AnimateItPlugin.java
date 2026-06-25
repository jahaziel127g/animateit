package io.github.animateit;

import io.github.animateit.core.WeaponManager;
import io.github.animateit.core.WeaponType;
import io.github.animateit.core.PlayerWeaponState;
import io.github.animateit.engine.ParticleRenderer;
import io.github.animateit.engine.WeaponOrbit;
import io.github.animateit.listener.WeaponListener;
import io.github.animateit.network.PacketDispatcher;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle.DustOptions;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;

public class AnimateItPlugin extends JavaPlugin implements CommandExecutor, TabCompleter {

    private WeaponManager weaponManager;
    private ParticleRenderer particleRenderer;
    private WeaponOrbit weaponOrbit;
    private PacketDispatcher packetDispatcher;
    private BukkitTask renderTask;
    private BukkitTask cleanupTask;

    private boolean protocolLibAvailable;
    private int tickCount;
    private long totalTicks;

    @Override
    public void onLoad() {
        saveDefaultConfig();
        saveResource("config.yml", false);
    }

    @Override
    public void onEnable() {
        long startTime = System.nanoTime();
        tickCount = 0;
        totalTicks = 0;

        protocolLibAvailable = checkProtocolLib();

        weaponManager = new WeaponManager();
        particleRenderer = new ParticleRenderer();
        weaponOrbit = new WeaponOrbit();
        packetDispatcher = new PacketDispatcher();

        loadConfig();

        getServer().getPluginManager().registerEvents(new WeaponListener(weaponManager), this);

        if (getCommand("animateit") != null) {
            getCommand("animateit").setExecutor(this);
            getCommand("animateit").setTabCompleter(this);
        }

        startRenderLoop();
        startCleanupLoop();

        long elapsed = (System.nanoTime() - startTime) / 1_000_000;
        getLogger().info(String.format(
            "AnimateIt v%s enabled in %dms | 7 weapons loaded | ProtocolLib: %s | Render loop: %d ticks",
            getDescription().getVersion(), elapsed, protocolLibAvailable ? "ACTIVE" : "ABSENT", getRenderInterval()
        ));
    }

    @Override
    public void onDisable() {
        if (renderTask != null) renderTask.cancel();
        if (cleanupTask != null) cleanupTask.cancel();
        getLogger().info("AnimateIt disabled. Total ticks served: " + totalTicks);
    }

    @Override
    public void reloadConfig() {
        super.reloadConfig();
        loadConfig();
    }

    private void loadConfig() {
        int renderDistance = getConfig().getInt("engine.max-render-distance", 64);
        int viewDistance = getConfig().getInt("engine.max-view-distance", 64);
        weaponManager.setMaxRenderDistance(renderDistance);
        packetDispatcher.setMaxViewDistance(viewDistance);
    }

    private boolean checkProtocolLib() {
        if (Bukkit.getPluginManager().getPlugin("ProtocolLib") == null) return false;
        try {
            Class.forName("com.comphenix.protocol.ProtocolLibrary");
            return packetDispatcher.isAvailable();
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private int getRenderInterval() {
        return getConfig().getInt("engine.render-interval-ticks", 1);
    }

    private void startRenderLoop() {
        int interval = getRenderInterval();
        renderTask = new BukkitRunnable() {
            @Override
            public void run() {
                tickCount++;
                totalTicks++;
                weaponManager.tickAll();

                var active = weaponManager.getActiveRenderers();
                while (active.hasNext()) {
                    PlayerWeaponState state = active.next();
                    WeaponType weapon = state.getActiveWeapon();
                    Player owner = Bukkit.getPlayer(state.getPlayerId());
                    if (owner == null || !owner.isOnline()) continue;

                    Location center = owner.getLocation().add(
                        weapon.getEyeOffset()[0],
                        weapon.getEyeOffset()[1],
                        weapon.getEyeOffset()[2]
                    );
                    state.setLastRenderLocation(center);

                    List<WeaponOrbit.OrbitPoint> points = weaponOrbit.calculatePoints(center, state, weapon);
                    DustOptions dust = particleRenderer.toDustOptions(
                        weapon.getParticle().primaryColor()[0],
                        weapon.getParticle().primaryColor()[1],
                        weapon.getParticle().primaryColor()[2],
                        weapon.getParticle().dustSize()
                    );

                    if (protocolLibAvailable) {
                        packetDispatcher.renderOrbitToOwner(owner, points, dust);
                        packetDispatcher.renderOrbitToNearby(owner, points, dust, 16.0);
                    } else {
                        renderViaBukkit(owner, points, weapon);
                    }
                }

                if (tickCount % 200 == 0) {
                    int activeCount = weaponManager.getActiveCount();
                    int density = weaponManager.getTotalParticleDensity();
                    if (activeCount > 0) {
                        getLogger().fine(String.format(
                            "Tick %d | Active renderers: %d | Total particles/tick: %d",
                            totalTicks, activeCount, density
                        ));
                    }
                }
            }
        }.runTaskTimer(this, 0L, interval);
    }

    private void startCleanupLoop() {
        cleanupTask = new BukkitRunnable() {
            @Override
            public void run() {
                weaponManager.cleanupStale();
            }
        }.runTaskTimer(this, 600L, 600L);
    }

    private void renderViaBukkit(Player owner, List<WeaponOrbit.OrbitPoint> points, WeaponType weapon) {
        for (WeaponOrbit.OrbitPoint point : points) {
            Location loc = new Location(owner.getWorld(), point.x(), point.y(), point.z());
            particleRenderer.renderDust(loc.getWorld(), loc, point.r(), point.g(), point.b(), point.size(), 2);
            particleRenderer.renderSecondary(loc.getWorld(), point, weapon.getParticle().shape());
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("§7§l[AnimateIt] §r§7v" + getDescription().getVersion());
            sender.sendMessage("§7Active renderers: §f" + weaponManager.getActiveCount());
            sender.sendMessage("§7ProtocolLib: §f" + (protocolLibAvailable ? "§aACTIVE" : "§cABSENT"));
            sender.sendMessage("§7Render interval: §f" + getRenderInterval() + " ticks");
            sender.sendMessage("§7/animateit give <player> <weapon> §8- §7Give a weapon");
            sender.sendMessage("§7/animateit reload §8- §7Reload configuration");
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("animateit.admin")) {
                sender.sendMessage("§cNo permission.");
                return true;
            }
            reloadConfig();
            sender.sendMessage("§aAnimateIt config reloaded.");
            return true;
        }

        if (args[0].equalsIgnoreCase("give")) {
            if (!sender.hasPermission("animateit.give")) {
                sender.sendMessage("§cNo permission.");
                return true;
            }
            if (args.length < 3) {
                sender.sendMessage("§7Usage: §f/animateit give <player> <weapon>");
                return true;
            }
            Player target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                sender.sendMessage("§cPlayer not found: " + args[1]);
                return true;
            }
            WeaponType weapon = WeaponType.fromId(args[2].toLowerCase());
            if (weapon == null) {
                sender.sendMessage("§cUnknown weapon: " + args[2]);
                sender.sendMessage("§7Valid: nebula_blade, solar_scythe, frostfang, void_reaper, thunderstrike, crystal_spear, shadow_sickle");
                return true;
            }
            target.getInventory().addItem(weapon.createItemStack(this));
            sender.sendMessage("§aGave §f" + weapon.getName() + "§a to " + target.getName());
            target.sendMessage("§7You received §f" + weapon.getDisplayName());
            return true;
        }

        sender.sendMessage("§cUnknown subcommand. Use /animateit for help.");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("animateit.admin")) return Collections.emptyList();
        if (args.length == 1) {
            List<String> subs = new ArrayList<>();
            if ("give".startsWith(args[0].toLowerCase())) subs.add("give");
            if ("reload".startsWith(args[0].toLowerCase())) subs.add("reload");
            return subs;
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            List<String> names = new ArrayList<>();
            String partial = args[1].toLowerCase();
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getName().toLowerCase().startsWith(partial)) names.add(p.getName());
            }
            return names;
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            List<String> weapons = new ArrayList<>();
            String partial = args[2].toLowerCase();
            for (WeaponType w : WeaponType.values()) {
                if (w.getId().startsWith(partial)) weapons.add(w.getId());
            }
            return weapons;
        }
        return Collections.emptyList();
    }
}
