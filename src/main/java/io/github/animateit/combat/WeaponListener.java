package io.github.animateit.combat;

import io.github.animateit.weapons.WeaponType;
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

    private final ComboManager comboManager;

    public WeaponListener(ComboManager comboManager) {
        this.comboManager = comboManager;
    }

    @EventHandler
    public void onItemHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItem(event.getNewSlot());
        WeaponType weapon = matchWeapon(item);
        if (weapon != null) {
            comboManager.equipWeapon(player, weapon);
        } else {
            comboManager.unequipWeapon(player);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (event.getHand() != EquipmentSlot.HAND) return;
        WeaponType weapon = comboManager.getActiveWeapon(player);
        if (weapon == null) return;
        Action action = event.getAction();
        if (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK ||
            action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
            comboManager.getState(player).triggerSwing();
        }
    }

    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker)) return;
        WeaponType weapon = comboManager.getActiveWeapon(attacker);
        if (weapon == null) return;
        comboManager.getState(attacker).triggerSwing();
    }

    @EventHandler
    public void onSprintToggle(PlayerToggleSprintEvent event) {
        Player player = event.getPlayer();
        comboManager.getState(player).setSprinting(event.isSprinting());
    }

    @EventHandler
    public void onItemDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItemDrop().getItemStack();
        WeaponType weapon = matchWeapon(item);
        if (weapon != null && comboManager.getActiveWeapon(player) == weapon) {
            comboManager.unequipWeapon(player);
        }
    }

    @EventHandler
    public void onSwapHand(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        WeaponType mainWeapon = matchWeapon(event.getMainHandItem());
        WeaponType offWeapon = matchWeapon(event.getOffHandItem());
        if (mainWeapon != null) {
            comboManager.equipWeapon(player, mainWeapon);
        } else if (offWeapon != null) {
            comboManager.equipWeapon(player, offWeapon);
        } else {
            comboManager.unequipWeapon(player);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        comboManager.removePlayer(event.getPlayer());
    }

    private WeaponType matchWeapon(ItemStack item) {
        if (item == null || !item.hasItemMeta() || !item.getItemMeta().hasDisplayName()) return null;
        String name = item.getItemMeta().getDisplayName();
        for (WeaponType weapon : WeaponType.values()) {
            if (weapon.getDisplayName().equals(name)) return weapon;
        }
        return null;
    }
}
