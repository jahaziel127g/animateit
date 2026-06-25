package io.github.animateit.combat;

import io.github.animateit.weapons.WeaponType;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ComboManager {

    private final Map<UUID, PlayerWeaponState> playerStates;
    private int maxRenderDistance;

    public ComboManager() {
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
        }
    }

    public java.util.Iterator<PlayerWeaponState> getActiveRenderers() {
        return playerStates.values().stream()
            .filter(PlayerWeaponState::isRendering)
            .filter(s -> s.getActiveWeapon() != null)
            .iterator();
    }

    public void removePlayer(Player player) {
        PlayerWeaponState state = playerStates.remove(player.getUniqueId());
        if (state != null) state.reset();
    }

    public void cleanupStale() {
        playerStates.entrySet().removeIf(entry -> {
            Player p = org.bukkit.Bukkit.getPlayer(entry.getKey());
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
