package io.github.animateit.engine;

import io.github.animateit.core.WeaponType;
import io.github.animateit.core.PlayerWeaponState;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.ArrayList;
import java.util.List;

public class WeaponOrbit {

    public List<OrbitPoint> calculatePoints(Location center, PlayerWeaponState state, WeaponType weapon) {
        List<OrbitPoint> points = new ArrayList<>();
        WeaponType.OrbitParams orbit = weapon.getOrbit();
        WeaponType.ParticleStyle style = weapon.getParticle();
        double angle = state.getAngleDeg();
        double swingBoost = state.isSwinging() ? (1.0 + state.getSwingProgress() * 0.5) : 1.0;
        double sprintBoost = state.isSprinting() ? 1.3 : 1.0;
        double[] vel = state.getVelocity();
        double velocityInfluence = Math.sqrt(vel[0] * vel[0] + vel[2] * vel[2]) * 0.3;

        for (int ring = 0; ring < orbit.rings(); ring++) {
            double ringAngle = angle + (ring * 360.0 / orbit.rings());
            double ringRadius = orbit.radius() * (1.0 + ring * 0.15);
            double verticalShift = ring * orbit.verticalAmplitude() * 0.3;

            for (int i = 0; i < orbit.density(); i++) {
                double pointAngle = ringAngle + (i * 360.0 / orbit.density());
                double[] offset = calculateShapeOffset(
                    style.shape(), pointAngle, ringRadius, verticalShift, orbit, style, state
                );

                offset[0] *= swingBoost * sprintBoost;
                offset[2] *= swingBoost * sprintBoost;
                offset[1] += velocityInfluence * Math.sin(VectorMath.toRadians(pointAngle));

                double[] rotated = VectorMath.rotateAroundY(offset[0], offset[1], offset[2], orbit.tiltDeg());

                double wx = center.getX() + rotated[0];
                double wy = center.getY() + rotated[1] + weapon.getEyeOffset()[1];
                double wz = center.getZ() + rotated[2];

                float[] color = interpolateColor(
                    style.primaryColor(), style.secondaryColor(),
                    (double) i / orbit.density()
                );

                points.add(new OrbitPoint(wx, wy, wz, color[0], color[1], color[2], style.dustSize()));
            }
        }

        return points;
    }

    private double[] calculateShapeOffset(WeaponType.ParticleStyle.Shape shape, double angle,
                                           double radius, double verticalShift,
                                           WeaponType.OrbitParams orbit, WeaponType.ParticleStyle style,
                                           PlayerWeaponState state) {
        return switch (shape) {
            case SPIRAL_HELIX -> helixOffset(angle, radius, verticalShift, orbit, style);
            case FLAME_ORBIT -> flameOffset(angle, radius, verticalShift, state);
            case ICE_SHARD_RING -> iceOffset(angle, radius, verticalShift);
            case VOID_VORTEX -> voidOffset(angle, radius, verticalShift, state);
            case LIGHTNING_ARC -> lightningOffset(angle, radius, verticalShift);
            case PRISM_SPHERE -> prismOffset(angle, radius, verticalShift);
            case SHADOW_WAVE -> shadowOffset(angle, radius, verticalShift, state);
        };
    }

    private double[] helixOffset(double angle, double radius, double verticalShift,
                                  WeaponType.OrbitParams orbit, WeaponType.ParticleStyle style) {
        double rad = VectorMath.toRadians(angle);
        double heightPhase = Math.sin(rad * 3.0) * 0.3;
        double x = radius * Math.cos(rad);
        double y = verticalShift + heightPhase + (angle / 360.0) * orbit.verticalAmplitude() * 0.5;
        double z = radius * Math.sin(rad);
        return new double[]{x, y, z};
    }

    private double[] flameOffset(double angle, double radius, double verticalShift, PlayerWeaponState state) {
        double rad = VectorMath.toRadians(angle);
        double noise = VectorMath.noise2D(angle * 0.1, state.getAngleDeg() * 0.05) * 0.3;
        double flicker = 0.2 * Math.sin(VectorMath.toRadians(angle * 7 + System.nanoTime() * 0.000001));
        double x = (radius + flicker + noise) * Math.cos(rad);
        double y = verticalShift + 0.5 + flicker + noise * 0.5;
        double z = (radius + flicker + noise) * Math.sin(rad);
        return new double[]{x, y, z};
    }

    private double[] iceOffset(double angle, double radius, double verticalShift) {
        double shimmer = 0.15 * Math.sin(VectorMath.toRadians(angle * 5));
        double pulse = 0.1 * Math.cos(VectorMath.toRadians(angle * 3));
        double rad = VectorMath.toRadians(angle);
        double x = (radius + shimmer) * Math.cos(rad);
        double y = verticalShift + 0.3 + Math.abs(Math.sin(VectorMath.toRadians(angle * 2))) * 0.4 + pulse;
        double z = (radius + shimmer) * Math.sin(rad);
        return new double[]{x, y, z};
    }

    private double[] voidOffset(double angle, double radius, double verticalShift, PlayerWeaponState state) {
        double rad = VectorMath.toRadians(angle);
        double pull = Math.sin(VectorMath.toRadians(angle * 2)) * 0.5;
        double noise = VectorMath.noise3D(angle * 0.05, state.getAngleDeg() * 0.02, 0.0) * 0.4;
        double x = (radius + pull + noise) * Math.cos(rad);
        double y = verticalShift + Math.sin(VectorMath.toRadians(angle * 3)) * 0.8 + noise;
        double z = (radius + pull + noise) * Math.sin(rad);
        return new double[]{x, y, z};
    }

    private double[] lightningOffset(double angle, double radius, double verticalShift) {
        double rad = VectorMath.toRadians(angle);
        double jitter = (Math.sin(angle * 13.7) * 0.5 + Math.cos(angle * 7.3) * 0.5) * 0.4;
        double arc = Math.abs(Math.sin(VectorMath.toRadians(angle * 6))) * 0.6;
        double x = (radius + jitter) * Math.cos(rad);
        double y = verticalShift + jitter * 2.0 - arc;
        double z = (radius + jitter) * Math.sin(rad);
        return new double[]{x, y, z};
    }

    private double[] prismOffset(double angle, double radius, double verticalShift) {
        double phi = (angle / 360.0) * Math.PI;
        double theta = VectorMath.toRadians(angle) + (angle * 2.399);
        double x = radius * Math.sin(phi) * Math.cos(theta);
        double y = verticalShift + radius * Math.cos(phi) * 0.5;
        double z = radius * Math.sin(phi) * Math.sin(theta);
        return new double[]{x, y, z};
    }

    private double[] shadowOffset(double angle, double radius, double verticalShift, PlayerWeaponState state) {
        double rad = VectorMath.toRadians(angle);
        double wave = Math.sin(VectorMath.toRadians(angle * 4)) * 0.4;
        double breathe = Math.sin(VectorMath.toRadians(state.getAngleDeg() * 2)) * 0.15;
        double x = (radius + wave + breathe) * Math.cos(rad);
        double y = verticalShift + wave * 0.5;
        double z = (radius + wave + breathe) * Math.sin(rad);
        return new double[]{x, y, z};
    }

    private float[] interpolateColor(float[] primary, float[] secondary, double t) {
        double smooth = t * t * (3.0 - 2.0 * t);
        return new float[]{
            (float) (primary[0] + (secondary[0] - primary[0]) * smooth),
            (float) (primary[1] + (secondary[1] - primary[1]) * smooth),
            (float) (primary[2] + (secondary[2] - primary[2]) * smooth)
        };
    }

    public record OrbitPoint(double x, double y, double z, float r, float g, float b, float size) {}
}
