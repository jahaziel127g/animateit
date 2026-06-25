package io.github.animateit.fx;

import io.github.animateit.weapons.WeaponOrbit;
import io.github.animateit.weapons.WeaponType;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Particle.DustOptions;
import org.bukkit.World;

import java.util.List;

public class ParticleRenderer {

    public void renderDust(World world, Location loc, float r, float g, float b, float size, int count) {
        DustOptions dust = new DustOptions(Color.fromRGB(
            (int) (Math.max(0, Math.min(1, r)) * 255),
            (int) (Math.max(0, Math.min(1, g)) * 255),
            (int) (Math.max(0, Math.min(1, b)) * 255)
        ), Math.max(0.5f, Math.min(4.0f, size)));
        world.spawnParticle(Particle.DUST, loc, count, 0, 0, 0, 0, dust);
    }

    public void renderFlame(World world, Location loc, int count, double spread) {
        world.spawnParticle(Particle.FLAME, loc, count, spread, spread, spread, 0.01);
    }

    public void renderSoulFire(World world, Location loc, int count, double spread) {
        world.spawnParticle(Particle.SOUL_FIRE_FLAME, loc, count, spread, spread, spread, 0.01);
    }

    public void renderCrit(World world, Location loc, int count) {
        world.spawnParticle(Particle.CRIT, loc, count, 0.05, 0.05, 0.05, 0.02);
    }

    public void renderEnchant(World world, Location loc, int count) {
        world.spawnParticle(Particle.ENCHANT, loc, count, 0.2, 0.1, 0.2, 0.5);
    }

    public void renderSmoke(World world, Location loc, int count, double spread) {
        world.spawnParticle(Particle.SMOKE, loc, count, spread, spread, spread, 0.01);
    }

    public void renderPortal(World world, Location loc, int count) {
        world.spawnParticle(Particle.PORTAL, loc, count, 0.1, 0.1, 0.1, 0.5);
    }

    public void renderEndRod(World world, Location loc, int count) {
        world.spawnParticle(Particle.END_ROD, loc, count, 0.02, 0.02, 0.02, 0.01);
    }

    public void renderWitch(World world, Location loc, int count) {
        world.spawnParticle(Particle.WITCH, loc, count, 0.1, 0.1, 0.1, 0.02);
    }

    public void renderSoul(World world, Location loc, int count) {
        world.spawnParticle(Particle.SOUL, loc, count, 0.05, 0.1, 0.05, 0.02);
    }

    public void renderDustOrbitPoints(World world, List<WeaponOrbit.OrbitPoint> points) {
        for (WeaponOrbit.OrbitPoint point : points) {
            Location loc = new Location(world, point.x(), point.y(), point.z());
            renderDust(loc.getWorld(), loc, point.r(), point.g(), point.b(), point.size(), 2);
        }
    }

    public void renderSecondary(World world, WeaponOrbit.OrbitPoint point,
                                 WeaponType.ParticleStyle.Shape shape) {
        Location loc = new Location(world, point.x(), point.y(), point.z());
        switch (shape) {
            case FLAME_ORBIT -> renderFlame(world, loc, 1, 0.05);
            case VOID_VORTEX -> renderPortal(world, loc, 1);
            case LIGHTNING_ARC -> renderCrit(world, loc, 2);
            case PRISM_SPHERE -> renderEndRod(world, loc, 1);
            case SHADOW_WAVE -> renderSmoke(world, loc, 1, 0.03);
            case SPIRAL_HELIX -> renderEnchant(world, loc, 1);
            case ICE_SHARD_RING -> renderSoulFire(world, loc, 1, 0.02);
        }
    }

    public DustOptions toDustOptions(float r, float g, float b, float size) {
        return new DustOptions(Color.fromRGB(
            (int) (Math.max(0, Math.min(1, r)) * 255),
            (int) (Math.max(0, Math.min(1, g)) * 255),
            (int) (Math.max(0, Math.min(1, b)) * 255)
        ), Math.max(0.5f, Math.min(4.0f, size)));
    }
}
