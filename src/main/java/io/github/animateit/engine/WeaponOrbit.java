package io.github.animateit.engine;

import io.github.animateit.core.WeaponType;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class WeaponOrbit {

    private final ParticleRenderer renderer;

    public WeaponOrbit(ParticleRenderer renderer) {
        this.renderer = renderer;
    }

    public Location[] calculateOrbitPoints(Location center, double radius, double angle, int count, WeaponType.ParticleType type) {
        Location[] points = new Location[count];
        double angleStep = 360.0 / count;

        for (int i = 0; i < count; i++) {
            double pointAngle = VectorMath.wrapAngle(angle + (i * angleStep));
            double[] offsets = switch (type) {
                case SPIRAL_HELIX -> calculateHelixOffset(pointAngle, radius, i, count);
                case FLAME_ORBIT -> calculateFlameOffset(pointAngle, radius);
                case ICE_SHARD_RING -> calculateIceOffset(pointAngle, radius, i, count);
                case VOID_VORTEX -> calculateVoidOffset(pointAngle, radius, i, count);
                case LIGHTNING_ARC -> calculateLightningOffset(pointAngle, radius, i, count);
                case PRISM_SPHERE -> calculatePrismOffset(pointAngle, radius, i, count);
                case SHADOW_WAVE -> calculateShadowOffset(pointAngle, radius, i, count);
            };

            points[i] = center.clone().add(offsets[0], offsets[1], offsets[2]);
        }
        return points;
    }

    private double[] calculateHelixOffset(double angle, double radius, int index, int total) {
        double rad = VectorMath.toRadians(angle);
        double heightOffset = (angle / 360.0) * 2.0 - 1.0;
        double spiralPhase = (index / (double) total) * 360.0;
        double x = radius * Math.cos(rad) + (radius * 0.3) * Math.cos(VectorMath.toRadians(spiralPhase));
        double y = heightOffset + Math.sin(VectorMath.toRadians(angle * 3)) * 0.3;
        double z = radius * Math.sin(rad) + (radius * 0.3) * Math.sin(VectorMath.toRadians(spiralPhase));
        return new double[]{x, y, z};
    }

    private double[] calculateFlameOffset(double angle, double radius) {
        double rad = VectorMath.toRadians(angle);
        double flicker = 0.2 * Math.sin(VectorMath.toRadians(angle * 7));
        double x = (radius + flicker) * Math.cos(rad);
        double y = 0.5 + flicker;
        double z = (radius + flicker) * Math.sin(rad);
        return new double[]{x, y, z};
    }

    private double[] calculateIceOffset(double angle, double radius, int index, int total) {
        double phase = (index % 2 == 0) ? angle : -angle;
        double rad = VectorMath.toRadians(phase);
        double shimmer = 0.15 * Math.sin(VectorMath.toRadians(angle * 5 + index * 60));
        double x = (radius + shimmer) * Math.cos(rad);
        double y = 0.3 + Math.abs(Math.sin(VectorMath.toRadians(angle * 2))) * 0.4;
        double z = (radius + shimmer) * Math.sin(rad);
        return new double[]{x, y, z};
    }

    private double[] calculateVoidOffset(double angle, double radius, int index, int total) {
        double rad = VectorMath.toRadians(angle);
        double pull = Math.sin(VectorMath.toRadians(angle * 2)) * 0.5;
        double x = (radius + pull) * Math.cos(rad);
        double y = Math.sin(VectorMath.toRadians(angle * 3 + index * 45)) * 0.8;
        double z = (radius + pull) * Math.sin(rad);
        return new double[]{x, y, z};
    }

    private double[] calculateLightningOffset(double angle, double radius, int index, int total) {
        double rad = VectorMath.toRadians(angle);
        double jitter = (Math.random() - 0.5) * 0.4;
        double x = (radius + jitter) * Math.cos(rad);
        double y = jitter * 2;
        double z = (radius + jitter) * Math.sin(rad);
        return new double[]{x, y, z};
    }

    private double[] calculatePrismOffset(double angle, double radius, int index, int total) {
        double phi = (index / (double) total) * Math.PI;
        double theta = VectorMath.toRadians(angle) + (index * 2.399);
        double x = radius * Math.sin(phi) * Math.cos(theta);
        double y = radius * Math.cos(phi);
        double z = radius * Math.sin(phi) * Math.sin(theta);
        return new double[]{x, y, z};
    }

    private double[] calculateShadowOffset(double angle, double radius, int index, int total) {
        double rad = VectorMath.toRadians(angle);
        double wave = Math.sin(VectorMath.toRadians(angle * 4 + index * 51.4)) * 0.4;
        double x = (radius + wave) * Math.cos(rad);
        double y = wave * 0.5;
        double z = (radius + wave) * Math.sin(rad);
        return new double[]{x, y, z};
    }

    public void renderOrbit(Player player, Location center, WeaponType weapon, double angle) {
        int particleCount = getParticleCount(weapon.getParticleType());
        Location[] points = calculateOrbitPoints(center, weapon.getOrbitRadius(), angle, particleCount, weapon.getParticleType());
        var dust = renderer.getDustForWeapon(weapon.getParticleType());

        for (Location point : points) {
            if (point.getWorld() != null) {
                renderer.renderDust(point.getWorld(), point, dust, 2);
                addSecondaryParticles(point.getWorld(), point, weapon.getParticleType());
            }
        }
    }

    private void addSecondaryParticles(org.bukkit.World world, Location loc, WeaponType.ParticleType type) {
        switch (type) {
            case FLAME_ORBIT -> renderer.renderFlame(world, loc, 1, 0.05, 0.05, 0.05);
            case VOID_VORTEX -> renderer.renderPortal(world, loc, 1);
            case LIGHTNING_ARC -> renderer.renderCrit(world, loc, 2);
            case PRISM_SPHERE -> renderer.renderEndRod(world, loc, 1);
            case SHADOW_WAVE -> renderer.renderSmoke(world, loc, 1);
            default -> {}
        }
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
