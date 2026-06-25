package io.github.animateit.core;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;

public enum WeaponType {

    NEBULA_BLADE(
        "nebula_blade",
        "Nebula Blade",
        Material.NETHERITE_SWORD,
        ChatColor.LIGHT_PURPLE + "\u2726 Nebula Blade \u2726",
        "Forged from collapsing star matter",
        1,
        new OrbitParams(0.8, 3.0, 20, 3, 0.0, 1.0),
        new ParticleStyle(
            ParticleStyle.Shape.SPIRAL_HELIX,
            new float[]{200f / 255f, 50f / 255f, 255f / 255f},
            new float[]{140f / 255f, 20f / 255f, 200f / 255f},
            1.2f, 2.0, 0.15
        ),
        500L,
        new double[]{0.0, 1.0, 0.0}
    ),
    SOLAR_SCYTHE(
        "solar_scythe",
        "Solar Scythe",
        Material.NETHERITE_HOE,
        ChatColor.GOLD + "\u2600 Solar Scythe \u2600",
        "Harvests the light of dying suns",
        2,
        new OrbitParams(1.2, 4.5, 16, 2, 45.0, 0.8),
        new ParticleStyle(
            ParticleStyle.Shape.FLAME_ORBIT,
            new float[]{255f / 255f, 165f / 255f, 0f / 255f},
            new float[]{255f / 255f, 80f / 255f, 0f / 255f},
            1.5f, 3.0, 0.25
        ),
        600L,
        new double[]{0.0, 1.2, 0.0}
    ),
    FROSTFANG(
        "frostfang",
        "Frostfang",
        Material.DIAMOND_SWORD,
        ChatColor.AQUA + "\u2744 Frostfang \u2744",
        "Teeth of the eternal glacier",
        3,
        new OrbitParams(0.6, 2.5, 24, 4, -30.0, 1.2),
        new ParticleStyle(
            ParticleStyle.Shape.ICE_SHARD_RING,
            new float[]{100f / 255f, 200f / 255f, 255f / 255f},
            new float[]{180f / 255f, 230f / 255f, 255f / 255f},
            1.0f, 1.5, 0.10
        ),
        450L,
        new double[]{0.0, 0.9, 0.0}
    ),
    VOID_REAPER(
        "void_reaper",
        "Void Reaper",
        Material.WITHER_SKELETON_SKULL,
        ChatColor.DARK_PURPLE + "\u2620 Void Reaper \u2620",
        "Tears the fabric between dimensions",
        4,
        new OrbitParams(1.0, 5.0, 22, 5, 60.0, 0.6),
        new ParticleStyle(
            ParticleStyle.Shape.VOID_VORTEX,
            new float[]{80f / 255f, 0f / 255f, 120f / 255f},
            new float[]{30f / 255f, 0f / 255f, 60f / 255f},
            1.4f, 4.0, 0.20
        ),
        800L,
        new double[]{0.0, 1.5, 0.0}
    ),
    THUNDERSTRIKE(
        "thunderstrike",
        "Thunderstrike",
        Material.TRIDENT,
        ChatColor.YELLOW + "\u26A1 Thunderstrike \u26A1",
        "Captured essence of a superstorm",
        5,
        new OrbitParams(1.5, 3.5, 14, 2, 0.0, 2.0),
        new ParticleStyle(
            ParticleStyle.Shape.LIGHTNING_ARC,
            new float[]{255f / 255f, 255f / 255f, 50f / 255f},
            new float[]{200f / 255f, 200f / 255f, 255f / 255f},
            1.3f, 5.0, 0.30
        ),
        350L,
        new double[]{0.0, 0.8, 0.0}
    ),
    CRYSTAL_SPEAR(
        "crystal_spear",
        "Crystal Spear",
        Material.END_CRYSTAL,
        ChatColor.WHITE + "\u25C7 Crystal Spear \u25C7",
        "A shard of the End itself",
        6,
        new OrbitParams(0.9, 4.0, 18, 3, 90.0, 1.0),
        new ParticleStyle(
            ParticleStyle.Shape.PRISM_SPHERE,
            new float[]{220f / 255f, 220f / 255f, 255f / 255f},
            new float[]{180f / 255f, 180f / 255f, 220f / 255f},
            1.1f, 2.5, 0.12
        ),
        550L,
        new double[]{0.0, 1.1, 0.0}
    ),
    SHADOW_SICKLE(
        "shadow_sickle",
        "Shadow Sickle",
        Material.IRON_HOE,
        ChatColor.DARK_GRAY + "\u3111 Shadow Sickle \u3111",
        "Cuts through the boundary of light",
        7,
        new OrbitParams(0.7, 3.8, 16, 3, -45.0, 0.9),
        new ParticleStyle(
            ParticleStyle.Shape.SHADOW_WAVE,
            new float[]{30f / 255f, 30f / 255f, 30f / 255f},
            new float[]{60f / 255f, 0f / 255f, 80f / 255f},
            1.6f, 3.5, 0.18
        ),
        400L,
        new double[]{0.0, 1.0, 0.0}
    );

    private final String id;
    private final String name;
    private final Material baseMaterial;
    private final String displayName;
    private final String description;
    private final int slot;
    private final OrbitParams orbit;
    private final ParticleStyle particle;
    private final long cooldownMs;
    private final double[] eyeOffset;

    WeaponType(String id, String name, Material baseMaterial, String displayName,
               String description, int slot, OrbitParams orbit, ParticleStyle particle,
               long cooldownMs, double[] eyeOffset) {
        this.id = id;
        this.name = name;
        this.baseMaterial = baseMaterial;
        this.displayName = displayName;
        this.description = description;
        this.slot = slot;
        this.orbit = orbit;
        this.particle = particle;
        this.cooldownMs = cooldownMs;
        this.eyeOffset = eyeOffset;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Material getBaseMaterial() { return baseMaterial; }
    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
    public int getSlot() { return slot; }
    public OrbitParams getOrbit() { return orbit; }
    public ParticleStyle getParticle() { return particle; }
    public long getCooldownMs() { return cooldownMs; }
    public double[] getEyeOffset() { return eyeOffset; }

    public ItemStack createItemStack(Plugin plugin) {
        ItemStack item = new ItemStack(baseMaterial);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(displayName);
            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.GRAY + description);
            lore.add("");
            lore.add(ChatColor.DARK_GRAY + "Rotation speed: " + ChatColor.WHITE + orbit.speed());
            lore.add(ChatColor.DARK_GRAY + "Orbit radius: " + ChatColor.WHITE + orbit.radius());
            lore.add(ChatColor.DARK_GRAY + "Particle density: " + ChatColor.WHITE + orbit.density());
            lore.add("");
            lore.add(ChatColor.DARK_GREEN + "Hold to activate particle aura");
            meta.setLore(lore);
            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            meta.getPersistentDataContainer().set(
                new NamespacedKey(plugin, "weapon_type"),
                PersistentDataType.STRING,
                id
            );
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

    public static WeaponType fromId(String id) {
        for (WeaponType w : values()) {
            if (w.id.equals(id)) return w;
        }
        return null;
    }

    public record OrbitParams(
        double speed,
        double radius,
        int density,
        int rings,
        double tiltDeg,
        double verticalAmplitude
    ) {}

    public record ParticleStyle(
        Shape shape,
        float[] primaryColor,
        float[] secondaryColor,
        float dustSize,
        double spread,
        double flutter
    ) {
        public enum Shape {
            SPIRAL_HELIX,
            FLAME_ORBIT,
            ICE_SHARD_RING,
            VOID_VORTEX,
            LIGHTNING_ARC,
            PRISM_SPHERE,
            SHADOW_WAVE
        }
    }
}
