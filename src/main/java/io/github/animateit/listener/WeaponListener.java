package io.github.animateit.listener;

import io.github.animateit.core.WeaponManager;
import io.github.animateit.core.WeaponType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

public class WeaponListener implements Listener {

    private final WeaponManager weaponManager;

    public WeaponListener(WeaponManager weaponManager) {
        this.weaponManager = weaponManager;
    }

    @EventHandler
    public void onItemHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItem(event.getNewSlot());
        WeaponType weapon = matchWeapon(item);

        if (weapon != null) {
            weaponManager.equipWeapon(player, weapon);
        } else {
            weaponManager.unequipWeapon(player);
        }
    }

    @EventHandler
    public void onItemDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItemDrop().getItemStack();
        WeaponType weapon = matchWeapon(item);

        if (weapon != null && weaponManager.getActiveWeapon(player) == weapon) {
            weaponManager.unequipWeapon(player);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        weaponManager.removePlayer(event.getPlayer());
    }

    private WeaponType matchWeapon(ItemStack item) {
        if (item == null || !item.hasItemMeta() || !item.getItemMeta().hasDisplayName()) {
            return null;
        }
        String name = item.getItemMeta().getDisplayName();
        for (WeaponType weapon : WeaponType.values()) {
            if (weapon.getDisplayName().equals(name)) {
                return weapon;
            }
        }
        return null;
    }
}
