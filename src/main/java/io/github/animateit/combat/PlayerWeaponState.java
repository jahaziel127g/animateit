package io.github.animateit.combat;

import io.github.animateit.weapons.WeaponType;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.UUID;

public class PlayerWeaponState {

    private final UUID playerId;
    private WeaponType activeWeapon;
    private double angleDeg;
    private double previousAngleDeg;
    private long lastTickNanos;
    private long lastRenderNanos;
    private Location lastRenderLocation;
    private boolean rendering;
    private boolean sprinting;
    private boolean swinging;
    private double swingProgress;
    private int comboCount;
    private long lastSwingNanos;
    private double yaw;
    private double pitch;
    private double smoothYaw;
    private double smoothPitch;
    private final double[] velocity = new double[3];
    private long regionId;

    public PlayerWeaponState(UUID playerId) {
        this.playerId = playerId;
        this.activeWeapon = null;
        this.angleDeg = 0.0;
        this.previousAngleDeg = 0.0;
        this.lastTickNanos = System.nanoTime();
        this.lastRenderNanos = 0L;
        this.lastRenderLocation = null;
        this.rendering = false;
        this.sprinting = false;
        this.swinging = false;
        this.swingProgress = 0.0;
        this.comboCount = 0;
        this.lastSwingNanos = 0L;
        this.yaw = 0.0;
        this.pitch = 0.0;
        this.smoothYaw = 0.0;
        this.smoothPitch = 0.0;
        this.regionId = -1L;
    }

    public UUID getPlayerId() { return playerId; }

    public WeaponType getActiveWeapon() { return activeWeapon; }

    public void equip(WeaponType weapon) {
        this.activeWeapon = weapon;
        this.rendering = true;
        this.angleDeg = 0.0;
        this.previousAngleDeg = 0.0;
        this.swingProgress = 0.0;
        this.comboCount = 0;
        this.lastTickNanos = System.nanoTime();
    }

    public void unequip() {
        this.activeWeapon = null;
        this.rendering = false;
        this.swingProgress = 0.0;
        this.comboCount = 0;
    }

    public double getAngleDeg() { return angleDeg; }
    public double getPreviousAngleDeg() { return previousAngleDeg; }

    public void tick(double overrideSpeed) {
        long now = System.nanoTime();
        double deltaSec = (now - lastTickNanos) / 1_000_000_000.0;
        lastTickNanos = now;

        previousAngleDeg = angleDeg;

        double speed = (overrideSpeed > 0)
            ? overrideSpeed
            : (activeWeapon != null ? activeWeapon.getOrbit().speed() : 1.0);
        angleDeg = ((angleDeg + speed * deltaSec * 60.0) % 360.0 + 360.0) % 360.0;

        if (swinging) {
            swingProgress = Math.min(1.0, swingProgress + deltaSec * 8.0);
            if (swingProgress >= 1.0) {
                swinging = false;
                swingProgress = 0.0;
            }
        }

        smoothYaw = lerpAngle(smoothYaw, yaw, Math.min(1.0, deltaSec * 15.0));
        smoothPitch = lerpAngle(smoothPitch, pitch, Math.min(1.0, deltaSec * 15.0));
    }

    public void updateLookDirection(double newYaw, double newPitch) {
        this.yaw = newYaw;
        this.pitch = newPitch;
    }

    public void updateVelocity(double vx, double vy, double vz) {
        velocity[0] = vx;
        velocity[1] = vy;
        velocity[2] = vz;
    }

    public double[] getVelocity() { return velocity; }
    public double getSmoothYaw() { return smoothYaw; }
    public double getSmoothPitch() { return smoothPitch; }

    public Location getLastRenderLocation() { return lastRenderLocation; }
    public void setLastRenderLocation(Location loc) {
        this.lastRenderLocation = loc;
        this.lastRenderNanos = System.nanoTime();
    }
    public long getLastRenderNanos() { return lastRenderNanos; }

    public boolean isRendering() { return rendering; }
    public boolean isSprinting() { return sprinting; }
    public void setSprinting(boolean sprinting) { this.sprinting = sprinting; }

    public boolean isSwinging() { return swinging; }
    public void triggerSwing() {
        long now = System.nanoTime();
        if (now - lastSwingNanos < 200_000_000L) {
            comboCount = Math.min(comboCount + 1, 3);
        } else {
            comboCount = 0;
        }
        lastSwingNanos = now;
        swinging = true;
        swingProgress = 0.0;
    }

    public int getComboCount() { return comboCount; }
    public double getSwingProgress() { return swingProgress; }

    public long getRegionId() { return regionId; }
    public void setRegionId(long regionId) { this.regionId = regionId; }

    public void reset() {
        activeWeapon = null;
        angleDeg = 0.0;
        previousAngleDeg = 0.0;
        rendering = false;
        swinging = false;
        swingProgress = 0.0;
        comboCount = 0;
        lastRenderLocation = null;
        regionId = -1L;
    }

    private static double lerpAngle(double from, double to, double t) {
        double diff = ((to - from + 540.0) % 360.0) - 180.0;
        return from + diff * t;
    }
}
