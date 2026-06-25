package io.github.animateit.core;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class WeaponManager {

    private final Map<UUID, PlayerWeaponState> playerStates;
    private int maxRenderDistance;

    public WeaponManager() {
        this.playerStates = new ConcurrentHashMap<>();
        this.maxRenderDistance = 64;
    }

    public void setMaxRenderDistance(int blocks) {
        this.maxRenderDistance = blocks;
    }

    public int getMaxRenderDistance() {
        return maxRenderDistance;
    }

    public PlayerWeaponState getState(Player player) {
        return playerStates.computeIfAbsent(player.getUniqueId(), PlayerWeaponState::new);
    }

    public void equipWeapon(Player player, WeaponType weapon) {
        getState(player).equip(weapon);
    }

    public void unequipWeapon(Player player) {
        getState(player).unequip();
    }

    public boolean isHoldingWeapon(Player player) {
        return getState(player).isRendering();
    }

    public WeaponType getActiveWeapon(Player player) {
        return getState(player).getActiveWeapon();
    }

    public void tickAll() {
        for (PlayerWeaponState state : playerStates.values()) {
            if (!state.isRendering() || state.getActiveWeapon() == null) continue;
            state.tick(state.getActiveWeapon().getOrbit().speed());
            Player player = Bukkit.getPlayer(state.getPlayerId());
            if (player != null && player.isOnline()) {
                state.updateLookDirection(player.getLocation().getYaw(), player.getLocation().getPitch());
                state.updateVelocity(player.getVelocity().getX(), player.getVelocity().getY(), player.getVelocity().getZ());
            }
        }
    }

    public Iterator<PlayerWeaponState> getActiveRenderers() {
        return playerStates.values().stream()
            .filter(PlayerWeaponState::isRendering)
            .filter(s -> s.getActiveWeapon() != null)
            .iterator();
    }

    public int getViewerCount(Player owner) {
        PlayerWeaponState state = getState(owner);
        if (!state.isRendering()) return 0;
        return (int) Bukkit.getOnlinePlayers().stream()
            .filter(p -> !p.getUniqueId().equals(owner.getUniqueId()))
            .filter(p -> p.getWorld().equals(owner.getWorld()))
            .filter(p -> p.getLocation().distanceSquared(owner.getLocation()) <= (double) maxRenderDistance * maxRenderDistance)
            .count();
    }

    public void removePlayer(Player player) {
        PlayerWeaponState state = playerStates.remove(player.getUniqueId());
        if (state != null) state.reset();
    }

    public void cleanupStale() {
        long now = System.currentTimeMillis();
        playerStates.entrySet().removeIf(entry -> {
            Player p = Bukkit.getPlayer(entry.getKey());
            if (p == null || !p.isOnline()) {
                entry.getValue().reset();
                return true;
            }
            return false;
        });
    }

    public Map<UUID, PlayerWeaponState> getAllStates() {
        return playerStates;
    }

    public int getActiveCount() {
        int count = 0;
        for (PlayerWeaponState state : playerStates.values()) {
            if (state.isRendering()) count++;
        }
        return count;
    }

    public int getTotalParticleDensity() {
        int total = 0;
        for (PlayerWeaponState state : playerStates.values()) {
            if (!state.isRendering() || state.getActiveWeapon() == null) continue;
            total += state.getActiveWeapon().getOrbit().density() * state.getActiveWeapon().getOrbit().rings();
        }
        return total;
    }
}
