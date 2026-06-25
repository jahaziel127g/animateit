package io.github.animateit;

import io.github.animateit.core.WeaponManager;
import io.github.animateit.core.WeaponType;
import io.github.animateit.engine.ParticleRenderer;
import io.github.animateit.engine.WeaponOrbit;
import io.github.animateit.listener.WeaponListener;
import io.github.animateit.network.PacketDispatcher;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

public class AnimateItPlugin extends JavaPlugin {

    private WeaponManager weaponManager;
    private ParticleRenderer particleRenderer;
    private WeaponOrbit weaponOrbit;
    private PacketDispatcher packetDispatcher;
    private BukkitRunnable renderTask;

    @Override
    public void onEnable() {
        if (!setupProtocolLib()) {
            getLogger().severe("ProtocolLib not found! Disabling AnimateIt.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        weaponManager = new WeaponManager();
        particleRenderer = new ParticleRenderer();
        weaponOrbit = new WeaponOrbit(particleRenderer);
        packetDispatcher = new PacketDispatcher();

        getServer().getPluginManager().registerEvents(new WeaponListener(weaponManager), this);

        startRenderLoop();

        getLogger().info("AnimateIt enabled - 7 weapons loaded, 3D engine active.");
    }

    @Override
    public void onDisable() {
        if (renderTask != null) {
            renderTask.cancel();
        }
        getLogger().info("AnimateIt disabled.");
    }

    private boolean setupProtocolLib() {
        if (Bukkit.getPluginManager().getPlugin("ProtocolLib") == null) {
            return false;
        }
        try {
            Class.forName("com.comphenix.protocol.ProtocolLibrary");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private void startRenderLoop() {
        renderTask = new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    var state = weaponManager.getState(player);
                    if (!state.isRendering() || state.getActiveWeapon() == null) {
                        continue;
                    }

                    WeaponType weapon = state.getActiveWeapon();
                    state.advanceAngle(weapon.getRotationSpeed());

                    Location center = player.getLocation().add(0, 1.0, 0);

                    if (packetDispatcher.isAvailable()) {
                        renderViaPacket(player, center, weapon, state.getCurrentAngle());
                    } else {
                        renderViaBukkit(center, weapon, state.getCurrentAngle());
                    }
                }
            }
        };
        renderTask.runTaskTimer(this, 0L, 1L);
    }

    private void renderViaPacket(Player viewer, Location center, WeaponType weapon, double angle) {
        int count = getParticleCount(weapon.getParticleType());
        Location[] points = weaponOrbit.calculateOrbitPoints(center, weapon.getOrbitRadius(), angle, count, weapon.getParticleType());
        var dust = particleRenderer.getDustForWeapon(weapon.getParticleType());

        for (Location point : points) {
            packetDispatcher.sendDustParticle(viewer, point, dust, 2);
        }
    }

    private void renderViaBukkit(Location center, WeaponType weapon, double angle) {
        weaponOrbit.renderOrbit(null, center, weapon, angle);
    }

    private int getParticleCount(WeaponType.ParticleType type) {
        return switch (type) {
            case SPIRAL_HELIX -> 16;
            case FLAME_ORBIT -> 12;
            case ICE_SHARD_RING -> 14;
            case VOID_VORTEX -> 18;
            case LIGHTNING_ARC -> 10;
            case PRISM_SPHERE -> 20;
            case SHADOW_WAVE -> 15;
        };
    }
}
