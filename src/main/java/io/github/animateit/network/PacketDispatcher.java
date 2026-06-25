package io.github.animateit.network;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Particle.DustOptions;
import org.bukkit.entity.Player;

public class PacketDispatcher {

    private final ProtocolManager protocolManager;

    public PacketDispatcher() {
        this.protocolManager = ProtocolLibrary.getProtocolManager();
    }

    public void sendDustParticle(Player viewer, Location loc, DustOptions dust, int count) {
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
        try {
            protocolManager.sendServerPacket(viewer, packet);
        } catch (Exception e) {
            // silently fail if viewer is gone
        }
    }

    public void sendOrbitParticles(Player viewer, Location[] points, DustOptions dust) {
        for (Location point : points) {
            sendDustParticle(viewer, point, dust, 2);
        }
    }

    public boolean isAvailable() {
        return protocolManager != null;
    }
}
