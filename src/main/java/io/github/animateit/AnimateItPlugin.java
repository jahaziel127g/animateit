package io.github.animateit;

import io.github.animateit.combat.ComboManager;
import io.github.animateit.combat.PlayerWeaponState;
import io.github.animateit.combat.WeaponListener;
import io.github.animateit.fx.PacketDispatcher;
import io.github.animateit.fx.ParticleRenderer;
import io.github.animateit.weapons.WeaponManager;
import io.github.animateit.weapons.WeaponOrbit;
import io.github.animateit.weapons.WeaponType;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle.DustOptions;
import org.bukkit.World;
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
import java.util.Iterator;
import java.util.List;

public class AnimateItPlugin extends JavaPlugin implements CommandExecutor, TabCompleter {

    private ComboManager comboManager;
    private WeaponManager weaponManager;
    private ParticleRenderer particleRenderer;
    private WeaponOrbit weaponOrbit;
    private PacketDispatcher packetDispatcher;
    private BukkitTask cleanupTask;

    private boolean protocolLibAvailable;
    private boolean foliaAvailable;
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
        foliaAvailable = checkFolia();

        comboManager = new ComboManager();
        weaponManager = new WeaponManager();
        particleRenderer = new ParticleRenderer();
        weaponOrbit = new WeaponOrbit();
        packetDispatcher = new PacketDispatcher();

        protocolLibAvailable = checkProtocolLib();
        if (protocolLibAvailable) {
            packetDispatcher.init();
        }

        loadConfig();

        getServer().getPluginManager().registerEvents(new WeaponListener(comboManager), this);
        registerCommand();

        startRenderLoop();
        startCleanupLoop();

        long elapsed = (System.nanoTime() - startTime) / 1_000_000;
        getLogger().info(String.format(
            "AnimateIt v%s enabled in %dms | 7 weapons | ProtocolLib: %s | Folia: %s",
            getDescription().getVersion(), elapsed,
            protocolLibAvailable ? "ACTIVE" : "ABSENT",
            foliaAvailable ? "READY" : "LEGACY"
        ));
    }

    @Override
    public void onDisable() {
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
        comboManager.setMaxRenderDistance(renderDistance);
        packetDispatcher.setMaxViewDistance(viewDistance);
    }

    private void registerCommand() {
        try {
            org.bukkit.command.PluginCommand cmd = getServer().getPluginCommand("animateit");
            if (cmd != null) {
                cmd.setExecutor(this);
                cmd.setTabCompleter(this);
                return;
            }
        } catch (Exception ignored) {}

        getServer().getCommandMap().register(
            getName().toLowerCase(),
            "animateit",
            new org.bukkit.command.Command("animateit", "AnimateIt plugin commands", "/animateit [give|reload]", java.util.Collections.emptyList()) {
                @Override
                public boolean execute(org.bukkit.command.CommandSender sender, String label, String[] args) {
                    return onCommand(sender, this, label, args);
                }

                @Override
                public java.util.List<String> tabComplete(org.bukkit.command.CommandSender sender, String alias, String[] args) {
                    return onTabComplete(sender, this, alias, args);
                }
            }
        );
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

    private boolean checkFolia() {
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private int getRenderInterval() {
        return getConfig().getInt("engine.render-interval-ticks", 1);
    }

    private void startRenderLoop() {
        int interval = getRenderInterval();

        if (foliaAvailable) {
            startFoliaRenderLoop(interval);
        } else {
            startLegacyRenderLoop(interval);
        }
    }

    private void startFoliaRenderLoop(int interval) {
        new BukkitRunnable() {
            @Override
            public void run() {
                tickCount++;
                totalTicks++;
                comboManager.tickAll();

                Iterator<PlayerWeaponState> active = weaponManager.getActiveRenderers();
                while (active.hasNext()) {
                    PlayerWeaponState state = active.next();
                    if (!state.isRendering() || state.getActiveWeapon() == null) continue;

                    WeaponType weapon = state.getActiveWeapon();
                    Player owner = Bukkit.getPlayer(state.getPlayerId());
                    if (owner == null || !owner.isOnline()) continue;

                    Location center = owner.getLocation().add(
                        weapon.getEyeOffset()[0],
                        weapon.getEyeOffset()[1],
                        weapon.getEyeOffset()[2]);
                    state.setLastRenderLocation(center);

                    long regionId = getRegionId(owner);
                    state.setRegionId(regionId);

                    World world = owner.getWorld();
                    long chunkX = owner.getLocation().getBlockX() >> 4;
                    long chunkZ = owner.getLocation().getBlockZ() >> 4;

                    AnimateItPlugin plugin = AnimateItPlugin.this;
                    owner.getScheduler().run(
                        plugin,
                        t -> renderFrame(owner, center, weapon, state),
                        null
                    );
                }
            }
        }.runTaskTimer(this, 0L, interval);
    }

    private void startLegacyRenderLoop(int interval) {
        new BukkitRunnable() {
            @Override
            public void run() {
                tickCount++;
                totalTicks++;
                comboManager.tickAll();

                Iterator<PlayerWeaponState> active = weaponManager.getActiveRenderers();
                while (active.hasNext()) {
                    PlayerWeaponState state = active.next();
                    if (!state.isRendering() || state.getActiveWeapon() == null) continue;

                    WeaponType weapon = state.getActiveWeapon();
                    Player owner = Bukkit.getPlayer(state.getPlayerId());
                    if (owner == null || !owner.isOnline()) continue;

                    Location center = owner.getLocation().add(
                        weapon.getEyeOffset()[0],
                        weapon.getEyeOffset()[1],
                        weapon.getEyeOffset()[2]);
                    state.setLastRenderLocation(center);

                    renderFrame(owner, center, weapon, state);
                }
            }
        }.runTaskTimer(this, 0L, interval);
    }

    private void renderFrame(Player owner, Location center, WeaponType weapon, PlayerWeaponState state) {
        List<WeaponOrbit.OrbitPoint> points = weaponOrbit.calculatePoints(center, state, weapon);
        DustOptions dust = particleRenderer.toDustOptions(
            weapon.getParticle().primaryColor()[0],
            weapon.getParticle().primaryColor()[1],
            weapon.getParticle().primaryColor()[2],
            weapon.getParticle().dustSize());

        if (protocolLibAvailable) {
            packetDispatcher.renderOrbitToOwner(owner, points, dust);
            packetDispatcher.renderOrbitToNearby(owner, points, dust, 16.0);
        } else {
            renderViaBukkit(owner, points, weapon);
        }

        if (tickCount % 200 == 0) {
            int activeCount = weaponManager.getActiveCount();
            int density = weaponManager.getTotalParticleDensity();
            if (activeCount > 0) {
                getLogger().fine(String.format(
                    "Tick %d | Active: %d | Particles/tick: %d",
                    totalTicks, activeCount, density));
            }
        }
    }

    private void renderViaBukkit(Player owner, List<WeaponOrbit.OrbitPoint> points, WeaponType weapon) {
        for (WeaponOrbit.OrbitPoint point : points) {
            Location loc = new Location(owner.getWorld(), point.x(), point.y(), point.z());
            particleRenderer.renderDust(loc.getWorld(), loc, point.r(), point.g(), point.b(), point.size(), 2);
            particleRenderer.renderSecondary(loc.getWorld(), point, weapon.getParticle().shape());
        }
    }

    private void startCleanupLoop() {
        cleanupTask = new BukkitRunnable() {
            @Override
            public void run() {
                comboManager.cleanupStale();
                weaponManager.cleanupStale();
            }
        }.runTaskTimer(this, 600L, 600L);
    }

    private long getRegionId(Player player) {
        try {
            return player.getLocation().getBlockX() >> 5
                 + ((long)(player.getLocation().getBlockZ() >> 5) << 32);
        } catch (Exception e) {
            return 0L;
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("§7§l[AnimateIt] §r§7v" + getDescription().getVersion());
            sender.sendMessage("§7Active renderers: §f" + weaponManager.getActiveCount());
            sender.sendMessage("§7ProtocolLib: §f" + (protocolLibAvailable ? "§aACTIVE" : "§cABSENT"));
            sender.sendMessage("§7Folia: §f" + (foliaAvailable ? "§aREADY" : "§cLEGACY"));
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
