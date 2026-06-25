package io.github.animateit.core;

import org.bukkit.Material;
import org.bukkit.ChatColor;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import java.util.ArrayList;
import java.util.List;

public enum WeaponType {

    NEBULA_BLADE(
        "Nebula Blade",
        Material.NETHERITE_SWORD,
        ChatColor.LIGHT_PURPLE + "✦ Nebula Blade ✦",
        1,
        0.8,
        3.0,
        ParticleType.SPIRAL_HELIX
    ),
    SOLAR_SCYTHE(
        "Solar Scythe",
        Material.NETHERITE_HOE,
        ChatColor.GOLD + "☀ Solar Scythe ☀",
        2,
        1.2,
        4.5,
        ParticleType.FLAME_ORBIT
    ),
    FROSTFANG(
        "Frostfang",
        Material.DIAMOND_SWORD,
        ChatColor.AQUA + "❄ Frostfang ❄",
        3,
        0.6,
        2.5,
        ParticleType.ICE_SHARD_RING
    ),
    VOID_REAPER(
        "Void Reaper",
        Material.WITHER_SKELETON_SKULL,
        ChatColor.DARK_PURPLE + "☠ Void Reaper ☠",
        4,
        1.0,
        5.0,
        ParticleType.VOID_VORTEX
    ),
    THUNDERSTRIKE(
        "Thunderstrike",
        Material.TRIDENT,
        ChatColor.YELLOW + "⚡ Thunderstrike ⚡",
        5,
        1.5,
        3.5,
        ParticleType.LIGHTNING_ARC
    ),
    CRYSTAL_SPEAR(
        "Crystal Spear",
        Material.END_CRYSTAL,
        ChatColor.WHITE + "◇ Crystal Spear ◇",
        6,
        0.9,
        4.0,
        ParticleType.PRISM_SPHERE
    ),
    SHADOW_SICKLE(
        "Shadow Sickle",
        Material.IRON_HOE,
        ChatColor.DARK_GRAY + "🌑 Shadow Sickle 🌑",
        7,
        0.7,
        3.8,
        ParticleType.SHADOW_WAVE
    );

    private final String name;
    private final Material baseMaterial;
    private final String displayName;
    private final int slot;
    private final double rotationSpeed;
    private final double orbitRadius;
    private final ParticleType particleType;

    WeaponType(String name, Material baseMaterial, String displayName,
               int slot, double rotationSpeed, double orbitRadius, ParticleType particleType) {
        this.name = name;
        this.baseMaterial = baseMaterial;
        this.displayName = displayName;
        this.slot = slot;
        this.rotationSpeed = rotationSpeed;
        this.orbitRadius = orbitRadius;
        this.particleType = particleType;
    }

    public String getName() { return name; }
    public Material getBaseMaterial() { return baseMaterial; }
    public String getDisplayName() { return displayName; }
    public int getSlot() { return slot; }
    public double getRotationSpeed() { return rotationSpeed; }
    public double getOrbitRadius() { return orbitRadius; }
    public ParticleType getParticleType() { return particleType; }

    public ItemStack createItemStack() {
        ItemStack item = new ItemStack(baseMaterial);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(displayName);
            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.GRAY + "A legendary weapon of " + name);
            lore.add(ChatColor.DARK_GRAY + "Hold to activate particle aura");
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static WeaponType fromSlot(int slot) {
        for (WeaponType w : values()) {
            if (w.slot == slot) return w;
        }
        return null;
    }

    public enum ParticleType {
        SPIRAL_HELIX,
        FLAME_ORBIT,
        ICE_SHARD_RING,
        VOID_VORTEX,
        LIGHTNING_ARC,
        PRISM_SPHERE,
        SHADOW_WAVE
    }
}
