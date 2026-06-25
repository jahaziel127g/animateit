package io.github.animateit.weapons;

import io.github.animateit.combat.PlayerWeaponState;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Iterator;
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

    public Iterator<PlayerWeaponState> getActiveRenderers() {
        return playerStates.values().stream()
            .filter(PlayerWeaponState::isRendering)
            .filter(s -> s.getActiveWeapon() != null)
            .iterator();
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

    public void cleanupStale() {
        playerStates.entrySet().removeIf(entry -> {
            Player p = Bukkit.getPlayer(entry.getKey());
            if (p == null || !p.isOnline()) {
                entry.getValue().reset();
                return true;
            }
            return false;
        });
    }
}
