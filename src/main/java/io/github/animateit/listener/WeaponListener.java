package io.github.animateit.listener;

import io.github.animateit.core.WeaponManager;
import io.github.animateit.core.WeaponType;
import io.github.animateit.core.PlayerWeaponState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.player.PlayerToggleSprintEvent;
import org.bukkit.inventory.EquipmentSlot;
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
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (event.getHand() != EquipmentSlot.HAND) return;

        WeaponType weapon = weaponManager.getActiveWeapon(player);
        if (weapon == null) return;

        Action action = event.getAction();
        if (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK ||
            action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {

            PlayerWeaponState state = weaponManager.getState(player);
            state.triggerSwing();
        }
    }

    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker)) return;

        WeaponType weapon = weaponManager.getActiveWeapon(attacker);
        if (weapon == null) return;

        PlayerWeaponState state = weaponManager.getState(attacker);
        state.triggerSwing();
    }

    @EventHandler
    public void onSprintToggle(PlayerToggleSprintEvent event) {
        Player player = event.getPlayer();
        PlayerWeaponState state = weaponManager.getState(player);
        state.setSprinting(event.isSprinting());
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
    public void onSwapHand(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        WeaponType mainWeapon = matchWeapon(event.getMainHandItem());
        WeaponType offWeapon = matchWeapon(event.getOffHandItem());

        if (mainWeapon != null) {
            weaponManager.equipWeapon(player, mainWeapon);
        } else if (offWeapon != null) {
            weaponManager.equipWeapon(player, offWeapon);
        } else {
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
