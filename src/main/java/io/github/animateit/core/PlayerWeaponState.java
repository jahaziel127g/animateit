package io.github.animateit.core;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import java.util.UUID;

public class PlayerWeaponState {

    private final UUID playerId;
    private WeaponType activeWeapon;
    private double currentAngle;
    private long lastTickTime;
    private Location lastRenderLocation;
    private boolean rendering;

    public PlayerWeaponState(UUID playerId) {
        this.playerId = playerId;
        this.activeWeapon = null;
        this.currentAngle = 0.0;
        this.lastTickTime = System.currentTimeMillis();
        this.lastRenderLocation = null;
        this.rendering = false;
    }

    public UUID getPlayerId() { return playerId; }

    public WeaponType getActiveWeapon() { return activeWeapon; }
    public void setActiveWeapon(WeaponType weapon) {
        this.activeWeapon = weapon;
        if (weapon != null) {
            this.rendering = true;
            this.currentAngle = 0.0;
        } else {
            this.rendering = false;
        }
    }

    public double getCurrentAngle() { return currentAngle; }

    public void advanceAngle(double speed) {
        long now = System.currentTimeMillis();
        double delta = (now - lastTickTime) / 1000.0;
        lastTickTime = now;
        currentAngle = (currentAngle + (speed * delta * 60.0)) % 360.0;
        if (currentAngle < 0) currentAngle += 360.0;
    }

    public Location getLastRenderLocation() { return lastRenderLocation; }
    public void setLastRenderLocation(Location loc) { this.lastRenderLocation = loc; }

    public boolean isRendering() { return rendering; }

    public void reset() {
        activeWeapon = null;
        currentAngle = 0.0;
        rendering = false;
        lastRenderLocation = null;
    }
}
