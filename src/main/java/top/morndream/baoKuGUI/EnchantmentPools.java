package top.morndream.baoKuGUI;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;

import java.util.List;
import java.util.Map;

/**
 * Predefined enchantment pools per equipment type, avoiding full registry iteration.
 */
public final class EnchantmentPools {

    private static final List<Enchantment> SWORD_POOL = List.of(
            Enchantment.SHARPNESS, Enchantment.SMITE, Enchantment.BANE_OF_ARTHROPODS,
            Enchantment.UNBREAKING, Enchantment.FIRE_ASPECT, Enchantment.LOOTING,
            Enchantment.KNOCKBACK, Enchantment.SWEEPING_EDGE
    );

    private static final List<Enchantment> AXE_POOL = List.of(
            Enchantment.SHARPNESS, Enchantment.SMITE, Enchantment.BANE_OF_ARTHROPODS,
            Enchantment.UNBREAKING, Enchantment.EFFICIENCY, Enchantment.FORTUNE
    );

    private static final List<Enchantment> PICKAXE_POOL = List.of(
            Enchantment.EFFICIENCY, Enchantment.UNBREAKING, Enchantment.FORTUNE,
            Enchantment.SILK_TOUCH
    );

    private static final List<Enchantment> SHOVEL_POOL = List.of(
            Enchantment.EFFICIENCY, Enchantment.UNBREAKING, Enchantment.FORTUNE,
            Enchantment.SILK_TOUCH
    );

    private static final List<Enchantment> HELMET_POOL = List.of(
            Enchantment.PROTECTION, Enchantment.UNBREAKING, Enchantment.RESPIRATION,
            Enchantment.AQUA_AFFINITY, Enchantment.BLAST_PROTECTION, Enchantment.FIRE_PROTECTION
    );

    private static final List<Enchantment> CHESTPLATE_POOL = List.of(
            Enchantment.PROTECTION, Enchantment.UNBREAKING, Enchantment.BLAST_PROTECTION,
            Enchantment.FIRE_PROTECTION, Enchantment.PROJECTILE_PROTECTION
    );

    private static final List<Enchantment> LEGGINGS_POOL = List.of(
            Enchantment.PROTECTION, Enchantment.UNBREAKING, Enchantment.BLAST_PROTECTION,
            Enchantment.FIRE_PROTECTION, Enchantment.PROJECTILE_PROTECTION, Enchantment.SWIFT_SNEAK
    );

    private static final List<Enchantment> BOOTS_POOL = List.of(
            Enchantment.PROTECTION, Enchantment.UNBREAKING, Enchantment.FEATHER_FALLING,
            Enchantment.DEPTH_STRIDER, Enchantment.SOUL_SPEED, Enchantment.FROST_WALKER
    );

    private static final List<Enchantment> BOW_POOL = List.of(
            Enchantment.POWER, Enchantment.PUNCH, Enchantment.FLAME,
            Enchantment.INFINITY, Enchantment.UNBREAKING
    );

    private static final List<Enchantment> CROSSBOW_POOL = List.of(
            Enchantment.UNBREAKING, Enchantment.QUICK_CHARGE, Enchantment.MULTISHOT,
            Enchantment.PIERCING
    );

    private static final List<Enchantment> DEFAULT_POOL = List.of(
            Enchantment.UNBREAKING
    );

    private static final Map<Material, List<Enchantment>> POOL_MAP = Map.ofEntries(
            Map.entry(Material.IRON_SWORD, SWORD_POOL),
            Map.entry(Material.DIAMOND_SWORD, SWORD_POOL),
            Map.entry(Material.IRON_AXE, AXE_POOL),
            Map.entry(Material.DIAMOND_AXE, AXE_POOL),
            Map.entry(Material.IRON_PICKAXE, PICKAXE_POOL),
            Map.entry(Material.DIAMOND_PICKAXE, PICKAXE_POOL),
            Map.entry(Material.IRON_SHOVEL, SHOVEL_POOL),
            Map.entry(Material.DIAMOND_SHOVEL, SHOVEL_POOL),
            Map.entry(Material.IRON_HELMET, HELMET_POOL),
            Map.entry(Material.DIAMOND_HELMET, HELMET_POOL),
            Map.entry(Material.IRON_CHESTPLATE, CHESTPLATE_POOL),
            Map.entry(Material.DIAMOND_CHESTPLATE, CHESTPLATE_POOL),
            Map.entry(Material.IRON_LEGGINGS, LEGGINGS_POOL),
            Map.entry(Material.DIAMOND_LEGGINGS, LEGGINGS_POOL),
            Map.entry(Material.IRON_BOOTS, BOOTS_POOL),
            Map.entry(Material.DIAMOND_BOOTS, BOOTS_POOL),
            Map.entry(Material.BOW, BOW_POOL),
            Map.entry(Material.CROSSBOW, CROSSBOW_POOL)
    );

    public static List<Enchantment> getPool(Material material) {
        return POOL_MAP.getOrDefault(material, DEFAULT_POOL);
    }

    private EnchantmentPools() {}
}
