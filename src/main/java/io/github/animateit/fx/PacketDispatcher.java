package io.github.animateit.fx;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;
import io.github.animateit.weapons.WeaponOrbit;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Particle.DustOptions;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class PacketDispatcher {

    private ProtocolManager protocolManager;
    private int maxViewDistance;
    private boolean initialized;

    public PacketDispatcher() {
        this.protocolManager = null;
        this.maxViewDistance = 64;
        this.initialized = false;
    }

    public void init() {
        if (initialized) return;
        try {
            if (Bukkit.getPluginManager().getPlugin("ProtocolLib") != null) {
                this.protocolManager = ProtocolLibrary.getProtocolManager();
            }
        } catch (NoClassDefFoundError | Exception e) {
            this.protocolManager = null;
        }
        this.initialized = true;
    }

    public void setMaxViewDistance(int blocks) {
        this.maxViewDistance = blocks;
    }

    public void sendDustParticle(Player viewer, Location loc, DustOptions dust, int count) {
        if (protocolManager == null) return;
        try {
            PacketContainer packet = protocolManager.createPacket(PacketType.Play.Server.WORLD_PARTICLES);
            packet.getModifier().write(0, Particle.DUST);
            packet.getDoubles()
                .write(0, loc.getX())
                .write(1, loc.getY())
                .write(2, loc.getZ());
            packet.getFloat()
                .write(0, (float) dust.getColor().getRed() / 255f)
                .write(1, (float) dust.getColor().getGreen() / 255f)
                .write(2, (float) dust.getColor().getBlue() / 255f)
                .write(3, dust.getSize());
            packet.getIntegers().write(0, count);
            protocolManager.sendServerPacket(viewer, packet);
        } catch (Exception ignored) {}
    }

    public void renderOrbitToNearby(Player owner, List<WeaponOrbit.OrbitPoint> points,
                                     DustOptions dust, double extraRange) {
        Collection<Player> viewers = getNearbyViewers(owner, extraRange);
        for (Player viewer : viewers) {
            for (WeaponOrbit.OrbitPoint point : points) {
                Location loc = new Location(viewer.getWorld(), point.x(), point.y(), point.z());
                sendDustParticle(viewer, loc, dust, 2);
            }
        }
    }

    public void renderOrbitToOwner(Player owner, List<WeaponOrbit.OrbitPoint> points, DustOptions dust) {
        for (WeaponOrbit.OrbitPoint point : points) {
            Location loc = new Location(owner.getWorld(), point.x(), point.y(), point.z());
            sendDustParticle(owner, loc, dust, 2);
        }
    }

    public Collection<Player> getNearbyViewers(Player owner, double extraRange) {
        double rangeSq = (maxViewDistance + extraRange) * (maxViewDistance + extraRange);
        List<Player> viewers = new ArrayList<>();
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.getUniqueId().equals(owner.getUniqueId())) continue;
            if (!p.getWorld().equals(owner.getWorld())) continue;
            if (p.getLocation().distanceSquared(owner.getLocation()) <= rangeSq) {
                viewers.add(p);
            }
        }
        return viewers;
    }

    public boolean isAvailable() {
        return protocolManager != null;
    }
}
