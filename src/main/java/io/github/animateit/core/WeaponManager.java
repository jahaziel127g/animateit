package io.github.animateit.core;

import org.bukkit.entity.Player;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class WeaponManager {

    private final Map<UUID, PlayerWeaponState> playerStates;

    public WeaponManager() {
        this.playerStates = new ConcurrentHashMap<>();
    }

    public PlayerWeaponState getState(Player player) {
        return playerStates.computeIfAbsent(player.getUniqueId(), PlayerWeaponState::new);
    }

    public void equipWeapon(Player player, WeaponType weapon) {
        PlayerWeaponState state = getState(player);
        state.setActiveWeapon(weapon);
    }

    public void unequipWeapon(Player player) {
        PlayerWeaponState state = getState(player);
        state.reset();
    }

    public boolean isHoldingWeapon(Player player) {
        return getState(player).isRendering();
    }

    public WeaponType getActiveWeapon(Player player) {
        return getState(player).getActiveWeapon();
    }

    public void removePlayer(Player player) {
        PlayerWeaponState state = playerStates.remove(player.getUniqueId());
        if (state != null) state.reset();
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
}
