package io.github.animateit.engine;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.Color;
import org.bukkit.Particle.DustOptions;

public class ParticleRenderer {

    private static final DustOptions DUST_NEBULA = new DustOptions(Color.fromRGB(200, 50, 255), 1.2f);
    private static final DustOptions DUST_SOLAR = new DustOptions(Color.fromRGB(255, 165, 0), 1.5f);
    private static final DustOptions DUST_FROST = new DustOptions(Color.fromRGB(100, 200, 255), 1.0f);
    private static final DustOptions DUST_VOID = new DustOptions(Color.fromRGB(80, 0, 120), 1.4f);
    private static final DustOptions DUST_THUNDER = new DustOptions(Color.fromRGB(255, 255, 50), 1.3f);
    private static final DustOptions DUST_CRYSTAL = new DustOptions(Color.fromRGB(220, 220, 255), 1.1f);
    private static final DustOptions DUST_SHADOW = new DustOptions(Color.fromRGB(30, 30, 30), 1.6f);

    public void renderDust(World world, Location loc, DustOptions dust, int count) {
        world.spawnParticle(Particle.DUST, loc, count, 0, 0, 0, 0, dust);
    }

    public void renderFlame(World world, Location loc, int count, double offsetX, double offsetY, double offsetZ) {
        world.spawnParticle(Particle.FLAME, loc, count, offsetX, offsetY, offsetZ, 0.01);
    }

    public void renderSoulFire(World world, Location loc, int count, double offsetX, double offsetY, double offsetZ) {
        world.spawnParticle(Particle.SOUL_FIRE_FLAME, loc, count, offsetX, offsetY, offsetZ, 0.01);
    }

    public void renderCrit(World world, Location loc, int count) {
        world.spawnParticle(Particle.CRIT, loc, count, 0.05, 0.05, 0.05, 0.02);
    }

    public void renderEnchant(World world, Location loc, int count) {
        world.spawnParticle(Particle.ENCHANT, loc, count, 0.2, 0.1, 0.2, 0.5);
    }

    public void renderSmoke(World world, Location loc, int count) {
        world.spawnParticle(Particle.SMOKE, loc, count, 0.02, 0.02, 0.02, 0.01);
    }

    public void renderPortal(World world, Location loc, int count) {
        world.spawnParticle(Particle.PORTAL, loc, count, 0.1, 0.1, 0.1, 0.5);
    }

    public void renderEndRod(World world, Location loc, int count) {
        world.spawnParticle(Particle.END_ROD, loc, count, 0.02, 0.02, 0.02, 0.01);
    }

    public void renderSpell(World world, Location loc, int count) {
        world.spawnParticle(Particle.WITCH, loc, count, 0.1, 0.1, 0.1, 0.02);
    }

    public DustOptions getDustForWeapon(io.github.animateit.core.WeaponType.ParticleType type) {
        return switch (type) {
            case SPIRAL_HELIX -> DUST_NEBULA;
            case FLAME_ORBIT -> DUST_SOLAR;
            case ICE_SHARD_RING -> DUST_FROST;
            case VOID_VORTEX -> DUST_VOID;
            case LIGHTNING_ARC -> DUST_THUNDER;
            case PRISM_SPHERE -> DUST_CRYSTAL;
            case SHADOW_WAVE -> DUST_SHADOW;
        };
    }
}
